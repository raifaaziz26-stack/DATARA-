package com.datara.app

import android.app.Application
import com.datara.app.di.AppContainer

class DataraApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
