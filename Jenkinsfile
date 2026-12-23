// Лабораторная работа №5, вариант 14.
// Jenkins забирает проект из Git и выполняет этапы по Jenkinsfile.

pipeline {
    agent any

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                bat 'mvn compile'
            }
        }

        stage('Static Analysis') {
            steps {
                bat 'mvn checkstyle:check'
            }
        }

        stage('Test') {
            steps {
                bat 'mvn test'
            }
        }

        stage('Package') {
            steps {
                bat 'mvn package -DskipTests'
            }
        }

        stage('Finish') {
            steps {
                bat 'echo [FINISH] Pipeline сервиса аренды недвижимости успешно завершен.'
            }
        }
    }
}
