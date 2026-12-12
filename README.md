# Booking Service

Core microservice responsible for managing ride requests, trip lifecycles, fare calculation coordination, and booking status updates within the ride-hailing microservices architecture.

## Tech Stack
- **Language:** Java
- **Framework:** Spring Boot, Spring Web, Spring Data JPA
- **Build Tool:** Maven
- **Architecture:** RESTful Microservice (routed via API Gateway)

## Key Features
- Create and manage ride booking requests
- Track ride lifecycle states (requested, accepted, in-progress, completed, cancelled)
- Communicate with Rider, Customer, and Location services
- Centralized exception handling and standardized API response structures

## Running Locally
```bash
./mvnw spring-boot:run
