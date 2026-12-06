package com.fikri.hafalanquran

import android.app.Application

class HafalanQuranApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
