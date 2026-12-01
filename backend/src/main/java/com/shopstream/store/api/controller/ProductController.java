package com.shopstream.store.api.controller;

import com.shopstream.store.api.dto.ProductPageResponse;
import com.shopstream.store.api.dto.ProductResponse;
import com.shopstream.store.api.dto.RelatedItemResponse;
import com.shopstream.store.api.dto.RelatedItemType;
import com.shopstream.store.application.service.ProductService;
import com.shopstream.store.application.service.RelatedItemsService;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;
    private final RelatedItemsService relatedItemsService;

    public ProductController(ProductService productService, RelatedItemsService relatedItemsService) {
        this.productService = productService;
        this.relatedItemsService = relatedItemsService;
    }

    @GetMapping
    public ProductPageResponse getProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false, name = "q") String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        Page<ProductResponse> products = productService.findProducts(category, query, page, size);
        return new ProductPageResponse(
                products.getContent(),
                products.getNumber(),
                products.getSize(),
                products.getTotalElements(),
                products.getTotalPages());
    }

    @GetMapping("/{id}")
    public ProductResponse getProduct(@PathVariable String id) {
        return productService.getProduct(id);
    }

    @GetMapping("/{id}/related")
    public List<RelatedItemResponse> getRelatedItems(
            @PathVariable String id,
            @RequestParam(defaultValue = "SIMILAR") RelatedItemType type) {
        return relatedItemsService.findRelated(id, type);
    }
}
