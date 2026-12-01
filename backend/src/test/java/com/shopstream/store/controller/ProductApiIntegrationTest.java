package com.shopstream.store.controller;

import com.shopstream.store.domain.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void loadsAllSixSeedProducts() throws Exception {
        assertEquals(6, productRepository.count());
        Set<String> productIds = productRepository.findAll().stream()
                .map(product -> product.id())
                .collect(Collectors.toSet());
        assertEquals(
                Set.of("PRD-001", "PRD-002", "PRD-004", "PRD-005", "PRD-007", "PRD-008"),
                productIds);

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(6))
                .andExpect(jsonPath("$.content", hasSize(6)));
    }

    @Test
    void paginatesProductResults() throws Exception {
        mockMvc.perform(get("/api/products").param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void filtersByCategoryAndKeywordAcrossNameAndTags() throws Exception {
        mockMvc.perform(get("/api/products").param("category", "electronics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3));

        mockMvc.perform(get("/api/products").param("q", "Earbuds"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("PRD-001"));

        mockMvc.perform(get("/api/products").param("q", "commute"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("PRD-001"));
    }

    @Test
    void returnsProductDetailsAndNotFoundForUnknownIds() throws Exception {
        mockMvc.perform(get("/api/products/PRD-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("SKU-ELEC-001"))
                .andExpect(jsonPath("$.name").value("Wireless Earbuds Pro"))
                .andExpect(jsonPath("$.stockLevel").value(45))
                .andExpect(jsonPath("$.tags", hasSize(3)));

        mockMvc.perform(get("/api/products/PRD-MISSING"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("PRD-MISSING")));
    }

    @Test
    void rejectsInvalidCategoryAndNonNumericPagingParameters() throws Exception {
        mockMvc.perform(get("/api/products").param("category", "ACCESSORIES"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("Invalid product category")));

        mockMvc.perform(get("/api/products").param("page", "first"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void clampsInvalidPageAndSizeValues() throws Exception {
        mockMvc.perform(get("/api/products").param("page", "-4").param("size", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.content", hasSize(1)));

        mockMvc.perform(get("/api/products").param("size", "500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100));
    }
}
