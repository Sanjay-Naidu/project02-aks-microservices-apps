# project02-aks-microservices-apps

Polyglot microservices for a mini ecommerce system, deployed to Azure Kubernetes Service as part of a
production-mirror learning project.

Maintained by **Sanjay Naidu** — https://github.com/Sanjay-Naidu/project02-aks-microservices-apps

Part of a 3-repo project:
- [`project02-aks-platform-infra`](https://github.com/Sanjay-Naidu/project02-aks-platform-infra) — Terraform: AKS cluster + Azure Container Registry
- **`project02-aks-microservices-apps`** (this repo) — application source + CI
- [`project02-aks-gitops-manifests`](https://github.com/Sanjay-Naidu/project02-aks-gitops-manifests) — Helm/ArgoCD manifests, watched by ArgoCD for GitOps CD

## Services

| Service | Stack | Port | Database | Role |
|---|---|---|---|---|
| `orders-service` | Java 21 / Spring Boot 3 | 8080 | Postgres (own pod) | CRUD API for orders |
| `inventory-service` | Java 21 / Spring Boot 3 | 8080 | Postgres (own pod) | CRUD API for products/stock, exposes `/reserve` |
| `gateway-service` | Node.js 20 / Express | 8080 | none (stateless) | Public-facing API — the only service exposed via Ingress; orchestrates the other two over internal ClusterIP DNS |

### Why a gateway?

Only `gateway-service` is meant to be internet-facing. `orders-service` and `inventory-service` are reached
only from inside the cluster. `POST /api/checkout` on the gateway demonstrates real service-to-service
orchestration: it calls `inventory-service` to reserve stock, then `orders-service` to create the order.

## API summary

**orders-service** (internal): `GET/POST /api/orders`, `GET/PUT/DELETE /api/orders/{id}`, `GET /actuator/health`

**inventory-service** (internal): `GET/POST /api/products`, `GET/PUT/DELETE /api/products/{id}`,
`POST /api/products/{id}/reserve?quantity=n`, `GET /actuator/health`

**gateway-service** (public):
- `GET /health`
- `GET /api/orders`, `GET /api/orders/{id}` — proxied to orders-service
- `GET /api/products`, `GET /api/products/{id}` — proxied to inventory-service
- `POST /api/checkout` — `{ "customerName": "...", "productId": 1, "quantity": 2 }` — reserves stock then creates the order

## Running locally with Docker Compose

```bash
docker compose up --build
```
Then:
```bash
curl http://localhost:8080/api/products
curl -X POST http://localhost:8080/api/checkout \
  -H "Content-Type: application/json" \
  -d '{"customerName":"Sanjay","productId":1,"quantity":2}'
```

## CI

Each service has its own GitHub Actions workflow (triggers only on changes to that service's folder):
build → unit test → SonarCloud → OWASP Dependency-Check → Docker build → Trivy image scan → push to Azure
Container Registry (main branch only, via OIDC — no stored Azure secret).

**Required repo secrets:** `AZURE_CLIENT_ID`, `AZURE_TENANT_ID`, `AZURE_SUBSCRIPTION_ID`, `SONAR_TOKEN`,
optionally `NVD_API_KEY`.
**Required repo variables:** `ACR_NAME`, `SONAR_ORGANIZATION`.

These become available once `project02-aks-platform-infra` (ACR + OIDC) and a SonarCloud project are set up —
until then, the build/test/scan stages still run; only the ACR push step is blocked.

## Deployment

This repo does not deploy itself. Once an image lands in ACR, `project02-aks-gitops-manifests` is updated
(image tag bump) and ArgoCD — running in the AKS cluster — syncs the change automatically.

---
_Author: Sanjay Naidu · https://github.com/Sanjay-Naidu_
