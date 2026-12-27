package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.example.demo.entity.OptionType;
import com.example.demo.entity.PricingMethod;

public record PricingResponse(
        Long id,
        String symbol,
        OptionType optionType,
        PricingMethod pricingMethod,
        BigDecimal spotPrice,
        BigDecimal strikePrice,
        BigDecimal riskFreeRate,
        BigDecimal volatility,
        BigDecimal timeToMaturity,
        int quantity,
        BigDecimal fairValue,
        BigDecimal positionValue,
        BigDecimal delta,
        BigDecimal gamma,
        BigDecimal vega,
        BigDecimal theta,
        Instant pricedAt
) {
}