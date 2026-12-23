package com.egywarsha.shamaa.admin

import android.app.Application

class AdminApp : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: AdminApp
            private set
    }
}
