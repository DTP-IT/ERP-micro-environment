def call(Map config) {
    pipeline {
        agent any
        
        options {
            timestamps()
            ansiColor('xterm')
            buildDiscarder(logRotator(numToKeepStr: '10'))
            disableConcurrentBuilds()
            skipDefaultCheckout()
        }
        
        environment {
            // Dynamic environment variables
            SERVICE_NAME = config.service ?: 'unknown-service'
            REGISTRY = config.registry ?: 'ghcr.io/dtp-it'
            IMAGE_TAG = "${env.BRANCH_NAME}-${env.GIT_COMMIT?.take(7) ?: 'latest'}-${env.BUILD_NUMBER}"
            IMAGE_NAME = "${REGISTRY}/${SERVICE_NAME}"
            FULL_IMAGE = "${IMAGE_NAME}:${IMAGE_TAG}"
            
            // Kubernetes configuration
            K8S_NAMESPACE = config.namespace ?: 'erp'
            DEPLOYMENT_NAME = config.deployment ?: SERVICE_NAME
            CONTAINER_NAME = config.container ?: 'php-fpm'
        }
        
        stages {
            stage('Checkout') {
                steps {
                    script {
                        // Checkout source code based on config
                        if (config.repoUrl) {
                            checkout([
                                $class: 'GitSCM',
                                branches: [[name: "*/${config.branch ?: env.BRANCH_NAME}"]],
                                userRemoteConfigs: [[
                                    url: config.repoUrl,
                                    credentialsId: config.credentialsId ?: 'github-token'
                                ]]
                            ])
                        } else {
                            // Use current repo (for mono-repo approach)
                            checkout scm
                        }
                        
                        // Set GIT_COMMIT if not available
                        env.GIT_COMMIT = sh(
                            script: 'git rev-parse HEAD',
                            returnStdout: true
                        ).trim()
                    }
                }
            }
            
            stage('Prepare') {
                steps {
                    script {
                        echo "Building service: ${SERVICE_NAME}"
                        echo "Image: ${FULL_IMAGE}"
                        echo "Target namespace: ${K8S_NAMESPACE}"
                        echo "Dockerfile: ${config.dockerfile ?: 'Dockerfile'}"
                        echo "Build context: ${config.buildContext ?: '.'}"
                    }
                }
            }
            
            stage('Code Quality & Security') {
                parallel {
                    stage('SAST - PHP Security') {
                        when {
                            expression { config.enableSast != false }
                        }
                        steps {
                            script {
                                try {
                                    // PHP Security checker for Laravel/PHP projects
                                    sh '''
                                        docker run --rm -v "$(pwd):/app" \
                                        composer/composer:latest security:check /app/composer.lock || true
                                    '''
                                } catch (Exception e) {
                                    echo "SAST scan failed: ${e.message}"
                                }
                            }
                        }
                    }
                    
                    stage('Dependency Audit') {
                        when {
                            expression { config.enableAudit != false }
                        }
                        steps {
                            script {
                                try {
                                    // Check for known vulnerabilities
                                    sh '''
                                        if [ -f composer.json ]; then
                                            docker run --rm -v "$(pwd):/app" -w /app \
                                            composer:latest audit || true
                                        fi
                                    '''
                                } catch (Exception e) {
                                    echo "Dependency audit failed: ${e.message}"
                                }
                            }
                        }
                    }
                    
                    stage('Unit Tests') {
                        when {
                            expression { config.enableTests != false }
                        }
                        steps {
                            script {
                                try {
                                    if (config.testCommand) {
                                        sh config.testCommand
                                    } else {
                                        // Default Laravel test
                                        sh '''
                                            if [ -f artisan ]; then
                                                docker run --rm -v "$(pwd):/app" -w /app \
                                                php:8.4-cli bash -c "
                                                    apt-get update && apt-get install -y git unzip libzip-dev
                                                    docker-php-ext-install zip pdo pdo_mysql
                                                    curl -sS https://getcomposer.org/installer | php
                                                    php composer.phar install --no-interaction
                                                    php artisan test --junit=test-results.xml || true
                                                "
                                            fi
                                        '''
                                    }
                                } catch (Exception e) {
                                    echo "Tests failed: ${e.message}"
                                }
                            }
                        }
                        post {
                            always {
                                script {
                                    if (fileExists('test-results.xml')) {
                                        publishTestResults testResultsPattern: 'test-results.xml'
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            stage('Build Image') {
                steps {
                    script {
                        def dockerfile = config.dockerfile ?: 'docker/php/Dockerfile'
                        def buildContext = config.buildContext ?: 'services/' + SERVICE_NAME
                        
                        echo "Building with dockerfile: ${dockerfile}, context: ${buildContext}"
                        
                        // Build Docker image
                        sh "docker build -f ${dockerfile} -t ${FULL_IMAGE} ${buildContext}"
                        
                        // Tag as latest for current branch
                        sh "docker tag ${FULL_IMAGE} ${IMAGE_NAME}:${env.BRANCH_NAME}-latest"
                    }
                }
            }
            
            stage('Image Security Scan') {
                when {
                    expression { config.enableImageScan != false }
                }
                steps {
                    script {
                        try {
                            // Container vulnerability scanning with Trivy
                            sh """
                                docker run --rm -v /var/run/docker.sock:/var/run/docker.sock \\
                                aquasec/trivy:latest image --format table --no-progress \\
                                --severity HIGH,CRITICAL ${FULL_IMAGE} || true
                            """
                        } catch (Exception e) {
                            echo "Image scan failed: ${e.message}"
                        }
                    }
                }
            }
            
            stage('Push Image') {
                when {
                    anyOf {
                        expression { params.PUSH_IMAGE == true }
                        branch 'develop'
                        branch 'main'
                        branch 'master'
                    }
                }
                steps {
                    script {
                        if (config.registryCredentials) {
                            docker.withRegistry("https://${config.registry ?: 'ghcr.io'}", config.registryCredentials) {
                                sh "docker push ${FULL_IMAGE}"
                                sh "docker push ${IMAGE_NAME}:${env.BRANCH_NAME}-latest"
                            }
                        } else {
                            echo "No registry credentials configured, skipping push"
                        }
                    }
                }
            }
            
            stage('Deploy to Kubernetes') {
                when {
                    anyOf {
                        branch 'develop'
                        branch 'staging'
                        branch 'main'
                        branch 'master'
                    }
                }
                steps {
                    script {
                        def targetNamespace = K8S_NAMESPACE
                        def kubeContext = config.kubeContext ?: 'docker-desktop'
                        
                        // Determine target namespace based on branch
                        if (env.BRANCH_NAME == 'staging') {
                            targetNamespace = 'erp-staging'
                        } else if (env.BRANCH_NAME in ['main', 'master']) {
                            targetNamespace = 'erp-prod'
                        }
                        
                        echo "Deploying ${FULL_IMAGE} to namespace: ${targetNamespace}"
                        
                        // Apply Kustomize overlay for the environment
                        def overlay = env.BRANCH_NAME == 'main' ? 'prod' : 
                                     env.BRANCH_NAME == 'staging' ? 'staging' : 'dev'
                        
                        sh """
                            kubectl config use-context ${kubeContext}
                            kubectl apply -k k8s/overlays/${overlay}
                        """
                        
                        // Update deployment image
                        sh """
                            kubectl -n ${targetNamespace} set image deployment/${DEPLOYMENT_NAME} \\
                                ${CONTAINER_NAME}=${FULL_IMAGE} --record=false
                        """
                        
                        // Ensure proper image pull policy for non-local images
                        if (config.registryCredentials) {
                            sh """
                                kubectl -n ${targetNamespace} patch deployment/${DEPLOYMENT_NAME} \\
                                -p '{"spec":{"template":{"spec":{"containers":[{"name":"${CONTAINER_NAME}","imagePullPolicy":"Always"}]}}}}'
                            """
                        }
                        
                        // Wait for rollout to complete
                        sh """
                            kubectl -n ${targetNamespace} rollout status deployment/${DEPLOYMENT_NAME} --timeout=300s
                        """
                    }
                }
            }
            
            stage('Health Check') {
                when {
                    anyOf {
                        branch 'develop'
                        branch 'staging'
                        branch 'main'
                    }
                }
                steps {
                    script {
                        def healthUrl = config.healthUrl
                        if (healthUrl) {
                            retry(3) {
                                sleep(10)
                                sh """
                                    curl -f ${healthUrl} || exit 1
                                """
                            }
                        } else {
                            echo "No health check URL configured"
                        }
                    }
                }
            }
        }
        
        post {
            success {
                echo """
                ✅ Successfully deployed ${SERVICE_NAME}
                📦 Image: ${FULL_IMAGE}
                🎯 Environment: ${env.BRANCH_NAME}
                🔗 Build: ${env.BUILD_URL}
                """
            }
            
            failure {
                script {
                    echo "❌ Pipeline failed for ${SERVICE_NAME}"
                    
                    // Show recent K8s events for debugging
                    try {
                        sh """
                            kubectl -n ${K8S_NAMESPACE} get events --sort-by=.lastTimestamp | tail -n 20 || true
                        """
                    } catch (Exception e) {
                        echo "Could not fetch K8s events: ${e.message}"
                    }
                }
            }
            
            always {
                // Cleanup local images to save space
                sh """
                    docker image prune -f --filter "label=stage=intermediate" || true
                    docker rmi ${FULL_IMAGE} || true
                """
                
                // Archive artifacts if they exist
                script {
                    if (fileExists('test-results.xml')) {
                        archiveArtifacts artifacts: 'test-results.xml', allowEmptyArchive: true
                    }
                }
            }
        }
    }
}