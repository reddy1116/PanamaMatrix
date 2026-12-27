package com.example.demo.service;

import java.math.BigDecimal;

public record OptionGreeks(
        BigDecimal delta,
        BigDecimal gamma,
        BigDecimal vega,
        BigDecimal theta
) {
}
