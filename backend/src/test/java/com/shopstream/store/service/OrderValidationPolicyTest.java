package com.shopstream.store.service;

import com.shopstream.store.api.dto.CreateOrderRequest;
import com.shopstream.store.application.policy.OrderValidationPolicy;
import com.shopstream.store.domain.exception.InvalidRequestException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderValidationPolicyTest {
    private ValidatorFactory validatorFactory;
    private OrderValidationPolicy policy;

    @BeforeEach
    void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        policy = new OrderValidationPolicy(validatorFactory.getValidator());
    }

    @AfterEach
    void tearDown() {
        validatorFactory.close();
    }

    @Test
    void mergesRepeatedProductIdsAndNormalizesCustomerEmail() {
        CreateOrderRequest request = new CreateOrderRequest(
                " Buyer@Example.com ",
                List.of(
                        new CreateOrderRequest.LineItem("PRD-001", 2),
                        new CreateOrderRequest.LineItem("PRD-002", 1),
                        new CreateOrderRequest.LineItem("PRD-001", 3)));

        assertEquals("buyer@example.com", policy.normalizeCustomerEmail(request.customerEmail()));
        assertEquals(Map.of("PRD-001", 5, "PRD-002", 1), policy.mergeLines(request));
    }

    @Test
    void rejectsInvalidCustomerEmailAndQuantityOverflow() {
        assertThrows(InvalidRequestException.class, () -> policy.normalizeCustomerEmail("not-email"));
        CreateOrderRequest overflow = new CreateOrderRequest(
                "buyer@example.com",
                List.of(
                        new CreateOrderRequest.LineItem("PRD-001", Integer.MAX_VALUE),
                        new CreateOrderRequest.LineItem("PRD-001", 1)));
        assertThrows(InvalidRequestException.class, () -> policy.mergeLines(overflow));
    }
}
