package com.fhamid.takatrack.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.fhamid.takatrack.data.ThemeMode
import com.fhamid.takatrack.domain.Category

object Brand {
    val Emerald = Color(0xFF10B981)
    val Teal = Color(0xFF0EA5A4)
    val Indigo = Color(0xFF4F46E5)
    val Income = Color(0xFF16A34A)
    val Expense = Color(0xFFE11D48)
    val Warning = Color(0xFFF59E0B)
    val heroGradient = Brush.linearGradient(listOf(Color(0xFF065F46), Color(0xFF0EA5A4), Color(0xFF4F46E5)))

    /** One stable colour per category, used in the donut chart, legend and list icons. */
    fun of(c: Category): Color = when (c) {
        Category.FOOD -> Color(0xFFF97316)
        Category.TRANSPORT -> Color(0xFF0EA5E9)
        Category.SHOPPING -> Color(0xFFEC4899)
        Category.BILLS -> Color(0xFFEAB308)
        Category.MOBILE_RECHARGE -> Color(0xFF8B5CF6)
        Category.RENT -> Color(0xFF6366F1)
        Category.HEALTH -> Color(0xFFEF4444)
        Category.EDUCATION -> Color(0xFF14B8A6)
        Category.FAMILY -> Color(0xFFF43F5E)
        Category.ENTERTAINMENT -> Color(0xFFA855F7)
        Category.SEND_MONEY -> Color(0xFF64748B)
        Category.OTHER_EXPENSE -> Color(0xFF94A3B8)
        Category.SALARY -> Color(0xFF16A34A)
        Category.FREELANCE -> Color(0xFF22C55E)
        Category.RECEIVED -> Color(0xFF10B981)
        Category.OTHER_INCOME -> Color(0xFF84CC16)
    }
}

private val Light = lightColorScheme(
    primary = Color(0xFF047857), onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5), onPrimaryContainer = Color(0xFF022C22),
    secondary = Color(0xFF4F46E5), secondaryContainer = Color(0xFFE0E7FF),
    background = Color(0xFFF6F8F7), surface = Color.White,
    surfaceVariant = Color(0xFFEEF2F1), onSurfaceVariant = Color(0xFF52605C),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF34D399), onPrimary = Color(0xFF022C22),
    primaryContainer = Color(0xFF065F46), onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = Color(0xFFA5B4FC), secondaryContainer = Color(0xFF312E81),
    background = Color(0xFF0B1210), surface = Color(0xFF111A17),
    surfaceVariant = Color(0xFF1B2623), onSurfaceVariant = Color(0xFFA7B5B0),
)

@Composable
fun TakaTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
}
