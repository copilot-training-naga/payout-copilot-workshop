package com.payout.workshop.payout.fx;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class ConversionServiceTest {

    private final ConversionService conversionService = new ConversionService();

    @Test
    void convertsBetweenCurrenciesUsingPrecomputedRates() {
        assertThat(conversionService.convert(new BigDecimal("10.00"), "USD", "EUR"))
                .isEqualByComparingTo("9.2000");
        assertThat(conversionService.convert(new BigDecimal("100.00"), "GBP", "EUR"))
                .isEqualByComparingTo("116.4557");
    }

    @Test
    void roundsConvertedAmountsToFourDecimalPlaces() {
        assertThat(conversionService.convert(new BigDecimal("1.00"), "USD", "GBP"))
                .isEqualByComparingTo("0.7900");
        assertThat(conversionService.convert(new BigDecimal("1.00"), "EUR", "GBP"))
                .isEqualByComparingTo("0.8587");
    }

    @Test
    void returnsSameCurrencyAmountsWithoutChangingTheirScale() {
        BigDecimal amount = new BigDecimal("12.3");

        assertThat(conversionService.convert(amount, "USD", "USD")).isSameAs(amount);
    }

    @Test
    void rejectsUnsupportedCurrencies() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> conversionService.convert(BigDecimal.ONE, "CAD", "USD"))
                .withMessage("Unsupported currency: CAD");
    }
}
