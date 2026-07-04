package com.example

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class AppTheme(val displayName: String) {
    GLASSMORPHISM("Ultra Glassmorphism"),
    DARK("Space Dark"),
    LIGHT("Ice Light"),
    VANILLA("Cozy Vanilla")
}

// Custom theme palette data class
data class ThemePalette(
    val background: Color,
    val surface: Color,
    val surfaceBorder: Color,
    val onSurface: Color,
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val inputBackground: Color,
    val accent: Color,
    val cardBackground: Color,
    val isGlass: Boolean = false
)

object ThemeConfig {
    
    val GlassmorphismPalette = ThemePalette(
        background = Color(0xFF0F172A), // Deep obsidian slate background
        surface = Color(0xFFFFFFFF).copy(alpha = 0.12f), // Frosted white glass translucent layer (bg-white/10 equivalent)
        surfaceBorder = Color(0xFFFFFFFF).copy(alpha = 0.20f), // Translucent glass border
        onSurface = Color(0xFFFFFFFF),
        primary = Color(0xFF38BDF8), // Vibrant electric blue primary
        onPrimary = Color(0xFF0F172A),
        secondary = Color(0xFF3B82F6).copy(alpha = 0.20f), // Translucent blue backing
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFF94A3B8),
        inputBackground = Color(0xFFFFFFFF).copy(alpha = 0.08f), // Translucent input slots
        accent = Color(0xFF34D399), // Emerald accent for price details & secondary highlights
        cardBackground = Color(0xFFFFFFFF).copy(alpha = 0.08f),
        isGlass = true
    )

    val DarkPalette = ThemePalette(
        background = Color(0xFF0B0F19), // Rich midnight space
        surface = Color(0xFF151D30), // Solid panel
        surfaceBorder = Color(0xFF24335C), // Slate border
        onSurface = Color(0xFFE2E8F0),
        primary = Color(0xFFFFA000), // Vibrant amber
        onPrimary = Color(0xFF000000),
        secondary = Color(0xFF10B981), // Emerald accent
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFF64748B),
        inputBackground = Color(0xFF0E1424), // Deep input
        accent = Color(0xFFFFA000),
        cardBackground = Color(0xFF111827)
    )

    val LightPalette = ThemePalette(
        background = Color(0xFFF1F5F9), // Ice grey
        surface = Color(0xFFFFFFFF), // Solid white card
        surfaceBorder = Color(0xFFE2E8F0), // Thin border
        onSurface = Color(0xFF0F172A),
        primary = Color(0xFF2563EB), // Royal blue
        onPrimary = Color(0xFFFFFFFF),
        secondary = Color(0xFF3B82F6).copy(alpha = 0.1f), // Light blue tint
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF475569),
        inputBackground = Color(0xFFF8FAFC), // Fresh input
        accent = Color(0xFF2563EB),
        cardBackground = Color(0xFFFFFFFF)
    )

    val VanillaPalette = ThemePalette(
        background = Color(0xFFF7F3E3), // Cozy warm sand
        surface = Color(0xFFFAF6EB), // Cozy cream card
        surfaceBorder = Color(0xFFE6DBC5), // Sand border
        onSurface = Color(0xFF4E3629), // Espresso text
        primary = Color(0xFFD48259), // Terracotta/orange
        onPrimary = Color(0xFFFFFFFF),
        secondary = Color(0xFFEEDBB3).copy(alpha = 0.5f), // Honey glaze tint
        textPrimary = Color(0xFF3E2723), // Deep chocolate
        textSecondary = Color(0xFF8D6E63), // Warm cinnamon
        inputBackground = Color(0xFFF5EFE0), // Warm beige input
        accent = Color(0xFFD48259),
        cardBackground = Color(0xFFFAF6EB)
    )

    @Composable
    fun getPaletteFor(theme: AppTheme): ThemePalette {
        return when (theme) {
            AppTheme.GLASSMORPHISM -> GlassmorphismPalette
            AppTheme.DARK -> DarkPalette
            AppTheme.LIGHT -> LightPalette
            AppTheme.VANILLA -> VanillaPalette
        }
    }
}

@Composable
fun AppThemeContainer(
    theme: AppTheme,
    content: @Composable (ThemePalette) -> Unit
) {
    val palette = ThemeConfig.getPaletteFor(theme)

    // Smoothly animate core theme colors to avoid jarring snaps
    val animatedBg by animateColorAsState(targetValue = palette.background, animationSpec = tween(durationMillis = 500))
    val animatedSurface by animateColorAsState(targetValue = palette.surface, animationSpec = tween(durationMillis = 500))
    val animatedBorder by animateColorAsState(targetValue = palette.surfaceBorder, animationSpec = tween(durationMillis = 500))
    val animatedPrimary by animateColorAsState(targetValue = palette.primary, animationSpec = tween(durationMillis = 500))
    val animatedOnPrimary by animateColorAsState(targetValue = palette.onPrimary, animationSpec = tween(durationMillis = 500))
    val animatedTextPrimary by animateColorAsState(targetValue = palette.textPrimary, animationSpec = tween(durationMillis = 500))
    val animatedTextSecondary by animateColorAsState(targetValue = palette.textSecondary, animationSpec = tween(durationMillis = 500))
    val animatedInputBg by animateColorAsState(targetValue = palette.inputBackground, animationSpec = tween(durationMillis = 500))
    val animatedAccent by animateColorAsState(targetValue = palette.accent, animationSpec = tween(durationMillis = 500))

    val animatedPalette = palette.copy(
        background = animatedBg,
        surface = animatedSurface,
        surfaceBorder = animatedBorder,
        primary = animatedPrimary,
        onPrimary = animatedOnPrimary,
        textPrimary = animatedTextPrimary,
        textSecondary = animatedTextSecondary,
        inputBackground = animatedInputBg,
        accent = animatedAccent
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (theme == AppTheme.GLASSMORPHISM) {
                    Modifier.drawBehind {
                        // Base obsidian dark slate background
                        drawRect(color = Color(0xFF0F172A))

                        // Purple ambient blob (top-left / -top-24 -left-24 equivalent)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF9333EA).copy(alpha = 0.30f), Color.Transparent),
                                center = Offset(size.width * -0.1f, size.height * -0.1f),
                                radius = size.width * 0.8f
                            ),
                            radius = size.width * 0.8f,
                            center = Offset(size.width * -0.1f, size.height * -0.1f)
                        )

                        // Blue ambient blob (middle-right / top-1/2 -right-20 equivalent)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF3B82F6).copy(alpha = 0.20f), Color.Transparent),
                                center = Offset(size.width * 1.1f, size.height * 0.5f),
                                radius = size.width * 0.9f
                            ),
                            radius = size.width * 0.9f,
                            center = Offset(size.width * 1.1f, size.height * 0.5f)
                        )

                        // Emerald ambient blob (bottom-left-center / -bottom-16 left-1/3 equivalent)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF10B981).copy(alpha = 0.20f), Color.Transparent),
                                center = Offset(size.width * 0.33f, size.height * 1.1f),
                                radius = size.width * 0.8f
                            ),
                            radius = size.width * 0.8f,
                            center = Offset(size.width * 0.33f, size.height * 1.1f)
                        )
                    }
                } else {
                    Modifier.background(animatedBg)
                }
            )
    ) {
        content(animatedPalette)
    }
}
