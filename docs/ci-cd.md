# Jenkins CI/CD for api-users

This guide sets up a Jenkins pipeline to build the `api-users` Docker image and deploy it to your Kubernetes cluster using the kustomize overlays already in this repo.

## Prerequisites

- Jenkins agent (or controller) with:
  - Docker CLI and daemon access (build/push images)
  - kubectl configured with your cluster context (e.g., `docker-desktop`)
  - Git access to this repository
- Kubernetes cluster with the `erp` namespace and Traefik already applied (use `k8s/overlays/dev`).
- A container registry account (Docker Hub, GHCR, etc.) if you plan to push images.

## RBAC for Jenkins

Apply a limited-permission ServiceAccount and Role in the `erp` namespace:

```bash
kubectl apply -f k8s/jenkins/rbac.yaml
```

If you run kubectl from Jenkins using the node's kubeconfig, you don't need to mount this SA. If you prefer using a token, create one and configure it as a Jenkins credential.

## Jenkins Credentials

- docker-registry: Username + Password for your registry. Create in Jenkins as a Credentials entry with ID `docker-registry` (or change the pipeline parameter `DOCKER_CREDENTIALS_ID`).
- Optional: kubeconfig or token if your Jenkins agent does not already have cluster access.

## Pipeline: Jenkinsfile

This repository includes a `Jenkinsfile` with stages:

1. Prepare: Calculate a unique image tag using branch + commit + build number.
2. Docker Build: Build image from `docker/php/Dockerfile` with context `services/api-users`.
3. Sanity Test: Run `php -v` inside the built image.
4. Docker Push: Optional push to the configured registry.
5. K8s Apply Overlay: `kubectl apply -k k8s/overlays/$ENV` to ensure resources exist.
6. K8s Deploy Image: `kubectl set image` on the `api-users` Deployment, patch `imagePullPolicy` to `Always`, and wait for rollout.

## Typical usage

- Create a Multibranch Pipeline or Pipeline job pointing to this repo.
- Set parameters as needed:
  - ENV: dev
  - REGISTRY: docker.io/<your-user> (or ghcr.io/<org>)
  - IMAGE_REPO: api-users
  - KUBE_CONTEXT: docker-desktop
  - PUSH_IMAGE: true
- Run the build. On success, the Deployment `api-users` in namespace `erp` will use the new image tag.

## Notes

- The deployment patch sets `imagePullPolicy: Always` to ensure new tags are pulled. In your current `apps.yaml`, `imagePullPolicy: Never` was used for local images. The pipeline overrides this so the cluster pulls from your registry.
- If you prefer immutable tags (recommended), you can also set an image digest and skip the policy patch.
- Ensure your Traefik ingress is working. Validate with:

```bash
curl -I http://api.users.dev.localhost/
```

## Troubleshooting

- ImagePullBackOff: Ensure the image exists in the registry and Jenkins pushed it successfully; confirm node has credentials if using a private registry (use imagePullSecrets or node-level login).
- RBAC denied: Confirm the Role/RoleBinding in `k8s/jenkins/rbac.yaml` and that your kubectl context has rights in `erp`.
- Stuck rollout: Inspect events and pod logs:

```bash
kubectl -n erp get events --sort-by=.lastTimestamp | tail -n 50
kubectl -n erp logs deploy/api-users -c php-fpm --tail=200
```

---

Happy shipping!
