// Load shared library for reusable pipeline components
library identifier: 'erp-shared-pipeline@main', retriever: modernSCM([
    $class: 'GitSCMSource',
    remote: 'https://github.com/DTP-IT/ERP-micro-environment.git',
    credentialsId: 'github-token'
])

// Use the shared pipeline for api-users service
buildApiService([
    // Service configuration
    service: 'api-users',
    deployment: 'api-users',
    container: 'php-fpm',
    
    // Repository configuration (use current repo for mono-repo approach)
    // repoUrl: 'https://github.com/DTP-IT/ERP-API-USERS.git', // Uncomment for separate repo
    // credentialsId: 'github-token',
    
    // Build configuration
    dockerfile: 'docker/php/Dockerfile',
    buildContext: 'services/api-users',
    
    // Registry configuration
    registry: 'ghcr.io/dtp-it',
    registryCredentials: 'ghcr-token', // Configure this in Jenkins credentials
    
    // Kubernetes configuration
    namespace: 'erp',
    kubeContext: 'docker-desktop',
    
    // Feature flags - enable/disable pipeline features
    enableTests: true,
    enableSast: true,
    enableAudit: true,
    enableImageScan: true,
    
    // Health check configuration
    healthUrl: 'http://api.users.dev.localhost/health',
    
    // Custom test command (optional)
    // testCommand: 'docker run --rm -v $(pwd):/app php:8.4-cli bash -c "cd /app && composer test"'
])
