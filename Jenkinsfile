
pipeline {
    agent any

    environment {
        IMAGE_NAME = 'practo-clone-backend'
        CONTAINER_NAME = 'practo-backend'
        HOST_PORT = '8081'

        // Nexus Docker hosted repository
        NEXUS_REGISTRY = 'localhost:18444'
        NEXUS_IMAGE = "${NEXUS_REGISTRY}/${IMAGE_NAME}"

        // Jenkins credential ID
        NEXUS_CREDENTIALS = 'nexus-docker-credentials'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'mvn clean compile'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn test'
            }
            post {
                always {
                    junit allowEmptyResults: true,
                            testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn package -DskipTests'
            }
        }

        stage('Archive') {
            steps {
                archiveArtifacts artifacts: 'target/*.jar',
                        fingerprint: true
            }
        }

        stage('Docker Build') {
            steps {
                sh '''
                    docker build \
                      -t ${NEXUS_IMAGE}:${BUILD_NUMBER} \
                      -t ${NEXUS_IMAGE}:latest .
                '''
            }
        }

        stage('Login to Nexus') {
            steps {
                withCredentials([
                        usernamePassword(
                                credentialsId: "${NEXUS_CREDENTIALS}",
                                usernameVariable: 'NEXUS_USER',
                                passwordVariable: 'NEXUS_PASSWORD'
                        )
                ]) {
                    sh '''
                        set +x
                        echo "$NEXUS_PASSWORD" | docker login ${NEXUS_REGISTRY} \
                            -u "$NEXUS_USER" --password-stdin
                    '''
                }
            }
        }

        stage('Push Image to Nexus') {
            steps {
                sh '''
                    docker push ${NEXUS_IMAGE}:${BUILD_NUMBER}
                    docker push ${NEXUS_IMAGE}:latest
                '''
            }
        }

        stage('Deploy Container') {
            steps {
                sh '''
                    docker rm -f ${CONTAINER_NAME} || true

                    docker pull ${NEXUS_IMAGE}:${BUILD_NUMBER}

                    docker run -d \
                      --name ${CONTAINER_NAME} \
                      --restart unless-stopped \
                      -p ${HOST_PORT}:8080 \
                      ${NEXUS_IMAGE}:${BUILD_NUMBER}
                '''
            }
        }
    }

    post {
        success {
            echo "Deployment successful!"
            echo "Image: ${NEXUS_IMAGE}:${BUILD_NUMBER}"
            echo "Application: http://localhost:${HOST_PORT}"
        }

        failure {
            echo 'Pipeline failed!'
        }

        always {
            sh 'docker logout ${NEXUS_REGISTRY} || true'
        }
    }
}
