package com.yadea.screenhelper.v2.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.yadea.screenhelper.v2.model.AppThemeKey

data class RiderColors(
    val bg: Color,
    val surface: Color,
    val elevated: Color,
    val subtle: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentOn: Color,
    val ok: Color,
    val okSoft: Color,
    val warn: Color,
    val warnSoft: Color,
    val danger: Color,
    val dangerSoft: Color,
    val isLight: Boolean
)

fun riderPaletteFor(key: AppThemeKey): RiderColors = when (key) {
    AppThemeKey.TITANIUM -> RiderColors(
        bg = Color(0xFF0A0B0D),
        surface = Color(0xFF14161A),
        elevated = Color(0xFF1D2026),
        subtle = Color(0xFF191C22),
        border = Color(0x14FFFFFF),
        textPrimary = Color(0xFFF5F6F8),
        textSecondary = Color(0xFF9AA0AA),
        textMuted = Color(0xFF68707C),
        accent = Color(0xFFFF552E),
        accentSoft = Color(0x24FF552E),
        accentOn = Color.White,
        ok = Color(0xFF22C55E),
        okSoft = Color(0x2222C55E),
        warn = Color(0xFFF59E0B),
        warnSoft = Color(0x24F59E0B),
        danger = Color(0xFFEF4444),
        dangerSoft = Color(0x26EF4444),
        isLight = false
    )
    AppThemeKey.CERAMIC -> RiderColors(
        bg = Color(0xFFF2F4F8),
        surface = Color(0xFFFFFFFF),
        elevated = Color(0xFFF6F7FA),
        subtle = Color(0xFFEAEEF5),
        border = Color(0x140F172A),
        textPrimary = Color(0xFF11141B),
        textSecondary = Color(0xFF576071),
        textMuted = Color(0xFF7D8799),
        accent = Color(0xFF2563EB),
        accentSoft = Color(0x1A2563EB),
        accentOn = Color.White,
        ok = Color(0xFF16A34A),
        okSoft = Color(0x1C16A34A),
        warn = Color(0xFFD97706),
        warnSoft = Color(0x1FD97706),
        danger = Color(0xFFDC2626),
        dangerSoft = Color(0x1CDC2626),
        isLight = true
    )
    AppThemeKey.EMERALD -> RiderColors(
        bg = Color(0xFF080D0C),
        surface = Color(0xFF111917),
        elevated = Color(0xFF192421),
        subtle = Color(0xFF15201D),
        border = Color(0x14D2F5EB),
        textPrimary = Color(0xFFF1F7F5),
        textSecondary = Color(0xFF8FA6A0),
        textMuted = Color(0xFF5E756F),
        accent = Color(0xFF2DD4A8),
        accentSoft = Color(0x222DD4A8),
        accentOn = Color(0xFF061511),
        ok = Color(0xFF34D399),
        okSoft = Color(0x2234D399),
        warn = Color(0xFFEAB308),
        warnSoft = Color(0x24EAB308),
        danger = Color(0xFFEF4444),
        dangerSoft = Color(0x26EF4444),
        isLight = false
    )
    AppThemeKey.GLACIER -> RiderColors(
        bg = Color(0xFF0B0E14),
        surface = Color(0xFF141923),
        elevated = Color(0xFF1C2331),
        subtle = Color(0xFF171E2A),
        border = Color(0x14E2E8F0),
        textPrimary = Color(0xFFF4F7FB),
        textSecondary = Color(0xFF94A3B8),
        textMuted = Color(0xFF64748B),
        accent = Color(0xFF4F8CFF),
        accentSoft = Color(0x244F8CFF),
        accentOn = Color.White,
        ok = Color(0xFF22C55E),
        okSoft = Color(0x2222C55E),
        warn = Color(0xFFF59E0B),
        warnSoft = Color(0x24F59E0B),
        danger = Color(0xFFEF4444),
        dangerSoft = Color(0x26EF4444),
        isLight = false
    )
}

val LocalRiderColors = staticCompositionLocalOf { riderPaletteFor(AppThemeKey.TITANIUM) }

@Composable
fun RiderTheme(
    themeKey: AppThemeKey,
    content: @Composable () -> Unit
) {
    val palette = riderPaletteFor(themeKey)
    val m3Scheme = if (palette.isLight) {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.accentOn,
            background = palette.bg,
            surface = palette.surface,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    } else {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.accentOn,
            background = palette.bg,
            surface = palette.surface,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    }

    CompositionLocalProvider(LocalRiderColors provides palette) {
        MaterialTheme(colorScheme = m3Scheme, content = content)
    }
}
