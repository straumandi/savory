package com.example.savory

import android.app.Application
import com.example.savory.modules.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class SavoryApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@SavoryApp)
            modules(appModule)
        }
    }
}