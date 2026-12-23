pipeline {
    agent any

    environment {
        DOCKERHUB_USER = 'cyrinebk'
        IMAGE_BACK  = "${DOCKERHUB_USER}/cyrineboukhit-4actuariat-gestionprojets-backend"
        IMAGE_FRONT = "${DOCKERHUB_USER}/cyrineboukhit-4actuariat-gestionprojets-frontend"
        TAG = "${BUILD_NUMBER}"
    }

    options {
        buildDiscarder(logRotator(numToKeepStr: '10'))
        // le checkout est fait dans l'étape 'Checkout' : on évite le checkout automatique en double
        skipDefaultCheckout()
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Tests') {
            steps {
                dir('backend') {
                    // compile, lance les tests (H2) et génère le rapport JaCoCo
                    sh 'mvn -B clean verify'
                }
            }
            post {
                always {
                    junit 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        stage('SonarQube') {
            steps {
                dir('backend') {
                    // 'sonarqube' = nom du serveur déclaré dans Administrer Jenkins > System
                    withSonarQubeEnv('sonarqube') {
                        sh 'mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar'
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                // attend le résultat envoyé par le webhook SonarQube, le pipeline s'arrête si KO
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Archive') {
            steps {
                archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t $IMAGE_BACK:$TAG -t $IMAGE_BACK:latest backend'
                sh 'docker build -t $IMAGE_FRONT:$TAG -t $IMAGE_FRONT:latest frontend'
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub',
                                                  usernameVariable: 'DH_USER',
                                                  passwordVariable: 'DH_PASS')]) {
                    sh 'echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin'
                    sh 'docker push $IMAGE_BACK:$TAG'
                    sh 'docker push $IMAGE_BACK:latest'
                    sh 'docker push $IMAGE_FRONT:$TAG'
                    sh 'docker push $IMAGE_FRONT:latest'
                }
            }
            post {
                always {
                    sh 'docker logout'
                }
            }
        }

        stage('Deploy Kubernetes') {
            steps {
                // kubeconfig de Minikube stocké dans un credential Jenkins (Secret file)
                withCredentials([file(credentialsId: 'kubeconfig', variable: 'KUBECONFIG')]) {
                    // on déploie le tag exact de ce build (et non 'latest') :
                    // chaque version est traçable et on peut revenir en arrière (rollout undo)
                    sh '''
                        for f in k8s/*.yaml; do
                            sed -e "s|-backend:latest|-backend:${TAG}|" \
                                -e "s|-frontend:latest|-frontend:${TAG}|" "$f" | kubectl apply -f -
                        done
                        kubectl -n devops rollout status deployment/backend --timeout=600s
                        kubectl -n devops rollout status deployment/frontend --timeout=120s
                        kubectl -n devops get pods,svc
                    '''
                }
            }
        }
    }

    post {
        success {
            echo "Pipeline OK : version $TAG déployée sur Kubernetes (images $IMAGE_BACK:$TAG et $IMAGE_FRONT:$TAG)"
        }
        failure {
            echo 'Le pipeline a échoué, voir les logs de l etape en rouge'
        }
    }
}
