package pe.edu.unigestion.app_apoderado.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.edu.unigestion.app_apoderado.ui.components.AttendanceTrafficLight
import pe.edu.unigestion.app_apoderado.ui.components.ConnectivityBanner
import pe.edu.unigestion.app_apoderado.ui.components.ItemCard
import pe.edu.unigestion.app_apoderado.ui.components.UniTopAppBar
import pe.edu.unigestion.app_apoderado.ui.components.UniversityCard
import pe.edu.unigestion.app_apoderado.ui.navigation.Rutas
import pe.edu.unigestion.app_apoderado.viewmodel.ApoderadoMainViewModel

private data class HijoVinculadoPerfil(
    val id: String,
    val iniciales: String,
    val nombreCompleto: String,
    val codigo: String,
    val carreraCiclo: String,
    val autorizado: Boolean,
    val promedio: Double,
    val avisoTutoria: String?
)

@Composable
fun ApoderadoDashboardScreen(onAbrir: (String) -> Unit, onSalir: () -> Unit) {
    InicioScreen(onAbrir = onAbrir, onSalir = onSalir)
}

@Composable
fun ApoderadoHomeScreen(onAbrir: (String) -> Unit, onSalir: () -> Unit) {
    InicioScreen(onAbrir = onAbrir, onSalir = onSalir)
}

