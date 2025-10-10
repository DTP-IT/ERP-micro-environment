# Enterprise CI/CD with Jenkins Shared Library

This document outlines the enterprise-grade CI/CD implementation for the ERP microservices using Jenkins shared libraries, following DevOps best practices and security standards.

## Architecture Overview

Our CI/CD solution implements:
- **Shared Pipeline Library**: Reusable, standardized pipelines
- **Multi-Environment Deployment**: dev → staging → prod progression
- **Security-First Approach**: SAST, dependency scanning, image vulnerability checks
- **GitOps Principles**: Infrastructure and configuration as code
- **Observability**: Comprehensive logging and monitoring integration

## Setup Instructions

### 1. Deploy Jenkins with Configuration as Code

```bash
# Apply Jenkins with all configurations
kubectl apply -f k8s/jenkins/rbac.yaml
kubectl apply -f k8s/jenkins/jenkins.yaml

# Wait for deployment
kubectl -n erp rollout status deployment/jenkins
```

### 2. Configure GitHub Credentials

Update the secret in `k8s/jenkins/jenkins.yaml`:
```yaml
stringData:
  github-username: "your-github-username"
  github-token: "ghp_your_github_personal_access_token"
```

Then apply:
```bash
kubectl apply -f k8s/jenkins/jenkins.yaml
```

### 3. Access Jenkins Dashboard

- URL: http://jenkins.dev.localhost/
- Username: admin
- Password: admin123 (change this in production)

## Pipeline Features

### Core Pipeline Stages

1. **Checkout**: Source code retrieval with proper credentials
2. **Code Quality & Security**: Parallel execution of:
   - SAST (Static Application Security Testing)
   - Dependency vulnerability scanning
   - Unit tests with coverage reporting
3. **Build**: Docker image creation with proper tagging
4. **Image Security Scan**: Container vulnerability assessment
5. **Push**: Conditional image publishing to registry
6. **Deploy**: Environment-specific Kubernetes deployment
7. **Health Check**: Post-deployment validation

### Security Integration (Checklist B6, E6 Compliance)

```groovy
// SAST - PHP Security Analysis
stage('SAST - PHP Security') {
    steps {
        sh '''
            docker run --rm -v "$(pwd):/app" \
            composer/composer:latest security:check /app/composer.lock
        '''
    }
}

// Container Image Vulnerability Scanning
stage('Image Security Scan') {
    steps {
        sh '''
            docker run --rm -v /var/run/docker.sock:/var/run/docker.sock \
            aquasec/trivy:latest image --severity HIGH,CRITICAL ${FULL_IMAGE}
        '''
    }
}
```

### Multi-Environment Deployment

The pipeline automatically determines deployment targets based on branch:
- `develop` → dev environment (erp namespace)
- `staging` → staging environment (erp-staging namespace)  
- `main/master` → production environment (erp-prod namespace)

## Usage Examples

### Option 1: Multibranch Pipeline (Recommended)

The Jenkins Configuration as Code automatically creates a multibranch pipeline that:
- Monitors all branches in the repository
- Triggers builds on push/PR events
- Uses the shared library for consistent builds

### Option 2: Manual Pipeline Job

For manual deployments with custom parameters:

```groovy
// Use in Jenkins Pipeline job
@Library('erp-shared-pipeline') _

buildApiService([
    service: 'api-users',
    dockerfile: 'docker/php/Dockerfile',
    buildContext: 'services/api-users',
    registry: 'ghcr.io/dtp-it',
    registryCredentials: 'ghcr-token',
    enableTests: true,
    enableSast: true,
    enableImageScan: true,
    healthUrl: 'http://api.users.dev.localhost/health'
])
```

## Service Configuration

Each service can be configured independently:

```groovy
buildApiService([
    // Service identification
    service: 'api-departments',
    deployment: 'api-departments', 
    container: 'php-fpm',
    
    // Build configuration
    dockerfile: 'docker/php/Dockerfile',
    buildContext: 'services/api-departments',
    
    // Registry settings
    registry: 'ghcr.io/dtp-it',
    registryCredentials: 'ghcr-token',
    
    // Feature toggles
    enableTests: true,
    enableSast: true,
    enableAudit: true,
    enableImageScan: true,
    
    // Environment-specific settings
    namespace: 'erp',
    kubeContext: 'docker-desktop',
    healthUrl: 'http://api.departments.dev.localhost/health'
])
```

---

# 🇻🇳 Hướng dẫn CI/CD cấp doanh nghiệp với Jenkins

## Tổng quan kiến trúc

Giải pháp CI/CD của chúng tôi triển khai:
- **Shared Pipeline Library**: Pipeline có thể tái sử dụng, chuẩn hóa
- **Triển khai đa môi trường**: Tiến trình dev → staging → prod
- **Bảo mật ưu tiên**: SAST, quét dependency, kiểm tra lỗ hổng image
- **Nguyên tắc GitOps**: Hạ tầng và cấu hình dạng code
- **Khả năng quan sát**: Tích hợp logging và monitoring toàn diện

## Hướng dẫn thiết lập

### 1. Triển khai Jenkins với Configuration as Code

```bash
# Áp dụng Jenkins với đầy đủ cấu hình
kubectl apply -f k8s/jenkins/rbac.yaml
kubectl apply -f k8s/jenkins/jenkins.yaml

# Chờ triển khai hoàn tất
kubectl -n erp rollout status deployment/jenkins
```

### 2. Cấu hình GitHub credentials

Cập nhật secret trong `k8s/jenkins/jenkins.yaml`:
```yaml
stringData:
  github-username: "your-github-username"
  github-token: "ghp_your_github_personal_access_token"
```

### 3. Truy cập Jenkins Dashboard

- URL: http://jenkins.dev.localhost/
- Username: admin  
- Password: admin123 (đổi trong môi trường production)

## Tính năng Pipeline

### Các giai đoạn chính

1. **Checkout**: Lấy source code với credentials phù hợp
2. **Chất lượng & Bảo mật code**: Thực thi song song:
   - SAST (Kiểm tra bảo mật tĩnh)
   - Quét lỗ hổng dependency
   - Unit tests với báo cáo coverage
3. **Build**: Tạo Docker image với tag phù hợp
4. **Quét bảo mật Image**: Đánh giá lỗ hổng container
5. **Push**: Publish image lên registry (có điều kiện)
6. **Deploy**: Triển khai K8s theo môi trường
7. **Health Check**: Kiểm tra sau triển khai

### Tích hợp bảo mật (Tuân thủ Checklist B6, E6)

Pipeline tự động xác định target deployment dựa trên branch:
- `develop` → môi trường dev (namespace erp)
- `staging` → môi trường staging (namespace erp-staging)
- `main/master` → môi trường production (namespace erp-prod)

## Cách sử dụng

### Tùy chọn 1: Multibranch Pipeline (Khuyến nghị)

Jenkins Configuration as Code tự động tạo multibranch pipeline để:
- Theo dõi tất cả branches trong repository
- Trigger builds khi có push/PR events  
- Sử dụng shared library cho builds nhất quán

### Tùy chọn 2: Manual Pipeline Job

Cho triển khai thủ công với tham số tùy chỉnh - xem ví dụ trong phần tiếng Anh ở trên.

## Lợi ích

- ✅ **Tuân thủ checklist**: Đáp ứng các yêu cầu B1, B6, E6
- ✅ **Tái sử dụng**: Shared library cho tất cả microservices
- ✅ **Bảo mật**: Tích hợp scanning toàn diện
- ✅ **Scalable**: Dễ dàng thêm service mới
- ✅ **Observability**: Sẵn sàng cho monitoring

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
