package edu.itc.shop.testing;

import edu.itc.shop.domain.Product;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

public final class ProductBuilder {

    private static final AtomicInteger SEQ = new AtomicInteger(1);

    private String sku = "SKU-" + SEQ.getAndIncrement();
    private String name = "Test Product";
    private int priceCents = 1990;
    private int stock = 10;
    private Instant createdAt = Instant.parse("2026-09-25T10:00:00Z");

    private ProductBuilder() {}

    public static ProductBuilder aProduct() {
        return new ProductBuilder();
    }

    public ProductBuilder withSku(String sku) {
        this.sku = sku;
        return this;
    }

    public ProductBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public ProductBuilder withPriceCents(int priceCents) {
        this.priceCents = priceCents;
        return this;
    }

    public ProductBuilder withStock(int stock) {
        this.stock = stock;
        return this;
    }

    public ProductBuilder withCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public Product build() {
        Product p = new Product(sku, name, priceCents, stock);
        p.created(createdAt);
        return p;
    }
}