// SavoryApp.kt
// This file contains the SavoryApp class that extends the Application class. This class is used to initialize Koin (Dependency Injection) in the app.
// Last change: 24.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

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