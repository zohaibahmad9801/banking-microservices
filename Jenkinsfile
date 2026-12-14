pipeline {
    agent any

    environment {
        DOCKERHUB_USER = 'zohaib9801'
        IMAGE_TAG      = "v${BUILD_NUMBER}"
        CHART_VERSION  = "0.1.${BUILD_NUMBER}"
        HELM_CHART_DIR = 'helm/banking-system'
    }

    stages {
        stage('1. Checkout Code') {
            steps {
                checkout scm
            }
        }

        stage('2. Docker Build & Push (6 Services)') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-creds',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_PASS'
                )]) {
                    sh '''
                        echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin

                        for svc in api-gateway account-service transaction-service payment-service fraud-detection-service notification-service; do
                            echo "=== Building $svc:${IMAGE_TAG} ==="
                            docker build -t ${DOCKERHUB_USER}/${svc}:${IMAGE_TAG} ./${svc}
                            echo "=== Pushing $svc:${IMAGE_TAG} ==="
                            docker push ${DOCKERHUB_USER}/${svc}:${IMAGE_TAG}
                        done
                    '''
                }
            }
        }

        stage('3. Helm Lint') {
            steps {
                sh "helm lint ${HELM_CHART_DIR}"
            }
        }

        stage('4. Helm Package') {
            steps {
                sh """
                    # Stamp this build's imageTag into the packaged chart's values.yaml
                    sed -i 's/^imageTag:.*/imageTag: ${IMAGE_TAG}/' ${HELM_CHART_DIR}/values.yaml

                    mkdir -p helm-packages
                    helm package ${HELM_CHART_DIR} \
                        --version ${CHART_VERSION} \
                        --app-version ${IMAGE_TAG} \
                        -d helm-packages
                """
                archiveArtifacts artifacts: 'helm-packages/*.tgz', fingerprint: true
            }
        }

        stage('5. Push Helm Chart to Docker Hub (OCI Repo)') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-creds',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_PASS'
                )]) {
                    sh '''
                        echo "$DOCKER_PASS" | helm registry login registry-1.docker.io -u "$DOCKER_USER" --password-stdin
                        helm push helm-packages/banking-system-${CHART_VERSION}.tgz oci://registry-1.docker.io/${DOCKERHUB_USER}
                    '''
                }
            }
        }

        stage('6. Push Helm Chart to ChartMuseum') {
            steps {
                sh '''
                    curl --fail --data-binary "@helm-packages/banking-system-${CHART_VERSION}.tgz" \
                      http://host.docker.internal:8088/api/charts
                '''
            }
        }
    }

    post {
        always {
            sh 'docker logout || true; helm registry logout registry-1.docker.io || true'
        }
        success {
            echo "Done! Helm chart saved to Docker Hub (oci://registry-1.docker.io/${DOCKERHUB_USER}/banking-system:${CHART_VERSION}) and ChartMuseum (http://localhost:8088)"
        }
        failure {
            echo "Pipeline failed! Check the failed stage logs above."
        }
    }
}