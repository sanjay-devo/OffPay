// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Flowpay (original work); modified 2026 OffPay

package com.offpay.icc.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Transaction store backed by app-private local storage (SharedPreferences
 * holding a JSON array). No database: every write rewrites the list, and a
 * [MutableStateFlow] lets screens observe changes the way they used to with Room.
 */
@Suppress("TooManyFunctions")
class TransactionDao private constructor(private val prefs: SharedPreferences) {

    private val mutex = Mutex()
    private val state = MutableStateFlow(load())

    private fun sorted(): Flow<List<Transaction>> = state.map { list -> list.sortedByDescending { it.timestamp } }

    fun getAllTransactions(): Flow<List<Transaction>> = sorted()

    fun getRecentTransactions(limit: Int = 10): Flow<List<Transaction>> = sorted().map { it.take(limit) }

    fun getRecentConfirmedTransactions(limit: Int = 10): Flow<List<Transaction>> =
        sorted().map { list -> list.filter { it.status != TransactionStatus.PENDING }.take(limit) }

    fun getTransactionsByStatus(status: String): Flow<List<Transaction>> =
        sorted().map { list -> list.filter { it.status == status } }

    fun getTransactionsByBank(bankName: String): Flow<List<Transaction>> =
        sorted().map { list -> list.filter { it.bankName == bankName } }

    /** [query] is matched as a case-insensitive substring; SQL-style % wildcards are stripped. */
    fun searchTransactions(query: String): Flow<List<Transaction>> {
        val q = query.trim('%')
        return sorted().map { list ->
            list.filter {
                (it.recipientName?.contains(q, ignoreCase = true) == true) ||
                    (it.phoneNumber?.contains(q, ignoreCase = true) == true)
            }
        }
    }

    fun getTransactionsByDateRange(startTime: Long, endTime: Long): Flow<List<Transaction>> =
        sorted().map { list -> list.filter { it.timestamp in startTime..endTime } }

    suspend fun getTransactionById(transactionId: String): Transaction? =
        state.value.firstOrNull { it.transactionId == transactionId }

    suspend fun insertTransaction(transaction: Transaction) = insertTransactions(listOf(transaction))

    suspend fun insertTransactions(transactions: List<Transaction>) {
        edit { list ->
            val ids = transactions.map { it.transactionId }.toSet()
            list.filterNot { it.transactionId in ids } + transactions
        }
    }

    suspend fun updateTransaction(transaction: Transaction) {
        edit { list -> list.map { if (it.transactionId == transaction.transactionId) transaction else it } }
    }

    suspend fun deleteTransaction(transaction: Transaction) = deleteTransactionById(transaction.transactionId)

    suspend fun deleteTransactionById(transactionId: String) {
        edit { list -> list.filterNot { it.transactionId == transactionId } }
    }

    suspend fun deleteAllTransactions() {
        edit { emptyList() }
    }

    suspend fun getTransactionCount(): Int = state.value.size

    suspend fun getTotalAmount(): Double? = state.value
        .filter { it.status in setOf("SUCCESS", "SUCCESSFUL", "COMPLETED") }
        .mapNotNull { it.amount.toDoubleOrNull() }
        .takeIf { it.isNotEmpty() }?.sum()

    suspend fun transitionStatus(transactionId: String, expectedStatus: String, newStatus: String): Int {
        var changed = 0
        edit { list ->
            list.map {
                if (it.transactionId == transactionId && it.status == expectedStatus) {
                    changed++
                    it.copy(status = newStatus)
                } else {
                    it
                }
            }
        }
        return changed
    }

