package com.example.a214534_project1

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class Transaction(
    val name: String,
    val amount: Double,
    val isIncome: Boolean,
    val date: String = "Just now",
    val id: Int = 0,
    val firestoreId: String? = null
)

class BookkeepingViewModel(application: Application) :
    AndroidViewModel(application) {

    private val transactionDao =
        AppDatabase.getDatabase(application).transactionDao()

    private val firebaseAuth = FirebaseAuth.getInstance()

    private val firebaseRepository = FirebaseRepository()

    var transactions by mutableStateOf<List<Transaction>>(emptyList())
        private set

    var firebaseTransactions by mutableStateOf<List<Transaction>>(emptyList())
        private set

    var selectedTransaction by mutableStateOf<Transaction?>(null)
        private set

    private val startingIncome = 1500.00

    val totalIncome: Double
        get() = startingIncome +
                transactions
                    .filter { it.isIncome }
                    .sumOf { it.amount }

    val totalExpense: Double
        get() = transactions
            .filter { !it.isIncome }
            .sumOf { it.amount }

    val balance: Double
        get() = totalIncome - totalExpense

    init {
        loadTransactions()
        loadFirebaseTransactions()
    }

    // Firebase anonymous authentication
    private suspend fun ensureFirebaseLogin(): String {
        if (firebaseAuth.currentUser == null) {
            firebaseAuth.signInAnonymously().await()
        }

        return firebaseAuth.currentUser?.uid
            ?: throw IllegalStateException("User ID is unavailable")
    }

    // Load local transactions
    private fun loadTransactions() {
        viewModelScope.launch {
            try {
                val savedTransactions = transactionDao.getAllTransactions()

                if (savedTransactions.isEmpty()) {
                    val sampleTransactions = listOf(
                        TransactionEntity(
                            name = "Food",
                            amount = 15.00,
                            isIncome = false,
                            date = "Today"
                        ),
                        TransactionEntity(
                            name = "Transport",
                            amount = 5.00,
                            isIncome = false,
                            date = "Yesterday"
                        ),
                        TransactionEntity(
                            name = "Allowance",
                            amount = 500.00,
                            isIncome = true,
                            date = "Yesterday"
                        )
                    )

                    sampleTransactions.forEach {
                        transactionDao.insertTransaction(it)
                    }
                }

                refreshTransactions()

            } catch (e: Exception) {
                Log.e("Room", "Loading failed: ${e.message}", e)
            }
        }
    }

    // Refresh local transaction list
    private suspend fun refreshTransactions() {
        val savedTransactions = transactionDao.getAllTransactions()

        transactions = savedTransactions.map { entity ->
            Transaction(
                name = entity.name,
                amount = entity.amount,
                isIncome = entity.isIncome,
                date = entity.date,
                id = entity.id,
                firestoreId = entity.firestoreId
            )
        }
    }

    // Add transaction
    fun addTransaction(
        name: String,
        amount: Double,
        isIncome: Boolean
    ) {
        viewModelScope.launch {
            try {
                val newTransaction = TransactionEntity(
                    name = name,
                    amount = amount,
                    isIncome = isIncome,
                    date = "Just now"
                )

                val localId =
                    transactionDao.insertTransaction(newTransaction)

                refreshTransactions()

                val userId = ensureFirebaseLogin()

                val firestoreId = firebaseRepository.addTransaction(
                    newTransaction,
                    userId
                )

                transactionDao.updateFirestoreId(
                    localId.toInt(),
                    firestoreId
                )

                Log.d(
                    "Firebase",
                    "Transaction uploaded: $firestoreId"
                )

                refreshTransactions()
                loadFirebaseTransactions()

            } catch (e: Exception) {
                Log.e(
                    "Firebase",
                    "Upload failed: ${e.message}",
                    e
                )
            }
        }
    }

    // Load and synchronize Firebase transactions
    fun loadFirebaseTransactions() {
        viewModelScope.launch {
            try {
                val userId = ensureFirebaseLogin()

                val cloudData =
                    firebaseRepository.getAllTransactions(userId)

                cloudData.forEach { cloudTransaction ->

                    val firestoreId = cloudTransaction.firestoreId

                    if (firestoreId != null) {

                        val existing =
                            transactionDao.getTransactionByFirestoreId(
                                firestoreId
                            )

                        if (existing == null) {
                            transactionDao.insertTransaction(
                                cloudTransaction
                            )
                        }
                    }
                }

                refreshTransactions()

                firebaseTransactions = cloudData.map { entity ->
                    Transaction(
                        name = entity.name,
                        amount = entity.amount,
                        isIncome = entity.isIncome,
                        date = entity.date,
                        id = entity.id,
                        firestoreId = entity.firestoreId
                    )
                }

                Log.d(
                    "FirebaseSync",
                    "Loaded ${cloudData.size} cloud transactions"
                )

            } catch (e: Exception) {
                Log.e(
                    "FirebaseSync",
                    "Download failed: ${e.message}",
                    e
                )
            }
        }
    }

    // Delete transaction from Room and Firebase
    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            try {

                // Step 1: Delete cloud record if it exists
                val firestoreId = transaction.firestoreId

                if (firestoreId != null) {

                    ensureFirebaseLogin()

                    firebaseRepository.deleteTransaction(
                        firestoreId
                    )

                    Log.d(
                        "Firebase",
                        "Cloud transaction deleted: $firestoreId"
                    )
                }

                // Step 2: Delete local Room record
                transactionDao.deleteTransaction(transaction.id)

                // Step 3: Clear selected transaction
                selectedTransaction = null

                // Step 4: Refresh local data
                refreshTransactions()

                // Step 5: Refresh cloud data
                loadFirebaseTransactions()

                Log.d(
                    "Transaction",
                    "Transaction deleted successfully"
                )

            } catch (e: Exception) {
                Log.e(
                    "Transaction",
                    "Delete failed: ${e.message}",
                    e
                )
            }
        }
    }

    // Select transaction
    fun selectTransaction(transaction: Transaction) {
        selectedTransaction = transaction
    }
}