package pe.edu.unigestion.app_docente_admin.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Room
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.edu.unigestion.app_docente_admin.ui.components.UniTopAppBar
import pe.edu.unigestion.app_docente_admin.ui.components.UniversityCard
import pe.edu.unigestion.app_docente_admin.viewmodel.DocenteMainViewModel
import kotlin.math.roundToInt

/**
 * Vista 2 (App Docente / Admin): Gestión de Calificaciones por Curso y Sección.
 * Permite al docente seleccionar cualquiera de los múltiples cursos que dicta y registrar
 * las 4 evaluaciones oficiales por estudiante:
 * - C1 (Consolidado 1 · 20%)
 * - EP (Examen Parcial · 25%)
 * - C2 (Consolidado 2 · 20%)
 * - EF (Examen Final · 35%)
 * Calculando automáticamente el Promedio Final (PF) en escala 0 a 20 (RN-08).
 */
@Composable
fun NotasScreen(onVolver: () -> Unit) {
    val vm: DocenteMainViewModel = viewModel()
    val matriculas by vm.matriculas.collectAsState()
    val cursos by vm.cursos.collectAsState()
    val secciones by vm.secciones.collectAsState()
    val mensaje by vm.mensaje.collectAsState()

    var cursoFiltro by remember { mutableStateOf<String?>(null) }

    val cursoPorId = remember(cursos) { cursos.associateBy { it.id } }
    val seccionPorCurso = remember(secciones) { secciones.associateBy { it.cursoId } }

    // Cursos que tienen alumnos o secciones asignadas al docente
    val cursosConSeccion = remember(cursos, secciones, matriculas) {
        val ids = (secciones.map { it.cursoId } + matriculas.map { it.cursoId }).toSet()
        cursos.filter { it.id in ids }.ifEmpty { cursos.take(6) }
    }

    val matriculasFiltradas = remember(matriculas, cursoFiltro) {
        if (cursoFiltro == null) matriculas
        else matriculas.filter { it.cursoId == cursoFiltro }
    }

    Scaffold(
        topBar = {
            UniTopAppBar(
                title = "Notas Oficiales",
                subtitle = "C1, EP, C2, EF · Acta 0–20 y PF",
                onBack = onVolver,
                onSyncNow = { vm.forzarSincronizacionManual() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Selector Horizontal Desplazable de los Cursos que dicta el Docente
            Text(
                text = "Selecciona Asignatura / Salón a Calificar:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = cursoFiltro == null,
                    onClick = { cursoFiltro = null },
                    label = { Text("Todos los Cursos (${matriculas.size})", maxLines = 1) }
                )
                cursosConSeccion.forEach { c ->
                    val sec = seccionPorCurso[c.id]
                    val etiquetaAula = sec?.aula?.substringBefore(" -") ?: "Aula"
                    FilterChip(
                        selected = cursoFiltro == c.id,
                        onClick = { cursoFiltro = if (cursoFiltro == c.id) null else c.id },
                        label = {
                            Text(
                                "${c.id.uppercase()} · ${c.nombre} ($etiquetaAula)",
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            // Fórmula Ponderada Institucional
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Fórmula Ponderada Oficial (RN-08):",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "PF = 20% C1 + 25% EP + 20% C2 + 35% EF",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = Color(0xFF10B981).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Mín. 10.5",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            maxLines = 1
                        )
                    }
                }
            }

            mensaje?.let { msg ->
                UniversityCard(accentColor = Color(0xFF10B981)) {
                    Text(
                        text = msg,
                        color = Color(0xFF10B981),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // 2. Lista de Estudiantes con edición de sus 4 Evaluaciones (C1, EP, C2, EF)
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(matriculasFiltradas, key = { it.id }) { mat ->
                    val curso = cursoPorId[mat.cursoId]
                    val seccion = seccionPorCurso[mat.cursoId]
                    val baseNota = mat.nota ?: 14.0

                    var txtC1 by remember(mat.id, mat.notaC1, mat.nota) {
                        mutableStateOf((mat.notaC1 ?: baseNota).toString())
                    }
                    var txtEP by remember(mat.id, mat.notaEP, mat.nota) {
                        mutableStateOf((mat.notaEP ?: baseNota).toString())
                    }
                    var txtC2 by remember(mat.id, mat.notaC2, mat.nota) {
                        mutableStateOf((mat.notaC2 ?: baseNota).toString())
                    }
                    var txtEF by remember(mat.id, mat.notaEF, mat.nota) {
                        mutableStateOf((mat.notaEF ?: baseNota).toString())
                    }

                    val vC1 = txtC1.toDoubleOrNull()
                    val vEP = txtEP.toDoubleOrNull()
                    val vC2 = txtC2.toDoubleOrNull()
                    val vEF = txtEF.toDoubleOrNull()

                    val c1Ok = vC1 != null && vC1 in 0.0..20.0
                    val epOk = vEP != null && vEP in 0.0..20.0
                    val c2Ok = vC2 != null && vC2 in 0.0..20.0
                    val efOk = vEF != null && vEF in 0.0..20.0
                    val todasValidas = c1Ok && epOk && c2Ok && efOk

                    val pfCalculado = if (todasValidas) {
                        ((0.20 * vC1!! + 0.25 * vEP!! + 0.20 * vC2!! + 0.35 * vEF!!) * 10.0).roundToInt() / 10.0
                    } else {
                        mat.nota ?: 0.0
                    }
                    val aprobado = pfCalculado >= 10.5
                    val colorEstado = when {
                        !todasValidas -> Color(0xFFF59E0B)
                        aprobado -> Color(0xFF10B981)
                        else -> Color(0xFFEF4444)
                    }

                    val nombreAlumno = mat.alumnoNombre.ifBlank {
                        when (mat.alumnoId) {
                            "u1" -> "Mateo Quispe Vargas"
                            "u2" -> "Valeria Ramírez Soto"
                            "u3" -> "Diego Huamán Flores"
                            else -> "Estudiante (${mat.alumnoId})"
                        }
                    }

                    UniversityCard(accentColor = colorEstado) {
                        // Cabecera: Alumno, Curso, Salón y Promedio Final Calculado
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = nombreAlumno,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${mat.cursoId.uppercase()} · ${curso?.nombre ?: "Asignatura"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Outlined.Room,
                                        contentDescription = null,
                                        modifier = Modifier.size(13.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${seccion?.codigoSeccion ?: "NRC-4101"} · ${seccion?.aula ?: "Lab 402"} · ${seccion?.horario ?: "Lun/Mié 08:00"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = colorEstado.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "PROMEDIO",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colorEstado
                                    )
                                    Text(
                                        text = String.format("%.1f", pfCalculado),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = colorEstado
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Grilla de 4 Campos de Evaluación (C1, EP, C2, EF) perfectamente alineados
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CampoNotaEvaluacion(
                                label = "C1 (20%)",
                                value = txtC1,
                                onValueChange = { txtC1 = it },
                                esValida = c1Ok,
                                modifier = Modifier.weight(1f)
                            )
                            CampoNotaEvaluacion(
                                label = "EP (25%)",
                                value = txtEP,
                                onValueChange = { txtEP = it },
                                esValida = epOk,
                                modifier = Modifier.weight(1f)
                            )
                            CampoNotaEvaluacion(
                                label = "C2 (20%)",
                                value = txtC2,
                                onValueChange = { txtC2 = it },
                                esValida = c2Ok,
                                modifier = Modifier.weight(1f)
                            )
                            CampoNotaEvaluacion(
                                label = "EF (35%)",
                                value = txtEF,
                                onValueChange = { txtEF = it },
                                esValida = efOk,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (!todasValidas) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Cada evaluación (C1, EP, C2, EF) debe estar entre 0.0 y 20.0 (RN-08)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                if (todasValidas) {
                                    vm.actualizarNotasEvaluacion(
                                        matriculaId = mat.id,
                                        c1 = vC1!!,
                                        ep = vEP!!,
                                        c2 = vC2!!,
                                        ef = vEF!!
                                    )
                                }
                            },
                            enabled = todasValidas,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Guardar Notas · PF: ${String.format("%.1f", pfCalculado)}",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CampoNotaEvaluacion(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    esValida: Boolean,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        !esValida -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    }
    val containerBg = when {
        !esValida -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.20f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (esValida) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = { nuevo ->
                val sanitizado = nuevo.filter { it.isDigit() || it == '.' }
                if (sanitizado.length <= 4 && sanitizado.count { it == '.' } <= 1) {
                    onValueChange(sanitizado)
                }
            },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = if (esValida) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(containerBg)
                .border(1.dp, borderColor, RoundedCornerShape(10.dp)),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    innerTextField()
                }
            }
        )
    }
}
