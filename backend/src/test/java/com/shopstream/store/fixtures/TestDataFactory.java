package com.shopstream.store.fixtures;

import com.shopstream.store.domain.model.Product;
import com.shopstream.store.domain.model.ProductCategory;
import com.shopstream.store.domain.model.ProductStatus;

import java.math.BigDecimal;
import java.util.List;

public final class TestDataFactory {
    private TestDataFactory() {
    }

    public static Product product(String id, int stock) {
        return product(
                id,
                "SKU-" + id,
                "Test product",
                ProductCategory.ELECTRONICS,
                new BigDecimal("19.99"),
                stock,
                List.of("test"));
    }

    public static Product product(
            String id,
            String sku,
            String name,
            ProductCategory category,
            BigDecimal price,
            int stockLevel,
            List<String> tags) {
        return product(
                id,
                sku,
                name,
                "A reusable short product description",
                "A reusable product fixture",
                category,
                price,
                stockLevel,
                tags,
                ProductStatus.ACTIVE);
    }

    public static Product product(
            String id,
            String sku,
            String name,
            String shortDescription,
            String description,
            ProductCategory category,
            BigDecimal price,
            int stockLevel,
            List<String> tags) {
        return product(
                id,
                sku,
                name,
                shortDescription,
                description,
                category,
                price,
                stockLevel,
                tags,
                ProductStatus.ACTIVE);
    }

    public static Product product(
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
        return new Product(
                id,
                sku,
                name,
                shortDescription,
                description,
                category,
                price,
                stockLevel,
                tags,
                status);
    }

    public static List<Product> catalogProducts() {
        return List.of(
                product("PRD-001", "SKU-ELEC-001", "Wireless Earbuds Pro",
                        "Clear, reliable sound for work and travel.",
                        "Wireless earbuds with a compact charging case, made for commutes, calls, and everyday listening.",
                        ProductCategory.ELECTRONICS, new BigDecimal("79.99"), 45,
                        List.of("audio", "commute", "wireless")),
                product("PRD-002", "SKU-ELEC-002", "USB-C Hub 7-Port",
                        "A practical expansion hub for a tidy desk.",
                        "Seven useful ports in one compact hub for connecting a laptop to everyday desk accessories.",
                        ProductCategory.ELECTRONICS, new BigDecimal("34.99"), 120,
                        List.of("desk", "laptop", "usb")),
                product("PRD-004", "SKU-APP-002", "Running Shorts — Navy",
                        "Lightweight shorts for active days.",
                        "Comfortable navy running shorts designed for training, weekend runs, and everyday movement.",
                        ProductCategory.APPAREL, new BigDecimal("39.99"), 55,
                        List.of("running", "athletic", "gift")),
                product("PRD-005", "SKU-HOME-001", "Ceramic Pour-Over Set",
                        "A simple set for a slower coffee ritual.",
                        "A ceramic pour-over coffee set for preparing a considered cup at home.",
                        ProductCategory.HOME, new BigDecimal("49.99"), 22,
                        List.of("coffee", "kitchen", "ritual")),
                product("PRD-007", "SKU-ELEC-003", "Portable Charger 20K",
                        "Reliable extra power while you travel.",
                        "A high-capacity portable charger for keeping devices powered during travel and long days out.",
                        ProductCategory.ELECTRONICS, new BigDecimal("44.99"), 18,
                        List.of("travel", "power", "accessory")),
                product("PRD-008", "SKU-APP-003", "Hoodie — Heather Grey",
                        "A soft everyday layer in heather grey.",
                        "A comfortable heather grey hoodie for relaxed days, cool mornings, and easy layering.",
                        ProductCategory.APPAREL, new BigDecimal("54.99"), 30,
                        List.of("apparel", "gift", "running")));
    }
}
