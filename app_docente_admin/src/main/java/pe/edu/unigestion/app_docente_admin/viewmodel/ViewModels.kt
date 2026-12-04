package pe.edu.unigestion.app_docente_admin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pe.edu.unigestion.app_docente_admin.domain.GeneradorQrRotativo
import pe.edu.unigestion.app_docente_admin.local.*
import pe.edu.unigestion.app_docente_admin.repository.DocenteRepository
import pe.edu.unigestion.app_docente_admin.worker.SyncWorker
import java.util.UUID

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data object Empty : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class DocenteMainViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = DocenteRepository.getInstance(application)

    val usuarioActivo = MutableStateFlow<UsuarioEntity?>(null)
    val cursos = MutableStateFlow<List<CursoEntity>>(emptyList())
    val secciones = MutableStateFlow<List<SeccionEntity>>(emptyList())
    val seccionQrActiva = MutableStateFlow<SeccionEntity?>(null)
    val matriculas = MutableStateFlow<List<MatriculaEntity>>(emptyList())
    val sesiones = MutableStateFlow<List<SesionEntity>>(emptyList())
    val asistencias = MutableStateFlow<List<AsistenciaEntity>>(emptyList())
    val justificaciones = MutableStateFlow<List<JustificacionEntity>>(emptyList())
    val pensiones = MutableStateFlow<List<PensionEntity>>(emptyList())
    val riesgos = MutableStateFlow<List<RiesgoEntity>>(emptyList())
    val acciones = MutableStateFlow<List<AccionApoyoEntity>>(emptyList())
    val pendientesSync = MutableStateFlow(0)
    val conectado = MutableStateFlow(true)

    val tokenQrActual = MutableStateFlow("")
    val segundosRestantes = MutableStateFlow(30)

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    init {
        cargarDatos()
        iniciarTimerQr()
    }

    fun cargarDatos() {
        viewModelScope.launch {
            repo.inicializarSemilla()
            cursos.value = repo.obtenerCursos()
            val listaSecciones = repo.obtenerSecciones()
            secciones.value = listaSecciones
            if (seccionQrActiva.value == null && listaSecciones.isNotEmpty()) {
                seccionQrActiva.value = listaSecciones.first()
            } else if (seccionQrActiva.value != null) {
                seccionQrActiva.value = listaSecciones.find { it.id == seccionQrActiva.value?.id }
                    ?: listaSecciones.firstOrNull()
            }
            matriculas.value = repo.obtenerMatriculas()
            sesiones.value = repo.obtenerSesiones()
            asistencias.value = repo.obtenerAsistencias()
            justificaciones.value = repo.obtenerJustificaciones()
            pensiones.value = repo.obtenerPensiones()
            riesgos.value = repo.obtenerRiesgos()
            acciones.value = repo.obtenerAcciones()
            pendientesSync.value = repo.obtenerOperacionesPendientes().size
        }
    }

    fun seleccionarSeccionQr(seccion: SeccionEntity) {
        seccionQrActiva.value = seccion
        tokenQrActual.value = GeneradorQrRotativo.generarTokenQr("s_${seccion.cursoId}_${seccion.codigoSeccion}")
    }

    fun login(correo: String, clave: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val res = repo.login(correo, clave)
            res.fold(
                onSuccess = { u ->
                    usuarioActivo.value = u
                    _mensaje.value = null
                    onSuccess()
                },
                onFailure = { e ->
                    _mensaje.value = e.message
                }
            )
        }
    }

    fun registrarUsuario(nombre: String, correo: String, clave: String, rol: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val res = repo.registrarUsuario(nombre, correo, clave, rol)
            res.fold(
                onSuccess = { u ->
                    usuarioActivo.value = u
                    _mensaje.value = null
                    onSuccess()
                },
                onFailure = { e ->
                    _mensaje.value = e.message
                }
            )
        }
    }

    private fun iniciarTimerQr() {
        viewModelScope.launch {
            while (true) {
                val sec = seccionQrActiva.value
                val sesionKey = if (sec != null) "s_${sec.cursoId}_${sec.codigoSeccion}" else "s1"
                tokenQrActual.value = GeneradorQrRotativo.generarTokenQr(sesionKey)
                segundosRestantes.value = GeneradorQrRotativo.segundosRestantes()
                delay(1000L)
            }
        }
    }

    fun cerrarSesionActual() {
        viewModelScope.launch {
            repo.cerrarSesionAsistencia("s1")
            val sec = seccionQrActiva.value
            val desc = if (sec != null) "${sec.codigoSeccion} (${sec.aula})" else "s1"
            _mensaje.value = "Sesión $desc cerrada: los alumnos no marcados pasaron automáticamente a FALTA"
            cargarDatos()
        }
    }

    fun resolverJustificacion(id: String, aprobada: Boolean) {
        viewModelScope.launch {
            val estado = if (aprobada) "APROBADA" else "RECHAZADA"
            repo.actualizarJustificacion(id, estado)
            _mensaje.value = "Justificación $estado (si fue aprobada, deja de contar como falta)"
            cargarDatos()
        }
    }

    fun actualizarNota(matriculaId: String, nuevaNota: Double) {
        viewModelScope.launch {
            repo.actualizarNota(matriculaId, nuevaNota)
            _mensaje.value = "Nota actualizada a $nuevaNota / 20"
            cargarDatos()
        }
    }

    fun actualizarNotasEvaluacion(
        matriculaId: String,
        c1: Double,
        ep: Double,
        c2: Double,
        ef: Double
    ) {
        viewModelScope.launch {
            val pf = repo.actualizarNotasEvaluacion(matriculaId, c1, ep, c2, ef)
            _mensaje.value = "Notas guardadas (C1=$c1, EP=$ep, C2=$c2, EF=$ef) → Promedio Final PF = $pf / 20"
            cargarDatos()
        }
    }

    fun registrarAccionApoyo(alumnoId: String, tipo: String, nota: String) {
        viewModelScope.launch {
            repo.registrarAccionApoyo(alumnoId, tipo, nota)
            _mensaje.value = "Acción de apoyo ($tipo) asignada al alumno y alerta enviada al apoderado"
            cargarDatos()
        }
    }

    fun actualizarCupo(cursoId: String, nuevoCupo: Int) {
        viewModelScope.launch {
            repo.actualizarCupo(cursoId, nuevoCupo)
            _mensaje.value = "Cupo máximo actualizado a $nuevoCupo"
            cargarDatos()
        }
    }

    fun guardarSeccion(
        idExistente: String?,
        cursoId: String,
        codigoSeccion: String,
        aula: String,
        docenteNombre: String,
        horario: String,
        cupoMaximo: Int,
        matriculadosActuales: Int = 20
    ) {
        viewModelScope.launch {
            val id = idExistente ?: "sec_${UUID.randomUUID().toString().take(6)}"
            val seccion = SeccionEntity(
                id = id,
                cursoId = cursoId,
                codigoSeccion = codigoSeccion.trim().ifBlank { "NRC-4200" },
                docenteId = "u2",
                aula = aula.trim().ifBlank { "Aula 301 - Pab. A" },
                horario = horario.trim().ifBlank { "Lun/Mié 08:00-10:00" },
                cupoMaximo = cupoMaximo.coerceAtLeast(10),
                matriculados = matriculadosActuales.coerceAtMost(cupoMaximo.coerceAtLeast(10)),
                docenteNombre = docenteNombre.trim().ifBlank { "Ing. Carlos Mendoza" }
            )
            repo.guardarSeccion(seccion)
            _mensaje.value = if (idExistente == null) {
                "Salón / Sección ${seccion.codigoSeccion} (${seccion.aula}) creado y asignado a ${seccion.docenteNombre}"
            } else {
                "Salón / Sección ${seccion.codigoSeccion} actualizado (${seccion.aula} · ${seccion.docenteNombre})"
            }
            cargarDatos()
        }
    }

    fun eliminarSeccion(seccion: SeccionEntity) {
        viewModelScope.launch {
            repo.eliminarSeccion(seccion.id)
            _mensaje.value = "Sección ${seccion.codigoSeccion} (${seccion.aula}) eliminada correctamente"
            cargarDatos()
        }
    }

    fun forzarSincronizacionManual() {
        viewModelScope.launch {
            SyncWorker.sincronizarAhora(getApplication())
            val n = repo.sincronizarPendientes()
            _mensaje.value = "Sincronización manual completada ($n operaciones enviadas)"
            cargarDatos()
        }
    }

    fun alternarConectividad() {
        conectado.value = !conectado.value
    }
}
