# BÁO CÁO KỸ THUẬT
## E-COMMERCE BACKEND SYSTEM (PHASE 1)

| Thông tin | Chi tiết |
|-----------|----------|
| **Khách hàng** | Anh Hùng - Founder "Hung Hypebeast" (Local Brand thời trang) |
| **Thời gian** | 2 tuần |
| **Loại dự án** | Headless E-commerce Backend (API only) |
| **Tech Stack** | Java Spring Boot + PostgreSQL |
| **Ngày lập báo cáo** | 19/01/2026 |

---

# PHẦN 1: ĐÁNH GIÁ SƠ BỘ & PHÂN TÍCH YÊU CẦU

## 1.1. Xác định Scope

### 1.1.1. Tính năng PHẢI LÀM (Must-have) - Sprint 1

Dựa trên email khách hàng, các tính năng sau được xác định là **bắt buộc** để đáp ứng yêu cầu kinh doanh cơ bản:

| # | Module | Tính năng | Lý do ưu tiên |
|---|--------|-----------|---------------|
| 1 | **Product Catalog** | Quản lý sản phẩm với biến thể (Size/Color) | Core business - Không có sản phẩm thì không bán được |
| 2 | **Product Catalog** | Phân trang & Lọc sản phẩm (theo giá, category) | Khách yêu cầu rõ ràng "load nhanh, phân trang" |
| 3 | **Shopping Cart** | Thêm/Sửa/Xóa sản phẩm trong giỏ hàng | Core flow - Bước bắt buộc trước khi checkout |
| 4 | **Shopping Cart** | Kiểm tra tồn kho cơ bản khi thêm giỏ | Tránh UX xấu khi khách thêm hàng không còn |
| 5 | **Inventory** | **Stock Reservation** (Giữ hàng 10-15 phút) | ⚠️ **CRITICAL** - Khách nhấn mạnh "đau đầu nhất" |
| 6 | **Inventory** | Xử lý "Last Item" race condition | ⚠️ **CRITICAL** - Tránh bán vượt tồn kho |
| 7 | **Checkout** | Tạo đơn hàng từ giỏ hàng | Core flow - Không có đơn = không có revenue |
| 8 | **Checkout** | Thanh toán COD | Phương thức thanh toán chính tại VN |
| 9 | **Order Tracking** | Link tracking đơn hàng (không cần login) | Khách yêu cầu "bấm link là xem được" |
| 10 | **Email** | Gửi email xác nhận đơn hàng | Kèm link tracking cho khách |
| 11 | **Admin** | API xem danh sách đơn hàng | Nhân viên cần xem đơn mới |
| 12 | **Admin** | API đổi trạng thái đơn hàng | Nhân viên kho update trạng thái giao hàng |

### 1.1.2. Tính năng NÊN LÀM (Nice-to-have) - Phase 2

| # | Module | Tính năng | Lý do delay |
|---|--------|-----------|-------------|
| 1 | **Payment** | Tích hợp SePay webhook thật | Phức tạp, khách cho phép "phase sau" |
| 2 | **Admin** | CRUD sản phẩm (Create/Update/Delete) | Khách nói "team data nhập thẳng DB cũng được" |
| 3 | **Notification** | SMS notification | Không đề cập trong email |
| 4 | **Analytics** | Báo cáo doanh thu | Không đề cập trong email |

---

## 1.2. Gap Analysis (Phân tích khoảng cách)

So sánh giữa **yêu cầu thô từ Email** và **yêu cầu kỹ thuật thực tế**:

### 1.2.1. Product Catalog

| Yêu cầu Email | Phân tích Kỹ thuật | Gap/Challenge |
|---------------|-------------------|---------------|
| "Một mẫu có nhiều biến thể (Size, Màu)" | Cần thiết kế **Product-Variant** relationship (1-N). Mỗi variant có SKU, giá, tồn kho riêng | Cần clarify: Giá có khác nhau theo size không? → Giả định: **Có** |
| "Load nhanh, phân trang rõ ràng" | Implement **Cursor-based** hoặc **Offset-based pagination**. Recommend: Offset pagination cho đơn giản | Page size mặc định? → Đề xuất: **20 items/page** |
| "Lọc theo khoảng giá, loại áo" | Cần bảng **Category**, filter by `min_price`, `max_price`, `category_id` | Có filter theo màu/size không? → Giả định: **Phase 2** |

### 1.2.2. Shopping Cart

| Yêu cầu Email | Phân tích Kỹ thuật | Gap/Challenge |
|---------------|-------------------|---------------|
| "Giỏ hàng để gom nhiều món" | Bảng **Cart** và **CartItem**. Mỗi user có 1 cart, mỗi cart có nhiều items | Guest cart hay User cart? → Khách nói "không cần đăng nhập" → **Session-based Cart** |
| "Check sơ sơ tồn kho" | Khi `addToCart`: check `requestedQty <= availableStock` | Real-time check hay lazy check? → **Real-time khi add** |

### 1.2.3. Inventory Management (⚠️ CRITICAL)

