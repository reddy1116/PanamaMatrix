package com.example.demo.service;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.PricingRequest;
import com.example.demo.dto.PricingResponse;
import com.example.demo.entity.EuropeanOption;
import com.example.demo.entity.OptionTrade;
import com.example.demo.entity.PricingMethod;
import com.example.demo.repository.OptionTradeRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.time.Instant;

@Service
@Transactional
public class PricingService {

    private static final int MONEY_SCALE = 6;

    private final OptionTradeRepository repository;
    private final Map<PricingMethod, PricingEngine> engines;
    private final GreeksService greeksService;
    private final MarketDataRingBuffer marketDataRingBuffer;

    public PricingService(OptionTradeRepository repository, List<PricingEngine> engines, GreeksService greeksService,
                          MarketDataRingBuffer marketDataRingBuffer) {
        this.repository = repository;
        this.engines = engines.stream().collect(Collectors.toUnmodifiableMap(PricingEngine::method,
                Function.identity()));
        this.greeksService = greeksService;
        this.marketDataRingBuffer = marketDataRingBuffer;
    }

    public PricingResponse price(PricingRequest request) {
        validate(request);
        String symbol = request.symbol().trim().toUpperCase(Locale.ROOT);
        EuropeanOption option = new EuropeanOption(
                request.spotPrice().doubleValue(),
                request.strikePrice().doubleValue(),
                request.riskFreeRate().doubleValue(),
                request.volatility().doubleValue(),
                request.timeToMaturity().doubleValue(),
                request.optionType()
        );
        PricingEngine engine = engines.get(request.pricingMethod());
        if (engine == null) {
            throw new IllegalArgumentException("Unsupported pricing method: " + request.pricingMethod());
        }
        double computedPrice = engine.price(option);
        if (!Double.isFinite(computedPrice) || computedPrice < 0.0) {
            throw new IllegalArgumentException("Pricing inputs are outside the supported numeric range");
        }

        BigDecimal fairValue = BigDecimal.valueOf(computedPrice).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        if (!fitsColumn(fairValue, 19, 6)) {
            throw new IllegalArgumentException("Calculated fair value exceeds the supported decimal precision");
        }
        OptionTrade trade = new OptionTrade(
                symbol,
                request.optionType(),
                request.pricingMethod(),
                request.spotPrice(),
                request.strikePrice(),
                request.riskFreeRate(),
                request.volatility(),
                request.timeToMaturity(),
                request.quantity(),
                fairValue
        );
        marketDataRingBuffer.publish(new MarketTick(symbol, request.spotPrice().doubleValue(), Instant.now()));
        PricingResponse response = toResponse(repository.save(trade));
        return response;
    }

    @Transactional(readOnly = true)
    public List<PricingResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PricingResponse findById(Long id) {
        return repository.findById(id).map(this::toResponse).orElseThrow(() -> new PricingNotFoundException(id));
    }

    private void validate(PricingRequest request) {
        if (request == null || request.symbol() == null || request.symbol().isBlank()
                || request.optionType() == null || request.spotPrice() == null || request.strikePrice() == null
                || request.riskFreeRate() == null || request.volatility() == null
                || request.timeToMaturity() == null) {
            throw new IllegalArgumentException("All option pricing fields are required");
        }
        if (request.symbol().trim().length() > 20) {
            throw new IllegalArgumentException("Symbol must be 20 characters or fewer");
        }
        if (request.spotPrice().signum() <= 0 || request.strikePrice().signum() <= 0
                || request.volatility().signum() <= 0 || request.timeToMaturity().signum() <= 0
                || request.quantity() <= 0) {
            throw new IllegalArgumentException("Spot, strike, volatility, maturity, and quantity must be positive");
        }
        if (!fitsColumn(request.spotPrice(), 19, 6) || !fitsColumn(request.strikePrice(), 19, 6)
                || !fitsColumn(request.riskFreeRate(), 12, 8) || !fitsColumn(request.volatility(), 12, 8)
                || !fitsColumn(request.timeToMaturity(), 12, 8)) {
            throw new IllegalArgumentException("Pricing inputs exceed the supported decimal precision");
        }
        if (!isFinite(request.spotPrice()) || !isFinite(request.strikePrice())
                || !isFinite(request.riskFreeRate()) || !isFinite(request.volatility())
                || !isFinite(request.timeToMaturity()) || request.spotPrice().doubleValue() == 0.0
                || request.strikePrice().doubleValue() == 0.0 || request.volatility().doubleValue() == 0.0
                || request.timeToMaturity().doubleValue() == 0.0) {
            throw new IllegalArgumentException("Pricing inputs are outside the supported numeric range");
        }
    }

    private boolean isFinite(BigDecimal value) {
        return Double.isFinite(value.doubleValue());
    }

    private boolean fitsColumn(BigDecimal value, int precision, int scale) {
        return value.precision() - value.scale() <= precision - scale;
    }

    private PricingResponse toResponse(OptionTrade trade) {
        BigDecimal positionValue = trade.getFairValue().multiply(BigDecimal.valueOf(trade.getQuantity()))
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        EuropeanOption option = new EuropeanOption(
                trade.getSpotPrice().doubleValue(),
                trade.getStrikePrice().doubleValue(),
                trade.getRiskFreeRate().doubleValue(),
                trade.getVolatility().doubleValue(),
                trade.getTimeToMaturity().doubleValue(),
                trade.getOptionType()
        );
        OptionGreeks greeks = greeksService.calculate(option);
        return new PricingResponse(
                trade.getId(),
                trade.getSymbol(),
                trade.getOptionType(),
                trade.getPricingMethod(),
                trade.getSpotPrice(),
                trade.getStrikePrice(),
                trade.getRiskFreeRate(),
                trade.getVolatility(),
                trade.getTimeToMaturity(),
                trade.getQuantity(),
                trade.getFairValue(),
                positionValue,
                greeks.delta(),
                greeks.gamma(),
                greeks.vega(),
                greeks.theta(),
                trade.getPricedAt()
        );
    }
}