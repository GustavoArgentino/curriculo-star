package br.com.curriculostar.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val upplyScheme = lightColorScheme(
	primary = UpplyPurple,
	onPrimary = White,
	primaryContainer = PurpleContainer,
	onPrimaryContainer = DarkUpplyPurple,
	inversePrimary = InversePurple,
	secondary = SecondaryLilac,
	onSecondary = White,
	secondaryContainer = LilacContainer,
	onSecondaryContainer = OnLilacContainer,
	tertiary = Amber,
	onTertiary = White,
	tertiaryContainer = AmberContainer,
	onTertiaryContainer = OnAmberContainer,
	background = White,
	onBackground = DarkUpplyPurple,
	surface = White,
	onSurface = DarkUpplyPurple,
	surfaceVariant = SurfaceVariant,
	onSurfaceVariant = SecondaryText,
	surfaceTint = UpplyPurple,
	surfaceBright = White,
	surfaceContainerLowest = White,
	surfaceContainerLow = LilacSurfaceLow,
	surfaceContainer = LilacSurface,
	surfaceContainerHigh = LilacSurfaceHigh,
	surfaceContainerHighest = LilacSurfaceHighest,
	outline = Outline,
	outlineVariant = SoftOutline,
)

@Composable
fun CurriculoStarTheme(content: @Composable () -> Unit) {
	MaterialTheme(colorScheme = upplyScheme, content = content)
}
