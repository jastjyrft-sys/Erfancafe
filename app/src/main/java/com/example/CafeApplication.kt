package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.CafeRepository

class CafeApplication : Application() {
    val database by lazy { Room.databaseBuilder(this, AppDatabase::class.java, "cafe-database").fallbackToDestructiveMigration().build() }
    val repository by lazy { CafeRepository(database.cafeDao()) }
}
