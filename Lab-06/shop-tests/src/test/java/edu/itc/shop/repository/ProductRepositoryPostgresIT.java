package edu.itc.shop.repository;

import static edu.itc.shop.testing.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;

import edu.itc.shop.domain.Product;
import edu.itc.shop.testing.Products;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** The repository on the production database. Without Docker the class is skipped, not failed. */
@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
class ProductRepositoryPostgresIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    ProductRepository repo;

    @Test
    void derivedQueryRunsOnRealPostgres() {
        repo.save(Products.keyboard());
        repo.save(Products.soldOutMouse());

        assertThat(repo.findByNameContainingIgnoreCase("KEYBOARD"))
                .extracting(Product::sku)
                .containsExactly("KB-01");
    }

    /** H2 turns "ß" into "SS" when it ignores case, so there this search would also find "Glass Cleaner". */
    @Test
    void sharpSIsNotTreatedAsDoubleS() {
        repo.save(aProduct().withSku("FB-01").withName("Fußball").build());
        repo.save(aProduct().withSku("GC-01").withName("Glass Cleaner").build());

        assertThat(repo.findByNameContainingIgnoreCase("ß"))
                .extracting(Product::sku)
                .containsExactly("FB-01");
    }
}
