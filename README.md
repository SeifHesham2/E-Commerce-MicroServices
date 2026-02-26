# 🛒 ShopFlow — E-Commerce Microservices Platform

> A production-ready, fully containerized e-commerce backend built with **Spring Boot**, **Spring Cloud**, and **Docker**.

---

## 📐 Architecture Overview

```
                         ┌─────────────────┐
                         │    Frontend      │  :3000
                         │  (HTML/JS/CSS)   │
                         └────────┬─────────┘
                                  │
                         ┌────────▼─────────┐
                         │   API Gateway     │  :8080
                         │ (Spring Cloud GW) │
                         │ JWT Validation    │
                         └──┬───┬───┬───┬───┘
                            │   │   │   │
              ┌─────────────┘   │   │   └─────────────┐
              │                 │   │                   │
     ┌────────▼────┐  ┌─────────▼─┐ │ ┌───────────────▼───┐
     │ Auth Service│  │  Product  │ │ │  Inventory Service  │
     │   :8081     │  │  Service  │ │ │      :8083          │
     │ JWT + Flyway│  │  :8082    │ │ │   Redis Cache       │
     └─────────────┘  │  Redis    │ │ └─────────────────────┘
                      │  Cache    │ │
                      └───────────┘ │
                                    │
                            ┌───────▼──────┐
                            │ Order Service │
                            │    :8084      │
                            └──────────────┘

     ┌────────────────────────────────────────────────┐
     │              Service Discovery                   │
     │         Eureka Server  :8761                     │
     └──────────────────────────────────────────────────┘

     ┌────────────────────────────────────────────────┐
     │              Infrastructure                      │
     │   MySQL :3307   │   Redis :6379                 │
     └──────────────────────────────────────────────────┘
```

---

## 🚀 Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Java 17 |
| **Framework** | Spring Boot 4.0.3 |
| **Service Discovery** | Spring Cloud Netflix Eureka |
| **API Gateway** | Spring Cloud Gateway |
| **Security** | JWT (JSON Web Tokens) |
| **ORM** | Spring Data JPA + Hibernate |
| **Database** | MySQL 8 |
| **Caching** | Redis 7 + Spring Cache |
| **Migrations** | Flyway |
| **Mapping** | MapStruct |
| **Boilerplate** | Lombok |
| **Containerization** | Docker + Docker Compose |
| **Build Tool** | Maven |

---

## 📦 Services

| Service | Port | Description |
|---|---|---|
| `api-gateway` | 8080 | Single entry point — JWT validation, load-balanced routing |
| `auth-service` | 8081 | User registration/login, JWT issuance |
| `product-service` | 8082 | Product catalog management with Redis caching |
| `inventory-service` | 8083 | Stock tracking with Redis caching |
| `order-service` | 8084 | Order placement and management |
| `eureka-server` | 8761 | Service registry & discovery |
| `frontend` | 3000 | Admin dashboard (served via Nginx) |

---

## 🗂️ Project Structure

```
E-Commerce-MicroServices/
├── Api-Gateway/
├── Auth-Service/
├── Eureka-Server/
├── Frontend/
├── Inventory-Service/
├── Order-Service/
├── Product-Service/
├── db-init/                  # SQL init scripts per service
│   ├── auth-db-init.sql
│   ├── product-db-init.sql
│   ├── inventory-db-init.sql
│   └── order-db-init.sql
└── docker-compose.yml
```

---

## ⚡ Quick Start

### Prerequisites
- [Docker](https://www.docker.com/) & Docker Compose
- Git

### Run the full stack

```bash
# 1. Clone the repository
git clone https://github.com/<YOUR_USERNAME>/E-Commerce-MicroServices.git
cd E-Commerce-MicroServices

# 2. Start all services
docker compose up --build

# 3. Access the application
# Frontend:      http://localhost:3000
# API Gateway:   http://localhost:8080
# Eureka:        http://localhost:8761
```

> ⚠️ **First startup** may take ~2-3 minutes as Docker builds all images and the database initializes.

---

## 🔌 API Endpoints (via Gateway)

All requests go through `http://localhost:8080`:

| Method | Path | Description | Auth Required |
|---|---|---|---|
| `POST` | `/auth/register` | Register a new user | ❌ |
| `POST` | `/auth/login` | Login & get JWT token | ❌ |
| `GET` | `/products` | List all products | ✅ |
| `POST` | `/products` | Create product | ✅ |
| `GET` | `/inventory` | Get inventory status | ✅ |
| `PUT` | `/inventory/{id}` | Update stock | ✅ |
| `POST` | `/orders` | Place an order | ✅ |
| `GET` | `/orders` | List orders | ✅ |

---

## 🐳 Docker Services

The `docker-compose.yml` orchestrates the entire stack with:
- **Health checks** on every service before dependent services start
- **Named volumes** for MySQL and Redis data persistence
- **Shared bridge network** (`micro-net`) for inter-service communication
- **Automatic DB initialization** via SQL scripts mounted into MySQL

---

## 🔐 Security

- JWT tokens are issued by `auth-service` and **validated at the gateway level** — no token reaches downstream services without being verified first.
- Change the default JWT secret before going to production:
  ```yaml
  JWT_SECRET: "YOUR_SECURE_SECRET_KEY_AT_LEAST_32_CHARS"
  ```

---

## 🛠️ Development

Each service can be run independently during development:

```bash
# Example: run product-service locally
cd Product-Service/product-service
./mvnw spring-boot:run
```

Make sure MySQL and Redis are running locally, or use:

```bash
docker compose up mysql-db redis eureka-server
```

---

## 📄 License

This project is open-source and available under the [MIT License](LICENSE).
