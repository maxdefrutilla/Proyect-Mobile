package com.example.proyecto_corpaliv

import android.app.Application
import com.example.proyecto_corpaliv.data.local.SessionManager

class CorpalivApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        SessionManager.init(this)
    }
}