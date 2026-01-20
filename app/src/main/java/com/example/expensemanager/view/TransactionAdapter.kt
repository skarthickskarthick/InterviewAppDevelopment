import android.view.View
import android.widget.Button
import android.widget.TextView

import androidx.recyclerview.widget.RecyclerView
import com.example.expensemanager.model.Transaction
import com.example.expensemanager.R
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import java.time.format.DateTimeFormatter
import androidx.core.graphics.toColorInt


class TransactionAdapter(
    private val list: List<Transaction>,
    private val onDelete: (Int) -> Unit,
    private val onUpdate: (Transaction) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val title: TextView = v.findViewById(R.id.tvTitle)
        val desc: TextView = v.findViewById(R.id.tvDesc)
        val date: TextView = v.findViewById(R.id.tvDate)
        val amount: TextView = v.findViewById(R.id.tvAmount)
        val update: Button = v.findViewById(R.id.btnUpdate)
        val delete: Button = v.findViewById(R.id.btnDelete)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return ViewHolder(view)
    }
    override fun onBindViewHolder(h: ViewHolder, p: Int) {
        val t = list[p]
        h.title.text = t.title
        h.desc.text = t.description

        val date = t.date.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))

        h.date.text = date.toString()

        if (t.isIncome) {
            h.amount.text = "+${t.amount}"
            h.amount.setTextColor("#22a540".toColorInt())
        } else {
            h.amount.text = "-${t.amount}"
            h.amount.setTextColor(Color.RED)
        }

        h.update.setOnClickListener { onUpdate(t) }
        h.delete.setOnClickListener { onDelete(t.id) }
    }

    override fun getItemCount() = list.size
}
