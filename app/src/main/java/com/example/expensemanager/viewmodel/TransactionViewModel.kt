package com.example.expensemanager.viewmodel

import androidx.lifecycle.ViewModel
import com.example.expensemanager.model.Transaction
import com.example.expensemanager.repository.TransactionRepository
import java.time.LocalDate

class TransactionViewModel : ViewModel() {

    private val repository = TransactionRepository.getInstance()

    fun addTransaction(
        title: String,
        description: String,
        amount: Double,
        isIncome: Boolean,
        date: LocalDate
    ) {
        repository.addTransaction(title, description, amount, isIncome, date)
    }

    fun getAllTransactions(): List<Transaction> =
        repository.getAll()

    fun deleteTransaction(id: Int) {
        repository.delete(id)
    }

    fun updateTransaction(transaction: Transaction) {
        repository.update(transaction)
    }

    fun filter(month: Int, year: Int): List<Transaction> {
        return repository.filterByMonthYear(month, year)
    }
}
