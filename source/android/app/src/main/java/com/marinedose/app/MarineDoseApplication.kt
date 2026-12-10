package com.marinedose.app

import android.app.Application
import com.marinedose.app.data.AppContainer

class MarineDoseApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

