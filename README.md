# Inventory & Customer Management Platform

A Kubernetes-native backend for tracking product inventory and customer records. Built to run on Kubernetes using native service discovery (Service DNS) rather than a client-side registry, with Prometheus metrics and structured JSON logging built in from the start.

This is a deliberately different architecture from a typical event-driven e-commerce backend: no message broker, no service registry, no API gateway — just two services, direct HTTP calls resolved through Kubernetes DNS, and an emphasis on being observable and deployable in a cluster.

## Architecture

```
                    ┌─────────────────────┐
        Client ───▶ │    user-service       │  :8001
                    │  customer records      │
                    └──────────┬──────────┘
                               │ GET http://product-service:8000/product/{id}
                               │ (Kubernetes Service DNS — no registry)
                    ┌──────────▼──────────┐
                    │   product-service     │  :8000
                    │  inventory catalog     │
                    └─────────────────────┘

              Both services: MySQL-backed, expose /actuator/prometheus,
              emit structured JSON logs, deployed via K8s manifests
              with liveness/readiness probes and resource limits.
```

## Services

| Service | Port | Responsibility |
|---|---|---|
| `product-service` | 8000 | Product/inventory catalog (CRUD) |
| `user-service` | 8001 | Customer records (CRUD) + looks up product details by calling product-service directly |

## Tech stack

- Java 17, Spring Boot 4.0
- Spring Data JPA + MySQL
- `RestTemplate` for direct service-to-service HTTP calls, resolved via Kubernetes Service DNS
- Spring Boot Actuator with liveness/readiness health groups
- Micrometer + Prometheus + Grafana for metrics and dashboards
- Logstash Logback Encoder for structured JSON logging
- Docker, with Kubernetes Deployment/Service/ConfigMap/Secret manifests per service

## Running locally with Docker Compose

```bash
docker compose up --build
```

Starts MySQL, Prometheus, Grafana, and both services.

| Tool | URL |
|---|---|
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 (login: `admin` / `admin`) |

Grafana comes pre-provisioned with a Prometheus datasource and an "Inventory Platform Overview" dashboard — request rate, p95 latency, 5xx error rate, and JVM heap usage per service, no manual setup required.

```bash
# Create a product
curl -X POST http://localhost:8000/product/add \
  -H "Content-Type: application/json" \
  -d '{"name":"Steel Shelving Unit","description":"Adjustable 5-tier shelf","size":1.8,"price":89.99}'

# Create a customer
curl -X POST http://localhost:8001/user/add \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Ada","lastName":"Lovelace","email":"ada@example.com","address":"12 Analytical Engine Rd"}'

# Look up a product through user-service (id from the create-product response)
curl http://localhost:8001/user/product/{productId}
```

Prometheus UI: http://localhost:9090

## Deploying to Kubernetes

Each service has its own manifest under `k8s/deployment.yml` (Deployment, Service, ConfigMap, and a Secret placeholder).

```bash
# Create real secrets first — never commit actual credentials
kubectl create secret generic product-service-secret \
  --from-literal=DB_USERNAME=<username> --from-literal=DB_PASSWORD=<password>
kubectl create secret generic user-service-secret \
  --from-literal=DB_USERNAME=<username> --from-literal=DB_PASSWORD=<password>

kubectl apply -f product-service/k8s/deployment.yml
kubectl apply -f user-service/k8s/deployment.yml
```

Because `user-service` calls `http://product-service:8000` — the Kubernetes Service name — no service registry or gateway is needed for the two to find each other inside the cluster.

## Running tests

```bash
cd product-service && mvn test
cd user-service && mvn test
```

## Security notes

- All database credentials are supplied via environment variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`) — nothing is hardcoded in `application.yml`.
- Kubernetes manifests pull credentials from a `Secret`, not a `ConfigMap`.
- `.gitignore` excludes IDE metadata and build output.
