package pe.edu.unigestion.app_docente_admin.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.edu.unigestion.app_docente_admin.domain.ModeloRiesgoML01
import pe.edu.unigestion.app_docente_admin.ui.components.MLRiskCard
import pe.edu.unigestion.app_docente_admin.ui.components.UniTopAppBar
import pe.edu.unigestion.app_docente_admin.ui.components.UniversityCard
import pe.edu.unigestion.app_docente_admin.viewmodel.DocenteMainViewModel

@Composable
fun DocenteRiesgoScreen(onVolver: () -> Unit) {
    AlumnosRiesgoScreen(onVolver = onVolver)
}

@Composable
fun AlumnosRiesgoScreen(onVolver: () -> Unit) {
    val vm: DocenteMainViewModel = viewModel()
    val riesgos by vm.riesgos.collectAsState()
    val mensaje by vm.mensaje.collectAsState()
    val conectado by vm.conectado.collectAsState()
    val pendientes by vm.pendientesSync.collectAsState()

    var filtroNivel by remember { mutableStateOf("Todos") }
    var simInasistencia by remember { mutableFloatStateOf(18f) }
    var simNota by remember { mutableFloatStateOf(9f) }
    var simEntregas by remember { mutableFloatStateOf(2f) }
    var simPensionVencida by remember { mutableStateOf(true) }
    var simHorarioNoche by remember { mutableStateOf(true) }

    val probSimulada = ModeloRiesgoML01.calcularRiesgo(
        pctInasistencias = simInasistencia.toDouble(),
        notaParcial = simNota.toDouble(),
        entregasFaltantes = simEntregas.toInt(),
        pensionVencida = simPensionVencida,
        horarioNoche = simHorarioNoche
    )
    val nivelSimulado = ModeloRiesgoML01.nivelRiesgo(probSimulada)

    // Ordenados de mayor a menor probabilidad de desaprobar y filtrados por nivel
    val riesgosFiltrados = remember(riesgos, filtroNivel) {
        riesgos
            .sortedByDescending { it.riesgo }
            .filter { r ->
                when (filtroNivel) {
                    "Alto" -> r.riesgo >= 0.60
                    "Medio" -> r.riesgo in 0.30..0.5999
                    "Bajo" -> r.riesgo < 0.30
                    else -> true
                }
            }
    }

    Scaffold(
        topBar = {
            UniTopAppBar(
                title = "Alerta Temprana ML-01",
                subtitle = "Vista 4 · Regresión Logística y Acciones de Tutoría",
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            mensaje?.let { msg ->
                item {
                    UniversityCard(accentColor = Color(0xFF10B981)) {
                        Text(text = msg, color = Color(0xFF10B981), fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            item {
                val colorSim = when (nivelSimulado) {
                    "ALTO" -> Color(0xFFEF4444)
                    "MEDIO" -> Color(0xFFF59E0B)
                    else -> Color(0xFF10B981)
                }
                UniversityCard(accentColor = colorSim) {
                    Text(
                        "Simulador Logístico ML-01 en Vivo",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Inasistencias: ${simInasistencia.toInt()}%", style = MaterialTheme.typography.bodySmall)
                    Slider(value = simInasistencia, onValueChange = { simInasistencia = it }, valueRange = 0f..30f)
                    Text("Nota Parcial: ${String.format("%.1f", simNota)} / 20", style = MaterialTheme.typography.bodySmall)
                    Slider(value = simNota, onValueChange = { simNota = it }, valueRange = 0f..20f)
                    Text("Entregas incompletas: ${simEntregas.toInt()}", style = MaterialTheme.typography.bodySmall)
                    Slider(value = simEntregas, onValueChange = { simEntregas = it }, valueRange = 0f..6f, steps = 5)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = simPensionVencida,
                            onClick = { simPensionVencida = !simPensionVencida },
                            label = { Text("Pensión Vencida (+0.6)") }
                        )
                        FilterChip(
                            selected = simHorarioNoche,
                            onClick = { simHorarioNoche = !simHorarioNoche },
                            label = { Text("Horario Noche (+0.4)") }
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Probabilidad P(riesgo): ${String.format("%.1f", probSimulada * 100)}% → RIESGO $nivelSimulado",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colorSim
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Clasificación por Nivel de Riesgo:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val niveles = listOf("Todos", "Alto", "Medio", "Bajo")
                        items(niveles) { nivel ->
                            FilterChip(
                                selected = filtroNivel == nivel,
                                onClick = { filtroNivel = nivel },
                                label = { Text("Riesgo $nivel") }
                            )
                        }
                    }
                }
            }

            items(riesgosFiltrados, key = { it.id }) { r ->
                val esAlto = r.riesgo >= 0.60
                val nombre = when (r.alumnoId) {
                    "u1" -> "Mateo Quispe (u1)"
                    "u2" -> "Valeria Rojas (u2)"
                    else -> "Estudiante (${r.alumnoId})"
                }
                MLRiskCard(
                    alumnoNombre = nombre,
                    cursoNombre = "Curso ${r.cursoId.uppercase()} · ${r.factoresJson}",
                    probabilidad = r.riesgo,
                    pctInasistencias = if (esAlto) 25.0 else 6.0,
                    notaParcial = if (esAlto) 8.0 else 15.0,
                    entregasIncompletas = if (esAlto) 2 else 0,
                    pensionVencida = esAlto,
                    onProgramarTutoria = {
                        vm.registrarAccionApoyo(
                            r.alumnoId,
                            "TUTORIA",
                            "Tutoría académica programada y alerta enviada al apoderado"
                        )
                    },
                    onDerivarBienestar = {
                        vm.registrarAccionApoyo(
                            r.alumnoId,
                            "BIENESTAR",
                            "Derivación a Bienestar Universitario"
                        )
                    }
                )
            }
        }
    }
}
