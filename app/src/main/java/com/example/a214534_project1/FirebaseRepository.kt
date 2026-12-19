package com.example.a214534_project1

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseRepository {

    private val db = FirebaseFirestore.getInstance()

    private val transactionsCollection =
        db.collection("transactions")

    // Upload transaction to Firestore
    suspend fun addTransaction(
        transaction: TransactionEntity,
        userId: String
    ): String {

        val transactionData = hashMapOf(
            "name" to transaction.name,
            "amount" to transaction.amount,
            "isIncome" to transaction.isIncome,
            "date" to transaction.date,
            "userId" to userId
        )

        val documentReference = transactionsCollection.document()

        documentReference.set(transactionData).await()

        return documentReference.id
    }

    // Download transactions belonging to a user
    suspend fun getAllTransactions(
        userId: String
    ): List<TransactionEntity> {

        val snapshot = transactionsCollection
            .whereEqualTo("userId", userId)
            .get()
            .await()

        return snapshot.documents.map { document ->

            TransactionEntity(
                name = document.getString("name") ?: "",
                amount = (document.get("amount") as? Number)?.toDouble() ?: 0.0,
                isIncome = document.getBoolean("isIncome") ?: false,
                date = document.getString("date") ?: "Just now",
                firestoreId = document.id
            )
        }
    }

    // Delete transaction from Firestore
    suspend fun deleteTransaction(
        firestoreId: String
    ) {

        transactionsCollection
            .document(firestoreId)
            .delete()
            .await()
    }
}