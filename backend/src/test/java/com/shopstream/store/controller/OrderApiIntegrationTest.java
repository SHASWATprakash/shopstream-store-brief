package com.shopstream.store.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopstream.store.api.dto.OrderResponse;
import com.shopstream.store.domain.model.ProductStatus;
import com.shopstream.store.domain.repository.IdempotencyRecordRepository;
import com.shopstream.store.domain.repository.OrderRepository;
import com.shopstream.store.domain.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OrderApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private IdempotencyRecordRepository idempotencyRecordRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void placesOrderMergesDuplicateLinesAndReturnsFrozenLineDetails() throws Exception {
        String responseBody = mockMvc.perform(post("/api/orders")
                        .contentType(APPLICATION_JSON)
                        .content(orderRequest("Buyer@Example.com",
                                """
                                {"productId":"PRD-001","quantity":1},
                                {"productId":"PRD-001","quantity":1}
                                """)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerEmail").value("buyer@example.com"))
                .andExpect(jsonPath("$.lines", hasSize(1)))
                .andExpect(jsonPath("$.lines[0].quantity").value(2))
                .andExpect(jsonPath("$.lines[0].unitPriceSnapshot").value(79.99))
                .andExpect(jsonPath("$.subtotal").value(159.98))
                .andReturn()
                .getResponse()
                .getContentAsString();
        OrderResponse placedOrder = objectMapper.readValue(responseBody, OrderResponse.class);

        assertEquals(43, productRepository.findById("PRD-001").orElseThrow().stockLevel());
        jdbcTemplate.update("update products set name = ? where id = ?", "Renamed earbuds", "PRD-001");

        mockMvc.perform(get("/api/orders/{id}", placedOrder.orderNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderNumber").value(placedOrder.orderNumber()))
                .andExpect(jsonPath("$.lines[0].productName").value("Wireless Earbuds Pro"))
                .andExpect(jsonPath("$.lines[0].unitPriceSnapshot").value(79.99))
                .andExpect(jsonPath("$.lines[0].lineTotal").value(159.98));

        mockMvc.perform(get("/api/orders").param("customerEmail", "BUYER@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].orderNumber").value(placedOrder.orderNumber()))
                .andExpect(jsonPath("$[0].lines[0].productName").value("Wireless Earbuds Pro"))
                .andExpect(jsonPath("$[0].lines[0].unitPriceSnapshot").value(79.99));
    }

    @Test
    void successfulOrderCanConsumeFinalStockAndMarksProductOutOfStock() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(APPLICATION_JSON)
                        .content(orderRequest("buyer@example.com",
                                """
                                {"productId":"PRD-001","quantity":45}
                                """)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subtotal").value(3599.55));

        var product = productRepository.findById("PRD-001").orElseThrow();
        assertEquals(0, product.stockLevel());
        assertEquals(ProductStatus.OUT_OF_STOCK, product.status());

        mockMvc.perform(post("/api/orders")
                        .contentType(APPLICATION_JSON)
                        .content(orderRequest("buyer@example.com",
                                """
                                {"productId":"PRD-001","quantity":1}
                                """)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("not available")));
        assertEquals(0, productRepository.findById("PRD-001").orElseThrow().stockLevel());
        mockMvc.perform(get("/api/products/PRD-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockLevel").value(0))
                .andExpect(jsonPath("$.status").value("OUT_OF_STOCK"));
        assertEquals(1, orderRepository.count());
    }

    @Test
    void insufficientStockRollsBackAllProductAndOrderChanges() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(APPLICATION_JSON)
                        .content(orderRequest("buyer@example.com",
                                """
                                {"productId":"PRD-001","quantity":1},
                                {"productId":"PRD-002","quantity":121}
                                """)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("Insufficient stock")));

        assertEquals(45, productRepository.findById("PRD-001").orElseThrow().stockLevel());
        assertEquals(120, productRepository.findById("PRD-002").orElseThrow().stockLevel());
        assertEquals(0, orderRepository.count());
    }

    @Test
    void idempotencyKeyReplayReturnsTheOriginalOrderWithoutRepeatingStockChanges() throws Exception {
        String request = orderRequest("buyer@example.com",
                """
                {"productId":"PRD-001","quantity":2}
                """);
        String firstResponse = mockMvc.perform(post("/api/orders")
                        .header("Idempotency-Key", "order-retry-1")
                        .contentType(APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        OrderResponse firstOrder = objectMapper.readValue(firstResponse, OrderResponse.class);

        mockMvc.perform(post("/api/orders")
                        .header("Idempotency-Key", "order-retry-1")
                        .contentType(APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderNumber").value(firstOrder.orderNumber()));

        assertEquals(43, productRepository.findById("PRD-001").orElseThrow().stockLevel());
        assertEquals(1, orderRepository.count());
        assertEquals(1, idempotencyRecordRepository.count());
    }

    @Test
    void rejectsInvalidRequestsAndReturnsNotFoundForMissingProductsAndOrders() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(APPLICATION_JSON)
                        .content(orderRequest("not-an-email", """
                                {"productId":"PRD-001","quantity":1}
                                """)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/orders")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"customerEmail":"buyer@example.com","lines":[]}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/orders")
                        .contentType(APPLICATION_JSON)
                        .content(orderRequest("buyer@example.com",
                                """
                                {"productId":"PRD-001","quantity":0}
                                """)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/orders")
                        .contentType(APPLICATION_JSON)
                        .content(orderRequest("buyer@example.com",
                                """
                                {"productId":"PRD-MISSING","quantity":1}
                                """)))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/orders/SS-MISSING"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/orders").param("customerEmail", " "))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isBadRequest());

        assertEquals(0, orderRepository.count());
    }

    @Test
    void rejectsReusingIdempotencyKeyWithDifferentPayload() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .header("Idempotency-Key", "same-key")
                        .contentType(APPLICATION_JSON)
                        .content(orderRequest("buyer@example.com",
                                """
                                {"productId":"PRD-001","quantity":1}
                                """)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/orders")
                        .header("Idempotency-Key", "same-key")
                        .contentType(APPLICATION_JSON)
                        .content(orderRequest("buyer@example.com",
                                """
                                {"productId":"PRD-001","quantity":2}
                                """)))
                .andExpect(status().isConflict());
        assertEquals(44, productRepository.findById("PRD-001").orElseThrow().stockLevel());
        assertEquals(1, orderRepository.count());
    }

    private String orderRequest(String email, String lines) {
        return """
                {"customerEmail":"%s","lines":[%s]}
                """.formatted(email, lines);
    }
}
