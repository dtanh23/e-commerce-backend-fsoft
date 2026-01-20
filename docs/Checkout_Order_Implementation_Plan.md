# Checkout & Order Module - Implementation Plan

## 🎯 Objective
Implement checkout and order creation flow với Stock Reservation integration, order tracking, và email notifications.

---

## 📋 Requirements

### Must-have Features:
1. **Checkout API** - Tạo order từ cart với customer info
2. **Stock Reservation Integration** - Reserve stock khi checkout
3. **Order Creation** - Tạo order snapshot từ cart items
4. **Order Tracking** - Public API để track order bằng token
5. **Mock Payment Confirmation** - Confirm order sau payment (mock)
6. **Email Notification** - Send order confirmation email

### Business Rules:
- Cart phải có ít nhất 1 item
- Stock phải available (checked via reservation)
- Generate unique `orderNumber` và `trackingToken`
- Snapshot product data vào `order_items` (price tại thời điểm mua)
- Order status lifecycle: PENDING → CONFIRMED → SHIPPED → DELIVERED
- Send email với tracking link

---

## 🏗️ Architecture

### Checkout Flow:
```
1. User submits checkout (customer info + cart)
2. Validate cart not empty
3. Reserve stock for all cart items (StockReservationService)
4. Create Order entity
5. Snapshot cart items → OrderItem entities
6. Generate orderNumber + trackingToken
7. Clear cart
8. Send confirmation email
9. Return OrderDTO
```

### Payment Confirmation Flow:
```
1. User "confirms payment" (mock)
2. Confirm stock reservations (ACTIVE → CONFIRMED)
3. Update order status → CONFIRMED
4. Return success
```

### Order Tracking Flow:
```
1. User visits /orders/track/{token} (NO AUTH)
2. Load order by trackingToken
3. Return order details + status history
```

---

## 📊 Components to Implement

### 1. DTOs

**Request DTOs:**
```java
CheckoutRequest {
  String customerName
  String customerEmail
  String customerPhone
  String shippingAddress
  PaymentMethod paymentMethod (COD / BANK_TRANSFER)
}
```

**Response DTOs:**
```java
OrderDTO {
  Long id
  String orderNumber
  String trackingToken
  OrderStatus status
  String customerName, email, phone
  String shippingAddress
  List<OrderItemDTO> items
  BigDecimal totalAmount
  LocalDateTime createdAt
}

OrderItemDTO {
  String productName
  String variantInfo (size, color)
  BigDecimal unitPrice
  Integer quantity
  BigDecimal subtotal
}

OrderTrackingDTO {
  String orderNumber
  OrderStatus status
  List<OrderStatusHistoryDTO> statusHistory
  String customerName
  String shippingAddress
  List<OrderItemDTO> items
  BigDecimal totalAmount
  LocalDateTime estimatedDelivery
}
```

### 2. Services

**CheckoutService:**
```java
OrderDTO checkout(String sessionId, CheckoutRequest request)
  - Validate cart
  - Reserve stock
  - Create order
  - Snapshot items
  - Clear cart
  - Send email
  - Return order

void confirmPayment(String orderNumber)
  - Confirm reservations
  - Update order status
```

**OrderService:**
```java
OrderDTO getOrderByNumber(String orderNumber)
OrderTrackingDTO trackOrder(String trackingToken)
List<OrderDTO> getAllOrders(filters, pagination) // Admin
OrderDTO updateOrderStatus(String orderNumber, OrderStatus newStatus) // Admin
```

**EmailService:**
```java
void sendOrderConfirmation(Order order)
  - Build email template
  - Include tracking link
  - Send via Spring Mail
```

### 3. Controllers

**CheckoutController:**
```java
POST /api/v1/checkout
  - Request: CheckoutRequest
  - Response: OrderDTO (201 Created)

POST /api/v1/orders/{orderNumber}/payment/confirm
  - Response: 200 OK
```

