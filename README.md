# E-Commerce Backend System - Phase 1

Backend API cho hệ thống E-commerce của **Hung Hypebeast** - Local Brand thời trang.

## 📋 Tính năng

- ✅ Product Catalog với variants (Size/Color)
- ✅ Shopping Cart (Session-based)
- ✅ Stock Reservation (Giữ hàng 15 phút)
- ✅ Checkout & Order (COD, Bank Transfer)
- ✅ Order Tracking (Public link không cần login)
- ✅ Email Notification
- ✅ Admin APIs

## 🛠 Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Java 21 |
| Framework | Spring Boot 4.0 |
| Database | PostgreSQL 15 |
| ORM | Spring Data JPA + Hibernate |
| Migration | Flyway |
| API Docs | SpringDoc OpenAPI (Swagger) |
| Email | Spring Mail |
| Container | Docker + Docker Compose |

## 🚀 Quick Start

### Yêu cầu

- Java 21+
- Maven 3.8+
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

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- API Docs: `http://localhost:8080/api-docs`

## 📁 Project Structure

```
src/main/java/com/tanhdev/ecommercebackend/
├── config/           # Configurations
├── domain/           # Entities & Enums
│   ├── entity/
│   └── enums/
├── repository/       # Data Access Layer
├── service/          # Business Logic
├── controller/       # REST Controllers
│   ├── customer/     # Public APIs
│   └── admin/        # Admin APIs
├── dto/              # Request/Response DTOs
├── exception/        # Custom Exceptions
├── scheduler/        # Background Jobs
└── util/             # Utilities

src/main/resources/
├── application.yml           # Main config
├── db/migration/
│   ├── V1__initial_schema.sql  # Create tables
│   └── V2__seed_data.sql       # Sample data
```

## 🗄 Database

### Entity Relationship Diagram

Xem file `docs/Technical_Report.md` để biết chi tiết ERD.

### Migration

Flyway tự động chạy migrations khi khởi động. Các migration files:

| Version | Description |
|---------|-------------|
| V1 | Create all tables (10 tables) |
| V2 | Seed sample data (6 products, 26 variants) |

### Reset Database

```bash
# Dừng và xóa volume
docker-compose down -v

# Khởi động lại (tự động chạy migrations)
docker-compose up -d
```

## 📧 Email Configuration

### Development (Mailtrap)

1. Tạo tài khoản tại [Mailtrap](https://mailtrap.io)
2. Copy credentials và set biến môi trường:

```bash
export MAILTRAP_USERNAME=your-username
export MAILTRAP_PASSWORD=your-password
```

### Mock Mode

Mặc định email được log ra console thay vì gửi thật.

## 🔐 Admin API

Admin APIs yêu cầu header `X-Admin-Api-Key`:

```bash
curl -H "X-Admin-Api-Key: dev-admin-key-change-in-production" \
     http://localhost:8080/api/v1/admin/orders
```

## 📚 API Documentation

### Swagger UI

Truy cập `http://localhost:8080/swagger-ui.html` để xem và test APIs.

### Postman Collection

Import file `docs/postman_collection.json` vào Postman.

## 🧪 Testing

```bash
# Chạy tất cả tests
./mvnw test

# Chạy test với coverage report
./mvnw test jacoco:report
```

## 📝 License

Private - Hung Hypebeast © 2026
