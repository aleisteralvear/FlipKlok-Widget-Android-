package com.example.ui

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.MainActivity
import com.example.widget.PanasonicClockWidgetProvider
import com.example.widget.PanasonicFlipWidgetProvider
import com.example.widget.PanasonicIndustrialWidgetProvider

@Composable
fun WidgetSetupCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF101217), RoundedCornerShape(12.dp))
            .border(1.5.dp, Color(0xFF333845), RoundedCornerShape(12.dp))
            .padding(16.dp)
            .testTag("widget_setup_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "HOMESCREEN CLOCK WIDGETS",
                fontFamily = PanasonicFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                letterSpacing = 1.2.sp,
                color = Color.White
            )

            Text(
                text = "3 FACES",
                fontFamily = PanasonicFontFamily,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                color = Color(0xFF8E97A6)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Choose a widget style to pin directly to your home screen, all synced to phone time.",
            fontFamily = PanasonicFontFamily,
            fontSize = 13.sp,
            letterSpacing = 0.5.sp,
            lineHeight = 18.sp,
            color = Color(0xFFADB4C4)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WidgetFaceOptionRow(
                title = "FULL WIDGET",
                subtitle = "Flip Clock + Dual Radio Weather Gauges",
                swatchBrush = Brush.verticalGradient(
                    listOf(Color(0xFF282D38), Color(0xFF111319))
                ),
                swatchBorder = Color(0xFF6B7384),
                buttonColors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF0C0E12)
                ),
                buttonBorder = null,
                buttonTestTag = "pin_widget_button",
                iconContentDescription = "Pin Full Widget",
                onClick = { pinWidgetToHomeScreen(context) }
            )

            WidgetFaceOptionRow(
                title = "WOOD CLOCK",
                subtitle = "Natural Walnut Chamber · Tap opens Alarm",
                swatchBrush = Brush.verticalGradient(
                    listOf(Color(0xFF7B4423), Color(0xFF3E2010))
                ),
                swatchBorder = Color(0xFFA9693E),
                buttonColors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF5E341B),
                    contentColor = Color.White
                ),
                buttonBorder = BorderStroke(1.dp, Color(0xFF9E6139)),
                buttonTestTag = "pin_wood_clock_widget_button",
                iconContentDescription = "Pin Wood Clock Widget",
                onClick = { pinClockWidgetToHomeScreen(context) }
            )

            WidgetFaceOptionRow(
                title = "INDUSTRIAL STEEL",
                subtitle = "Brushed Steel Screw Bezel · Louvers · Tap opens Alarm",
                swatchBrush = Brush.verticalGradient(
                    listOf(Color(0xFFD0D5DE), Color(0xFF7D8490), Color(0xFF545A64))
                ),
                swatchBorder = Color(0xFFDCE1EA),
                buttonColors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF8E95A2),
                    contentColor = Color(0xFF0C0E12)
                ),
                buttonBorder = BorderStroke(1.dp, Color(0xFFD0D6E0)),
                buttonTestTag = "pin_industrial_clock_widget_button",
                iconContentDescription = "Pin Industrial Steel Clock Widget",
                onClick = { pinIndustrialWidgetToHomeScreen(context) }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Tip: You can also touch and hold empty space on your home screen, tap 'Widgets', and pick any Panasonic Flip face.",
            fontFamily = PanasonicFontFamily,
            fontSize = 11.sp,
            letterSpacing = 0.4.sp,
            color = Color(0xFF707788)
        )
    }
}

@Composable
private fun WidgetFaceOptionRow(
    title: String,
    subtitle: String,
    swatchBrush: Brush,
    swatchBorder: Color,
    buttonColors: androidx.compose.material3.ButtonColors,
    buttonBorder: BorderStroke?,
    buttonTestTag: String,
    iconContentDescription: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF161920), RoundedCornerShape(8.dp))
            .border(1.dp, Color(0xFF282D38), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Miniature hardware chassis swatch
        Box(
            modifier = Modifier
                .size(width = 42.dp, height = 30.dp)
                .background(swatchBrush, RoundedCornerShape(5.dp))
                .border(1.5.dp, swatchBorder, RoundedCornerShape(5.dp))
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .background(Color(0xFF0A0B0E), RoundedCornerShape(2.dp))
            )
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontFamily = PanasonicFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 0.9.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontFamily = PanasonicFontFamily,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = Color(0xFF98A0B0)
            )
        }

        Button(
            onClick = onClick,
            colors = buttonColors,
            border = buttonBorder,
            shape = RoundedCornerShape(6.dp),
            contentPadding = PaddingValues(horizontal = 12.dp),
            modifier = Modifier
                .height(48.dp)
                .testTag(buttonTestTag)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = iconContentDescription,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "ADD",
                fontFamily = PanasonicFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 0.8.sp
            )
        }
    }
}

private fun pinWidgetToHomeScreen(context: Context) {
    requestPin(
        context = context,
        providerClass = PanasonicFlipWidgetProvider::class.java,
        requestCode = 0,
        toastAdding = "Adding Full widget to home screen...",
        fallbackWidgetName = "Panasonic Flip"
    )
}

private fun pinClockWidgetToHomeScreen(context: Context) {
    requestPin(
        context = context,
        providerClass = PanasonicClockWidgetProvider::class.java,
        requestCode = 101,
        toastAdding = "Adding Wood Clock widget to home screen...",
        fallbackWidgetName = "Panasonic Flip Clock (Wood)"
    )
}

private fun pinIndustrialWidgetToHomeScreen(context: Context) {
    requestPin(
        context = context,
        providerClass = PanasonicIndustrialWidgetProvider::class.java,
        requestCode = 102,
        toastAdding = "Adding Industrial Steel Clock widget to home screen...",
        fallbackWidgetName = "Panasonic Flip (Industrial)"
    )
}

private fun requestPin(
    context: Context,
    providerClass: Class<*>,
    requestCode: Int,
    toastAdding: String,
    fallbackWidgetName: String
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val myProvider = ComponentName(context, providerClass)

        if (appWidgetManager.isRequestPinAppWidgetSupported) {
            val pinnedWidgetCallbackIntent = Intent(context, MainActivity::class.java)
            val successCallback = PendingIntent.getActivity(
                context,
                requestCode,
                pinnedWidgetCallbackIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            appWidgetManager.requestPinAppWidget(myProvider, null, successCallback)
            Toast.makeText(context, toastAdding, Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(
                context,
                "Pinning not supported by launcher. Long press home screen to add $fallbackWidgetName.",
                Toast.LENGTH_LONG
            ).show()
        }
    } else {
        Toast.makeText(
            context,
            "Long press home screen -> Widgets -> $fallbackWidgetName to add.",
            Toast.LENGTH_LONG
        ).show()
    }
}
