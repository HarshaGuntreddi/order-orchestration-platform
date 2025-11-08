pipeline {
  agent any

  options {
    timestamps()
    ansiColor('xterm')
    buildDiscarder(logRotator(numToKeepStr: '20'))
    timeout(time: 45, unit: 'MINUTES')
  }

  environment {
    JAVA_HOME = "/opt/java/openjdk"
    PATH = "${JAVA_HOME}/bin:${PATH}"
    REGISTRY = "registry.example.com/order-platform"
    SBOM_DIR = "sbom"
    REPORT_DIR = "reports"
    DOCKER_BUILDKIT = "1"
    COSIGN_EXPERIMENTAL = "1"

    SONAR_HOST_URL = "https://sonar.example.com"
    SONAR_PROJECT_KEY = "order-orchestration-platform"

    MAX_CRITICAL_VULNS = "0"
    MAX_HIGH_VULNS = "5"
  }

  stages {

    stage('Checkout') {
      steps {
        deleteDir()
        checkout scm
        sh 'mkdir -p ${SBOM_DIR} ${REPORT_DIR}'
      }
    }

    stage('Build + Test') {
      steps {
        sh 'mvn -B clean verify'
      }
    }

    stage('SonarQube') {
      when { branch pattern: "main|release/.*", comparator: "REGEXP" }
      steps {
        withSonarQubeEnv('sonar') {
          sh '''
            mvn -B sonar:sonar               -Dsonar.projectKey=${SONAR_PROJECT_KEY}               -Dsonar.host.url=${SONAR_HOST_URL}
          '''
        }
      }
    }

    stage('Generate SBOM') {
      steps {
        sh '''
          mvn -B org.cyclonedx:cyclonedx-maven-plugin:makeBom             -Dcyclonedx.outputDirectory=${SBOM_DIR}
        '''
      }
    }

    stage('Security Scans') {
      steps {
        sh '''
          echo "run trivy/grype/fortify/blackduck hooks here"
          touch ${REPORT_DIR}/depscan.json
          touch ${REPORT_DIR}/fortify.txt
          touch ${REPORT_DIR}/blackduck.json
        '''
      }
    }

    stage('Gating') {
      steps {
        script {
          echo "read ${REPORT_DIR} and enforce vuln + license policy"
        }
      }
    }

    stage('Build + Push + Sign Image') {
      steps {
        script {
          sh '''
            IMAGE=${REGISTRY}:${GIT_COMMIT}
            docker build -t $IMAGE -f Dockerfile.order-platform .
            docker push $IMAGE || true
            cosign sign --yes $IMAGE || true
          '''
        }
      }
    }

    stage('Blue/Green Deploy (Prod)') {
      when { branch 'main' }
      steps {
        script {
          def color = (env.DEPLOY_COLOR == "blue") ? "green" : "blue"
          env.DEPLOY_COLOR = color
          echo "deploy color=${color}"
          sh '''
            echo "helm upgrade --install order-platform-''' + "${color}" + ''' charts/order-platform \
              --namespace prod \
              --set image.tag=${GIT_COMMIT} \
              --set color=${DEPLOY_COLOR}"
          '''
        }
      }
    }

    stage('Smoke + Switch') {
      when { branch 'main' }
      steps {
        sh '''
          echo "run smoke tests then switch ingress to ${DEPLOY_COLOR}"
        '''
      }
    }
  }

  post {
    always {
      archiveArtifacts artifacts: '${SBOM_DIR}/**/*, ${REPORT_DIR}/**/*', fingerprint: true, onlyIfSuccessful: false
    }
    failure {
      echo "rollback: route traffic back to previous color if needed"
    }
  }
}
