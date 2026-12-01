package com.shopstream.store.infrastructure.assistant;

import com.shopstream.store.application.port.AssistantToolExecutor;

import java.util.Map;

public class StorefrontApiToolExecutor implements AssistantToolExecutor {
    @Override
    public Map<String, Object> execute(String toolName, Map<String, Object> arguments) {
        throw new UnsupportedOperationException("Assistant tools have not been configured");
    }
}
