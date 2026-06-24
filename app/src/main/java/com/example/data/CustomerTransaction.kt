package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType {
    DEBT,
    PAYMENT
}

@Entity(tableName = "transactions")
data class CustomerTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerId: Int,
    val amount: Long,
    val dateString: String,
    val timestamp: Long = System.currentTimeMillis(),
    val description: String = "",
    val type: TransactionType
)
