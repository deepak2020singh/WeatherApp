package com.example.koin

import android.app.Application
import com.example.koin.data.di.module
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger() // Optional: for logging
            androidContext(this@MyApplication)
            modules(module)
        }
    }
}