**OrderController:**
```java
GET /api/v1/orders/track/{trackingToken}
  - Public API (no auth)
  - Response: OrderTrackingDTO

GET /api/v1/admin/orders
  - Admin only
  - Filter by status, date
  - Pagination

PUT /api/v1/admin/orders/{orderNumber}/status
  - Admin only
  - Update order status
```

---

## 🔧 Implementation Details

### Order Number Generation:
```java
// Format: ORD-YYYYMMDD-XXXXX
// Example: ORD-20260121-00001
String orderNumber = String.format("ORD-%s-%05d", 
    LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE),
    randomSequence);
```

### Tracking Token:
```java
// Use UUID for security
String trackingToken = UUID.randomUUID().toString();
// Public URL: https://domain.com/track/{token}
```

### Email Template:
```html
Subject: Order Confirmation - {orderNumber}

Dear {customerName},

Thank you for your order!

Order Number: {orderNumber}
Total Amount: {totalAmount} VND

Track your order: {trackingLink}

Items:
- {item1}
- {item2}

We'll notify you when your order ships.
```

### Exception Handling:
```java
EmptyCartException - Cart has no items
ReservationException - Stock reservation failed (already handled)
OrderNotFoundException - Order not found
InvalidOrderStatusException - Invalid status transition
```

---

## 🧪 Test Scenarios

### Happy Path:
1. Add items to cart
2. Checkout với valid info
3. Verify:
   - Order created ✓
   - Stock reserved ✓
   - Cart cleared ✓
   - Email sent ✓
   - Tracking link works ✓
4. Confirm payment
5. Verify:
   - Reservations confirmed ✓
   - Order status = CONFIRMED ✓

### Edge Cases:
1. **Empty cart** → 400 Bad Request
2. **Insufficient stock** → Stock reservation fails → 400
3. **Invalid tracking token** → 404 Not Found
4. **Duplicate order number** → Retry with new number

### Race Condition:
1. User A & B checkout last item simultaneously
2. A gets lock → Reserves ✓
3. B waits → Gets "Insufficient stock" ✓

---

## 📦 Dependencies

**Existing:**
- `StockReservationService` ✅
- `CartService` ✅  
- `ProductVariantRepository` ✅

**New:**
- `OrderRepository` (already exists)
- `OrderItemRepository` (already exists)
- `OrderStatusHistoryRepository` (already exists)
- Spring Mail configuration ✅

---

## 🚀 Implementation Steps

### Phase 1: DTOs & Exceptions (15 min)
1. ✅ Create DTOs (Checkout, Order, OrderTracking)
2. ✅ Create exceptions (EmptyCartException, etc.)

### Phase 2: CheckoutService (1 hour)
1. ✅ Implement checkout() method
2. ✅ Integrate StockReservationService
3. ✅ Order creation logic
4. ✅ Cart clearing

### Phase 3: OrderService (45 min)
1. ✅ getOrderByNumber()
2. ✅ trackOrder()
3. ✅ Admin order management

### Phase 4: EmailService (30 min)
1. ✅ Email template
2. ✅ Spring Mail integration

### Phase 5: Controllers (30 min)
1. ✅ CheckoutController
2. ✅ OrderController

### Phase 6: Testing (1 hour)
1. ✅ Test full checkout flow
2. ✅ Test tracking
3. ✅ Test race condition
4. ✅ Verify email sending

---

**Total Estimated Time: 3.5-4 hours**

---

## ⚠️ Important Notes

### Transaction Management:
```java
@Transactional
public OrderDTO checkout(...) {
    // All operations in one transaction:
    // - Reserve stock (writes to stock_reservation)
    // - Create order (writes to orders)
    // - Create order items (writes to order_items)
    // - Clear cart (deletes from cart_items)
    // If any fails → ALL rollback
}
```

### Email Sending:
- Send asynchronously (`@Async`) để không block checkout
- Handle email failures gracefully (log error, don't fail checkout)

### Order Number Uniqueness:
- Use DB constraint or check before insert
- Retry with new number if collision (very rare)

---

**Ready to implement! Proceed to EXECUTION phase.**
