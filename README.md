# 🛒 OrderHub — E-Commerce Microservices

OrderHub is a scalable e-commerce backend built with **Java**, **Spring Boot 3**, and **Spring Cloud Microservices**. It demonstrates production-ready backend patterns including centralized API Gateway routing, **Resilience4j** circuit breaking, **Redis** rate limiting & caching, **JWT + Role-Based Access Control (RBAC)**, **RabbitMQ** async messaging with **Retry & Dead-Letter Queues (DLQ)**, **Stripe test-mode** payment & webhook handling, and **centralized Swagger / OpenAPI** documentation.

---

## 🚀 Tech Stack

- **Language & Build**: Java 21 (target 17), Maven (multi-module)
- **Frameworks**: Spring Boot 3.3.5, Spring Cloud 2023.0.3 (Gateway, Eureka)
- **Security**: Spring Security, JWT Authentication, `@PreAuthorize` Role-Based Access (`ADMIN`, `SELLER`, `CUSTOMER`)
- **Database**: MySQL 8.0 (Database per Service), Spring Data JPA (Hibernate), H2 (for unit/context tests)
- **Caching & Rate Limiting**: Redis 7 (`@Cacheable` / `@CacheEvict` in Product Service, `RequestRateLimiter` at API Gateway)
- **Messaging**: RabbitMQ 3 (3-attempt exponential retry + Dead-Letter Exchange `orderhub.dlx` & `.dlq` queues)
- **Fault Tolerance**: Resilience4j Circuit Breaker with Gateway fallback endpoints
- **Payments**: Stripe Test-Mode PaymentIntent API + Webhook handler (works with `STRIPE_SECRET_KEY` or built-in test simulation)
- **API Docs**: Centralized Swagger UI (`springdoc-openapi`) at the API Gateway
- **Containers**: Docker & Docker Compose

---

## 🏗️ Microservices & Ports

| Service | Host Port | Container Port | Description |
|---|---|---|---|
| **API Gateway** | `8091` | `8091` | Single entry point, rate limiting, circuit breaker, centralized Swagger UI |
| **Eureka Registry** | `8762` | `8761` | Service discovery dashboard |
| **User Service** | `18081` | `8081` | Registration, login, JWT generation, role management |
| **Product Service** | `18082` | `8082` | Product CRUD, stock/price management, Redis caching |
| **Order Service** | `18083` | `8083` | Order placement, payment verification, confirmation, cancellation |
| **Payment Service** | `18084` | `8084` | Stripe test-mode PaymentIntent, webhook processing, payment records |
| **Email Service** | `8085` | `8085` | Async order & payment email notifications via Gmail SMTP + RabbitMQ DLQ |
| **MySQL** | `3308` | `3306` | Relational storage (auto-creates per-service databases) |
| **RabbitMQ** | `5672` / `15672` | `5672` / `15672` | Message broker & Management UI (`guest` / `guest`) |
| **Redis** | `16379` | `6379` | Product cache & API Gateway rate limiter |

---

## ⚙️ Architecture & Order Flow

```text
                    Client
                      │
                      ▼
          API Gateway (:8091)
    [Rate Limiter + Circuit Breaker + Swagger]
                      │
     ┌────────────────┼────────────────┬────────────────┐
     ▼                ▼                ▼                ▼
User Service   Product Service   Order Service   Payment Service
                   (Redis)             │                │
                                       └───────┬────────┘
                                               ▼
                                           RabbitMQ
                                    [Retry 3x -> orderhub.dlx]
                                               │
                                               ▼
                                         Email Service
```

### End-to-End Online Order Flow
1. **Register & Login**: User registers (`POST /api/user/register`) and gets a JWT (`POST /api/auth/jwt/token`).
2. **Create Product**: `SELLER` or `ADMIN` creates products (`POST /api/product/create`).
3. **Place Order**: Customer places an order (`POST /api/order/place-order` with `paymentMode: "ONLINE"`). Order starts as `PLACED`.
4. **Create Payment Intent**: Customer initiates payment (`POST /api/payment/create-intent`), receiving a `paymentIntentId`.
5. **Payment Webhook**: Gateway/webhook (`POST /api/payment/webhook` with `payment_intent.succeeded`) marks payment `SUCCESS` and publishes a receipt email event.
6. **Confirm Order**: Customer calls `POST /api/order/confirm-order`. `order-service` verifies `SUCCESS` status with `payment-service` (rejects if unpaid), deducts stock via RabbitMQ, marks order `CONFIRMED`, and triggers a confirmation email.

---

## 🛠️ Setup & Run

### 1. Environment Files
Each service reads its configuration from its own `.env` file (excluded from Git via `.gitignore`). Create `.env` files in:
- `api-gateway/.env` (`SPRING_DATA_REDIS_HOST=redis`, `SPRING_DATA_REDIS_PORT=6379`)
- `user-service/.env` (`JWT_SECRET`, `ORDER_HUB_DB_URL`, `ORDER_HUB_DB`, `ORDER_HUB_DB_PASS`)
- `product-service/.env` (`JWT_SECRET`, `OH_MQ_*`, `OH_PRODUCT_*`, `PRODUCT_*_QUEUE`, `SPRING_DATA_REDIS_*`)
- `order-service/.env` (`JWT_SECRET`, `OH_ORDER_*`, `OH_MQ_*`, `*_QUEUE`, `OH_EMAIL_QUEUE`)
- `payment-service/.env` (`JWT_SECRET`, `OH_MQ_*`, `OH_PAYMENT_*`, `PAYMENT_QUEUE`, `OH_EMAIL_PAYMENT_QUEUE`, optional `STRIPE_SECRET_KEY`)
- `email-service/.env` (`JWT_SECRET`, `OH_MQ_*`, `OH_EMAIL_*`, `OH_MAIL_USERNAME`, `OH_MAIL_PASSWORD` using a 16-char Gmail App Password)

### 2. Build & Test with Maven
```powershell
mvn clean package
```
*(Tests run with in-memory H2 databases and do not require external MySQL/RabbitMQ/Redis.)*

### 3. Start with Docker Compose
```powershell
docker compose up --build -d
```

Stop all containers:
```powershell
docker compose down
```

---

## 🧪 Testing the APIs

Open the **Centralized Swagger UI** at:
- **Swagger UI**: `http://localhost:8091/swagger-ui.html`
- **Eureka Dashboard**: `http://localhost:8762`
- **RabbitMQ Management**: `http://localhost:15672` (`guest` / `guest`)

Use the top-right dropdown in Swagger UI to switch between **User Service**, **Product Service**, **Order Service**, and **Payment Service**, and click **Authorize** to paste your `Bearer <JWT>`.

---

## 📂 Project Structure

```text
OrderHub-main
├── service-registry
├── api-gateway
├── user-service
├── product-service
├── order-service
├── payment-service
├── email-service
├── docker-compose.yml
├── pom.xml
└── README.md
```

---

## 👨‍💻 Author

**Syed Abdul Rahman**  
Java Backend Developer
