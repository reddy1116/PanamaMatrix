package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.example.demo.entity.EuropeanOption;
import com.example.demo.entity.OptionType;

class GreeksServiceTest {

    @Test
    void calculatesFiniteGreeksForCallAndPut() {
        GreeksService service = new GreeksService();
        EuropeanOption call = new EuropeanOption(100.0, 100.0, 0.05, 0.20, 1.0, OptionType.CALL);
        EuropeanOption put = new EuropeanOption(100.0, 100.0, 0.05, 0.20, 1.0, OptionType.PUT);

        OptionGreeks callGreeks = service.calculate(call);
        OptionGreeks putGreeks = service.calculate(put);

        assertTrue(Double.isFinite(callGreeks.delta().doubleValue()));
        assertTrue(Double.isFinite(callGreeks.gamma().doubleValue()));
        assertTrue(Double.isFinite(callGreeks.vega().doubleValue()));
        assertTrue(Double.isFinite(callGreeks.theta().doubleValue()));
        assertTrue(Double.isFinite(putGreeks.delta().doubleValue()));
    }
}
