package com.example.sgss360

import android.app.Application
import com.example.sgss360.data.AppDatabase
import com.example.sgss360.data.FloatPreferences
import com.example.sgss360.data.FloatRepository

class SgssApplication : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val preferences by lazy { FloatPreferences(this) }
    val repository by lazy { FloatRepository(database.floatRecordDao(), preferences) }
}
