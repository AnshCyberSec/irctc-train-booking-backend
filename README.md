# RailYatra — Train Ticket Booking System

> A production-grade, full-stack train ticket booking platform inspired by IRCTC, built with Java 21, Spring Boot 4, PostgreSQL, Redis, and React.

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-brightgreen?style=flat-square&logo=springboot)
![React](https://img.shields.io/badge/React-19-blue?style=flat-square&logo=react)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?style=flat-square&logo=postgresql)
![Redis](https://img.shields.io/badge/Redis-7-red?style=flat-square&logo=redis)
![Docker](https://img.shields.io/badge/Docker-Compose-blue?style=flat-square&logo=docker)

---

## Overview

RailYatra is a monolithic Spring Boot backend with a React frontend that implements real-world train ticket booking workflows — including **segment-based seat allocation**, **concurrent booking safety**, **JWT authentication with Redis-backed token revocation**, and **idempotent payment simulation**.

The project demonstrates production engineering practices:

- Pessimistic locking for concurrent seat allocation
- Idempotency keys to prevent duplicate bookings
- Refresh token rotation with reuse detection
- Segment-aware availability (A→C and C→E can share a seat; A→D and B→E cannot)
- Clean layered architecture with DTOs, mappers, and centralized exception handling

---

## System Architecture

```mermaid
graph TB
    subgraph Client["Client Layer"]
        Browser["React SPA<br/>(Vite + Tailwind)<br/>localhost:5173"]
    end

    subgraph API["API Layer"]
        Controllers["REST Controllers<br/>Auth · Trains · Search · Seats<br/>Booking · PNR · History · Cancel · Payment"]
        Security["Spring Security Filter Chain<br/>JwtAuthenticationFilter<br/>JwtAuthenticationEntryPoint"]
    end

    subgraph Business["Business Layer"]
        Services["Services<br/>AuthService · TrainService · TrainSearchService<br/>SeatAvailabilityService · BookingService<br/>CancellationService · PnrService · PaymentService"]
        Rotation["RefreshTokenRotationService<br/>(REQUIRES_NEW transaction)"]
        Revocation["TokenRevocationService<br/>(Redis blacklist)"]
    end

    subgraph Data["Data Access Layer"]
        Repos["JPA Repositories<br/>User · Train · TrainStop · Seat<br/>Booking · BookingSeat · Payment · RefreshToken"]
        Mappers["MapStruct Mappers"]
    end

    subgraph Infra["Infrastructure"]
        PG[("PostgreSQL 16<br/>:5434")]
        Redis[("Redis 7<br/>:6379<br/>Token Blacklist")]
    end

    Browser -->|"HTTPS / JSON<br/>Bearer JWT"| Security
    Security --> Controllers
    Controllers --> Services
    Services --> Rotation
    Services --> Revocation
    Services --> Repos
    Services --> Mappers
    Repos --> PG
    Revocation --> Redis
    Security --> Redis
```

---

## Entity Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ REFRESH_TOKENS : has
    USERS ||--o{ BOOKINGS : makes
    
    TRAINS ||--o{ TRAIN_STOPS : "has route"
    STATIONS ||--o{ TRAIN_STOPS : "appears in"
    TRAINS ||--o{ TRAIN_SCHEDULES : "runs on"
    TRAINS ||--o{ SEATS : "contains"
    TRAINS ||--o{ BOOKINGS : "booked for"
    
    BOOKINGS ||--o{ PASSENGERS : "includes"
    BOOKINGS ||--o{ BOOKING_SEATS : "allocates"
    BOOKINGS ||--o{ PAYMENTS : "paid via"
    
    SEATS ||--o{ BOOKING_SEATS : "assigned to"
    
    USERS {
        bigint id PK
        string full_name
        string email UK
        string password
        string phone
        enum role
        boolean enabled
    }
    
    TRAINS {
        bigint id PK
        string train_number UK
        string train_name
        string source
        string destination
        time departure_time
        time arrival_time
        int total_seats
        boolean active
    }
    
    STATIONS {
        bigint id PK
        string code UK
        string name
        string city
        string state
    }
    
    TRAIN_STOPS {
        bigint id PK
        bigint train_id FK
        bigint station_id FK
        int sequence_number
        time arrival_time
        time departure_time
        int day_offset
    }
    
    SEATS {
        bigint id PK
        bigint train_id FK
        string coach
        int seat_number
        enum seat_class
        enum seat_type
    }
    
    BOOKINGS {
        bigint id PK
        string pnr UK
        string idempotency_key UK
        bigint user_id FK
        bigint train_id FK
        date journey_date
        int source_seq
        int destination_seq
        string source_code
        string destination_code
        enum status
        decimal total_fare
    }
    
    BOOKING_SEATS {
        bigint id PK
        bigint booking_id FK
        bigint seat_id FK
        int from_seq
        int to_seq
    }
    
    PASSENGERS {
        bigint id PK
        bigint booking_id FK
        string name
        int age
        enum gender
        string seat_number
    }
    
    PAYMENTS {
        bigint id PK
        bigint booking_id FK
        string idempotency_key UK
        decimal amount
        enum status
        string failure_reason
    }
```

---

## Segment-Based Seat Allocation

This is the core algorithm that makes RailYatra behave like a real railway booking system.

```mermaid
graph LR
    A["Station A<br/>Seq 1"] --> B["Station B<br/>Seq 2"]
    B --> C["Station C<br/>Seq 3"]
    C --> D["Station D<br/>Seq 4"]
    D --> E["Station E<br/>Seq 5"]
    
    style A fill:#FFB800,stroke:#FFB800,color:#0A0E1A
    style C fill:#10B981,stroke:#10B981,color:#fff
    style E fill:#3B82F6,stroke:#3B82F6,color:#fff
```

**Overlap Rule:** A seat is unavailable if any existing CONFIRMED booking satisfies:

```
existing.fromSeq < requested.destSeq  AND  existing.toSeq > requested.sourceSeq
```

| Scenario | Existing | Requested | Overlap? | Result |
|---|---|---|---|---|
| Non-overlapping | A→C (1,3) | C→E (3,5) | 1<5 AND 3>3 = false | ✅ Same seat allowed |
| Overlapping | A→D (1,4) | B→E (2,5) | 1<5 AND 4>2 = true | ❌ Seat blocked |
| Same segment | A→C (1,3) | A→C (1,3) | 1<3 AND 3>1 = true | ❌ Seat blocked |
| Contained | A→E (1,5) | B→D (2,4) | 1<4 AND 5>2 = true | ❌ Seat blocked |


---

## Booking Flow

```mermaid
sequenceDiagram
    actor User
    participant FE as React Frontend
    participant BC as BookingController
    participant BS as BookingService
    participant SR as SeatRepository
    participant BR as BookingRepository
    participant PNR as PnrGenerator
    participant DB as PostgreSQL

    User->>FE: Select train, route, class, passengers
    FE->>BC: POST /api/bookings (JWT + BookingRequest)
    BC->>BS: bookTicket(request)
    
    BS->>BR: findByIdempotencyKey(key)
    BR-->>BS: Optional<Booking>
    
    alt Idempotency hit
        BS-->>FE: Return existing booking
        FE-->>User: Show booking confirmation
    else New booking
        BS->>BS: Validate request, train, route, stations
        BS->>PNR: generatePnr()
        PNR-->>BS: 10-digit PNR (unique)
        
        BS->>SR: findAvailableSeatsForSegmentWithLock(...)
        Note over SR,DB: SELECT ... FOR UPDATE<br/>Pessimistic lock on available seats
        SR->>DB: Lock rows
        DB-->>SR: Locked seat rows
        SR-->>BS: List<Seat> (locked)
        
        BS->>BS: Check count >= passengers
        BS->>SR: isSeatBookedForSegment() [re-validation]
        SR-->>BS: false (still available)
        
        BS->>DB: INSERT booking (CONFIRMED)
        BS->>DB: INSERT passengers
        BS->>DB: INSERT booking_seats (segment mapping)
        
        DB-->>BS: Transaction commit (lock released)
        BS-->>BC: BookingResponse
        BC-->>FE: 201 Created
        FE-->>User: PNR + seat details
    end
```

---

## Concurrency: Preventing Double Booking

Two users trying to book the same seat simultaneously:

```mermaid
sequenceDiagram
    actor U1 as User A
    actor U2 as User B
    participant BS as BookingService
    participant DB as PostgreSQL

    par User A starts booking
        U1->>BS: POST /api/bookings (seat S1-1)
        BS->>DB: BEGIN TRANSACTION
        BS->>DB: SELECT seats FOR UPDATE (lock S1-1)
        DB-->>BS: Seat S1-1 locked
    and User B starts booking
        U2->>BS: POST /api/bookings (seat S1-1)
        BS->>DB: BEGIN TRANSACTION
        BS->>DB: SELECT seats FOR UPDATE (wait for lock)
        Note over DB: User B's query BLOCKS
    end

    U1->>BS: re-validate isSeatBookedForSegment()
    BS-->>U1: false (available)
    BS->>DB: INSERT booking (S1-1)
    BS->>DB: COMMIT (lock released)
    BS-->>U1: 201 Created

    DB-->>BS: User B's query returns (lock acquired)
    BS->>BS: re-validate isSeatBookedForSegment()
    Note over BS: Now returns true (S1-1 booked)
    BS-->>U2: 409 SeatNotAvailableException

    U2->>BS: Retry with different seat
```

**Key mechanisms:**
- **Pessimistic lock (`SELECT FOR UPDATE`)** — serializes concurrent attempts on the same seat
- **Re-validation after lock** — catches state changes that happened while waiting
- **Idempotency key** — prevents duplicate bookings from network retries
- **DB unique constraint (`uk_booking_pnr`, `uk_booking_idempotency`)** — final safety net

---

## Authentication & Token Lifecycle

### Login and JWT issuance

```mermaid
sequenceDiagram
    actor User
    participant FE as React
    participant AC as AuthController
    participant AS as AuthService
    participant AM as AuthenticationManager
    participant JWT as JwtTokenProvider
    participant DB as PostgreSQL
    participant Redis

    User->>FE: Email + password
    FE->>AC: POST /api/auth/login
    AC->>AS: login(credentials)
    AS->>AM: authenticate(email, password)
    AM->>AM: BCrypt verify
    AM-->>AS: CustomUserDetails
    
    AS->>JWT: generateAccessToken(id, email, role)
    JWT-->>AS: JWT (with JTI, 15 min)
    AS->>JWT: generateRefreshToken(id, email)
    JWT-->>AS: Refresh JWT (7 days)
    
    AS->>DB: INSERT refresh_token (SHA-256 hash)
    AS->>Redis: SADD user:active:jti:<userId> <jti>
    AS-->>FE: accessToken + refreshToken
    FE->>FE: Store in localStorage
```

### Token refresh with rotation and reuse detection

```mermaid
sequenceDiagram
    participant FE as React
    participant RF as RefreshTokenRotationService
    participant DB as PostgreSQL
    participant TR as TokenRevocationService
    participant Redis

    FE->>RF: POST /api/auth/refresh
    RF->>DB: SELECT refresh_token FOR UPDATE
    DB-->>RF: token row

    alt Token already revoked (REUSE DETECTED)
        RF-->>FE: RotationResult(REUSE_DETECTED)
        FE->>TR: revokeAllTokensSafely(userId)
        TR->>DB: UPDATE refresh_tokens SET revoked=true
        TR->>Redis: Blacklist all active JTIs
        TR-->>FE: 401 InvalidTokenException
    else Valid token
        RF->>DB: UPDATE old token (revoked=true)
        RF->>DB: INSERT new refresh_token (hashed)
        RF->>Redis: ADD new JTI to active set
        RF-->>FE: New access + refresh tokens
    end
```

### Global logout

```mermaid
sequenceDiagram
    actor User
    participant FE as React
    participant AC as AuthController
    participant AS as AuthService
    participant DB as PostgreSQL
    participant Redis

    User->>FE: Click Logout
    FE->>AC: POST /api/auth/logout (refreshToken)
    AC->>AS: logout(refreshToken)
    AS->>DB: Find user by refresh token
    AS->>DB: UPDATE all refresh_tokens (revoked=true)
    AS->>Redis: Blacklist all active JTIs<br/>(TTL = access token expiry)
    AS-->>FE: 200 Logged out
    FE->>FE: Clear localStorage
    Note over Redis,FE: All access tokens immediately invalid
```

---

## Payment Flow (Idempotent Simulation)

```mermaid
sequenceDiagram
    actor User
    participant FE as React
    participant PC as PaymentController
    participant PS as PaymentService
    participant DB as PostgreSQL

    User->>FE: Enter PNR + amount + simulateSuccess flag
    FE->>PC: POST /api/payments
    
    PC->>PS: processPayment(request)
    PS->>DB: findByIdempotencyKey(key)
    
    alt Idempotency hit
        DB-->>PS: Existing payment
        PS-->>FE: Return existing payment
    else New payment
        PS->>DB: Find booking by PNR
        PS->>DB: INSERT payment (PENDING)
        
        alt simulateSuccess = true
            PS->>DB: UPDATE payment (SUCCESS)
            PS-->>FE: 200 Payment processed
        else simulateSuccess = false
            PS->>DB: UPDATE payment (FAILED, reason)
            PS-->>FE: 402 PaymentFailedException
        end
    end
```

---

## Seat Availability Query

```mermaid
graph TD
    A["User Request<br/>POST /api/seats/availability"] --> B["Validate Request"]
    B --> C["Find Train + Active Check"]
    C --> D["Normalize Station Codes"]
    D --> E["Find TrainStop for Source"]
    D --> F["Find TrainStop for Destination"]
    E --> G["Validate sourceSeq < destSeq"]
    F --> G
    G --> H["Count total seats in class"]
    G --> I["Query available seats"]
    I --> J["NOT EXISTS subquery<br/>against BookingSeat<br/>with overlap predicate"]
    J --> K["Return available count"]
    H --> L["Build Response"]
    K --> L
```

**The overlap predicate (in SQL):**

```sql
NOT EXISTS (
    SELECT 1 FROM booking_seats bs
    JOIN bookings b ON b.id = bs.booking_id
    WHERE bs.seat_id = s.id
      AND b.journey_date = :journeyDate
      AND b.status = 'CONFIRMED'
      AND bs.from_seq < :destSeq
      AND bs.to_seq > :sourceSeq
)
```
---

## Tech Stack

### Backend

| Technology | Version | Purpose |
|---|---|---|
| Java | 21 | Language |
| Spring Boot | 4.0.10 | Application framework |
| Spring Data JPA / Hibernate | Managed | ORM & persistence |
| Spring Security | Managed | JWT auth & method-level authorization |
| PostgreSQL | 16 (Docker) | Primary relational database |
| Redis | 7 (Docker) | Token blacklist & active session tracking |
| Flyway | Managed | Versioned database migrations |
| JJWT | 0.12.6 | JWT generation & validation (HS512) |
| MapStruct | 1.6.3 | DTO ↔ Entity mapping |
| Lombok | Managed | Boilerplate reduction |
| Springdoc OpenAPI | 3.2.0 | Swagger UI / OpenAPI docs |
| JUnit 5 + Mockito | Managed | Unit testing |
| Testcontainers | 1.20.6 | Integration testing with real PostgreSQL |

### Frontend

| Technology | Version | Purpose |
|---|---|---|
| React | 19 | UI framework |
| Vite | Latest | Build tool & dev server |
| React Router | v7 | Client-side routing |
| Tailwind CSS | v4 | Utility-first styling |
| Axios | Latest | HTTP client with interceptors |
| Zod | Latest | Schema validation |
| React Hook Form | Latest | Form state management |
| React Hot Toast | Latest | Notifications |

### Infrastructure

| Tool | Purpose |
|---|---|
| Docker Compose | PostgreSQL + Redis orchestration |
| `.env` | Environment variable configuration |
| Maven Wrapper (`mvnw`) | Reproducible builds |

---

## Features

### Authentication Module

| Feature | Implementation |
|---|---|
| User registration | BCrypt hashing, phone + email validation |
| User login | Spring Security `AuthenticationManager` |
| JWT access token | 15 min expiry, HS512 signature, unique JTI |
| Refresh token | 7-day expiry, SHA-256 hashed in DB, rotated on use |
| Refresh token reuse detection | Revokes all user sessions on reuse |
| Global logout | Revokes all refresh tokens + blacklists all active JTIs in Redis |
| Token blacklist | Redis key `blacklist:jti:<jti>` with TTL = access token expiry |
| Role-based access | `USER` / `ADMIN` with `@PreAuthorize` |
| Profile endpoint | `/api/auth/me` returns logged-in user details |

### Admin Train Management

| Feature | Implementation |
|---|---|
| Create train | With route stops (sequence, arrival/departure times, day offsets) |
| Update train | Partial update (name, timings, active status) |
| Deactivate train | Soft delete (`active = false`) — bookings history preserved |
| Get train by ID | Includes full route stops |
| Get all trains | Paginated, sorted, stops excluded for performance |
| Route validation | Source = first stop, destination = last stop, continuous sequences |
| Duplicate train number | DB unique constraint + race condition handling |

### Train Search

| Feature | Implementation |
|---|---|
| Route search | Source → destination via intermediate stops |
| Schedule check | Only trains with `TrainSchedule` on requested date |
| Active filter | Inactive trains excluded |
| Deterministic ordering | `departureTime ASC`, `trainNumber ASC` |
| Duration calculation | Handles overnight/multi-day via `dayOffset` |
| Public access | `POST /api/trains/search` is `permitAll()` |

### Seat Availability

| Feature | Implementation |
|---|---|
| Segment-based | Overlap detection using `from_seq`/`to_seq` |
| Class-wise breakdown | Total + available seats per `SeatClass` |
| Inactive train check | Rejects inactive trains |
| Route validation | Source must come before destination |
| Past date rejection | Journey date >= today |

### Booking

| Feature | Implementation |
|---|---|
| Seat allocation | Pessimistic lock (`SELECT FOR UPDATE`) + re-validation |
| Segment booking | Same seat reusable for non-overlapping segments |
| Idempotency | `idempotencyKey` unique constraint — duplicate requests return same booking |
| PNR generation | 10-digit numeric, `SecureRandom`, retry on collision |
| Fare calculation | `FareCalculationService` (pluggable, temporary flat pricing) |
| Transaction atomicity | `@Transactional` — all-or-nothing (booking + passengers + seats) |
| Max passengers | 6 per booking |

### PNR Status

| Feature | Implementation |
|---|---|
| Public lookup | `GET /api/pnr/{pnr}` — no auth required |
| Full details | Train, route, passengers, seat, status, fare |

### Booking History

| Feature | Implementation |
|---|---|
| Paginated | Page/size, max size 50 |
| Status filter | `?status=CONFIRMED` or `CANCELLED` |
| Sort allowlist | `createdAt`, `journeyDate`, `status` |
| User isolation | Only logged-in user's bookings |

### Cancellation

| Feature | Implementation |
|---|---|
| Ownership check | Only booking owner can cancel |
| Already-cancelled check | `BookingAlreadyCancelledException` (409) |
| Seat release | `BookingSeat` records deleted → availability updated immediately |
| Status transition | `CONFIRMED` → `CANCELLED` |
| Transactional | `flush()` ensures DB sync before response |

### Payment Simulation

| Feature | Implementation |
|---|---|
| Simulate success/failure | `simulateSuccess` flag in request |
| Idempotency | `idempotencyKey` unique constraint |
| Failure audit | Payment record saved with `FAILED` status + reason |
| 402 on failure | `PaymentFailedException` → `402 Payment Required` |

---

## API Endpoints

### Authentication (`/api/auth`)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/register` | Public | Register new user |
| POST | `/login` | Public | Login, get access + refresh tokens |
| POST | `/refresh` | Public | Rotate refresh token, get new access token |
| POST | `/logout` | Bearer | Global logout (revoke all sessions) |
| GET | `/me` | Bearer | Get logged-in user profile |

### Admin Train Management (`/api/admin/trains`)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/` | ADMIN | Create train with stops |
| GET | `/{trainId}` | ADMIN | Get train by ID (with stops) |
| GET | `/` | ADMIN | List all trains (paginated) |
| PUT | `/{trainId}` | ADMIN | Update train details |
| PATCH | `/{trainId}/deactivate` | ADMIN | Soft delete train |

### Train Search (`/api/trains`)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/search` | Public | Search trains by route + date |

### Seat Availability (`/api/seats`)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/availability` | Bearer | Check availability for one class |
| GET | `/availability/all-classes` | Bearer | Check availability for all classes |

### Booking (`/api/bookings`)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/` | Bearer | Create booking (idempotent) |
| GET | `/me` | Bearer | List user's bookings (paginated, filterable) |
| POST | `/{pnr}/cancel` | Bearer | Cancel booking |

### PNR Status (`/api/pnr`)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/{pnr}` | Public | Get PNR status |

### Payment (`/api/payments`)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/` | Bearer | Process payment (simulated) |

---

## Standard Response Format

All endpoints return a consistent envelope:

```json
{
  "success": true,
  "message": "Booking confirmed",
  "data": { },
  "timestamp": "2026-12-16T15:14:31.2494141"
}
```

### Error responses

| Status | Exception | Example |
|---|---|---|
| 400 | `InvalidBookingException` | Missing required field, invalid route |
| 401 | `InvalidCredentialsException` / `InvalidTokenException` | Wrong password, expired token |
| 402 | `PaymentFailedException` | Simulated payment failure |
| 403 | `UnauthorizedBookingAccessException` | Cancelling someone else's booking |
| 404 | `ResourceNotFoundException` | Train/station/booking not found |
| 409 | `DuplicateResourceException` / `SeatNotAvailableException` / `BookingAlreadyCancelledException` | Duplicate train number, seats full, already cancelled |
| 500 | Generic handler | Unexpected errors (stack trace never exposed) |


---

## Setup Guide

### Prerequisites

| Tool | Version |
|---|---|
| Java | 21 |
| Node.js | 20+ |
| Docker Desktop | Latest |
| Git | Latest |

### 1. Clone the Repository

```bash
git clone https://github.com/AnshCyberSec/irctc-train-booking-backend.git
cd irctc-train-booking-backend
```

### 2. Environment Configuration

```bash
cp .env.example .env
```

Edit `.env` — especially `JWT_SECRET`:

```powershell
# PowerShell — generate 64-byte random secret
[Convert]::ToBase64String((1..64 | ForEach-Object { Get-Random -Maximum 256 }))
```

Paste into `.env`:

```env
JWT_SECRET=<your-generated-secret>
```

### 3. Start Infrastructure (PostgreSQL + Redis)

```bash
docker compose up -d
```

Verify both containers are healthy:

```bash
docker compose ps
# train-booking-postgres   healthy   :5434->5432
# train-booking-redis      healthy   :6379->6379
```

Flyway automatically runs `V1` through `V6` migrations on backend startup.

### 4. Start Backend

```powershell
cd train-booking
.\mvnw.cmd spring-boot:run
```

Backend: `http://localhost:8080`

Swagger UI: `http://localhost:8080/swagger-ui.html`

### 5. Start Frontend

```powershell
cd frontend
npm install
npm run dev
```

Frontend: `http://localhost:5173`

Vite proxies `/api` requests to `http://localhost:8080`.

---

## Environment Variables

| Variable | Default | Purpose |
|---|---|---|
| `POSTGRES_DB` | `train_booking_db` | Database name |
| `POSTGRES_USER` | `train_user` | Database user |
| `POSTGRES_PASSWORD` | `train_password` | Database password |
| `POSTGRES_PORT` | `5434` | Host port mapping |
| `REDIS_PORT` | `6379` | Redis host port |
| `DB_URL` | `jdbc:postgresql://localhost:5434/train_booking_db` | JDBC URL |
| `JWT_SECRET` | (required) | HMAC signing key (min 32 bytes) |
| `JWT_ACCESS_TOKEN_EXPIRY_MS` | `900000` | 15 minutes |
| `JWT_REFRESH_TOKEN_EXPIRY_MS` | `604800000` | 7 days |

Never commit `.env` — it is in `.gitignore`.

---

## Database Migrations

| Version | File | Purpose |
|---|---|---|
| V1 | `V1__init_schema.sql` | All tables, constraints, indexes |
| V2 | `V2__seed_stations.sql` | 10 major Indian stations |
| V3 | `V3__seed_admin_user.sql` | Default admin user |
| V6 | `V6__add_idempotency_key_to_bookings.sql` | Idempotency key column + unique constraint |

### Key Indexes

| Index | Table | Purpose |
|---|---|---|
| `uk_booking_pnr` | bookings | PNR uniqueness |
| `uk_booking_idempotency` | bookings | Idempotency protection |
| `idx_booking_train_date_status` | bookings | Availability query hot path |
| `idx_booking_seat_seat` | booking_seats | Overlap check subquery |
| `idx_train_stop_train_station` | train_stops | Station sequence lookup |
| `idx_seat_train_class` | seats | Class-wise seat count |

### Key Constraints

| Constraint | Table | Rule |
|---|---|---|
| `uk_train_number` | trains | Unique train number |
| `uk_train_stop_seq` | train_stops | Unique `(train_id, sequence_number)` |
| `uk_seat_train_coach_number` | seats | Unique `(train_id, coach, seat_number)` |
| `uk_train_schedule` | train_schedules | Unique `(train_id, journey_date)` |
| `uk_payment_idempotency` | payments | Unique idempotency key |

---

## Design Decisions

### 1. Segment-Based Seat Allocation

**Problem:** Same physical seat must be reusable for non-overlapping journey segments.

**Solution:** `BookingSeat` stores `(booking_id, seat_id, from_seq, to_seq)`. Availability checks `NOT EXISTS` overlapping segments.

```sql
bs.from_seq < :destSeq AND bs.to_seq > :sourceSeq
```

**Trade-off:** Slightly complex query, but correct behavior. No alternative meets both "reuse across segments" and "prevent overlap."

### 2. Pessimistic Locking for Booking

**Problem:** Two concurrent bookings for the same seat must not both succeed.

**Solution:** `findAvailableSeatsForSegmentWithLock` uses `SELECT ... FOR UPDATE` on available seats. Transaction serializes concurrent attempts. After acquiring lock, `isSeatBookedForSegment` re-validates.

**Why not optimistic?** Optimistic locking (`@Version`) on `Seat` would fail on every concurrent booking attempt, requiring retries. Pessimistic lock gives deterministic serialization.

**Why not advisory locks?** More complex, DB-specific, not needed at this scale.

### 3. Refresh Token Rotation + Reuse Detection

**Problem:** Stolen refresh tokens must be detectable, and reuse must revoke all sessions.

**Solution:** Each refresh rotates the token (old revoked, new inserted). If a revoked token is used, all user tokens are revoked via `TokenRevocationService` in a `REQUIRES_NEW` transaction. Rotation happens in `RefreshTokenRotationService` (separate bean) so the lock is released before revocation.

**Why separate bean?** Spring `@Transactional` doesn't apply on self-invocation. Separating rotation into its own bean ensures the transaction commits (lock released) before `TokenRevocationService` runs.

### 4. Redis for Access Token Blacklisting

**Problem:** JWTs are stateless — can't be revoked until expiry. Global logout needs immediate invalidation.

**Solution:** On login/refresh, JTI added to `user:active:jti:<userId>` set in Redis. On logout, all active JTIs are added to `blacklist:jti:<jti>` with TTL = access token expiry. `JwtAuthenticationFilter` checks the blacklist on every request.

**Why TTL?** Blacklist entries auto-expire when the access token itself expires — no cleanup needed.

### 5. Idempotency Keys

**Problem:** Network retries or double-clicks can create duplicate bookings.

**Solution:** `idempotencyKey` unique column on `bookings` and `payments`. `findByIdempotencyKey` pre-check returns existing resource. DB unique constraint handles concurrent duplicates.

**Why DB constraint?** Application-level check alone has a race window. DB constraint is the final guarantee.

### 6. Fare Calculation Service

**Problem:** Pricing logic will change (distance-based, class-based, dynamic).

**Solution:** `FareCalculationService` interface with `FareCalculationServiceImpl`. Currently flat per-class rates (temporary). Future implementations can use distance, demand, season.

### 7. Soft Delete for Trains

**Problem:** Hard delete breaks booking history references.

**Solution:** `Train.active = false`. Search/availability filter by `active = true`. Admin can still see deactivated trains.

---

## Testing

### Manual Testing (Postman)

A complete test suite was run covering:

- Auth: register, login, refresh, logout, global logout, token reuse
- Admin: create/update/deactivate train, route validation, duplicate number
- Search: route search, schedule filter, active filter, invalid station
- Seat availability: segment overlap, class-wise counts, inactive train
- Booking: idempotency, seat locking, concurrent attempts, PNR generation
- PNR status: public access, full details
- Booking history: pagination, status filter, user isolation
- Cancellation: ownership check, seat release, duplicate cancel
- Payment: success/failure simulation, idempotency

### Integration Testing (Testcontainers)

```bash
cd train-booking
.\mvnw.cmd test
```

Integration tests spin up real PostgreSQL via Testcontainers for:
- Concurrent booking attempts (2 threads, same seat → 1 success, 1 `SeatNotAvailableException`)
- Transaction rollback when TrainStop insert fails
- Refresh token rotation and reuse detection

---

## Project Structure

```
train-booking/
├── docker-compose.yml              # PostgreSQL + Redis
├── .env.example                    # Environment template
├── pom.xml                         # Maven config
├── src/main/java/com/trainbooking/
│   ├── config/                     # Security, Redis, OpenAPI, Cache
│   ├── controller/                 # REST controllers
│   ├── service/                    # Business logic interfaces
│   ├── service/impl/               # Business logic implementations
│   ├── repository/                 # Spring Data JPA repositories
│   ├── entity/                     # JPA entities
│   ├── dto/request/                # Request DTOs
│   ├── dto/response/               # Response DTOs
│   ├── mapper/                     # MapStruct mappers
│   ├── exception/                  # Custom exceptions + global handler
│   ├── security/                   # JWT filters, providers, user details
│   ├── enums/                      # Domain enums
│   ├── util/                       # Utility classes
│   └── validation/                 # Custom validators
├── src/main/resources/
│   ├── application.yml
│   └── db/migration/               # Flyway migrations
└── frontend/
    ├── src/
    │   ├── api/                    # Axios API clients
    │   ├── components/             # Reusable UI components
    │   ├── context/                # React Context (Auth, Toast, Theme)
    │   ├── hooks/                  # Custom hooks
    │   ├── pages/                  # Route-level pages
    │   ├── routes/                 # Route definitions
    │   ├── styles/                 # Theme + animations
    │   └── utils/                  # Constants, formatters, validators
    ├── vite.config.js
    └── package.json
```

---

## Known Limitations

- **Payment is simulated** — no real gateway integration
- **Fare calculation is temporary** — flat per-class rates, not distance-based
- **Admin panel is basic** — train management only (no user management, analytics)
- **No email/SMS notifications** — confirmation is in-app only
- **Refresh token stored as SHA-256 hash** — no plaintext tokens in DB

---

## Roadmap

- [ ] Real payment gateway integration (Razorpay / Stripe)
- [ ] Distance-based fare calculation
- [ ] Email/SMS notifications
- [ ] Admin analytics dashboard
- [ ] Unit + integration test coverage > 80%
- [ ] CI/CD pipeline (GitHub Actions)
- [ ] Production deployment (Docker + cloud)

---

## License

This project is built for educational and portfolio purposes.

---

## Author

**Anshuman Dalabehera** — [@AnshCyberSec](https://github.com/AnshCyberSec)

Built with Java 21, Spring Boot 4, PostgreSQL, Redis, React, and a lot of careful engineering.