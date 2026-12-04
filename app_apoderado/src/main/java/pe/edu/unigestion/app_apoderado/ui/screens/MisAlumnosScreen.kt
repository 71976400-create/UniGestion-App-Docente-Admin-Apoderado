package pe.edu.unigestion.app_apoderado.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.edu.unigestion.app_apoderado.ui.components.UniTopAppBar
import pe.edu.unigestion.app_apoderado.ui.components.UniversityCard
import pe.edu.unigestion.app_apoderado.viewmodel.ApoderadoMainViewModel

@Composable
fun MisAlumnosScreen(onVolver: () -> Unit) {
    val vm: ApoderadoMainViewModel = viewModel()
    val apoderados by vm.apoderados.collectAsState()
    val conectado by vm.conectado.collectAsState()
    val pendientes by vm.pendientesSync.collectAsState()

    Scaffold(
        topBar = {
            UniTopAppBar(
                title = "Estudiantes Vinculados (RN-06)",
                subtitle = "Autorización institucional de consulta familiar",
                conectado = conectado,
                pendientesCount = pendientes,
                onBack = onVolver,
                onSyncNow = { vm.forzarSincronizacionManual() }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(apoderados, key = { it.id }) { apo ->
                val color = if (apo.autorizado) Color(0xFF10B981) else Color(0xFFF59E0B)
                UniversityCard(accentColor = color) {
                    Text(
                        text = if (apo.alumnoId == "u1") "Mateo Quispe Vargas (u1)" else "Estudiante ID: ${apo.alumnoId}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (apo.autorizado)
                            "✓ Autorización RN-06 activa y firmada por el estudiante e institución"
                        else
                            "Autorización pendiente de validación",
                        style = MaterialTheme.typography.bodySmall,
                        color = color,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
