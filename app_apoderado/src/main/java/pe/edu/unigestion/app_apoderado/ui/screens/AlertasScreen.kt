package pe.edu.unigestion.app_apoderado.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import pe.edu.unigestion.app_apoderado.ui.components.ItemCard
import pe.edu.unigestion.app_apoderado.ui.components.UniTopAppBar

@Composable
fun AlertasScreen(onVolver: () -> Unit) {
    Scaffold(
        topBar = {
            UniTopAppBar(
                title = "Alertas de Inasistencias y Riesgo",
                subtitle = "Notificaciones automáticas al 10%, 15% y ML-01",
                onBack = onVolver
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ItemCard(
                    titulo = "⚠ Alerta del 15% de Inasistencias · Base de Datos Avanzada",
                    subtitulo = "Su hijo registra 3 faltas de 20 sesiones dictadas (15.0%). Le queda 1 falta antes de alcanzar el límite del 20% que desaprueba el curso.",
                    etiqueta = "15% (ÁMBAR)",
                    colorEtiqueta = Color(0xFFFFB547)
                )
            }
            item {
                ItemCard(
                    titulo = "⚠ Advertencia del 10% de Inasistencias · Desarrollo de Aplicaciones Móviles",
                    subtitulo = "Su hijo alcanzó el 10.0% de inasistencias (1 falta de 10 sesiones). Se recomienda seguimiento preventivo.",
                    etiqueta = "10% (ÁMBAR)",
                    colorEtiqueta = Color(0xFFFFB547)
                )
            }
            item {
                ItemCard(
                    titulo = "🚨 Alerta Temprana ML-01 · Recomendación de Tutoría",
                    subtitulo = "El modelo predictivo identificó probabilidad alta (>60%) de riesgo académico. El docente programó tutoría de apoyo el jueves a las 18:00 en el Aula 402 (RN-07: medida de apoyo, nunca sanción).",
                    etiqueta = "TUTORÍA",
                    colorEtiqueta = Color(0xFFFF6B5E)
                )
            }
        }
    }
}
