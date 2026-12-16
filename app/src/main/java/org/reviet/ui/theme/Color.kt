package org.reviet.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val Rose80 = Color(0xFFFFB2BA)
val Mauve80 = Color(0xFFE5BDC1)
val Peach80 = Color(0xFFFFBFA3)

val Rose40 = Color(0xFF9E4352)
val Mauve40 = Color(0xFF76565B)
val Peach40 = Color(0xFF8C4F35)

val RosePastel = Color(0xFFFFD9DD)
val MauvePastel = Color(0xFFF6DDE0)
val PeachPastel = Color(0xFFFFDBCC)

val Blush = Color(0xFFFFF8F7)
val RoseTintedBlack = Color(0xFF181113)

val LightColors = lightColorScheme(
    primary = Rose40,
    onPrimary = Color.White,
    primaryContainer = RosePastel,
    onPrimaryContainer = Color(0xFF400A16),
    inversePrimary = Rose80,
    secondary = Mauve40,
    onSecondary = Color.White,
    secondaryContainer = MauvePastel,
    onSecondaryContainer = Color(0xFF2C1519),
    tertiary = Peach40,
    onTertiary = Color.White,
    tertiaryContainer = PeachPastel,
    onTertiaryContainer = Color(0xFF361001),
    background = Blush,
    onBackground = Color(0xFF22191A),
    surface = Blush,
    onSurface = Color(0xFF22191A),
    surfaceVariant = Color(0xFFF4DDDF),
    onSurfaceVariant = Color(0xFF524345),
    surfaceDim = Color(0xFFE7D6D7),
    surfaceBright = Blush,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFF0F0),
    surfaceContainer = Color(0xFFFCEAEA),
    surfaceContainerHigh = Color(0xFFF6E4E5),
    surfaceContainerHighest = Color(0xFFF0DEDF),
    inverseSurface = Color(0xFF382E2F),
    inverseOnSurface = Color(0xFFFEEDED),
    outline = Color(0xFF857374),
    outlineVariant = Color(0xFFD7C1C3),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
)

val DarkColors = darkColorScheme(
    primary = Rose80,
    onPrimary = Color(0xFF5F1426),
    primaryContainer = Color(0xFF6E3641),
    onPrimaryContainer = RosePastel,
    inversePrimary = Rose40,
    secondary = Mauve80,
    onSecondary = Color(0xFF43292D),
    secondaryContainer = Color(0xFF5C3F43),
    onSecondaryContainer = MauvePastel,
    tertiary = Peach80,
    onTertiary = Color(0xFF53220C),
    tertiaryContainer = Color(0xFF6F3721),
    onTertiaryContainer = PeachPastel,
    background = RoseTintedBlack,
    onBackground = Color(0xFFF0DEDF),
    surface = RoseTintedBlack,
    onSurface = Color(0xFFF0DEDF),
    surfaceVariant = Color(0xFF524345),
    onSurfaceVariant = Color(0xFFD7C1C3),
    surfaceDim = RoseTintedBlack,
    surfaceBright = Color(0xFF413738),
    surfaceContainerLowest = Color(0xFF120B0D),
    surfaceContainerLow = Color(0xFF21191B),
    surfaceContainer = Color(0xFF261D1F),
    surfaceContainerHigh = Color(0xFF31282A),
    surfaceContainerHighest = Color(0xFF3C3234),
    inverseSurface = Color(0xFFF0DEDF),
    inverseOnSurface = Color(0xFF382E2F),
    outline = Color(0xFF9F8C8E),
    outlineVariant = Color(0xFF524345),
    error = Color(0xFFFF897D),
    onError = Color(0xFF690005),
)