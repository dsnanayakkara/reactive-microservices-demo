# Reactive Microservices Demo - Design Document

## Project Overview

This project demonstrates reactive programming using Spring WebFlux in a microservices architecture. It implements a simple e-commerce order processing system with three microservices.

## Architecture

### System Architecture

```
┌─────────────┐
│   Client    │
└──────┬──────┘
       │
       ▼
┌─────────────────────────────────────────┐
│         API Gateway (Optional)          │
└────┬────────────────┬──────────────┬────┘
     │                │              │
     ▼                ▼              ▼
┌─────────┐    ┌──────────┐    ┌──────────────┐
│ Product │    │  Order   │    │ Notification │
│ Service │◄───│ Service  │───►│   Service    │
└────┬────┘    └────┬─────┘    └──────┬───────┘
     │              │                  │
     ▼              ▼                  ▼
┌─────────┐    ┌─────────┐    ┌──────────┐
│ MongoDB │    │ MongoDB │    │ MongoDB  │
└─────────┘    └─────────┘    └──────────┘
```

### Technology Stack

- **Framework:** Spring Boot 3.2+
- **Reactive Stack:** Spring WebFlux + Project Reactor
- **Database:** MongoDB (with Reactive MongoDB Driver)
- **Build Tool:** Maven
- **Containerization:** Docker & Docker Compose
- **Java Version:** 17 or 21

## Service Details

### 1. Product Service

**Port:** 8081
**Database:** product-db

**Responsibilities:**
- Manage product catalog
- CRUD operations on products
- Filter products by category
- Track inventory

**REST Endpoints:**

| Method | Endpoint | Description | Return Type |
|--------|----------|-------------|-------------|
| GET | `/api/products` | List all products | Flux<Product> |
| GET | `/api/products/{id}` | Get product by ID | Mono<Product> |
| POST | `/api/products` | Create new product | Mono<Product> |
| PUT | `/api/products/{id}` | Update product | Mono<Product> |
| DELETE | `/api/products/{id}` | Delete product | Mono<Void> |
| GET | `/api/products/category/{category}` | Get by category | Flux<Product> |
| GET | `/api/products/search?name={name}` | Search by name | Flux<Product> |

