# Implementation Plan - Reactive Microservices Demo

## Overview

This document outlines the step-by-step implementation plan for building the reactive microservices demo project.

## Prerequisites

- Java 17 or 21
- Maven 3.8+
- Docker & Docker Compose
- IDE (IntelliJ IDEA, VS Code, or Eclipse)
- MongoDB (via Docker)

## Implementation Phases

### Phase 1: Project Setup and Infrastructure

#### Step 1.1: Create Parent POM
- Create multi-module Maven project
- Define common dependencies and versions
- Set up Spring Boot parent
- Configure Maven plugins

**Deliverables:**
- `pom.xml` (root)
- Basic project structure

**Dependencies to include:**
- Spring Boot Starter Parent 3.2.x
- Spring WebFlux
- Spring Data MongoDB Reactive
- Lombok
- Validation
- Test dependencies (JUnit, StepVerifier)

#### Step 1.2: Create Module Structure
- Create three module directories
- Create module-specific POMs
- Set up basic package structure

**Modules:**
1. `product-service`
2. `order-service`
3. `notification-service`

#### Step 1.3: Docker Compose Setup
- Create `docker-compose.yml`
- Define MongoDB service
- Define service containers
- Set up networking

**Services in docker-compose:**
- MongoDB (single instance)
- Product Service
- Order Service
- Notification Service

---

### Phase 2: Product Service Implementation

#### Step 2.1: Product Service - Core Setup
**Files to create:**
- `ProductServiceApplication.java` - Main application class
- `application.yml` - Configuration
- `Product.java` - Domain model
- `ProductRepository.java` - Reactive repository

**Configuration:**
```yaml
server:
  port: 8081

spring:
  application:
    name: product-service
  data:
    mongodb:
      host: localhost
      port: 27017
      database: product-db
```

#### Step 2.2: Product Service - API Layer
**Files to create:**
- `ProductController.java` - REST endpoints
- `ProductRequest.java` - DTO for requests
- `ProductResponse.java` - DTO for responses
- `ProductService.java` - Business logic

**Endpoints to implement:**
1. `POST /api/products` - Create product
2. `GET /api/products` - List all products
3. `GET /api/products/{id}` - Get product by ID
4. `PUT /api/products/{id}` - Update product
5. `DELETE /api/products/{id}` - Delete product
6. `GET /api/products/category/{category}` - Filter by category
7. `GET /api/products/search?name={name}` - Search by name

#### Step 2.3: Product Service - Exception Handling
**Files to create:**
- `ProductNotFoundException.java`
- `GlobalExceptionHandler.java`
- `ErrorResponse.java`

**Error scenarios:**
- Product not found (404)
- Invalid input (400)
- Server errors (500)

#### Step 2.4: Product Service - Testing
**Files to create:**
- `ProductControllerTest.java` - Integration tests
- `ProductServiceTest.java` - Unit tests

**Test coverage:**
- CRUD operations
- Reactive streams with StepVerifier
- Error scenarios
- WebTestClient for API testing

#### Step 2.5: Product Service - Dockerfile
**Files to create:**
- `Dockerfile` in product-service/

**Build strategy:**
- Multi-stage build
- Use Maven for build
- Lightweight runtime image

---

### Phase 3: Order Service Implementation

#### Step 3.1: Order Service - Core Setup
**Files to create:**
- `OrderServiceApplication.java`
- `application.yml`
- `Order.java` - Domain model
- `OrderItem.java` - Embedded document
- `OrderStatus.java` - Enum
- `OrderRepository.java` - Reactive repository

**Configuration:**
```yaml
server:
  port: 8082

spring:
  application:
    name: order-service
  data:
    mongodb:
      host: localhost
      port: 27017
      database: order-db

services:
  product:
    url: http://localhost:8081
  notification:
    url: http://localhost:8083
```

#### Step 3.2: Order Service - WebClient Configuration
**Files to create:**
- `WebClientConfig.java` - WebClient bean configuration
- `ProductClientService.java` - Service to call Product Service
- `NotificationClientService.java` - Service to call Notification Service

**WebClient features:**
- Base URL configuration
- Timeout settings
- Error handling
- Retry logic (optional)

