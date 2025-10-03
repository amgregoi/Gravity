package com.gravity.android.gradle.config

import com.gravity.android.gradle.utils.android
import org.gradle.api.Project

internal fun Project.configureAndroid() {
    android {
        compileSdkVersion(36)

        defaultConfig {
            minSdk = 31
            targetSdk = 36

            testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }
}
