package com.payout.workshop.payout.fx;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

/**
 * Fixed-rate stub standing in for a real FX provider so the workshop can focus
 * on webhook/idempotency concerns. Rates are illustrative only, not live.
 */
@Component
public class ConversionService {

    private static final Map<String, BigDecimal> USD_RATES = Map.of(
            "USD", BigDecimal.ONE,
            "EUR", new BigDecimal("0.92"),
            "GBP", new BigDecimal("0.79")
    );

    private static final Map<String, Map<String, BigDecimal>> CONVERSION_RATES = buildConversionRates();

    public BigDecimal convert(BigDecimal amount, String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) {
            return amount;
        }

        rateFor(fromCurrency);
        rateFor(toCurrency);
        BigDecimal conversionRate = CONVERSION_RATES.get(fromCurrency).get(toCurrency);
        return amount.multiply(conversionRate).setScale(4, RoundingMode.HALF_UP);
    }

    private static Map<String, Map<String, BigDecimal>> buildConversionRates() {
        Map<String, Map<String, BigDecimal>> rates = new HashMap<>();
        USD_RATES.forEach((fromCurrency, fromRate) -> {
            Map<String, BigDecimal> ratesFromCurrency = new HashMap<>();
            USD_RATES.forEach((toCurrency, toRate) ->
                    ratesFromCurrency.put(toCurrency, toRate.divide(fromRate, MathContext.DECIMAL128)));
            rates.put(fromCurrency, Map.copyOf(ratesFromCurrency));
        });
        return Map.copyOf(rates);
    }

    private BigDecimal rateFor(String currency) {
        BigDecimal rate = USD_RATES.get(currency);
        if (rate == null) {
            throw new IllegalArgumentException("Unsupported currency: " + currency);
        }
        return rate;
    }
}
