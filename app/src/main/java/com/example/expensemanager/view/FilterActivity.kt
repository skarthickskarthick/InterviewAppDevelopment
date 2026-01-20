package com.example.expensemanager.view

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.expensemanager.R
import java.time.LocalDate

class FilterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_filter)

        val spinnerMonth = findViewById<Spinner>(R.id.spinnerMonth)
        val spinnerYear = findViewById<Spinner>(R.id.spinnerYear)

        spinnerMonth.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            (1..12).toList()
        )
        spinnerYear.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            (2021..LocalDate.now().year).toList()
        )


        findViewById<Button>(R.id.btnApply).setOnClickListener {
            val intent = Intent(this, MonthlySummaryActivity::class.java)
            intent.putExtra("month", spinnerMonth.selectedItem as Int)
            intent.putExtra("year", spinnerYear.selectedItem as Int)
            startActivity(intent)
        }
    }
}