| Yêu cầu Email | Phân tích Kỹ thuật | Gap/Challenge |
|---------------|-------------------|---------------|
| "Giữ hàng 10-15 phút khi checkout" | Cần **Stock Reservation** mechanism với TTL (Time-to-Live) | Cần bảng **StockReservation** với `expires_at`. Background job release expired reservations |
| "Last item không được bán 2 lần" | **Pessimistic Locking** hoặc **Optimistic Locking** với version check | Recommend: **SELECT FOR UPDATE** (Pessimistic) cho critical section |
| "Server sập lúc đang giữ hàng?" | Reservation phải **persist trong DB**, không dùng in-memory. Khi restart, job sẽ cleanup expired | ✅ Đã có phương án |

### 1.2.4. Checkout & Order

| Yêu cầu Email | Phân tích Kỹ thuật | Gap/Challenge |
|---------------|-------------------|---------------|
| "Điền thông tin ship → Chọn thanh toán → Đặt hàng" | 2-step: (1) Create Order Draft với shipping info, (2) Confirm & Pay | Có validate địa chỉ không? → **Không**, chỉ lưu string |
| "COD: Tạo đơn xong là xong" | Order status = `CONFIRMED`, payment_status = `PENDING` | ✅ Straightforward |
| "SePay: Tự động biết đơn đã trả tiền" | Cần **Webhook endpoint** nhận callback từ SePay | ⚠️ Sẽ **MOCK** webhook endpoint, không tích hợp thật |

### 1.2.5. Order Tracking

| Yêu cầu Email | Phân tích Kỹ thuật | Gap/Challenge |
|---------------|-------------------|---------------|
| "Link xem đơn hàng không cần login" | Cần **Public endpoint** với secret token: `/tracking/{orderToken}` | Token phải unique & không dễ đoán → **UUID v4** |
| "Xem trạng thái: Đã xác nhận, Đang giao..." | Cần **Order Status History** để track timeline | Enum: `PENDING`, `CONFIRMED`, `PAID`, `SHIPPING`, `DELIVERED`, `CANCELLED` |

### 1.2.6. Email Notification

| Yêu cầu Email | Phân tích Kỹ thuật | Gap/Challenge |
|---------------|-------------------|---------------|
| "Gửi email xác nhận + link tracking" | Integrate với **SMTP** (Gmail/Mailtrap) hoặc **SendGrid** | Recommend: **Mailtrap** (free) cho dev, hoặc Mock logging |

### 1.2.7. Admin

| Yêu cầu Email | Phân tích Kỹ thuật | Gap/Challenge |
|---------------|-------------------|---------------|
| "Xem danh sách đơn hàng" | `GET /admin/orders` với filter by status, date range | Có phân quyền không? → **Simple API Key** cho Phase 1 |
| "Đổi trạng thái đơn hàng" | `PATCH /admin/orders/{id}/status` | Cần validate state transition (không được từ DELIVERED → PENDING) |

---

## 1.3. Đánh giá Khả năng Hoàn thiện

### 1.3.1. Tổng quan Timeline

```
Tuần 1 (Ngày 1-7):
├── Ngày 1-2: Phân tích, thiết kế ERD, API Contract ✅
├── Ngày 3-4: Setup project, implement Product Catalog + Cart
└── Ngày 5-7: Implement Inventory (Stock Reservation) - CRITICAL

Tuần 2 (Ngày 8-14):
├── Ngày 8-10: Checkout, Order, Payment (Mock)
├── Ngày 11-12: Order Tracking, Email, Admin APIs
└── Ngày 13-14: Testing, Documentation, Buffer time
```

### 1.3.2. Estimation cho Fresher

| Module | Estimated Effort | Confidence Level | Rủi ro |
|--------|------------------|------------------|--------|
| Product Catalog | 1.5 ngày | 🟢 Cao (90%) | Thấp |
| Shopping Cart | 1 ngày | 🟢 Cao (85%) | Thấp |
| **Inventory (Stock Reservation)** | 2-3 ngày | 🟡 Trung bình (60%) | ⚠️ **Cao** - Logic phức tạp, cần hiểu về DB Locking |
| Checkout & Order | 1.5 ngày | 🟢 Cao (80%) | Thấp |
| Order Tracking | 0.5 ngày | 🟢 Cao (90%) | Thấp |
| Email Notification | 0.5 ngày | 🟢 Cao (85%) | Thấp |
| Admin APIs | 0.5 ngày | 🟢 Cao (90%) | Thấp |
| Documentation & Testing | 2 ngày | 🟢 Cao (85%) | Thấp |

**Tổng estimated: ~10-11 ngày / 14 ngày available**

### 1.3.3. Cam kết & Đề xuất Điều chỉnh

> [!IMPORTANT]
> **Cam kết hoàn thiện: 85-90% yêu cầu Must-have**

#### Các điều chỉnh đề xuất:

