#!/bin/bash

echo "========================================="
echo "Order Creation Demo"
echo "========================================="
echo ""

PRODUCT_SERVICE_URL="http://localhost:8081"
ORDER_SERVICE_URL="http://localhost:8082"

echo "Step 1: Get available products"
echo "================================"
curl -s ${PRODUCT_SERVICE_URL}/api/products | jq '.[] | {id: .id, name: .name, price: .price, stock: .stock}'
echo ""

read -p "Enter Product ID 1: " PRODUCT_ID_1
read -p "Enter Quantity for Product 1: " QUANTITY_1

read -p "Enter Product ID 2 (or press Enter to skip): " PRODUCT_ID_2
if [ ! -z "$PRODUCT_ID_2" ]; then
  read -p "Enter Quantity for Product 2: " QUANTITY_2
fi

read -p "Enter Customer ID: " CUSTOMER_ID
read -p "Enter Customer Email: " CUSTOMER_EMAIL

echo ""
echo "Step 2: Creating order..."
echo "================================"

if [ -z "$PRODUCT_ID_2" ]; then
  # Single item order
  ORDER_JSON="{
    \"customerId\": \"$CUSTOMER_ID\",
    \"customerEmail\": \"$CUSTOMER_EMAIL\",
    \"items\": [
      {
        \"productId\": \"$PRODUCT_ID_1\",
        \"quantity\": $QUANTITY_1
      }
    ]
  }"
else
  # Multiple items order
  ORDER_JSON="{
    \"customerId\": \"$CUSTOMER_ID\",
    \"customerEmail\": \"$CUSTOMER_EMAIL\",
    \"items\": [
      {
        \"productId\": \"$PRODUCT_ID_1\",
        \"quantity\": $QUANTITY_1
      },
      {
        \"productId\": \"$PRODUCT_ID_2\",
        \"quantity\": $QUANTITY_2
      }
    ]
  }"
fi

ORDER_RESPONSE=$(curl -s -X POST ${ORDER_SERVICE_URL}/api/orders \
  -H "Content-Type: application/json" \
  -d "$ORDER_JSON")

echo "$ORDER_RESPONSE" | jq '.'
echo ""

ORDER_ID=$(echo $ORDER_RESPONSE | jq -r '.id')

if [ ! -z "$ORDER_ID" ] && [ "$ORDER_ID" != "null" ]; then
  echo "✅ Order created successfully with ID: $ORDER_ID"
  echo ""

  echo "Step 3: View order notifications"
  echo "================================"
  sleep 2
  curl -s http://localhost:8083/api/notifications/order/${ORDER_ID} | jq '.'
  echo ""

  echo "Step 4: Update order status to CONFIRMED"
  echo "================================"
  curl -s -X PUT "${ORDER_SERVICE_URL}/api/orders/${ORDER_ID}/status?status=CONFIRMED" | jq '.'
  echo ""

  echo "Step 5: View updated notifications"
  echo "================================"
  sleep 2
  curl -s http://localhost:8083/api/notifications/order/${ORDER_ID} | jq '.'

else
  echo "❌ Order creation failed!"
fi

echo ""
echo "========================================="
echo "Demo Completed!"
echo "========================================="
