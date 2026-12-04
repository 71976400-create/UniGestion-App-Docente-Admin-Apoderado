package pe.edu.unigestion.app_apoderado.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.edu.unigestion.app_apoderado.ui.components.AttendanceTrafficLight
import pe.edu.unigestion.app_apoderado.ui.components.UniTopAppBar
import pe.edu.unigestion.app_apoderado.viewmodel.ApoderadoMainViewModel

@Composable
fun InasistenciasScreen(onVolver: () -> Unit) {
    val vm: ApoderadoMainViewModel = viewModel()
    val cursos by vm.cursos.collectAsState()
    val asistencias by vm.asistencias.collectAsState()

    Scaffold(
        topBar = {
            UniTopAppBar(
                title = "Semáforo de Inasistencias",
                subtitle = "RN-02: Verde <10%, Ámbar 10%-20%, Rojo >20% (Desaprobado)",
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(cursos, key = { it.id }) { curso ->
                val asistenciasCurso = asistencias.filter { it.sesionId.startsWith(curso.id) }
                val dictadas = if (asistenciasCurso.isEmpty()) 12 else asistenciasCurso.size
                val faltas = asistenciasCurso.count { it.estado == "FALTA" }
                val pct = (faltas.toDouble() / dictadas) * 100.0
                val maxFaltas = (dictadas * 0.20).toInt()
                val restantes = (maxFaltas - faltas).coerceAtLeast(0)

                AttendanceTrafficLight(
                    cursoNombre = curso.nombre,
                    porcentajeInasistencia = pct,
                    faltasRestantes = restantes
                )
            }
        }
    }
}
