#!/bin/bash

echo "========================================="
echo "Initializing Sample Data"
echo "========================================="
echo ""

PRODUCT_SERVICE_URL="http://localhost:8081"
ORDER_SERVICE_URL="http://localhost:8082"

echo "⏳ Waiting for services to be ready..."
sleep 5

echo ""
echo "📦 Creating sample products..."
echo ""

# Create Product 1: Laptop
PRODUCT_1=$(curl -s -X POST ${PRODUCT_SERVICE_URL}/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Dell XPS 15 Laptop",
    "description": "High-performance laptop with 16GB RAM and 512GB SSD",
    "price": 1299.99,
    "category": "Electronics",
    "stock": 50
  }')
PRODUCT_1_ID=$(echo $PRODUCT_1 | grep -o '"id":"[^"]*' | cut -d'"' -f4)
echo "✅ Created Product 1: Dell XPS 15 Laptop (ID: $PRODUCT_1_ID)"

# Create Product 2: Wireless Mouse
PRODUCT_2=$(curl -s -X POST ${PRODUCT_SERVICE_URL}/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Logitech MX Master 3",
    "description": "Advanced wireless mouse with ergonomic design",
    "price": 99.99,
    "category": "Electronics",
    "stock": 100
  }')
PRODUCT_2_ID=$(echo $PRODUCT_2 | grep -o '"id":"[^"]*' | cut -d'"' -f4)
echo "✅ Created Product 2: Logitech MX Master 3 (ID: $PRODUCT_2_ID)"

# Create Product 3: Mechanical Keyboard
PRODUCT_3=$(curl -s -X POST ${PRODUCT_SERVICE_URL}/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Keychron K2 Mechanical Keyboard",
    "description": "Compact wireless mechanical keyboard with RGB lighting",
    "price": 79.99,
    "category": "Electronics",
    "stock": 75
  }')
PRODUCT_3_ID=$(echo $PRODUCT_3 | grep -o '"id":"[^"]*' | cut -d'"' -f4)
echo "✅ Created Product 3: Keychron K2 Mechanical Keyboard (ID: $PRODUCT_3_ID)"

# Create Product 4: USB-C Hub
PRODUCT_4=$(curl -s -X POST ${PRODUCT_SERVICE_URL}/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Anker USB-C Hub",
    "description": "7-in-1 USB-C hub with HDMI and SD card reader",
    "price": 49.99,
    "category": "Electronics",
    "stock": 150
  }')
PRODUCT_4_ID=$(echo $PRODUCT_4 | grep -o '"id":"[^"]*' | cut -d'"' -f4)
echo "✅ Created Product 4: Anker USB-C Hub (ID: $PRODUCT_4_ID)"

# Create Product 5: Webcam
PRODUCT_5=$(curl -s -X POST ${PRODUCT_SERVICE_URL}/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Logitech C920 Webcam",
    "description": "Full HD 1080p webcam for video conferencing",
    "price": 69.99,
    "category": "Electronics",
    "stock": 60
  }')
PRODUCT_5_ID=$(echo $PRODUCT_5 | grep -o '"id":"[^"]*' | cut -d'"' -f4)
echo "✅ Created Product 5: Logitech C920 Webcam (ID: $PRODUCT_5_ID)"

echo ""
echo "📦 Creating sample orders..."
echo ""

# Create Order 1
if [ ! -z "$PRODUCT_1_ID" ] && [ ! -z "$PRODUCT_2_ID" ]; then
  ORDER_1=$(curl -s -X POST ${ORDER_SERVICE_URL}/api/orders \
    -H "Content-Type: application/json" \
    -d "{
      \"customerId\": \"customer-001\",
      \"customerEmail\": \"john.doe@example.com\",
      \"items\": [
        {
          \"productId\": \"$PRODUCT_1_ID\",
          \"quantity\": 1
        },
        {
          \"productId\": \"$PRODUCT_2_ID\",
          \"quantity\": 2
        }
      ]
    }")
  ORDER_1_ID=$(echo $ORDER_1 | grep -o '"id":"[^"]*' | cut -d'"' -f4)
  echo "✅ Created Order 1 for customer-001 (ID: $ORDER_1_ID)"
fi

# Create Order 2
if [ ! -z "$PRODUCT_3_ID" ] && [ ! -z "$PRODUCT_4_ID" ]; then
  ORDER_2=$(curl -s -X POST ${ORDER_SERVICE_URL}/api/orders \
    -H "Content-Type: application/json" \
    -d "{
      \"customerId\": \"customer-002\",
      \"customerEmail\": \"jane.smith@example.com\",
      \"items\": [
        {
          \"productId\": \"$PRODUCT_3_ID\",
          \"quantity\": 1
        },
        {
          \"productId\": \"$PRODUCT_4_ID\",
          \"quantity\": 3
        }
      ]
    }")
  ORDER_2_ID=$(echo $ORDER_2 | grep -o '"id":"[^"]*' | cut -d'"' -f4)
  echo "✅ Created Order 2 for customer-002 (ID: $ORDER_2_ID)"
fi

echo ""
echo "========================================="
echo "✅ Sample data initialization completed!"
echo "========================================="
echo ""
echo "Product Service: ${PRODUCT_SERVICE_URL}/api/products"
echo "Order Service: ${ORDER_SERVICE_URL}/api/orders"
echo "Notification Service: http://localhost:8083/api/notifications"
echo ""
