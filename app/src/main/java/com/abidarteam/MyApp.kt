package com.abidarteam

import android.app.Application
import android.content.SharedPreferences
import android.util.Log

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Log.d("MyApp", "oncreate")
        pref = getSharedPreferences("prefs", MODE_PRIVATE)
    }

    companion object {
        lateinit var pref: SharedPreferences
        var noteId = 6
    }
}
