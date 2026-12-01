package com.shopstream.store.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SearchAndRelatedApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void semanticEndpointFallsBackToRankedKeywordResultsWhenProviderIsUnconfigured() throws Exception {
        mockMvc.perform(post("/api/search/semantic")
                        .contentType("application/json")
                        .content("""
                                {"query":"wireless listening for commuting","limit":10}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.searchMode").value("KEYWORD_FALLBACK"))
                .andExpect(jsonPath("$.results[0].product.id").value("PRD-001"))
                .andExpect(jsonPath("$.results[0].rank").value(1));

        mockMvc.perform(post("/api/search/semantic")
                        .contentType("application/json")
                        .content("""
                                {"query":"gift for someone who runs","limit":10}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results[0].product.id").value("PRD-004"));

        mockMvc.perform(post("/api/search/semantic")
                        .contentType("application/json")
                        .content("""
                                {"query":"morning coffee ritual","limit":10}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results[0].product.id").value("PRD-005"));
    }

    @Test
    void rejectsBlankOversizedAndInvalidSearchRequests() throws Exception {
        mockMvc.perform(post("/api/search/semantic")
                        .contentType("application/json")
                        .content("""
                                {"query":"   "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(post("/api/search/semantic")
                        .contentType("application/json")
                        .content("{\"query\":\"" + "x".repeat(301) + "\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/search/semantic")
                        .contentType("application/json")
                        .content("""
                                {"query":"coffee","limit":0}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void complementRelatedItemsIncludePortableChargerAndExcludeSource() throws Exception {
        mockMvc.perform(get("/api/products/PRD-001/related").param("type", "COMPLEMENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[*].productId", hasItem("PRD-007")))
                .andExpect(jsonPath("$[*].productId", not(hasItem("PRD-001"))))
                .andExpect(jsonPath("$[0].name").value("Portable Charger 20K"))
                .andExpect(jsonPath("$[0].reason").isNotEmpty());
    }

    @Test
    void similarRelatedItemsAreDistinctAndInvalidTypesAndMissingProductsAreHandled() throws Exception {
        mockMvc.perform(get("/api/products/PRD-001/related").param("type", "SIMILAR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[*].productId", not(hasItem("PRD-001"))));

        mockMvc.perform(get("/api/products/PRD-001/related").param("type", "UNKNOWN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/products/PRD-MISSING/related").param("type", "SIMILAR"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
