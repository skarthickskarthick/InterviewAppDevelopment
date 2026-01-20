package com.example.expensemanager.view


import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import java.time.LocalDate
import java.time.format.DateTimeFormatter

import android.widget.*
import androidx.appcompat.app.AlertDialog

import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.expensemanager.R
import com.example.expensemanager.model.Transaction
import com.example.expensemanager.viewmodel.TransactionViewModel
import TransactionAdapter
import android.text.InputType
import androidx.core.graphics.toColorInt

class DashboardActivity : AppCompatActivity() {

    private lateinit var viewModel: TransactionViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvIncome: TextView
    private lateinit var tvExpense: TextView
    private lateinit var tvSavings: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)
//        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
//        setSupportActionBar(toolbar)

        viewModel = ViewModelProvider(this)[TransactionViewModel::class.java]

        tvIncome = findViewById(R.id.tvIncome)
        tvExpense = findViewById(R.id.tvExpense)
        tvSavings = findViewById(R.id.tvSavings)
        recyclerView = findViewById(R.id.recyclerView)

        recyclerView.layoutManager = LinearLayoutManager(this)

        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            showAddDialog()
        }

        findViewById<Button>(R.id.btnFilter).setOnClickListener {
            startActivity(
                android.content.Intent(this, FilterActivity::class.java)
            )
        }

        refreshUI()
    }

    private fun refreshUI() {
        val list = viewModel.getAllTransactions()
            .sortedByDescending { it.date }

        calculateTotals(list)

        recyclerView.adapter = TransactionAdapter(
            list,
            onDelete = {
                viewModel.deleteTransaction(it)
                refreshUI()
            },
            onUpdate = {
                showUpdateDialog(it)
            }
        )
    }

    private fun calculateTotals(list: List<Transaction>) {
        val income = list.filter { it.isIncome }.sumOf { it.amount }
        val expense = list.filter { !it.isIncome }.sumOf { it.amount }

        tvIncome.text = "₹$income"
        tvExpense.text = "₹$expense"
        tvSavings.text = "₹${income - expense}"
    }

    private fun showAddDialog() {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL

        fun label(text: String): TextView =
            TextView(this).apply {
                this.text = text
                textSize = 14f
                setPadding(0, 16, 0, 4)
            }

        layout.addView(label("Title"))
        val etTitle = EditText(this)
        etTitle.hint = "Title"
        layout.addView(etTitle)



        layout.addView(label("Description"))
        val etDesc = EditText(this)
        etDesc.hint = "Description"
        layout.addView(etDesc)


        layout.addView(label("Amount"))
        val etAmount = EditText(this)
        etAmount.hint = "Amount"
        layout.addView(etAmount)



        layout.addView(label("Type"))
        val typeGroup = RadioGroup(this)
        val incomeBtn = RadioButton(this)
        incomeBtn.text = "Income"
        val expenseBtn = RadioButton(this)
        expenseBtn.text = "Expense"


        typeGroup.addView(incomeBtn)
        typeGroup.addView(expenseBtn)
        layout.addView(typeGroup)

        AlertDialog.Builder(this)
            .setTitle("Add Transaction")
            .setView(layout)
            .setPositiveButton("Add") { _, _ ->

                val title = etTitle.text.toString().trim()
                val desc = etDesc.text.toString().trim()
                val amountText = etAmount.text.toString().trim()

                if (title.isEmpty()) {
                    Toast.makeText(this, "Title cannot be empty", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }
                if (desc.isEmpty()) {
                    Toast.makeText(this, "Description cannot be empty", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }

                if (amountText.isEmpty()) {
                    Toast.makeText(this, "Amount is required", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }
                if (typeGroup.checkedRadioButtonId==-1) {
                    Toast.makeText(this, "Select Income or Expense", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }

                val amount = amountText.toDoubleOrNull()
                if (amount == null || amount <= 0) {
                    Toast.makeText(this, "Enter valid amount", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }

                viewModel.addTransaction(
                    title,
                    desc,
                    amount,
                    incomeBtn.isChecked,
                    LocalDate.now()
                )

                refreshUI()
            }

            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showUpdateDialog(t: Transaction) {

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 16, 32, 16)
        }

        fun label(text: String): TextView =
            TextView(this).apply {
                this.text = text
                textSize = 14f
                setPadding(0, 16, 0, 4)
            }


        layout.addView(label("Title"))
        val etTitle = EditText(this).apply {
            setText(t.title)
        }
        layout.addView(etTitle)


        layout.addView(label("Description"))
        val etDesc = EditText(this).apply {
            setText(t.description)
        }
        layout.addView(etDesc)


        layout.addView(label("Amount"))
        val etAmount = EditText(this).apply {
            inputType =  InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(t.amount.toString())
        }
        layout.addView(etAmount)


        layout.addView(label("Date"))

        val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy")

        val etDate = EditText(this)
        etDate.setText(t.date.format(formatter))
        etDate.isFocusable = false
        etDate.isClickable = true
        etDate.hint = "Select date"

        layout.addView(etDate)
        etDate.setOnClickListener {

            val picker = DatePickerDialog(
                this,
                DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->

                    val selectedDate = LocalDate.of(
                        year,
                        month + 1,
                        dayOfMonth
                    )

                    etDate.setText(selectedDate.format(formatter))
                },
                t.date.year,
                t.date.monthValue - 1,
                t.date.dayOfMonth
            )


            picker.datePicker.maxDate = System.currentTimeMillis()

            picker.show()
        }




        layout.addView(label("Type"))
        val typeGroup = RadioGroup(this)

        val incomeBtn = RadioButton(this).apply { text = "Income" }
        val expenseBtn = RadioButton(this).apply { text = "Expense" }

        typeGroup.addView(incomeBtn)
        typeGroup.addView(expenseBtn)

        if (t.isIncome) incomeBtn.isChecked = true
        else expenseBtn.isChecked = true
        layout.addView(typeGroup)

        AlertDialog.Builder(this)
            .setTitle("Update Transaction")
            .setView(layout)
            .setPositiveButton("Update") { _, _ ->

                try {
                    t.date = LocalDate.parse(etDate.text.toString(), formatter)
                } catch (e: Exception) {
                    Toast.makeText(this, "Invalid date format", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }

//                if (t.date > LocalDate.now()) {
//                    Toast.makeText(this, "Invalid date", Toast.LENGTH_LONG).show()
//                    return@setPositiveButton
//                }

                val title = etTitle.text.toString().trim()
                val desc = etDesc.text.toString().trim()
                val amountText = etAmount.text.toString().trim()

                if (title.isEmpty() || desc.isEmpty() || amountText.isEmpty()) {
                    Toast.makeText(this, "All fields required", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }

                val amount = amountText.toDoubleOrNull()
                if (amount == null || amount <= 0) {
                    Toast.makeText(this, "Enter valid amount", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }

                if (typeGroup.checkedRadioButtonId == -1) {
                    Toast.makeText(this, "Select Income or Expense", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }

                t.title = title
                t.description = desc
                t.amount = amount
                t.isIncome = incomeBtn.isChecked

                viewModel.updateTransaction(t)
                refreshUI()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }


}