| # | Yêu cầu gốc | Đề xuất điều chỉnh | Lý do |
|---|-------------|-------------------|-------|
| 1 | Tích hợp SePay thật | **Mock Webhook endpoint** | Phức tạp, cần tài khoản thật, khách đồng ý delay |
| 2 | Stock Reservation 10-15 phút | **Implement 15 phút cố định** | Đơn giản hóa, tránh config phức tạp |
| 3 | Gửi email thật | **Mock email (log to console)** hoặc dùng Mailtrap | Tránh block bởi SMTP issues |
| 4 | Admin authentication | **Simple API Key header** | Phase 1 không cần full auth system |

#### Rủi ro cần lưu ý:

> [!WARNING]  
> **Rủi ro cao nhất: Stock Reservation & Race Condition**
> - Đây là phần phức tạp nhất, cần thời gian nghiên cứu về Database Locking
> - Nếu gặp khó khăn, có thể đơn giản hóa bằng cách: Chỉ check stock tại thời điểm confirm order, không giữ trước
> - Fallback plan: Implement version đơn giản trước, optimize sau

---

# PHẦN 2: THIẾT KẾ HỆ THỐNG (SYSTEM DESIGN)

## 2.1. Database Design (ERD)

### 2.1.1. Entity Relationship Diagram

```mermaid
erDiagram
    CATEGORY ||--o{ PRODUCT : contains
    PRODUCT ||--|{ PRODUCT_VARIANT : has
    PRODUCT ||--o{ PRODUCT_IMAGE : has
    
    CART ||--|{ CART_ITEM : contains
    CART_ITEM }o--|| PRODUCT_VARIANT : references
    
    PRODUCT_VARIANT ||--o{ STOCK_RESERVATION : reserves
    
    ORDER ||--|{ ORDER_ITEM : contains
    ORDER_ITEM }o--|| PRODUCT_VARIANT : references
    ORDER ||--|{ ORDER_STATUS_HISTORY : tracks
    
    CATEGORY {
        bigint id PK
        varchar name
        varchar slug
        timestamp created_at
    }
    
    PRODUCT {
        bigint id PK
        bigint category_id FK
        varchar name
        varchar slug
        text description
        decimal base_price
        boolean is_active
        timestamp created_at
        timestamp updated_at
    }
    
    PRODUCT_IMAGE {
        bigint id PK
        bigint product_id FK
        varchar url
        int display_order
    }
    
    PRODUCT_VARIANT {
        bigint id PK
        bigint product_id FK
        varchar sku UK
        varchar size
        varchar color
        decimal price
        int stock_quantity
        int version
        timestamp created_at
        timestamp updated_at
    }
    
    CART {
        bigint id PK
        varchar session_id UK
        timestamp created_at
        timestamp updated_at
    }
    
    CART_ITEM {
        bigint id PK
        bigint cart_id FK
        bigint variant_id FK
        int quantity
        timestamp created_at
    }
    
    STOCK_RESERVATION {
        bigint id PK
        bigint variant_id FK
        bigint cart_id FK
        int quantity
        timestamp expires_at
        varchar status
        timestamp created_at
    }
    
    ORDER {
        bigint id PK
        varchar order_number UK
        varchar tracking_token UK
        varchar customer_email
        varchar customer_phone
        varchar customer_name
        text shipping_address
        varchar payment_method
        varchar payment_status
        varchar order_status
        decimal subtotal
        decimal shipping_fee
        decimal total_amount
        timestamp created_at
        timestamp updated_at
    }
    
    ORDER_ITEM {
        bigint id PK
        bigint order_id FK
        bigint variant_id FK
        varchar product_name
        varchar variant_info
        decimal unit_price
        int quantity
        decimal subtotal
    }
    
    ORDER_STATUS_HISTORY {
        bigint id PK
        bigint order_id FK
        varchar from_status
        varchar to_status
        varchar note
        timestamp created_at
    }
```

### 2.1.2. Chi tiết Attributes từng Bảng

#### 📂 Bảng `CATEGORY` - Danh mục sản phẩm

| Attribute | Type | Constraint | Mô tả |
|-----------|------|------------|-------|
| `id` | `BIGINT` | PK, Auto-increment | Khóa chính, định danh duy nhất cho danh mục |
| `name` | `VARCHAR(100)` | NOT NULL | Tên danh mục hiển thị (VD: "Áo Thun", "Hoodie") |
| `slug` | `VARCHAR(100)` | UNIQUE, NOT NULL | URL-friendly string dùng trong path (VD: "ao-thun") |
| `created_at` | `TIMESTAMP` | NOT NULL, DEFAULT NOW() | Thời điểm tạo record |

---

#### 📂 Bảng `PRODUCT` - Sản phẩm

