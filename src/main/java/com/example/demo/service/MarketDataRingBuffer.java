package com.example.demo.service;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Component;

@Component
public class MarketDataRingBuffer {

    private final MarketTick[] slots;
    private final AtomicInteger writeIndex = new AtomicInteger();

    public MarketDataRingBuffer() {
        this(65_536);
    }

    public MarketDataRingBuffer(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Ring buffer capacity must be positive");
        }
        slots = new MarketTick[capacity];
    }

    public void publish(MarketTick tick) {
        int index = writeIndex.getAndIncrement() % slots.length;
        slots[index] = tick;
    }

    public MarketTick latest(String symbol) {
        int start = writeIndex.get();
        for (int offset = 0; offset < slots.length; offset++) {
            int index = Math.floorMod(start - 1 - offset, slots.length);
            MarketTick tick = slots[index];
            if (tick != null && tick.symbol().equals(symbol)) {
                return tick;
            }
        }
        return null;
    }
}
