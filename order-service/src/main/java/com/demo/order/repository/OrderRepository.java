package com.demo.order.repository;

import com.demo.order.model.Order;
import com.demo.order.model.OrderStatus;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface OrderRepository extends ReactiveMongoRepository<Order, String> {

    Flux<Order> findByCustomerId(String customerId);

    Flux<Order> findByStatus(OrderStatus status);

    Flux<Order> findByCustomerIdOrderByCreatedAtDesc(String customerId);
}
