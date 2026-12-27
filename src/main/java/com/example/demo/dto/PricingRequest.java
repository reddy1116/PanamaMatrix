package com.example.demo.dto;


import java.math.BigDecimal;

import com.example.demo.entity.OptionType;
import com.example.demo.entity.PricingMethod;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PricingRequest(
        @NotBlank String symbol,
        @NotNull OptionType optionType,
        @NotNull @Positive BigDecimal spotPrice,
        @NotNull @Positive BigDecimal strikePrice,
        @NotNull BigDecimal riskFreeRate,
        @NotNull @Positive BigDecimal volatility,
        @NotNull @Positive BigDecimal timeToMaturity,
        @Positive int quantity,
        PricingMethod pricingMethod
) {

    public PricingRequest {
        if (pricingMethod == null) {
            pricingMethod = PricingMethod.ANALYTIC;
        }
    }

    public PricingRequest(String symbol, OptionType optionType, BigDecimal spotPrice, BigDecimal strikePrice,
                          BigDecimal riskFreeRate, BigDecimal volatility, BigDecimal timeToMaturity, int quantity) {
        this(symbol, optionType, spotPrice, strikePrice, riskFreeRate, volatility, timeToMaturity, quantity,
                PricingMethod.ANALYTIC);
    }
}