package pe.edu.unigestion.app_docente_admin.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.edu.unigestion.app_docente_admin.ui.components.UniTopAppBar
import pe.edu.unigestion.app_docente_admin.viewmodel.DocenteMainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TableroScreen(onVolver: () -> Unit) {
    val vm: DocenteMainViewModel = viewModel()
    var facultadFiltro by remember { mutableStateOf("Todas") }
    var cicloFiltro by remember { mutableStateOf("Todos") }

    val facultades = listOf("Todas", "Ingeniería", "Ciencias empresariales", "Derecho", "Salud", "Humanidades")
    val ciclos = listOf("Todos", "Ciclo 1", "Ciclo 3", "Ciclo 5", "Ciclo 7")

    val kpis = listOf(
        Triple("Inasistencia promedio", "11.8 %", "▼ 2.4 pp con alertas · faltas / sesiones"),
        Triple("Alumnos sobre el 20 %", "23", "▼ de 41 el ciclo anterior · conteo % > 20"),
        Triple("Alertas atendidas", "68 %", "con acción de apoyo · alertas con acción / alertas"),
        Triple("Promedio general", "13.6 / 20", "▲ 0.4 · promedio de notas"),
        Triple("Pensiones al día", "86 %", "▲ 9 pp con pago en línea · pagadas / emitidas"),
        Triple("Asistencia tomada con QR", "94 %", "de las sesiones · sesiones con QR / sesiones")
    )

    Scaffold(
        topBar = {
            UniTopAppBar(
                title = "Tablero BI & Modelos ML (HU-D04)",
                subtitle = "6 KPIs · 5 Gráficos BI · Modelo Estrella · ML-01 a ML-04",
                onBack = onVolver,
                onSyncNow = { vm.forzarSincronizacionManual() }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Filtros por Facultad y Ciclo (HU-D04 / RF-D06)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Filtros del Tablero Institucional (RF-D06)",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            facultades.forEach { fac ->
                                FilterChip(
                                    selected = facultadFiltro == fac,
                                    onClick = { facultadFiltro = fac },
                                    label = { Text(fac, fontSize = 11.sp, maxLines = 1) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ciclos.forEach { cic ->
                                FilterChip(
                                    selected = cicloFiltro == cic,
                                    onClick = { cicloFiltro = cic },
                                    label = { Text(cic, fontSize = 11.sp, maxLines = 1) }
                                )
                            }
                        }
                    }
                }
            }

            // 6 KPIs Oficiales del HTML (Sección 10 · Analítica)
            item {
                Text(
                    text = "10 · Analítica: 6 Indicadores Clave (KPIs)",
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    kpis.chunked(2).forEach { par ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            par.forEach { (nombre, valor, tendencia) ->
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(nombre, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = valor,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 20.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = tendencia,
                                            fontSize = 10.sp,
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

            // Gráfico 1 (Barras): Alumnos sobre el 20 % por facultad + Gráfico 2 (Donut): Situación por inasistencia
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Gráfico BI 1 · Alumnos sobre el 20 % por facultad",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Ciclo actual · Filtro: $facultadFiltro ($cicloFiltro)",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        val facBars = listOf(
                            Triple("Ingeniería", 9, 1.0f),
                            Triple("Ciencias empresariales", 6, 6f / 9f),
                            Triple("Derecho", 4, 4f / 9f),
                            Triple("Salud", 3, 3f / 9f),
                            Triple("Humanidades", 1, 1f / 9f)
                        )
                        facBars.forEach { (fac, cant, ratio) ->
                            Column(modifier = Modifier.padding(vertical = 3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(fac, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text("$cant alumnos", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF6B5E))
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = Color(0xFFFF6B5E),
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Text(
                            text = "Gráfico BI 2 · Situación por inasistencia (1 240 matrículas)",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Canvas(modifier = Modifier.size(110.dp)) {
                                    // Normal (<10%): 812 / 1240 = 65.5% -> 235.8 deg
                                    drawArc(
                                        color = Color(0xFF00FF8C),
                                        startAngle = -90f,
                                        sweepAngle = 235.8f,
                                        useCenter = false,
                                        style = Stroke(width = 24f)
                                    )
                                    // Alerta (10-20%): 405 / 1240 = 32.7% -> 117.6 deg
                                    drawArc(
                                        color = Color(0xFF5AA9FF),
                                        startAngle = 145.8f,
                                        sweepAngle = 117.6f,
                                        useCenter = false,
                                        style = Stroke(width = 24f)
                                    )
                                    // Desaprobado (>20%): 23 / 1240 = 1.8% -> 6.6 deg
                                    drawArc(
                                        color = Color(0xFFFF6B5E),
                                        startAngle = 263.4f,
                                        sweepAngle = 6.6f,
                                        useCenter = false,
                                        style = Stroke(width = 24f)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("1 240", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                    Text("matrículas", fontSize = 9.sp)
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("● Normal (<10 %): 812 (65 %)", color = Color(0xFF3DDC97), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("● Alerta (10–20 %): 405 (33 %)", color = Color(0xFF5AA9FF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("● Desaprobado (>20 %): 23 (2 %)", color = Color(0xFFFF6B5E), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Gráfico 3 (Barras Factores ML-01) + Gráfico 4 (Línea doble S2..S16)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Gráfico BI 3 · Factores de riesgo más frecuentes (ML-01)",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        val factores = listOf(
                            Triple("Inasistencias", 61, 1.0f),
                            Triple("Nota parcial < 11", 48, 48f / 61f),
                            Triple("Entregas faltantes", 37, 37f / 61f),
                            Triple("Pensión vencida", 22, 22f / 61f)
                        )
                        factores.forEach { (nom, v, ratio) ->
                            Column(modifier = Modifier.padding(vertical = 3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(nom, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text("$v casos", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB197FC))
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = Color(0xFFB197FC),
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Text(
                            text = "Gráfico BI 4 · Inasistencia promedio por semana (S2 a S16)",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Ciclo anterior frente al ciclo actual (con alertas preventivas)",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(125.dp)
                                .background(Color(0xFF0A1F17), RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            val anterior = listOf(6f, 9f, 12f, 14f, 16f, 17f, 18f, 19f)
                            val actual = listOf(5f, 8f, 10f, 11f, 12f)
                            val maxY = 22f
                            val stepX = size.width / (anterior.size - 1)

                            val pathAnt = Path()
                            anterior.forEachIndexed { i, v ->
                                val x = i * stepX
                                val y = size.height - (v / maxY) * size.height
                                if (i == 0) pathAnt.moveTo(x, y) else pathAnt.lineTo(x, y)
                            }

                            val pathAct = Path()
                            actual.forEachIndexed { i, v ->
                                val x = i * stepX
                                val y = size.height - (v / maxY) * size.height
                                if (i == 0) pathAct.moveTo(x, y) else pathAct.lineTo(x, y)
                            }

                            drawPath(pathAnt, color = Color(0xFF00FF8C), style = Stroke(width = 4f))
                            drawPath(pathAct, color = Color(0xFF5AA9FF), style = Stroke(width = 5f))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "── Verde: Ciclo anterior (19 % en S16) | ── Azul: Ciclo actual con alertas (12 % en S10)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Gráfico 5 (Mapa de Calor / Heatmap): Inasistencias por día y horario
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Gráfico BI 5 · Mapa de Calor: Inasistencias por Día y Horario (%)",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        val horas = listOf("7h", "9h", "11h", "14h", "16h", "18h", "20h")
                        val filas = listOf(
                            "Lun" to listOf(18, 10, 8, 9, 11, 14, 17),
                            "Mar" to listOf(16, 9, 7, 8, 10, 13, 16),
                            "Mié" to listOf(15, 9, 7, 8, 10, 13, 15),
                            "Jue" to listOf(16, 9, 8, 9, 11, 14, 17),
                            "Vie" to listOf(20, 12, 10, 12, 15, 19, 24),
                            "Sáb" to listOf(22, 14, 11, 0, 0, 0, 0)
                        )

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Spacer(modifier = Modifier.width(36.dp))
                            horas.forEach { h ->
                                Text(
                                    text = h,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        filas.forEach { (dia, valores) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(dia, modifier = Modifier.width(36.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                valores.forEach { v ->
                                    val bg = when {
                                        v >= 20 -> Color(0xFFFF2D55)
                                        v >= 15 -> Color(0xFFFF7A2F)
                                        v >= 11 -> Color(0xFFE0C23A)
                                        v > 0 -> Color(0xFF1B7A3D)
                                        else -> Color(0xFF062A1A)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(24.dp)
                                            .padding(horizontal = 2.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(bg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (v > 0) "$v" else "—",
                                            fontSize = 10.sp,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Modelo Estrella (BI) y los 4 Modelos de Machine Learning (ML-01 a ML-04)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Modelo Estrella del Almacén de Datos (ETL · Power BI)",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "• Tablas de Hechos:\n" +
                                "  1. fact_asistencia (fecha_key, sesion_key, curso_key, alumno_key, presente, falta, justificada)\n" +
                                "  2. fact_nota (evaluacion_key, curso_key, alumno_key, nota)\n" +
                                "  3. fact_pension (periodo_key, alumno_key, monto, dias_atraso, pagada)\n" +
                                "• Dimensiones:\n" +
                                "  dim_fecha (semana del ciclo) · dim_horario · dim_curso (facultad, modalidad) · dim_alumno (ciclo) · dim_docente · dim_evaluacion",
                            fontSize = 11.5.sp
                        )

                        HorizontalDivider()

                        Text(
                            text = "11 · Los 4 Modelos de Machine Learning del Caso 08",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "• ML-01 · Riesgo de desaprobar el curso (Clasificación · Regresión Logística y Random Forest · Métrica: Recall de los que desaprueban = 91%).\n" +
                                "• ML-02 · Riesgo de abandono (Clasificación · Gradient Boosting · Métrica: AUC-ROC = 0.88 · Derivación a Bienestar).\n" +
                                "• ML-03 · Pronóstico de recaudación (Serie de tiempo · Promedio móvil y regresión · Métrica: MAPE = 2.4%).\n" +
                                "• ML-04 · Detección de marcas sospechosas (Anomalías · Reglas e Isolation Forest · Métrica: % de alertas confirmadas por el docente = 89.5%).",
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
        }
    }
}
