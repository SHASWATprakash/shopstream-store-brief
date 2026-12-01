package com.shopstream.store.controller;

import com.shopstream.store.domain.repository.OrderRepository;
import com.shopstream.store.domain.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AssistantApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void searchAndProductAnswersUseLiveCatalogDetails() throws Exception {
        mockMvc.perform(post("/api/assistant/chat")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"message":"wireless earbuds for commuting"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply", containsString("Wireless Earbuds Pro")))
                .andExpect(jsonPath("$.reply", containsString("PRD-001")))
                .andExpect(jsonPath("$.reply", containsString("$79.99")))
                .andExpect(jsonPath("$.referencedProducts[0].stockLevel").value(45))
                .andExpect(jsonPath("$.toolCalls[0].name").value("searchProducts"));

        mockMvc.perform(post("/api/assistant/chat")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"message":"Tell me about PRD-005"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.referencedProducts[0].name").value("Ceramic Pour-Over Set"))
                .andExpect(jsonPath("$.referencedProducts[0].price").value(49.99))
                .andExpect(jsonPath("$.reply", containsString("stock 22")))
                .andExpect(jsonPath("$.toolCalls[0].name").value("getProduct"));
    }

    @Test
    void requiresConfirmationBeforePlacingStructuredOrder() throws Exception {
        mockMvc.perform(post("/api/assistant/chat")
                        .contentType(APPLICATION_JSON)
                        .content(chatOrderRequest(false, 1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pendingConfirmation").value(true))
                .andExpect(jsonPath("$.order").doesNotExist())
                .andExpect(jsonPath("$.reply", containsString("Wireless Earbuds Pro")))
                .andExpect(jsonPath("$.toolCalls[*].name").value(
                        org.hamcrest.Matchers.hasItem("getProduct")))
                .andExpect(jsonPath("$.toolCalls[*].name").value(
                        org.hamcrest.Matchers.not(org.hamcrest.Matchers.hasItem("placeOrder"))));

        assertEquals(45, productRepository.findById("PRD-001").orElseThrow().stockLevel());
        assertEquals(0, orderRepository.count());
    }

    @Test
    void placesOrderOnlyAfterExplicitConfirmation() throws Exception {
        mockMvc.perform(post("/api/assistant/chat")
                        .contentType(APPLICATION_JSON)
                        .content(chatOrderRequest(true, 1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pendingConfirmation").value(false))
                .andExpect(jsonPath("$.order.orderNumber").isNotEmpty())
                .andExpect(jsonPath("$.order.lines[0].productName").value("Wireless Earbuds Pro"))
                .andExpect(jsonPath("$.toolCalls[0].name").value("placeOrder"));

        assertEquals(44, productRepository.findById("PRD-001").orElseThrow().stockLevel());
        assertEquals(1, orderRepository.count());
    }

    @Test
    void rejectsBlankMessagesAndHandlesInsufficientStockInAssistantReply() throws Exception {
        mockMvc.perform(post("/api/assistant/chat")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"message":" "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(post("/api/assistant/chat")
                        .contentType(APPLICATION_JSON)
                        .content(chatOrderRequest(true, 46)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pendingConfirmation").value(false))
                .andExpect(jsonPath("$.order").doesNotExist())
                .andExpect(jsonPath("$.reply", containsString("Insufficient stock")));

        assertEquals(45, productRepository.findById("PRD-001").orElseThrow().stockLevel());
        assertEquals(0, orderRepository.count());
    }

    @Test
    void respondsCleanlyWhenARequestedProductDoesNotExist() throws Exception {
        mockMvc.perform(post("/api/assistant/chat")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"message":"Tell me about PRD-MISSING"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply", containsString("couldn't find")))
                .andExpect(jsonPath("$.order").doesNotExist());
    }

    private String chatOrderRequest(boolean confirmed, int quantity) {
        return """
                {
                  "message": "%s",
                  "confirmed": %s,
                  "pendingOrder": {
                    "customerEmail": "buyer@example.com",
                    "lines": [{"productId":"PRD-001","quantity":%d}]
                  }
                }
                """.formatted(confirmed ? "Yes, I confirm" : "I would like to order this",
                confirmed, quantity);
    }
}
