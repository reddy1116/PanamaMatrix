package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;

import org.junit.jupiter.api.Test;

class MarketDataRingBufferTest {

    @Test
    void returnsLatestTickForSymbol() {
        MarketDataRingBuffer buffer = new MarketDataRingBuffer(8);
        buffer.publish(new MarketTick("AAPL", 210.0, Instant.now()));
        buffer.publish(new MarketTick("MSFT", 420.0, Instant.now()));
        buffer.publish(new MarketTick("AAPL", 212.5, Instant.now()));

        assertEquals(212.5, buffer.latest("AAPL").spotPrice());
        assertEquals(420.0, buffer.latest("MSFT").spotPrice());
        assertNull(new MarketDataRingBuffer(8).latest("GOOG"));
    }
}
