package com.emmanuel.emmanuelscientificcalculator

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

// 1. Data class to define what a button is
data class CalcButton(
    val text: String,
    val isOperator: Boolean = false,
    val isAction: Boolean = false // For AC, DEL, etc.
)

// 2. The Adapter that bridges the data to your UI
class ButtonAdapter(
    private var buttons: List<CalcButton>,
    private val onButtonClick: (String) -> Unit
) : RecyclerView.Adapter<ButtonAdapter.ButtonViewHolder>() {

    inner class ButtonViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val buttonCard: MaterialCardView = itemView.findViewById(R.id.buttonCard)
        private val buttonText: TextView = itemView.findViewById(R.id.buttonText)

        fun bind(calcButton: CalcButton) {
            buttonText.text = calcButton.text

            // A+ UX Detail: Dynamic color styling based on the button type
            when {
                calcButton.isAction -> {
                    buttonText.setTextColor(Color.parseColor("#FF6E40")) // Vibrant Orange for AC/DEL
                    buttonCard.setCardBackgroundColor(Color.parseColor("#323232"))
                }
                calcButton.isOperator -> {
                    buttonText.setTextColor(Color.parseColor("#64FFDA")) // Teal for math operators
                    buttonCard.setCardBackgroundColor(Color.parseColor("#323232"))
                }
                else -> {
                    buttonText.setTextColor(Color.WHITE) // Standard numbers
                    buttonCard.setCardBackgroundColor(Color.parseColor("#2D2D2D"))
                }
            }

            // Listen for clicks and send the text back to the main activity
            buttonCard.setOnClickListener {
                onButtonClick(calcButton.text)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ButtonViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_button, parent, false)
        return ButtonViewHolder(view)
    }

    override fun onBindViewHolder(holder: ButtonViewHolder, position: Int) {
        holder.bind(buttons[position])
    }

    override fun getItemCount(): Int = buttons.size

    // This is the magic function that lets us swap to Scientific or Matrix mode instantly
    fun updateButtons(newButtons: List<CalcButton>) {
        buttons = newButtons
        notifyDataSetChanged()
    }
}