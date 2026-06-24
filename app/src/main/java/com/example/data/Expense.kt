package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Long,
    val title: String,
    val dateString: String,
    val timestamp: Long = System.currentTimeMillis()
)
