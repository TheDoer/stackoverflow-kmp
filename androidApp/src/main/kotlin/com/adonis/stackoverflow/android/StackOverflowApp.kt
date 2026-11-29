package com.adonis.stackoverflow.android

import android.app.Application
import com.adonis.stackoverflow.di.AppComponent
import com.adonis.stackoverflow.di.createAppComponent

class StackOverflowApp : Application() {
    
    lateinit var appComponent: AppComponent
        private set
    
    override fun onCreate() {
        super.onCreate()
        appComponent = createAppComponent(this)
    }
}

val Application.appComponent: AppComponent
    get() = (this as StackOverflowApp).appComponent
