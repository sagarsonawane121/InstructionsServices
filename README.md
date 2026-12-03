# Bank Instruction Management System

Java 21 + Spring Boot 3.5 microservices learning project, using **fictional banking data**.

## Architecture

Client → API Gateway (8080) → Auth Service (8083), Instruction Service (8081), Adapter Service (8082). Eureka (8761) registers services. PostgreSQL stores accounts and instructions. Kafka broadcasts `instructions.created` events. Actuator provides `/actuator/health`.

> **Learning demo, not production banking software.** JWT uses a shared symmetric secret and the same development database across services. For production use an OAuth2/OIDC identity provider, asymmetric keys/JWKS, per-service data ownership, TLS, service-to-service token propagation, transactional outbox, Flyway migrations, and audited access controls.

## Prerequisites

Java 21, Maven 3.9+, Docker Desktop.

## Run locally

```bash
docker compose up -d postgres kafka
mvn clean test
mvn -pl discovery-server spring-boot:run
# separate terminal for each:
mvn -pl auth-service spring-boot:run
mvn -pl instruction-service spring-boot:run
mvn -pl instruction-adapter-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```

Alternatively run all services using `docker compose up --build -d` (the initial build requires Maven Central connectivity).

Create a strong `JWT_SECRET` environment variable of at least 32 bytes before deploying beyond a local demo. Defaults are **development-only**.

## Try the API

```bash
curl -X POST http://localhost:8080/api/auth/register -H 'Content-Type: application/json' -d '{"username":"demo","password":"demo-password-123"}'
curl -X POST http://localhost:8080/api/auth/login -H 'Content-Type: application/json' -d '{"username":"demo","password":"demo-password-123"}'
# Paste accessToken into TOKEN
curl -X POST http://localhost:8080/api/instructions -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' -d '{"customerId":"GC1001","type":"ACCOUNT_CREATION","amount":50000}'
curl http://localhost:8080/api/instructions -H "Authorization: Bearer $TOKEN"
curl http://localhost:8081/actuator/health
```

## Interview practice

1. Explain Gateway authentication vs service-level authorization.
2. Compare `RestClient`, `WebClient`, and Kafka.
3. Explain why DB + Kafka publishing needs the transactional outbox pattern.
4. Write Mockito unit tests and secured MockMvc tests.
5. Explain Eureka registration and Spring Cloud LoadBalancer.
6. Diagnose actuator `DOWN` and database/consumer lag incidents.
7. Add role-based authorization, audit logging, optimistic locking, and idempotency keys as extensions.

## Current boundaries

- This is an educational starter implementation; no claims of production readiness.
- Adapter REST calls propagate the bearer token from the caller. Internal scheduled/batch workflows should use a service identity rather than forwarding a user token.
- Build CI is included; production deployment is intentionally excluded until secrets and an environment are configured.
