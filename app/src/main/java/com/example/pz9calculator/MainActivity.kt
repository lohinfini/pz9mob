package com.example.pz9calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var darkTheme by remember { mutableStateOf(true) }
            CalculatorApp(
                darkTheme = darkTheme,
                onThemeChange = { darkTheme = it }
            )
        }
    }
}

private val LightBackground = Color(0xFFF2F4F8)
private val LightNumber = Color(0xFFFFFFFF)
private val LightFunction = Color(0xFFDCE3ED)
private val LightOperator = Color(0xFFB8D0F5)
private val LightAccent = Color(0xFF2864B8)
private val DarkBackground = Color(0xFF111318)
private val DarkNumber = Color(0xFF252932)
private val DarkFunction = Color(0xFF3A414D)
private val DarkOperator = Color(0xFF344C6B)
private val DarkAccent = Color(0xFF8AB4F8)

@Composable
fun CalculatorApp(
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    var display by remember { mutableStateOf("0") }
    var storedValue by remember { mutableStateOf<Double?>(null) }
    var operation by remember { mutableStateOf<String?>(null) }
    var startNewNumber by remember { mutableStateOf(true) }
    var expression by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val background = if (darkTheme) DarkBackground else LightBackground
    val numberColor = if (darkTheme) DarkNumber else LightNumber
    val functionColor = if (darkTheme) DarkFunction else LightFunction
    val operatorColor = if (darkTheme) DarkOperator else LightOperator
    val accentColor = if (darkTheme) DarkAccent else LightAccent
    val mainText = if (darkTheme) Color.White else Color(0xFF17202D)
    val secondaryText = if (darkTheme) Color(0xFFB4BBC7) else Color(0xFF536174)

    fun input(value: String) {
        errorMessage = ""
        if (value == ".") {
            if (startNewNumber) {
                display = "0."
                startNewNumber = false
            } else if (!display.contains(".")) {
                display += "."
            }
            return
        }

        display = if (startNewNumber || display == "0") {
            value
        } else if (display.length < 15) {
            display + value
        } else {
            display
        }
        startNewNumber = false
    }

    fun clear() {
        display = "0"
        storedValue = null
        operation = null
        expression = ""
        errorMessage = ""
        startNewNumber = true
    }

    fun chooseOperation(op: String) {
        val value = display.toDoubleOrNull() ?: return
        if (storedValue != null && operation != null && !startNewNumber) {
            // Сначала вычисляем предыдущую операцию, чтобы поддержать цепочку действий.
            val left = storedValue!!
            val result = when (operation) {
                "+" -> left + value
                "−" -> left - value
                "×" -> left * value
                "÷" -> if (value != 0.0) left / value else null
                else -> value
            }
            if (result == null) {
                display = "Ошибка"
                errorMessage = "На ноль делить нельзя"
                storedValue = null
                operation = null
                startNewNumber = true
                return
            }
            display = formatResult(result)
            storedValue = result
        } else {
            storedValue = value
        }
        operation = op
        expression = "${display} $op"
        startNewNumber = true
    }

    fun calculate() {
        val left = storedValue
        val right = display.toDoubleOrNull()
        if (left == null || right == null || operation == null) return

        val result = when (operation) {
            "+" -> left + right
            "−" -> left - right
            "×" -> left * right
            "÷" -> if (right != 0.0) left / right else null
            else -> right
        }

        if (result == null || result.isNaN() || result.isInfinite()) {
            display = "Ошибка"
            errorMessage = "На ноль делить нельзя"
        } else {
            expression = "$expression $right ="
            display = formatResult(result)
            errorMessage = ""
        }
        storedValue = null
        operation = null
        startNewNumber = true
    }

    fun percent() {
        val value = display.toDoubleOrNull() ?: return
        display = formatResult(value / 100.0)
        startNewNumber = true
        errorMessage = ""
    }

    fun toggleSign() {
        val value = display.toDoubleOrNull() ?: return
        display = formatResult(-value)
    }

    fun backspace() {
        if (startNewNumber || display == "Ошибка") {
            display = "0"
            startNewNumber = true
            return
        }
        display = if (display.length <= 1 || (display.length == 2 && display.startsWith("-"))) {
            "0"
        } else {
            display.dropLast(1)
        }
    }

    val rows = listOf(
        listOf("AC", "⌫", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("+/−", "0", ".", "=")
    )

    Surface(modifier = Modifier.fillMaxSize(), color = background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CALCULATOR",
                        color = secondaryText,
                        fontSize = 12.sp,
                        letterSpacing = 3.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Калькулятор",
                        color = mainText,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Switch(
                    checked = darkTheme,
                    onCheckedChange = onThemeChange
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = expression,
                    color = secondaryText,
                    fontSize = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = display,
                    color = mainText,
                    fontSize = if (display.length > 10) 42.sp else 58.sp,
                    fontWeight = FontWeight.Light,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (errorMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = errorMessage, color = Color(0xFFE57373), fontSize = 14.sp)
                }
            }

            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { symbol ->
                        val color = when (symbol) {
                            "AC", "⌫", "%", "+/−" -> functionColor
                            "÷", "×", "−", "+", "=" -> if (symbol == "=") accentColor else operatorColor
                            else -> numberColor
                        }
                        val textColor = when (symbol) {
                            "=" -> Color.White
                            "÷", "×", "−", "+" -> if (darkTheme) Color.White else Color(0xFF21466F)
                            else -> mainText
                        }

                        CalculatorKey(
                            text = symbol,
                            modifier = Modifier.weight(1f),
                            color = color,
                            textColor = textColor,
                            onClick = {
                                when (symbol) {
                                    "AC" -> clear()
                                    "⌫" -> backspace()
                                    "%" -> percent()
                                    "+/−" -> toggleSign()
                                    "+", "−", "×", "÷" -> chooseOperation(symbol)
                                    "=" -> calculate()
                                    else -> input(symbol)
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (darkTheme) "Тёмная тема" else "Светлая тема",
                color = secondaryText,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CalculatorKey(
    text: String,
    modifier: Modifier = Modifier,
    color: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(70.dp)
            .background(color, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = if (text.length > 2) 20.sp else 27.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun formatResult(value: Double): String {
    if (abs(value) < 0.0000000001) return "0"
    val rounded = String.format(java.util.Locale.US, "%.8f", value)
        .trimEnd('0')
        .trimEnd('.')
    return if (rounded == "-0") "0" else rounded
}
