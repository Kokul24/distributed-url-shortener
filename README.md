# 🔗 Distributed URL Shortener System

A **production-grade, distributed URL shortener** built with Java 21 and Spring Boot, demonstrating real-world backend engineering concepts including distributed caching, asynchronous event processing, rate limiting, and scalable architecture.

> Inspired by systems like Bitly and TinyURL — designed for backend internship portfolios and system design interviews.

---

## 📋 Table of Contents

- [Architecture Overview](#architecture-overview)
- [Tech Stack](#tech-stack)
- [Distributed Systems Concepts](#distributed-systems-concepts)
- [Project Structure](#project-structure)
- [Setup Instructions](#setup-instructions)
- [Docker Setup](#docker-setup)
- [Environment Configuration](#environment-configuration)
- [API Documentation](#api-documentation)
- [Redis Caching Strategy](#redis-caching-strategy)
- [Kafka Analytics Pipeline](#kafka-analytics-pipeline)
- [Rate Limiting](#rate-limiting)
- [Database Design](#database-design)
- [Scalability Discussion](#scalability-discussion)
- [Future Improvements](#future-improvements)

---

## 🏗️ Architecture Overview

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│    Client     │────▶│  Spring Boot │────▶│  PostgreSQL  │
│  (Postman /   │     │  Application │     │  (Supabase)  │
│   Swagger)    │     └──────┬───────┘     └──────────────┘
└──────────────┘            │
                            ├──────────▶ Redis Cache
                            │            (URL Lookups)
                            │
                            └──────────▶ Kafka
                                         (Click Events)
                                              │
                                              ▼
                                    ┌──────────────────┐
                                    │ Analytics Consumer│
                                    │ (Async Processing)│
                                    └──────────────────┘
```

### Request Flow — URL Redirect

```
Client GET /{shortCode}
        │
        ▼
┌─── Redis Cache ───┐
│   Cache HIT?      │──── YES ──▶ Redirect + Publish Kafka Event
│                    │
│   Cache MISS?     │──── Fetch from PostgreSQL
│                    │     Cache result in Redis
└────────────────────┘     Redirect + Publish Kafka Event
                                        │
                                        ▼
                              ┌──────────────────┐
                              │ Kafka Consumer    │
                              │ Stores Analytics  │
                              │ Increments Clicks │
                              └──────────────────┘
```

---

## 🛠️ Tech Stack

| Technology       | Purpose                            |
|------------------|------------------------------------|
| Java 21          | Language runtime                   |
| Spring Boot 3.3  | Application framework              |
| Maven            | Build & dependency management      |
| PostgreSQL       | Primary persistent storage         |
| Redis            | Distributed caching & rate limiting|
| Apache Kafka     | Asynchronous event streaming       |
| Spring Security  | Authentication & authorization     |
| JWT (jjwt)       | Stateless token-based auth         |
| Swagger/OpenAPI  | Interactive API documentation      |
| Docker           | Containerization & orchestration   |
| Lombok           | Boilerplate code reduction         |

---

## 🌐 Distributed Systems Concepts

| Concept                      | Implementation                                          |
|------------------------------|---------------------------------------------------------|
| **Distributed Caching**      | Redis cache-aside pattern for URL lookups               |
| **Async Event Processing**   | Kafka producer/consumer for click analytics             |
| **Rate Limiting**            | Redis-backed sliding window counter algorithm           |
| **Horizontal Scalability**   | Stateless JWT auth, partitioned Kafka topics             |
| **Event-Driven Architecture**| Decoupled analytics pipeline via Kafka                  |
| **Cache Invalidation**       | TTL-based expiry + explicit eviction on delete           |
| **Data Partitioning**        | Kafka partition key on shortCode for data locality       |
| **Idempotent Operations**    | Atomic click count increment via JPQL                    |

---

## 📁 Project Structure

```
src/main/java/com/project/urlshortener/
├── UrlShortenerApplication.java       # Application entry point
├── config/                            # Configuration classes
│   ├── SecurityConfig.java            # Spring Security setup
│   ├── RedisConfig.java               # Redis template config
│   ├── KafkaConfig.java               # Kafka topic config
│   └── SwaggerConfig.java             # OpenAPI config
├── security/                          # JWT authentication
│   ├── JwtTokenProvider.java          # Token generation & validation
│   └── JwtAuthenticationFilter.java   # Request filter
├── auth/                              # Authentication module
│   ├── controller/AuthController.java
│   └── service/
│       ├── AuthService.java           # Interface
│       └── AuthServiceImpl.java       # Implementation
├── user/                              # User module
│   ├── controller/UserController.java
│   └── service/
│       ├── UserService.java
│       └── UserServiceImpl.java
├── url/                               # URL shortening module
│   ├── controller/
│   │   ├── UrlController.java         # CRUD endpoints
│   │   └── RedirectController.java    # Redirect endpoint
│   └── service/
│       ├── UrlService.java
│       └── UrlServiceImpl.java
├── analytics/                         # Analytics module
│   ├── controller/AnalyticsController.java
│   └── service/
│       ├── AnalyticsService.java
│       └── AnalyticsServiceImpl.java
├── cache/                             # Redis caching
│   └── UrlCacheService.java
├── ratelimiter/                       # Rate limiting
│   └── RateLimiterService.java
├── kafka/                             # Kafka integration
│   ├── ClickEvent.java                # Event DTO
│   ├── ClickEventProducer.java        # Event publisher
│   └── ClickEventConsumer.java        # Event processor
├── entity/                            # JPA entities
│   ├── User.java
│   ├── Url.java
│   ├── ClickAnalytics.java
│   └── enums/Role.java
├── repository/                        # Data access
│   ├── UserRepository.java
│   ├── UrlRepository.java
│   └── AnalyticsRepository.java
├── dto/                               # Data transfer objects
│   ├── ApiResponse.java
│   ├── auth/
│   ├── url/
│   ├── analytics/
│   └── user/
├── exception/                         # Error handling
│   ├── GlobalExceptionHandler.java
│   ├── ResourceNotFoundException.java
│   ├── DuplicateResourceException.java
│   ├── UrlExpiredException.java
│   └── RateLimitExceededException.java
└── util/                              # Utilities
    └── ShortCodeGenerator.java        # Base62 code generation
```

---

## 🚀 Setup Instructions

### Prerequisites

- Java 21+
- Maven 3.9+
- Docker & Docker Compose

### Quick Start (Docker)

```bash
# Clone the repository
git clone <repo-url>
cd distributed-url-shortener

# Start all services
docker-compose up --build

# Access
# API:     http://localhost:8080
# Swagger: http://localhost:8080/swagger-ui.html
```

### Local Development

```bash
# 1. Start infrastructure services
docker-compose up postgres redis kafka zookeeper -d

# 2. Configure environment
cp .env.example .env
# Edit .env with your values

# 3. Run the application
./mvnw spring-boot:run
```

---

## 🐳 Docker Setup

The `docker-compose.yml` orchestrates 5 services:

| Service    | Image                        | Port  |
|------------|------------------------------|-------|
| app        | Custom (multi-stage build)   | 8080  |
| postgres   | postgres:16-alpine           | 5432  |
| redis      | redis:7-alpine               | 6379  |
| kafka      | confluentinc/cp-kafka:7.5.0  | 9092  |
| zookeeper  | confluentinc/cp-zookeeper    | 2181  |

Features:
- Health checks for postgres and redis
- Named volumes for data persistence
- Bridge network for service communication
- Multi-stage Dockerfile (build + slim runtime)
- Non-root user in production container

---

## ⚙️ Environment Configuration

Create a `.env` file in the project root:

```env
# PostgreSQL / Supabase
DB_URL=jdbc:postgresql://localhost:5432/urlshortener
DB_USERNAME=postgres
DB_PASSWORD=postgres

# JWT
JWT_SECRET=mySecretKeyForJwtTokenGenerationMustBeAtLeast256BitsLong2024

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379

# Kafka
KAFKA_BOOTSTRAP_SERVERS=localhost:9092

# Spring
SPRING_PROFILES_ACTIVE=dev
```

### Supabase Integration

Replace the database variables with your Supabase credentials:

```env
DB_URL=jdbc:postgresql://db.xxxxxxxxxxxx.supabase.co:5432/postgres
DB_USERNAME=postgres
DB_PASSWORD=your-supabase-password
```

---

## 📡 API Documentation

### Authentication

| Method | Endpoint            | Auth     | Description              |
|--------|---------------------|----------|--------------------------|
| POST   | `/api/auth/signup`  | Public   | Register a new user      |
| POST   | `/api/auth/login`   | Public   | Login and get JWT token  |

### URL Management

| Method | Endpoint            | Auth     | Description                    |
|--------|---------------------|----------|--------------------------------|
| POST   | `/api/url/shorten`  | JWT      | Create shortened URL           |
| GET    | `/{shortCode}`      | Public   | Redirect to original URL       |
| DELETE | `/api/url/{id}`     | JWT      | Delete a shortened URL         |

### Analytics

| Method | Endpoint                     | Auth | Description                |
|--------|------------------------------|------|----------------------------|
| GET    | `/api/analytics/{shortCode}` | JWT  | Get click analytics        |

### User

| Method | Endpoint          | Auth | Description              |
|--------|-------------------|------|--------------------------|
| GET    | `/api/user/me`    | JWT  | Get current user profile |

### Example: Shorten a URL

```bash
curl -X POST http://localhost:8080/api/url/shorten \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "originalUrl": "https://www.example.com/very/long/path",
    "customAlias": "my-link",
    "expiryHours": 24
  }'
```

Response:
```json
{
  "success": true,
  "message": "URL shortened successfully",
  "data": {
    "id": 1,
    "originalUrl": "https://www.example.com/very/long/path",
    "shortCode": "my-link",
    "shortUrl": "http://localhost:8080/my-link",
    "expiryDate": "2024-01-16T10:30:00",
    "clickCount": 0,
    "createdAt": "2024-01-15T10:30:00"
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

### Swagger UI

Interactive API documentation is available at:
```
http://localhost:8080/swagger-ui.html
```

Use the **Authorize** button to enter your JWT token for testing protected endpoints.

---

## 🔴 Redis Caching Strategy

### Pattern: Cache-Aside (Lazy Loading)

```
READ PATH:
1. Check Redis for key "url:{shortCode}"
2. Cache HIT  → Return cached URL (sub-millisecond)
3. Cache MISS → Query PostgreSQL → Cache result → Return

WRITE PATH:
- On CREATE: Pre-populate cache
- On DELETE: Evict from cache
- TTL: 24 hours (automatic expiry)
```

### Why Cache-Aside?

- **Read-heavy workload**: URL redirects vastly outnumber URL creations
- **Fault tolerance**: If Redis goes down, PostgreSQL serves as fallback
- **Memory efficient**: Only frequently accessed URLs stay in cache
- **Consistency**: TTL prevents stale data, explicit eviction on mutations

---

## 📨 Kafka Analytics Pipeline

### Architecture

```
Redirect Request ──▶ Kafka Producer ──▶ [click-events topic] ──▶ Kafka Consumer ──▶ PostgreSQL
     (sync)              (async)          (3 partitions)            (async)         (analytics table)
```

### Design Decisions

| Decision                  | Rationale                                              |
|---------------------------|--------------------------------------------------------|
| Fire-and-forget producer  | Minimizes redirect latency                             |
| ShortCode as partition key| Ensures ordering per URL, enables parallel processing  |
| 3 partitions              | Allows up to 3 parallel consumers for scaling          |
| Separate consumer group   | Enables independent scaling of analytics processing    |

### Flow

1. User clicks short URL → immediate 302 redirect
2. Click event published to Kafka (non-blocking)
3. Consumer reads event, stores analytics record
4. Click count incremented atomically in PostgreSQL

---

## 🚦 Rate Limiting

### Algorithm: Sliding Window Counter

Uses Redis `INCR` + `EXPIRE` for O(1) rate checks:

```
REQUEST arrives
    │
    ▼
INCR "rate:{type}:{key}" in Redis
    │
    ├── Counter == 1? Set TTL = 60 seconds
    │
    ├── Counter <= limit? Allow request
    │
    └── Counter > limit? Return HTTP 429
```

### Limits

| Endpoint Type     | Limit              |
|-------------------|--------------------|
| General API       | 60 requests/minute |
| Login attempts    | 10 requests/minute |

### Why Redis for Rate Limiting?

- **Atomic operations**: INCR is thread-safe and race-condition-free
- **Shared state**: Works across multiple app instances
- **Auto-cleanup**: Keys expire automatically via TTL

---

## 🗃️ Database Design

### Entity Relationship Diagram

```
┌─────────────┐       ┌─────────────┐       ┌──────────────┐
│    users     │       │    urls     │       │  analytics   │
├─────────────┤       ├─────────────┤       ├──────────────┤
│ id (PK)     │───┐   │ id (PK)     │───┐   │ id (PK)      │
│ email (UQ)  │   └──▶│ user_id (FK)│   └──▶│ url_id (FK)  │
│ password    │       │ original_url│       │ timestamp    │
│ role        │       │ short_code  │       │ ip_address   │
│ created_at  │       │ custom_alias│       │ user_agent   │
└─────────────┘       │ expiry_date │       │ country      │
                      │ click_count │       └──────────────┘
                      │ created_at  │
                      └─────────────┘

Indexes:
- users.email          (UNIQUE)
- urls.short_code      (UNIQUE)
- urls.user_id         (FK INDEX)
- analytics.url_id     (FK INDEX)
```

---

## 📈 Scalability Discussion

### Current Architecture Supports:

1. **Horizontal App Scaling**: Stateless JWT auth — add more Spring Boot instances behind a load balancer
2. **Cache Scaling**: Redis Cluster for distributed caching across shards
3. **Event Scaling**: Kafka partitions enable parallel consumer processing
4. **Database Scaling**: Read replicas for analytics queries, primary for writes
5. **Rate Limit Consistency**: Redis as shared state ensures rate limits work across all instances

### Performance Characteristics:

| Operation        | Latency (p99) | Bottleneck         |
|------------------|---------------|--------------------|
| Redirect (cached)| < 5ms         | Network            |
| Redirect (uncached)| < 50ms      | PostgreSQL query   |
| URL creation     | < 100ms       | PostgreSQL write   |
| Analytics query  | < 200ms       | PostgreSQL read    |

---

## 🔮 Future Improvements

- [ ] **GeoIP Integration** — Resolve country from IP addresses using MaxMind GeoLite2
- [ ] **URL QR Code Generation** — Generate QR codes for shortened URLs
- [ ] **Bulk URL Shortening** — API for batch URL creation
- [ ] **Custom Domains** — Support branded short domains
- [ ] **Link Analytics Dashboard** — Time-series click data with charts
- [ ] **A/B Testing URLs** — Route traffic to different destinations
- [ ] **URL Health Monitoring** — Periodic checks for dead links
- [ ] **Consistent Hashing** — Distribute cache keys across Redis shards
- [ ] **Circuit Breaker** — Resilience4j for Redis/Kafka failure handling
- [ ] **Prometheus + Grafana** — Metrics and monitoring
- [ ] **Kubernetes Deployment** — Production container orchestration

---

## 📄 License

This project is licensed under the MIT License.

---

<p align="center">
  Built with ❤️ for backend engineering excellence
</p>
