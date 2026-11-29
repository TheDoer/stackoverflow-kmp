package com.adonis.stackoverflow.android

import android.app.Application
import com.adonis.stackoverflow.di.initKoin

class StackOverflowApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        initKoin()
    }
}
