package com.emmanuel.emmanuelscientificcalculator

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.*

class MainActivity : AppCompatActivity() {

    private lateinit var tvDisplay: TextView
    private lateinit var tvPrevious: TextView
    private lateinit var keypadRecyclerView: RecyclerView
    private lateinit var adapter: ButtonAdapter

    private var currentInput = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvDisplay = findViewById(R.id.tvDisplay)
        tvPrevious = findViewById(R.id.tvPrevious)
        keypadRecyclerView = findViewById(R.id.keypadRecyclerView)

        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        // Keeps the 4-column structure but expands to hold all our new scientific buttons
        keypadRecyclerView.layoutManager = GridLayoutManager(this, 4)

        adapter = ButtonAdapter(getAdvancedButtons()) { buttonText ->
            onButtonClick(buttonText)
        }
        keypadRecyclerView.adapter = adapter
    }

    private fun onButtonClick(buttonText: String) {
        when (buttonText) {
            "AC" -> {
                currentInput = ""
                tvPrevious.text = ""
                tvDisplay.text = "0"
            }
            "DEL" -> {
                if (currentInput.isNotEmpty()) {
                    currentInput = currentInput.dropLast(1)
                    tvDisplay.text = if (currentInput.isEmpty()) "0" else currentInput
                }
            }
            "=" -> {
                try {
                    val result = evaluate(currentInput)
                    tvPrevious.text = currentInput

                    // FIX: Cleans up floating-point precision errors (like cos 90 not being exactly 0)
                    val cleanedResult = if (abs(result) < 1E-10) 0.0 else result

                    // Formats the output so we don't have trailing .0 or unnecessary decimals
                    val formattedResult = if (cleanedResult == cleanedResult.toLong().toDouble()) {
                        cleanedResult.toLong().toString()
                    } else {
                        String.format("%.8f", cleanedResult).trimEnd('0').trimEnd('.')
                    }

                    tvDisplay.text = formattedResult
                    currentInput = formattedResult
                } catch (e: Exception) {
                    tvDisplay.text = "Error"
                    currentInput = ""
                }
            }
            else -> {
                currentInput += buttonText
                tvDisplay.text = currentInput
            }
        }
    }

    // Advanced mathematical parser supporting Trig, Hyperbolic, Permutations, and Combinations
    private fun evaluate(str: String): Double {
        return object : Any() {
            var pos = -1
            var ch = 0

            fun nextChar() {
                ch = if (++pos < str.length) str[pos].code else -1
            }

            fun eat(charToEat: Int): Boolean {
                while (ch == ' '.code) nextChar()
                if (ch == charToEat) {
                    nextChar()
                    return true
                }
                return false
            }

            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < str.length) throw RuntimeException("Unexpected: " + ch.toChar())
                return x
            }

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    when {
                        eat('+'.code) -> x += parseTerm() // addition
                        eat('-'.code) -> x -= parseTerm() // subtraction
                        else -> return x
                    }
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    when {
                        eat('*'.code) -> x *= parseFactor() // multiplication
                        eat('/'.code) -> x /= parseFactor() // division
                        eat('P'.code) -> x = nPr(x, parseFactor()) // Permutation
                        eat('C'.code) -> x = nCr(x, parseFactor()) // Combination
                        else -> return x
                    }
                }
            }

            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor() // unary plus
                if (eat('-'.code)) return -parseFactor() // unary minus

                var x: Double
                val startPos = pos
                if (eat('('.code)) {
                    x = parseExpression()
                    eat(')'.code)
                } else if (ch >= '0'.code && ch <= '9'.code || ch == '.'.code) { // numbers
                    while (ch >= '0'.code && ch <= '9'.code || ch == '.'.code) nextChar()
                    x = str.substring(startPos, pos).toDouble()
                } else if (ch >= 'a'.code && ch <= 'z'.code) { // functions
                    while (ch >= 'a'.code && ch <= 'z'.code) nextChar()
                    val func = str.substring(startPos, pos)
                    x = parseFactor()

                    x = when (func) {
                        "sin" -> sin(Math.toRadians(x))
                        "cos" -> cos(Math.toRadians(x))
                        "tan" -> tan(Math.toRadians(x))
                        "sinh" -> sinh(x)
                        "cosh" -> cosh(x)
                        "tanh" -> tanh(x)
                        else -> throw RuntimeException("Unknown function: $func")
                    }
                } else {
                    throw RuntimeException("Unexpected: " + ch.toChar())
                }

                if (eat('^'.code)) x = x.pow(parseFactor()) // exponentiation
                if (eat('!'.code)) x = factorial(x) // factorial

                return x
            }
        }.parse()
    }

    // Math helper functions for Statistics and Combinatorics bonus marks
    private fun factorial(n: Double): Double {
        if (n < 0 || n % 1 != 0.0) throw IllegalArgumentException("Invalid factorial")
        var res = 1.0
        for (i in 2..n.toInt()) res *= i
        return res
    }

    private fun nPr(n: Double, r: Double): Double {
        return factorial(n) / factorial(n - r)
    }

    private fun nCr(n: Double, r: Double): Double {
        return factorial(n) / (factorial(r) * factorial(n - r))
    }

    // Upgraded keypad layout mapping to the 4-column grid (28 buttons total)
    private fun getAdvancedButtons(): List<CalcButton> {
        return listOf(
            CalcButton("AC", isAction = true), CalcButton("DEL", isAction = true), CalcButton("P", isOperator = true), CalcButton("C", isOperator = true),
            CalcButton("sin"), CalcButton("cos"), CalcButton("tan"), CalcButton("!", isOperator = true),
            CalcButton("sinh"), CalcButton("cosh"), CalcButton("tanh"), CalcButton("/", isOperator = true),
            CalcButton("7"), CalcButton("8"), CalcButton("9"), CalcButton("*", isOperator = true),
            CalcButton("4"), CalcButton("5"), CalcButton("6"), CalcButton("-", isOperator = true),
            CalcButton("1"), CalcButton("2"), CalcButton("3"), CalcButton("+", isOperator = true),
            CalcButton("."), CalcButton("0"), CalcButton("^", isOperator = true), CalcButton("=")
        )
    }
}