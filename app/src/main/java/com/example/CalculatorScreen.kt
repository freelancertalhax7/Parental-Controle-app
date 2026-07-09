package com.example

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.*

@Composable
fun CalculatorScreen(
    viewModel: ParentalViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.calculatorState.collectAsState()
    var showBypassDialog by remember { mutableStateOf(false) }
    var bypassAnswer by remember { mutableStateOf("") }
    var bypassError by remember { mutableStateOf("") }

    // Modern brutalist dark layout for calculator matching Immersive UI
    Surface(
        modifier = modifier.fillMaxSize(),
        color = BackgroundDark
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            // Header with secret hidden unlock indicator for parent
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CALCULATOR",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray.copy(alpha = 0.6f)
                    )
                )

                // Backdoor indicator - invisible, but long-pressable or clickable with a dialogue
                IconButton(
                    onClick = { showBypassDialog = true },
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("backdoor_bypass_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.LockOpen,
                        contentDescription = "Hidden Lock",
                        tint = Color.Gray.copy(alpha = 0.15f)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Formula Text View
            Text(
                text = state.formulaText,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Gray,
                maxLines = 1
            )

            // Primary Display Window
            Text(
                text = state.displayText,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp)
                    .testTag("calculator_display"),
                textAlign = TextAlign.End,
                fontSize = 54.sp,
                fontWeight = FontWeight.Light,
                color = Color.White,
                maxLines = 1,
                fontFamily = FontFamily.SansSerif
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Interactive Keyboard
            val buttons = listOf(
                listOf("C", "()", "%", "/"),
                listOf("7", "8", "9", "*"),
                listOf("4", "5", "6", "-"),
                listOf("1", "2", "3", "+"),
                listOf("0", ".", "Del", "=")
            )

            buttons.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    row.forEach { char ->
                        CalculatorButton(
                            text = char,
                            onClick = {
                                if (char == "Del") {
                                    // Handle simple delete backspace
                                    val currentText = state.displayText
                                    if (currentText.length > 1) {
                                        viewModel.onCalculatorButton("C") // Quick clear
                                        val remaining = currentText.dropLast(1)
                                        remaining.forEach { viewModel.onCalculatorButton(it.toString()) }
                                    } else {
                                        viewModel.onCalculatorButton("C")
                                    }
                                } else {
                                    viewModel.onCalculatorButton(char)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Passcode Bypass / Recovery Dialog
    if (showBypassDialog) {
        Dialog(onDismissRequest = { showBypassDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardBgDark),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Pin,
                        contentDescription = "Passcode Recovery",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Parental Gateway",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Enter the Parent bypass code to override the Calculator facade manually.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.LightGray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = bypassAnswer,
                        onValueChange = { bypassAnswer = it },
                        label = { Text("Enter Passcode (Default: 2026)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bypass_passcode_input"),
                        singleLine = true
                    )

                    if (bypassError.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = bypassError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showBypassDialog = false }) {
                            Text("Cancel", color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (bypassAnswer == state.activePasscode) {
                                    showBypassDialog = false
                                    viewModel.unlockParentMode()
                                } else {
                                    bypassError = "Incorrect Passcode! Try 2026."
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Unlock")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    text: String,
    onClick: () -> Unit
) {
    val isOperator = text in "+-*/="
    val isClear = text == "C" || text == "Del"

    val containerColor = when {
        isOperator && text == "=" -> AccentBlue
        isOperator -> CardBgMuted
        isClear -> Color(0xFF451E1E)
        else -> CardBgDark
    }

    val contentColor = when {
        isOperator && text == "=" -> Color.White
        isOperator -> AccentBlueLight
        isClear -> Color(0xFFFF8B8B)
        else -> TextPrimary
    }

    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(containerColor)
            .clickable { onClick() }
            .testTag("calc_btn_$text"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = if (text.length > 2) 16.sp else 24.sp,
            fontWeight = FontWeight.Medium,
            color = contentColor
        )
    }
}
