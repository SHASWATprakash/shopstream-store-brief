package com.shopstream.store.domain.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customer_orders")
public class Order {
    @Id
    @Column(name = "order_number", nullable = false, length = 40)
    private String orderNumber;

    @Column(name = "customer_email", nullable = false, length = 254)
    private String customerEmail;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderLine> lines = new ArrayList<>();

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private OrderStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Order() {
    }

    public Order(
            String orderNumber,
            String customerEmail,
            List<OrderLine> lines,
            BigDecimal subtotal,
            OrderStatus status,
            Instant createdAt) {
        this.orderNumber = orderNumber;
        this.customerEmail = customerEmail;
        this.lines = new ArrayList<>();
        lines.forEach(this::addLine);
        this.subtotal = subtotal;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String orderNumber() {
        return orderNumber;
    }

    public String customerEmail() {
        return customerEmail;
    }

    public List<OrderLine> lines() {
        return List.copyOf(lines);
    }

    public BigDecimal subtotal() {
        return subtotal;
    }

    public OrderStatus status() {
        return status;
    }

    public Instant createdAt() {
        return createdAt;
    }

    private void addLine(OrderLine line) {
        line.attachTo(this);
        lines.add(line);
    }
}
