package br.com.curriculostar.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val lightScheme = lightColorScheme(
	primary = LightPurple,
	primaryContainer = LightPurpleContainer,
	secondary = LightAmber,
	secondaryContainer = LightAmberContainer,
)

private val darkScheme = darkColorScheme(
	primary = DarkPurple,
	primaryContainer = DarkPurpleContainer,
	secondary = DarkAmber,
	secondaryContainer = DarkAmberContainer,
)

@Composable
fun CurriculoStarTheme(
	dark: Boolean = isSystemInDarkTheme(),
	content: @Composable () -> Unit,
) {
	val colors = when {
		Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
			val context = LocalContext.current
			if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
		}
		dark -> darkScheme
		else -> lightScheme
	}
	MaterialTheme(colorScheme = colors, content = content)
}
