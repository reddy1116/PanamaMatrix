package com.example.demo.service;

import com.example.demo.entity.EuropeanOption;
import com.example.demo.entity.PricingMethod;

public interface PricingEngine {

	PricingMethod method();

    double price(EuropeanOption option);

    static double requireFinitePrice(double price) {
        if (!Double.isFinite(price) || price < 0.0) {
            throw new IllegalArgumentException("Pricing inputs are outside the supported numeric range");
        }
        return price;
    }
}