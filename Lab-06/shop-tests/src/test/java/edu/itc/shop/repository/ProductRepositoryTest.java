package edu.itc.shop.repository;

import static edu.itc.shop.testing.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import edu.itc.shop.domain.Product;
import edu.itc.shop.testing.Products;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class ProductRepositoryTest {

    @Autowired
    TestEntityManager em;

    @Autowired
    ProductRepository repository;

    @Test
    void findsByNameIgnoringCase() {
        persistKeyboardAndMouse();

        assertThat(repository.findByNameContainingIgnoreCase("KEYBOARD"))
                .extracting(Product::sku)
                .containsExactly("KB-01");
    }

    @Test
    void findBySkuReturnsOnlyAnExactMatch() {
        persistKeyboardAndMouse();

        assertThat(repository.findBySku("KB-01"))
                .get()
                .extracting(Product::name)
                .isEqualTo("Mechanical Keyboard");
        assertThat(repository.findBySku("nope")).isEmpty();
    }

    @Test
    void duplicateSkuViolatesTheUniqueConstraint() {
        em.persistAndFlush(aProduct().withSku("KB-01").build());
        Product duplicate = aProduct().withSku("KB-01").build();

        assertThatThrownBy(() -> em.persistAndFlush(duplicate))
                .isInstanceOf(PersistenceException.class);
    }

    /** flush() sends the rows to the database; clear() makes the queries read them back from there. */
    private void persistKeyboardAndMouse() {
        em.persist(Products.keyboard());
        em.persist(Products.soldOutMouse());
        em.flush();
        em.clear();
    }
}
