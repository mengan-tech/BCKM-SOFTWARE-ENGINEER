package edu.itc.shop.domain;

import java.math.BigDecimal;
import java.util.Currency;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Money")
class MoneyTest {

    @Test
    @DisplayName("of() keeps two decimals")
    void ofKeepsScale() {
        Money money = Money.of("10");

        assertEquals(2, money.amount().scale());
        assertEquals(new BigDecimal("10.00"), money.amount());
    }

    @Test
    @DisplayName("adds amounts in the same currency")
    void plusAddsAmounts() {
        assertEquals(Money.of("12.25"), Money.of("10.00").plus(Money.of("2.25")));
    }

    @Test
    @DisplayName("multiplies an amount")
    void timesMultipliesAmount() {
        assertEquals(Money.of("30.00"), Money.of("10.00").times(3));
    }

    @Test
    @DisplayName("rejects negative amounts")
    void negativeAmountIsRejected() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Money.of("-1.00"));

        assertTrue(exception.getMessage().contains("negative"));
    }

    @Test
    @DisplayName("cannot add different currencies")
    void cannotAddDifferentCurrencies() {
        Money usd = new Money(new BigDecimal("1.00"), Currency.getInstance("USD"));

        assertThrows(IllegalArgumentException.class, () -> Money.of("1.00").plus(usd));
    }

    @Nested
    @DisplayName("rounding")
    class Rounding {

        @Test
        @DisplayName("rounds half-up to two decimals")
        void roundsHalfUp() {
            assertEquals(Money.of("10.01"), Money.of("10.005"));
        }

        @Test
        @DisplayName("applies a percentage discount")
        void percentOffAppliesDiscount() {
            assertEquals(Money.of("85.00"), Money.of("100.00").percentOff(Percent.of(15)));
        }
    }
}
