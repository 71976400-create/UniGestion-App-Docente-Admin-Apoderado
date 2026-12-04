package pe.edu.unigestion.app_docente_admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Room
import androidx.compose.material.icons.outlined.Schedule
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
import pe.edu.unigestion.app_docente_admin.local.SeccionEntity
import pe.edu.unigestion.app_docente_admin.ui.components.UniTopAppBar
import pe.edu.unigestion.app_docente_admin.ui.components.UniversityCard
import pe.edu.unigestion.app_docente_admin.viewmodel.DocenteMainViewModel

/**
 * Vista Administrativa: Gestión de Salones, Secciones, Designación de Docentes, Horarios y Cupos.
 * Permite al personal administrativo:
 * 1. Crear nuevos salones / secciones académicas.
 * 2. Editar salones/aulas, designar docentes, cambiar horarios y ajustar cupos máximos.
 * 3. Eliminar salones / secciones.
 * 4. Ampliar vacantes del catálogo general de 30 asignaturas.
 */
@Composable
fun CuposScreen(onVolver: () -> Unit) {
    val vm: DocenteMainViewModel = viewModel()
    val cursos by vm.cursos.collectAsState()
    val secciones by vm.secciones.collectAsState()
    val mensaje by vm.mensaje.collectAsState()
    val conectado by vm.conectado.collectAsState()
    val pendientes by vm.pendientesSync.collectAsState()

    var tabActiva by rememberSaveable { mutableStateOf(0) }
    val cursoPorId = remember(cursos) { cursos.associateBy { it.id } }

    // Estado del Modal Crear / Editar Salón y Sección
    var mostrarModalSeccion by remember { mutableStateOf(false) }
    var idEditando by remember { mutableStateOf<String?>(null) }
    var cursoIdModal by remember { mutableStateOf("c1") }
    var codigoNrcModal by remember { mutableStateOf("NRC-4107") }
    var aulaModal by remember { mutableStateOf("Lab 405 - Pab. A") }
    var docenteModal by remember { mutableStateOf("Ing. Carlos Mendoza") }
    var horarioModal by remember { mutableStateOf("Lun/Mié 10:00-12:00") }
    var cupoModal by remember { mutableStateOf("35") }
    var matriculadosModal by remember { mutableStateOf(20) }

    val docentesDisponibles = listOf(
        "Ing. Carlos Mendoza",
        "Dra. Elena Soto",
        "Mg. Luis Paredes",
        "Dr. Roberto Huamán",
        "Ing. Patricia Quispe",
        "Mg. Jorge Salazar"
    )
    val salonesSugeridos = listOf(
        "Lab 402 - Pab. A",
        "Aula 305 - Pab. B",
        "Lab IA 201 - Pab. C",
        "Auditorio Central",
        "Aula 504 - Pab. A",
        "Aula Virtual Zoom"
    )

    if (mostrarModalSeccion) {
        AlertDialog(
            onDismissRequest = { mostrarModalSeccion = false },
            title = {
                Text(
                    text = if (idEditando == null) "Crear Salón / Sección y Designar Docente"
                    else "Editar Salón, Docente y Horario",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "1. Asignatura:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        cursos.take(10).forEach { c ->
                            FilterChip(
                                selected = cursoIdModal == c.id,
                                onClick = { cursoIdModal = c.id },
                                label = { Text("${c.id.uppercase()} · ${c.nombre}", maxLines = 1) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = codigoNrcModal,
                            onValueChange = { codigoNrcModal = it },
                            label = { Text("Código NRC") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = cupoModal,
                            onValueChange = { cupoModal = it },
                            label = { Text("Cupo Máx.") },
                            singleLine = true,
                            modifier = Modifier.weight(0.8f)
                        )
                    }

                    OutlinedTextField(
                        value = aulaModal,
                        onValueChange = { aulaModal = it },
                        label = { Text("Salón / Laboratorio / Aula") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        salonesSugeridos.forEach { salon ->
                            FilterChip(
                                selected = aulaModal == salon,
                                onClick = { aulaModal = salon },
                                label = { Text(salon, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = docenteModal,
                        onValueChange = { docenteModal = it },
                        label = { Text("Docente Designado") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        docentesDisponibles.forEach { doc ->
                            FilterChip(
                                selected = docenteModal == doc,
                                onClick = { docenteModal = doc },
                                label = { Text(doc, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = horarioModal,
                        onValueChange = { horarioModal = it },
                        label = { Text("Horario de Clases") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.guardarSeccion(
                            idExistente = idEditando,
                            cursoId = cursoIdModal,
                            codigoSeccion = codigoNrcModal,
                            aula = aulaModal,
                            docenteNombre = docenteModal,
                            horario = horarioModal,
                            cupoMaximo = cupoModal.toIntOrNull() ?: 35,
                            matriculadosActuales = matriculadosModal
                        )
                        mostrarModalSeccion = false
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (idEditando == null) "Crear Salón / Sección" else "Guardar Cambios")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarModalSeccion = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            UniTopAppBar(
                title = "Salones, Docentes y Cupos",
                subtitle = "Administración de aulas, secciones y vacantes",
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
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Selector de pestaña: 1. Salones y Docentes (CRUD) | 2. Cupos de los 30 Cursos
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = if (tabActiva == 0) MaterialTheme.colorScheme.primary else Color.Transparent,
                    shape = RoundedCornerShape(10.dp),
                    onClick = { tabActiva = 0 },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Salones y Docentes (${secciones.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (tabActiva == 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
                    )
                }
                Surface(
                    color = if (tabActiva == 1) MaterialTheme.colorScheme.primary else Color.Transparent,
                    shape = RoundedCornerShape(10.dp),
                    onClick = { tabActiva = 1 },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Catálogo Cupos (${cursos.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (tabActiva == 1) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
                    )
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

            if (tabActiva == 0) {
                // Botón superior para crear nuevo Salón / Sección y designar Docente
                Button(
                    onClick = {
                        idEditando = null
                        cursoIdModal = cursos.firstOrNull()?.id ?: "c1"
                        codigoNrcModal = "NRC-${4101 + secciones.size}"
                        aulaModal = "Lab 405 - Pab. A"
                        docenteModal = "Ing. Carlos Mendoza"
                        horarioModal = "Lun/Mié 10:00-12:00"
                        cupoModal = "35"
                        matriculadosModal = 20
                        mostrarModalSeccion = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Crear Nuevo Salón / Sección y Designar Docente", fontWeight = FontWeight.Bold, maxLines = 1)
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(secciones, key = { it.id }) { sec ->
                        val curso = cursoPorId[sec.cursoId]
                        val libres = (sec.cupoMaximo - sec.matriculados).coerceAtLeast(0)

                        UniversityCard(accentColor = MaterialTheme.colorScheme.primary) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${sec.codigoSeccion} · ${curso?.nombre ?: "Curso ${sec.cursoId.uppercase()}"}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Outlined.Person,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Docente: ${sec.docenteNombre}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Outlined.Room,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Salón: ${sec.aula}  ·  ",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Icon(
                                            Icons.Outlined.Schedule,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = sec.horario,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = (if (libres > 0) Color(0xFF10B981) else Color(0xFFEF4444)).copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = "${sec.matriculados}/${sec.cupoMaximo}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = if (libres > 0) Color(0xFF10B981) else Color(0xFFEF4444),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        idEditando = sec.id
                                        cursoIdModal = sec.cursoId
                                        codigoNrcModal = sec.codigoSeccion
                                        aulaModal = sec.aula
                                        docenteModal = sec.docenteNombre
                                        horarioModal = sec.horario
                                        cupoModal = sec.cupoMaximo.toString()
                                        matriculadosModal = sec.matriculados
                                        mostrarModalSeccion = true
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Editar Salón / Docente", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = { vm.eliminarSeccion(sec) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444))
                                ) {
                                    Icon(Icons.Outlined.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Eliminar", maxLines = 1)
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(cursos, key = { it.id }) { curso ->
                        var textoCupo by remember(curso.id, curso.cupoMaximo) {
                            mutableStateOf(curso.cupoMaximo.toString())
                        }
                        val disponibles = (curso.cupoMaximo - curso.matriculados).coerceAtLeast(0)
                        UniversityCard(accentColor = MaterialTheme.colorScheme.primary) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${curso.id.uppercase()} · ${curso.nombre}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "${curso.facultad} · Ciclo ${curso.ciclo} · Inscritos: ${curso.matriculados} / ${curso.cupoMaximo}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "$disponibles libres",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = if (disponibles <= 2) Color(0xFFEF4444) else Color(0xFF10B981)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = textoCupo,
                                    onValueChange = { textoCupo = it },
                                    label = { Text("Cupo Máximo") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        val c = textoCupo.toIntOrNull()
                                        if (c != null && c >= curso.matriculados) {
                                            vm.actualizarCupo(curso.id, c)
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Actualizar Cupo", maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
