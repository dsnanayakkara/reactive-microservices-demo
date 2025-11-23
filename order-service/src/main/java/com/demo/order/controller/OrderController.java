package com.demo.order.controller;

import com.demo.order.dto.OrderRequest;
import com.demo.order.dto.OrderResponse;
import com.demo.order.model.OrderStatus;
import com.demo.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        log.info("REST request to create order for customer: {}", request.getCustomerId());
        return orderService.createOrder(request);
    }

    @GetMapping("/{id}")
    public Mono<OrderResponse> getOrderById(@PathVariable String id) {
        log.info("REST request to get order: {}", id);
        return orderService.getOrderById(id);
    }

    @GetMapping
    public Flux<OrderResponse> getAllOrders() {
        log.info("REST request to get all orders");
        return orderService.getAllOrders();
    }

    @GetMapping("/customer/{customerId}")
    public Flux<OrderResponse> getOrdersByCustomerId(@PathVariable String customerId) {
        log.info("REST request to get orders for customer: {}", customerId);
        return orderService.getOrdersByCustomerId(customerId);
    }

    @PutMapping("/{id}/status")
    public Mono<OrderResponse> updateOrderStatus(
            @PathVariable String id,
            @RequestParam OrderStatus status) {
        log.info("REST request to update order {} status to: {}", id, status);
        return orderService.updateOrderStatus(id, status);
    }
}
