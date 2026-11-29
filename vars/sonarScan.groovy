def call(String name,String key ,String version){
        withSonarQubeEnv(credentialsId: 'sonarqube-token',
         installationName: 'sonarqube') {
                script{
                    sh """
                    ${scannerHome}/bin/sonar-scanner \
                    -Dsonar.projectKey=${key} \
                    -Dsonar.projectName="${name}" \
                    -Dsonar.projectVersion=${version} \
                     """   
                        
                }
            }
}