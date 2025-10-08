# ERP Microservices Dev Environment (Docker)

This repository provides a development-ready Docker setup for:

- Auth: Keycloak
- APIs: Laravel 12 (PHP 8.4, FPM) for users, departments, chat, timekeeping
- Frontends: Vue + Vuetify (Node 24) for each API
- Infra: MySQL 8.4, Redis 7, MinIO, Traefik

## Prerequisites
- Docker Desktop (Windows)
- Ensure `*.localhost` domains resolve. Traefik uses host-based routing.

## Quick start
1. Start stack
   - docker compose up -d --build
2. Open services
   - Traefik: http://traefik.localhost
   - Keycloak: http://auth.localhost
   - APIs (per-service subdomains):
      - Users API: http://api.users.localhost
      - Departments API: http://api.departments.localhost
      - Chat API: http://api.chat.localhost
      - Timekeeping API: http://api.timekeeping.localhost
   - FE Users: http://users.localhost
    - FE Departments: http://departments.localhost
    - FE Chat: http://chat.localhost
    - FE Timekeeping: http://timekeeping.localhost

## Initial app scaffolding
Each service folder is empty by default. You can generate Laravel apps and Vue apps inside containers:

### Laravel (per API service)
- docker compose run --rm api-users bash -lc "composer create-project laravel/laravel . && php artisan key:generate"
- Repeat for `api-departments`, `api-chat`, `api-timekeeping`

### Vue + Vuetify (per FE service)
Note: With Option B, FE containers idle if no `package.json` yet. Scaffold when ready:
- docker compose run --rm fe-users sh -lc "npm create vite@latest . -- --template vue && npm i vuetify@latest && npm i"
- Repeat for other FE services

## Environment & data
- MySQL initialized with databases: users, departments, chat, timekeeping; user `erp` / `erp123`.
- Redis available at `redis:6379`.
- MinIO at http://localhost:9001 (console) and http://localhost:9000 (S3 API). Default creds `minioadmin` / `minioadmin123`.
- RabbitMQ management at http://localhost:15672 (guest/guest); AMQP at amqp://guest:guest@localhost:5672

## Notes
- Nginx containers proxy to php-fpm containers of each API.
- Traefik routes based on hostnames. If Windows DNS doesn’t resolve `*.localhost`, add entries to hosts file.
- For production, add TLS, real databases, secrets manager, and CI/CD pipelines.

## Checklist smoke test
Run a quick verification against the checklist basics (containers, routes, datastores, auth):

- docker compose up -d
- bash infra/scripts/checklist_smoke_test.sh

The script also prints warnings for advanced checklist items that aren’t included in this dev setup (Kubernetes, Kafka/RabbitMQ, Service Mesh, OpenTelemetry, rate limiting, etc.).
