package com.shopstream.store.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.JoinColumn;

import java.math.BigDecimal;

@Entity
@Table(name = "order_lines")
public class OrderLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Product product;

    @Column(name = "product_name_snapshot", nullable = false, length = 160)
    private String productNameSnapshot;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_number", nullable = false)
    private Order order;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "unit_price_snapshot", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPriceSnapshot;

    protected OrderLine() {
    }

    public OrderLine(Product product, int quantity, BigDecimal unitPriceSnapshot) {
        this.product = product;
        this.productNameSnapshot = product.name();
        this.quantity = quantity;
        this.unitPriceSnapshot = unitPriceSnapshot;
    }

    public Product product() {
        return product;
    }

    public int quantity() {
        return quantity;
    }

    public BigDecimal unitPriceSnapshot() {
        return unitPriceSnapshot;
    }

    public String productNameSnapshot() {
        return productNameSnapshot;
    }

    void attachTo(Order order) {
        this.order = order;
    }
}
