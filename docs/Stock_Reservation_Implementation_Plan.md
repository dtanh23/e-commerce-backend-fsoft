# Stock Reservation System - Implementation Plan

## 🎯 Objective
Implement stock reservation system to prevent overselling and handle "Last Item" race condition during checkout.

---

## 📋 Requirements

### Must-have Features:
1. **Reserve stock** khi user bắt đầu checkout (giữ hàng 15 phút)
2. **Pessimistic locking** để prevent race condition
3. **Auto-release** expired reservations (background job)
4. **Confirm reservation** khi order thành công
5. **Cancel reservation** nếu user hủy checkout

### Business Rules:
- Reservation timeout: **15 minutes** (configurable)
- One cart can have multiple reservations (1 per variant)
- Stock = Available - Reserved (ACTIVE)
- Khi reservation expires → stock được release tự động

---

## 🏗️ Architecture

### Reservation Lifecycle:
```
ACTIVE (reserved, counting down)
  ├─> CONFIRMED (order placed successfully)
  ├─> EXPIRED (15 mins timeout)
  └─> CANCELLED (user cancelled checkout)
```

### Race Condition Scenario:
```
User A & User B cùng checkout variant có stock = 1

❌ Without locking:
  A reads stock = 1 ✓
  B reads stock = 1 ✓
  A reserves → stock = 0
  B reserves → stock = -1 (OVERSOLD!)

✅ With pessimistic locking:
  A locks & reads stock = 1 ✓
  B waits...
  A reserves → stock = 0, releases lock
  B locks & reads stock = 0 ✗ (Insufficient stock error)
```

---

## 🔧 Implementation Components

### 1. StockReservationService

**Methods:**
```java
// Reserve stock for one variant
ReservationDTO reserveStock(Long variantId, Integer quantity)

// Reserve all items in cart (transactional)
List<ReservationDTO> reserveCartItems(Long cartId)

// Confirm reservation khi order success
void confirmReservation(Long reservationId)

// Release/Cancel reservation
void releaseReservation(Long reservationId)

// Cleanup expired reservations (scheduled job)
@Scheduled(fixedRate = 60000) // Every minute
void cleanupExpiredReservations()
```

**Key Implementation Details:**
- Use `@Transactional` with proper isolation
- Use `ProductVariantRepository.findByIdWithLock()` (PESSIMISTIC_WRITE)
- Calculate `expiresAt = now + 15 minutes`
- Update `variant.stockQuantity` atomically

### 2. Scheduled Background Job

```java
@Scheduled(fixedRate = 60000) // 1 minute
public void cleanupExpiredReservations() {
    // Find ACTIVE reservations where expiresAt < now
    // Set status = EXPIRED
    // Restore stock to variants
}
```

**Configuration:**
```yaml
# application.yml
app:
  reservation:
    timeout-minutes: 15
```

### 3. Exception Handling

**New Exceptions:**
- `InsufficientStockException` (already exists - reuse)
- `ReservationExpiredException` (optional)

---

## 🧪 Test Scenarios

### Happy Path:
1. User A adds item to cart
2. User A starts checkout → Reserve stock ✓
3. User A completes order → Confirm reservation ✓
4. Stock reduced permanently

### Race Condition:
1. Variant has stock = 1
2. User A & B both try to checkout
3. A gets lock first → Reserve ✓
4. B waits → Gets "Insufficient stock" error ✓

### Timeout Scenario:
1. User reserves stock
2. Waits 16 minutes (no action)
3. Background job runs → Expires reservation ✓
4. Stock restored ✓

---

## 📊 Database Impact

### stock_reservation table (already exists):
```sql
CREATE TABLE stock_reservation (
    id BIGSERIAL PRIMARY KEY,
    variant_id BIGINT REFERENCES product_variant(id),
    cart_id BIGINT REFERENCES cart(id),
    quantity INT NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL, -- ACTIVE, CONFIRMED, EXPIRED, CANCELLED
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_reservation_status_expires 
ON stock_reservation(status, expires_at);
```

### product_variant table:
- Uses `@Version` for optimistic locking
- Stock calculation: `available = stockQuantity - SUM(active reservations)`

---

## ⚠️ Important Considerations

### Locking Strategy:
- **Pessimistic Write Lock** on `product_variant` table
- Lock acquired during reservation
- Released after transaction commits
- Tradeoff: Slower writes, but guaranteed consistency

### Transaction Isolation:
```java
@Transactional(isolation = Isolation.READ_COMMITTED)
```

### Performance:
- Index on `(status, expires_at)` for cleanup job
- Cleanup job runs every 1 minute (not too frequent)
- Lock contention only for same variant

---

## 🚀 Implementation Steps

1. ✅ Create `StockReservationService`
2. ✅ Implement `reserveStock()` with locking
3. ✅ Implement `confirmReservation()`
4. ✅ Implement `releaseReservation()`
5. ✅ Create `@Scheduled` cleanup task
6. ✅ Enable scheduling in `@SpringBootApplication`
7. ⚠️ Test with concurrent requests
8. ⏳ Integrate with Checkout process

---

**Estimated Time: 3-4 hours**
