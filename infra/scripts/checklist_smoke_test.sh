#!/usr/bin/env bash
# Quick smoke test against checklist items. Non-zero exit if critical fail.
set -euo pipefail

YELLOW='\033[1;33m'; GREEN='\033[0;32m'; RED='\033[0;31m'; NC='\033[0m'
pass() { echo -e "${GREEN}[PASS]${NC} $1"; }
warn() { echo -e "${YELLOW}[WARN]${NC} $1"; }
fail() { echo -e "${RED}[FAIL]${NC} $1"; exit 1; }

# 1. Containers up
for s in traefik mysql redis minio keycloak rabbitmq nginx-users nginx-departments nginx-chat nginx-timekeeping fe-users fe-departments fe-chat fe-timekeeping; do
  if ! docker compose ps --status running --services | grep -q "^$s$"; then
    fail "Service $s not running"
  fi
 done
pass "All core containers running"

# 2. HTTP endpoints
curl -fsS http://traefik.localhost >/dev/null && pass "Traefik dashboard reachable (auth not enforced in dev)" || warn "Traefik dashboard not reachable"

curl -fsS "http://api.users.localhost" >/dev/null && pass "Users API reachable" || warn "Users API not reachable"
curl -fsS "http://api.departments.localhost" >/dev/null && pass "Departments API reachable" || warn "Departments API not reachable"
curl -fsS "http://api.chat.localhost" >/dev/null && pass "Chat API reachable" || warn "Chat API not reachable"
curl -fsS "http://api.timekeeping.localhost" >/dev/null && pass "Timekeeping API reachable" || warn "Timekeeping API not reachable"

# 3. Datastores
# MySQL
if docker compose exec -T mysql mysql -uroot -prootpassword -e "SHOW DATABASES LIKE 'users'" | grep -q users; then
  pass "MySQL databases initialized"
else
  warn "MySQL databases missing"
fi

# Redis ping
docker compose exec -T redis redis-cli ping | grep -q PONG && pass "Redis PONG" || warn "Redis not responding"

# MinIO health
curl -fsS http://localhost:9001 >/dev/null && pass "MinIO console reachable" || warn "MinIO console not reachable"

# RabbitMQ health
curl -fsS http://localhost:15672 >/dev/null && pass "RabbitMQ management reachable" || warn "RabbitMQ mgmt not reachable"

# 4. Auth (Keycloak dev mode)
curl -fsS http://auth.localhost >/dev/null && pass "Keycloak reachable" || warn "Keycloak not reachable"

# 5. Advanced items (informational only)
warn "Kubernetes not configured (dev compose only)"
warn "No message broker (Kafka/RabbitMQ) configured"
warn "No Service Mesh configured"
warn "No OpenTelemetry collector configured"
warn "No API Gateway rate-limiting/authZ policies configured in Traefik (dev)"

exit 0
