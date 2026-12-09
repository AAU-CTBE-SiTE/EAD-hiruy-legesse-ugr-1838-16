# Lab 10 - Spring Cloud Microservices, Git Config, Eureka, API Gateway & Ollama AI Q&A

## Architecture
- **Git Config Repository** (`../config-repo/*.yml`): Stores shared and service-specific `.yml` configurations and sensitive properties (`spring.datasource.*`, `app.security.internal-secret`, `app.ai.api-key`, `spring.ai.ollama.*`).
- **Config Server** (`config-server`, port `8888`): Pulls `.yml` configs from Git (`config-repo/`). Automatically resolves the local Git repository root when `CONFIG_GIT_URI` is unset, or uses `CONFIG_GIT_URI` when set to the GitHub repository URL.
- **Eureka Server** (`eureka-server`, port `8761`): Service discovery registry.
- **API Gateway** (`api-gateway`, port `8080`, `spring-cloud-starter-gateway-server-webflux`): Single entry point routing `/api/customers/**`, `/api/orders/**`, `/api/products/**`, and `/api/ai/**` via `lb://<service-name>`.
- **Customer Service** (`customer-service`, port `8081`): Customer CRUD backed by the unified database (`customers` table).
- **Order Service** (`order-service`, port `8082`): Order CRUD + Eureka-load-balanced customer lookup backed by the unified database (`orders` table).
- **Product Service** (`product-service`, port `8083`): Product & inventory CRUD backed by the unified database (`products` table).
- **AI Q&A Service** (`ai-qa-service`, port `8084`): Spring AI (`spring-ai-starter-model-ollama`) + Ollama service querying the unified database (`customers`, `products`, `orders`) to answer questions like:
  - `"How many orders does customer 101 order?"`
  - `"Who orders what?"` (e.g., `"Customer 102 has ordered Samsung 29"`)

## 1 Database & 1 Dataset
Start the single shared MySQL database (`enterprise_lab_db`) pre-seeded with `db/init.sql`:
```bash
cd microservices
docker compose up -d
```

## Running the Services (via API Gateway on `:8080`)
1. Start `config-server` (`8888`)
2. Start `eureka-server` (`8761`)
3. Start `customer-service` (`8081`), `order-service` (`8082`), `product-service` (`8083`), `ai-qa-service` (`8084`)
4. Start `api-gateway` (`8080`)

## Example Gateway Requests
- `GET http://localhost:8080/api/customers`
- `GET http://localhost:8080/api/orders`
- `GET http://localhost:8080/api/products`
- `POST http://localhost:8080/api/ai/ask` with `{"question": "How many orders does customer 101 order?"}`
- `POST http://localhost:8080/api/ai/ask` with `{"question": "Who orders what?"}`
