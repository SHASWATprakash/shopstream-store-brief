package com.shopstream.store.controller;

import com.shopstream.store.api.error.GlobalExceptionHandler;
import com.shopstream.store.domain.exception.InsufficientStockException;
import com.shopstream.store.domain.exception.InvalidRequestException;
import com.shopstream.store.domain.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class StorefrontApiIntegrationTest {
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ExceptionTestController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void formatsBadRequestAsConsistentJson() throws Exception {
        mockMvc.perform(get("/test-errors/bad-request"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/test-errors/bad-request"));
    }

    @Test
    void formatsNotFoundAsConsistentJson() throws Exception {
        mockMvc.perform(get("/test-errors/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void formatsConflictAsConsistentJson() throws Exception {
        mockMvc.perform(get("/test-errors/conflict"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"));
    }

    @Test
    void formatsUnexpectedErrorsAsSafeInternalServerErrors() throws Exception {
        mockMvc.perform(get("/test-errors/internal-error"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred. Please try again."))
                .andExpect(jsonPath("$.path").value("/test-errors/internal-error"));
    }

    @Test
    void doesNotMapUnexpectedIllegalArgumentExceptionsToBadRequest() throws Exception {
        mockMvc.perform(get("/test-errors/programming-error"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred. Please try again."));
    }

    @RestController
    static class ExceptionTestController {
        @GetMapping("/test-errors/bad-request")
        void badRequest() {
            throw new InvalidRequestException("Invalid input");
        }

        @GetMapping("/test-errors/not-found")
        void notFound() {
            throw new ResourceNotFoundException("Missing resource");
        }

        @GetMapping("/test-errors/conflict")
        void conflict() {
            throw new InsufficientStockException("Not enough stock");
        }

        @GetMapping("/test-errors/internal-error")
        void internalError() {
            throw new IllegalStateException("Sensitive database failure");
        }

        @GetMapping("/test-errors/programming-error")
        void programmingError() {
            throw new IllegalArgumentException("Unexpected internal state");
        }
    }
}
