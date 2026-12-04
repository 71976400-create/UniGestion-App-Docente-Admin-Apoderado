package pe.edu.unigestion.app_docente_admin.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.edu.unigestion.app_docente_admin.ui.components.UniTopAppBar
import pe.edu.unigestion.app_docente_admin.viewmodel.DocenteMainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MorosidadScreen(onVolver: () -> Unit) {
    val vm: DocenteMainViewModel = viewModel()
    val pensiones by vm.pensiones.collectAsState()

    Scaffold(
        topBar = {
            UniTopAppBar(
                title = "Recaudación, Conciliación & Morosidad",
                subtitle = "RN-04 / RN-08 · Conciliación diaria con Banco Andino & ML-03",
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
            // Tarjeta de Conciliación Diaria con Banco Andino (Demo Nivel 2 del HTML)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Conciliación Hoy con Núcleo Banco Andino",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "S/ 48,750 recaudados · 75 pensiones confirmadas",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("• Pagos por QR: 41", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("• Código en Banco Andino: 34", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF3DDC97).copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "✓ Conciliado con el banco (RN-08: El banco solo recibe pagos, nunca notas ni asistencia)",
                                color = Color(0xFF1B7A3D),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }

            // Tarjeta de Pronóstico de Recaudación ML-03
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "ML-03 · Pronóstico de Recaudación Semanal (Serie de Tiempo)",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Algoritmo: Promedio móvil y regresión · Métrica MAPE: 2.18 %",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text("• Semana 1 (Vencimiento): S/ 139,800 previstos (Real: S/ 142,500)", fontSize = 12.sp)
                        Text("• Semana 2 (Quincena): S/ 88,100 previstos (Real: S/ 86,400)", fontSize = 12.sp)
                        Text("• Pensiones al día en el ciclo: 86 % (▲ 9 pp con pago en línea)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            item {
                Text(
                    text = "Estado de Pensiones Registradas en Room (${pensiones.size}):",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(pensiones, key = { it.id }) { pen ->
                val colorEstado = when (pen.estado) {
                    "PAGADA" -> Color(0xFF3DDC97)
                    "VENCIDA" -> Color(0xFFFF6B5E)
                    else -> Color(0xFFFFB547)
                }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Alumno: ${pen.alumnoId} · ${pen.periodo}",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colorEstado.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = pen.estado,
                                    color = colorEstado,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Monto: S/ ${"%.2f".format(pen.monto)} · Vencimiento: ${pen.vencimiento}", fontSize = 12.5.sp)
                        if (pen.nroOperacionBanco != null) {
                            Text(
                                text = "Confirmación Banco Andino: ${pen.nroOperacionBanco}",
                                fontSize = 11.5.sp,
                                color = Color(0xFF3DDC97),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
