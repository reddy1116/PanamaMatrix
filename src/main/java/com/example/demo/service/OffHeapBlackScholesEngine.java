package com.example.demo.service;


import org.springframework.stereotype.Component;

import com.example.demo.entity.EuropeanOption;
import com.example.demo.entity.OptionType;
import com.example.demo.entity.PricingMethod;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

@Component
public class OffHeapBlackScholesEngine implements PricingEngine {

    private static final int RECORD_BYTES = Double.BYTES * 6 + Integer.BYTES;
    private static final int OPTION_TYPE_OFFSET = Double.BYTES * 5;
    private static final int FAIR_VALUE_OFFSET = OPTION_TYPE_OFFSET + Integer.BYTES;

    @Override
    public PricingMethod method() {
        return PricingMethod.ANALYTIC;
    }

    @Override
    public double price(EuropeanOption option) {
        return priceBatch(List.of(option)).getFirst();
    }

    public List<Double> priceBatch(List<EuropeanOption> contracts) {
        if (contracts.isEmpty()) {
            return List.of();
        }

        ByteBuffer memory = ByteBuffer.allocateDirect(Math.multiplyExact(contracts.size(), RECORD_BYTES))
                .order(ByteOrder.nativeOrder());
        for (EuropeanOption contract : contracts) {
            memory.putDouble(contract.spotPrice());
            memory.putDouble(contract.strikePrice());
            memory.putDouble(contract.riskFreeRate());
            memory.putDouble(contract.volatility());
            memory.putDouble(contract.timeToMaturity());
            memory.putInt(contract.optionType() == OptionType.CALL ? 1 : 0);
            memory.putDouble(0.0);
        }

        memory.flip();
        List<Double> prices = new ArrayList<>(contracts.size());
        for (int offset = 0; offset < memory.limit(); offset += RECORD_BYTES) {
            double spot = memory.getDouble(offset);
            double strike = memory.getDouble(offset + Double.BYTES);
            double rate = memory.getDouble(offset + Double.BYTES * 2);
            double volatility = memory.getDouble(offset + Double.BYTES * 3);
            double maturity = memory.getDouble(offset + Double.BYTES * 4);
            boolean call = memory.getInt(offset + OPTION_TYPE_OFFSET) == 1;

            double standardDeviation = volatility * Math.sqrt(maturity);
            double d1 = (Math.log(spot / strike) + (rate + volatility * volatility / 2.0) * maturity)
                    / standardDeviation;
            double d2 = d1 - standardDeviation;
            double discountedStrike = strike * Math.exp(-rate * maturity);
            double price = call
                    ? spot * cumulativeNormalDistribution(d1) - discountedStrike * cumulativeNormalDistribution(d2)
                    : discountedStrike * cumulativeNormalDistribution(-d2) - spot * cumulativeNormalDistribution(-d1);
            price = Math.max(price, 0.0);

            memory.putDouble(offset + FAIR_VALUE_OFFSET, price);
            prices.add(PricingEngine.requireFinitePrice(memory.getDouble(offset + FAIR_VALUE_OFFSET)));
        }
        return prices;
    }

    private double cumulativeNormalDistribution(double value) {
        double absoluteValue = Math.abs(value);
        double t = 1.0 / (1.0 + 0.2316419 * absoluteValue);
        double density = 0.3989422804014327 * Math.exp(-absoluteValue * absoluteValue / 2.0);
        double tail = density * t * (0.319381530 + t * (-0.356563782
                + t * (1.781477937 + t * (-1.821255978 + t * 1.330274429))));
        return value >= 0.0 ? 1.0 - tail : tail;
    }
}