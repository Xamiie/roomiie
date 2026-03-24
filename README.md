# Roommate Matching Platform - Backend API

A complete, production-ready backend API system as a Spring Modulith for a Roommate Matching Platform.

## Architecture & Tech Stack

*   **Framework:** Java 21, Spring Boot 3.3.0
*   **Architecture:** Spring Modulith (Domain-Driven Design, clean architectural boundaries)
*   **Database:** PostgreSQL (Core Data), Redis (Caching/Sessions)
*   **Security:** Spring Security + JWT Authentication
*   **Monitoring:** Prometheus & Grafana
*   **Documentation:** Springdoc OpenAPI (Swagger UI)

## Key Features

1.  **Global Error Handling:** Centralized `@RestControllerAdvice` handling custom domain exceptions, standardized JSON responses, and Request MDC Tracing.
2.  **Geolocation & Currency Rules:** Users are tied to a country at registration, automatically dictating the currency of their listings. Strict geo-boundaries apply.
3.  **Monetization & Subscriptions:** Feature gates enforced via strict PlanType definitions (`FREE`, `BASIC_PREMIUM`, `PRO_VERIFIED`) dynamically using AOP (`@RequiresFeature`).
4.  **Domains:** Independent domains for User, Listing, Subscription, Matching, Bookmark, Review, Message, and Notification.

## Getting Started

### Prerequisites
*   Docker & Docker Compose
*   Java 21 (if running locally without Docker)
*   Maven

### Environment Setup
A sample `.env` file is provided. You can customize the properties as needed.

### Running via Docker Compose

Run the entire stack including the application, database, Redis, and monitoring tools:

```bash
docker-compose up -d --build
```

Services exposed:
*   API Application: `http://localhost:8080`
*   Swagger UI: `http://localhost:8080/swagger-ui.html`
*   Adminer (DB UI): `http://localhost:8081`
*   Prometheus: `http://localhost:9090`
*   Grafana: `http://localhost:3000`

### Running Locally (Without Docker App)

If you only want to spin up the backing services:

```bash
docker-compose up -d postgres redis prometheus grafana adminer
```

Then run the Spring Boot app:

```bash
./mvnw spring-boot:run
```

## Security Limits & Rate Limiting

The application limits login attempts (max 3), locking users until an admin unlocks or a password is reset. AOP AspectJ intercepts methods enforcing PlanType limits on messaging, bookmarking, and viewing listings.

## API Documentation

Swagger UI is available at `/swagger-ui.html` for complete interactive API documentation and OpenAPI spec at `/v3/api-docs`.
