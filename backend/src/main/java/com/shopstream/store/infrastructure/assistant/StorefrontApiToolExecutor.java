package com.shopstream.store.infrastructure.assistant;

import com.shopstream.store.api.dto.CreateOrderRequest;
import com.shopstream.store.api.dto.RelatedItemType;
import com.shopstream.store.application.service.OrderService;
import com.shopstream.store.application.service.ProductService;
import com.shopstream.store.application.service.RelatedItemsService;
import com.shopstream.store.application.service.SemanticSearchService;
import com.shopstream.store.application.port.AssistantToolExecutor;
import com.shopstream.store.domain.exception.InvalidRequestException;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class StorefrontApiToolExecutor implements AssistantToolExecutor {
    private final ProductService productService;
    private final SemanticSearchService semanticSearchService;
    private final RelatedItemsService relatedItemsService;
    private final OrderService orderService;

    public StorefrontApiToolExecutor(
            ProductService productService,
            SemanticSearchService semanticSearchService,
            RelatedItemsService relatedItemsService,
            OrderService orderService) {
        this.productService = productService;
        this.semanticSearchService = semanticSearchService;
        this.relatedItemsService = relatedItemsService;
        this.orderService = orderService;
    }

    @Override
    public Map<String, Object> execute(String toolName, Map<String, Object> arguments) {
        Map<String, Object> args = arguments == null ? Map.of() : arguments;
        return switch (toolName) {
            case "searchProducts" -> {
                var result = semanticSearchService.search(
                        requiredString(args, "query"),
                        optionalInteger(args, "limit", 5));
                yield Map.of(
                        "query", result.query(),
                        "searchMode", result.searchMode().name(),
                        "results", result.results().stream()
                                .map(item -> item.product())
                                .toList());
            }
            case "getProduct" -> Map.of("product", productService.getProduct(requiredString(args, "productId")));
            case "getRelatedItems" -> {
                RelatedItemType type;
                try {
                    type = RelatedItemType.valueOf(requiredString(args, "type").toUpperCase(java.util.Locale.ROOT));
                } catch (IllegalArgumentException exception) {
                    throw new InvalidRequestException("Related item type must be SIMILAR or COMPLEMENT");
                }
                yield Map.of(
                        "productId", requiredString(args, "productId"),
                        "items", relatedItemsService.findRelated(requiredString(args, "productId"), type));
            }
            case "placeOrder" -> {
                Object value = args.get("request");
                if (!(value instanceof CreateOrderRequest request)) {
                    throw new InvalidRequestException("placeOrder requires a valid order request");
                }
                yield Map.of("order", orderService.placeOrder(request, null));
            }
            case "getOrder" -> Map.of("order", orderService.getOrder(requiredString(args, "orderNumber")));
            default -> throw new InvalidRequestException("Unknown assistant tool: " + toolName);
        };
    }

    private String requiredString(Map<String, Object> arguments, String key) {
        Object value = arguments.get(key);
        if (!(value instanceof String text) || text.isBlank()) {
            throw new InvalidRequestException("Assistant tool argument '" + key + "' is required");
        }
        return text.trim();
    }

    private Integer optionalInteger(Map<String, Object> arguments, String key, int defaultValue) {
        Object value = arguments.get(key);
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        throw new InvalidRequestException("Assistant tool argument '" + key + "' must be a number");
    }
}
