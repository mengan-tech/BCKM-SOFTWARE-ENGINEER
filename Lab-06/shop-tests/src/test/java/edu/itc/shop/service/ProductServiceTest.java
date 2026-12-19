package edu.itc.shop.service;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.Product;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.testing.Products;
import edu.itc.shop.web.dto.CreateProduct;
import edu.itc.shop.web.dto.ProductDto;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static edu.itc.shop.testing.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    ProductRepository repo;

    @Mock
    PriceClient prices;

    @Captor
    ArgumentCaptor<Product> savedProduct;

    final Clock clock = Clock.fixed(Instant.parse("2026-09-25T10:00:00Z"), ZoneOffset.UTC);

    ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(repo, prices, clock);
    }


    @Test
    void createFetchesThePriceThenSavesTheProduct() {
        when(prices.currentPrice("KB-01")).thenReturn(Money.of("49.90"));
        when(repo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductDto dto = service.create(new CreateProduct("KB-01", "Mechanical Keyboard"));

        InOrder order = inOrder(prices, repo);
        order.verify(prices).currentPrice("KB-01");
        order.verify(repo).save(savedProduct.capture());

        Product captured = savedProduct.getValue();
        assertThat(captured.sku()).isEqualTo("KB-01");
        assertThat(captured.priceCents()).isEqualTo(4990);
        assertThat(captured.createdAt()).isEqualTo(clock.instant());
        assertThat(dto.priceCents()).isEqualTo(4990L);
    }


    @Test
    void createDoesNotSaveWhenThePriceApiIsDown() {
        when(prices.currentPrice("KB-01"))
                .thenThrow(new PriceUnavailableException("503"));

        assertThatThrownBy(() -> service.create(new CreateProduct("KB-01", "Mechanical Keyboard")))
                .isInstanceOf(PriceUnavailableException.class)
                .hasMessageContaining("503");

        verify(repo, never()).save(any());
    }

    @Test
    void getReturnsExistingProduct() {
        Product keyboard = Products.keyboard();
        when(repo.findById(1L)).thenReturn(Optional.of(keyboard));

        ProductDto dto = service.get(1L);

        assertThat(dto.sku()).isEqualTo("KB-01");
        assertThat(dto.priceCents()).isEqualTo(4990L);
        verifyNoInteractions(prices);
    }

    @Test
    void getThrowsWhenProductNotFound() {
        when(repo.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(42L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Product 42 not found");

        verifyNoInteractions(prices);
    }


    @Test
    void restockUpdatesStockAndSaves() {
        Product mouse = Products.soldOutMouse();
        when(repo.findById(2L)).thenReturn(Optional.of(mouse));
        when(repo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductDto dto = service.restock(2L, 15);

        assertThat(dto.stock()).isEqualTo(15);
        verify(repo).save(mouse);
        verifyNoInteractions(prices);
    }


    @Test
    void restockThrowsWhenStockWouldDropBelowZero() {
        Product product = aProduct().withStock(5).build();
        when(repo.findById(10L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> service.restock(10L, -10))
                .isInstanceOf(InsufficientStockException.class);

        verify(repo, never()).save(any());
        verifyNoInteractions(prices);
    }


    @Test
    void restockThrowsWhenProductNotFound() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.restock(99L, 5))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Product 99 not found");

        verifyNoInteractions(prices);
    }
}