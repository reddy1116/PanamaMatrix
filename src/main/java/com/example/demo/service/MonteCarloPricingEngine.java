package com.example.demo.service;
import org.springframework.stereotype.Component;

import com.example.demo.entity.EuropeanOption;
import com.example.demo.entity.OptionType;
import com.example.demo.entity.PricingMethod;

import java.util.Random;

@Component
public class MonteCarloPricingEngine implements PricingEngine {

    private static final int DEFAULT_SIMULATIONS = 100_000;
    private static final long DEFAULT_SEED = 42L;

    private final int simulations;
    private final long seed;

    public MonteCarloPricingEngine() {
        this(DEFAULT_SIMULATIONS, DEFAULT_SEED);
    }

    public MonteCarloPricingEngine(int simulations, long seed) {
        if (simulations < 2) {
            throw new IllegalArgumentException("Monte Carlo simulation count must be at least two");
        }
        this.simulations = simulations;
        this.seed = seed;
    }

    @Override
    public PricingMethod method() {
        return PricingMethod.MONTE_CARLO;
    }

    @Override
    public double price(EuropeanOption option) {
        Random random = new Random(seed);
        double drift = (option.riskFreeRate() - 0.5 * option.volatility() * option.volatility())
                * option.timeToMaturity();
        double diffusion = option.volatility() * Math.sqrt(option.timeToMaturity());
        double payoffSum = 0.0;
        int pairs = simulations / 2;
        for (int i = 0; i < pairs; i++) {
            double randomShock = random.nextGaussian();
            payoffSum += terminalPayoff(option, drift + diffusion * randomShock);
            payoffSum += terminalPayoff(option, drift - diffusion * randomShock);
        }
        if (simulations % 2 != 0) {
            payoffSum += terminalPayoff(option, drift + diffusion * random.nextGaussian());
        }
        double price = Math.exp(-option.riskFreeRate() * option.timeToMaturity()) * payoffSum / simulations;
        return PricingEngine.requireFinitePrice(price);
    }

    private double terminalPayoff(EuropeanOption option, double logReturn) {
        double terminalSpot = option.spotPrice() * Math.exp(logReturn);
        return Math.max(option.optionType() == OptionType.CALL
                ? terminalSpot - option.strikePrice()
                : option.strikePrice() - terminalSpot, 0.0);
    }
}