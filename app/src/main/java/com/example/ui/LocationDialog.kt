package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.LocationItem
import com.example.data.WeatherRepository
import com.example.util.SoundEffectHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationDialog(
    currentLocation: String,
    onLocationSelected: (LocationItem) -> Unit,
    onDismiss: () -> Unit,
    weatherRepository: WeatherRepository
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<LocationItem>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var isGpsDetecting by remember { mutableStateOf(false) }
    var debounceJob by remember { mutableStateOf<Job?>(null) }

    // GPS Location permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            coroutineScope.launch {
                isGpsDetecting = true
                val result = weatherRepository.detectCurrentLocationViaGps()
                isGpsDetecting = false
                result.onSuccess { loc ->
                    Toast.makeText(context, "Location: ${loc.displayLabel}", Toast.LENGTH_SHORT).show()
                    onDismiss()
                }.onFailure { err ->
                    Toast.makeText(context, err.message ?: "GPS fix unavailable", Toast.LENGTH_LONG).show()
                }
            }
        } else {
            Toast.makeText(context, "Location permission required for GPS detect", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(searchQuery) {
        debounceJob?.cancel()
        if (searchQuery.trim().length >= 2) {
            debounceJob = coroutineScope.launch {
                delay(350)
                isSearching = true
                val results = weatherRepository.searchLocations(searchQuery)
                searchResults = results
                isSearching = false
            }
        } else {
            searchResults = emptyList()
            isSearching = false
        }
    }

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
                .border(2.dp, Color(0xFF484E5E), RoundedCornerShape(12.dp))
                .padding(20.dp)
                .testTag("location_dialog")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SET LOCATION",
                    fontFamily = PanasonicFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    letterSpacing = 1.sp,
                    color = Color.White
                )

                Text(
                    text = "GPS / MANUAL",
                    fontFamily = PanasonicFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 1.2.sp,
                    color = Color(0xFF8C95A6)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // --- GPS DETECT BUTTON / ICON ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1B1E26), RoundedCornerShape(8.dp))
                    .border(1.2.dp, Color(0xFF424856), RoundedCornerShape(8.dp))
                    .clickable(enabled = !isGpsDetecting) {
                        SoundEffectHelper.playMechanicalClick()
                        val hasFine = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        val hasCoarse = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED

                        if (hasFine || hasCoarse) {
                            coroutineScope.launch {
                                isGpsDetecting = true
                                val result = weatherRepository.detectCurrentLocationViaGps()
                                isGpsDetecting = false
                                result.onSuccess { loc ->
                                    Toast.makeText(context, "Detected: ${loc.displayLabel}", Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                }.onFailure { err ->
                                    Toast.makeText(context, err.message ?: "GPS fix unavailable", Toast.LENGTH_LONG).show()
                                }
                            }
                        } else {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    }
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("gps_detect_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isGpsDetecting) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "ACQUIRING GPS FIX...",
                            fontFamily = PanasonicFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 1.sp,
                            color = Color.White
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "Detect via GPS",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "DETECT VIA GPS / SATELLITE",
                            fontFamily = PanasonicFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 1.2.sp,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Manual Search input field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "MANUAL SEARCH (E.G. SAN ANTONIO)...",
                        fontFamily = PanasonicFontFamily,
                        fontSize = 12.sp,
                        letterSpacing = 0.8.sp,
                        color = Color(0xFF717888)
                    )
                },
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = PanasonicFontFamily,
                    fontSize = 14.sp,
                    letterSpacing = 1.sp,
                    color = Color.White
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color(0xFF3B404E),
                    focusedContainerColor = Color(0xFF171920),
                    unfocusedContainerColor = Color(0xFF171920)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("location_search_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            val displayList = if (searchQuery.isNotBlank()) searchResults else WeatherRepository.PRESET_LOCATIONS

            Text(
                text = if (searchQuery.isNotBlank()) {
                    if (isSearching) "SEARCHING..." else "SEARCH RESULTS"
                } else "POPULAR CITIES",
                fontFamily = PanasonicFontFamily,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
                color = Color(0xFF8E97A8)
            )

            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                items(displayList) { item ->
                    val isSelected = item.displayLabel.equals(currentLocation, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .background(
                                color = if (isSelected) Color(0xFF262B36) else Color(0xFF15171E),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Color.White else Color(0xFF262B36),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable {
                                SoundEffectHelper.playMechanicalClick()
                                onLocationSelected(item)
                                onDismiss()
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.displayLabel,
                            fontFamily = PanasonicFontFamily,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp,
                            letterSpacing = 0.8.sp,
                            color = if (isSelected) Color.White else Color(0xFFCDD2DC)
                        )

                        if (isSelected) {
                            Text(
                                text = "ACTIVE",
                                fontFamily = PanasonicFontFamily,
                                fontSize = 10.sp,
                                letterSpacing = 1.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "CLOSE",
                        fontFamily = PanasonicFontFamily,
                        fontSize = 13.sp,
                        letterSpacing = 1.2.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}
