#!/bin/bash

echo "========================================="
echo "Testing Reactive Microservices APIs"
echo "========================================="
echo ""

PRODUCT_SERVICE_URL="http://localhost:8081"
ORDER_SERVICE_URL="http://localhost:8082"
NOTIFICATION_SERVICE_URL="http://localhost:8083"

# Color codes
GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}=== PRODUCT SERVICE ===${NC}"
echo ""

echo "1. Get all products:"
curl -s ${PRODUCT_SERVICE_URL}/api/products | jq '.'
echo ""

echo "2. Get products by category (Electronics):"
curl -s ${PRODUCT_SERVICE_URL}/api/products/category/Electronics | jq '.'
echo ""

echo -e "${BLUE}=== ORDER SERVICE ===${NC}"
echo ""

echo "3. Get all orders:"
curl -s ${ORDER_SERVICE_URL}/api/orders | jq '.'
echo ""

echo "4. Get orders for customer-001:"
curl -s ${ORDER_SERVICE_URL}/api/orders/customer/customer-001 | jq '.'
echo ""

echo -e "${BLUE}=== NOTIFICATION SERVICE ===${NC}"
echo ""

echo "5. Get all notifications:"
curl -s ${NOTIFICATION_SERVICE_URL}/api/notifications | jq '.'
echo ""

echo "6. Get notifications for customer-001:"
curl -s ${NOTIFICATION_SERVICE_URL}/api/notifications/customer/customer-001 | jq '.'
echo ""

echo -e "${GREEN}=========================================${NC}"
echo -e "${GREEN}API Testing Completed!${NC}"
echo -e "${GREEN}=========================================${NC}"
