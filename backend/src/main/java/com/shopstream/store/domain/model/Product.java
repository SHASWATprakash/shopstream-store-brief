package com.shopstream.store.domain.model;

import com.shopstream.store.domain.exception.InsufficientStockException;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @Column(nullable = false, length = 32)
    private String id;

    @Column(nullable = false, unique = true, length = 64)
    private String sku;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(name = "short_description", nullable = false, length = 240)
    private String shortDescription;

    @Column(nullable = false, length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ProductCategory category;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "stock_level", nullable = false)
    private int stockLevel;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "product_tags", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "tag", nullable = false, length = 64)
    private List<String> tags = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ProductStatus status;

    protected Product() {
    }

    public Product(
            String id,
            String sku,
            String name,
            String shortDescription,
            String description,
            ProductCategory category,
            BigDecimal price,
            int stockLevel,
            List<String> tags,
            ProductStatus status) {
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.shortDescription = shortDescription;
        this.description = description;
        this.category = category;
        this.price = price;
        this.stockLevel = stockLevel;
        this.tags = new ArrayList<>(tags);
        this.status = status;
    }

    public String id() {
        return id;
    }

    public String sku() {
        return sku;
    }

    public String name() {
        return name;
    }

    public String shortDescription() {
        return shortDescription;
    }

    public String description() {
        return description;
    }

    public ProductCategory category() {
        return category;
    }

    public BigDecimal price() {
        return price;
    }

    public int stockLevel() {
        return stockLevel;
    }

    public List<String> tags() {
        return List.copyOf(tags);
    }

    public ProductStatus status() {
        return status;
    }

    public void decrementStock(int quantity) {
        if (status != ProductStatus.ACTIVE || quantity <= 0 || stockLevel < quantity) {
            throw new InsufficientStockException("Insufficient stock for product " + id);
        }
        stockLevel -= quantity;
        if (stockLevel == 0) {
            status = ProductStatus.OUT_OF_STOCK;
        }
    }
}
