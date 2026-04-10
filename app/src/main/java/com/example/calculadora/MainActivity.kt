package com.example.calculadora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculadora.ui.theme.CalculadoraTheme
import org.mariuszgromada.math.mxparser.Expression

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculadoraTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculatorScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Display Area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = expression,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.End,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = result,
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Buttons Grid
        val buttons = listOf(
            "C", "(", ")", "/",
            "7", "8", "9", "*",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "0", ".", ",", "=",
            "sin", "cos", "tan", "^",
            "sqrt", "x", "pi", "e",
            "der", "int", "log", "ln"
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(2f)
        ) {
            items(buttons) { button ->
                CalculatorButton(
                    text = button,
                    onClick = {
                        when (button) {
                            "C" -> {
                                expression = ""
                                result = ""
                            }
                            "=" -> {
                                if (expression.isNotEmpty()) {
                                    result = evaluateExpression(expression)
                                }
                            }
                            "der" -> expression += "der("
                            "int" -> expression += "int("
                            "sqrt" -> expression += "sqrt("
                            "sin" -> expression += "sin("
                            "cos" -> expression += "cos("
                            "tan" -> expression += "tan("
                            "log" -> expression += "log10("
                            "ln" -> expression += "ln("
                            else -> expression += button
                        }
                    },
                    color = when (button) {
                        "C" -> MaterialTheme.colorScheme.errorContainer
                        "=" -> MaterialTheme.colorScheme.primaryContainer
                        "/", "*", "-", "+", "der", "int", "sqrt", "^" -> MaterialTheme.colorScheme.secondaryContainer
                        "sin", "cos", "tan", "log", "ln" -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.surface
                    }
                )
            }
        }
    }
}

@Composable
fun CalculatorButton(
    text: String,
    onClick: () -> Unit,
    color: Color
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .aspectRatio(1f)
            .fillMaxSize(),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = contentColorFor(color)),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(text = text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

fun evaluateExpression(expr: String): String {
    return try {
        // mXparser requires some setup for derivatives and integrals if they are not standard.
        // But basic der(x^2, x, 2) should work.
        val e = Expression(expr)
        val res = e.calculate()
        if (res.isNaN()) {
            "Error"
        } else {
            // Format result to avoid too many decimals if possible
            if (res == res.toLong().toDouble()) {
                res.toLong().toString()
            } else {
                res.toString()
            }
        }
    } catch (e: Exception) {
        "Error"
    }
}
