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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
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
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- DISPLAY AREA ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.2f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                // Expression display
                Text(
                    text = expression.ifEmpty { "0" },
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 28.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    ),
                    textAlign = TextAlign.End,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 34.sp
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Result display
                Text(
                    text = if (result.isNotEmpty()) "= $result" else "",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 42.sp,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    textAlign = TextAlign.End,
                    maxLines = 1
                )
            }
        }

        // --- BUTTONS GRID ---
        val buttons = listOf(
            "C", "(", ")", "/",
            "7", "8", "9", "*",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "0", ".", ",", "DEL",
            "sin", "cos", "tan", "^",
            "sqrt", "x", "pi", "e",
            "der", "int", "log", "ln",
            "="
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(3f)
        ) {
            items(buttons) { button ->
                val isEquals = button == "="
                
                CalculatorButton(
                    text = button,
                    modifier = Modifier.then(
                        if (isEquals) Modifier.fillMaxWidth() else Modifier.aspectRatio(1f)
                    ),
                    onClick = {
                        when (button) {
                            "C" -> {
                                expression = ""
                                result = ""
                            }
                            "DEL" -> {
                                if (expression.isNotEmpty()) {
                                    expression = expression.dropLast(1)
                                }
                            }
                            ")" -> {
                                // Solo añade ")" si hay paréntesis abiertos por cerrar
                                val openCount = expression.count { it == '(' }
                                val closeCount = expression.count { it == ')' }
                                if (openCount > closeCount) {
                                    expression += ")"
                                }
                            }
                            "=" -> {
                                if (expression.isNotEmpty()) {
                                    // Auto-completa los paréntesis finales faltantes
                                    val openCount = expression.count { it == '(' }
                                    val closeCount = expression.count { it == ')' }
                                    if (openCount > closeCount) {
                                        val missing = ")".repeat(openCount - closeCount)
                                        expression += missing
                                    }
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
                    containerColor = when {
                        button == "=" -> MaterialTheme.colorScheme.primary
                        button == "C" -> MaterialTheme.colorScheme.errorContainer
                        button == "DEL" -> MaterialTheme.colorScheme.secondaryContainer
                        button in listOf("/", "*", "-", "+", "^", "sqrt") -> MaterialTheme.colorScheme.primaryContainer
                        button in listOf("sin", "cos", "tan", "log", "ln", "der", "int") -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    contentColor = when {
                        button == "=" -> MaterialTheme.colorScheme.onPrimary
                        button == "C" -> MaterialTheme.colorScheme.onErrorContainer
                        button == "DEL" -> MaterialTheme.colorScheme.onSecondaryContainer
                        button in listOf("/", "*", "-", "+", "^", "sqrt") -> MaterialTheme.colorScheme.onPrimaryContainer
                        button in listOf("sin", "cos", "tan", "log", "ln", "der", "int") -> MaterialTheme.colorScheme.onTertiaryContainer
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }
    }
}

@Composable
fun CalculatorButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(0.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 0.dp)
    ) {
        if (text == "DEL") {
            Icon(
                imageVector = Icons.Default.Backspace,
                contentDescription = "Delete",
                modifier = Modifier.size(20.dp)
            )
        } else {
            Text(
                text = text,
                fontSize = if (text.length > 3) 14.sp else 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun evaluateExpression(expr: String): String {
    if (expr.isEmpty()) return ""
    return try {
        val e = Expression(expr)
        val res = e.calculate()
        if (res.isNaN()) {
            "Error"
        } else {
            // Formatear el resultado
            if (res == res.toLong().toDouble()) {
                res.toLong().toString()
            } else {
                // Limitar a 6 decimales para mejor visualización
                val formatted = "%.6f".format(res).trimEnd('0').trimEnd('.')
                formatted
            }
        }
    } catch (e: Exception) {
        "Error"
    }
}
