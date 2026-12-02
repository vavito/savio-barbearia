package br.com.saviobarbearia.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.saviobarbearia.R

private val BarbeariaColors = lightColorScheme(
    primary = Color(0xFF185AC0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6EEFC),
    onPrimaryContainer = Color(0xFF185AC0),
    background = Color(0xFFF4F6F8),
    onBackground = Color(0xFF172B3A),
    surface = Color.White,
    onSurface = Color(0xFF172B3A),
    surfaceVariant = Color(0xFFF4F6F8),
    onSurfaceVariant = Color(0xFF536574),
    outline = Color(0xFF536574),
    outlineVariant = Color(0xFFD8E0E7),
    secondary = Color(0xFF536574),
    secondaryContainer = Color(0xFFE6EEFC),
    onSecondaryContainer = Color(0xFF185AC0),
    error = Color(0xFF9C3D30),
    errorContainer = Color(0xFFFFF0EB),
    onErrorContainer = Color(0xFF9C3D30),
)

object BarbeariaSpacing {
    val compact = 4.dp
    val section = 12.dp
    val screenHorizontal = 20.dp
}

private val BarbeariaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
)

@OptIn(ExperimentalTextApi::class)
private val Inter = FontFamily(
    listOf(FontWeight.Normal, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
        Font(
            R.font.inter_variable,
            weight = weight,
            variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
        )
    },
)

private fun interStyle(size: Int, weight: FontWeight) = TextStyle(
    fontFamily = Inter,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (size * 1.35f).sp,
)

private val BarbeariaTypography = Typography(
    headlineMedium = interStyle(28, FontWeight.Bold),
    titleLarge = interStyle(22, FontWeight.SemiBold),
    titleMedium = interStyle(16, FontWeight.SemiBold),
    bodyLarge = interStyle(16, FontWeight.Normal),
    bodyMedium = interStyle(14, FontWeight.Normal),
    bodySmall = interStyle(12, FontWeight.Normal),
    labelLarge = interStyle(13, FontWeight.SemiBold),
    labelSmall = interStyle(11, FontWeight.SemiBold),
)

@Composable
fun BarbeariaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BarbeariaColors,
        typography = BarbeariaTypography,
        shapes = BarbeariaShapes,
        content = content,
    )
}
