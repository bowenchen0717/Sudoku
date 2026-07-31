package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

enum class SudokuTheme(
    val displayName: String,
    val lightColors: ColorScheme,
    val darkColors: ColorScheme
) {
    CLASSIC(
        displayName = "Professional Polish",
        lightColors = lightColorScheme(
            primary = Color(0xFF8F4C38),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFF4DED6),
            onPrimaryContainer = Color(0xFF8F4C38),
            secondary = Color(0xFF77574E),
            onSecondary = Color.White,
            background = Color(0xFFFDF8F6),
            surface = Color.White,
            onBackground = Color(0xFF211A18),
            onSurface = Color(0xFF211A18),
            surfaceVariant = Color(0xFFF4DED6),
            onSurfaceVariant = Color(0xFF77574E),
            outline = Color(0xFFD8C2BB),
            outlineVariant = Color(0xFFD8C2BB),
            error = Color(0xFFBA1A1A)
        ),
        darkColors = darkColorScheme(
            primary = Color(0xFFF4B2A1),
            onPrimary = Color(0xFF561F11),
            primaryContainer = Color(0xFF723524),
            onPrimaryContainer = Color(0xFFF4DED6),
            secondary = Color(0xFFD8C2BB),
            onSecondary = Color(0xFF442B24),
            background = Color(0xFF1B120F),
            surface = Color(0xFF211A18),
            onBackground = Color(0xFFF5E0DB),
            onSurface = Color(0xFFF5E0DB),
            surfaceVariant = Color(0xFF3B2E2B),
            onSurfaceVariant = Color(0xFFD8C2BB),
            outline = Color(0xFF9F8D88),
            outlineVariant = Color(0xFF53433F),
            error = Color(0xFFFFB4AB)
        )
    ),

    WARM_ELEGANT(
        displayName = "Elegant Warm",
        lightColors = lightColorScheme(
            primary = Color(0xFF8D6E63),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFEFEBE9),
            onPrimaryContainer = Color(0xFF4E342E),
            secondary = Color(0xFF8F9779),
            onSecondary = Color.White,
            background = Color(0xFFFDFBF7),
            surface = Color(0xFFF5EFEB),
            onBackground = Color(0xFF3E2723),
            onSurface = Color(0xFF3E2723),
            error = Color(0xFFD32F2F)
        ),
        darkColors = darkColorScheme(
            primary = Color(0xFFD7CCC8),
            onPrimary = Color(0xFF4E342E),
            primaryContainer = Color(0xFF5D4037),
            onPrimaryContainer = Color(0xFFEFEBE9),
            secondary = Color(0xFFC5E1A5),
            onSecondary = Color(0xFF33691E),
            background = Color(0xFF1F1B18),
            surface = Color(0xFF2D2421),
            onBackground = Color(0xFFEFEBE9),
            onSurface = Color(0xFFEFEBE9),
            error = Color(0xFFEF9A9A)
        )
    ),

    COSMIC_PURPLE(
        displayName = "Cosmic Purple",
        lightColors = lightColorScheme(
            primary = Color(0xFF7E57C2),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFEDE7F6),
            onPrimaryContainer = Color(0xFF311B92),
            secondary = Color(0xFFEC407A),
            onSecondary = Color.White,
            background = Color(0xFFFAF8FF),
            surface = Color.White,
            onBackground = Color(0xFF1A0933),
            onSurface = Color(0xFF1A0933),
            error = Color(0xFFD81B60)
        ),
        darkColors = darkColorScheme(
            primary = Color(0xFFB39DDB),
            onPrimary = Color(0xFF311B92),
            primaryContainer = Color(0xFF512DA8),
            onPrimaryContainer = Color(0xFFEDE7F6),
            secondary = Color(0xFFF48FB1),
            onSecondary = Color(0xFF880E4F),
            background = Color(0xFF0F081D),
            surface = Color(0xFF1B122C),
            onBackground = Color(0xFFF3E5F5),
            onSurface = Color(0xFFF3E5F5),
            error = Color(0xFFF48FB1)
        )
    ),

    CYBERPUNK(
        displayName = "Cyberpunk",
        lightColors = lightColorScheme(
            primary = Color(0xFF00E5FF),
            onPrimary = Color.Black,
            primaryContainer = Color(0xFFE0F7FA),
            onPrimaryContainer = Color(0xFF006064),
            secondary = Color(0xFFFF007F),
            onSecondary = Color.White,
            background = Color(0xFFF0F4F8),
            surface = Color.White,
            onBackground = Color(0xFF0A192F),
            onSurface = Color(0xFF0A192F),
            error = Color(0xFFFF1744)
        ),
        darkColors = darkColorScheme(
            primary = Color(0xFF00E5FF),
            onPrimary = Color.Black,
            primaryContainer = Color(0xFF006064),
            onPrimaryContainer = Color(0xFFE0F7FA),
            secondary = Color(0xFFFF007F),
            onSecondary = Color.White,
            background = Color(0xFF050B14),
            surface = Color(0xFF0B192C),
            onBackground = Color(0xFFE2F1FF),
            onSurface = Color(0xFFE2F1FF),
            error = Color(0xFFFF1744)
        )
    ),

    NIGHT_OUT(
        displayName = "Eco Eye-Care",
        lightColors = lightColorScheme(
            primary = Color(0xFF2E7D32),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFE8F5E9),
            onPrimaryContainer = Color(0xFF1B5E20),
            secondary = Color(0xFF455A64),
            onSecondary = Color.White,
            background = Color(0xFFF4F7F5),
            surface = Color.White,
            onBackground = Color(0xFF263238),
            onSurface = Color(0xFF263238),
            error = Color(0xFFC62828)
        ),
        darkColors = darkColorScheme(
            primary = Color(0xFF81C784),
            onPrimary = Color(0xFF1B5E20),
            primaryContainer = Color(0xFF2E7D32),
            onPrimaryContainer = Color(0xFFE8F5E9),
            secondary = Color(0xFFB0BEC5),
            onSecondary = Color(0xFF37474F),
            background = Color(0xFF121412),
            surface = Color(0xFF1A1C1A),
            onBackground = Color(0xFFE8ECE9),
            onSurface = Color(0xFFE8ECE9),
            error = Color(0xFFEF9A9A)
        )
    )
}
