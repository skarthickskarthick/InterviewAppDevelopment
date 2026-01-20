package com.example.expensemanager.model

import java.time.LocalDate

data class Transaction(
    val id: Int,
    var title: String,
    var description: String,
    var amount: Double,
    var isIncome: Boolean,
    var date: LocalDate
)
