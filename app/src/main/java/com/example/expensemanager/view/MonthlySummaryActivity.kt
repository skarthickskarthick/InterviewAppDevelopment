package com.example.expensemanager.view

import TransactionAdapter
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.expensemanager.R
import com.example.expensemanager.viewmodel.TransactionViewModel

class MonthlySummaryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_monthly_summary)

        val month = intent.getIntExtra("month", 1)
        val year = intent.getIntExtra("year", 2024)

        val viewModel = ViewModelProvider(this)[TransactionViewModel::class.java]

        val list = viewModel.filter(month, year)

        val income = list.filter { it.isIncome }.sumOf { it.amount }
        val expense = list.filter { !it.isIncome }.sumOf { it.amount }

        findViewById<TextView>(R.id.tvIncome).text = "₹$income"
        findViewById<TextView>(R.id.tvExpense).text = "₹$expense"
        findViewById<TextView>(R.id.tvSavings).text = "₹${income - expense}"

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = TransactionAdapter(list, {}, {})
    }
}
