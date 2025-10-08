# Checklist đánh giá Microservices (Basic → Advanced)

Gợi ý chấm điểm: 0 = chưa có, 1 = đang làm, 2 = đạt/ổn.

## A. Kiến trúc & Tổ chức
- [ ] A1. Bounded Contexts rõ ràng, tách domain: Auth, Users, Departments, Chat, Timekeeping, Global Config
- [ ] A2. Public API hợp đồng rõ (OpenAPI/gRPC proto), versioning
- [ ] A3. Giao tiếp liên dịch vụ: HTTP/gRPC có timeout, retry, circuit-breaker
- [ ] A4. Message broker cho async (Kafka/RabbitMQ) và event-driven
- [ ] A5. Service Discovery + API Gateway (rate limit, authN/Z, transform)
- [ ] A6. Schema registry và chiến lược migration (backward/forward compatible)
- [ ] A7. Idempotency keys cho API/event xử lý lặp
- [ ] A8. Feature flags/Global config roll-out theo môi trường

## B. Triển khai & DevOps
- [ ] B1. CI/CD tự động (build, test, scan, deploy) per service
- [ ] B2. Hạ tầng: Kubernetes/Nomad hoặc serverless; IaC (Terraform/Helm)
- [ ] B3. Blue/Green hoặc Canary release, rollback tự động
- [ ] B4. Secrets management (Vault/KMS), không commit secrets
- [ ] B5. Resource quota/limits, HPA/VPA cho autoscaling
- [ ] B6. Image/Artifact registry, SBOM, ký số (cosign)

## C. Quan sát & Độ tin cậy
- [ ] C1. Centralized logging (ELK/OpenSearch) + correlation IDs
- [ ] C2. Metrics (RED/USE) + SLO/SLI, alerting (Prometheus/Grafana)
- [ ] C3. Distributed tracing (OpenTelemetry) qua gateway và services
- [ ] C4. Health checks (liveness/readiness/startup)
- [ ] C5. Chaos testing/circuit-breaker/throttling

## D. Dữ liệu & Nhất quán
- [ ] D1. Database per service; không chia sẻ DB schema trực tiếp
- [ ] D2. Saga/Outbox pattern cho giao dịch phân tán
- [ ] D3. Event sourcing/CDC nơi phù hợp; deduplication
- [ ] D4. Caching (Redis) với TTL, cache invalidation chiến lược
- [ ] D5. Backup/Restore + DR (RPO/RTO), PITR

## E. Bảo mật
- [ ] E1. AuthN: OAuth2.1/OIDC, Passwordless/2FA nếu cần
- [ ] E2. AuthZ: RBAC/ABAC; policy-as-code (OPA/Styra/cedar)
- [ ] E3. TLS mọi nơi, mTLS nội bộ (Service Mesh: Istio/Linkerd)
- [ ] E4. Input validation, rate limit, WAF; chống replay
- [ ] E5. Secret rotation, key management, audit trail, tamper-evidence
- [ ] E6. SAST/DAST/Dependency scan trong CI

## F. Hiệu năng & Chi phí
- [ ] F1. Benchmark contract (p50/p95/p99), soak test
- [ ] F2. Capacity planning, load shedding, backpressure
- [ ] F3. Cost monitoring (per service), rightsizing

## G. Vận hành & Quy trình
- [ ] G1. Runbook/Playbook, on-call, incident management (SEV-ladder)
- [ ] G2. Postmortem không đổ lỗi; RCA ghi nhận action items
- [ ] G3. Tài liệu kiến trúc cập nhật; ADRs

---

## H. Checklist theo từng service

### Auth Service
- [ ] H1. OIDC Provider hoặc tích hợp IdP (Keycloak/Auth0/Azure AD)
- [ ] H2. JWT với rotation/short-lived + refresh tokens, revocation list
- [ ] H3. MFA/2FA, WebAuthn nơi phù hợp; password hashing (Argon2/bcrypt)
- [ ] H4. Session store stateless hoặc sticky nếu bắt buộc

### Users Service
- [ ] H5. CRUD người dùng, profile, avatar; soft-delete + GDPR (xóa/ẩn danh)
- [ ] H6. Quan hệ với Departments bằng IDs/events, không join cross-DB
- [ ] H7. Search/index (Elastic/OpenSearch) khi cần

### Departments Service
- [ ] H8. Cấu trúc tổ chức cây/phòng ban; role/permission mapping
- [ ] H9. Event khi thay đổi cơ cấu để đồng bộ downstream (chat/timekeeping)

### Chat Service
- [ ] H10. Realtime (WebSocket/WebRTC), fan-out qua broker; lưu trữ message
- [ ] H11. E2EE (tùy bối cảnh), chống spam, rate limit; search message
- [ ] H12. Delivery semantics: at-least-once + idempotent consumer

### Timekeeping Service
- [ ] H13. Máy chấm công/Geo-fencing; xử lý ca làm, overtime, holiday
- [ ] H14. Chống gian lận (root/jailbreak, spoofing); offline-first sync
- [ ] H15. Báo cáo, tính lương tích hợp qua events/API

### Global Config Service
- [ ] H16. Feature flags/config động theo môi trường/tenant
- [ ] H17. Rollout an toàn, audit changes, cache + invalidate
- [ ] H18. Bootstrap discovery/config cho toàn hệ thống

---
Mẹo áp dụng: bắt đầu đạt mức Basic (A1–E1), khóa cứng vận hành (B1–C4), sau đó nâng cấp dần Advanced (Sagas, Mesh, Chaos).