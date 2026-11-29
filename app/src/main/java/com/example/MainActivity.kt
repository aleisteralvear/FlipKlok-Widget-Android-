package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.data.WeatherRepository
import com.example.ui.RetroClockScreen
import com.example.ui.theme.PanasonicFlipTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val weatherRepository = WeatherRepository.getInstance(applicationContext)

        setContent {
            PanasonicFlipTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    RetroClockScreen(
                        weatherRepository = weatherRepository,
                        modifier = Modifier
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        com.example.widget.WidgetTimeSyncHelper.syncAll(applicationContext)
    }
}
