# Shipping Estimator — Jumbotail

Production-grade shipping cost estimation service built with Spring Boot 3, Hexagonal Architecture (Ports & Adapters), Strategy Pattern, Redis caching, Flyway migrations, Resilience4j, and Docker.

---

## Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        Inbound Adapters                          │
│           REST Controllers  ←  HTTP  ←  Swagger UI              │
└──────────────────────────┬──────────────────────────────────────┘
                           │ (Inbound Ports)
┌──────────────────────────▼──────────────────────────────────────┐
│                      Application Layer                           │
│          ShippingServiceImpl  |  WarehouseServiceImpl            │
└──────────────────────────┬──────────────────────────────────────┘
                           │ (Domain logic)
┌──────────────────────────▼──────────────────────────────────────┐
│                        Domain Layer  (pure Java)                 │
│   Models: Customer | Seller | Product | Warehouse               │
│   Strategy: AeroplaneStrategy | TruckStrategy | MiniVanStrategy │
│   Service: GeoCalculator (Haversine)                            │
│   Ports: CustomerRepo | SellerRepo | ProductRepo | WarehouseRepo │
└──────────────────────────┬──────────────────────────────────────┘
                           │ (Outbound Ports)
┌──────────────────────────▼──────────────────────────────────────┐
│                     Outbound Adapters                            │
│   JPA Adapters ──→ PostgreSQL (Flyway migrations)               │
│   Redis Cache ──→ nearestWarehouse, shippingCharge              │
└─────────────────────────────────────────────────────────────────┘
```

### Why Hexagonal Architecture?

- **Domain models** are pure Java — no JPA annotations, no Spring dependencies
- **JPA Entities** live in the infrastructure layer (separate concern)
- **Ports** define contracts; adapters implement them
- Swap PostgreSQL for MongoDB? Only the adapter changes. Business logic stays untouched.
- Domain unit tests run in milliseconds with no Spring context

---

## Transport Mode Selection (Strategy Pattern)

| Mode        | Distance       | Rate            | ETA (express) | ETA (standard) |
|-------------|----------------|-----------------|---------------|----------------|
| AEROPLANE   | ≥ 500 km       | Rs 1.00/km/kg   | 1 day         | 3 days         |
| TRUCK       | 100 – 499 km   | Rs 2.00/km/kg   | 1–2 days      | 3–4 days       |
| MINI_VAN    | < 100 km       | Rs 3.00/km/kg   | 1 day         | 3 days         |

**Charge formula:**
- `standard` = Rs 10 (base) + transport charge
- `express`  = Rs 10 (base) + Rs 1.20/kg surcharge + transport charge

---

## API Endpoints

| Method | Path                              | Description                                    |
|--------|-----------------------------------|------------------------------------------------|
| GET    | `/api/v1/warehouse/nearest`       | Nearest warehouse for a seller (Haversine)     |
| GET    | `/api/v1/shipping-charge`         | Shipping charge by warehouse + customer        |
| POST   | `/api/v1/shipping-charge/calculate` | Full calculation (seller → warehouse → customer) |
| POST   | `/api/v1/shipping-charge/bulk`    | Bulk shipping estimates                        |
| GET    | `/api/v1/shipping-charge/rate-card` | Transport modes and pricing                  |
| GET    | `/actuator/health`                | Health (DB + Redis + warehouse availability)   |
| GET    | `/actuator/metrics`               | Micrometer metrics                             |
| GET    | `/actuator/prometheus`            | Prometheus scrape endpoint                     |
| GET    | `/docs`                           | Swagger UI                                     |

### Example: Full Shipping Calculation

```bash
curl -X POST http://localhost:8080/api/v1/shipping-charge/calculate \
  -H "Content-Type: application/json" \
  -H "X-Correlation-Id: my-request-123" \
  -d '{
    "sellerId": 1,
    "productId": 1,
    "customerId": 3,
    "deliverySpeed": "express"
  }'
