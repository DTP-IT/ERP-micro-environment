# Kubernetes manifests

---
# 🇻🇳 Hướng dẫn Kubernetes (Tiếng Việt)

Chúng tôi cung cấp các manifest Kustomize cho các môi trường dev/staging/prod.

## Sử dụng Kustomize (khuyến nghị)
- Dev (BASE_DOMAIN=dev.localhost):
	- kubectl apply -k k8s/overlays/dev
- Staging (BASE_DOMAIN=staging.localhost):
	- kubectl apply -k k8s/overlays/staging
- Prod (thiết lập domain thực tế và secret TLS):
	- kubectl apply -k k8s/overlays/prod

Ghi chú:
- Các host Ingress trong `k8s/apps/ingress.yaml` sử dụng `${BASE_DOMAIN}` và sẽ được thay thế theo từng overlay.
- Với môi trường prod, tạo secret `wildcard-erp-tls` hoặc điều chỉnh patch/secret TLS theo issuer của bạn.
- Thay thế image `your-registry/...` bằng image đã được CI/CD build và publish.

## Dùng kubectl thuần (cách cũ)
Nếu muốn, bạn có thể apply từng phần theo thứ tự sau:

- kubectl apply -f k8s/infra/namespace.yaml
- kubectl apply -f k8s/infra/traefik.yaml
- kubectl apply -f k8s/infra/mysql.yaml
- kubectl apply -f k8s/infra/redis.yaml
- kubectl apply -f k8s/infra/minio.yaml
- kubectl apply -f k8s/infra/keycloak.yaml
- kubectl apply -f k8s/infra/rabbitmq.yaml
- kubectl apply -f k8s/apps/apis.yaml
- kubectl apply -f k8s/apps/nginx.yaml
- kubectl apply -f k8s/apps/ingress.yaml

---

We provide Kustomize bases and overlays for dev/staging/prod.

## With Kustomize (recommended)
- Dev (BASE_DOMAIN=dev.localhost):
	- kubectl apply -k k8s/overlays/dev
- Staging (BASE_DOMAIN=staging.localhost):
	- kubectl apply -k k8s/overlays/staging
- Prod (set your real domains and TLS secret):
	- kubectl apply -k k8s/overlays/prod

Notes:
- Ingress hosts in `k8s/apps/ingress.yaml` use `${BASE_DOMAIN}` and will expand per overlay.
- For prod, create `wildcard-erp-tls` or adapt the TLS patch/secret per your issuer.
- Replace `your-registry/...` images with those published by CI/CD.

## Plain kubectl (legacy)
If you prefer, apply infra then apps in this order:

- kubectl apply -f k8s/infra/namespace.yaml
- kubectl apply -f k8s/infra/traefik.yaml
- kubectl apply -f k8s/infra/mysql.yaml
- kubectl apply -f k8s/infra/redis.yaml
- kubectl apply -f k8s/infra/minio.yaml
- kubectl apply -f k8s/infra/keycloak.yaml
- kubectl apply -f k8s/infra/rabbitmq.yaml
- kubectl apply -f k8s/apps/apis.yaml
- kubectl apply -f k8s/apps/nginx.yaml
- kubectl apply -f k8s/apps/ingress.yaml
