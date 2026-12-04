package pe.edu.unigestion.app_apoderado.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.QrCode2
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
import pe.edu.unigestion.app_apoderado.data.local.PensionEntity
import pe.edu.unigestion.app_apoderado.ui.components.QRDisplayView
import pe.edu.unigestion.app_apoderado.ui.components.UniTopAppBar
import pe.edu.unigestion.app_apoderado.ui.components.UniversityCard
import pe.edu.unigestion.app_apoderado.viewmodel.ApoderadoMainViewModel

@Composable
fun PensionesScreen(onVolver: () -> Unit) {
    val vm: ApoderadoMainViewModel = viewModel()
    val pensiones by vm.pensiones.collectAsState()
    val mensaje by vm.mensaje.collectAsState()
    val conectado by vm.conectado.collectAsState()
    val pendientes by vm.pendientesSync.collectAsState()

    var pensionParaQr by remember { mutableStateOf<PensionEntity?>(null) }
    val vouchers by vm.vouchers.collectAsState()
    var pensionVoucherDestino by remember { mutableStateOf<String?>(null) }

    // Selector real de foto/PDF del voucher desde la galería o archivos del dispositivo
    val voucherPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val destino = pensionVoucherDestino
        if (uri != null && destino != null) vm.adjuntarVoucher(destino, uri.toString())
        pensionVoucherDestino = null
    }

    // Pasarela modal con QR hacia Banco Andino
    pensionParaQr?.let { pen ->
        val qrPayload = "BANCO_ANDINO|UNIGESTION|CUOTA:${pen.id}|PERIODO:${pen.periodo}|MONTO:${pen.monto}|EST:2026-104512"
        AlertDialog(
            onDismissRequest = { pensionParaQr = null },
            title = {
                Text(
                    "Pasarela QR · Banco Andino",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Cuota ${pen.periodo} · Monto: S/ ${String.format("%.2f", pen.monto)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    QRDisplayView(
                        contenidoQr = qrPayload,
                        subtitulo = "Código de recaudación conciliable con el Core Bancario Banco Andino"
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.pagarPension(pen.id)
                        pensionParaQr = null
                    }
                ) {
                    Text("Confirmar Pago y Conciliar")
                }
            },
            dismissButton = {
                TextButton(onClick = { pensionParaQr = null }) {
                    Text("Cerrar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            UniTopAppBar(
                title = "Caja y Pago de Pensiones",
                subtitle = "Vista 4 · Estado de cuenta y pasarela QR Banco Andino",
                conectado = conectado,
                pendientesCount = pendientes,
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
                    Text(text = msg, color = Color(0xFF10B981), fontWeight = FontWeight.SemiBold)
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(pensiones, key = { it.id }) { pen ->
                    val pagada = pen.estado.equals("PAGADA", ignoreCase = true)
                    val colorEstado = if (pagada) Color(0xFF10B981) else Color(0xFFF59E0B)

                    UniversityCard(accentColor = colorEstado) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "RECAUDACIÓN BANCO ANDINO · MATEO QUISPE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "Cuota Periodo ${pen.periodo}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Vencimiento: ${pen.vencimiento}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "S/ ${String.format("%.2f", pen.monto)}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colorEstado
                                )
                                Surface(
                                    color = colorEstado.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = pen.estado.uppercase(),
                                        color = colorEstado,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        pen.nroOperacionBanco?.let { op ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Operación Conciliada Banco Andino: $op",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF10B981)
                            )
                        }

                        vouchers[pen.id]?.let { uri ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "📎 Voucher adjunto: ${uri.substringAfterLast('/')}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                pensionVoucherDestino = pen.id
                                voucherPicker.launch("*/*")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Outlined.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (vouchers.containsKey(pen.id)) "Cambiar Voucher / Constancia" else "Adjuntar Foto o PDF del Voucher",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (!pagada) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { pensionParaQr = pen },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Outlined.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Abrir Pasarela QR Banco Andino", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
