package com.gravity.android.gradle.config

import com.gravity.android.gradle.utils.android
import org.gradle.api.Project

internal fun Project.configureAppVersion() {
    android {
        defaultConfig {
            versionCode = buildVersionCode
            versionName = buildVersionName
        }
    }

    tasks.register("versionCode") {
        println("versionCode=$buildVersionCode")
    }

    tasks.register("versionName") {
        println("versionName=$buildVersionName")
    }
}

private val Project.buildVersionCode: Int
    get() {
        val isCi = providers.environmentVariable("CI").isPresent
        return when {
            !isCi -> provider { properties["version.code"]?.toString() }
            else -> providers.environmentVariable("newVersion")
        }.getOrElse("0").toInt()
    }

private val Project.buildVersionName: String
    get() {
        val isCi = providers.environmentVariable("CI").isPresent
        return when {
            !isCi -> provider { properties["version.name"]?.toString() }
            else -> providers.environmentVariable("newVersionName")
        }.getOrElse("")
    }
