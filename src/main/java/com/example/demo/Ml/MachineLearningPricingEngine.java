package com.example.demo.Ml;

import java.util.ArrayList;

import java.util.List;
import java.util.Random;

import org.springframework.stereotype.Component;

import com.example.demo.entity.EuropeanOption;
import com.example.demo.entity.OptionType;
import com.example.demo.entity.PricingMethod;
import com.example.demo.service.OffHeapBlackScholesEngine;
import com.example.demo.service.PricingEngine;

@Component
public class MachineLearningPricingEngine implements PricingEngine {

    private static final int TRAINING_SAMPLE_COUNT = 8192;
    private static final int NEIGHBOR_COUNT = 5;
    private static final double LOG_MONEYNESS_LIMIT = 1.0;
    private static final double TOTAL_VOLATILITY_LIMIT = 1.8;
    private static final double RATE_TIME_MINIMUM = -0.2;
    private static final double RATE_TIME_MAXIMUM = 0.6;

    private final KNearestNeighborsRegressor callModel;
    private final KNearestNeighborsRegressor putModel;

    public MachineLearningPricingEngine(OffHeapBlackScholesEngine analyticEngine) {
        List<EuropeanOption> contracts = new ArrayList<>(TRAINING_SAMPLE_COUNT);
        List<double[]> callFeatures = new ArrayList<>(TRAINING_SAMPLE_COUNT / 2);
        List<double[]> putFeatures = new ArrayList<>(TRAINING_SAMPLE_COUNT / 2);
        Random random = new Random(20260301L);

        for (int sample = 0; sample < TRAINING_SAMPLE_COUNT; sample++) {
            double spot = 50.0 + random.nextDouble() * 250.0;
            double logMoneyness = -LOG_MONEYNESS_LIMIT + random.nextDouble() * 2.0 * LOG_MONEYNESS_LIMIT;
            double strike = spot / Math.exp(logMoneyness);
            double rate = -0.05 + random.nextDouble() * 0.20;
            double volatility = 0.05 + random.nextDouble() * 0.85;
            double maturity = 0.05 + random.nextDouble() * 3.95;
            OptionType optionType = sample % 2 == 0 ? OptionType.CALL : OptionType.PUT;
            EuropeanOption option = new EuropeanOption(spot, strike, rate, volatility, maturity, optionType);
            contracts.add(option);
            double[] features = features(option);
            (optionType == OptionType.CALL ? callFeatures : putFeatures).add(features);
        }

        List<Double> labels = analyticEngine.priceBatch(contracts);
        List<Double> callTargets = new ArrayList<>(TRAINING_SAMPLE_COUNT / 2);
        List<Double> putTargets = new ArrayList<>(TRAINING_SAMPLE_COUNT / 2);
        for (int sample = 0; sample < TRAINING_SAMPLE_COUNT; sample++) {
            EuropeanOption option = contracts.get(sample);
            double normalizedPrice = labels.get(sample) / option.spotPrice();
            (option.optionType() == OptionType.CALL ? callTargets : putTargets).add(normalizedPrice);
        }

        callModel = new KNearestNeighborsRegressor(toMatrix(callFeatures), toArray(callTargets), NEIGHBOR_COUNT);
        putModel = new KNearestNeighborsRegressor(toMatrix(putFeatures), toArray(putTargets), NEIGHBOR_COUNT);
    }

    @Override
    public PricingMethod method() {
        return PricingMethod.MACHINE_LEARNING;
    }

    @Override
    public double price(EuropeanOption option) {
        double logMoneyness = Math.log(option.spotPrice() / option.strikePrice());
        double totalVolatility = option.volatility() * Math.sqrt(option.timeToMaturity());
        double rateTime = option.riskFreeRate() * option.timeToMaturity();
        if (Math.abs(logMoneyness) > LOG_MONEYNESS_LIMIT || totalVolatility > TOTAL_VOLATILITY_LIMIT
                || rateTime < RATE_TIME_MINIMUM || rateTime > RATE_TIME_MAXIMUM) {
            throw new IllegalArgumentException("Machine-learning pricing inputs are outside the trained range");
        }

        KNearestNeighborsRegressor model = option.optionType() == OptionType.CALL ? callModel : putModel;
        double normalizedPrice = model.predict(features(option));
        return PricingEngine.requireFinitePrice(normalizedPrice * option.spotPrice());
    }

    private double[] features(EuropeanOption option) {
        double logMoneyness = Math.log(option.spotPrice() / option.strikePrice());
        double totalVolatility = option.volatility() * Math.sqrt(option.timeToMaturity());
        double rateTime = option.riskFreeRate() * option.timeToMaturity();
        return new double[]{
                logMoneyness / LOG_MONEYNESS_LIMIT,
                (totalVolatility - TOTAL_VOLATILITY_LIMIT / 2.0) / (TOTAL_VOLATILITY_LIMIT / 2.0),
                (rateTime - (RATE_TIME_MINIMUM + RATE_TIME_MAXIMUM) / 2.0)
                        / ((RATE_TIME_MAXIMUM - RATE_TIME_MINIMUM) / 2.0)
        };
    }

    private double[][] toMatrix(List<double[]> rows) {
        return rows.toArray(double[][]::new);
    }

    private double[] toArray(List<Double> values) {
        return values.stream().mapToDouble(Double::doubleValue).toArray();
    }
}