| Attribute | Type | Constraint | Mô tả |
|-----------|------|------------|-------|
| `id` | `BIGINT` | PK, Auto-increment | Khóa chính, định danh duy nhất cho sản phẩm |
| `category_id` | `BIGINT` | FK → CATEGORY(id), NULLABLE | Liên kết đến danh mục. Nullable để hỗ trợ sản phẩm chưa phân loại |
| `name` | `VARCHAR(255)` | NOT NULL | Tên sản phẩm (VD: "Áo Thun Rồng Limited Edition") |
| `slug` | `VARCHAR(255)` | UNIQUE, NOT NULL | URL-friendly cho SEO (VD: "ao-thun-rong-limited") |
| `description` | `TEXT` | NULLABLE | Mô tả chi tiết sản phẩm (hỗ trợ HTML/Markdown) |
| `base_price` | `DECIMAL(12,2)` | NOT NULL | Giá gốc hiển thị trên listing. Giá thực tế lấy từ Variant |
| `is_active` | `BOOLEAN` | NOT NULL, DEFAULT TRUE | Sản phẩm có đang bán không? FALSE = ẩn khỏi catalog |
| `created_at` | `TIMESTAMP` | NOT NULL, DEFAULT NOW() | Thời điểm tạo |
| `updated_at` | `TIMESTAMP` | NOT NULL, DEFAULT NOW() | Thời điểm cập nhật cuối. Auto-update khi có thay đổi |

---

#### 📂 Bảng `PRODUCT_IMAGE` - Hình ảnh sản phẩm

| Attribute | Type | Constraint | Mô tả |
|-----------|------|------------|-------|
| `id` | `BIGINT` | PK, Auto-increment | Khóa chính |
| `product_id` | `BIGINT` | FK → PRODUCT(id), NOT NULL, ON DELETE CASCADE | Liên kết sản phẩm. Xóa product → xóa images |
| `url` | `VARCHAR(500)` | NOT NULL | URL tới hình ảnh (CDN hoặc local storage) |
| `display_order` | `INT` | NOT NULL, DEFAULT 0 | Thứ tự hiển thị. Ảnh có order=0 là ảnh đại diện |

---

#### 📂 Bảng `PRODUCT_VARIANT` - Biến thể sản phẩm (Size/Color)

| Attribute | Type | Constraint | Mô tả |
|-----------|------|------------|-------|
| `id` | `BIGINT` | PK, Auto-increment | Khóa chính |
| `product_id` | `BIGINT` | FK → PRODUCT(id), NOT NULL, ON DELETE CASCADE | Liên kết sản phẩm cha |
| `sku` | `VARCHAR(50)` | UNIQUE, NOT NULL | Stock Keeping Unit - Mã duy nhất của biến thể (VD: "ATR-M-DEN") |
| `size` | `VARCHAR(20)` | NULLABLE | Kích thước: S, M, L, XL, XXL. Nullable cho sản phẩm không có size |
| `color` | `VARCHAR(50)` | NULLABLE | Màu sắc: "Đen", "Trắng", "Xanh Navy". Nullable nếu không phân màu |
| `price` | `DECIMAL(12,2)` | NOT NULL | Giá bán thực tế của biến thể. Có thể khác nhau theo size/color |
| `stock_quantity` | `INT` | NOT NULL, DEFAULT 0, CHECK >= 0 | Số lượng tồn kho hiện có. Luôn >= 0 |
| `version` | `INT` | NOT NULL, DEFAULT 0 | **Optimistic Locking**: Tăng mỗi khi update stock. Dùng để detect race condition |
| `created_at` | `TIMESTAMP` | NOT NULL, DEFAULT NOW() | Thời điểm tạo |
| `updated_at` | `TIMESTAMP` | NOT NULL, DEFAULT NOW() | Thời điểm cập nhật cuối |

> [!NOTE]
> **Tại sao cần `version`?**
> Khi 2 request đồng thời update stock, version giúp detect conflict:
> ```sql
> UPDATE product_variant 
> SET stock_quantity = stock_quantity - 1, version = version + 1
> WHERE id = ? AND version = ?
> -- Nếu version không khớp → 0 rows affected → Retry hoặc fail
> ```

---

#### 📂 Bảng `CART` - Giỏ hàng

| Attribute | Type | Constraint | Mô tả |
|-----------|------|------------|-------|
| `id` | `BIGINT` | PK, Auto-increment | Khóa chính |
| `session_id` | `VARCHAR(36)` | UNIQUE, NOT NULL | UUID của browser session. Dùng để identify guest cart |
| `created_at` | `TIMESTAMP` | NOT NULL, DEFAULT NOW() | Thời điểm tạo giỏ hàng |
| `updated_at` | `TIMESTAMP` | NOT NULL, DEFAULT NOW() | Lần cập nhật cuối (thêm/xóa item) |

> [!TIP]
> **Tại sao dùng `session_id` thay vì `user_id`?**
> Khách hàng yêu cầu "không cần đăng nhập", nên dùng session-based cart. Frontend gửi header `X-Session-Id` để định danh.

---

#### 📂 Bảng `CART_ITEM` - Chi tiết giỏ hàng

