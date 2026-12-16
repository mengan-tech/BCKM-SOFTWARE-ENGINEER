package edu.itc.shop.repository;

import static org.assertj.core.api.Assertions.assertThat;

import edu.itc.shop.domain.Product;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class ProductRepositoryTest {

    @Autowired
    ProductRepository repository;

    @Test
    void savesAndFindsBySku() {
        Product saved = repository.save(new Product("KB-01", "Mechanical Keyboard", 4990, 5));

        assertThat(saved.id()).isNotNull();
        assertThat(repository.findBySku("KB-01"))
                .isPresent()
                .get()
                .extracting(Product::name)
                .isEqualTo("Mechanical Keyboard");
    }

    @Test
    void findByNameContainingIgnoreCaseMatchesRegardlessOfCase() {
        repository.save(new Product("KB-01", "Mechanical Keyboard", 4990, 5));
        repository.save(new Product("MS-02", "Wireless Mouse", 2500, 10));

        List<Product> matches = repository.findByNameContainingIgnoreCase("keyboard");

        assertThat(matches)
                .extracting(Product::sku)
                .containsExactly("KB-01");
    }

    @Test
    void countByPriceCentsLessThanCountsMatchingRows() {
        repository.save(new Product("KB-01", "Mechanical Keyboard", 4990, 5));
        repository.save(new Product("CB-03", "USB-C Cable", 990, 20));
        repository.save(new Product("AD-04", "USB-A Adapter", 1490, 15));

        assertThat(repository.countByPriceCentsLessThan(2000)).isEqualTo(2L);
    }
}