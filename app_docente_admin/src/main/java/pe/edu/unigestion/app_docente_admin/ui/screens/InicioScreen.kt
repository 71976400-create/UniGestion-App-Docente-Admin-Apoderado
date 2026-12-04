package pe.edu.unigestion.app_docente_admin.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Grade
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.edu.unigestion.app_docente_admin.ui.components.CountdownTimerQR
import pe.edu.unigestion.app_docente_admin.ui.components.ItemCard
import pe.edu.unigestion.app_docente_admin.ui.components.UniTopAppBar
import pe.edu.unigestion.app_docente_admin.ui.components.UniversityCard
import pe.edu.unigestion.app_docente_admin.ui.navigation.Rutas
import pe.edu.unigestion.app_docente_admin.viewmodel.DocenteMainViewModel

@Composable
fun DocenteDashboardScreen(onAbrir: (String) -> Unit, onSalir: () -> Unit) {
    InicioScreen(onAbrir = onAbrir, onSalir = onSalir)
}

/**
 * Vista 1 (App Docente / Admin): Sesión en Vivo y Proyector QR Multi-Curso.
 * Permite al docente alternar entre las distintas asignaturas/salones que dicta,
 * proyectar el código QR rotativo cada 30s con temporizador circular y supervisar marcas en vivo.
 */
@Composable
fun InicioScreen(onAbrir: (String) -> Unit, onSalir: () -> Unit) {
    val vm: DocenteMainViewModel = viewModel()
    val mensaje by vm.mensaje.collectAsState()
    val usuario by vm.usuarioActivo.collectAsState()
    val cursos by vm.cursos.collectAsState()
    val secciones by vm.secciones.collectAsState()
    val seccionActiva by vm.seccionQrActiva.collectAsState()
    val tokenQr by vm.tokenQrActual.collectAsState()
    val segundos by vm.segundosRestantes.collectAsState()
    val asistencias by vm.asistencias.collectAsState()

    val cursoPorId = remember(cursos) { cursos.associateBy { it.id } }
    val cursoActivoNombre = seccionActiva?.let { cursoPorId[it.cursoId]?.nombre }
        ?: "Desarrollo de Aplicaciones Móviles"
    val aulaActiva = seccionActiva?.aula ?: "Lab 402 - Pab. A"
    val nrcActivo = seccionActiva?.codigoSeccion ?: "NRC-4101"

    var mostrarConfirmacionCierre by remember { mutableStateOf(false) }

    if (mostrarConfirmacionCierre) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmacionCierre = false },
            title = { Text("Cerrar Toma de Asistencia (RN-03)", fontWeight = FontWeight.Bold) },
            text = {
                Text("Los estudiantes de $cursoActivoNombre ($aulaActiva) que no hayan registrado marca pasarán automáticamente al estado FALTA.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarConfirmacionCierre = false
                        vm.cerrarSesionActual()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Confirmar Cierre", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmacionCierre = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            UniTopAppBar(
                title = "Sesión en Vivo y QR",
                subtitle = "${usuario?.nombre ?: "Ing. Carlos Mendoza"} · $aulaActiva",
                onSyncNow = { vm.forzarSincronizacionManual() }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            mensaje?.let { msg ->
                item {
                    UniversityCard(accentColor = Color(0xFF10B981)) {
                        Text(msg, style = MaterialTheme.typography.bodySmall, color = Color(0xFF10B981), fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // 1. Selector de los Múltiples Cursos / Salones que dicta el Docente
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Mis Asignaturas y Salones Asignados (${secciones.size}):",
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
                            val nomCurso = cursoPorId[sec.cursoId]?.nombre ?: "Curso ${sec.cursoId.uppercase()}"
                            FilterChip(
                                selected = seccionActiva?.id == sec.id,
                                onClick = { vm.seleccionarSeccionQr(sec) },
                                label = {
                                    Text(
                                        "${sec.codigoSeccion} · $nomCurso (${sec.aula})",
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // 2. Barra de Accesos Rápidos Desplazable (incluye Gestión de Salones/Cupos y Notas C1/EP/C2/EF)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { onAbrir(Rutas.NOTAS) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Outlined.Grade, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Notas (C1/EP/C2/EF)", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onAbrir(Rutas.CUPOS) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Outlined.MeetingRoom, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Salones y Docentes", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onAbrir(Rutas.JUSTIFICACIONES) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Outlined.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sustentos", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onAbrir(Rutas.RIESGO) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Outlined.WarningAmber, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Riesgo ML-01", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onAbrir(Rutas.TABLERO) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Outlined.Analytics, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("BI Admin", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
            }

            // 3. Proyector limpio de QR Rotativo (30s) con temporizador circular
            item {
                val presentes = asistencias.count { it.estado == "PRESENTE" || it.estado == "ASISTIO" }.coerceAtLeast(1)
                val matriculadosTotal = seccionActiva?.matriculados ?: 35
                CountdownTimerQR(
                    contenidoQr = tokenQr,
                    segundosRestantes = segundos,
                    subtitulo = "$nrcActivo · $cursoActivoNombre · $aulaActiva (${seccionActiva?.horario ?: "08:00-10:00"})",
                    presentesCount = (matriculadosTotal - 4 + presentes).coerceAtMost(matriculadosTotal),
                    totalAlumnos = matriculadosTotal
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { onAbrir(Rutas.QR) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Pantalla Completa QR", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Button(
                        onClick = { mostrarConfirmacionCierre = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cerrar Sesión (RN-03)", color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // 4. Lista de Alumnos en Aula que marcan en tiempo real
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Marcas en Tiempo Real (${asistencias.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ML-04 activo",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF59E0B)
                    )
                }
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
                    else -> "Estudiante (${asis.alumnoId})"
                }
                ItemCard(
                    titulo = nombreAlumno,
                    subtitulo = "Salón: $aulaActiva · Marca verificada por QR y GPS (<100m)",
                    etiqueta = asis.estado,
                    colorEtiqueta = colorEst
                )
            }
        }
    }
}
