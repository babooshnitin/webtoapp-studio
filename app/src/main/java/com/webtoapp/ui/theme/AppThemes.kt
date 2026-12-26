package com.webtoapp.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.webtoapp.core.i18n.Strings

enum class AppThemeType(val icon: String) {
    KIMI_NO_NAWA("Minimize");

    fun getDisplayName(): String = Strings.themeKimiNoNawa
    fun getDescription(): String = Strings.themeKimiNoNawaDesc
}

@Stable
data class AppTheme(
    val type: AppThemeType,
    val lightColors: ColorScheme,
    val darkColors: ColorScheme,
    val shapes: ThemeShapes
)

@Stable
data class ThemeShapes(
    val cornerRadius: Dp,
    val buttonRadius: Dp,
    val cardRadius: Dp,
    val dialogRadius: Dp,
    val useRoundedButtons: Boolean,
    val useSoftShadows: Boolean
)

object AppThemes {

    val KimiNoNawa = AppTheme(
        type = AppThemeType.KIMI_NO_NAWA,
        lightColors = lightColorScheme(
            primary = Color(0xFF4338CA),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFE0E7FF),
            onPrimaryContainer = Color(0xFF1E1B4B),
            inversePrimary = Color(0xFFA5B4FC),

            secondary = Color(0xFFEA580C),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFFFEDD5),
            onSecondaryContainer = Color(0xFF7C2D12),

            tertiary = Color(0xFF059669),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFD1FAE5),
            onTertiaryContainer = Color(0xFF064E3B),

            error = Color(0xFFB91C1C),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFEE2E2),
            onErrorContainer = Color(0xFF450A0A),

            background = Color(0xFFF7F8FC),
            onBackground = Color(0xFF0F172A),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF0F172A),
            surfaceVariant = Color(0xFFEEF0F7),
            onSurfaceVariant = Color(0xFF475569),

            surfaceTint = Color(0xFF4338CA),
            surfaceBright = Color(0xFFFFFFFF),
            surfaceDim = Color(0xFFE6E9F2),
            surfaceContainer = Color(0xFFF1F3F9),
            surfaceContainerLow = Color(0xFFF7F8FC),
            surfaceContainerHigh = Color(0xFFEAEDF5),
            surfaceContainerHighest = Color(0xFFE2E6F0),
            surfaceContainerLowest = Color(0xFFFFFFFF),

            outline = Color(0xFFCBD5E1),
            outlineVariant = Color(0xFFE2E8F0),

            inverseSurface = Color(0xFF1E293B),
            inverseOnSurface = Color(0xFFF8FAFC),
            scrim = Color(0xFF000000)
        ),
        darkColors = darkColorScheme(
            primary = Color(0xFF818CF8),
            onPrimary = Color(0xFF111827),
            primaryContainer = Color(0xFF252D5C),
            onPrimaryContainer = Color(0xFFE0E7FF),
            inversePrimary = Color(0xFF4338CA),

            secondary = Color(0xFFFB923C),
            onSecondary = Color(0xFF1F130A),
            secondaryContainer = Color(0xFF3E2414),
            onSecondaryContainer = Color(0xFFFFEDD5),

            tertiary = Color(0xFF34D399),
            onTertiary = Color(0xFF052E22),
            tertiaryContainer = Color(0xFF12382B),
            onTertiaryContainer = Color(0xFFD1FAE5),

            error = Color(0xFFF87171),
            onError = Color(0xFF2B0A0A),
            errorContainer = Color(0xFF451515),
            onErrorContainer = Color(0xFFFEE2E2),

            background = Color(0xFF090D16),
            onBackground = Color(0xFFF1F5F9),
            surface = Color(0xFF101624),
            onSurface = Color(0xFFF1F5F9),
            surfaceVariant = Color(0xFF1B2336),
            onSurfaceVariant = Color(0xFF94A3B8),

            surfaceTint = Color(0xFF818CF8),
            surfaceBright = Color(0xFF29344E),
            surfaceDim = Color(0xFF090D16),
            surfaceContainer = Color(0xFF141C2E),
            surfaceContainerLow = Color(0xFF101726),
            surfaceContainerHigh = Color(0xFF1B2438),
            surfaceContainerHighest = Color(0xFF222D45),
            surfaceContainerLowest = Color(0xFF060910),

            outline = Color(0xFF475569),
            outlineVariant = Color(0xFF28334A),

            inverseSurface = Color(0xFFE2E8F0),
            inverseOnSurface = Color(0xFF0F172A),
            scrim = Color(0xFF000000)
        ),
        shapes = ThemeShapes(
            cornerRadius = 18.dp,
            buttonRadius = 14.dp,
            cardRadius = 18.dp,
            dialogRadius = 24.dp,
            useRoundedButtons = true,
            useSoftShadows = true
        )
    )

    val allThemes = listOf(KimiNoNawa)
    fun getTheme(type: AppThemeType): AppTheme = KimiNoNawa
    val Default = KimiNoNawa
}

fun AppThemeType.getLocalizedDisplayName(): String {
    return Strings.themeKimiNoNawa
}

fun AppThemeType.getLocalizedDescription(): String {
    return Strings.themeKimiNoNawaDesc
}
