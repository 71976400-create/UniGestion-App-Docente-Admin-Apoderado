package pe.edu.unigestion.app_apoderado.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pe.edu.unigestion.app_apoderado.local.*
import pe.edu.unigestion.app_apoderado.repository.ApoderadoRepository
import pe.edu.unigestion.app_apoderado.worker.SyncWorker

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data object Empty : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class ApoderadoMainViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = ApoderadoRepository.getInstance(application)

    val usuarioActivo = MutableStateFlow<UsuarioEntity?>(null)
    val apoderados = MutableStateFlow<List<ApoderadoEntity>>(emptyList())
    val cursos = MutableStateFlow<List<CursoEntity>>(emptyList())
    val matriculas = MutableStateFlow<List<MatriculaEntity>>(emptyList())
    val asistencias = MutableStateFlow<List<AsistenciaEntity>>(emptyList())
    val pensiones = MutableStateFlow<List<PensionEntity>>(emptyList())
    val pendientesSync = MutableStateFlow(0)
    val conectado = MutableStateFlow(true)

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        viewModelScope.launch {
            repo.inicializarSemilla()
            apoderados.value = repo.obtenerApoderados()
            cursos.value = repo.obtenerCursos()
            matriculas.value = repo.obtenerMatriculas()
            asistencias.value = repo.obtenerAsistencias()
            pensiones.value = repo.obtenerPensiones()
            pendientesSync.value = repo.obtenerOperacionesPendientes().size
        }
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

    fun registrar(nombre: String, correo: String, clave: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repo.registrarApoderado(nombre, correo, clave).fold(
                onSuccess = { u ->
                    usuarioActivo.value = u
                    _mensaje.value = null
                    onSuccess()
                },
                onFailure = { e -> _mensaje.value = e.message }
            )
        }
    }

    /** Vouchers/fotos adjuntados por pensión (pensionId -> URI del archivo). */
    val vouchers = MutableStateFlow<Map<String, String>>(emptyMap())

    fun adjuntarVoucher(pensionId: String, uri: String) {
        viewModelScope.launch {
            repo.adjuntarVoucher(pensionId, uri)
            vouchers.value = vouchers.value + (pensionId to uri)
            _mensaje.value = "Voucher adjuntado a la cuota ($pensionId): ${uri.substringAfterLast('/')}"
            pendientesSync.value = repo.obtenerOperacionesPendientes().size
        }
    }

    fun pagarPension(pensionId: String) {
        viewModelScope.launch {
            val nroOp = "BA-${(10000..99999).random()}"
            val res = repo.pagarPension(pensionId, nroOp)
            if (res.isSuccess) {
                _mensaje.value = "✓ Pago confirmado por el núcleo de Banco Andino (Operación $nroOp). Constancia generada."
                cargarDatos()
            } else {
                _mensaje.value = "Error al procesar el pago"
            }
        }
    }

    fun forzarSincronizacionManual() {
        viewModelScope.launch {
            SyncWorker.sincronizarAhora(getApplication())
            val n = repo.sincronizarPendientes()
            _mensaje.value = "Sincronización manual ejecutada ($n operaciones enviadas)"
            cargarDatos()
        }
    }

    fun alternarConectividad() {
        conectado.value = !conectado.value
    }
}
