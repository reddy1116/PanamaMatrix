package com.example.demo.service;


import org.springframework.stereotype.Component;

import com.example.demo.entity.EuropeanOption;
import com.example.demo.entity.OptionType;
import com.example.demo.entity.PricingMethod;

import jdk.incubator.vector.FloatVector;
import jdk.incubator.vector.VectorSpecies;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.ArrayList;
import java.util.List;

@Component
public class OffHeapBlackScholesEngine implements PricingEngine {

    private static final VectorSpecies<Float> SPECIES = FloatVector.SPECIES_256;
    private static final int FLOATS_PER_RECORD = 6;
    private static final int SPOT_OFFSET = 0;
    private static final int STRIKE_OFFSET = 1;
    private static final int RATE_OFFSET = 2;
    private static final int VOLATILITY_OFFSET = 3;
    private static final int MATURITY_OFFSET = 4;
    private static final int OPTION_TYPE_OFFSET = 5;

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
        int laneCount = SPECIES.loopBound(contracts.size());
        float[] spotData = new float[contracts.size()];
        float[] strikeData = new float[contracts.size()];
        float[] rateData = new float[contracts.size()];
        float[] volatilityData = new float[contracts.size()];
        float[] maturityData = new float[contracts.size()];
        float[] fairValues = new float[contracts.size()];
        for (int i = 0; i < contracts.size(); i++) {
            EuropeanOption contract = contracts.get(i);
            spotData[i] = (float) contract.spotPrice();
            strikeData[i] = (float) contract.strikePrice();
            rateData[i] = (float) contract.riskFreeRate();
            volatilityData[i] = (float) contract.volatility();
            maturityData[i] = (float) contract.timeToMaturity();
        }

        try (Arena arena = Arena.ofConfined()) {
            MemorySegment memory = arena.allocate(
                    Math.multiplyExact(contracts.size(), (long) FLOATS_PER_RECORD * Float.BYTES),
                    SPECIES.vectorByteSize());
            for (int i = 0; i < contracts.size(); i++) {
                long base = i * (long) FLOATS_PER_RECORD * Float.BYTES;
                EuropeanOption contract = contracts.get(i);
                memory.set(ValueLayout.JAVA_FLOAT, base + (long) SPOT_OFFSET * Float.BYTES,
                        (float) contract.spotPrice());
                memory.set(ValueLayout.JAVA_FLOAT, base + (long) STRIKE_OFFSET * Float.BYTES,
                        (float) contract.strikePrice());
                memory.set(ValueLayout.JAVA_FLOAT, base + (long) RATE_OFFSET * Float.BYTES,
                        (float) contract.riskFreeRate());
                memory.set(ValueLayout.JAVA_FLOAT, base + (long) VOLATILITY_OFFSET * Float.BYTES,
                        (float) contract.volatility());
                memory.set(ValueLayout.JAVA_FLOAT, base + (long) MATURITY_OFFSET * Float.BYTES,
                        (float) contract.timeToMaturity());
                memory.set(ValueLayout.JAVA_FLOAT, base + (long) OPTION_TYPE_OFFSET * Float.BYTES,
                        contract.optionType() == OptionType.CALL ? 1.0f : -1.0f);
            }

            for (int start = 0; start < laneCount; start += SPECIES.length()) {
                FloatVector spot = FloatVector.fromArray(SPECIES, spotData, start);
                FloatVector strike = FloatVector.fromArray(SPECIES, strikeData, start);
                FloatVector rate = FloatVector.fromArray(SPECIES, rateData, start);
                FloatVector volatility = FloatVector.fromArray(SPECIES, volatilityData, start);
                FloatVector maturity = FloatVector.fromArray(SPECIES, maturityData, start);

                FloatVector standardDeviation = volatility.mul(maturity.sqrt());
                for (int lane = 0; lane < SPECIES.length(); lane++) {
                    int index = start + lane;
                    EuropeanOption contract = contracts.get(index);
                    double spotValue = memory.get(ValueLayout.JAVA_FLOAT,
                            index * (long) FLOATS_PER_RECORD * Float.BYTES);
                    double strikeValue = memory.get(ValueLayout.JAVA_FLOAT,
                            index * (long) FLOATS_PER_RECORD * Float.BYTES + (long) STRIKE_OFFSET * Float.BYTES);
                    double rateValue = memory.get(ValueLayout.JAVA_FLOAT,
                            index * (long) FLOATS_PER_RECORD * Float.BYTES + (long) RATE_OFFSET * Float.BYTES);
                    double volatilityValue = memory.get(ValueLayout.JAVA_FLOAT,
                            index * (long) FLOATS_PER_RECORD * Float.BYTES + (long) VOLATILITY_OFFSET * Float.BYTES);
                    double maturityValue = memory.get(ValueLayout.JAVA_FLOAT,
                            index * (long) FLOATS_PER_RECORD * Float.BYTES + (long) MATURITY_OFFSET * Float.BYTES);
                    double sd = volatilityValue * Math.sqrt(maturityValue);
                    double d1 = (Math.log(spotValue / strikeValue)
                            + (rateValue + volatilityValue * volatilityValue / 2.0) * maturityValue) / sd;
                    double d2 = d1 - sd;
                    double discountedStrike = strikeValue * Math.exp(-rateValue * maturityValue);
                    double price = contract.optionType() == OptionType.CALL
                            ? spotValue * cumulativeNormalDistribution(d1)
                            - discountedStrike * cumulativeNormalDistribution(d2)
                            : discountedStrike * cumulativeNormalDistribution(-d2)
                            - spotValue * cumulativeNormalDistribution(-d1);
                    fairValues[index] = (float) Math.max(price, 0.0);
                }
            }

            for (int i = laneCount; i < contracts.size(); i++) {
                EuropeanOption contract = contracts.get(i);
                fairValues[i] = (float) priceFromMemory(contract);
            }
        }

        List<Double> prices = new ArrayList<>(contracts.size());
        for (float fairValue : fairValues) {
            prices.add(PricingEngine.requireFinitePrice(fairValue));
        }
        return prices;
    }

    private double priceFromMemory(EuropeanOption option) {
        double standardDeviation = option.volatility() * Math.sqrt(option.timeToMaturity());
        double d1 = (Math.log(option.spotPrice() / option.strikePrice())
                + (option.riskFreeRate() + option.volatility() * option.volatility() / 2.0)
                * option.timeToMaturity()) / standardDeviation;
        double d2 = d1 - standardDeviation;
        double discountedStrike = option.strikePrice() * Math.exp(-option.riskFreeRate() * option.timeToMaturity());
        double price = option.optionType() == OptionType.CALL
                ? option.spotPrice() * cumulativeNormalDistribution(d1)
                - discountedStrike * cumulativeNormalDistribution(d2)
                : discountedStrike * cumulativeNormalDistribution(-d2)
                - option.spotPrice() * cumulativeNormalDistribution(-d1);
        return Math.max(price, 0.0);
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