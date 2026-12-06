
pipeline {
    agent any

    stages {

        // ==========================================
        // 1. GITHUB CHECKOUT
        // ==========================================
        stage('1 - Checkout') {
            steps {
                echo 'Recuperation du code GitHub'
                checkout scm
            }
        }

        // ==========================================
        // 2. MAVEN BUILD + TESTS + JACOCO
        // ==========================================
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

        // ==========================================
        // 3. SONARQUBE ANALYSIS
        // ==========================================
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

        // ==========================================
        // 4. DOCKER BUILD
        // ==========================================
        stage('4 - Docker Build') {
            steps {
                echo 'Construction de l image Docker'

                sh 'docker build -t studentmang-app:latest .'
            }
        }

        // ==========================================
        // 5. DOCKER PUSH
        // ==========================================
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

                        echo "$DOCKERHUB_TOKEN" | docker login \
                        -u "$DOCKERHUB_USER" --password-stdin

                        docker tag studentmang-app:latest \
                        "$DOCKERHUB_USER/studentmang-app:latest"

                        docker push "$DOCKERHUB_USER/studentmang-app:latest"

                        docker logout
                    '''
                }
            }
        }
    }

    // ==========================================
    // EMAIL NOTIFICATION
    // ==========================================
    post {

        always {
            script {

                // BUILD STATUS
                def status = currentBuild.currentResult ?: 'UNKNOWN'

                def statusColor = status == 'SUCCESS' ? '#16a34a' :
                                  status == 'FAILURE' ? '#dc2626' : '#d97706'

                def statusBg = status == 'SUCCESS' ? '#dcfce7' :
                               status == 'FAILURE' ? '#fee2e2' : '#fef3c7'

                def statusMessage = status == 'SUCCESS'
                    ? 'All pipeline stages completed successfully.'
                    : status == 'FAILURE'
                        ? 'The pipeline execution encountered an error.'
                        : 'The pipeline finished with warnings or an unstable result.'

                // BUILD INFORMATION
                def branch = env.BRANCH_NAME ?: env.GIT_BRANCH ?: 'N/A'

                def commit = env.GIT_COMMIT ?
                             env.GIT_COMMIT.take(8) : 'N/A'

                def html = """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                </head>

                <body style="margin:0;padding:25px;background:#f1f5f9;
                             font-family:Arial,sans-serif;color:#1e293b;">

                <div style="max-width:680px;margin:auto;background:#ffffff;
                            border-radius:12px;overflow:hidden;
                            border:1px solid #e2e8f0;">

                    <!-- HEADER -->
                    <div style="background:#172554;padding:30px;
                                text-align:center;color:white;">

                        <h1 style="margin:0;font-size:25px;">
                            DEVOPS CI/CD
                        </h1>

                        <p style="color:#bfdbfe;margin:10px 0 0;">
                            Automated Pipeline Execution Report
                        </p>

                    </div>

                    <!-- STATUS -->
                    <div style="padding:25px;">

                        <div style="background:${statusBg};
                                    border-left:5px solid ${statusColor};
                                    padding:18px;border-radius:6px;">

                            <h2 style="color:${statusColor};
                                       margin:0 0 8px;font-size:22px;">
                                ${status}
                            </h2>

                            <p style="margin:0;color:#475569;">
                                ${statusMessage}
                            </p>

                        </div>

                        <!-- BUILD INFORMATION -->
                        <h3 style="margin-top:28px;color:#172554;">
                            Build Information
                        </h3>

                        <table width="100%" cellspacing="0"
                               style="border-collapse:collapse;">

                            <tr>
                                <td style="padding:12px;border-bottom:1px solid #e2e8f0;">
                                    Project
                                </td>
                                <td align="right" style="padding:12px;
                                    border-bottom:1px solid #e2e8f0;">
                                    <b>appGestionDesProjets</b>
                                </td>
                            </tr>

                            <tr>
                                <td style="padding:12px;border-bottom:1px solid #e2e8f0;">
                                    Jenkins Job
                                </td>
                                <td align="right" style="padding:12px;
                                    border-bottom:1px solid #e2e8f0;">
                                    ${env.JOB_NAME}
                                </td>
                            </tr>

                            <tr>
                                <td style="padding:12px;border-bottom:1px solid #e2e8f0;">
                                    Build Number
                                </td>
                                <td align="right" style="padding:12px;
                                    border-bottom:1px solid #e2e8f0;">
                                    #${env.BUILD_NUMBER}
                                </td>
                            </tr>

                            <tr>
                                <td style="padding:12px;border-bottom:1px solid #e2e8f0;">
                                    Branch
                                </td>
                                <td align="right" style="padding:12px;
                                    border-bottom:1px solid #e2e8f0;">
                                    ${branch}
                                </td>
                            </tr>

                            <tr>
                                <td style="padding:12px;border-bottom:1px solid #e2e8f0;">
                                    Commit
                                </td>
                                <td align="right" style="padding:12px;
                                    border-bottom:1px solid #e2e8f0;">
                                    ${commit}
                                </td>
                            </tr>

                            <tr>
                                <td style="padding:12px;">
                                    Duration
                                </td>
                                <td align="right" style="padding:12px;">
                                    <b>${currentBuild.durationString}</b>
                                </td>
                            </tr>

                        </table>

                        <!-- PIPELINE COMPONENTS -->
                        <h3 style="margin-top:30px;color:#172554;">
                            Pipeline Components
                        </h3>

                        <table width="100%" cellspacing="0"
                               style="border-collapse:collapse;">

                            <tr>
                                <td style="padding:13px;border-bottom:1px solid #e2e8f0;">
                                    <b>01. GitHub Checkout</b>
                                    <br>
                                    <span style="color:#64748b;font-size:12px;">
                                        Source code retrieval
                                    </span>
                                </td>
                                <td align="right" style="padding:13px;">
                                    Git
                                </td>
                            </tr>

                            <tr>
                                <td style="padding:13px;border-bottom:1px solid #e2e8f0;">
                                    <b>02. Maven + JaCoCo</b>
                                    <br>
                                    <span style="color:#64748b;font-size:12px;">
                                        Compilation, tests and coverage report
                                    </span>
                                </td>
                                <td align="right" style="padding:13px;">
                                    Maven
                                </td>
                            </tr>

                            <tr>
                                <td style="padding:13px;border-bottom:1px solid #e2e8f0;">
                                    <b>03. SonarQube</b>
                                    <br>
                                    <span style="color:#64748b;font-size:12px;">
                                        Static code analysis
                                    </span>
                                </td>
                                <td align="right" style="padding:13px;">
                                    Analysis
                                </td>
                            </tr>

                            <tr>
                                <td style="padding:13px;border-bottom:1px solid #e2e8f0;">
                                    <b>04. Docker Build</b>
                                    <br>
                                    <span style="color:#64748b;font-size:12px;">
                                        Docker image creation
                                    </span>
                                </td>
                                <td align="right" style="padding:13px;">
                                    Docker
                                </td>
                            </tr>

                            <tr>
                                <td style="padding:13px;">
                                    <b>05. Docker Push</b>
                                    <br>
                                    <span style="color:#64748b;font-size:12px;">
                                        Image publication to Docker Hub
                                    </span>
                                </td>
                                <td align="right" style="padding:13px;">
                                    Docker Hub
                                </td>
                            </tr>

                        </table>

                        <!-- REPORTS -->
                        <h3 style="margin-top:30px;color:#172554;">
                            Generated Reports & Artifacts
                        </h3>

                        <div style="background:#f8fafc;padding:16px;
                                    border-radius:8px;margin-bottom:10px;">

                            <b>JaCoCo</b>

                            <p style="margin:6px 0 0;color:#64748b;font-size:13px;">
                                Test coverage XML report:
                                backend/target/site/jacoco/jacoco.xml
                            </p>

                        </div>

                        <div style="background:#f8fafc;padding:16px;
                                    border-radius:8px;margin-bottom:10px;">

                            <b>SonarQube</b>

                            <p style="margin:6px 0 0;color:#64748b;font-size:13px;">
                                Static code analysis performed.
                                Consult SonarQube dashboard for quality metrics.
                            </p>

                        </div>

                        <div style="background:#f8fafc;padding:16px;
                                    border-radius:8px;">

                            <b>Docker Image</b>

                            <p style="margin:6px 0 0;color:#64748b;font-size:13px;">
                                studentmang-app:latest
                            </p>

                            <p style="margin:5px 0 0;color:#64748b;font-size:13px;">
                                Docker Hub publication is completed only if
                                the overall build succeeds.
                            </p>

                        </div>

                        <!-- JENKINS BUTTON -->
                        <div style="text-align:center;margin-top:30px;">

                            <a href="${env.BUILD_URL}"
                               style="display:inline-block;
                                      background:#2563eb;
                                      color:white;text-decoration:none;
                                      padding:14px 28px;
                                      border-radius:7px;font-weight:bold;">
                                VIEW JENKINS BUILD
                            </a>

                        </div>

                        <p style="text-align:center;margin-top:20px;">

                            <a href="${env.BUILD_URL}console"
                               style="color:#2563eb;font-size:13px;">
                                View Console Logs
                            </a>

                        </p>

                    </div>

                    <!-- FOOTER -->
                    <div style="background:#f8fafc;padding:20px;
                                text-align:center;border-top:1px solid #e2e8f0;">

                        <p style="margin:0;color:#64748b;font-size:12px;">
                            Automatically generated by Jenkins CI/CD Pipeline
                        </p>

                        <p style="margin:8px 0 0;color:#94a3b8;font-size:11px;">
                            Jenkins | Docker | SonarQube | JaCoCo
                        </p>

                    </div>

                </div>
                </body>
                </html>
                """

                // SEND EMAIL
                emailext(
                    to: 'barbouch4@gmail.com',
                    subject: "${status}: ${env.JOB_NAME} - Build #${env.BUILD_NUMBER}",
                    mimeType: 'text/html',
                    body: html,
                    attachLog: status != 'SUCCESS'
                )
            }
        }
    }
}
