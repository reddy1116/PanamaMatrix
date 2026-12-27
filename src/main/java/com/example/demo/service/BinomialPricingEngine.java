package com.example.demo.service;

import org.springframework.stereotype.Component;

import com.example.demo.entity.EuropeanOption;
import com.example.demo.entity.OptionType;
import com.example.demo.entity.PricingMethod;



@Component
public class BinomialPricingEngine implements PricingEngine {

    private static final int DEFAULT_STEPS = 512;

    private final int steps;

    public BinomialPricingEngine() {
        this(DEFAULT_STEPS);
    }

    public BinomialPricingEngine(int steps) {
        if (steps < 1) {
            throw new IllegalArgumentException("Binomial step count must be positive");
        }
        this.steps = steps;
    }

    @Override
    public PricingMethod method() {
        return PricingMethod.BINOMIAL;
    }

    @Override
    public double price(EuropeanOption option) {
        double timeStep = option.timeToMaturity() / steps;
        double up = Math.exp(option.volatility() * Math.sqrt(timeStep));
        double down = 1.0 / up;
        double growth = Math.exp(option.riskFreeRate() * timeStep);
        double probabilityUp = (growth - down) / (up - down);
        if (!Double.isFinite(probabilityUp) || probabilityUp < 0.0 || probabilityUp > 1.0) {
            throw new IllegalArgumentException("Inputs imply an invalid binomial risk-neutral probability");
        }

        double discount = Math.exp(-option.riskFreeRate() * timeStep);
        double[] values = new double[steps + 1];
        for (int upMoves = 0; upMoves <= steps; upMoves++) {
            double terminalSpot = option.spotPrice() * Math.pow(up, upMoves) * Math.pow(down, steps - upMoves);
            values[upMoves] = payoff(terminalSpot, option.strikePrice(), option.optionType());
        }
        for (int level = steps - 1; level >= 0; level--) {
            for (int upMoves = 0; upMoves <= level; upMoves++) {
                values[upMoves] = discount * (probabilityUp * values[upMoves + 1]
                        + (1.0 - probabilityUp) * values[upMoves]);
            }
        }
        return PricingEngine.requireFinitePrice(values[0]);
    }

    private double payoff(double spot, double strike, OptionType optionType) {
        return Math.max(optionType == OptionType.CALL ? spot - strike : strike - spot, 0.0);
    }
}