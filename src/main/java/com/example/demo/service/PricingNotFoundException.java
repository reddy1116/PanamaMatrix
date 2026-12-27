package com.example.demo.service;

public class PricingNotFoundException extends RuntimeException {


	public PricingNotFoundException(Long id) {
        super("Pricing record not found: " + id);
    }
}