@Composable
fun InicioScreen(onAbrir: (String) -> Unit, onSalir: () -> Unit) {
    val vm: ApoderadoMainViewModel = viewModel()
    val conectado by vm.conectado.collectAsState()
    val pendientes by vm.pendientesSync.collectAsState()
    val mensaje by vm.mensaje.collectAsState()
    val usuario by vm.usuarioActivo.collectAsState()
    val matriculas by vm.matriculas.collectAsState()
    val pensiones by vm.pensiones.collectAsState()

    val promedioMateo = remember(matriculas) {
        val notas = matriculas.mapNotNull { it.nota }
        if (notas.isEmpty()) 13.8 else notas.average()
    }

    val hijosVinculados = remember(promedioMateo) {
        listOf(
            HijoVinculadoPerfil(
                id = "u1",
                iniciales = "MQ",
                nombreCompleto = "Mateo Quispe Vargas",
                codigo = "2026-104512",
                carreraCiclo = "Ing. de Sistemas · 6.º Ciclo",
                autorizado = true,
                promedio = promedioMateo,
                avisoTutoria = "Convocado a tutoría académica en Ingeniería de Software II (Modelo ML-01)."
            ),
            HijoVinculadoPerfil(
                id = "u2",
                iniciales = "LQ",
                nombreCompleto = "Lucía Quispe Vargas",
                codigo = "2026-108920",
                carreraCiclo = "Arquitectura · 3.º Ciclo",
                autorizado = true,
                promedio = 16.4,
                avisoTutoria = null
            )
        )
    }

    var tabHijoIdx by remember { mutableIntStateOf(0) }
    val hijoActivo = hijosVinculados[tabHijoIdx]
    val pensionPendiente = pensiones.firstOrNull { it.estado != "PAGADA" } ?: pensiones.firstOrNull()

    Scaffold(
        topBar = {
            Column {
                UniTopAppBar(
                    title = "Perfil del Alumno Vinculado",
                    subtitle = "${usuario?.nombre ?: "Rosa Vargas"} · Acompañamiento RN-06",
                    conectado = conectado,
                    pendientesCount = pendientes,
                    onSyncNow = { vm.forzarSincronizacionManual() }
                )
                ConnectivityBanner(
                    conectado = conectado,
                    pendientesCount = pendientes,
                    onToggleModoOffline = { vm.alternarConectividad() },
                    onForzarSync = { vm.forzarSincronizacionManual() }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            mensaje?.let { msg ->
                UniversityCard(accentColor = Color(0xFF10B981)) {
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                }
            }

            // Selector superior tipo Tabs para alternar entre hijos vinculados (RN-06)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                TabRow(
                    selectedTabIndex = tabHijoIdx,
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    hijosVinculados.forEachIndexed { idx, hijo ->
                        Tab(
                            selected = tabHijoIdx == idx,
                            onClick = { tabHijoIdx = idx },
                            text = {
                                Text(
                                    text = "${hijo.nombreCompleto.substringBefore(" ")} · ${if (hijo.autorizado) "RN-06 ✓" else "Pend."}",
                                    fontWeight = if (tabHijoIdx == idx) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        )
                    }
                }
            }

            // Ficha de Desempeño del Hijo Seleccionado
            UniversityCard(accentColor = Color(0xFFF59E0B)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFD97706))))
                                .border(1.5.dp, Color(0xFFFFB547), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = hijoActivo.iniciales,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF1A1204)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                hijoActivo.nombreCompleto,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "${hijoActivo.codigo} · ${hijoActivo.carreraCiclo}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        color = Color(0xFFF59E0B).copy(alpha = 0.16f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.WorkspacePremium,
                                    contentDescription = null,
                                    tint = Color(0xFFFFB547),
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    String.format("%.1f", hijoActivo.promedio),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFFFB547)
                                )
                            }
                            Text("PROM. CICLO", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (hijoActivo.avisoTutoria != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = hijoActivo.avisoTutoria,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFF59E0B),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Vista rápida de Alertas Preventivas (10% y 15%)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Centro de Alertas Preventivas (10% y 15%)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { onAbrir(Rutas.ALERTAS) }) {
                    Text("Ver centro →")
                }
            }

            UniversityCard(
                accentColor = if (tabHijoIdx == 0) Color(0xFFF59E0B) else Color(0xFF10B981),
                onClick = { onAbrir(Rutas.ALERTAS) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = if (tabHijoIdx == 0) Color(0xFFF59E0B) else Color(0xFF10B981),
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (tabHijoIdx == 0)
                                "Alerta al 15% de inasistencias en Base de Datos Avanzada"
                            else
                                "Sin alertas de inasistencia activas (<10%)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (tabHijoIdx == 0) Color(0xFFF59E0B) else Color(0xFF10B981)
                        )
                        Text(
                            text = if (tabHijoIdx == 0)
                                "Queda 1 falta antes de superar el límite reglamentario del 20% (RN-02)."
                            else
                                "Lucía registra 96% de asistencia puntual en sus asignaturas del ciclo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Semáforo resumido de asistencias
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Semáforo de Inasistencias",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { onAbrir(Rutas.AVANCE) }) {
                    Text("Ver gráfico y notas →")
                }
            }

            if (tabHijoIdx == 0) {
                AttendanceTrafficLight(
                    cursoNombre = "Base de Datos Avanzada",
                    porcentajeInasistencia = 15.0,
                    faltasRestantes = 1,
                    onClick = { onAbrir(Rutas.INASISTENCIAS) }
                )
                AttendanceTrafficLight(
                    cursoNombre = "Ingeniería de Software II",
                    porcentajeInasistencia = 25.0,
                    faltasRestantes = 0,
                    onClick = { onAbrir(Rutas.INASISTENCIAS) }
                )
                AttendanceTrafficLight(
                    cursoNombre = "Desarrollo de Aplicaciones Móviles",
                    porcentajeInasistencia = 6.2,
                    faltasRestantes = 3,
                    onClick = { onAbrir(Rutas.INASISTENCIAS) }
                )
            } else {
                AttendanceTrafficLight(
                    cursoNombre = "Taller de Diseño Arquitectónico III",
                    porcentajeInasistencia = 4.0,
                    faltasRestantes = 4,
                    onClick = { onAbrir(Rutas.INASISTENCIAS) }
                )
                AttendanceTrafficLight(
                    cursoNombre = "Geometría Descriptiva",
                    porcentajeInasistencia = 0.0,
                    faltasRestantes = 5,
                    onClick = { onAbrir(Rutas.INASISTENCIAS) }
                )
            }

            // Caja / Pago de Pensiones · Banco Andino
            Text(
                "Caja y Pago de Pensiones · Banco Andino",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            pensionPendiente?.let { p ->
                val pagada = p.estado.equals("PAGADA", ignoreCase = true)
                UniversityCard(accentColor = if (pagada) Color(0xFF10B981) else Color(0xFFF59E0B)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "CÓDIGO DE RECAUDACIÓN · ${hijoActivo.codigo}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text("Cuota Periodo ${p.periodo}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Vencimiento: ${p.vencimiento}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            "S/ ${String.format("%.2f", p.monto)}",
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (pagada) Color(0xFF10B981) else Color(0xFFF59E0B)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onAbrir(Rutas.PENSIONES) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (pagada) "Ver Estado de Cuenta" else "Pagar con QR Banco Andino", fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(onClick = { onAbrir(Rutas.PAGAR) }) {
                            Text("Pasarela QR")
                        }
                    }
                }
            }

            ItemCard(
                titulo = "Avance y Asistencias por Asignatura",
                subtitulo = "Gráfico limpio de faltas acumuladas y calificaciones parciales 0–20.",
                etiqueta = "${matriculas.size} cursos",
                onClick = { onAbrir(Rutas.AVANCE) }
            )
        }
    }
}
