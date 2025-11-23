package com.demo.notification.controller;

import com.demo.notification.dto.NotificationRequest;
import com.demo.notification.dto.NotificationResponse;
import com.demo.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<NotificationResponse> sendNotification(@Valid @RequestBody NotificationRequest request) {
        log.info("REST request to send notification for order: {}", request.getOrderId());
        return notificationService.sendNotification(request);
    }

    @GetMapping("/{id}")
    public Mono<NotificationResponse> getNotificationById(@PathVariable String id) {
        log.info("REST request to get notification: {}", id);
        return notificationService.getNotificationById(id);
    }

    @GetMapping("/customer/{customerId}")
    public Flux<NotificationResponse> getNotificationsByCustomerId(@PathVariable String customerId) {
        log.info("REST request to get notifications for customer: {}", customerId);
        return notificationService.getNotificationsByCustomerId(customerId);
    }

    @GetMapping("/order/{orderId}")
    public Flux<NotificationResponse> getNotificationsByOrderId(@PathVariable String orderId) {
        log.info("REST request to get notifications for order: {}", orderId);
        return notificationService.getNotificationsByOrderId(orderId);
    }

    @GetMapping
    public Flux<NotificationResponse> getAllNotifications() {
        log.info("REST request to get all notifications");
        return notificationService.getAllNotifications();
    }
}