#### Step 3.3: Order Service - API Layer
**Files to create:**
- `OrderController.java`
- `OrderRequest.java`
- `OrderResponse.java`
- `OrderService.java` - Business logic with reactive composition

**Endpoints to implement:**
1. `POST /api/orders` - Create order
2. `GET /api/orders/{id}` - Get order by ID
3. `GET /api/orders` - List all orders
4. `GET /api/orders/customer/{customerId}` - Get customer orders
5. `PUT /api/orders/{id}/status` - Update order status

**Create Order Flow:**
```
1. Receive OrderRequest
2. Validate products exist (call Product Service) - flatMap with WebClient
3. Validate stock availability
4. Calculate total amount
5. Save order to database
6. Send notification (call Notification Service)
7. Return order confirmation
```

#### Step 3.4: Order Service - Exception Handling
**Files to create:**
- `OrderNotFoundException.java`
- `InvalidOrderException.java`
- `ProductValidationException.java`
- `GlobalExceptionHandler.java`

#### Step 3.5: Order Service - Testing
**Files to create:**
- `OrderControllerTest.java`
- `OrderServiceTest.java`
- `ProductClientServiceTest.java` - Mock WebClient

**Test coverage:**
- Order creation with mocked Product Service
- Reactive composition
- Error scenarios
- WebClient mocking

#### Step 3.6: Order Service - Dockerfile
**Files to create:**
- `Dockerfile` in order-service/

---

### Phase 4: Notification Service Implementation

#### Step 4.1: Notification Service - Core Setup
**Files to create:**
- `NotificationServiceApplication.java`
- `application.yml`
- `Notification.java` - Domain model
- `NotificationType.java` - Enum
- `NotificationRepository.java` - Reactive repository

**Configuration:**
```yaml
server:
  port: 8083

spring:
  application:
    name: notification-service
  data:
    mongodb:
      host: localhost
      port: 27017
      database: notification-db
```

#### Step 4.2: Notification Service - API Layer
**Files to create:**
- `NotificationController.java`
- `NotificationRequest.java`
- `NotificationResponse.java`
- `NotificationService.java` - Business logic

**Endpoints to implement:**
1. `POST /api/notifications` - Send notification
2. `GET /api/notifications/{id}` - Get notification by ID
3. `GET /api/notifications/customer/{customerId}` - Get customer notifications
4. `GET /api/notifications/order/{orderId}` - Get order notifications

**Notification Logic:**
- Save notification to database
- Log notification (simulate sending email/SMS)
- Return confirmation

#### Step 4.3: Notification Service - Exception Handling
**Files to create:**
- `NotificationNotFoundException.java`
- `GlobalExceptionHandler.java`

#### Step 4.4: Notification Service - Testing
**Files to create:**
- `NotificationControllerTest.java`
- `NotificationServiceTest.java`

#### Step 4.5: Notification Service - Dockerfile
**Files to create:**
- `Dockerfile` in notification-service/

---

### Phase 5: Integration and Docker Setup

#### Step 5.1: Update Docker Compose
**Tasks:**
- Add all service definitions
- Configure service dependencies
- Set up environment variables
- Configure MongoDB initialization

**Services:**
```yaml
services:
  mongodb:
    image: mongo:7.0
    ports:
      - "27017:27017"
    volumes:
      - mongodb-data:/data/db

  product-service:
    build: ./product-service
    ports:
      - "8081:8081"
    depends_on:
      - mongodb
    environment:
      SPRING_DATA_MONGODB_HOST: mongodb

  order-service:
    build: ./order-service
    ports:
      - "8082:8082"
    depends_on:
      - mongodb
      - product-service
    environment:
      SPRING_DATA_MONGODB_HOST: mongodb
      PRODUCT_SERVICE_URL: http://product-service:8081
      NOTIFICATION_SERVICE_URL: http://notification-service:8083

  notification-service:
    build: ./notification-service
    ports:
      - "8083:8083"
    depends_on:
      - mongodb
    environment:
      SPRING_DATA_MONGODB_HOST: mongodb
```

