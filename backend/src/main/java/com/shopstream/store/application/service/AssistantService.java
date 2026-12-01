package com.shopstream.store.application.service;

import com.shopstream.store.api.dto.AssistantToolCall;
import com.shopstream.store.api.dto.ChatRequest;
import com.shopstream.store.api.dto.ChatResponse;
import com.shopstream.store.api.dto.CreateOrderRequest;
import com.shopstream.store.api.dto.OrderResponse;
import com.shopstream.store.api.dto.ProductResponse;
import com.shopstream.store.api.dto.RelatedItemResponse;
import com.shopstream.store.application.port.AssistantToolExecutor;
import com.shopstream.store.domain.exception.InsufficientStockException;
import com.shopstream.store.domain.exception.InvalidRequestException;
import com.shopstream.store.domain.exception.OrderConflictException;
import com.shopstream.store.domain.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AssistantService {
    private static final Pattern PRODUCT_ID_PATTERN = Pattern.compile("\\bPRD-[A-Z0-9-]+\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern ORDER_NUMBER_PATTERN = Pattern.compile("\\bSS-\\d{14}-[A-F0-9]{12}\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern CONFIRMATION_PATTERN = Pattern.compile(
            "^(yes|yes,? please|confirm|confirmed|i confirm|please proceed|proceed|go ahead|place the order|do it)[.! ]*$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern ORDER_INTENT_PATTERN = Pattern.compile(
            "\\b(order|buy|purchase|checkout|place an order)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern RELATED_INTENT_PATTERN = Pattern.compile(
            "\\b(related|similar|complement|goes with|pair with)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern COMPLEMENT_INTENT_PATTERN = Pattern.compile(
            "\\b(complement|goes with|pair with)\\b", Pattern.CASE_INSENSITIVE);

    private final AssistantToolExecutor assistantToolExecutor;

    public AssistantService(AssistantToolExecutor assistantToolExecutor) {
        this.assistantToolExecutor = assistantToolExecutor;
    }

    public ChatResponse chat(ChatRequest request) {
        List<AssistantToolCall> calls = new ArrayList<>();
        List<ProductResponse> referencedProducts = new ArrayList<>();
        try {
            return handleRequest(request, calls, referencedProducts);
        } catch (ResourceNotFoundException exception) {
            return response("I couldn't find that item. " + exception.getMessage(), calls, referencedProducts, false, null);
        } catch (InsufficientStockException | OrderConflictException exception) {
            return response("I couldn't place that order: " + exception.getMessage(), calls, referencedProducts, false, null);
        } catch (InvalidRequestException exception) {
            return response("I couldn't complete that request: " + exception.getMessage(), calls, referencedProducts, false, null);
        }
    }

    private ChatResponse handleRequest(
            ChatRequest request,
            List<AssistantToolCall> calls,
            List<ProductResponse> referencedProducts) {
        if (request.pendingOrder() != null) {
            if (Boolean.TRUE.equals(request.confirmed()) || isExplicitConfirmation(request.message())) {
                OrderResponse order = placeOrder(request.pendingOrder(), calls);
                return response("Order placed successfully. Your order number is " + order.orderNumber() + ".",
                        calls, referencedProducts, false, order);
            }
            return prepareConfirmation(request.pendingOrder(), calls, referencedProducts);
        }

        if (Boolean.TRUE.equals(request.confirmed())) {
            return response("Please provide the customer email and product lines to place the confirmed order.",
                    calls, referencedProducts, true, null);
        }

        Matcher orderNumber = ORDER_NUMBER_PATTERN.matcher(request.message());
        if (orderNumber.find()) {
            String id = orderNumber.group().toUpperCase(Locale.ROOT);
            OrderResponse order = getOrder(id, calls);
            return response("Order " + order.orderNumber() + " is " + order.status()
                    + " with a subtotal of $" + order.subtotal().toPlainString() + ".",
                    calls, referencedProducts, false, order);
        }

        if (ORDER_INTENT_PATTERN.matcher(request.message()).find()) {
            return response("I can help place an order. Provide a customer email and product IDs with quantities, "
                    + "then explicitly confirm the order before I submit it.", calls, referencedProducts, true, null);
        }

        if (RELATED_INTENT_PATTERN.matcher(request.message()).find()) {
            return handleRelatedRequest(request.message(), calls, referencedProducts);
        }

        Matcher productId = PRODUCT_ID_PATTERN.matcher(request.message());
        if (productId.find()) {
            ProductResponse product = getProduct(productId.group().toUpperCase(Locale.ROOT), calls);
            referencedProducts.add(product);
            return response(productSummary(product), calls, referencedProducts, false, null);
        }

        return handleSearch(request.message(), calls, referencedProducts);
    }

    private ChatResponse prepareConfirmation(
            CreateOrderRequest pendingOrder,
            List<AssistantToolCall> calls,
            List<ProductResponse> referencedProducts) {
        Map<String, ProductResponse> productsById = new LinkedHashMap<>();
        for (CreateOrderRequest.LineItem line : pendingOrder.lines()) {
            if (!productsById.containsKey(line.productId())) {
                ProductResponse product = getProduct(line.productId(), calls);
                productsById.put(line.productId(), product);
                referencedProducts.add(product);
            }
        }
        StringBuilder reply = new StringBuilder("Please confirm this order for ")
                .append(pendingOrder.customerEmail()).append(": ");
        String lines = pendingOrder.lines().stream()
                .map(line -> {
                    ProductResponse product = productsById.get(line.productId());
                    return line.quantity() + " × " + product.name() + " at $"
                            + product.price().toPlainString() + " each";
                })
                .reduce((left, right) -> left + "; " + right)
                .orElseThrow();
        reply.append(lines).append(". Reply \"yes\" or send confirmed: true to place it.");
        return response(reply.toString(), calls, referencedProducts, true, null);
    }

    private ChatResponse handleSearch(
            String query,
            List<AssistantToolCall> calls,
            List<ProductResponse> referencedProducts) {
        Map<String, Object> arguments = Map.of("query", query, "limit", 5);
        Map<String, Object> result = execute("searchProducts", arguments, calls);
        List<ProductResponse> products = productResults(result.get("results"));
        referencedProducts.addAll(products);
        if (products.isEmpty()) {
            return response("I couldn't find matching products in the catalog.", calls, referencedProducts, false, null);
        }
        String summary = products.stream()
                .map(this::productSummary)
                .reduce((left, right) -> left + "\n" + right)
                .orElse("");
        return response("Here are matching products from the catalog:\n" + summary,
                calls, referencedProducts, false, null);
    }

    private ChatResponse handleRelatedRequest(
            String message,
            List<AssistantToolCall> calls,
            List<ProductResponse> referencedProducts) {
        Matcher productId = PRODUCT_ID_PATTERN.matcher(message);
        String sourceId;
        if (productId.find()) {
            sourceId = productId.group().toUpperCase(Locale.ROOT);
            referencedProducts.add(getProduct(sourceId, calls));
        } else {
            Map<String, Object> search = execute(
                    "searchProducts", Map.of("query", message, "limit", 1), calls);
            List<ProductResponse> matches = productResults(search.get("results"));
            if (matches.isEmpty()) {
                return response("I couldn't find a catalog product to use for related-item recommendations.",
                        calls, referencedProducts, false, null);
            }
            ProductResponse source = matches.get(0);
            sourceId = source.id();
            referencedProducts.add(source);
        }

        String type = COMPLEMENT_INTENT_PATTERN.matcher(message).find() ? "COMPLEMENT" : "SIMILAR";
        Map<String, Object> result = execute("getRelatedItems",
                Map.of("productId", sourceId, "type", type), calls);
        List<RelatedItemResponse> relatedItems = relatedItemResults(result.get("items"));
        if (relatedItems.isEmpty()) {
            return response("There are no related catalog items available right now.",
                    calls, referencedProducts, false, null);
        }
        String summary = relatedItems.stream()
                .map(item -> item.name() + " ($" + item.price().toPlainString() + "): " + item.reason())
                .reduce((left, right) -> left + "\n" + right)
                .orElse("");
        return response("Here are " + type.toLowerCase(Locale.ROOT) + " items:\n" + summary,
                calls, referencedProducts, false, null);
    }

    private ProductResponse getProduct(String productId, List<AssistantToolCall> calls) {
        Map<String, Object> result = execute("getProduct", Map.of("productId", productId), calls);
        Object product = result.get("product");
        if (product instanceof ProductResponse response) {
            return response;
        }
        throw new IllegalStateException("getProduct tool returned an unexpected result");
    }

    private OrderResponse placeOrder(CreateOrderRequest request, List<AssistantToolCall> calls) {
        Map<String, Object> result = execute("placeOrder", Map.of("request", request), calls);
        Object order = result.get("order");
        if (order instanceof OrderResponse response) {
            return response;
        }
        throw new IllegalStateException("placeOrder tool returned an unexpected result");
    }

    private OrderResponse getOrder(String orderNumber, List<AssistantToolCall> calls) {
        Map<String, Object> result = execute("getOrder", Map.of("orderNumber", orderNumber), calls);
        Object order = result.get("order");
        if (order instanceof OrderResponse response) {
            return response;
        }
        throw new IllegalStateException("getOrder tool returned an unexpected result");
    }

    private Map<String, Object> execute(
            String toolName,
            Map<String, Object> arguments,
            List<AssistantToolCall> calls) {
        calls.add(new AssistantToolCall(toolName, arguments));
        return assistantToolExecutor.execute(toolName, arguments);
    }

    private List<ProductResponse> productResults(Object value) {
        if (!(value instanceof List<?> results)) {
            throw new IllegalStateException("searchProducts tool returned an unexpected result");
        }
        return results.stream()
                .filter(ProductResponse.class::isInstance)
                .map(ProductResponse.class::cast)
                .toList();
    }

    private List<RelatedItemResponse> relatedItemResults(Object value) {
        if (!(value instanceof List<?> results)) {
            throw new IllegalStateException("getRelatedItems tool returned an unexpected result");
        }
        return results.stream()
                .filter(RelatedItemResponse.class::isInstance)
                .map(RelatedItemResponse.class::cast)
                .toList();
    }

    private String productSummary(ProductResponse product) {
        return product.name() + " (" + product.id() + ") — $"
                + product.price().toPlainString() + ", stock " + product.stockLevel()
                + ", status " + product.status() + ".";
    }

    private boolean isExplicitConfirmation(String message) {
        return CONFIRMATION_PATTERN.matcher(message.trim()).matches();
    }

    private ChatResponse response(
            String reply,
            List<AssistantToolCall> calls,
            List<ProductResponse> products,
            boolean pendingConfirmation,
            OrderResponse order) {
        return new ChatResponse(reply, List.copyOf(calls), List.copyOf(products), pendingConfirmation, order);
    }
}
