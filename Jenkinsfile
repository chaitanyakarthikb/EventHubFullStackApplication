
pipeline {
    agent any

    stages {

        stage('Verify Build Environment') {
            steps {
                echo 'Checking Java and Maven environment...'

                sh '''
                    java -version
                    ./mvnw -version
                '''
            }
        }


        stage('Build and Test') {
            steps {
                echo 'Building EventHub and running tests...'
                sh './mvnw clean verify'
            }
        }
    }
}

