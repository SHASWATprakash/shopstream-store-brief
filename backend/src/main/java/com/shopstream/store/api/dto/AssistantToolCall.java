package com.shopstream.store.api.dto;

import java.util.Map;

public record AssistantToolCall(String name, Map<String, Object> arguments) {
}
