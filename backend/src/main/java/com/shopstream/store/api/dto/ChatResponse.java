package com.shopstream.store.api.dto;

import java.util.List;

public record ChatResponse(
        String reply,
        List<AssistantToolCall> toolCalls,
        List<ProductResponse> referencedProducts,
        boolean pendingConfirmation,
        OrderResponse order) {
}
