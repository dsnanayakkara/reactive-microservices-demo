package com.demo.notification.exception;

public class NotificationNotFoundException extends RuntimeException {

    public NotificationNotFoundException(String id) {
        super("Notification not found with id: " + id);
    }

    public NotificationNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
