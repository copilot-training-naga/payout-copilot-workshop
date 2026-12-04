package com.payout.workshop.payout.fx;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.assertj.core.api.Assertions.assertThat;

class ConversionServiceTest {

    private final ConversionService conversionService = new ConversionService();

    @Test
    void convertsUsdWithoutChangingTheResult() {
        assertThat(conversionService.convert(new BigDecimal("10.00"), "USD", "EUR"))
                .isEqualByComparingTo("9.2000");
    }

    @Test
    void preservesTenDecimalPlaceNormalizationForHighPrecisionUsdAmounts() {
        BigDecimal amount = new BigDecimal("1.123456789012");
        BigDecimal expected = amount.divide(BigDecimal.ONE, 10, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("0.92"))
                .setScale(4, RoundingMode.HALF_UP);

        assertThat(conversionService.convert(amount, "USD", "EUR"))
                .isEqualByComparingTo(expected);
    }
}
