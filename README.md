# Reactive Microservices Demo with Spring WebFlux

A demonstration project showcasing reactive programming patterns using Spring WebFlux in a microservices architecture.

## 📋 Project Overview

This project implements a simple e-commerce order processing system using reactive programming principles. It consists of three microservices that communicate asynchronously using non-blocking I/O operations.

### 🎯 Learning Objectives

- Understand reactive programming with Project Reactor
- Master Mono and Flux reactive types
- Implement non-blocking REST APIs with Spring WebFlux
- Use reactive MongoDB drivers
- Handle inter-service communication with WebClient
- Apply reactive error handling patterns
- Implement backpressure handling
- Build containerized microservices with Docker

## 🏗️ Architecture

```
┌──────────────────────────────────────────────────┐
│                    Client                        │
└───────────────────┬──────────────────────────────┘
                    │
        ┌───────────┼───────────┐
        │           │           │
        ▼           ▼           ▼
    ┌────────┐  ┌────────┐  ┌──────────┐
    │Product │  │ Order  │  │Notification│
    │Service │◄─│Service │─►│  Service   │
    └───┬────┘  └───┬────┘  └─────┬──────┘
        │           │             │
        ▼           ▼             ▼
    ┌────────┐  ┌────────┐  ┌──────────┐
    │MongoDB │  │MongoDB │  │ MongoDB  │
    └────────┘  └────────┘  └──────────┘
```

## 🚀 Services

### 1. Product Service (Port 8081)
- Manages product catalog
- CRUD operations for products
- Category-based filtering
- Inventory tracking

**Key Features:**
- Reactive MongoDB repository
- Flux-based product streaming
- Search and filter capabilities

### 2. Order Service (Port 8082)
- Processes customer orders
- Validates products via Product Service
- Manages order lifecycle
- Triggers notifications

**Key Features:**
- WebClient for non-blocking HTTP calls
- Reactive composition (flatMap, zip)
- Complex business logic with reactive streams
- Order status management

### 3. Notification Service (Port 8083)
- Sends order notifications
- Stores notification history
- Supports multiple notification types

**Key Features:**
- Event-driven notifications
- Customer notification history
- Simulated email/SMS sending

## 🛠️ Technology Stack

| Category | Technology |
|----------|-----------|
| **Framework** | Spring Boot 3.2+ |
| **Reactive Stack** | Spring WebFlux, Project Reactor |
| **Database** | MongoDB (Reactive Driver) |
| **Build Tool** | Maven 3.8+ |
| **Java Version** | 17 or 21 |
| **Containerization** | Docker, Docker Compose |
| **Testing** | JUnit 5, WebTestClient, StepVerifier |

## 📦 Prerequisites

- Java 17 or 21
- Maven 3.8+
- Docker and Docker Compose
- IDE (IntelliJ IDEA, VS Code, or Eclipse recommended)

## 🚦 Quick Start

### 1. Clone the Repository
```bash
git clone https://github.com/dsnanayakkara/reactive-microservices-demo.git
cd reactive-microservices-demo
```

### 2. Build the Project
```bash
mvn clean install
```

### 3. Run with Docker Compose
```bash
docker-compose up --build
```

This will start:
- MongoDB (port 27017)
- Product Service (port 8081)
- Order Service (port 8082)
- Notification Service (port 8083)

### 4. Run Individual Services (Local Development)

**Terminal 1 - Start MongoDB:**
```bash
docker run -d -p 27017:27017 --name mongodb mongo:7.0
```

**Terminal 2 - Product Service:**
```bash
cd product-service
mvn spring-boot:run
```

**Terminal 3 - Notification Service:**
```bash
cd notification-service
mvn spring-boot:run
```

**Terminal 4 - Order Service:**
```bash
cd order-service
mvn spring-boot:run
```

## 📚 API Documentation

### Product Service (http://localhost:8081)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products` | List all products |
| GET | `/api/products/{id}` | Get product by ID |
| POST | `/api/products` | Create new product |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Delete product |
| GET | `/api/products/category/{category}` | Get products by category |

### Order Service (http://localhost:8082)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Create new order |
| GET | `/api/orders/{id}` | Get order by ID |
| GET | `/api/orders` | List all orders |
| GET | `/api/orders/customer/{customerId}` | Get customer orders |
| PUT | `/api/orders/{id}/status` | Update order status |

### Notification Service (http://localhost:8083)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/notifications` | Send notification |
| GET | `/api/notifications/{id}` | Get notification by ID |
| GET | `/api/notifications/customer/{customerId}` | Get customer notifications |
| GET | `/api/notifications/order/{orderId}` | Get order notifications |

## 🧪 Testing the APIs

### Example 1: Create a Product
```bash
curl -X POST http://localhost:8081/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop",
    "description": "High-performance laptop",
    "price": 1299.99,
    "category": "Electronics",
    "stock": 50
  }'
```

### Example 2: List All Products
```bash
curl http://localhost:8081/api/products
```

### Example 3: Create an Order
```bash
curl -X POST http://localhost:8082/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-123",
    "customerEmail": "customer@example.com",
    "items": [
      {
        "productId": "PRODUCT_ID_FROM_STEP_1",
        "quantity": 2
      }
    ]
  }'
```

