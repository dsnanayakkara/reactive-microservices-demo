package com.demo.order.service;

import com.demo.order.client.NotificationClient;
import com.demo.order.client.ProductClient;
import com.demo.order.dto.*;
import com.demo.order.exception.OrderNotFoundException;
import com.demo.order.exception.ProductValidationException;
import com.demo.order.model.Order;
import com.demo.order.model.OrderItem;
import com.demo.order.model.OrderStatus;
import com.demo.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final NotificationClient notificationClient;

    public Mono<OrderResponse> createOrder(OrderRequest request) {
        log.info("Creating order for customer: {}", request.getCustomerId());

        return validateAndBuildOrderItems(request.getItems())
                .collectList()
                .flatMap(orderItems -> {
                    if (orderItems.isEmpty()) {
                        return Mono.error(new ProductValidationException("No valid products in order"));
                    }

                    Order order = new Order();
                    order.setCustomerId(request.getCustomerId());
                    order.setCustomerEmail(request.getCustomerEmail());
                    order.setItems(orderItems);
                    order.setTotalAmount(calculateTotalAmount(orderItems));
                    order.setStatus(OrderStatus.PENDING);
                    order.setCreatedAt(LocalDateTime.now());
                    order.setUpdatedAt(LocalDateTime.now());

                    return orderRepository.save(order);
                })
                .flatMap(savedOrder -> {
                    log.info("Order created with id: {}", savedOrder.getId());
                    return sendOrderNotification(savedOrder, "ORDER_CREATED")
                            .thenReturn(savedOrder);
                })
                .map(this::mapToResponse)
                .doOnSuccess(order -> log.info("Order creation completed: {}", order.getId()))
                .doOnError(error -> log.error("Error creating order: {}", error.getMessage()));
    }

    private Flux<OrderItem> validateAndBuildOrderItems(List<OrderItemRequest> itemRequests) {
        return Flux.fromIterable(itemRequests)
                .flatMap(itemRequest ->
                        productClient.getProductById(itemRequest.getProductId())
                                .flatMap(product -> {
                                    if (product.getStock() < itemRequest.getQuantity()) {
                                        log.warn("Insufficient stock for product {}: requested={}, available={}",
                                                product.getId(), itemRequest.getQuantity(), product.getStock());
                                        return Mono.error(new ProductValidationException(
                                                "Insufficient stock for product: " + product.getName()
                                        ));
                                    }

                                    OrderItem orderItem = new OrderItem();
                                    orderItem.setProductId(product.getId());
                                    orderItem.setProductName(product.getName());
                                    orderItem.setQuantity(itemRequest.getQuantity());
                                    orderItem.setPrice(product.getPrice());

                                    return Mono.just(orderItem);
                                })
                );
    }

    private BigDecimal calculateTotalAmount(List<OrderItem> items) {
        return items.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Mono<Void> sendOrderNotification(Order order, String notificationType) {
        NotificationRequest notificationRequest = NotificationRequest.builder()
                .customerId(order.getCustomerId())
                .customerEmail(order.getCustomerEmail())
                .orderId(order.getId())
                .type(notificationType)
                .build();

        return notificationClient.sendNotification(notificationRequest);
    }

    public Mono<OrderResponse> getOrderById(String id) {
        log.info("Fetching order with id: {}", id);

        return orderRepository.findById(id)
                .switchIfEmpty(Mono.error(new OrderNotFoundException(id)))
                .map(this::mapToResponse);
    }

    public Flux<OrderResponse> getAllOrders() {
        log.info("Fetching all orders");

        return orderRepository.findAll()
                .map(this::mapToResponse);
    }

    public Flux<OrderResponse> getOrdersByCustomerId(String customerId) {
        log.info("Fetching orders for customer: {}", customerId);

        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .map(this::mapToResponse);
    }

    public Mono<OrderResponse> updateOrderStatus(String id, OrderStatus newStatus) {
        log.info("Updating order {} status to: {}", id, newStatus);

        return orderRepository.findById(id)
                .switchIfEmpty(Mono.error(new OrderNotFoundException(id)))
                .flatMap(order -> {
                    order.setStatus(newStatus);
                    order.setUpdatedAt(LocalDateTime.now());
                    return orderRepository.save(order);
                })
                .flatMap(updatedOrder -> {
                    String notificationType = mapStatusToNotificationType(newStatus);
                    return sendOrderNotification(updatedOrder, notificationType)
                            .thenReturn(updatedOrder);
                })
                .map(this::mapToResponse)
                .doOnSuccess(order -> log.info("Order status updated: {}", order.getId()));
    }

    private String mapStatusToNotificationType(OrderStatus status) {
        return switch (status) {
            case CONFIRMED -> "ORDER_CONFIRMED";
            case SHIPPED -> "ORDER_SHIPPED";
            case DELIVERED -> "ORDER_DELIVERED";
            case CANCELLED -> "ORDER_CANCELLED";
            default -> "ORDER_CREATED";
        };
    }

    private OrderResponse mapToResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .customerId(order.getCustomerId())
                .customerEmail(order.getCustomerEmail())
                .items(order.getItems())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
