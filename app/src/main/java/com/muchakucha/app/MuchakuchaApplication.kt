package com.muchakucha.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MuchakuchaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}

