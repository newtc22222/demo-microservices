# Microservices Demo

This repository hosts a small Spring-style microservices system. It’s designed to be simple to run locally while staying close to production patterns (config, service discovery, gateway).

---
## 1) What’s in this repo (modules explained)

* **api-gateway/**

    * Edge service that fronts all downstream services.
    * Routes external traffic to internal services and can apply cross-cutting concerns (authentication, rate limiting, CORS).
    * Typical tech: Spring Cloud Gateway. **Assumed default port:** `9000`.

* **config-server/**

    * Centralized configuration service that serves each app’s config (by profile/label).
    * Can back configs from a Git repo or local file system.
    * Typical tech: Spring Cloud Config Server. **Assumed default port:** `8888`.

* **eureka-server/**

    * Service registry so services can find each other by name rather than hard-coded host/port.
    * Typical tech: Netflix Eureka. **Assumed default port:** `8761` (UI at `/`).

* **product-service/**

    * Domain microservice exposing product catalog APIs (CRUD/lookup).
    * Registers with Eureka and loads config from Config Server.

* **order-service/**

    * Domain microservice for order placement and queries.
    * Likely calls `product-service` for product data via service discovery and is routed externally via `api-gateway`.

* **_docs/**

    * Optional architecture notes, diagrams, and runbooks.

* **.idea/**

    * IDE metadata (safe to ignore; not part of the runtime).

> **Heads-up**: Ports and exact tech stacks are inferred from conventional Spring Cloud setups. If your project differs, update the numbers and commands below accordingly.

---
## 2) Local development – how to run

### Prerequisites

* JDK 17+ and Maven (or Gradle).
* Git installed.
* (Optional) Docker Desktop if you plan to containerize.
* A terminal. PowerShell/Bash both fine.

### Start-up order (recommended)

1. **Config Server** – provides externalized configuration.
2. **Eureka Server** – registry must be up for clients to register.
3. **Domain services** – `product-service` and `order-service`.
4. **API Gateway** – exposes and routes external traffic.

### Quick start with Maven

From the repo root, in separate terminals run:

```bash
# 1) Config Server
cd config-server
mvn -q spring-boot:run

# 2) Eureka Server
cd ../eureka-server
mvn -q spring-boot:run

# 3) Product Service
cd ../product-service
mvn -q spring-boot:run

# 4) Order Service
cd ../order-service
mvn -q spring-boot:run

# 5) API Gateway
cd ../api-gateway
mvn -q spring-boot:run
```

If Gradle is used, replace with `./gradlew bootRun`.

### Environment & config

* Point services to Config Server (example):

    * `SPRING_CLOUD_CONFIG_URI=http://localhost:8888`
    * `SPRING_PROFILES_ACTIVE=dev`
* Register with Eureka (example in each service):

    * `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://localhost:8761/eureka/`

You can export env vars or place them in `application-*.yml` as appropriate.

### Smoke tests (via Gateway)

After everything starts, try:

```bash
# List products (routed by Gateway to product-service)
curl http://localhost:9000/products

# Create an order (routed by Gateway to order-service)
curl -X POST http://localhost:9000/orders \
  -H 'Content-Type: application/json' \
  -d '{"productId":"P-123","quantity":1}'
```

### Useful URLs (assumed)

* Eureka Dashboard: `http://localhost:8761`
* Config Server health: `http://localhost:8888/actuator/health`
* Gateway routes (if actuator enabled): `http://localhost:9000/actuator/gateway/routes`

> If any of these endpoints return 404, check each module’s `application.yml` for the actual paths/ports.

---

## 3) What’s next – deployment-ready steps

**Containerization**

* Add minimal `Dockerfile` to each service (JDK 17 base, layered jars).
* Provide a root-level `docker-compose.yml` for local orchestration (Config, Eureka, services, Gateway).
* Externalize config with mounted volume or a Git-backed Config Server container.

**Kubernetes / Orchestration**

* Create K8s manifests (Deployments, Services, Ingress) or Helm charts.
* Configure liveness/readiness probes on `/actuator/health`.
* Use a Service Mesh (optional) for mutual TLS & traffic shaping.

**Observability**

* Centralized logs (e.g., Loki or ELK).
* Metrics (Micrometer → Prometheus → Grafana dashboards).
* Distributed tracing (Spring Cloud Sleuth/Brave → OpenTelemetry → Jaeger/Tempo).

**Reliability & Security**

* Resilience4j: circuit breakers, retries, timeouts, bulkheads at `order-service` calls to `product-service`.
* OAuth 2.0 / OIDC at `api-gateway` (Keycloak/Okta/Azure AD).
* Rate limiting and CORS policy at the Gateway.
* Database migrations with Flyway/Liquibase (if services use a DB).

**Data & Config**

* Separate `dev`, `staging`, `prod` profiles.
* Secret management (K8s Secrets, SOPS, or cloud secret stores).
* Backing stores (PostgreSQL/Redis/etc.) defined per service with IaC (Terraform).

**CI/CD**

* Build and test per module in parallel.
* Publish container images with semantic tags.
* Automated deploy to staging with smoke tests; manual approval to prod.