**Data Model:**
```java
public class Product {
    private String id;
    private String name;
    private String description;
    private BigDecimal price;
    private String category;
    private Integer stock;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### 2. Order Service

**Port:** 8082
**Database:** order-db

**Responsibilities:**
- Process customer orders
- Validate products via Product Service (reactive WebClient)
- Calculate order totals
- Trigger notifications
- Manage order lifecycle

**REST Endpoints:**

| Method | Endpoint | Description | Return Type |
|--------|----------|-------------|-------------|
| POST | `/api/orders` | Create order | Mono<Order> |
| GET | `/api/orders/{id}` | Get order by ID | Mono<Order> |
| GET | `/api/orders` | List orders (paginated) | Flux<Order> |
| GET | `/api/orders/customer/{customerId}` | Get customer orders | Flux<Order> |
| PUT | `/api/orders/{id}/status` | Update order status | Mono<Order> |

**Data Model:**
```java
public class Order {
    private String id;
    private String customerId;
    private String customerEmail;
    private List<OrderItem> items;
    private BigDecimal totalAmount;
    private OrderStatus status; // PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

public class OrderItem {
    private String productId;
    private String productName;
    private Integer quantity;
    private BigDecimal price;
}
```

**Business Logic:**
1. Receive order request
2. Validate products exist (call Product Service reactively)
3. Calculate total amount
4. Create order with PENDING status
5. Trigger notification (call Notification Service)
6. Return order confirmation

### 3. Notification Service

**Port:** 8083
**Database:** notification-db

**Responsibilities:**
- Send order notifications (simulated)
- Store notification history
- Support multiple notification types

**REST Endpoints:**

| Method | Endpoint | Description | Return Type |
|--------|----------|-------------|-------------|
| POST | `/api/notifications` | Send notification | Mono<Notification> |
| GET | `/api/notifications/{id}` | Get notification | Mono<Notification> |
| GET | `/api/notifications/customer/{customerId}` | Customer notifications | Flux<Notification> |
| GET | `/api/notifications/order/{orderId}` | Order notifications | Flux<Notification> |

**Data Model:**
```java
public class Notification {
    private String id;
    private String customerId;
    private String customerEmail;
    private String orderId;
    private NotificationType type; // ORDER_CREATED, ORDER_CONFIRMED, ORDER_SHIPPED, ORDER_DELIVERED
    private String message;
    private LocalDateTime sentAt;
}
```

## Reactive Patterns Demonstrated

### 1. Reactive Streams (Mono/Flux)
- **Mono:** Single value or empty (e.g., get product by ID)
- **Flux:** Stream of 0..N values (e.g., list all products)

### 2. Non-blocking I/O
- All database operations use reactive MongoDB driver
- HTTP calls use WebClient (non-blocking)
- No thread blocking in the entire pipeline

### 3. Backpressure
- Natural backpressure handling with Reactor
- Demonstrated in streaming endpoints

### 4. Reactive Composition
```java
// Example: Create order with product validation
public Mono<Order> createOrder(OrderRequest request) {
    return validateProducts(request.getItems())
        .flatMap(validatedItems -> calculateTotal(validatedItems))
        .flatMap(order -> orderRepository.save(order))
        .flatMap(savedOrder -> sendNotification(savedOrder)
            .thenReturn(savedOrder));
}
```

### 5. Error Handling
```java
productService.getProduct(id)
    .onErrorResume(e -> Mono.just(Product.getDefault()))
    .onErrorReturn(Product.empty());
```

### 6. WebClient for Inter-Service Communication
```java
webClient.get()
    .uri("/api/products/{id}", productId)
    .retrieve()
    .bodyToMono(Product.class);
```

## Project Structure

```
reactive-microservices-demo/
├── pom.xml (parent POM)
├── docker-compose.yml
├── README.md
├── DESIGN.md
├── IMPLEMENTATION_PLAN.md
│
├── product-service/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/demo/product/
│       │   │   ├── ProductServiceApplication.java
│       │   │   ├── controller/
│       │   │   │   └── ProductController.java
│       │   │   ├── service/
│       │   │   │   └── ProductService.java
│       │   │   ├── repository/
│       │   │   │   └── ProductRepository.java
│       │   │   ├── model/
│       │   │   │   └── Product.java
│       │   │   ├── dto/
│       │   │   │   ├── ProductRequest.java
│       │   │   │   └── ProductResponse.java
│       │   │   └── exception/
│       │   │       └── GlobalExceptionHandler.java
│       │   └── resources/
│       │       └── application.yml
│       └── test/
│
├── order-service/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/demo/order/
│       │   │   ├── OrderServiceApplication.java
│       │   │   ├── controller/
│       │   │   │   └── OrderController.java
│       │   │   ├── service/
│       │   │   │   ├── OrderService.java
│       │   │   │   └── ProductClientService.java
│       │   │   ├── repository/
│       │   │   │   └── OrderRepository.java
│       │   │   ├── model/
│       │   │   │   ├── Order.java
│       │   │   │   └── OrderItem.java
│       │   │   ├── dto/
│       │   │   ├── config/
│       │   │   │   └── WebClientConfig.java
│       │   │   └── exception/
│       │   └── resources/
│       │       └── application.yml
│       └── test/
│
└── notification-service/
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/com/demo/notification/
        │   │   ├── NotificationServiceApplication.java
        │   │   ├── controller/
        │   │   │   └── NotificationController.java
        │   │   ├── service/
        │   │   │   └── NotificationService.java
        │   │   ├── repository/
        │   │   │   └── NotificationRepository.java
        │   │   ├── model/
        │   │   │   └── Notification.java
        │   │   └── dto/
        │   └── resources/
        │       └── application.yml
        └── test/
```

## Configuration

### Application Ports
- Product Service: 8081
- Order Service: 8082
- Notification Service: 8083

### MongoDB Databases
- Product Service: `product-db`
- Order Service: `order-db`
- Notification Service: `notification-db`

### Docker Compose Services
- MongoDB: Port 27017
- Product Service: Port 8081
- Order Service: Port 8082
- Notification Service: Port 8083

## Key Features

### 1. Reactive Data Access
- Use `ReactiveMongoRepository`
- All queries return Mono or Flux
- Non-blocking database operations

### 2. Reactive REST APIs
- WebFlux controllers with `@RestController`
- Return types: `Mono<T>` or `Flux<T>`
- Streaming support with `text/event-stream`

### 3. Inter-Service Communication
- WebClient for non-blocking HTTP calls
- Circuit breaker pattern (optional)
- Timeout and retry strategies

### 4. Error Handling
- Global exception handler
- Reactive error handling operators
- Proper HTTP status codes

### 5. Validation
- Bean validation with reactive support
- Custom validators for business rules

## Testing Strategy

### Unit Tests
- Test services with mocked repositories
- Test reactive streams with `StepVerifier`

### Integration Tests
- Use `@SpringBootTest` with WebTestClient
- Embedded MongoDB for database tests

### Example Test
```java
@Test
void testCreateProduct() {
    StepVerifier.create(productService.createProduct(request))
        .expectNextMatches(product -> product.getId() != null)
        .verifyComplete();
}
```

## Sample Usage Flow

### 1. Create Products
```bash
POST http://localhost:8081/api/products
{
  "name": "Laptop",
  "description": "High-performance laptop",
  "price": 1299.99,
  "category": "Electronics",
  "stock": 50
}
```

### 2. Create Order
```bash
POST http://localhost:8082/api/orders
{
  "customerId": "customer-123",
  "customerEmail": "customer@example.com",
  "items": [
    {
      "productId": "product-id-from-step-1",
      "quantity": 2
    }
  ]
}
```

### 3. View Notifications
```bash
GET http://localhost:8083/api/notifications/customer/customer-123
```

## Benefits of Reactive Approach

1. **Non-blocking I/O:** Better resource utilization
2. **Scalability:** Handle more requests with fewer threads
3. **Backpressure:** Natural flow control
4. **Composability:** Chain operations easily
5. **Resilience:** Better error handling and recovery

## Learning Objectives

1. Understanding Mono and Flux
2. Reactive repository patterns
3. Non-blocking HTTP clients
4. Error handling in reactive streams
5. Testing reactive applications
6. Microservices communication patterns
7. Reactive data transformations
8. Backpressure handling