```

Response:
```json
{
  "warehouseId": 1,
  "warehouseName": "JT Warehouse — Bengaluru Central",
  "shippingCharge": 1764.50,
  "transportMode": "AEROPLANE",
  "distanceKm": 1749.45,
  "estimatedDeliveryDays": 1,
  "deliverySpeed": "express"
}
```

### Example: Bulk Shipping

```bash
curl -X POST http://localhost:8080/api/v1/shipping-charge/bulk \
  -H "Content-Type: application/json" \
  -d '[
    {"sellerId": 1, "productId": 1, "customerId": 1, "deliverySpeed": "standard"},
    {"sellerId": 2, "productId": 2, "customerId": 4, "deliverySpeed": "express"}
  ]'
```

---

## Local Development (No Docker)

```bash
# Clone and run with in-memory H2 (no setup needed)
cd shipping-estimator
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Open:
- Swagger UI: http://localhost:8080/docs
- H2 Console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:shipping_db`)
- Health: http://localhost:8080/actuator/health

---

## Local Development (Docker Compose — Full Stack)

```bash
# Build and start everything (app + PostgreSQL + Redis)
docker-compose up --build

# Stop
docker-compose down -v
```

---

## Running Tests

```bash
# All tests (dev profile — uses H2)
./mvnw test

# With coverage report
./mvnw verify
```

---

## Deployment — Railway.app

**Step 1:** Push to GitHub
```bash
git init
git add .
git commit -m "feat: production-grade shipping estimator"
git remote add origin https://github.com/YOUR_USERNAME/shipping-estimator.git
git push -u origin main
```

**Step 2:** Deploy on Railway
1. Go to [railway.app](https://railway.app) → New Project → Deploy from GitHub repo
2. Select your repository
3. Click **+ New** → Add **PostgreSQL** (auto-sets `DATABASE_URL`)
4. Click **+ New** → Add **Redis** (auto-sets `REDIS_URL`)
5. Set environment variables:
   - `SPRING_PROFILES_ACTIVE` = `prod`
   - `DB_URL` = `${{Postgres.DATABASE_URL}}`
   - `DB_USER` = `${{Postgres.PGUSER}}`
   - `DB_PASS` = `${{Postgres.PGPASSWORD}}`
   - `REDIS_URL` = `${{Redis.REDIS_URL}}`
6. Railway auto-deploys from your Dockerfile

**Live Swagger UI:** `https://<your-app>.up.railway.app/docs`

---

## Project Structure

```
src/main/java/com/jumbotail/shipping/
├── ShippingApplication.java
├── domain/                          ← Pure Java, zero Spring deps
│   ├── model/                       ← Customer, Seller, Product, Warehouse
│   ├── strategy/                    ← TransportStrategy + 3 implementations
│   ├── service/                     ← GeoCalculator (Haversine)
│   ├── port/in/                     ← ShippingUseCase, WarehouseUseCase
│   ├── port/out/                    ← Repository interfaces
│   └── exception/                   ← Domain exceptions
├── application/                     ← Use case implementations
│   ├── ShippingServiceImpl.java     ← Resilience4j @RateLimiter
│   └── WarehouseServiceImpl.java    ← Resilience4j @CircuitBreaker + @Cacheable
├── infrastructure/
│   ├── adapter/in/rest/             ← Spring MVC controllers
│   ├── adapter/in/dto/              ← Request/Response DTOs
│   ├── adapter/out/persistence/     ← JPA adapters implementing outbound ports
│   │   └── entity/                  ← JPA entities (infra concern, not domain)
│   ├── config/                      ← RedisConfig, OpenApiConfig, HealthIndicator
│   └── exception/                   ← GlobalExceptionHandler, CorrelationIdFilter
└── shared/mapper/                   ← MapStruct entity ↔ domain mappers
```

---

## Key Design Decisions

| Decision | Choice | Why |
|---|---|---|
| Architecture | Hexagonal | Domain isolation, testability, swappable infra |
| Transport selection | Strategy Pattern | Open/closed principle, easily extensible |
| Distance | Haversine formula | Accurate great-circle distance on Earth |
| Migrations | Flyway | Version-controlled schema, safer than `ddl-auto` |
| Caching | Redis (prod) / Simple (dev) | Profile-aware, no local Redis needed for dev |
| Fault tolerance | Resilience4j | Circuit breaker + rate limiter with Actuator metrics |
| Observability | Micrometer + Prometheus | Industry-standard metrics, Grafana-compatible |
| Correlation IDs | MDC logging filter | End-to-end request tracing |
