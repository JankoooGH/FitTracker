package com.example.myapplication

import android.app.Application
import com.example.myapplication.data.local.AppDatabase

class FitTrackerApp : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }
}
