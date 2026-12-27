package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "option_trades")
public class OptionTrade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 4)
    private OptionType optionType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private PricingMethod pricingMethod;

    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal spotPrice;

    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal strikePrice;

    @Column(nullable = false, precision = 12, scale = 8)
    private BigDecimal riskFreeRate;

    @Column(nullable = false, precision = 12, scale = 8)
    private BigDecimal volatility;

    @Column(nullable = false, precision = 12, scale = 8)
    private BigDecimal timeToMaturity;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal fairValue;

    @Column(nullable = false)
    private Instant pricedAt;

    protected OptionTrade() {
    }

    public OptionTrade(String symbol, OptionType optionType, PricingMethod pricingMethod,
                       BigDecimal spotPrice, BigDecimal strikePrice,
                       BigDecimal riskFreeRate, BigDecimal volatility, BigDecimal timeToMaturity,
                       int quantity, BigDecimal fairValue) {
        this.symbol = symbol;
        this.optionType = optionType;
        this.pricingMethod = pricingMethod;
        this.spotPrice = spotPrice;
        this.strikePrice = strikePrice;
        this.riskFreeRate = riskFreeRate;
        this.volatility = volatility;
        this.timeToMaturity = timeToMaturity;
        this.quantity = quantity;
        this.fairValue = fairValue;
        this.pricedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getSymbol() {
        return symbol;
    }

    public OptionType getOptionType() {
        return optionType;
    }

    public PricingMethod getPricingMethod() {
        return pricingMethod;
    }

    public BigDecimal getSpotPrice() {
        return spotPrice;
    }

    public BigDecimal getStrikePrice() {
        return strikePrice;
    }

    public BigDecimal getRiskFreeRate() {
        return riskFreeRate;
    }

    public BigDecimal getVolatility() {
        return volatility;
    }

    public BigDecimal getTimeToMaturity() {
        return timeToMaturity;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getFairValue() {
        return fairValue;
    }

    public Instant getPricedAt() {
        return pricedAt;
    }
}