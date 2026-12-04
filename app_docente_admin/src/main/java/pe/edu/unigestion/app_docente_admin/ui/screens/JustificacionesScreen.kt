package pe.edu.unigestion.app_docente_admin.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.edu.unigestion.app_docente_admin.local.JustificacionEntity
import pe.edu.unigestion.app_docente_admin.ui.components.EmptyStateView
import pe.edu.unigestion.app_docente_admin.ui.components.ItemCard
import pe.edu.unigestion.app_docente_admin.ui.components.UniTopAppBar
import pe.edu.unigestion.app_docente_admin.ui.components.UniversityCard
import pe.edu.unigestion.app_docente_admin.viewmodel.DocenteMainViewModel

/**
 * Vista 3 (App Docente / Admin): Bandeja de Justificaciones Documentadas.
 * Revisión de solicitudes con visor limpio de comprobantes adjuntos, carga de acta/resolución
 * y botones de aprobación/rechazo (RN-02).
 */
@Composable
fun JustificacionesScreen(onVolver: () -> Unit) {
    val vm: DocenteMainViewModel = viewModel()
    val justificaciones by vm.justificaciones.collectAsState()
    val mensaje by vm.mensaje.collectAsState()

    var comprobanteEnVisor by remember { mutableStateOf<JustificacionEntity?>(null) }
    var actaAdjuntaUri by remember { mutableStateOf<String?>(null) }

    val resolutionPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            actaAdjuntaUri = uri.toString()
        }
    }

    // Visor limpio de comprobante médico / documentario adjunto
    comprobanteEnVisor?.let { just ->
        AlertDialog(
            onDismissRequest = { comprobanteEnVisor = null },
            title = {
                Text("Visor de Comprobante y Resolución", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("DOCUMENTO SUSTENTATORIO DEL ESTUDIANTE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text("Archivo: ${just.evidenciaUrl.substringAfterLast('/')}", fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text("Asistencia ID: ${just.asistenciaId}", style = MaterialTheme.typography.bodySmall)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                            Text("Motivo declarado:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text(just.motivo, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    OutlinedButton(
                        onClick = { resolutionPicker.launch("*/*") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (actaAdjuntaUri == null) "Adjuntar Foto/PDF de Resolución Docente"
                            else "Adjunto: ${actaAdjuntaUri!!.substringAfterLast('/')}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        "Regla RN-02: Al aprobar este sustento, la falta pasa a JUSTIFICADA y se descuenta inmediatamente del porcentaje de inasistencias del alumno.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                if (just.estado == "PENDIENTE") {
                    Button(
                        onClick = {
                            vm.resolverJustificacion(just.id, true)
                            comprobanteEnVisor = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                    ) {
                        Text("Aprobar Justificación", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                } else {
                    TextButton(onClick = { comprobanteEnVisor = null }) { Text("Cerrar") }
                }
            },
            dismissButton = {
                if (just.estado == "PENDIENTE") {
                    OutlinedButton(onClick = { comprobanteEnVisor = null }) { Text("Cerrar Visor") }
                }
            }
        )
    }

    Scaffold(
        topBar = {
            UniTopAppBar(
                title = "Bandeja de Justificaciones",
                subtitle = "RN-02: Revisión de sustentos y actualización del semáforo",
                onBack = onVolver,
                onSyncNow = { vm.forzarSincronizacionManual() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            mensaje?.let { msg ->
                UniversityCard(accentColor = Color(0xFF10B981)) {
                    Text(text = msg, color = Color(0xFF10B981), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
            }

            if (justificaciones.isEmpty()) {
                EmptyStateView(mensaje = "No hay solicitudes de justificación en bandeja")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(justificaciones, key = { it.id }) { just ->
                        val colorEstado = when (just.estado) {
                            "APROBADA" -> Color(0xFF10B981)
                            "RECHAZADA" -> Color(0xFFEF4444)
                            else -> Color(0xFFF59E0B)
                        }

                        ItemCard(
                            titulo = "Solicitud #${just.id.uppercase()} · Asistencia ${just.asistenciaId}",
                            subtitulo = "Motivo: ${just.motivo}\nEvidencia: ${just.evidenciaUrl.substringAfterLast('/')}",
                            etiqueta = just.estado,
                            colorEtiqueta = colorEstado
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { comprobanteEnVisor = just },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Abrir Documento Adjunto / Adjuntar Acta", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                if (just.estado == "PENDIENTE") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { vm.resolverJustificacion(just.id, true) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Aprobar Sustento", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                                        }
                                        OutlinedButton(
                                            onClick = { vm.resolverJustificacion(just.id, false) },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Rechazar", color = Color(0xFFEF4444), maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
