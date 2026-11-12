package com.example.myrecipeapp

import android.app.Application
import android.content.Context
import com.google.firebase.FirebaseApp

class RecipeApplication : Application() {

    companion object {
        lateinit var appContext: Context
            private set
    }

    override fun onCreate() {
        super.onCreate()
        appContext = applicationContext
        try {
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
