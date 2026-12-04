package pe.edu.unigestion.app_docente_admin.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * LogoUniGestionDocente:
 * Escudo institucional con matriz de verificación QR y nodo analítico ML-01 (Azul Cobalto #2563EB).
 */
@Composable
fun LogoUniGestionDocente(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    primaryColor: Color = Color(0xFF2563EB),
    accentColor: Color = Color(0xFF5AA9FF)
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Escudo institucional moderno
        val shield = Path().apply {
            moveTo(w * 0.50f, h * 0.10f)
            lineTo(w * 0.84f, h * 0.22f)
            lineTo(w * 0.84f, h * 0.52f)
            quadraticTo(w * 0.84f, h * 0.78f, w * 0.50f, h * 0.90f)
            quadraticTo(w * 0.16f, h * 0.78f, w * 0.16f, h * 0.52f)
            lineTo(w * 0.16f, h * 0.22f)
            close()
        }
        drawPath(path = shield, color = primaryColor.copy(alpha = 0.25f))
        drawPath(
            path = shield,
            color = accentColor,
            style = Stroke(width = w * 0.055f, join = StrokeJoin.Round)
        )

        // Matriz de verificación 2x2 interna (QR / Acta Docente)
        val cell = w * 0.11f
        val startX = w * 0.34f
        val startY = h * 0.31f
        drawRoundRect(
            color = accentColor,
            topLeft = Offset(startX, startY),
            size = Size(cell, cell),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = primaryColor,
            topLeft = Offset(startX + cell * 1.45f, startY),
            size = Size(cell, cell),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = primaryColor,
            topLeft = Offset(startX, startY + cell * 1.45f),
            size = Size(cell, cell),
            cornerRadius = CornerRadius(3f, 3f)
        )

        // Nodo analítico y trazo de verificación ML-01
        val check = Path().apply {
            moveTo(w * 0.44f, h * 0.64f)
            lineTo(w * 0.52f, h * 0.72f)
            lineTo(w * 0.70f, h * 0.52f)
        }
        drawPath(
            path = check,
            color = Color(0xFF10B981),
            style = Stroke(width = w * 0.06f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