| Attribute | Type | Constraint | Mô tả |
|-----------|------|------------|-------|
| `id` | `BIGINT` | PK, Auto-increment | Khóa chính |
| `cart_id` | `BIGINT` | FK → CART(id), NOT NULL, ON DELETE CASCADE | Liên kết giỏ hàng |
| `variant_id` | `BIGINT` | FK → PRODUCT_VARIANT(id), NOT NULL | Liên kết biến thể được thêm vào giỏ |
| `quantity` | `INT` | NOT NULL, CHECK > 0 | Số lượng muốn mua. Phải > 0 |
| `created_at` | `TIMESTAMP` | NOT NULL, DEFAULT NOW() | Thời điểm thêm vào giỏ |

> [!NOTE]
> **Unique Constraint**: `(cart_id, variant_id)` - Mỗi variant chỉ xuất hiện 1 lần trong cart. Thêm lại → tăng quantity.

---

#### 📂 Bảng `STOCK_RESERVATION` - Giữ hàng tạm thời

| Attribute | Type | Constraint | Mô tả |
|-----------|------|------------|-------|
| `id` | `BIGINT` | PK, Auto-increment | Khóa chính |
| `variant_id` | `BIGINT` | FK → PRODUCT_VARIANT(id), NOT NULL | Biến thể đang được giữ |
| `cart_id` | `BIGINT` | FK → CART(id), NOT NULL | Giỏ hàng giữ stock này |
| `quantity` | `INT` | NOT NULL, CHECK > 0 | Số lượng đang giữ |
| `expires_at` | `TIMESTAMP` | NOT NULL, INDEX | **Quan trọng**: Thời điểm hết hạn giữ hàng. Indexed để query nhanh |
| `status` | `VARCHAR(20)` | NOT NULL, DEFAULT 'ACTIVE' | Trạng thái: `ACTIVE`, `CONFIRMED`, `EXPIRED`, `CANCELLED` |
| `created_at` | `TIMESTAMP` | NOT NULL, DEFAULT NOW() | Thời điểm bắt đầu giữ |

> [!IMPORTANT]
> **Flow xử lý `STOCK_RESERVATION`:**
> 1. **Checkout initiate** → INSERT với `expires_at = NOW() + 15 min`, status = `ACTIVE`
> 2. **Order confirm** → UPDATE status = `CONFIRMED`, DELETE reservation
> 3. **Timeout** → Background job UPDATE status = `EXPIRED`, trả lại stock
> 4. **Cancel** → UPDATE status = `CANCELLED`, trả lại stock

---

#### 📂 Bảng `ORDER` - Đơn hàng

| Attribute | Type | Constraint | Mô tả |
|-----------|------|------------|-------|
| `id` | `BIGINT` | PK, Auto-increment | Khóa chính |
| `order_number` | `VARCHAR(20)` | UNIQUE, NOT NULL | Mã đơn hàng hiển thị (VD: "ORD-20260120-0001"). Dễ đọc cho nhân viên |
| `tracking_token` | `VARCHAR(36)` | UNIQUE, NOT NULL | UUID v4 dùng cho link tracking. Khó đoán để bảo mật |
| `customer_email` | `VARCHAR(255)` | NOT NULL | Email khách hàng. Dùng để gửi notification |
| `customer_phone` | `VARCHAR(20)` | NOT NULL | SĐT khách hàng. Format: 0xxx hoặc +84xxx |
| `customer_name` | `VARCHAR(100)` | NOT NULL | Họ tên người nhận hàng |
| `shipping_address` | `TEXT` | NOT NULL | Địa chỉ giao hàng đầy đủ. Lưu dạng string đơn giản |
| `payment_method` | `VARCHAR(20)` | NOT NULL | Enum string: `COD`, `BANK_TRANSFER` |
| `payment_status` | `VARCHAR(20)` | NOT NULL, DEFAULT 'PENDING' | Enum: `PENDING`, `PAID`, `FAILED`, `REFUNDED` |
| `order_status` | `VARCHAR(20)` | NOT NULL, DEFAULT 'PENDING' | Enum: `PENDING`, `CONFIRMED`, `PROCESSING`, `SHIPPING`, `DELIVERED`, `CANCELLED` |
| `subtotal` | `DECIMAL(12,2)` | NOT NULL | Tổng tiền hàng (chưa ship) |
| `shipping_fee` | `DECIMAL(12,2)` | NOT NULL, DEFAULT 0 | Phí vận chuyển |
| `total_amount` | `DECIMAL(12,2)` | NOT NULL | Tổng thanh toán = subtotal + shipping_fee |
| `created_at` | `TIMESTAMP` | NOT NULL, DEFAULT NOW(), INDEX | Thời điểm tạo đơn. Indexed cho query theo ngày |
| `updated_at` | `TIMESTAMP` | NOT NULL, DEFAULT NOW() | Lần cập nhật cuối |

---

#### 📂 Bảng `ORDER_ITEM` - Chi tiết đơn hàng

