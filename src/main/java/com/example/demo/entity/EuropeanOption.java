package com.example.demo.entity;

public record EuropeanOption(
        double spotPrice,
        double strikePrice,
        double riskFreeRate,
        double volatility,
        double timeToMaturity,
        OptionType optionType
) {

    public EuropeanOption {
        if (!Double.isFinite(spotPrice) || spotPrice <= 0.0
                || !Double.isFinite(strikePrice) || strikePrice <= 0.0
                || !Double.isFinite(riskFreeRate)
                || !Double.isFinite(volatility) || volatility <= 0.0
                || !Double.isFinite(timeToMaturity) || timeToMaturity <= 0.0
                || optionType == null) {
            throw new IllegalArgumentException("European option inputs must be finite and valid");
        }
    }
}