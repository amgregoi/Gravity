package com.gravity.android.app

import android.app.Application
import com.gravity.android.BuildConfig
import com.gravity.android.app.di.gravityAppModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext.startKoin
import timber.log.Timber

class GravityApp : Application() {
    override fun onCreate() {
        super.onCreate()

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        startKoin {
            if (BuildConfig.DEBUG) {
                androidLogger()
            }
            androidContext(this@GravityApp)
            modules(gravityAppModule)
        }
    }
}