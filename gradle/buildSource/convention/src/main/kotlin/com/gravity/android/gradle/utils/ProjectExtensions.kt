package com.gravity.android.gradle.utils

import com.android.build.gradle.BaseExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

internal fun Project.android(action: BaseExtension.() -> Unit) =
    extensions.configure<BaseExtension>(action)
