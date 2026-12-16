package edu.itc.shop.repository;

import static org.assertj.core.api.Assertions.assertThat;

import edu.itc.shop.domain.Product;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

@DataJpaTest
@Sql("/fixtures/products.sql")
class ProductQueryTest {

    @Autowired
    ProductRepository repository;

    @Test
    void searchByPatternMatchesCaseInsensitiveAndOrdersByName() {
        List<Product> results = repository.searchByPattern("%usb%");

        assertThat(results)
                .extracting(Product::name)
                .containsExactly("USB-C Cable");
    }

    @Test
    void findBySkuReturnsEmptyWhenNotFound() {
        assertThat(repository.findBySku("DOES-NOT-EXIST")).isEmpty();
    }
}