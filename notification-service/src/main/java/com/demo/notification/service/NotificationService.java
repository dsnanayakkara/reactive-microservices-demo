package com.demo.notification.service;

import com.demo.notification.dto.NotificationRequest;
import com.demo.notification.dto.NotificationResponse;
import com.demo.notification.exception.NotificationNotFoundException;
import com.demo.notification.model.Notification;
import com.demo.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public Mono<NotificationResponse> sendNotification(NotificationRequest request) {
        log.info("Sending notification to customer: {}", request.getCustomerId());

        Notification notification = new Notification();
        notification.setCustomerId(request.getCustomerId());
        notification.setCustomerEmail(request.getCustomerEmail());
        notification.setOrderId(request.getOrderId());
        notification.setType(request.getType());
        notification.setMessage(generateMessage(request));
        notification.setSentAt(LocalDateTime.now());

        return notificationRepository.save(notification)
                .doOnSuccess(n -> {
                    log.info("Notification sent successfully: {}", n.getId());
                    simulateNotificationSending(n);
                })
                .map(this::mapToResponse);
    }

    public Mono<NotificationResponse> getNotificationById(String id) {
        log.info("Fetching notification with id: {}", id);

        return notificationRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotificationNotFoundException(id)))
                .map(this::mapToResponse);
    }

    public Flux<NotificationResponse> getNotificationsByCustomerId(String customerId) {
        log.info("Fetching notifications for customer: {}", customerId);

        return notificationRepository.findByCustomerIdOrderBySentAtDesc(customerId)
                .map(this::mapToResponse);
    }

    public Flux<NotificationResponse> getNotificationsByOrderId(String orderId) {
        log.info("Fetching notifications for order: {}", orderId);

        return notificationRepository.findByOrderId(orderId)
                .map(this::mapToResponse);
    }

    public Flux<NotificationResponse> getAllNotifications() {
        log.info("Fetching all notifications");

        return notificationRepository.findAll()
                .map(this::mapToResponse);
    }

    private String generateMessage(NotificationRequest request) {
        if (request.getMessage() != null && !request.getMessage().isEmpty()) {
            return request.getMessage();
        }

        return switch (request.getType()) {
            case ORDER_CREATED -> String.format(
                    "Your order %s has been created successfully. We'll notify you when it's confirmed.",
                    request.getOrderId()
            );
            case ORDER_CONFIRMED -> String.format(
                    "Great news! Your order %s has been confirmed and is being prepared.",
                    request.getOrderId()
            );
            case ORDER_SHIPPED -> String.format(
                    "Your order %s has been shipped and is on its way to you!",
                    request.getOrderId()
            );
            case ORDER_DELIVERED -> String.format(
                    "Your order %s has been delivered. Thank you for shopping with us!",
                    request.getOrderId()
            );
            case ORDER_CANCELLED -> String.format(
                    "Your order %s has been cancelled. If you have any questions, please contact support.",
                    request.getOrderId()
            );
        };
    }

    private void simulateNotificationSending(Notification notification) {
        // Simulate sending email/SMS
        log.info("📧 [SIMULATED] Email sent to: {} | Subject: {} | Message: {}",
                notification.getCustomerEmail(),
                notification.getType(),
                notification.getMessage()
        );
    }

    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .customerId(notification.getCustomerId())
                .customerEmail(notification.getCustomerEmail())
                .orderId(notification.getOrderId())
                .type(notification.getType())
                .message(notification.getMessage())
                .sentAt(notification.getSentAt())
                .build();
    }
}
