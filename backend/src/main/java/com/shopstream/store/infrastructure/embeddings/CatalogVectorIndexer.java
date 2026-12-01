package com.shopstream.store.infrastructure.embeddings;

import com.shopstream.store.application.exception.EmbeddingProviderException;
import com.shopstream.store.application.port.EmbeddingGateway;
import com.shopstream.store.domain.model.Product;
import com.shopstream.store.domain.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CatalogVectorIndexer implements ApplicationRunner {
    private static final Logger logger = LoggerFactory.getLogger(CatalogVectorIndexer.class);

    private final ProductRepository productRepository;
    private final EmbeddingGateway embeddingGateway;
    private final InMemoryVectorIndex vectorIndex;

    public CatalogVectorIndexer(
            ProductRepository productRepository,
            EmbeddingGateway embeddingGateway,
            InMemoryVectorIndex vectorIndex) {
        this.productRepository = productRepository;
        this.embeddingGateway = embeddingGateway;
        this.vectorIndex = vectorIndex;
    }

    @Override
    @Transactional(readOnly = true)
    public void run(ApplicationArguments args) {
        reindex();
    }

    public synchronized void reindex() {
        vectorIndex.clear();
        if (!embeddingGateway.isConfigured()) {
            logger.info("Embedding provider is not configured; semantic requests will use keyword search");
            return;
        }

        List<Product> products = productRepository.findAll();
        try {
            for (Product product : products) {
                vectorIndex.put(product.id(), embeddingGateway.embedText(catalogText(product)));
            }
        } catch (EmbeddingProviderException | VectorIndexException exception) {
            vectorIndex.clear();
            logger.warn("Catalog vector indexing failed; keyword search will be used", exception);
        }
    }

    private String catalogText(Product product) {
        return String.join(" ",
                product.name(),
                product.description(),
                product.tags().stream().collect(Collectors.joining(" ")));
    }
}
