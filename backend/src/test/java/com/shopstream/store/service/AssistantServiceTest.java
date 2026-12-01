package com.shopstream.store.service;

import com.shopstream.store.api.dto.ChatRequest;
import com.shopstream.store.api.dto.CreateOrderRequest;
import com.shopstream.store.api.dto.ProductResponse;
import com.shopstream.store.application.port.AssistantToolExecutor;
import com.shopstream.store.application.service.AssistantService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssistantServiceTest {
    @Mock
    private AssistantToolExecutor assistantToolExecutor;

    @Test
    void orderToolIsNotCalledBeforeExplicitConfirmation() {
        ProductResponse product = new ProductResponse(
                "PRD-001", "SKU-ELEC-001", "Wireless Earbuds Pro", "Short", "Description",
                "ELECTRONICS", new BigDecimal("79.99"), 45, "ACTIVE", List.of("wireless"));
        when(assistantToolExecutor.execute("getProduct", Map.of("productId", "PRD-001")))
                .thenReturn(Map.of("product", product));

        AssistantService service = new AssistantService(assistantToolExecutor);
        ChatRequest request = new ChatRequest(
                "Please order this",
                null,
                null,
                false,
                new CreateOrderRequest("buyer@example.com", List.of(
                        new CreateOrderRequest.LineItem("PRD-001", 1))));

        var response = service.chat(request);

        assertTrue(response.pendingConfirmation());
        verify(assistantToolExecutor, never()).execute(eq("placeOrder"), anyMap());
    }
}
