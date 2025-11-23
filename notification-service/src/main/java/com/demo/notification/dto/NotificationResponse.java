package com.demo.notification.dto;

import com.demo.notification.model.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

    private String id;
    private String customerId;
    private String customerEmail;
    private String orderId;
    private NotificationType type;
    private String message;
    private LocalDateTime sentAt;
}
