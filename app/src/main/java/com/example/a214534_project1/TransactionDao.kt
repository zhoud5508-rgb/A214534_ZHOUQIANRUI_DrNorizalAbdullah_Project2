package com.example.a214534_project1

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface TransactionDao {

    @Insert
    suspend fun insertTransaction(
        transaction: TransactionEntity
    ): Long

    @Update
    suspend fun updateTransaction(
        transaction: TransactionEntity
    )

    @Query("SELECT * FROM transactions ORDER BY id DESC")
    suspend fun getAllTransactions(): List<TransactionEntity>

    @Query(
        "SELECT * FROM transactions WHERE firestoreId = :firestoreId LIMIT 1"
    )
    suspend fun getTransactionByFirestoreId(
        firestoreId: String
    ): TransactionEntity?

    @Query(
        "UPDATE transactions SET firestoreId = :firestoreId WHERE id = :localId"
    )
    suspend fun updateFirestoreId(
        localId: Int,
        firestoreId: String
    )

    // Delete one local transaction
    @Query("DELETE FROM transactions WHERE id = :transactionId")
    suspend fun deleteTransaction(transactionId: Int)

    // Delete all local transactions
    @Query("DELETE FROM transactions")
    suspend fun deleteAllTransactions()
}