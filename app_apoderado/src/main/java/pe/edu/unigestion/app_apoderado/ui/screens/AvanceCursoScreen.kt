package pe.edu.unigestion.app_apoderado.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.edu.unigestion.app_apoderado.ui.components.UniTopAppBar
import pe.edu.unigestion.app_apoderado.ui.components.UniversityCard
import pe.edu.unigestion.app_apoderado.viewmodel.ApoderadoMainViewModel

/**
 * Vista 2 (App Apoderado): Avance académico por hijo vinculado.
 * Muestra por cada curso las 4 evaluaciones (C1 20%, EP 25%, C2 20%, EF 35%),
 * el Promedio Final ponderado, docente, salón, horario y % de inasistencias.
 */
@Composable
fun AvanceCursoScreen(onVolver: () -> Unit) {
    val vm: ApoderadoMainViewModel = viewModel()
    val cursos by vm.cursos.collectAsState()
    val matriculas by vm.matriculas.collectAsState()
    val asistencias by vm.asistencias.collectAsState()
    val conectado by vm.conectado.collectAsState()
    val pendientes by vm.pendientesSync.collectAsState()

    val hijos = listOf("u1" to "Mateo Quispe", "u2" to "Lucía Quispe")
    var hijoSel by rememberSaveable { mutableStateOf("u1") }

    val cursoPorId = remember(cursos) { cursos.associateBy { it.id } }
    val matriculasHijo = remember(matriculas, hijoSel) { matriculas.filter { it.alumnoId == hijoSel } }
    val promedios = matriculasHijo.mapNotNull { it.promedioFinal }
    val promedioGeneral = if (promedios.isEmpty()) 0.0 else promedios.average()

    fun pctFaltas(cursoId: String): Double {
        val propias = asistencias.filter { it.alumnoId == hijoSel && it.sesionId.startsWith(cursoId + "_") }
        if (propias.isEmpty()) return 0.0
        return propias.count { it.estado == "FALTA" } * 100.0 / propias.size
    }

    Scaffold(
        topBar = {
            UniTopAppBar(
                title = "Avance Académico",
                subtitle = "Notas C1 · EP · C2 · EF y asistencia",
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
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Selector de hijo vinculado (RN-06)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    hijos.forEach { (id, nombre) ->
                        val n = matriculas.count { it.alumnoId == id }
                        FilterChip(
                            selected = hijoSel == id,
                            onClick = { hijoSel = id },
                            label = { Text("$nombre · $n cursos", maxLines = 1) }
                        )
                    }
                }
            }

            // Resumen
            item {
                val color = if (promedioGeneral >= 10.5) Color(0xFF10B981) else Color(0xFFEF4444)
                UniversityCard(accentColor = color) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("PROMEDIO PONDERADO DEL CICLO", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "PF = 20% C1 + 25% EP + 20% C2 + 35% EF",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "${matriculasHijo.size} asignaturas · Límite de faltas 20% (RN-02)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            String.format("%.2f", promedioGeneral),
                            style = MaterialTheme.typography.headlineSmall,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            color = color
                        )
                    }
                }
            }

            items(matriculasHijo, key = { it.id }) { mat ->
                val curso = cursoPorId[mat.cursoId]
                val pf = mat.promedioFinal
                val aprobado = (pf ?: 0.0) >= 10.5
                val colorNota = if (aprobado) Color(0xFF10B981) else Color(0xFFEF4444)
                val faltas = pctFaltas(mat.cursoId)
                val colorFalta = when {
                    faltas > 20.0 -> Color(0xFFEF4444)
                    faltas >= 10.0 -> Color(0xFFF59E0B)
                    else -> Color(0xFF10B981)
                }

                UniversityCard(accentColor = colorNota) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                curso?.nombre ?: "Asignatura ${mat.cursoId.uppercase()}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                mat.docente,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${mat.aula} · ${mat.horario}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(color = colorNota.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp)) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("PF", style = MaterialTheme.typography.labelSmall, color = colorNota)
                                Text(
                                    pf?.let { String.format("%.1f", it) } ?: "--",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colorNota
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NotaBox("C1 (20%)", mat.notaC1, Modifier.weight(1f))
                        NotaBox("EP (25%)", mat.notaEP, Modifier.weight(1f))
                        NotaBox("C2 (20%)", mat.notaC2, Modifier.weight(1f))
                        NotaBox("EF (35%)", mat.notaEF, Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Inasistencias: ${String.format("%.1f", faltas)}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colorFalta
                        )
                        Text(
                            when {
                                mat.notaEF == null -> "EN CURSO"
                                aprobado -> "✓ APROBADO"
                                else -> "⚠ EN RIESGO"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorNota
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { (faltas.toFloat() / 25f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = colorFalta,
                        trackColor = colorFalta.copy(alpha = 0.16f)
                    )
                }
            }
        }
    }
}

@Composable
private fun NotaBox(etiqueta: String, valor: Double?, modifier: Modifier = Modifier) {
    val color = when {
        valor == null -> MaterialTheme.colorScheme.onSurfaceVariant
        valor >= 10.5 -> Color(0xFF10B981)
        else -> Color(0xFFEF4444)
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            etiqueta,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            valor?.let { String.format("%.1f", it) } ?: "--",
            style = MaterialTheme.typography.titleSmall,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}
