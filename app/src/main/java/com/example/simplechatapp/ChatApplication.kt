package com.example.simplechatapp

import android.app.Application
import timber.log.Timber

class ChatApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Plant Timber debug tree in debug builds
        if (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0) {
            Timber.plant(Timber.DebugTree())
        }
    }
}
