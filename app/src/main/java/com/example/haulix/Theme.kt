package com.example.haulix

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.*

// One font for the whole app
val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_semibold, FontWeight.Bold)
)

val Navy = Color(0xFF142B4A)

@Composable
fun HaulixTheme(content: @Composable () -> Unit) {
    val base = Typography()
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Navy, secondaryContainer = Color(0xFFDCE6F2),
            background = Color(0xFFF4F6F8),
            surface = Color(0xFFF4F6F8)),
        typography = Typography(
            headlineSmall = base.headlineSmall.copy(fontFamily = Poppins),
            titleMedium = base.titleMedium.copy(fontFamily = Poppins),
            bodyLarge = base.bodyLarge.copy(fontFamily = Poppins),
            bodyMedium = base.bodyMedium.copy(fontFamily = Poppins),
            bodySmall = base.bodySmall.copy(fontFamily = Poppins),
            labelLarge = base.labelLarge.copy(fontFamily = Poppins),
            labelMedium = base.labelMedium.copy(fontFamily = Poppins)
        ),
        content = content
    )
}
