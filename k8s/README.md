# Kubernetes manifests (dev skeleton)

This folder contains a minimal K8s setup mirroring docker-compose services for dev/staging experiments.

Apply order:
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

Notes:
- Replace `your-registry/...` with your built images from CI/CD.
- Configure Secrets for DB credentials in production.
- For local DNS of `*.localhost`, use an Ingress controller that resolves locally (Traefik kind/LoadBalancer may require extra setup on Windows).
