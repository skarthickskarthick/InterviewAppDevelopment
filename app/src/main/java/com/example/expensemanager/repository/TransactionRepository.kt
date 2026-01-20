package com.example.expensemanager.repository

import com.example.expensemanager.model.Transaction
import java.time.LocalDate

class TransactionRepository {

    companion object {
        private val instance = TransactionRepository()
        fun getInstance(): TransactionRepository = instance
    }

    private val transactions = mutableListOf<Transaction>()
    private var idCounter = 1

    fun addTransaction(
        title: String,
        description: String,
        amount: Double,
        isIncome: Boolean,
        date: LocalDate
    ) {
        transactions.add(
            Transaction(idCounter++, title, description, amount, isIncome, date)
        )
    }

    fun getAll(): List<Transaction> = transactions

    fun delete(id: Int) {
        transactions.removeIf { it.id == id }
    }

    fun update(transaction: Transaction) {
        val index = transactions.indexOfFirst { it.id == transaction.id }
        if (index != -1) {
            transactions[index] = transaction
        }
    }

    fun filterByMonthYear(month: Int, year: Int): List<Transaction> {
        return transactions.filter {
            it.date.monthValue == month && it.date.year == year
        }
    }
}

