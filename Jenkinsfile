pipeline {
    agent any

    tools {
        jdk 'jdk21'
        maven 'M2_HOME'
    }

    triggers {
        githubPush()
    }

    stages {
        stage('Récupération du projet') {
            steps {
                git branch: 'master',
                    credentialsId: 'github-credentials',
                    url: 'https://github.com/bouallaguiisabri/Dev_Ops.git'
            }
        }

        stage('Génération du livrable') {
            steps {
                dir('backend') {
                    sh 'mvn clean package -DskipTests'
                }
            }
        }
    }

    post {
        success {
            archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
        }
    }
}
