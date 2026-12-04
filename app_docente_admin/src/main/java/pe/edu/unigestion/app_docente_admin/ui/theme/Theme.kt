package pe.edu.unigestion.app_docente_admin.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

object DocenteThemeState {
    var isDark by mutableStateOf(false)
    fun toggle() {
        isDark = !isDark
    }
}

private val EsquemaOscuro = darkColorScheme(
    primary = AzulCobalto,
    onPrimary = Color.White,
    primaryContainer = ContenedorAzulOscuro,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = AcentoVerde,
    onSecondary = Color(0xFF042F1E),
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = Color(0xFFD1FAE5),
    tertiary = AcentoAmbar,
    error = AlertaCoral,
    errorContainer = Color(0xFF451218),
    onErrorContainer = Color(0xFFFEE2E2),
    background = Fondo,
    surface = Panel,
    surfaceVariant = PanelElevado,
    onBackground = Tinta,
    onSurface = Tinta,
    onSurfaceVariant = TintaSecundaria,
    outline = BordeOscuro,
    outlineVariant = BordeOscuro
)

private val EsquemaClaro = lightColorScheme(
    primary = AzulCobalto,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = AcentoVerde,
    onSecondary = Color.White,
    tertiary = AcentoAmbar,
    error = AlertaCoral,
    background = FondoClaro,
    surface = SuperficieClara,
    surfaceVariant = Color(0xFFF1F5F9),
    onBackground = TintaOscura,
    onSurface = TintaOscura,
    onSurfaceVariant = TintaSecundariaOscura,
    outline = BordeClaro,
    outlineVariant = BordeClaro
)

@Composable
fun DocenteTheme(
    darkTheme: Boolean = DocenteThemeState.isDark,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
