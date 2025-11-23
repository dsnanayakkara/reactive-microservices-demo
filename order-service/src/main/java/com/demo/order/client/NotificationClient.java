package com.demo.order.client;

import com.demo.order.dto.NotificationRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationClient {

    private final WebClient notificationWebClient;

    public Mono<Void> sendNotification(NotificationRequest request) {
        log.info("Sending notification for order: {}", request.getOrderId());

        return notificationWebClient.post()
                .uri("/api/notifications")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Void.class)
                .timeout(Duration.ofSeconds(5))
                .doOnSuccess(v -> log.info("Notification sent successfully for order: {}", request.getOrderId()))
                .doOnError(error -> log.error("Error sending notification: {}", error.getMessage()))
                .onErrorResume(error -> {
                    log.error("Failed to send notification, but continuing: {}", error.getMessage());
                    return Mono.empty();
                });
    }
}
