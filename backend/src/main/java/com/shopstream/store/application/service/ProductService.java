package com.shopstream.store.application.service;

import com.shopstream.store.api.dto.ProductResponse;
import com.shopstream.store.api.mapper.StorefrontMapper;
import com.shopstream.store.domain.exception.InvalidRequestException;
import com.shopstream.store.domain.exception.ResourceNotFoundException;
import com.shopstream.store.domain.model.Product;
import com.shopstream.store.domain.model.ProductCategory;
import com.shopstream.store.domain.repository.ProductRepository;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final StorefrontMapper storefrontMapper;

    public ProductService(ProductRepository productRepository, StorefrontMapper storefrontMapper) {
        this.productRepository = productRepository;
        this.storefrontMapper = storefrontMapper;
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> findProducts(String category, String query, int requestedPage, int requestedSize) {
        ProductCategory productCategory = parseCategory(category);
        int page = Math.max(0, requestedPage);
        int size = Math.min(Math.max(1, requestedSize), 100);
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());

        Specification<Product> specification = Specification.allOf();
        if (productCategory != null) {
            specification = specification.and((root, criteriaQuery, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("category"), productCategory));
        }
        if (query != null && !query.isBlank()) {
            String pattern = "%" + query.trim().toLowerCase(Locale.ROOT) + "%";
            specification = specification.and((root, criteriaQuery, criteriaBuilder) -> {
                var tags = root.<Product, String>joinList("tags", JoinType.LEFT);
                criteriaQuery.distinct(true);
                return criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), pattern),
                        criteriaBuilder.like(criteriaBuilder.lower(tags), pattern));
            });
        }

        return productRepository.findAll(specification, pageable).map(storefrontMapper::toProductResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(String id) {
        return productRepository.findById(id)
                .map(storefrontMapper::toProductResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    private ProductCategory parseCategory(String category) {
        if (category == null || category.isBlank()) {
            return null;
        }
        try {
            return ProductCategory.valueOf(category.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new InvalidRequestException("Invalid product category: " + category);
        }
    }

}