| Attribute | Type | Constraint | Mô tả |
|-----------|------|------------|-------|
| `id` | `BIGINT` | PK, Auto-increment | Khóa chính |
| `order_id` | `BIGINT` | FK → ORDER(id), NOT NULL, ON DELETE CASCADE | Liên kết đơn hàng |
| `variant_id` | `BIGINT` | FK → PRODUCT_VARIANT(id), NULLABLE | Liên kết variant. Nullable vì sản phẩm có thể bị xóa |
| `product_name` | `VARCHAR(255)` | NOT NULL | **Snapshot**: Tên sản phẩm tại thời điểm mua |
| `variant_info` | `VARCHAR(100)` | NOT NULL | **Snapshot**: Thông tin biến thể (VD: "Size M - Màu Đen") |
| `unit_price` | `DECIMAL(12,2)` | NOT NULL | **Snapshot**: Giá tại thời điểm mua |
| `quantity` | `INT` | NOT NULL, CHECK > 0 | Số lượng đã mua |
| `subtotal` | `DECIMAL(12,2)` | NOT NULL | = unit_price × quantity. Lưu sẵn để tránh tính toán |

> [!NOTE]
> **Tại sao lưu snapshot (`product_name`, `variant_info`, `unit_price`)?**
> - Sản phẩm có thể bị xóa hoặc đổi tên sau khi order
> - Giá có thể thay đổi (sale, điều chỉnh giá)
> - Order history phải giữ nguyên thông tin tại thời điểm mua hàng

---

#### 📂 Bảng `ORDER_STATUS_HISTORY` - Lịch sử trạng thái đơn hàng

| Attribute | Type | Constraint | Mô tả |
|-----------|------|------------|-------|
| `id` | `BIGINT` | PK, Auto-increment | Khóa chính |
| `order_id` | `BIGINT` | FK → ORDER(id), NOT NULL, ON DELETE CASCADE, INDEX | Liên kết đơn hàng |
| `from_status` | `VARCHAR(20)` | NULLABLE | Trạng thái trước đó. NULL nếu là record đầu tiên |
| `to_status` | `VARCHAR(20)` | NOT NULL | Trạng thái mới |
| `note` | `VARCHAR(500)` | NULLABLE | Ghi chú thêm (VD: "Khách hủy vì đổi ý", "Đã bàn giao cho shipper") |
| `created_at` | `TIMESTAMP` | NOT NULL, DEFAULT NOW() | Thời điểm thay đổi trạng thái |

> [!TIP]
> **Mục đích**: Giúp khách hàng và admin xem timeline đơn hàng:
> - 10:00 - Đơn hàng được tạo (PENDING)
> - 10:05 - Đã xác nhận (CONFIRMED)
> - 14:00 - Đang giao hàng (SHIPPING)
> - 16:30 - Đã giao thành công (DELIVERED)

---

### 2.1.3. Giải thích Thiết kế Kiến trúc

#### Tại sao tách `PRODUCT` và `PRODUCT_VARIANT`?

> [!NOTE]
> **Lý do**: Một sản phẩm (áo thun) có nhiều biến thể (Size M-Đen, Size L-Trắng). Mỗi biến thể có:
> - SKU riêng (mã định danh duy nhất)
> - Giá riêng (Size XL có thể đắt hơn)
> - Tồn kho riêng (Size M hết, Size L còn)
>
> **Nếu không tách**: Phải duplicate toàn bộ thông tin sản phẩm cho mỗi biến thể → Redundancy

#### Tại sao cần bảng `STOCK_RESERVATION`?

> [!IMPORTANT]
> **Lý do**: Giải quyết bài toán "Giữ hàng 15 phút"
> - Khi khách vào trang checkout, tạo reservation với `expires_at = NOW() + 15 minutes`
> - Trừ `stock_quantity` tạm thời
> - Background job chạy mỗi phút, release các reservation hết hạn
> - Khi order confirmed, delete reservation và trừ stock vĩnh viễn

#### Tại sao cần `version` trong `PRODUCT_VARIANT`?

> [!NOTE]
> **Lý do**: Implement **Optimistic Locking** để tránh race condition
> - Khi update stock: `UPDATE ... WHERE id = ? AND version = ?`
> - Nếu version không khớp → Có người khác đã update → Retry hoặc fail

#### Tại sao `ORDER_ITEM` lưu `product_name`, `variant_info`?

> [!NOTE]
> **Lý do**: **Denormalization có chủ đích**
> - Sản phẩm có thể bị xóa/đổi tên sau khi order
> - Order history phải giữ nguyên thông tin tại thời điểm mua
> - Đây là pattern phổ biến trong e-commerce

#### Tại sao `ORDER` có `tracking_token`?

> [!NOTE]
> **Lý do**: Cho phép khách xem đơn hàng không cần login
> - `tracking_token` là UUID v4, khó đoán
> - URL: `/tracking/{tracking_token}` → Public endpoint

---

## 2.2. Low-Level Design (LLD)

### 2.2.1. API Endpoints

