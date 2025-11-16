# E-Commerce Demo Monorepo

This repository bundles a full e-commerce example into a single project: a React-based control panel, a Go indexing service, and three Spring Boot microservices. Docker Compose brings up PostgreSQL, Kafka/Zookeeper, and Elasticsearch with one command.

## Architecture Overview

| Component | Technology | Default Port | Description |
| --- | --- | --- | --- |
| `frontend` | React + Vite | 5173 | UI for exercising the product → stock → price workflow. |
| `product-service` | Spring Boot (Java 20) | 8081 | Product CRUD + Kafka producer. |
| `stock-service` | Spring Boot (Java 21) | 8082 | Stock management + Kafka producer. |
| `price-service` | Spring Boot (Java 21) | 8083 | Price management + Kafka producer. |
| `index-service` | Go + Gin | 8090 | Reads aggregated data from Elasticsearch. |
| `postgres` | PostgreSQL 16 | 5432 | Seeds `products_db`, `stocks_db`, `prices_db`. |
| `kafka` / `zookeeper` | Confluent Platform | 9092 / 2181 | Event streaming, topic bootstrap (`product-events`, `stock-events`, `price-events`, `index-acks`). |
| `elasticsearch` | Elasticsearch 8 | 9200 | Search and aggregation tier. |

All databases and queues persist to Docker volumes: `postgres-data`, `kafka-data`, `zookeeper-data`, `elasticsearch-data`.

## Prerequisites

- Docker Desktop on Windows (WSL2 backend recommended)
- (Optional) Local development toolchain: Java 21 JDK, Go 1.24+, Node.js 20+

## Environment Variables

Every folder includes a `.env.example` template. Because `.gitignore` excludes all `.env` files, secrets never enter the repo.

> **Note:** Spring services and the Go service refer to `kafka`, `postgres`, and `elasticsearch` hostnames inside the Docker network. Keep those values while running with Compose.

| File | Purpose |
| --- | --- |
| `/.env.example` | Compose-level ports, credentials, shared defaults. |
| `/frontend/.env.example` | Vite build-time API endpoints. |
| `/product-service/.env.example` | Spring datasource, Kafka, Elasticsearch settings. |
| `/stock-service/.env.example` | Spring datasource, Kafka, Elasticsearch settings. |
| `/price-service/.env.example` | Spring datasource, Kafka, Elasticsearch settings. |
| `/index-service/.env.example` | Go service port and Elasticsearch URLs. |

### Copy templates into real files

```powershell
Copy-Item .env.example .env
Copy-Item frontend/.env.example frontend/.env
Copy-Item product-service/.env.example product-service/.env
Copy-Item stock-service/.env.example stock-service/.env
Copy-Item price-service/.env.example price-service/.env
Copy-Item index-service/.env.example index-service/.env
```

Set strong passwords where needed and never commit those `.env` files.

## Running with Docker Compose

```powershell
# First run or after Dockerfile changes
docker compose up --build

# Stop everything
docker compose down
```

- Compose launches a short-lived `kafka-setup` container that creates all topics.
- PostgreSQL provisions three databases on startup (`products_db`, `stocks_db`, `prices_db`).
- Elasticsearch runs single-node with xpack security disabled; enable authentication in production.

### Health checks

Track services with `docker compose ps`, and stream logs via `docker compose logs -f product-service` (or any service).

## Pushing the Monorepo to GitHub

1. Create an empty GitHub repository while keeping this folder structure.
2. Commit everything except the real `.env` files (already ignored) and keep every `.env.example` template.
3. Standard Git workflow:
   ```powershell
   git init
   git add .
   git commit -m "feat: bootstrap ecommerce monorepo"
   git remote add origin <github-url>
   git push -u origin main
   ```

## Security Notes

- All services now read configuration from environment variables, so secrets stay out of the codebase.
- To move beyond `.env`, pass `--env-file` to Compose or adopt Docker Swarm/Kubernetes secret stores.
- Default passwords are for development only—rotate them before deploying to any shared environment.

## Local Development Tips

- Run each Spring service with `mvn spring-boot:run` inside its folder and map `.env` values to `SPRING_...` env vars in your IDE.
- Start the Go service via `go run ./main.go` and load env vars using `direnv`, `dotenv`, or your shell profile.
- For the frontend, run `npm install` followed by `npm run dev` to start the Vite dev server.

## Next Steps

- Enable Elasticsearch security and define users/passwords for production.
- Consider scaling Kafka to multiple brokers with persistent topic configurations.
- Automate `docker compose config` and `docker compose build` inside your CI/CD pipelines.
