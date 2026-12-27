package com.example.demo.service;

import com.example.demo.entity.OptionType;

public record OptionContract(
        double spotPrice,
        double strikePrice,
        double riskFreeRate,
        double volatility,
        double timeToMaturity,
        OptionType optionType
) {
}