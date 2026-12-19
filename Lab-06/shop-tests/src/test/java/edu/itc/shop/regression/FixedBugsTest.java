package edu.itc.shop.regression;

import static edu.itc.shop.testing.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.Percent;
import edu.itc.shop.domain.Product;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.service.InsufficientStockException;
import edu.itc.shop.service.PriceClient;
import edu.itc.shop.service.PricingService;
import edu.itc.shop.service.ProductService;
import edu.itc.shop.service.TaxTable;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** One test for each bug listed in NOTES.md, so that none of them can come back unnoticed. */
@ExtendWith(MockitoExtension.class)
@DisplayName("Fixed bugs")
class FixedBugsTest {

    @Mock
    ProductRepository repo;

    @Mock
    PriceClient prices;

    ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(repo, prices, Clock.systemUTC());
    }

    @Test
    @DisplayName("a discount is rounded half-up, like Money.percentOff")
    void discountIsRoundedHalfUp() {
        Money net = Money.of("0.05");
        Percent half = Percent.of(50);

        Money discounted = new PricingService(TaxTable.load("eu-2026")).discounted(net, half);

        assertThat(discounted).isEqualTo(Money.of("0.03")).isEqualTo(net.percentOff(half));
    }

    @Test
    @DisplayName("removing one unit more than the stock is rejected")
    void restockRejectsOneUnitTooMany() {
        Product product = aProduct().withStock(5).build();
        when(repo.findById(1L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> service.restock(1L, -6)).isInstanceOf(InsufficientStockException.class);

        assertThat(product.stock()).isEqualTo(5);
        verify(repo, never()).save(any());
    }

    @Test
    @DisplayName("removing exactly the whole stock is still allowed")
    void restockAllowsRemovingAllUnits() {
        when(repo.findById(1L)).thenReturn(Optional.of(aProduct().withStock(5).build()));

        assertThat(service.restock(1L, -5).stock()).isZero();
    }

    @Test
    @DisplayName("spaces around the search text are ignored")
    void searchIgnoresSurroundingSpaces() {
        Product keyboard = aProduct().withSku("KB-01").build();
        when(repo.findByNameContainingIgnoreCase(any())).thenReturn(List.of(keyboard));

        assertThat(service.search("  key ")).hasSize(1);

        verify(repo).findByNameContainingIgnoreCase("key");
    }
}
