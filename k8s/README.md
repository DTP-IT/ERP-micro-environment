# Kubernetes manifests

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
