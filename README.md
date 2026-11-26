# Coupon Service

A robust, production-ready Spring Boot microservice for managing and redeeming geographically restricted promotional coupons. It ensures data integrity, prevents race conditions, and provides clear, standardized API responses.

## 🏗️ Architecture

The project follows a **Layered / Clean Architecture** pattern, ensuring strict separation of concerns and high testability:

- **`api`**: REST Controllers (`CouponController`), Data Transfer Objects (Records), and global exception handling (`ApiExceptionHandler`) using RFC 7807 `ProblemDetail`.
- **`entity`**: JPA/Hibernate domain models (`Coupon`, `CouponRedemption`).
- **`infrastructure`**: Spring Data JPA repositories with custom, concurrency-safe JPQL queries.
- **`service`**: Core business logic (`CouponService`, `GeoLocationService`).
- **`mapper`**: MapStruct-based mappers for clean DTO ↔ Entity transformations.
- **`validator`**: Custom JSR-380 (Bean Validation) constraints (e.g., `@ValidCountryCode`).
- **`utils`**: Stateless utility classes (e.g., `CodeNormalizer`).

## ⚙️ Key Functionality

### 1. Coupon Creation
- **Endpoint**: `POST /api/v1/coupons`
- **Payload**: `code` (String), `maxUses` (Integer), `countryCode` (ISO 3166-1 alpha-2).
- **Behavior**: Validates the country code, normalizes the coupon code (trim + lowercase), and persists the entity.

### 2. Coupon Redemption
- **Endpoint**: `POST /api/v1/coupons/redeem`
- **Payload**: `userId` (String), `code` (String).
- **Behavior**:
  1. Resolves the coupon via its normalized code.
  2. Checks if the specific `userId` has already redeemed this coupon (prevents double-spending).
  3. Resolves the requester's country via IP address using an external Geolocation API (`api.country.is`).
  4. Validates that the resolved country matches the coupon's allowed `countryCode`.
  5. Atomically increments the `usedCount` if below `maxUses`.
  6. Records the redemption event (`CouponRedemption`) with a timestamp and IP address.

## 💡 Technical Solutions & Design Decisions

| Challenge | Solution Implemented |
| :--- | :--- |
| **Case-Insensitive Uniqueness** | A dedicated `normalizedCode` field is populated via `CodeNormalizer` (`trim().toLowerCase()`). This ensures consistent indexing and lookups regardless of user input casing. |
| **Concurrency & Race Conditions** | The `incrementUsedCountIfAllowed` method uses a **single atomic JPQL `UPDATE`** statement: `UPDATE Coupon c SET c.usedCount = c.usedCount + 1 WHERE c.normalizedCode = :code AND c.usedCount < c.maxUses`. This prevents over-redemption under high load without requiring explicit database locks. |
| **Double-Spend Prevention** | A pre-check query (`hasUserRedeemedCoupon`) validates the `CouponRedemption` table before allowing the atomic update, wrapped in a `@Transactional` boundary. |
| **Geofencing** | Integrates with a third-party IP-to-Country API. Failures (e.g., invalid IP, proxy issues) are caught and mapped to specific, actionable exceptions (`InvalidIpAddressException`, `CouldNotResolveCountryException`). |
| **Standardized Error Handling** | Global `@RestControllerAdvice` maps custom exceptions to **RFC 7807 `ProblemDetail`** responses. E.g., `409 Conflict` for duplicate codes, `429 Too Many Requests` for exhausted limits, `403 Forbidden` for country ineligibility. |
| **Strict Validation** | Custom `@ValidCountryCode` annotation leverages the `nv-i18n` library to guarantee only valid ISO country codes are accepted at the controller boundary. |

## 🛠️ Tech Stack

- **Language**: Java 25
- **Framework**: Spring Boot (WebMVC, Data JPA, Validation, Actuator)
- **Database**: PostgreSQL (with Flyway for schema migrations)
- **Mapping**: MapStruct + Lombok (with `lombok-mapstruct-binding`)
- **API Documentation**: Springdoc OpenAPI (Swagger UI)
- **Testing**: JUnit 5, Spring Boot Test, **Testcontainers** (PostgreSQL) for reliable integration testing
- **External Dependencies**: `nv-i18n` (Country code validation), `api.country.is` (Geolocation)

## 🚀 Getting Started

### Prerequisites
- Java 25 JDK
- Maven 3.8+
- Docker (required for Testcontainers during `mvn test`)

### Running the Application

1. **Clone the repository**: