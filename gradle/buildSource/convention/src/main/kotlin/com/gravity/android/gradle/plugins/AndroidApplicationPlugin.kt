package com.gravity.android.gradle.plugins

import com.gravity.android.gradle.config.configureAndroid
import com.gravity.android.gradle.config.configureAppVersion
import org.gradle.api.Plugin
import org.gradle.api.Project

class AndroidApplicationPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.application")
                apply("org.gradle.android.cache-fix")
            }

            configureAndroid()
            configureAppVersion()
        }
    }
}
