# Shopping Cart APIs - Test Guide

## 📝 Tổng quan

Shopping Cart APIs cho phép thêm, xem, cập nhật và xóa items trong giỏ hàng session-based (không cần đăng nhập).

**Base URL**: `http://localhost:8080/api/v1/cart`

**Required Header**: `X-Session-Id` - unique session identifier (có thể dùng UUID hoặc bất kỳ string nào)

---

## 🧪 Test Scenarios

### 1. Add Item to Cart

**Endpoint**: `POST /api/v1/cart/items`

**Headers**:
```
X-Session-Id: test-session-123
Content-Type: application/json
```

**Request Body**:
```json
{
  "variantId": 1,
  "quantity": 2
}
```

**Expected Response (201 Created)**:
```json
{
  "cartId": 1,
  "sessionId": "test-session-123",
  "items": [
    {
      "id": 1,
      "variantId": 1,
      "productName": "Áo Thun Rồng Limited Edition",
      "variantInfo": "Size: S, Color: Đen",
      "unitPrice": 450000,
      "quantity": 2,
      "subtotal": 900000,
      "imageUrl": "https://placehold.co/600x800/1a1a2e/ffffff?text=Dragon+Tee+Front",
      "availableStock": 5
    }
  ],
  "totalItems": 2,
  "totalAmount": 900000
}
```

---

### 2. View Cart

**Endpoint**: `GET /api/v1/cart`

**Headers**:
```
X-Session-Id: test-session-123
```

**Expected Response (200 OK)**:
```json
{
  "cartId": 1,
  "sessionId": "test-session-123",
  "items": [...],
  "totalItems": 2,
  "totalAmount": 900000
}
```

---

### 3. Add Another Item (Different Variant)

**Endpoint**: `POST /api/v1/cart/items`

**Request Body**:
```json
{
  "variantId": 7,
  "quantity": 1
}
```

Cart sẽ có 2 items khác nhau.

---

### 4. Add Same Item Again (Increase Quantity)

**Endpoint**: `POST /api/v1/cart/items`

**Request Body**:
```json
{
  "variantId": 1,
  "quantity": 1
}
```

Quantity của variant ID 1 sẽ tăng từ 2 lên 3.

---

### 5. Update Cart Item Quantity

**Endpoint**: `PUT /api/v1/cart/items/{itemId}`

**Headers**:
```
X-Session-Id: test-session-123
```

**Request Body**:
```json
{
  "quantity": 5
}
```

**Expected**: Quantity được cập nhật, subtotal và totalAmount được tính lại.

---

### 6. Remove Cart Item

**Endpoint**: `DELETE /api/v1/cart/items/{itemId}`

**Headers**:
```
X-Session-Id: test-session-123
```

**Expected**: Item bị xóa khỏi cart, cart trả về với items còn lại.

---

### 7. Clear Cart

**Endpoint**: `DELETE /api/v1/cart`

**Expected Response (204 No Content)**: Cart được clear hoàn toàn.

---

## ⚠️ Error Cases to Test

### 1. Insufficient Stock

**Request**:
```json
{
  "variantId": 4,
  "quantity": 100
}
```

**Expected (400 Bad Request)**:
```json
{
  "status": 400,
  "error": "Insufficient Stock",
  "message": "Insufficient stock for variant ID 4. Requested: 100, Available: 3",
  "path": "/api/v1/cart/items",
  "timestamp": "..."
}
```

### 2. Variant Not Found

**Request**:
```json
{
  "variantId": 999,
  "quantity": 1
}
```

**Expected (404 Not Found)**:
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "ProductVariant not found with id: '999'", 
  "path": "/api/v1/cart/items",
  "timestamp": "..."
}
```

### 3. Invalid Quantity (Validation Error)

**Request**:
```json
{
  "variantId": 1,
  "quantity": 0
}
```

**Expected (400 Bad Request)**: Validation error - quantity must be >= 1.

---

## 📸 Swagger UI Test Steps

### Setup
1. Mở Swagger UI: http://localhost:8080/swagger-ui.html
2. Tìm section **"Shopping Cart"**

### Test Flow

#### Step 1: Add First Item
1. Click `POST /api/v1/cart/items`
2. Click **"Try it out"**
3. **X-Session-Id**: `my-test-session`
4. Request body:
   ```json
   {
     "variantId": 1,
     "quantity": 2
   }
   ```
5. Click **"Execute"**
6. ✅ Verify: Response 201, cart được tạo

#### Step 2: View Cart
1. Click `GET /api/v1/cart`
2. **X-Session-Id**: `my-test-session`
3. Click **"Execute"**
4. ✅ Verify: Cart có 1 item, totalItems = 2

#### Step 3: Add Another Item
1. Repeat Step 1 với **variantId: 7** (Áo Thun Basic)
2. ✅ Verify: Cart có 2 items

#### Step 4: Update Quantity
1. Click `PUT /api/v1/cart/items/{itemId}`
2. **itemId**: lấy từ response trước (ví dụ: 1)
3. **X-Session-Id**: `my-test-session`
4. Request body:
   ```json
   {
     "quantity": 5
   }
   ```
5. ✅ Verify: Quantity updated, subtotal recalculated

#### Step 5: Test Error - Insufficient Stock
1. Click `POST /api/v1/cart/items`
2. Request với quantity quá lớn
3. ✅ Verify: Error 400 với message rõ ràng

#### Step 6: Remove Item
1. Click `DELETE /api/v1/cart/items/{itemId}`
2. ✅ Verify: Item removed

#### Step 7: Clear Cart
1. Click `DELETE /api/v1/cart`
2. ✅ Verify: 204 No Content

---

## ✅ Testing Checklist

- [ ] Add item to empty cart → Cart created
- [ ] Add same item again → Quantity increased
- [ ] Add different item → Multiple items in cart
- [ ] View cart → Correct totalItems and totalAmount
- [ ] Update item quantity → Subtotal recalculated
- [ ] Remove item → Item deleted from cart
- [ ] Clear cart → All items removed
- [ ] Error: Insufficient stock → 400 with clear message
- [ ] Error: Variant not found → 404 error
- [ ] Error: Invalid quantity → Validation error
- [ ] Different session IDs → Separate carts

---

## 🎯 Sample Variant IDs for Testing

| ID | Product | Variant | Stock |
|----|---------|---------|-------|
| 1 | Áo Thun Rồng | S - Đen | 5 |
| 2 | Áo Thun Rồng | M - Đen | 10 |
| 7 | Áo Thun Basic | S - Đen | 20 |
| 13 | Hoodie Oversize | M - Đen | 8 |
| 17 | Hoodie Zip | M - Đen | 6 |

---

**Hãy test theo checklist trên và báo lại kết quả!** 🚀
