package com.shopstream.store.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ChatRequest(
        @NotBlank @Size(max = 1000) String message,
        String sessionId,
        List<@Valid ChatMessage> history,
        Boolean confirmed,
        @Valid CreateOrderRequest pendingOrder) {

    public record ChatMessage(
            @NotBlank String role,
            @NotBlank @Size(max = 2000) String content) {
    }
}
