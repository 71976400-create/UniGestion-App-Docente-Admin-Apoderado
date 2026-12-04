package pe.edu.unigestion.app_apoderado.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * LogoUniGestionApoderado:
 * Dos figuras humanas estilizadas protegidas por un lazo envolvente de acompañamiento (Ámbar Sunset #F59E0B).
 */
@Composable
fun LogoUniGestionApoderado(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    primaryColor: Color = Color(0xFFF59E0B),
    accentColor: Color = Color(0xFFFFB547)
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Arco protector / lazo de acompañamiento familiar
        drawArc(
            color = primaryColor,
            startAngle = 150f,
            sweepAngle = 240f,
            useCenter = false,
            style = Stroke(width = w * 0.065f, cap = StrokeCap.Round)
        )

        // Figura humana 1 (Apoderado / Tutor)
        drawCircle(
            color = accentColor,
            radius = w * 0.095f,
            center = Offset(w * 0.38f, h * 0.36f)
        )
        // Figura humana 2 (Estudiante acompañado)
        drawCircle(
            color = primaryColor,
            radius = w * 0.08f,
            center = Offset(w * 0.63f, h * 0.42f)
        )

        // Lazo inferior de unión familiar
        val embracePath = Path().apply {
            moveTo(w * 0.22f, h * 0.66f)
            quadraticTo(w * 0.38f, h * 0.48f, w * 0.52f, h * 0.62f)
            quadraticTo(w * 0.65f, h * 0.50f, w * 0.78f, h * 0.66f)
        }
        drawPath(
            path = embracePath,
            color = accentColor,
            style = Stroke(width = w * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
