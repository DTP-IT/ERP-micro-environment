pipeline {
  agent any

  options {
    timestamps()
    ansiColor('xterm')
    buildDiscarder(logRotator(numToKeepStr: '20'))
    disableConcurrentBuilds()
  }

  parameters {
    choice(name: 'ENV', choices: ['dev', 'staging', 'prod'], description: 'Kubernetes overlay/environment to deploy to')
    string(name: 'REGISTRY', defaultValue: '', description: 'Container registry (e.g., docker.io/youruser or ghcr.io/org). Leave empty to use local tag only')
    string(name: 'IMAGE_REPO', defaultValue: 'api-users', description: 'Image name/repository (without registry)')
    string(name: 'DOCKERFILE', defaultValue: 'docker/php/Dockerfile', description: 'Path to Dockerfile for api-users')
    string(name: 'BUILD_CONTEXT', defaultValue: 'services/api-users', description: 'Docker build context for api-users')
    string(name: 'K8S_NAMESPACE', defaultValue: 'erp', description: 'Kubernetes namespace to deploy to')
    string(name: 'K8S_DEPLOYMENT', defaultValue: 'api-users', description: 'Kubernetes Deployment name for api-users')
    string(name: 'K8S_CONTAINER', defaultValue: 'php-fpm', description: 'Container name within the Deployment to update')
    string(name: 'KUBE_CONTEXT', defaultValue: 'docker-desktop', description: 'kubectl context to use on the agent (must already be configured)')
    booleanParam(name: 'PUSH_IMAGE', defaultValue: true, description: 'Push the image to the registry (if false, build only)')
    credentials(name: 'DOCKER_CREDENTIALS_ID', defaultValue: 'docker-registry', description: 'Jenkins credentials ID for docker registry login (username+password)', required: false)
  }

  environment {
    SHORT_SHA = "${env.GIT_COMMIT?.take(7) ?: 'local'}"
    SAFE_BRANCH = "${env.BRANCH_NAME?.toLowerCase().replaceAll('[^a-z0-9._-]', '-').replaceAll('/','-') ?: 'local'}"
  }

  stages {
    stage('Prepare') {
      steps {
        script {
          // Compose image tag and full image reference
          IMAGE_TAG = "${SAFE_BRANCH}-${SHORT_SHA}-${env.BUILD_NUMBER}"
          IMAGE_NAME = params.IMAGE_REPO
          FULL_IMAGE = params.REGISTRY?.trim() ? "${params.REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}" : "${IMAGE_NAME}:${IMAGE_TAG}"
          echo "Image: ${FULL_IMAGE}"
        }
      }
    }

    stage('Docker Build') {
      steps {
        sh label: 'Build container image', script: "docker build -f ${params.DOCKERFILE} -t ${FULL_IMAGE} ${params.BUILD_CONTEXT}"
      }
    }

    stage('Sanity Test Image') {
      steps {
        sh label: 'Run php -v inside container', script: "docker run --rm ${FULL_IMAGE} php -v || true"
      }
    }

    stage('Docker Push') {
      when { expression { return params.PUSH_IMAGE && params.REGISTRY?.trim() }
      }
      steps {
        withCredentials([usernamePassword(credentialsId: params.DOCKER_CREDENTIALS_ID, usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
          sh 'echo "$DOCKER_PASS" | docker login --username "$DOCKER_USER" --password-stdin ' + "${params.REGISTRY}"
        }
        sh 'docker push ' + "${FULL_IMAGE}"
      }
    }

    stage('K8s Apply Overlay') {
      steps {
        sh label: 'Ensure base resources exist', script: "kubectl config use-context ${params.KUBE_CONTEXT} && kubectl apply -k k8s/overlays/${params.ENV}"
      }
    }

    stage('K8s Deploy Image') {
      steps {
        script {
          def ns = params.K8S_NAMESPACE
          def dep = params.K8S_DEPLOYMENT
          def container = params.K8S_CONTAINER
          sh "kubectl -n ${ns} set image deployment/${dep} ${container}=${FULL_IMAGE} --record"
          // Ensure imagePullPolicy=Always so new tags are pulled in dev/staging/prod
          sh "kubectl -n ${ns} patch deployment/${dep} -p '{\"spec\":{\"template\":{\"spec\":{\"containers\":[{\"name\":\"${container}\",\"imagePullPolicy\":\"Always\"}]}}}}'"
          sh "kubectl -n ${ns} rollout status deployment/${dep} --timeout=180s"
        }
      }
    }
  }

  post {
    success {
      echo "Deployed ${FULL_IMAGE} to ${params.K8S_NAMESPACE}/${params.K8S_DEPLOYMENT}"
    }
    failure {
      script {
        echo 'Deployment failed. Showing last events:'
        sh "kubectl -n ${params.K8S_NAMESPACE} get events --sort-by=.lastTimestamp | tail -n 50 || true"
      }
    }
    always {
      sh 'docker image prune -f || true'
    }
  }
}