#### 🛍️ Product Catalog

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/v1/products` | Lấy danh sách sản phẩm (có phân trang, filter) |
| `GET` | `/api/v1/products/{slug}` | Lấy chi tiết sản phẩm theo slug |
| `GET` | `/api/v1/products/{id}/variants` | Lấy danh sách variants của sản phẩm |
| `GET` | `/api/v1/categories` | Lấy danh sách danh mục |

**Query Parameters cho `/api/v1/products`:**
- `page` (default: 0)
- `size` (default: 20)
- `categoryId` (optional)
- `minPrice` (optional)
- `maxPrice` (optional)
- `sort` (optional): `price_asc`, `price_desc`, `newest`

---

#### 🛒 Shopping Cart

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/v1/cart` | Lấy giỏ hàng hiện tại (theo session) |
| `POST` | `/api/v1/cart/items` | Thêm sản phẩm vào giỏ |
| `PUT` | `/api/v1/cart/items/{itemId}` | Cập nhật số lượng |
| `DELETE` | `/api/v1/cart/items/{itemId}` | Xóa sản phẩm khỏi giỏ |
| `DELETE` | `/api/v1/cart` | Xóa toàn bộ giỏ hàng |

**Headers:**
- `X-Session-Id`: UUID để định danh guest cart

---

#### 📦 Inventory (Internal)

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/v1/inventory/reserve` | Tạo stock reservation (Internal - gọi từ Checkout) |
| `DELETE` | `/api/v1/inventory/reserve/{reservationId}` | Hủy reservation |

---

#### 💳 Checkout & Order

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/v1/checkout/initiate` | Bắt đầu checkout, tạo reservation, trả về order draft |
| `POST` | `/api/v1/checkout/confirm` | Xác nhận đơn hàng (COD hoặc Bank Transfer) |
| `POST` | `/api/v1/payments/webhook/sepay` | Webhook nhận callback từ SePay (Mock) |

---

#### 🔍 Order Tracking (Public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/v1/tracking/{trackingToken}` | Xem thông tin đơn hàng (Public, không cần auth) |

---

#### 👨‍💼 Admin

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/v1/admin/orders` | Lấy danh sách đơn hàng (có filter, phân trang) |
| `GET` | `/api/v1/admin/orders/{id}` | Xem chi tiết đơn hàng |
| `PATCH` | `/api/v1/admin/orders/{id}/status` | Cập nhật trạng thái đơn hàng |

**Headers:**
- `X-Admin-Api-Key`: API Key để xác thực admin

**Query Parameters cho `/api/v1/admin/orders`:**
- `status` (optional): `PENDING`, `CONFIRMED`, `PAID`, `SHIPPING`, `DELIVERED`, `CANCELLED`
- `fromDate`, `toDate` (optional)
- `page`, `size`

---

### 2.2.2. Sequence Diagrams

#### Diagram 1: Checkout Flow (Happy Path)

```mermaid
sequenceDiagram
    autonumber
    actor Customer
    participant FE as Frontend
    participant API as Backend API
    participant DB as PostgreSQL
    participant Email as Email Service

    Customer->>FE: Click "Thanh toán"
    FE->>API: POST /checkout/initiate<br/>{cartId, shippingInfo}
    
    API->>DB: BEGIN TRANSACTION
    API->>DB: SELECT cart_items với giỏ hàng
    API->>DB: SELECT variants FOR UPDATE<br/>(Lock các variant cần mua)
    
    alt Stock đủ
        API->>DB: INSERT stock_reservation<br/>(expires_at = NOW + 15min)
        API->>DB: UPDATE variant SET stock = stock - qty
        API->>DB: INSERT order (status=PENDING)
        API->>DB: COMMIT
        API-->>FE: 200 OK {orderId, paymentOptions}
    else Stock không đủ
        API->>DB: ROLLBACK
        API-->>FE: 409 Conflict {error: "Sản phẩm X hết hàng"}
    end
    
    Customer->>FE: Chọn COD, bấm "Đặt hàng"
    FE->>API: POST /checkout/confirm<br/>{orderId, paymentMethod: "COD"}
    
    API->>DB: UPDATE order SET status=CONFIRMED
    API->>DB: DELETE stock_reservation
    API->>DB: INSERT order_status_history
    
    API->>Email: Send confirmation email<br/>(async)
    API-->>FE: 200 OK {orderNumber, trackingUrl}
    
    FE-->>Customer: "Đặt hàng thành công!"
```

#### Diagram 2: Stock Reservation & Last Item Race Condition

```mermaid
sequenceDiagram
    autonumber
    actor User1 as Khách A
    actor User2 as Khách B
    participant API as Backend API
    participant DB as PostgreSQL
    
    Note over DB: Variant X: stock = 1 (Last Item!)
    
    par Concurrent Requests
        User1->>API: POST /checkout/initiate<br/>{variantX, qty: 1}
        User2->>API: POST /checkout/initiate<br/>{variantX, qty: 1}
    end
    
    API->>DB: BEGIN TX1
    API->>DB: SELECT * FROM variant<br/>WHERE id=X FOR UPDATE
    Note over DB: Row locked by TX1
    
    API->>DB: BEGIN TX2
    API->>DB: SELECT * FROM variant<br/>WHERE id=X FOR UPDATE
    Note over DB: TX2 WAITS (blocked)
    
    API->>DB: TX1: Check stock >= 1 ✅
    API->>DB: TX1: INSERT reservation
    API->>DB: TX1: UPDATE stock = 0
    API->>DB: TX1: COMMIT
    Note over DB: Row unlocked
    
    API-->>User1: 200 OK - Reserved!
    
    Note over DB: TX2 continues
    API->>DB: TX2: Check stock >= 1 ❌ (stock = 0)
    API->>DB: TX2: ROLLBACK
    
    API-->>User2: 409 Conflict - Hết hàng!
