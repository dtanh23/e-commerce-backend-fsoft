# E-Commerce Backend System - Phase 1

Backend API cho hệ thống E-commerce của **Hung Hypebeast** - Local Brand thời trang.

## 📋 Tính năng đã triển khai

- ✅ **Product Catalog** - Quản lý sản phẩm với variants (Size/Color), phân trang, filter
- ✅ **Shopping Cart** - Session-based cart, CRUD items, kiểm tra stock
- ✅ **Stock Reservation** - Giữ hàng 15 phút, xử lý race condition (Last Item)
- ✅ **Checkout & Order** - Tạo đơn hàng, COD payment
- ✅ **Order Tracking** - Public link không cần login
- ✅ **Email Notification** - Log-only mode (sẵn sàng tích hợp SMTP)
- ✅ **Admin APIs** - Quản lý đơn hàng, cập nhật trạng thái

## 🛠 Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Java 21 |
| Framework | Spring Boot 3.4.1 |
| Database | PostgreSQL 15 |
| ORM | Spring Data JPA + Hibernate 6.6 |
| Migration | Flyway |
| API Docs | SpringDoc OpenAPI (Swagger) |
| Scheduling | Spring Scheduler |
| Container | Docker + Docker Compose |

---

## 🚀 Quick Start

### Yêu cầu

- Java 21+
- Maven 3.8+ (hoặc dùng Maven Wrapper `./mvnw`)
- Docker & Docker Compose

### 1. Clone repository

```bash
git clone <repository-url>
cd e-commerce-backend
```

### 2. Khởi động PostgreSQL với Docker

```bash
docker-compose up -d
```

Database sẽ chạy tại:
- PostgreSQL: `localhost:5432`
- Adminer (DB UI): `http://localhost:8081`

**Thông tin kết nối:**
| Key | Value |
|-----|-------|
| Host | localhost |
| Port | 5432 |
| Database | ecommerce_db |
| Username | ecommerce_user |
| Password | ecommerce_pass |

### 3. Chạy ứng dụng

```bash
./mvnw spring-boot:run
```

Hoặc build và chạy:

```bash
./mvnw clean package -DskipTests
java -jar target/e-commerce-backend-0.0.1-SNAPSHOT.jar
```

### 4. Kiểm tra

- **API Base URL:** `http://localhost:8080`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **API Docs (JSON):** `http://localhost:8080/api-docs`

---

## 📡 API Endpoints

### Categories (2 endpoints)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/categories` | Lấy tất cả danh mục |
| GET | `/api/v1/categories/{slug}` | Lấy danh mục theo slug |

### Products (3 endpoints)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/products` | Lấy danh sách sản phẩm (phân trang, filter) |
| GET | `/api/v1/products/{slug}` | Lấy chi tiết sản phẩm theo slug |
| GET | `/api/v1/products/id/{id}` | Lấy chi tiết sản phẩm theo ID |

**Query Parameters cho `/api/v1/products`:**
- `page` (default: 0)
- `size` (default: 20)
- `categoryId` (optional)
- `minPrice`, `maxPrice` (optional)
- `sort`: `price_asc`, `price_desc`, `newest`

### Shopping Cart (5 endpoints)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/cart` | Lấy giỏ hàng |
| POST | `/api/v1/cart/items` | Thêm sản phẩm vào giỏ |
| PUT | `/api/v1/cart/items/{itemId}` | Cập nhật số lượng |
| DELETE | `/api/v1/cart/items/{itemId}` | Xóa sản phẩm |
| DELETE | `/api/v1/cart` | Xóa toàn bộ giỏ hàng |

**Headers:** `X-Session-Id: <UUID>` (bắt buộc)

### Checkout (2 endpoints)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/checkout` | Tạo đơn hàng từ giỏ hàng |
| POST | `/api/v1/orders/{orderNumber}/payment/confirm` | Xác nhận thanh toán |

### Orders (4 endpoints)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/orders/{orderNumber}` | Lấy chi tiết đơn hàng |
| GET | `/api/v1/orders/track/{trackingToken}` | Tracking đơn hàng (Public) |
| GET | `/api/v1/orders/admin/orders` | [Admin] Danh sách đơn hàng |
| PUT | `/api/v1/orders/admin/orders/{orderNumber}/status` | [Admin] Cập nhật trạng thái |

**Tổng cộng: 16 REST API endpoints**

---

## 🧪 Testing Guide

### 1. Test Products & Categories

