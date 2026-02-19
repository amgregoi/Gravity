@Library("quext-shared-library") _

// Function to derive name rule from branch name
def deriveNameRule(String branchName) {
    if (branchName.startsWith('release/')) {
        // Extract version from release branch (e.g., release/3.5.0 -> RELEASE-3.5.0)
        def version = branchName.replace('release/', '')
        return "RELEASE-${version}"
    } else if (branchName == 'develop') {
        return 'DEVELOP'
    } else if (branchName == 'production') {
        return 'PRODUCTION'
    } else if (branchName.matches(/.*[A-Z]+-\d+.*/)) {
        // Extract ticket ID (e.g., feature/QMBL-1234-description -> QMBL-1234)
        def matcher = branchName =~ /([A-Z]+-\d+)/
        if (matcher.find()) {
            return matcher.group(1)
        }
    }
    return null
}

// Function to generate artifact name following the new naming convention
def generateArtifactName(String project, String buildType, String nameRule, String buildVersion, String extension = 'apk') {
    if (nameRule) {
        return "${project}-${buildType}-${nameRule}_v${buildVersion}.${extension}"
    } else {
        return "${project}-${buildType}_v${buildVersion}.${extension}"
    }
}

// Configuration (previously passed as quextConfig)
def bump2versionImage = "273056594042.dkr.ecr.us-east-1.amazonaws.com/infra/bump2version:1.0.0"
Map imagePaths = [repo: "273056594042.dkr.ecr.us-east-1.amazonaws.com/iot/mobile/android", dockerfilePath: "Dockerfiles"]
List firebaseResidentTesterGroup = ['internal']
List firebaseServiceTesterGroup = ['internal']

quextGithubCreds = [$class: 'UsernamePasswordMultiBinding', credentialsId: 'quext-github', usernameVariable: 'USERNAME', passwordVariable: 'PASSWORD']
List residentAppDeployEnvs = ['none, develop-debug, develop-release, production']
List serviceAppDeployEnvs = ['none, develop-debug, develop-release, production']
Map  residentAppDeployEnvsMap = [
    "none": "none",
    "Build Debug": "develop-debug",
    "Publish release to Firebase": "develop-release",
    "Publish release to Google Play": "production",
]

Map serviceAppDeployEnvsMap = [
    "none": "none",
    "Build Debug": "develop-debug",
    "Publish release to Firebase": "develop-release",
    "Publish release to Google Play": "production",
]

