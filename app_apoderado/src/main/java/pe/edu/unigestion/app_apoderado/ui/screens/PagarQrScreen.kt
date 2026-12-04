package pe.edu.unigestion.app_apoderado.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.edu.unigestion.app_apoderado.ui.components.QRDisplayView
import pe.edu.unigestion.app_apoderado.ui.components.UniTopAppBar
import pe.edu.unigestion.app_apoderado.ui.components.UniversityCard
import pe.edu.unigestion.app_apoderado.viewmodel.ApoderadoMainViewModel

@Composable
fun PagarQrScreen(onVolver: () -> Unit) {
    val vm: ApoderadoMainViewModel = viewModel()
    val pensiones by vm.pensiones.collectAsState()
    val mensaje by vm.mensaje.collectAsState()
    val pendiente = pensiones.find { it.estado != "PAGADA" }

    Scaffold(
        topBar = {
            UniTopAppBar(
                title = "Pasarela QR · Banco Andino",
                subtitle = "RN-04/05: Solo envía código de recaudación y monto",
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            mensaje?.let { msg ->
                UniversityCard(accentColor = Color(0xFF10B981)) {
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                }
            }

            if (pendiente != null) {
                UniversityCard(accentColor = Color(0xFFF59E0B)) {
                    Text("VOUCHER PRELIMINAR DE RECAUDACIÓN", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Convenio #90482 · UniGestión Perú", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Estudiante: Mateo Quispe Vargas · Código: 2026-104512", style = MaterialTheme.typography.bodySmall)
                    Text("Periodo: ${pendiente.periodo} · Vencimiento: ${pendiente.vencimiento}", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Importe: S/ ${String.format("%.2f", pendiente.monto)}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFFB547)
                    )
                }

                QRDisplayView(
                    contenidoQr = "BANCO_ANDINO|CONV-90482|ALU-2026104512|PEN-${pendiente.id}|S/${pendiente.monto}",
                    subtitulo = "Privacidad RN-05: El banco jamás recibe notas ni asistencias."
                )

                Button(
                    onClick = { vm.pagarPension(pendiente.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text(
                        "Confirmar Pago desde Núcleo Banco Andino",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                UniversityCard(accentColor = Color(0xFF10B981)) {
                    Text(
                        "✓ Todas las pensiones del estudiante están PAGADAS",
                        color = Color(0xFF10B981),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Matrícula habilitada sin deuda vencida. Comprobante conciliado con Banco Andino.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