#### Step 5.2: Create Data Initialization Script
**Files to create:**
- `scripts/init-data.sh` - Script to populate sample data
- `scripts/sample-products.json` - Sample product data
- `scripts/test-apis.sh` - Script to test all endpoints

**Sample data:**
- 10-15 sample products across different categories
- 3-5 sample orders
- Related notifications

---

### Phase 6: Documentation and Testing

#### Step 6.1: Create README
**Files to create:**
- `README.md` - Main documentation

**Sections:**
1. Project overview
2. Architecture diagram
3. Prerequisites
4. Quick start guide
5. Running with Docker Compose
6. API documentation
7. Testing instructions
8. Learning resources

#### Step 6.2: API Documentation
**Options:**
- Create OpenAPI/Swagger docs
- Or simple API.md with curl examples

**Files to create:**
- `API.md` - API documentation with examples

#### Step 6.3: Create Postman Collection
**Files to create:**
- `postman/Reactive-Microservices.postman_collection.json`
- `postman/environment.json`

**Collections:**
- Product Service endpoints
- Order Service endpoints
- Notification Service endpoints
- End-to-end flow

#### Step 6.4: End-to-End Testing
**Test scenarios:**
1. Create products
2. Create order with valid products
3. Create order with invalid product (error handling)
4. View order notifications
5. Update order status
6. Search and filter products
7. View customer order history

---

## Implementation Order Summary

1. ✅ **Setup** (Phase 1)
   - Parent POM
   - Module structure
   - Docker Compose base

2. ✅ **Product Service** (Phase 2)
   - Simplest service, no dependencies
   - Foundation for other services
   - ~8-10 files

3. ✅ **Notification Service** (Phase 4)
   - Simple service, no outbound calls
   - ~6-8 files

4. ✅ **Order Service** (Phase 3)
   - Most complex, depends on others
   - Demonstrates WebClient usage
   - ~10-12 files

5. ✅ **Integration** (Phase 5)
   - Docker Compose finalization
   - Data initialization
   - Testing scripts

6. ✅ **Documentation** (Phase 6)
   - README
   - API docs
   - Postman collection

## Estimated File Count

- **Total Files:** ~60-70 files
- **Java Classes:** ~35-40
- **Config Files:** ~15
- **Documentation:** ~5-7
- **Scripts:** ~3-5

## Key Reactive Patterns by Phase

### Phase 2 (Product Service)
- Basic Mono/Flux usage
- Reactive repository
- Simple reactive endpoints

### Phase 3 (Order Service)
- Reactive composition (flatMap, map, zip)
- WebClient for non-blocking HTTP
- Error handling in reactive streams
- Complex business logic

### Phase 4 (Notification Service)
- Reactive CRUD
- Querying with reactive repositories

## Testing Checklist

- [ ] All services start successfully
- [ ] MongoDB connections work
- [ ] Product CRUD operations
- [ ] Order creation with product validation
- [ ] Notifications are created
- [ ] Error handling works
- [ ] Docker Compose runs all services
- [ ] Sample data loads correctly
- [ ] API documentation is accurate

## Next Steps After Implementation

1. Add monitoring (Spring Boot Actuator)
2. Add distributed tracing (Micrometer/Zipkin)
3. Add API Gateway (Spring Cloud Gateway)
4. Add circuit breakers (Resilience4j)
5. Add caching (Redis)
6. Add security (Spring Security)
7. Add event-driven communication (Kafka/RabbitMQ)

## Common Pitfalls to Avoid

1. ❌ Blocking calls in reactive chains (e.g., `.block()`)
2. ❌ Not handling errors properly
3. ❌ Missing `@EnableReactiveMongoRepositories`
4. ❌ Incorrect WebClient configuration
5. ❌ Not subscribing to reactive streams
6. ❌ Mixing blocking and non-blocking code
7. ❌ Thread blocking in controllers

## Success Criteria

✅ All three services run independently
✅ Services communicate reactively via WebClient
✅ All endpoints return Mono/Flux
✅ No blocking operations in the stack
✅ Proper error handling
✅ Docker Compose brings up entire system
✅ Sample data works end-to-end
✅ Documentation is complete and accurate
