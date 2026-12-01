package com.shopstream.store.application.port;

import java.util.Map;

public interface AssistantToolExecutor {
    Map<String, Object> execute(String toolName, Map<String, Object> arguments);
}
