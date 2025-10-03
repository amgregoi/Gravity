plugins {
    `kotlin-dsl`
}

dependencies {
    // dependencies that are needed for plugins only

    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "com.gravity.android.application"
            implementationClass = "com.gravity.android.gradle.plugins.AndroidApplicationPlugin"
        }

        register("androidLibrary") {
            id = "com.gravity.android.library"
            implementationClass = "com.gravity.android.gradle.plugins.AndroidLibraryPlugin"
        }
    }
}
