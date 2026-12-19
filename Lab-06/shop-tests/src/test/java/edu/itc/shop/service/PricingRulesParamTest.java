package edu.itc.shop.service;

import java.util.stream.Stream;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.OrderStatus;
import edu.itc.shop.domain.Percent;
import edu.itc.shop.domain.Product;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class PricingRulesParamTest {

    private static final TaxTable TAXES = TaxTable.load("eu-2026");
    private final PricingService pricing = new PricingService(TAXES);

    @ParameterizedTest(name = "[{index}] {0} → {1} %", quoteTextArguments = false)
    @CsvSource({
            "DE, 19",
            "FR, 20",
            "IE, 23",
            "'', 0"
    })
    void vatRatePerCountry(String country, int expectedRate) {
        assertEquals(expectedRate, TAXES.rateFor(country));
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/fixtures/tax-rates.csv", numLinesToSkip = 1)
    void grossFromCsvFile(String net, String country, String expectedGross) {
        assertEquals(Money.of(expectedGross),
                pricing.gross(Money.of(net), country == null ? "" : country));
    }

    @ParameterizedTest
    @MethodSource("discountCases")
    void discountIsApplied(Money net, Percent off, Money expected) {
        assertEquals(expected, pricing.discounted(net, off));
    }

    static Stream<Arguments> discountCases() {
        return Stream.of(
                arguments(Money.of("100.00"), Percent.of(0), Money.of("100.00")),
                arguments(Money.of("100.00"), Percent.of(15), Money.of("85.00")),
                arguments(Money.of("0.01"), Percent.of(50), Money.of("0.01")),
                arguments(Money.of("100.00"), Percent.of(100), Money.of("0.00")),
                arguments(Money.of("10.00"), Percent.of(33), Money.of("6.70"))
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void blankSkuIsRejected(String sku) {
        assertThrows(IllegalArgumentException.class, () -> new Product(sku, "Name", 100));
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = {"PAID", "SHIPPED", "CANCELLED"})
    void closedStatusesAreNotEditable(OrderStatus status) {
        assertFalse(status.isEditable());
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, mode = EnumSource.Mode.EXCLUDE, names = {
            "PAID", "SHIPPED", "CANCELLED"
    })
    void openStatusesAreEditable(OrderStatus status) {
        assertTrue(status.isEditable());
    }
}