```bash
# Lấy danh sách categories
curl http://localhost:8080/api/v1/categories

# Lấy sản phẩm với filter
curl "http://localhost:8080/api/v1/products?categoryId=1&minPrice=100000"
```

### 2. Test Shopping Cart

```bash
# Lấy giỏ hàng
curl -H "X-Session-Id: test-session-123" \
     http://localhost:8080/api/v1/cart

# Thêm sản phẩm vào giỏ
curl -X POST \
     -H "Content-Type: application/json" \
     -H "X-Session-Id: test-session-123" \
     -d '{"variantId": 1, "quantity": 2}' \
     http://localhost:8080/api/v1/cart/items
```

### 3. Test Checkout Flow

```bash
# Step 1: Checkout
curl -X POST \
     -H "Content-Type: application/json" \
     -H "X-Session-Id: test-session-123" \
     -d '{
       "customerName": "Nguyễn Văn A",
       "customerEmail": "test@example.com",
       "customerPhone": "0901234567",
       "shippingAddress": "123 Đường ABC, Quận 1, TP.HCM",
       "paymentMethod": "COD"
     }' \
     http://localhost:8080/api/v1/checkout

# Step 2: Lấy orderNumber từ response, sau đó confirm payment
curl -X POST \
     http://localhost:8080/api/v1/orders/ORD-XXXXXXXX-XXXXX/payment/confirm

# Step 3: Track order (dùng trackingToken từ response)
curl http://localhost:8080/api/v1/orders/track/<tracking-token>
```

### 4. Test Admin APIs

```bash
# Lấy danh sách đơn hàng
curl http://localhost:8080/api/v1/orders/admin/orders

# Cập nhật trạng thái đơn hàng
curl -X PUT \
     "http://localhost:8080/api/v1/orders/admin/orders/ORD-XXXXXXXX-XXXXX/status?status=PROCESSING"
```

---

## 📁 Project Structure

```
src/main/java/com/tanhdev/ecommercebackend/
├── config/           # Configurations (Swagger, Scheduling)
├── domain/           # Entities & Enums
│   ├── entity/       # JPA Entities (10 tables)
│   └── enums/        # OrderStatus, PaymentMethod, etc.
├── repository/       # Spring Data JPA Repositories
├── service/          # Business Logic
├── controller/       # REST Controllers
├── dto/              # Request/Response DTOs
├── mapper/           # Entity ↔ DTO Mappers
├── exception/        # Custom Exceptions & GlobalHandler
└── ...

src/main/resources/
├── application.yml           # Main config
└── db/migration/
    ├── V1__initial_schema.sql  # Create tables
    └── V2__seed_data.sql       # Sample data
```

---

## 🗄 Database

### Flyway Migrations

| Version | Description |
|---------|-------------|
| V1 | Create all tables (10 tables) |
| V2 | Seed sample data (6 products, 26 variants, 4 categories) |

### Reset Database

```bash
# Dừng và xóa volume
docker-compose down -v

# Khởi động lại (tự động chạy migrations + seed data)
docker-compose up -d
```

---

## ⚙️ Configuration

### application.yml

```yaml
# Database
spring.datasource.url: jdbc:postgresql://localhost:5432/ecommerce_db

# Stock Reservation timeout (minutes)
app.reservation.timeout-minutes: 15
```

### Email Configuration

Hiện tại email được **log ra console** (mock mode). Để tích hợp SMTP thật:

1. Uncomment phần mail config trong `application.yml`
2. Set environment variables:
```bash
export MAILTRAP_USERNAME=your-username
export MAILTRAP_PASSWORD=your-password
```

---

## 📚 Documentation

| File | Description |
|------|-------------|
| [Technical_Report.md](docs/Technical_Report.md) | ERD, API Design, Sequence Diagrams |
| [Shopping_Cart_API_Testing_Guide.md](docs/Shopping_Cart_API_Testing_Guide.md) | Chi tiết test Shopping Cart |
| [Stock_Reservation_Implementation_Plan.md](docs/Stock_Reservation_Implementation_Plan.md) | Thiết kế Stock Reservation |
| [Checkout_Order_Implementation_Plan.md](docs/Checkout_Order_Implementation_Plan.md) | Thiết kế Checkout & Order |

---

## 🔧 Development

### Build

```bash
./mvnw clean package -DskipTests
```

### Run Tests

```bash
./mvnw test
```

### Check Logs

Khi chạy, xem logs để thấy:
- Stock Reservation cleanup job chạy mỗi phút
- Email notifications (log-only mode)

---

## 📝 License

Private - Hung Hypebeast © 2026
