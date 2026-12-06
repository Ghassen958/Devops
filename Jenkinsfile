
pipeline {
    agent any

    stages {

        stage('1 - Checkout') {
            steps {
                echo 'Recuperation du code GitHub'
                checkout scm
            }
        }

        stage('2 - Build, Tests et JaCoCo') {
            steps {
                dir('backend') {
                    echo 'Nettoyage, compilation et execution des tests'

                    sh 'mvn clean verify'

                    echo 'Verification du rapport JaCoCo'

                    sh '''
                        test -f target/site/jacoco/jacoco.xml
                        echo "Rapport JaCoCo genere avec succes"
                    '''
                }
            }
        }

        stage('3 - SonarQube Analysis') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh '''
                            mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar \
                            -Dsonar.projectKey=devops \
                            -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml
                        '''
                    }
                }
            }
        }

        stage('4 - Docker Build') {
            steps {
                echo 'Construction de l image Docker'
                sh 'docker build -t studentmang-app:latest .'
            }
        }

        stage('5 - Docker Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKERHUB_USER',
                        passwordVariable: 'DOCKERHUB_TOKEN'
                    )
                ]) {
                    sh '''
                        set +x
                        echo "$DOCKERHUB_TOKEN" | docker login -u "$DOCKERHUB_USER" --password-stdin
                        docker tag studentmang-app:latest "$DOCKERHUB_USER/studentmang-app:latest"
                        docker push "$DOCKERHUB_USER/studentmang-app:latest"
                        docker logout
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'BUILD SUCCESS - Image Docker publiee'

            emailext(
                to: 'barbouch4@gmail.com',
                subject: "SUCCESS: ${env.JOB_NAME} - Build #${env.BUILD_NUMBER}",
                mimeType: 'text/html',
                body: """
                    <h2 style="color:green;">BUILD SUCCESS</h2>
                    <p>Bonjour,</p>
                    <p>Le pipeline <b>${env.JOB_NAME}</b> a ete execute avec succes.</p>
                    <ul>
                        <li>Build : #${env.BUILD_NUMBER}</li>
                        <li>Resultat : SUCCESS</li>
                        <li>Projet : appGestionDesProjets</li>
                    </ul>
                    <p>Les tests ont ete executes, le rapport JaCoCo genere,
                    le code analyse et l'image Docker publiee sur Docker Hub.</p>
                    <p><a href="${env.BUILD_URL}">Consulter le build Jenkins</a></p>
                """
            )
        }

        failure {
            echo 'BUILD FAILURE - Verifier les erreurs'

            emailext(
                to: 'barbouch4@gmail.com',
                subject: "FAILURE: ${env.JOB_NAME} - Build #${env.BUILD_NUMBER}",
                mimeType: 'text/html',
                body: """
                    <h2 style="color:red;">BUILD FAILURE</h2>
                    <p>Bonjour,</p>
                    <p>Le pipeline <b>${env.JOB_NAME}</b> a echoue.</p>
                    <ul>
                        <li>Build : #${env.BUILD_NUMBER}</li>
                        <li>Resultat : FAILURE</li>
                        <li>Projet : appGestionDesProjets</li>
                    </ul>
                    <p>Veuillez verifier les erreurs dans la console Jenkins.</p>
                    <p><a href="${env.BUILD_URL}">Consulter le build Jenkins</a></p>
                """
            )
        }
    }
}

