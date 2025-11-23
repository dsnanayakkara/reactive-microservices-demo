# API Documentation

This document provides detailed API documentation for all three microservices.

## Table of Contents

- [Product Service](#product-service)
- [Order Service](#order-service)
- [Notification Service](#notification-service)

---

## Product Service

**Base URL:** `http://localhost:8081`

### 1. Create Product

**Endpoint:** `POST /api/products`

**Request Body:**
```json
{
  "name": "Dell XPS 15 Laptop",
  "description": "High-performance laptop with 16GB RAM and 512GB SSD",
  "price": 1299.99,
  "category": "Electronics",
  "stock": 50
}
```

**Response:** `201 Created`
```json
{
  "id": "65abc123def456789",
  "name": "Dell XPS 15 Laptop",
  "description": "High-performance laptop with 16GB RAM and 512GB SSD",
  "price": 1299.99,
  "category": "Electronics",
  "stock": 50,
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

**cURL Example:**
```bash
curl -X POST http://localhost:8081/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Dell XPS 15 Laptop",
    "description": "High-performance laptop",
    "price": 1299.99,
    "category": "Electronics",
    "stock": 50
  }'
```

---

### 2. Get All Products

**Endpoint:** `GET /api/products`

**Response:** `200 OK`
```json
[
  {
    "id": "65abc123def456789",
    "name": "Dell XPS 15 Laptop",
    "description": "High-performance laptop",
    "price": 1299.99,
    "category": "Electronics",
    "stock": 50,
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T10:30:00"
  }
]
```

**cURL Example:**
```bash
curl http://localhost:8081/api/products
```

---

### 3. Get Product by ID

**Endpoint:** `GET /api/products/{id}`

**Response:** `200 OK`
```json
{
  "id": "65abc123def456789",
  "name": "Dell XPS 15 Laptop",
  "description": "High-performance laptop",
  "price": 1299.99,
  "category": "Electronics",
  "stock": 50,
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

**Error Response:** `404 Not Found`
```json
{
  "status": 404,
  "message": "Product not found with id: 65abc123def456789",
  "timestamp": "2024-01-15T10:30:00"
}
```

**cURL Example:**
```bash
curl http://localhost:8081/api/products/65abc123def456789
```

---

### 4. Get Products by Category

**Endpoint:** `GET /api/products/category/{category}`

**Response:** `200 OK`
```json
[
  {
    "id": "65abc123def456789",
    "name": "Dell XPS 15 Laptop",
    "category": "Electronics",
    "price": 1299.99,
    "stock": 50
  }
]
```

**cURL Example:**
```bash
curl http://localhost:8081/api/products/category/Electronics
```

---

### 5. Search Products by Name

**Endpoint:** `GET /api/products/search?name={searchTerm}`

**Response:** `200 OK`
```json
[
  {
    "id": "65abc123def456789",
    "name": "Dell XPS 15 Laptop",
    "price": 1299.99,
    "stock": 50
  }
]
```

**cURL Example:**
```bash
curl "http://localhost:8081/api/products/search?name=laptop"
```

---

### 6. Stream Products (Server-Sent Events)

**Endpoint:** `GET /api/products/stream`

**Content-Type:** `text/event-stream`

This endpoint streams products with a 1-second delay between each item, demonstrating reactive streaming.

**cURL Example:**
```bash
curl -N http://localhost:8081/api/products/stream
```

---

### 7. Update Product

**Endpoint:** `PUT /api/products/{id}`

**Request Body:**
```json
{
  "name": "Dell XPS 15 Laptop (Updated)",
  "description": "Updated description",
  "price": 1199.99,
  "category": "Electronics",
  "stock": 45
}
```

**Response:** `200 OK`
```json
{
  "id": "65abc123def456789",
  "name": "Dell XPS 15 Laptop (Updated)",
  "description": "Updated description",
  "price": 1199.99,
  "category": "Electronics",
  "stock": 45,
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T11:00:00"
}
```

**cURL Example:**
```bash
curl -X PUT http://localhost:8081/api/products/65abc123def456789 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Dell XPS 15 Laptop (Updated)",
    "description": "Updated description",
    "price": 1199.99,
    "category": "Electronics",
    "stock": 45
  }'
```

---

### 8. Delete Product

**Endpoint:** `DELETE /api/products/{id}`

**Response:** `204 No Content`

**cURL Example:**
```bash
curl -X DELETE http://localhost:8081/api/products/65abc123def456789
```

---

## Order Service

**Base URL:** `http://localhost:8082`

### 1. Create Order

**Endpoint:** `POST /api/orders`

**Request Body:**
```json
{
  "customerId": "customer-001",
  "customerEmail": "john.doe@example.com",
  "items": [
    {
      "productId": "65abc123def456789",
      "quantity": 2
    },
    {
      "productId": "65abc123def456790",
      "quantity": 1
    }
  ]
}
```

**Response:** `201 Created`
```json
{
  "id": "65xyz987abc654321",
  "customerId": "customer-001",
  "customerEmail": "john.doe@example.com",
  "items": [
    {
      "productId": "65abc123def456789",
      "productName": "Dell XPS 15 Laptop",
      "quantity": 2,
      "price": 1299.99
    },
    {
      "productId": "65abc123def456790",
      "productName": "Logitech MX Master 3",
      "quantity": 1,
      "price": 99.99
    }
  ],
  "totalAmount": 2699.97,
  "status": "PENDING",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

**Error Response:** `400 Bad Request`
```json
{
  "status": 400,
  "message": "Product with id 65abc123def456789 not found or unavailable",
  "timestamp": "2024-01-15T10:30:00"
}
```

**cURL Example:**
```bash
curl -X POST http://localhost:8082/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-001",
    "customerEmail": "john.doe@example.com",
    "items": [
      {
        "productId": "65abc123def456789",
        "quantity": 2
      }
    ]
  }'
```

**Notes:**
- Order creation triggers product validation via Product Service (WebClient)
- A notification is automatically sent via Notification Service
- Total amount is calculated based on current product prices

---

### 2. Get Order by ID

**Endpoint:** `GET /api/orders/{id}`

**Response:** `200 OK`
```json
{
  "id": "65xyz987abc654321",
  "customerId": "customer-001",
  "customerEmail": "john.doe@example.com",
  "items": [
    {
      "productId": "65abc123def456789",
      "productName": "Dell XPS 15 Laptop",
      "quantity": 2,
      "price": 1299.99
    }
  ],
  "totalAmount": 2599.98,
  "status": "PENDING",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

**cURL Example:**
```bash
curl http://localhost:8082/api/orders/65xyz987abc654321
```

---

### 3. Get All Orders

**Endpoint:** `GET /api/orders`

**Response:** `200 OK`
```json
[
  {
    "id": "65xyz987abc654321",
    "customerId": "customer-001",
    "totalAmount": 2599.98,
    "status": "PENDING",
    "createdAt": "2024-01-15T10:30:00"
  }
]
```

**cURL Example:**
```bash
curl http://localhost:8082/api/orders
```

---

### 4. Get Orders by Customer ID

**Endpoint:** `GET /api/orders/customer/{customerId}`

**Response:** `200 OK`
```json
[
  {
    "id": "65xyz987abc654321",
    "customerId": "customer-001",
    "customerEmail": "john.doe@example.com",
    "totalAmount": 2599.98,
    "status": "CONFIRMED",
    "createdAt": "2024-01-15T10:30:00"
  }
]
```

**cURL Example:**
```bash
curl http://localhost:8082/api/orders/customer/customer-001
```

---

### 5. Update Order Status

**Endpoint:** `PUT /api/orders/{id}/status?status={status}`

**Query Parameters:**
- `status`: One of `PENDING`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, `CANCELLED`

**Response:** `200 OK`
```json
{
  "id": "65xyz987abc654321",
  "customerId": "customer-001",
  "status": "CONFIRMED",
  "updatedAt": "2024-01-15T11:00:00"
}
```

**cURL Example:**
```bash
curl -X PUT "http://localhost:8082/api/orders/65xyz987abc654321/status?status=CONFIRMED"
```

**Notes:**
- Updating status triggers a notification to the customer
- Notification type corresponds to the new status

---

## Notification Service

**Base URL:** `http://localhost:8083`

### 1. Send Notification

**Endpoint:** `POST /api/notifications`

**Request Body:**
```json
{
  "customerId": "customer-001",
  "customerEmail": "john.doe@example.com",
  "orderId": "65xyz987abc654321",
  "type": "ORDER_CREATED",
  "message": "Your order has been created successfully"
}
```

**Response:** `201 Created`
```json
{
  "id": "65def456ghi789012",
  "customerId": "customer-001",
  "customerEmail": "john.doe@example.com",
  "orderId": "65xyz987abc654321",
  "type": "ORDER_CREATED",
  "message": "Your order 65xyz987abc654321 has been created successfully",
  "sentAt": "2024-01-15T10:30:00"
}
```

**cURL Example:**
```bash
curl -X POST http://localhost:8083/api/notifications \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-001",
    "customerEmail": "john.doe@example.com",
    "orderId": "65xyz987abc654321",
    "type": "ORDER_CREATED"
  }'
```

**Notification Types:**
- `ORDER_CREATED`
- `ORDER_CONFIRMED`
- `ORDER_SHIPPED`
- `ORDER_DELIVERED`
- `ORDER_CANCELLED`

---

### 2. Get Notification by ID

**Endpoint:** `GET /api/notifications/{id}`

**Response:** `200 OK`
```json
{
  "id": "65def456ghi789012",
  "customerId": "customer-001",
  "customerEmail": "john.doe@example.com",
  "orderId": "65xyz987abc654321",
  "type": "ORDER_CREATED",
  "message": "Your order has been created",
  "sentAt": "2024-01-15T10:30:00"
}
```

**cURL Example:**
```bash
curl http://localhost:8083/api/notifications/65def456ghi789012
```

---

### 3. Get Notifications by Customer ID

**Endpoint:** `GET /api/notifications/customer/{customerId}`

**Response:** `200 OK`
```json
[
  {
    "id": "65def456ghi789012",
    "customerId": "customer-001",
    "orderId": "65xyz987abc654321",
    "type": "ORDER_CREATED",
    "message": "Your order has been created",
    "sentAt": "2024-01-15T10:30:00"
  },
  {
    "id": "65def456ghi789013",
    "customerId": "customer-001",
    "orderId": "65xyz987abc654321",
    "type": "ORDER_CONFIRMED",
    "message": "Your order has been confirmed",
    "sentAt": "2024-01-15T11:00:00"
  }
]
```

**cURL Example:**
```bash
curl http://localhost:8083/api/notifications/customer/customer-001
```

---

### 4. Get Notifications by Order ID

**Endpoint:** `GET /api/notifications/order/{orderId}`

**Response:** `200 OK`
```json
[
  {
    "id": "65def456ghi789012",
    "customerId": "customer-001",
    "orderId": "65xyz987abc654321",
    "type": "ORDER_CREATED",
    "sentAt": "2024-01-15T10:30:00"
  }
]
```

**cURL Example:**
```bash
curl http://localhost:8083/api/notifications/order/65xyz987abc654321
```

---

### 5. Get All Notifications

**Endpoint:** `GET /api/notifications`

**Response:** `200 OK`
```json
[
  {
    "id": "65def456ghi789012",
    "customerId": "customer-001",
    "orderId": "65xyz987abc654321",
    "type": "ORDER_CREATED",
    "sentAt": "2024-01-15T10:30:00"
  }
]
```

**cURL Example:**
```bash
curl http://localhost:8083/api/notifications
```

---

## Complete Flow Example

Here's a complete example demonstrating the reactive flow:

### Step 1: Create Products
```bash
# Create Product 1
curl -X POST http://localhost:8081/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop",
    "description": "Gaming Laptop",
    "price": 1500.00,
    "category": "Electronics",
    "stock": 10
  }'
# Response: {"id": "PRODUCT_ID_1", ...}

# Create Product 2
curl -X POST http://localhost:8081/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Mouse",
    "description": "Wireless Mouse",
    "price": 50.00,
    "category": "Electronics",
    "stock": 20
  }'
# Response: {"id": "PRODUCT_ID_2", ...}
```

### Step 2: Create Order
```bash
curl -X POST http://localhost:8082/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-123",
    "customerEmail": "customer@example.com",
    "items": [
      {"productId": "PRODUCT_ID_1", "quantity": 1},
      {"productId": "PRODUCT_ID_2", "quantity": 2}
    ]
  }'
# Response: {"id": "ORDER_ID", "totalAmount": 1600.00, "status": "PENDING", ...}
# Note: This triggers a notification automatically
```

### Step 3: Check Notifications
```bash
curl http://localhost:8083/api/notifications/customer/customer-123
# Response: [{"type": "ORDER_CREATED", ...}]
```

### Step 4: Update Order Status
```bash
curl -X PUT "http://localhost:8082/api/orders/ORDER_ID/status?status=CONFIRMED"
# Response: {"id": "ORDER_ID", "status": "CONFIRMED", ...}
# Note: This triggers another notification
```

### Step 5: View All Notifications for Order
```bash
curl http://localhost:8083/api/notifications/order/ORDER_ID
# Response: [
#   {"type": "ORDER_CREATED", ...},
#   {"type": "ORDER_CONFIRMED", ...}
# ]
```

---

## Health Check Endpoints

All services expose health check endpoints via Spring Boot Actuator:

```bash
# Product Service
curl http://localhost:8081/actuator/health

# Order Service
curl http://localhost:8082/actuator/health

# Notification Service
curl http://localhost:8083/actuator/health
```

---

## Error Responses

All services follow a consistent error response format:

```json
{
  "status": 404,
  "message": "Resource not found",
  "timestamp": "2024-01-15T10:30:00"
}
```

**Common HTTP Status Codes:**
- `200 OK` - Request successful
- `201 Created` - Resource created successfully
- `204 No Content` - Request successful, no content to return
- `400 Bad Request` - Invalid request data or validation error
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Unexpected server error