    /** Same semantics as the old SQL update: never erases known values, only lands on [expectedStatus] rows. */
    @Suppress("LongParameterList")
    suspend fun confirmTransaction(
        transactionId: String,
        status: String,
        bankRef: String?,
        bankName: String,
        smsExcerpt: String,
        upiId: String?,
        recipientName: String?,
        amount: String,
        verifiedAt: Long,
        expectedStatus: String
    ): Int {
        var changed = 0
        edit { list ->
            list.map {
                if (it.transactionId == transactionId && it.status == expectedStatus) {
                    changed++
                    it.copy(
                        status = status,
                        bankRef = bankRef,
                        bankName = bankName,
                        smsExcerpt = smsExcerpt,
                        upiId = upiId ?: it.upiId,
                        recipientName = recipientName ?: it.recipientName,
                        amount = if (it.amount == "") amount else it.amount,
                        verifiedAt = verifiedAt
                    )
                } else {
                    it
                }
            }
        }
        return changed
    }

    suspend fun deleteStalePending(now: Long): Int {
        var removed = 0
        edit { list ->
            list.filterNot {
                val stale = it.status == TransactionStatus.PENDING && it.deadlineAt != null && it.deadlineAt < now
                if (stale) removed++
                stale
            }
        }
        return removed
    }

    suspend fun deletePending(transactionId: String): Int {
        var removed = 0
        edit { list ->
            list.filterNot {
                val hit = it.transactionId == transactionId && it.status == TransactionStatus.PENDING
                if (hit) removed++
                hit
            }
        }
        return removed
    }

    private suspend fun edit(change: (List<Transaction>) -> List<Transaction>) {
        mutex.withLock {
            val next = change(state.value)
            withContext(Dispatchers.IO) {
                prefs.edit().putString(KEY, encode(next)).commit()
            }
            state.value = next
        }
    }

    private fun load(): List<Transaction> = try {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        val arr = JSONArray(raw)
        (0 until arr.length()).map { decode(arr.getJSONObject(it)) }
    } catch (@Suppress("TooGenericExceptionCaught") e: Exception) {
        emptyList()
    }

    companion object {
        private const val PREFS = "offpay_transactions"
        private const val KEY = "transactions_json"

        @Volatile
        private var INSTANCE: TransactionDao? = null

        fun getInstance(context: Context): TransactionDao = INSTANCE ?: synchronized(this) {
            INSTANCE ?: TransactionDao(
                context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            ).also { INSTANCE = it }
        }

        private fun JSONObject.optStr(key: String): String? = if (isNull(key) || !has(key)) null else getString(key)
        private fun JSONObject.optLongOrNull(key: String): Long? = if (isNull(key) || !has(key)) null else getLong(key)

        internal fun encode(list: List<Transaction>): String = JSONArray().apply {
            list.forEach { t ->
                put(
                    JSONObject().apply {
                        put("transactionId", t.transactionId)
                        put("amount", t.amount)
                        put("status", t.status)
                        put("bankName", t.bankName)
                        put("smsExcerpt", t.smsExcerpt)
                        put("timestamp", t.timestamp)
                        put("upiId", t.upiId ?: JSONObject.NULL)
                        put("transactionType", t.transactionType)
                        put("recipientName", t.recipientName ?: JSONObject.NULL)
                        put("phoneNumber", t.phoneNumber ?: JSONObject.NULL)
                        put("bankRef", t.bankRef ?: JSONObject.NULL)
                        put("deadlineAt", t.deadlineAt ?: JSONObject.NULL)
                        put("source", t.source ?: JSONObject.NULL)
                        put("verifiedAt", t.verifiedAt ?: JSONObject.NULL)
                    }
                )
            }
        }.toString()

        internal fun decode(o: JSONObject) = Transaction(
            transactionId = o.getString("transactionId"),
            amount = o.optString("amount", ""),
            status = o.optString("status", TransactionStatus.PENDING),
            bankName = o.optString("bankName", ""),
            smsExcerpt = o.optString("smsExcerpt", ""),
            timestamp = o.optLong("timestamp", System.currentTimeMillis()),
            upiId = o.optStr("upiId"),
            transactionType = o.optString("transactionType", "DEBIT"),
            recipientName = o.optStr("recipientName"),
            phoneNumber = o.optStr("phoneNumber"),
            bankRef = o.optStr("bankRef"),
            deadlineAt = o.optLongOrNull("deadlineAt"),
            source = o.optStr("source"),
            verifiedAt = o.optLongOrNull("verifiedAt")
        )
    }
}
