package com.shopstream.store.application.service;

import com.shopstream.store.application.port.AssistantToolExecutor;

public class AssistantService {
    private final AssistantToolExecutor assistantToolExecutor;

    public AssistantService(AssistantToolExecutor assistantToolExecutor) {
        this.assistantToolExecutor = assistantToolExecutor;
    }
}
