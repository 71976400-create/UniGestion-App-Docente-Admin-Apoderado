package pe.edu.unigestion.app_docente_admin.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.edu.unigestion.app_docente_admin.ui.components.CountdownTimerQR
import pe.edu.unigestion.app_docente_admin.ui.components.ItemCard
import pe.edu.unigestion.app_docente_admin.ui.components.UniTopAppBar
import pe.edu.unigestion.app_docente_admin.ui.components.UniversityCard
import pe.edu.unigestion.app_docente_admin.viewmodel.DocenteMainViewModel

@Composable
fun DocenteQRScreen(onVolver: () -> Unit) {
    QrAsistenciaScreen(onVolver = onVolver)
}

@Composable
fun QrAsistenciaScreen(onVolver: () -> Unit) {
    val vm: DocenteMainViewModel = viewModel()
    val cursos by vm.cursos.collectAsState()
    val secciones by vm.secciones.collectAsState()
    val seccionActiva by vm.seccionQrActiva.collectAsState()
    val tokenQr by vm.tokenQrActual.collectAsState()
    val segundos by vm.segundosRestantes.collectAsState()
    val asistencias by vm.asistencias.collectAsState()
    val mensaje by vm.mensaje.collectAsState()

    val cursoPorId = remember(cursos) { cursos.associateBy { it.id } }
    val cursoActivoNombre = seccionActiva?.let { cursoPorId[it.cursoId]?.nombre }
        ?: "Desarrollo de Aplicaciones Móviles"
    val aulaActiva = seccionActiva?.aula ?: "Lab 402 - Pab. A"
    val nrcActivo = seccionActiva?.codigoSeccion ?: "NRC-4101"

    var mostrarDialogoCierre by remember { mutableStateOf(false) }

    if (mostrarDialogoCierre) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoCierre = false },
            title = { Text("Confirmar Cierre de Sesión (RN-03)", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Al cerrar la toma de asistencia de $cursoActivoNombre ($aulaActiva), todos los alumnos matriculados que no hayan escaneado el QR vigente pasarán automáticamente al estado FALTA y se recalculará el semáforo del 20%."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialogoCierre = false
                        vm.cerrarSesionActual()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Sí, Cerrar y Marcar Faltas", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { mostrarDialogoCierre = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            UniTopAppBar(
                title = "Proyector QR Multi-Curso (30s)",
                subtitle = "$nrcActivo · $aulaActiva · Geofence <100m",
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Selector de Curso / Salón para proyectar el QR
            item {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Selecciona el Curso y Salón donde estás dictando:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        secciones.forEach { sec ->
                            val nom = cursoPorId[sec.cursoId]?.nombre ?: "Curso ${sec.cursoId.uppercase()}"
                            FilterChip(
                                selected = seccionActiva?.id == sec.id,
                                onClick = { vm.seleccionarSeccionQr(sec) },
                                label = { Text("${sec.codigoSeccion} · $nom (${sec.aula})", maxLines = 1) }
                            )
                        }
                    }
                }
            }

            item {
                val presentes = asistencias.count { it.estado == "PRESENTE" || it.estado == "ASISTIO" }.coerceAtLeast(1)
                val totalAlumnos = seccionActiva?.matriculados ?: 35
                CountdownTimerQR(
                    contenidoQr = tokenQr,
                    segundosRestantes = segundos,
                    subtitulo = "$nrcActivo · $cursoActivoNombre · $aulaActiva",
                    presentesCount = (totalAlumnos - 4 + presentes).coerceAtMost(totalAlumnos),
                    totalAlumnos = totalAlumnos
                )
            }

            item {
                UniversityCard(accentColor = Color(0xFFF59E0B)) {
                    Text(
                        "ML-04 · Isolation Forest (Asistencia Sospechosa)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF59E0B)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Detecta anomalías (marcas en el segundo 29/30 + borde de 96 m o varios alumnos desde un mismo dispositivo). Genera aviso al docente; NUNCA anula la marca automáticamente.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Button(
                    onClick = { mostrarDialogoCierre = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(
                        "Cerrar Toma de Asistencia (No marcados → FALTA)",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            mensaje?.let { msg ->
                item {
                    UniversityCard(accentColor = Color(0xFF10B981)) {
                        Text(msg, style = MaterialTheme.typography.bodySmall, color = Color(0xFF10B981))
                    }
                }
            }

            item {
                Text(
                    "Marcas Registradas en el Acta (${asistencias.size}):",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            items(asistencias, key = { it.id }) { asis ->
                val colorEst = when (asis.estado) {
                    "PRESENTE", "ASISTIO" -> Color(0xFF10B981)
                    "JUSTIFICADA", "JUSTIFICADO" -> Color(0xFFF59E0B)
                    else -> Color(0xFFEF4444)
                }
                val nombreAlumno = when (asis.alumnoId) {
                    "u1" -> "Mateo Quispe Vargas (u1)"
                    "u2" -> "Valeria Ramírez Soto (u2)"
                    "u3" -> "Diego Huamán Flores (u3)"
                    else -> "Alumno (${asis.alumnoId})"
                }
                ItemCard(
                    titulo = nombreAlumno,
                    subtitulo = "Salón: $aulaActiva · Sesion: ${asis.sesionId}",
                    etiqueta = asis.estado,
                    colorEtiqueta = colorEst
                )
            }
        }
    }
}
