
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
    DB_URL = 'jdbc:postgresql://localhost:5432/gridcharge'
    DB_USERNAME = 'gridcharge_user'
    JAVA_TOOL_OPTIONS = '-Duser.timezone=Asia/Kolkata'
}

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/Jeevashree-B/GridCharge.git'
            }
        }

        stage('Frontend - Lint and Build') {
            steps {
                dir('frontend') {
                    bat 'npm ci'
                    bat 'npm run lint'
                    bat 'npm run build'
                }
            }
        }

        stage('Backend - Test and Package') {
            steps {
                withCredentials([string(
                    credentialsId: 'gridcharge-db-password',
                    variable: 'DB_PASSWORD'
                )]) {
                    // Temporary database credential diagnostics
                    bat 'if defined DB_PASSWORD (echo DB_PASSWORD is SET) else (echo DB_PASSWORD is NOT SET)'
                    bat 'echo DB_URL=%DB_URL%'

                    dir('backend') {
                        bat 'mvnw.cmd test'
                        bat 'mvnw.cmd package -DskipTests'
                    }
                }
            }
        }

                stage('Docker Connectivity Test') {
            steps {
                bat 'where docker'
                bat 'docker --version'
                bat 'docker info'
            }
        }

        stage('Security Scan - Trivy') {
            steps {
                bat 'if not exist ".m2-cache" mkdir ".m2-cache"'
                bat 'xcopy /E /I /Y "C:\\Windows\\System32\\config\\systemprofile\\.m2\\repository" ".m2-cache\\repository"'
                bat 'docker run --rm -v "%CD%:/project" -v "%CD%\\.m2-cache\\repository:/root/.m2/repository:ro" aquasec/trivy:latest fs --timeout 15m --scanners vuln --severity HIGH,CRITICAL --exit-code 1 --skip-dirs /project/frontend/node_modules --skip-dirs /project/backend/target --skip-dirs /project/.m2-cache /project'
            }
        }

        stage('Docker Build') {
            steps {
                bat 'docker build -t gridcharge-backend:latest ./backend'
                bat 'docker build -t gridcharge-frontend:latest ./frontend'
            }
        }

        stage('Deploy to Docker') {
            steps {
                withCredentials([string(
                    credentialsId: 'gridcharge-db-password',
                    variable: 'POSTGRES_PASSWORD'
                )]) {
                    bat '"C:\\Users\\JEEVASHREE\\.docker\\cli-plugins\\docker-compose.exe" -f docker/docker-compose.yml -f docker/docker-compose.app.yml up -d --no-build'
                }
            }
        }

    }

    post {
        success {
            echo 'GridCharge CI pipeline completed successfully!'
        }

        failure {
            echo 'GridCharge CI pipeline failed. Check the stage logs.'
        }
    }
}
