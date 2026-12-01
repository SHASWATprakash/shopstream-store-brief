package com.shopstream.store.application.policy;

import com.shopstream.store.api.dto.CreateOrderRequest;
import com.shopstream.store.domain.exception.InvalidRequestException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Component
public class OrderValidationPolicy {
    private final Validator validator;

    public OrderValidationPolicy(Validator validator) {
        this.validator = validator;
    }

    public String normalizeCustomerEmail(String email) {
        String normalizedEmail = email == null ? null : email.trim();
        Set<ConstraintViolation<EmailValue>> violations = validator.validate(new EmailValue(normalizedEmail));
        if (!violations.isEmpty()) {
            throw new InvalidRequestException("customerEmail must be a valid email address");
        }
        return normalizedEmail.toLowerCase(Locale.ROOT);
    }

    public Map<String, Integer> mergeLines(CreateOrderRequest request) {
        if (request.lines() == null || request.lines().isEmpty()) {
            throw new InvalidRequestException("Order must contain at least one line");
        }
        Map<String, Integer> merged = new LinkedHashMap<>();
        try {
            for (CreateOrderRequest.LineItem line : request.lines()) {
                if (line == null || line.productId() == null || line.productId().isBlank() || line.quantity() <= 0) {
                    throw new InvalidRequestException("Each order line requires a product ID and positive quantity");
                }
                String productId = line.productId().trim();
                merged.merge(productId, line.quantity(), Math::addExact);
            }
        } catch (ArithmeticException exception) {
            throw new InvalidRequestException("Merged product quantity exceeds the supported range");
        }
        return merged;
    }

    private record EmailValue(
            @NotBlank @Email @Size(max = 254) String value) {
    }
}
