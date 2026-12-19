package com.example.a214534_project1

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,

    val amount: Double,

    val isIncome: Boolean,

    val date: String = "Just now",

    // Firebase Firestore Document ID
    val firestoreId: String? = null
)