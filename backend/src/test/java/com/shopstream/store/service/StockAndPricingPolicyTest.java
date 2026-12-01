package com.shopstream.store.service;

import com.shopstream.store.application.policy.StockAndPricingPolicy;
import com.shopstream.store.domain.exception.InsufficientStockException;
import com.shopstream.store.domain.exception.InvalidRequestException;
import com.shopstream.store.fixtures.TestDataFactory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StockAndPricingPolicyTest {
    private final StockAndPricingPolicy policy = new StockAndPricingPolicy();

    @Test
    void calculatesLineTotalFromProductPriceAndQuantity() {
        assertEquals(new BigDecimal("39.98"), policy.lineTotal(TestDataFactory.product("p1", 2), 2));
    }

    @Test
    void rejectsQuantityBeyondAvailableStock() {
        assertThrows(InsufficientStockException.class,
                () -> policy.validatePurchase(TestDataFactory.product("p1", 1), 2));
    }

    @Test
    void rejectsNonPositiveQuantity() {
        assertThrows(InvalidRequestException.class,
                () -> policy.validatePurchase(TestDataFactory.product("p1", 1), 0));
    }
}
