package com.example.demo.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;

import com.example.demo.entity.EuropeanOption;
import com.example.demo.entity.OptionType;

@Service
public class GreeksService {

    private static final double SQRT_TWO_PI = Math.sqrt(2.0 * Math.PI);

    public OptionGreeks calculate(EuropeanOption option) {
        double standardDeviation = option.volatility() * Math.sqrt(option.timeToMaturity());
        double d1 = (Math.log(option.spotPrice() / option.strikePrice())
                + (option.riskFreeRate() + option.volatility() * option.volatility() / 2.0)
                * option.timeToMaturity()) / standardDeviation;
        double d2 = d1 - standardDeviation;
        double discount = Math.exp(-option.riskFreeRate() * option.timeToMaturity());
        double density = Math.exp(-0.5 * d1 * d1) / SQRT_TWO_PI;

        double delta = option.optionType() == OptionType.CALL
                ? cumulativeNormal(d1)
                : cumulativeNormal(d1) - 1.0;
        double gamma = density / (option.spotPrice() * standardDeviation);
        double vega = option.spotPrice() * density * Math.sqrt(option.timeToMaturity()) / 100.0;

        double firstThetaTerm = -(option.spotPrice() * density * option.volatility())
                / (2.0 * Math.sqrt(option.timeToMaturity()));
        double theta = option.optionType() == OptionType.CALL
                ? firstThetaTerm - option.riskFreeRate() * option.strikePrice() * discount * cumulativeNormal(d2)
                : firstThetaTerm + option.riskFreeRate() * option.strikePrice() * discount * cumulativeNormal(-d2);
        theta /= 365.0;

        return new OptionGreeks(
                decimal(delta),
                decimal(gamma),
                decimal(vega),
                decimal(theta)
        );
    }

    private BigDecimal decimal(double value) {
        return BigDecimal.valueOf(value).setScale(6, RoundingMode.HALF_UP);
    }

    private double cumulativeNormal(double value) {
        return 0.5 * (1.0 + erf(value / Math.sqrt(2.0)));
    }

    private double erf(double value) {
        double sign = value >= 0.0 ? 1.0 : -1.0;
        double x = Math.abs(value);
        double t = 1.0 / (1.0 + 0.3275911 * x);
        double approximation = 1.0 - t * (0.254829592 + t * (-0.284496736
                + t * (1.421413741 + t * (-1.453152027 + t * 1.061405429))))
                * Math.exp(-x * x);
        return sign * approximation;
    }
}