String VERSION = ''
String gitTag = ''
def versionImage = docker.image("$bump2versionImage")
properties([
    parameters([
        [
         $class: 'ChoiceParameter',
         name: 'Deploy: Resident-app',
         choiceType: 'PT_RADIO',
         filterable: false,
         description: 'Deploy a new version of the resident app to Firebase. The production type will be deployed to Google Play Market (internal) as well.',
         script: [
             $class: 'GroovyScript',
             fallbackScript: [
                     classpath: [],
                     sandbox: false,
                     script: """
                        return ["empty"]
                     """
             ],
             script: [
                     classpath: [],
                     sandbox: false,
                     script: """
                        return ['none:selected',${residentAppDeployEnvsMap.keySet().toList().collect { "'$it'" }.join(', ')}]
                    """
             ]
         ]
        ],
        choice(
            name: 'Firebase resident group',
            choices: firebaseResidentTesterGroup,
            description: [
                'Firebase tester group to access resident app',
            ].join('\n')
        ),
        [
        $class: 'ChoiceParameter',
        name: 'Deploy: Service-app',
        choiceType: 'PT_RADIO',
        filterable: false,
        description: 'Deploy a new version of the service app to Firebase. The production type will be deployed to Google Play Market (internal) as well.',
        script: [
            $class: 'GroovyScript',
            fallbackScript: [
                    classpath: [],
                    sandbox: false,
                    script: """
                    return ["empty"]
                 """
            ],
            script: [
                    classpath: [],
                    sandbox: false,
                    script: """
                    return ['none:selected',${serviceAppDeployEnvsMap.keySet().toList().collect { "'$it'" }.join(', ')}]
                """
            ]
        ]
        ],
        choice(
            name: 'Firebase service group',
            choices: firebaseServiceTesterGroup,
            description: [
                    'Firebase tester group to access service app',
            ].join('\n')
        ),
/*
        string(
                name: 'CHANGE_TICKET',
                defaultValue: 'ITHELP-XXXX',
                description: 'Jira Change ticket number. You can create one at requext.onequext.com'
        ),
        */
    ]),
    [$class: 'BuildDiscarderProperty', strategy: [$class: 'LogRotator', artifactDaysToKeepStr: '', artifactNumToKeepStr: '', daysToKeepStr: '', numToKeepStr: '100']]
])
def residentDeploySelectedOption = params."Deploy: Resident-app"
def serviceDeploySelectedOption = params."Deploy: Service-app"
pipeline {
    agent {
       label "jenkins-worker-shared-eks"
    }
    options {
        buildDiscarder(logRotator(numToKeepStr: '25'))
        timeout(time: 40, unit: 'MINUTES')
        ansiColor('xterm')
        timestamps()
    }
    environment {
        ALLEGION_SDK_TOKEN = credentials('ANDROID_ALLEGION_SDK_TOKEN')
        ANDROID_QUEXT_KEYSTORE_OLD_SIGNING_KEYSTORE_PASSWORD = credentials('ANDROID_QUEXT_KEYSTORE_OLD_SIGNING_KEYSTORE_PASSWORD')
        ANDROID_QUEXT_KEYSTORE_OLD_SIGNING_KEY_ALIAS = credentials('ANDROID_QUEXT_KEYSTORE_OLD_SIGNING_KEY_ALIAS')
        ANDROID_QUEXT_KEYSTORE_OLD_SIGNING_KEY_PASSWORD = credentials('ANDROID_QUEXT_KEYSTORE_OLD_SIGNING_KEY_PASSWORD')
        ANDROID_QUEXT_KEYSTORE_SIGNING_KEYSTORE_PASSWORD = credentials('ANDROID_QUEXT_KEYSTORE_SIGNING_KEYSTORE_PASSWORD')
        ANDROID_QUEXT_KEYSTORE_SIGNING_KEY_ALIAS = credentials('ANDROID_QUEXT_KEYSTORE_SIGNING_KEY_ALIAS')
        ANDROID_QUEXT_KEYSTORE_SIGNING_KEY_PASSWORD = credentials('ANDROID_QUEXT_KEYSTORE_SIGNING_KEY_PASSWORD')
        ORG_GRADLE_JVMARGS = "-Xmx8g"
        FIREBASE_RESIDENT_GROUP_NAME = "${params."Firebase resident group"}"
        RESIDENT_DEPLOY_ENV = "${residentAppDeployEnvsMap.get(residentDeploySelectedOption)}"
        SERVICE_DEPLOY_ENV = "${serviceAppDeployEnvsMap.get(serviceDeploySelectedOption)}"
        FIREBASE_SERVICE_GROUP_NAME = "${params."Firebase service group"}"
    }
    stages {
/*
            stage("Check approval") {
                when {
                        expression { env.SERVICE_DEPLOY_ENV == 'production' || env.RESIDENT_DEPLOY_ENV == 'production' }
                    }
                steps {
                   script {
                     def changeStatus = change_ticket_status(params.CHANGE_TICKET)

                     echo "Change Ticket: ${params.CHANGE_TICKET}"
                     echo "Status: ${changeStatus.status}"
                     echo "Approval State: ${changeStatus.approvalState}"

                     if (changeStatus.approvalState != 'APPROVED') {
                         error("""
                         Deployment blocked: Change ticket ${params.CHANGE_TICKET} is not approved.
                         Current status: ${changeStatus.status}
                         Approval state: ${changeStatus.approvalState}

                         Please ensure your change ticket goes through CAB approval before proceeding.
                         """)
                     }
                     echo "✅ Change ticket ${params.CHANGE_TICKET} is approved. Proceeding with deployment."
               }
            }
        }
        */
        stage('Run CI?') {
            steps {
                script {
                    if (sh(script: "git log -1 --pretty=%B | grep -F -ie '[skip ci]' -e '[ci skip]'", returnStatus: true) == 0) {
                        currentBuild.result = 'NOT_BUILT'
                        buildName "#${BUILD_NUMBER} Skipped"
                        error 'Aborting because commit message contains [skip ci]'
                    }
                }
            }
        }
        stage('Checkout SCM') {
            steps {
                cleanWs()
                checkout scm
                 withCredentials([usernamePassword(
                    credentialsId: 'quext-github',
                    usernameVariable: 'GIT_USER',
                    passwordVariable: 'GIT_TOKEN'
                )]) {
                    script {
                        sh '''
                            if git submodule status > /dev/null 2>&1; then
                                echo "Submodules found. Updating URLs with credentials..."
                                git submodule | awk '{print $2}' | while read name; do
                                url=$(git config -f .gitmodules submodule."$name".url)
                                    if echo "$url" | grep -q '^git@github.com:'; then
                                        echo "Setting submodule '$name' URL..."
                                        repo_path=${url#git@github.com:}
                                        secure_url="https://${GIT_USER}:${GIT_TOKEN}@github.com/${repo_path}"
                                        echo "Replacing SSH URL with: $secure_url"
                                        git submodule set-url "$name" "$secure_url"
                                    fi
                                done
                                git submodule sync
                                git submodule update --init --recursive
                            else
                                echo "No submodules to update."
                            fi
                        '''
                    }
                }
            }
        }
        stage('Initialization') {
            steps {
                script {
                    sh 'aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin 273056594042.dkr.ecr.us-east-1.amazonaws.com'
                    buildName "#Without build"
                    env.residentNewVersion=sh(returnStdout: true, script: "echo ${BUILD_NUMBER}").trim()
                    env.serviceNewVersion=sh(returnStdout: true, script: "echo ${BUILD_NUMBER}").trim()
                    env.androidImageVersion = sh(returnStdout: true, script: """aws ssm get-parameter --region us-east-1 --name "/version/android/dockerbuild" --query "Parameter.Value" --output text""").trim()
                    env.RESIDENT_VERSION_NAME = sh(returnStdout: true, script: """aws ssm get-parameter --region us-east-1 --name "/version/android/resident/main" --query "Parameter.Value" --output text""").trim()
                    env.SERVICE_VERSION_NAME = sh(returnStdout: true, script: """aws ssm get-parameter --region us-east-1 --name "/version/android/service/main" --query "Parameter.Value" --output text""").trim()
                    env.RELEASE_NOTES=sh(returnStdout: true, script: "echo ${BRANCH_NAME}").trim()

                    // Derive name rule from branch name for artifact naming
                    env.NAME_RULE = deriveNameRule(env.BRANCH_NAME)
                }
            }
        }
        stage ('Build and publish a new docker image') {
            when {
              changeset "Dockerfiles/Dockerfile"
            }
                script {
                    env.androidImageVersion = sh(returnStdout: true, script: """aws ssm get-parameter --region us-east-1 --name "/version/android/dockerbuild" --query "Parameter.Value" --output text""").trim()
                    echo "${androidImageVersion}"
                    env.androidImageVersion=androidImageVersion.toInteger()+1
                    sh '''
                    aws ssm put-parameter \
                        --region us-east-1 \
                        --name "/version/android/dockerbuild" \
                        --type "String" \
                        --value "${androidImageVersion}" \
                        --overwrite
                    aws ssm add-tags-to-resource --resource-type Parameter --resource-id "/version/android/dockerbuild" \
                        --tags Key=Product,Value=IOT Key=Team,Value=IOT Key=Cost_Center,Value=1600
                    '''
                }
                docker_build_and_publish_android(androidImageVersion, imagePaths)
            }
        }
        stage("Build: Resident-app") {
            when {
                anyOf {
                    allOf {
                        anyOf {
                            changeset "app/**"
                            changeset "common-components/**"
                        }
                        not {
                            branch "master"
                        }
                    }
                    expression { env.RESIDENT_DEPLOY_ENV != 'none' }
                }
            }
            steps {
                script {
                    sh "echo ${params."Deploy: Resident-app"}"
                    if (fileExists('versions/resident_app')) {
                        env.RESIDENT_VERSION_NAME = sh(returnStdout: true, script: """cat versions/resident_app""").trim()
                    }
                    env.residentBuildVersion=sh(returnStdout: true, script: """aws ssm get-parameter --region us-east-1 --name "/version/android/resident/build" --query "Parameter.Value" --output text""").trim()
                    env.residentNewVersion=residentBuildVersion.toInteger()+1
                    sh '''
                    aws ssm put-parameter \
                        --region us-east-1 \
                        --name "/version/android/resident/build" \
                        --type "String" \
                        --value "${residentNewVersion}" \
                        --overwrite
                    aws ssm add-tags-to-resource --resource-type Parameter --resource-id "/version/android/resident/build" \
                        --tags Key=Product,Value=IOT Key=Team,Value=IOT Key=Cost_Center,Value=1600
                    '''
                    withCredentials([file(credentialsId: 'ANDROID_QUEXT_KEYSTORE_TO_SIGN', variable: 'quext_release_keystore_new')]) {
                        sh "cp \$quext_release_keystore_new quext_release_keystore.jks"
                    }
                    buildImage = "${imagePaths.repo}:${androidImageVersion}"
                    if (env.RESIDENT_DEPLOY_ENV == 'none') {
                        sh "echo Build: Resident app release"
                        buildName "#Resident-release-${residentNewVersion}"
                        docker.image("${buildImage}").inside('-u 1000:1000') {
                            sh "./gradlew signingReport"
                            sh "./gradlew clean :app:assembleRelease --stacktrace"
                        }
                        def artifactName = generateArtifactName('resident', 'release', env.NAME_RULE, residentNewVersion)
                        sh "cp app/build/outputs/apk/release/app-release.apk ${artifactName}"
                        archiveArtifacts artifacts: "${artifactName}"
                    } else if (env.RESIDENT_DEPLOY_ENV == 'develop-debug') {
                        sh "echo Build: Resident app debug"
                        buildName "#Resident-debug-${residentNewVersion}"
                        docker.image("${buildImage}").inside('-u 1000:1000') {
                            sh "./gradlew signingReport"
                            sh "./gradlew clean  :app:assembleDebug --stacktrace"
                        }
                        def artifactName = generateArtifactName('resident', 'debug', env.NAME_RULE, residentNewVersion)
                        sh "cp app/build/outputs/apk/debug/app-debug.apk ${artifactName}"
                        archiveArtifacts artifacts: "${artifactName}"
                        stash includes: 'app/build/outputs/apk/debug/app-debug.apk', name: 'androidResidentApk'
                    } else if (env.RESIDENT_DEPLOY_ENV == 'develop-release') {
                        sh "echo Build: Resident app release"
                        buildName "#Resident-release-${residentNewVersion}"
                        docker.image("${buildImage}").inside('-u 1000:1000') {
                            sh "./gradlew signingReport"
                            sh "./gradlew clean :app:assembleRelease --stacktrace"
                        }
                        def artifactName = generateArtifactName('resident', 'release', env.NAME_RULE, residentNewVersion)
                        sh "cp app/build/outputs/apk/release/app-release.apk ${artifactName}"
                        archiveArtifacts artifacts: "${artifactName}"
                        stash includes: 'app/build/outputs/apk/release/app-release.apk', name: 'androidResidentApk'
                    } else if (env.RESIDENT_DEPLOY_ENV == 'production') {
                        sh "echo Build: Resident app release bundle"
                        buildName "#Resident-release-bundle-${residentNewVersion}"
                        docker.image("${buildImage}").inside('-u 1000:1000') {
                            sh """
                                sed -i -e "/=\\"user\\"/d" app/src/main/res/xml/network_security_config.xml
                            """
                            sh "./gradlew signingReport"
                            sh "./gradlew clean  :app:bundleRelease --stacktrace"
                        }
                        stash includes: 'app/build/outputs/bundle/release/app-release.aab', name: 'androidResidentAab'
                    }
                    sh "rm -rf quext_release_keystore.jks"
                }
            }
        }
        stage("Build: Service-app")  {
            when {
                anyOf {
                    allOf {
                        anyOf {
                            changeset "service_app/**"
                            changeset "service_sdk/**"
                            changeset "common-components/**"
                        }
                        not {
                            branch "master"
                        }
                    }
                    expression { env.SERVICE_DEPLOY_ENV != 'none' }
                }
            }
            steps {
                script {
                    sh "echo ${params."Deploy: Service-app"}"
                    if (fileExists('versions/service_app')) {
                        env.SERVICE_VERSION_NAME = sh(returnStdout: true, script: """cat versions/service_app""").trim()
                    }
                    env.serviceBuildVersion=sh(returnStdout: true, script: """aws ssm get-parameter --region us-east-1 --name "/version/android/service/build" --query "Parameter.Value" --output text""").trim()
                    env.serviceNewVersion=serviceBuildVersion.toInteger()+1
                    sh '''
                    aws ssm put-parameter \
                        --region us-east-1 \
                        --name "/version/android/service/build" \
                        --type "String" \
                        --value "${serviceNewVersion}" \
                        --overwrite
                    aws ssm add-tags-to-resource --resource-type Parameter --resource-id "/version/android/service/build" \
                        --tags Key=Product,Value=IOT Key=Team,Value=IOT Key=Cost_Center,Value=1600
                    '''
                    withCredentials([file(credentialsId: 'ANDROID_QUEXT_KEYSTORE_OLD_TO_SIGN', variable: 'quext_release_keystore_old')]) {
                        sh "cp \$quext_release_keystore_old quext_release_keystore.jks"
                    }
                    if (env.SERVICE_DEPLOY_ENV == 'none') {
                        sh "echo Build: Service app release"
                        buildName "#Service-app-release-${serviceNewVersion}"
                        buildImage = "${imagePaths.repo}:${androidImageVersion}"
                        docker.image("${buildImage}").inside('-u 1000:1000') {
                            sh "./gradlew signingReport"
                            sh "./gradlew clean :service_app:assembleRelease --stacktrace"
                        }
                        def artifactName = generateArtifactName('service', 'release', env.NAME_RULE, serviceNewVersion)
                        sh "cp service_app/build/outputs/apk/release/service_app-release.apk ${artifactName}"
                        archiveArtifacts artifacts: "${artifactName}"
                    } else if (env.SERVICE_DEPLOY_ENV == 'develop-debug') {
                        sh "echo Build: Service app debug"
                        buildName "#Service-app-debug-${serviceNewVersion}"
                        buildImage = "${imagePaths.repo}:${androidImageVersion}"
                        docker.image("${buildImage}").inside('-u 1000:1000') {
                            sh "./gradlew signingReport"
                            sh "./gradlew clean :service_app:assembleDebug --stacktrace"
                        }
                        def artifactName = generateArtifactName('service', 'debug', env.NAME_RULE, serviceNewVersion)
                        sh "cp service_app/build/outputs/apk/debug/service_app-debug.apk ${artifactName}"
                        archiveArtifacts artifacts: "${artifactName}"
                        stash includes: 'service_app/build/outputs/apk/debug/service_app-debug.apk', name: 'androidServiceApk'
                    } else if (env.SERVICE_DEPLOY_ENV == 'develop-release') {
                        sh "echo Build: Service app release"
                        buildName "#Service-app-release-${serviceNewVersion}"
                        buildImage = "${imagePaths.repo}:${androidImageVersion}"
                        docker.image("${buildImage}").inside('-u 1000:1000') {
                            sh "./gradlew signingReport"
                            sh "./gradlew clean :service_app:assembleRelease --stacktrace"
                        }
                        def artifactName = generateArtifactName('service', 'release', env.NAME_RULE, serviceNewVersion)
                        sh "cp service_app/build/outputs/apk/release/service_app-release.apk ${artifactName}"
                        archiveArtifacts artifacts: "${artifactName}"
                        stash includes: 'service_app/build/outputs/apk/release/service_app-release.apk', name: 'androidServiceApk'
                    }
                    else if (env.SERVICE_DEPLOY_ENV == 'production') {
                        sh "echo Build: Service app release bundle"
                        buildName "#Service-app-release-bundle-${residentNewVersion}"
                        buildImage = "${imagePaths.repo}:${androidImageVersion}"
                        docker.image("${buildImage}").inside('-u 1000:1000') {
                            sh """
                                sed -i -e "/=\\"user\\"/d" service_app/src/main/res/xml/network_security_config.xml
                            """
                            sh "./gradlew signingReport"
                            sh "./gradlew clean :service_app:bundleRelease --stacktrace"
                        }
                        stash includes: 'service_app/build/outputs/bundle/release/service_app-release.aab', name: 'androidServiceAab'
                    }
                    sh "rm -rf quext_release_keystore.jks"
                    sh "rm -rf quext_debug_keystore.jks"
                }
            }
        }
        stage("Deploy:Firebase: Resident-app") {
            when {
                not {
                    branch "master"
                }
                expression { env.RESIDENT_DEPLOY_ENV != 'none' }
                expression { env.RESIDENT_DEPLOY_ENV != 'develop-debug' }
                expression { env.RESIDENT_DEPLOY_ENV != 'production' }
            }
            steps {
                withCredentials([file(credentialsId: 'ANDROID_QUEXT_FIREBASE_RESIDENT', variable: 'GOOGLE_APPLICATION_CREDENTIALS')]) {
                    script {
                        if ((env.RESIDENT_DEPLOY_ENV == 'develop-release') || (env.RESIDENT_DEPLOY_ENV == 'none')) {
                            unstash 'androidResidentApk'
                            docker.image("${buildImage}").inside('-u 1000:1000') {
                                sh "./gradlew signingReport"
                                sh "./gradlew :app:appDistributionUploadRelease --stacktrace"
                            }
                        } else if (env.RESIDENT_DEPLOY_ENV == 'production') {
                            unstash 'androidResidentAab'
                            docker.image("${buildImage}").inside('-u 1000:1000') {
                                sh "./gradlew signingReport"
                                sh "./gradlew :app:appDistributionUploadRelease --artifactType=AAB --stacktrace"
                            }
                        }
                    }
                }
            }
        }
        stage("Deploy:Firebase: Service-app")  {
            when {
                not {
                    branch "master"
                }
                expression { env.SERVICE_DEPLOY_ENV != 'none' }
                expression { env.SERVICE_DEPLOY_ENV != 'develop-debug' }
                expression { env.SERVICE_DEPLOY_ENV != 'production' }
            }
            steps {
                withCredentials([file(credentialsId: 'ANDROID_QUEXT_FIREBASE_SERVICE', variable: 'GOOGLE_APPLICATION_CREDENTIALS')]) {
                    script {
                        if (env.SERVICE_DEPLOY_ENV == 'develop-release') {
                            unstash 'androidServiceApk'
                            docker.image("${buildImage}").inside('-u 1000:1000') {
                                sh "./gradlew signingReport"
                                sh "./gradlew :service_app:appDistributionUploadRelease --stacktrace"
                            }
                        } else if (env.SERVICE_DEPLOY_ENV == 'production') {
                            unstash 'androidServiceAab'
                            docker.image("${buildImage}").inside('-u 1000:1000') {
                                sh "./gradlew signingReport"
                                sh "./gradlew :service_app:appDistributionUploadRelease --artifactType=AAB --stacktrace"
                            }
                        }
                    }
                }
            }
        }
        stage("Deploy:Google-Play-Market: Resident-app") {
            when {
                not {
                    branch "master"
                }
                expression { env.RESIDENT_DEPLOY_ENV == 'production' }
            }
            steps {
                script {
                    unstash 'androidResidentAab'
                    androidApkUpload googleCredentialsId: 'ANDROID_JENKINS_PLUGIN_GOOGLE_PLAY_API_KEY', apkFilesPattern: 'app/build/outputs/bundle/release/app-release.aab', trackName: 'internal', rolloutPercentage: '100%'
                }
            }
        }
        stage("Deploy:Google-Play-Market: Service-app") {
            when {
                not {
                    branch "master"
                }
                expression { env.SERVICE_DEPLOY_ENV == 'production' }
            }
            steps {
                script {
                    unstash 'androidServiceAab'
                    androidApkUpload googleCredentialsId: 'ANDROID_JENKINS_PLUGIN_GOOGLE_PLAY_API_KEY', apkFilesPattern: 'service_app/build/outputs/bundle/release/service_app-release.aab', trackName: 'internal', rolloutPercentage: '100%'
                }
            }
        }
        stage("Tagging from master")  {
            when { branch "master" }
            steps {
                script {
                    env.TagServiceName = input message: 'Please choose the service',
                                                parameters: [choice(name: 'ServiceName',
                                                                choices: ['resident','service'],
                                                                description: ['Firebase tester group to access service app',].join('\n')
                                                            )]
                    sh "echo ${TagServiceName}"
                    if ("${params.ServiceName}" == 'resident') {
                        env.RESIDENT_VERSION_NAME = sh(returnStdout: true, script: """cat versions/resident_app""").trim()
                    }
                    else
                    {
                        env.SERVICE_VERSION_NAME = sh(returnStdout: true, script: """cat versions/service_app""").trim()
                    }
                    withCredentials([quextGithubCreds]) {
                        git_tag(
                            serviceName: "${TagServiceName}",
                            version: "${SERVICE_VERSION_NAME}",
                            username: URLEncoder.encode("$USERNAME", 'UTF-8'),
                            password: URLEncoder.encode("$PASSWORD", 'UTF-8'),
                            repo: "github.com/Asmartment/quext-iot-android.git",
                        )
                    }
                }
            }
        }
        stage('Cleanup') {
            steps {
                script {
                    sh 'docker system prune --all -f'
                }
            }
        }
    }
}
