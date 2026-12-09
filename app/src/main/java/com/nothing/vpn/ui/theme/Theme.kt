package com.nothing.vpn.ui.theme

import android.content.Context
import android.os.Build
import android.view.WindowManager
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

fun detectOledDisplay(context: Context): Boolean {
    return try {
        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.display
        } else {
            @Suppress("DEPRECATION")
            (context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)?.defaultDisplay
        } ?: return false

        val hasHdr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            display.hdrCapabilities?.supportedHdrTypes?.isNotEmpty() == true
        } else {
            false
        }
        val hasWideGamut = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            display.isWideColorGamut
        } else {
            false
        }
        hasHdr || hasWideGamut
    } catch (_: Exception) {
        false
    }
}

@Composable
fun NothingVpnTheme(
    darkTheme: Boolean = true,
    oledDark: Boolean = true,
    dynamicColor: Boolean = false,
    displayScalePercent: Int = NothingDisplay.DEFAULT,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        !darkTheme -> ExpressiveLightColorScheme
        oledDark -> ExpressiveDarkColorScheme
        else -> ExpressiveCarbonDarkColorScheme
    }
    val nothingPalette = when {
        !darkTheme -> LightNothingPalette
        oledDark -> DarkNothingPalette
        else -> CarbonDarkNothingPalette
    }

    NothingDesignScale(displayScalePercent) {
        CompositionLocalProvider(
            LocalNothingPalette provides nothingPalette,
            LocalNothingIsDark provides darkTheme,
            LocalNothingIsOled provides (darkTheme && oledDark),
            androidx.compose.foundation.text.selection.LocalTextSelectionColors provides
                androidx.compose.foundation.text.selection.TextSelectionColors(
                    handleColor = NothingRed,
                    backgroundColor = NothingRed.copy(alpha = 0.4f)
                )
        ) {
            MaterialTheme(
                colorScheme = colorScheme,
                typography = Typography,
                shapes = ExpressiveShapes,
                content = content
            )
        }
    }
}
