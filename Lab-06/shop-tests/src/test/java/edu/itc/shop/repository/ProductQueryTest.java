package edu.itc.shop.repository;

import static org.assertj.core.api.Assertions.assertThat;

import edu.itc.shop.domain.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@DataJpaTest
@ActiveProfiles("test")
@Sql("/fixtures/products.sql")
class ProductQueryTest {

    @Autowired
    ProductRepository repository;

    @Test
    void countsProductsCheaperThanTwentyEuro() {
        assertThat(repository.countByPriceCentsLessThan(2000)).isEqualTo(2);
    }

    @Test
    void searchByPatternIgnoresCaseAndOrdersByName() {
        assertThat(repository.searchByPattern("%us%"))
                .extracting(Product::name)
                .containsExactly("USB-C Cable", "Wireless Mouse");
    }
}
