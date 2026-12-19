package edu.itc.shop.service;

import java.math.BigDecimal;
import java.util.List;

import edu.itc.shop.domain.Money;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Pricing service")
class PricingServiceTest {

    private static TaxTable taxes;

    private PricingService service;

    @BeforeAll
    static void loadTaxTable() {
        taxes = TaxTable.load("eu-2026");
    }

    @BeforeEach
    void createService() {
        service = new PricingService(taxes);
    }

    @AfterEach
    void clearService() {
        service = null;
    }

    @Test
    @DisplayName("calculates German gross price and breakdown")
    void grossForGermany() {
        Money net = Money.of("10.00");
        Money gross = service.gross(net, "DE");

        assertAll("gross",
                () -> assertEquals(new BigDecimal("11.90"), gross.amount()),
                () -> assertEquals(Money.EUR, gross.currency()),
                () -> assertEquals(3, service.breakdown(net, "DE").size()));
    }

    @Test
    @DisplayName("applies no VAT for an empty country")
    void grossForEmptyCountry() {
        assertEquals(Money.of("10.00"), service.gross(Money.of("10.00"), ""));
    }

    @Test
    @DisplayName("builds the French price breakdown in order")
    void breakdownForFrance() {
        List<PriceLine> lines = service.breakdown(Money.of("100.00"), "FR");

        assertThat(lines)
                .extracting(PriceLine::label, PriceLine::amount)
                .containsExactly(
                        tuple("net", Money.of("100.00")),
                        tuple("VAT 20 %", Money.of("20.00")),
                        tuple("gross", Money.of("120.00")));
    }

    @Nested
    @DisplayName("WhenCountryIsUnknown")
    class WhenCountryIsUnknown {

        @Test
        @DisplayName("rejects an unknown country code")
        void rejectsUnknownCountry() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.gross(Money.of("10.00"), "XX"));

            assertTrue(exception.getMessage().contains("XX"));
        }
    }
}
