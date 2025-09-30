# Monk Commerce — Coupons Management API (Backend)

This project implements the coupon management REST API described in the task.
It is a Spring Boot application (Java 17) with an in-memory repository for demonstration.

Run with:
```
mvn spring-boot:run
```

Endpoints:
- POST /coupons
- GET /coupons
- GET /coupons/{id}
- POST /applicable-coupons
- POST /apply-coupon/{id}

See src for implementations and tests.