### Example 4: View Customer Notifications
```bash
curl http://localhost:8083/api/notifications/customer/customer-123
```

## 🔬 Reactive Patterns Demonstrated

### 1. Basic Reactive Types
```java
// Single item
Mono<Product> product = productRepository.findById(id);

// Multiple items
Flux<Product> products = productRepository.findAll();
```

### 2. Reactive Composition
```java
public Mono<Order> createOrder(OrderRequest request) {
    return validateProducts(request.getItems())
        .flatMap(items -> calculateTotal(items))
        .flatMap(order -> orderRepository.save(order))
        .flatMap(savedOrder -> sendNotification(savedOrder)
            .thenReturn(savedOrder));
}
```

### 3. Non-blocking HTTP Calls
```java
webClient.get()
    .uri("/api/products/{id}", productId)
    .retrieve()
    .bodyToMono(Product.class)
    .timeout(Duration.ofSeconds(5))
    .onErrorResume(e -> Mono.empty());
```

### 4. Error Handling
```java
productService.getProduct(id)
    .switchIfEmpty(Mono.error(new ProductNotFoundException(id)))
    .onErrorResume(e -> {
        log.error("Error fetching product", e);
        return Mono.just(Product.getDefault());
    });
```

### 5. Backpressure
```java
@GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
public Flux<Product> streamProducts() {
    return productRepository.findAll()
        .delayElements(Duration.ofSeconds(1));
}
```

## 📁 Project Structure

```
reactive-microservices-demo/
├── product-service/           # Product catalog management
├── order-service/             # Order processing
├── notification-service/      # Notification handling
├── docker-compose.yml         # Docker orchestration
├── pom.xml                    # Parent POM
├── README.md                  # This file
├── DESIGN.md                  # Detailed design document
└── IMPLEMENTATION_PLAN.md     # Step-by-step implementation guide
```

## 🧪 Running Tests

```bash
# Run all tests
mvn test

# Run tests for specific service
cd product-service
mvn test

# Run with coverage
mvn test jacoco:report
```

## 🐳 Docker Commands

```bash
# Build and start all services
docker-compose up --build

# Start services in background
docker-compose up -d

# View logs
docker-compose logs -f

# Stop all services
docker-compose down

# Remove volumes
docker-compose down -v
```

## 📊 Monitoring

Each service exposes Spring Boot Actuator endpoints:

- Product Service: http://localhost:8081/actuator/health
- Order Service: http://localhost:8082/actuator/health
- Notification Service: http://localhost:8083/actuator/health

## 🎓 Learning Path

### Beginner
1. Understand Mono vs Flux
2. Explore Product Service (simplest)
3. Test basic CRUD operations
4. Review reactive repository usage

### Intermediate
1. Study Order Service
2. Understand WebClient usage
3. Learn reactive composition (flatMap, map, zip)
4. Practice error handling

### Advanced
1. Implement additional features
2. Add circuit breakers
3. Implement event-driven patterns
4. Add distributed tracing
5. Performance tuning

## 🔄 Development Workflow

1. **Make changes** to service code
2. **Rebuild** the specific service: `mvn clean install`
3. **Restart** service in Docker: `docker-compose restart product-service`
4. **Test** changes via API calls
5. **Check logs**: `docker-compose logs -f product-service`

## 🐛 Troubleshooting

### MongoDB Connection Issues
```bash
# Check if MongoDB is running
docker ps | grep mongo

# Restart MongoDB
docker-compose restart mongodb
```

### Service Not Starting
```bash
# Check service logs
docker-compose logs product-service

# Check if port is already in use
lsof -i :8081
```

### Build Issues
```bash
# Clean and rebuild
mvn clean install -U

# Skip tests if needed
mvn clean install -DskipTests
```

## 📖 Additional Resources

- [Spring WebFlux Documentation](https://docs.spring.io/spring-framework/docs/current/reference/html/web-reactive.html)
- [Project Reactor](https://projectreactor.io/)
- [Reactive MongoDB](https://docs.spring.io/spring-data/mongodb/docs/current/reference/html/#mongo.reactive)
- [DESIGN.md](./DESIGN.md) - Detailed architecture and design
- [IMPLEMENTATION_PLAN.md](./IMPLEMENTATION_PLAN.md) - Step-by-step guide

## 🤝 Contributing

This is an educational project. Feel free to:
- Add new features
- Improve documentation
- Fix bugs
- Add tests
- Share feedback

## 📝 License

This project is licensed under the terms included in the LICENSE file.

## 🎯 Next Steps

After mastering this demo, consider adding:

1. **API Gateway** - Spring Cloud Gateway
2. **Service Discovery** - Eureka or Consul
3. **Distributed Tracing** - Zipkin/Jaeger
4. **Circuit Breakers** - Resilience4j
5. **Caching** - Redis with reactive support
6. **Event Streaming** - Kafka/RabbitMQ
7. **Security** - Spring Security with OAuth2
8. **Metrics** - Prometheus + Grafana

## 👥 Support

For questions or issues:
1. Check DESIGN.md for architecture details
2. Review IMPLEMENTATION_PLAN.md for guidance
3. Open an issue on GitHub

---

**Happy Reactive Programming! 🚀**
