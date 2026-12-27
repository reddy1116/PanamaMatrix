package com.example.demo.service;

import java.time.Instant;

public record MarketTick(String symbol, double spotPrice, Instant receivedAt) {
}
