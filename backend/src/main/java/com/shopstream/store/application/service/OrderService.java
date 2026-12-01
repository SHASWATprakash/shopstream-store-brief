package com.shopstream.store.application.service;

import com.shopstream.store.api.dto.CreateOrderRequest;
import com.shopstream.store.api.dto.OrderResponse;
import com.shopstream.store.api.mapper.StorefrontMapper;
import com.shopstream.store.application.policy.OrderValidationPolicy;
import com.shopstream.store.application.policy.StockAndPricingPolicy;
import com.shopstream.store.domain.exception.InvalidRequestException;
import com.shopstream.store.domain.exception.OrderConflictException;
import com.shopstream.store.domain.exception.ResourceNotFoundException;
import com.shopstream.store.domain.model.IdempotencyRecord;
import com.shopstream.store.domain.model.Order;
import com.shopstream.store.domain.model.OrderLine;
import com.shopstream.store.domain.model.OrderStatus;
import com.shopstream.store.domain.model.Product;
import com.shopstream.store.domain.repository.IdempotencyRecordRepository;
import com.shopstream.store.domain.repository.OrderRepository;
import com.shopstream.store.domain.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class OrderService {
    private static final DateTimeFormatter ORDER_NUMBER_TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss").withZone(ZoneOffset.UTC);

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final IdempotencyRecordRepository idempotencyRecordRepository;
    private final StockAndPricingPolicy stockAndPricingPolicy;
    private final OrderValidationPolicy orderValidationPolicy;
    private final StorefrontMapper storefrontMapper;

    public OrderService(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            IdempotencyRecordRepository idempotencyRecordRepository,
            StockAndPricingPolicy stockAndPricingPolicy,
            OrderValidationPolicy orderValidationPolicy,
            StorefrontMapper storefrontMapper) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.idempotencyRecordRepository = idempotencyRecordRepository;
        this.stockAndPricingPolicy = stockAndPricingPolicy;
        this.orderValidationPolicy = orderValidationPolicy;
        this.storefrontMapper = storefrontMapper;
    }

    @Transactional
    public OrderResponse placeOrder(CreateOrderRequest request, String idempotencyKey) {
        String customerEmail = orderValidationPolicy.normalizeCustomerEmail(request.customerEmail());
        Map<String, Integer> mergedLines = orderValidationPolicy.mergeLines(request);
        String requestHash = requestHash(customerEmail, mergedLines);
        String normalizedKey = normalizeIdempotencyKey(idempotencyKey);

        if (normalizedKey != null) {
            var existingRecord = idempotencyRecordRepository.findById(normalizedKey);
            if (existingRecord.isPresent()) {
                IdempotencyRecord record = existingRecord.get();
                if (!record.requestHash().equals(requestHash)) {
                    throw new OrderConflictException("Idempotency-Key was already used with a different order payload");
                }
                Order existingOrder = orderRepository.findById(record.orderNumber())
                        .orElseThrow(() -> new IllegalStateException("Idempotency record refers to a missing order"));
                return storefrontMapper.toOrderResponse(existingOrder);
            }
        }

        Map<String, Product> productsById = lockProducts(mergedLines);
        List<PreparedLine> preparedLines = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (Map.Entry<String, Integer> line : mergedLines.entrySet()) {
            Product product = productsById.get(line.getKey());
            BigDecimal lineTotal = stockAndPricingPolicy.lineTotal(product, line.getValue());
            preparedLines.add(new PreparedLine(product, line.getValue(), product.price()));
            subtotal = subtotal.add(lineTotal);
        }

        List<OrderLine> orderLines = preparedLines.stream()
                .map(line -> new OrderLine(line.product(), line.quantity(), line.unitPrice()))
                .toList();
        Order order = new Order(
                generateOrderNumber(),
                customerEmail,
                orderLines,
                subtotal,
                OrderStatus.PLACED,
                Instant.now());

        preparedLines.forEach(line -> line.product().decrementStock(line.quantity()));
        Order savedOrder = orderRepository.save(order);
        if (normalizedKey != null) {
            idempotencyRecordRepository.save(new IdempotencyRecord(
                    normalizedKey,
                    savedOrder.orderNumber(),
                    requestHash,
                    Instant.now()));
        }
        return storefrontMapper.toOrderResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(String orderId) {
        Order order = orderRepository.findById(orderId)
                .or(() -> orderRepository.findByOrderNumber(orderId))
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        return storefrontMapper.toOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findOrdersByCustomerEmail(String customerEmail) {
        String normalizedEmail = orderValidationPolicy.normalizeCustomerEmail(customerEmail);
        return orderRepository.findByCustomerEmailIgnoreCaseOrderByCreatedAtDesc(normalizedEmail).stream()
                .map(storefrontMapper::toOrderResponse)
                .toList();
    }

    private Map<String, Product> lockProducts(Map<String, Integer> mergedLines) {
        Map<String, Product> productsById = new LinkedHashMap<>();
        mergedLines.keySet().stream().sorted().forEach(productId -> {
            Product product = productRepository.findByIdForUpdate(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
            productsById.put(productId, product);
        });
        return productsById;
    }

    private String normalizeIdempotencyKey(String key) {
        if (key == null) {
            return null;
        }
        String normalizedKey = key.trim();
        if (normalizedKey.isEmpty() || normalizedKey.length() > 128) {
            throw new InvalidRequestException("Idempotency-Key must contain between 1 and 128 characters");
        }
        return normalizedKey;
    }

    private String requestHash(String customerEmail, Map<String, Integer> mergedLines) {
        String canonicalPayload = customerEmail + "\n" + mergedLines.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .reduce((left, right) -> left + "\n" + right)
                .orElse("");
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(canonicalPayload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }

    private String generateOrderNumber() {
        String timestamp = ORDER_NUMBER_TIMESTAMP.format(Instant.now());
        String suffix = UUID.randomUUID().toString().substring(0, 12).toUpperCase(Locale.ROOT);
        return "SS-" + timestamp + "-" + suffix;
    }

    private record PreparedLine(Product product, int quantity, BigDecimal unitPrice) {
    }
}
