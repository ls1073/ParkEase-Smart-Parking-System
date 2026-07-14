# ParkEase — Smart Parking Management System

A production-ready Spring Boot 4 backend for managing parking slots, vehicles, users and bookings — complete with JWT authentication, role-based authorization, and automatic fee calculation.

---

## Tech Stack

| Layer            | Technology                          |
|-------------------|--------------------------------------|
| Language          | Java 21                              |
| Framework         | Spring Boot 4                        |
| Build Tool        | Maven                                |
| Database          | PostgreSQL                           |
| ORM               | Spring Data JPA (Hibernate)          |
| Security          | Spring Security + JWT (JJWT)         |
| Validation        | Jakarta Bean Validation              |
| Boilerplate       | Lombok                               |
| Logging           | SLF4J                                |

---

## Project Setup

### Prerequisites

- JDK 21+
- Maven 3.9+
- PostgreSQL 14+
- IntelliJ IDEA or VS Code (with Java extensions)

### Clone & Build

```bash
git clone <repository-url>
cd parkease
mvn clean install
```

### Run

```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`.

---

## Database Setup

1. Install and start PostgreSQL.
2. Create the database:

```sql
CREATE DATABASE parkease_db;
```

3. Update credentials in `src/main/resources/application.properties` if needed:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/parkease_db
spring.datasource.username=postgres
spring.datasource.password=postgres
```

4. Hibernate will automatically create/update the schema on startup (`spring.jpa.hibernate.ddl-auto=update`). A reference schema is also provided at `src/main/resources/schema-reference.sql` for manual provisioning.

---

## Folder Structure

```
src/main/java/com/parkease
├── ParkEaseApplication.java
├── config/
│   └── SecurityConfig.java
├── controller/
│   ├── AuthController.java
│   ├── UserController.java
│   ├── VehicleController.java
│   ├── ParkingSlotController.java
│   ├── BookingController.java
│   └── AdminController.java
├── dto/
│   ├── request/
│   │   ├── RegisterRequest.java
│   │   ├── LoginRequest.java
│   │   ├── RefreshTokenRequest.java
│   │   ├── UpdateProfileRequest.java
│   │   ├── VehicleRequest.java
│   │   ├── ParkingSlotRequest.java
│   │   └── BookingRequest.java
│   └── response/
│       ├── UserResponse.java
│       ├── VehicleResponse.java
│       ├── ParkingSlotResponse.java
│       ├── BookingResponse.java
│       ├── AuthResponse.java
│       ├── ApiResponse.java
│       └── ErrorResponse.java
├── entity/
│   ├── User.java
│   ├── Vehicle.java
│   ├── ParkingSlot.java
│   ├── Booking.java
│   ├── Role.java
│   ├── VehicleType.java
│   ├── SlotType.java
│   ├── SlotStatus.java
│   └── BookingStatus.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── UserNotFoundException.java
│   ├── BookingNotFoundException.java
│   ├── SlotUnavailableException.java
│   ├── VehicleNotFoundException.java
│   ├── ParkingSlotNotFoundException.java
│   ├── EmailAlreadyExistsException.java
│   ├── VehicleAlreadyExistsException.java
│   ├── SlotAlreadyExistsException.java
│   ├── UnauthorizedException.java
│   └── InvalidTokenException.java
├── repository/
│   ├── UserRepository.java
│   ├── VehicleRepository.java
│   ├── ParkingSlotRepository.java
│   └── BookingRepository.java
├── security/
│   ├── JwtAuthenticationFilter.java
│   ├── JwtTokenProvider.java
│   ├── JwtAuthenticationEntryPoint.java
│   ├── CustomUserDetailsService.java
│   └── UserPrincipal.java
├── service/
│   ├── AuthService.java
│   ├── UserService.java
│   ├── VehicleService.java
│   ├── ParkingSlotService.java
│   ├── BookingService.java
│   └── impl/
│       ├── AuthServiceImpl.java
│       ├── UserServiceImpl.java
│       ├── VehicleServiceImpl.java
│       ├── ParkingSlotServiceImpl.java
│       └── BookingServiceImpl.java
└── util/
    ├── AppConstants.java
    └── ParkingFeeCalculator.java
