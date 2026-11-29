package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.SoundEffectHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeedDialog(
    currentSpeed: Int,
    onSpeedSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedLevel by remember { mutableIntStateOf(currentSpeed.coerceIn(1, 9)) }
    var textInput by remember { mutableStateOf(selectedLevel.toString()) }

    BasicAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0F1014), RoundedCornerShape(12.dp))
                .border(2.dp, Color(0xFF4C5262), RoundedCornerShape(12.dp))
                .padding(20.dp)
                .testTag("speed_input_dialog"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SET FLIP SPEED",
                    fontFamily = PanasonicFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    letterSpacing = 1.sp,
                    color = Color.White
                )

                Text(
                    text = "1 - 9",
                    fontFamily = PanasonicFontFamily,
                    fontSize = 13.sp,
                    letterSpacing = 1.2.sp,
                    color = Color(0xFF8E97A6)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Enter speed value 1 through 9. Position 5 is the authentic default speed of the original Panasonic flip clock. The dial on the unit will point directly to your set position.",
                fontFamily = PanasonicFontFamily,
                fontSize = 12.sp,
                letterSpacing = 0.5.sp,
                lineHeight = 17.sp,
                color = Color(0xFFA8B0C0)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Text Input Box for 1-9
            OutlinedTextField(
                value = textInput,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() }.take(1)
                    textInput = filtered
                    val num = filtered.toIntOrNull()
                    if (num != null && num in 1..9) {
                        selectedLevel = num
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = PanasonicFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    letterSpacing = 2.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color(0xFF3B4150),
                    focusedContainerColor = Color(0xFF161820),
                    unfocusedContainerColor = Color(0xFF161820)
                ),
                modifier = Modifier
                    .width(110.dp)
                    .testTag("speed_number_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Quick 1-9 touch buttons keypad
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Row 1: 1, 2, 3
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (i in 1..3) {
                        SpeedNumButton(
                            number = i,
                            isSelected = selectedLevel == i,
                            label = if (i == 1) "FLOW" else null,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedLevel = i
                                textInput = i.toString()
                                SoundEffectHelper.playMechanicalClick()
                            }
                        )
                    }
                }

                // Row 2: 4, 5 (Default), 6
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (i in 4..6) {
                        SpeedNumButton(
                            number = i,
                            isSelected = selectedLevel == i,
                            label = if (i == 5) "DEFAULT" else null,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedLevel = i
                                textInput = i.toString()
                                SoundEffectHelper.playMechanicalClick()
                            }
                        )
                    }
                }

                // Row 3: 7, 8, 9 (Fast)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (i in 7..9) {
                        SpeedNumButton(
                            number = i,
                            isSelected = selectedLevel == i,
                            label = if (i == 9) "FAST" else null,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedLevel = i
                                textInput = i.toString()
                                SoundEffectHelper.playMechanicalClick()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = {
                    selectedLevel = 5
                    textInput = "5"
                    SoundEffectHelper.playMechanicalClick()
                }) {
                    Text(
                        text = "RESET (5)",
                        fontFamily = PanasonicFontFamily,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = Color(0xFF8E97A6)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "CANCEL",
                            fontFamily = PanasonicFontFamily,
                            fontSize = 13.sp,
                            letterSpacing = 1.sp,
                            color = Color(0xFFA0A7B5)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(Color.White, RoundedCornerShape(4.dp))
                            .clickable {
                                onSpeedSelected(selectedLevel)
                                onDismiss()
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("confirm_speed_button")
                    ) {
                        Text(
                            text = "SET DIAL",
                            fontFamily = PanasonicFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 1.sp,
                            color = Color.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeedNumButton(
    number: Int,
    isSelected: Boolean,
    label: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(
                color = if (isSelected) Color.White else Color(0xFF191B22),
                shape = RoundedCornerShape(6.dp)
            )
            .border(
                width = 1.dp,
                color = if (isSelected) Color.White else Color(0xFF333845),
                shape = RoundedCornerShape(6.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = number.toString(),
                fontFamily = PanasonicFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = if (isSelected) Color.Black else Color.White
            )
            if (label != null) {
                Text(
                    text = label,
                    fontFamily = PanasonicFontFamily,
                    fontSize = 9.sp,
                    letterSpacing = 0.5.sp,
                    color = if (isSelected) Color.Black else Color(0xFF888F9E)
                )
            }
        }
    }
}
