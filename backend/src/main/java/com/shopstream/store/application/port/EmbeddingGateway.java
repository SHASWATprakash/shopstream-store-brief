package com.shopstream.store.application.port;

import java.util.List;

public interface EmbeddingGateway {
    List<Float> embed(String text);
}