```

---

## ER Diagram

```mermaid
erDiagram
    USER ||--o{ VEHICLE : owns
    USER ||--o{ BOOKING : makes
    VEHICLE ||--o{ BOOKING : "used in"
    PARKING_SLOT ||--o{ BOOKING : "reserved in"

    USER {
        Long id PK
        String firstName
        String lastName
        String email UK
        String phone
        String password
        Role role
        boolean enabled
        LocalDateTime createdAt
        LocalDateTime updatedAt
    }

    VEHICLE {
        Long id PK
        String vehicleNumber UK
        VehicleType vehicleType
        String brand
        String model
        String color
        Long user_id FK
    }

    PARKING_SLOT {
        Long id PK
        String slotNumber UK
        Integer floor
        String zone
        SlotType slotType
        SlotStatus status
    }

    BOOKING {
        Long id PK
        LocalDateTime bookingTime
        LocalDateTime entryTime
        LocalDateTime exitTime
        BigDecimal totalAmount
        BookingStatus status
        Long user_id FK
        Long vehicle_id FK
        Long slot_id FK
    }
```

---

## Parking Charges (per hour, partial hours rounded up)

| Vehicle Type | Rate     |
|--------------|----------|
| Bike         | ₹20/hour |
| Car          | ₹50/hour |
| SUV          | ₹70/hour |
| EV           | ₹40/hour |

---

## API List

### Auth (`/api/auth`) — Public

| Method | Endpoint          | Description               |
|--------|-------------------|----------------------------|
| POST   | `/register`       | Register a new user       |
| POST   | `/login`          | Login and obtain tokens   |
| POST   | `/refresh`        | Refresh an access token   |
| POST   | `/logout`         | Logout (auth required)    |

### Users (`/api/users`) — Authenticated

| Method | Endpoint     | Description             |
|--------|--------------|--------------------------|
| GET    | `/profile`   | Get own profile          |
| PUT    | `/profile`   | Update own profile       |

### Vehicles (`/api/vehicles`) — Authenticated

| Method | Endpoint         | Description             |
|--------|------------------|--------------------------|
| POST   | `/`              | Add a vehicle            |
| DELETE | `/{vehicleId}`   | Delete a vehicle         |
| GET    | `/`              | List own vehicles        |
| GET    | `/{vehicleId}`   | Get a specific vehicle   |

### Parking Slots (`/api/slots`) — Authenticated (read-only)

| Method | Endpoint       | Description               |
|--------|----------------|-----------------------------|
| GET    | `/`            | List all slots              |
| GET    | `/available`   | List available slots        |
| GET    | `/{slotId}`    | Get a specific slot         |

### Bookings (`/api/bookings`) — Authenticated

| Method | Endpoint                  | Description                        |
|--------|----------------------------|-------------------------------------|
| POST   | `/`                        | Book an available slot             |
| PUT    | `/{bookingId}/cancel`      | Cancel an active booking           |
| PUT    | `/{bookingId}/entry`       | Record vehicle entry               |
| PUT    | `/{bookingId}/exit`        | Record vehicle exit + fee calc     |
| GET    | `/history`                 | View own booking history           |
| GET    | `/{bookingId}`             | Get a specific booking             |

### Admin (`/api/admin`) — ROLE_ADMIN only

| Method | Endpoint                     | Description             |
|--------|-------------------------------|---------------------------|
| POST   | `/slots`                     | Create a parking slot     |
| PUT    | `/slots/{slotId}`            | Update a parking slot     |
| DELETE | `/slots/{slotId}`            | Delete a parking slot     |
| GET    | `/slots`                     | List all slots             |
| GET    | `/users`                     | List all users             |
| PUT    | `/users/{userId}/block`      | Block a user               |
| PUT    | `/users/{userId}/unblock`    | Unblock a user             |
| GET    | `/bookings`                  | List all bookings          |

> To create an admin account, register normally then update the `role` column of that user to `ADMIN` directly in the database (no public endpoint exposes privilege escalation, by design).

---

## Authentication

All secured endpoints require a header:

```
Authorization: Bearer <accessToken>
```

Access tokens expire after 1 hour by default; refresh tokens after 7 days (configurable in `application.properties`).

---

## How to Run

1. Ensure PostgreSQL is running and `parkease_db` exists.
2. Set your datasource credentials in `application.properties`.
3. `mvn spring-boot:run`
4. Import `ParkEase.postman_collection.json` into Postman to explore/test the API.
5. Register a user via `POST /api/auth/register`, then login via `POST /api/auth/login` to obtain a JWT.

---

## Business Rules Implemented

- Only slots with status `AVAILABLE` can be booked.
- Booking a slot transitions it to `BOOKED`.
- Recording vehicle entry transitions the slot to `OCCUPIED`.
- Recording vehicle exit calculates the fee based on duration and vehicle type, marks the booking `COMPLETED`, and returns the slot to `AVAILABLE`.
- Cancelling an `ACTIVE` booking releases the slot back to `AVAILABLE`.
- A slot that is `BOOKED` or `OCCUPIED` cannot be deleted by an admin.

---

## Code Quality

- Constructor injection throughout (no field injection).
- Clear separation of concerns: Controller → Service → Repository.
- DTOs used exclusively at the API boundary; entities are never exposed directly.
- Centralized exception handling with consistent JSON error responses.
- SLF4J logging for key business events.
