package com.example.srs

import android.app.Application
import com.example.srs.di.AppContainer

class SrsApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
