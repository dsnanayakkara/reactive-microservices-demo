package com.demo.notification.repository;

import com.demo.notification.model.Notification;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface NotificationRepository extends ReactiveMongoRepository<Notification, String> {

    Flux<Notification> findByCustomerId(String customerId);

    Flux<Notification> findByOrderId(String orderId);

    Flux<Notification> findByCustomerIdOrderBySentAtDesc(String customerId);
}