```

#### Diagram 3: Reservation Expiry (Background Job)

```mermaid
sequenceDiagram
    autonumber
    participant Scheduler as Scheduled Job<br/>(Every 1 min)
    participant DB as PostgreSQL
    
    loop Every minute
        Scheduler->>DB: BEGIN TRANSACTION
        Scheduler->>DB: SELECT * FROM stock_reservation<br/>WHERE expires_at < NOW()<br/>AND status = 'ACTIVE'
        
        alt Có reservations hết hạn
            Scheduler->>DB: FOR EACH expired reservation:
            Scheduler->>DB: UPDATE variant<br/>SET stock = stock + reserved_qty
            Scheduler->>DB: UPDATE reservation<br/>SET status = 'EXPIRED'
            Scheduler->>DB: DELETE related pending order
            Scheduler->>DB: COMMIT
            Note over Scheduler: Stock returned to pool
        else Không có
            Scheduler->>DB: COMMIT (no-op)
        end
    end
```

---

# PHẦN 3: HƯỚNG DẪN TIẾP THEO

## 3.1. Tech Stack Đề xuất

| Layer | Technology | Lý do chọn |
|-------|-----------|------------|
| **Language** | Java 17+ | Yêu cầu từ học viên |
| **Framework** | Spring Boot 3.x | Standard cho Java enterprise |
| **Database** | PostgreSQL 15 | Hỗ trợ tốt ACID, Row-level locking |
| **ORM** | Spring Data JPA + Hibernate | Productivity cao, type-safe |
| **Migration** | Flyway | Version control cho DB schema |
| **API Docs** | SpringDoc OpenAPI (Swagger) | Auto-generate từ code |
| **Email** | Spring Mail + Mailtrap | Free tier cho development |
| **Scheduling** | Spring Scheduler | Built-in, đủ cho use case |
| **Container** | Docker + Docker Compose | Easy setup, reproducible env |

## 3.2. Project Structure (Clean Architecture)

```
src/
├── main/
│   ├── java/com/hunghypebeast/ecommerce/
│   │   ├── EcommerceApplication.java
│   │   ├── config/                    # Configurations
│   │   │   ├── WebConfig.java
│   │   │   ├── SecurityConfig.java
│   │   │   └── SchedulerConfig.java
│   │   ├── domain/                    # Entities & Enums
│   │   │   ├── entity/
│   │   │   └── enums/
│   │   ├── repository/                # Data Access Layer
│   │   ├── service/                   # Business Logic
│   │   ├── controller/                # REST Controllers
│   │   │   ├── customer/              # Public APIs
│   │   │   └── admin/                 # Admin APIs
│   │   ├── dto/                       # Request/Response DTOs
│   │   │   ├── request/
│   │   │   └── response/
│   │   ├── exception/                 # Custom Exceptions & Handlers
│   │   ├── scheduler/                 # Background Jobs
│   │   └── util/                      # Utilities
│   └── resources/
│       ├── application.yml
│       ├── application-dev.yml
│       └── db/migration/              # Flyway migrations
├── test/
│   └── java/...                       # Unit & Integration tests
docker-compose.yml
Dockerfile
README.md
```

---

# PHỤ LỤC

## A. Enum Definitions

### OrderStatus
```
PENDING → CONFIRMED → PAID → PROCESSING → SHIPPING → DELIVERED
                  ↘                              ↗
                    → → → → CANCELLED → → → → →
```

### PaymentMethod
- `COD` - Cash on Delivery
- `BANK_TRANSFER` - Chuyển khoản (SePay)

### PaymentStatus
- `PENDING` - Chờ thanh toán
- `PAID` - Đã thanh toán
- `FAILED` - Thanh toán thất bại
- `REFUNDED` - Đã hoàn tiền

### ReservationStatus
- `ACTIVE` - Đang giữ hàng
- `CONFIRMED` - Đã chuyển thành order
- `EXPIRED` - Hết hạn, đã trả lại stock
- `CANCELLED` - Khách hủy

---

## B. Checklist Triển khai

- [ ] Setup Spring Boot project với dependencies
- [ ] Cấu hình Docker Compose (PostgreSQL)
- [ ] Tạo Flyway migrations cho schema
- [ ] Implement entities và repositories
- [ ] Implement Product Catalog APIs
- [ ] Implement Shopping Cart APIs
- [ ] Implement Stock Reservation logic
- [ ] Implement Checkout & Order APIs
- [ ] Implement Order Tracking
- [ ] Implement Email notification
- [ ] Implement Admin APIs
- [ ] Viết README.md
- [ ] Export Postman collection
- [ ] Test end-to-end flows
