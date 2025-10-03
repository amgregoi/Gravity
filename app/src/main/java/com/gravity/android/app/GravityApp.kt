package com.gravity.android.app

import android.app.Application

class GravityApp : Application() {
    override fun onCreate() {
        super.onCreate()

//        if (BuildConfig.DEBUG) {
//            Timber.plant(Timber.DebugTree())
//            initTimberAllegionLogging()
//        }

//        startKoin {
//            if (BuildConfig.DEBUG) {
//                androidLogger()
//            }
//            androidContext(this@MaderaApp)
//            modules(residentAppModule)
//        }
    }
}