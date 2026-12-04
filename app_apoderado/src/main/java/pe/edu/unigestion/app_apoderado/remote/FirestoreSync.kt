package pe.edu.unigestion.app_apoderado.remote

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import pe.edu.unigestion.app_apoderado.local.*

/**
 * Sincronizador en tiempo real con Cloud Firestore (unigestion-peru-a2c3c) para Apoderado.
 * Respeta RN-06: solo sincroniza alumnos vinculados y autorizados.
 */
object FirestoreSync {

    private val fs by lazy { Firebase.firestore }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile private var escuchando = false

    fun iniciarEscuchaTiempoReal(context: Context, apoderadoUsuarioId: String = "u3") {
        if (escuchando) return
        escuchando = true
        val db = AppDatabase.getInstance(context)

        fs.collection("alumnos_vinculados")
            .whereEqualTo("apoderadoId", apoderadoUsuarioId)
            .whereEqualTo("autorizado", true)
            .addSnapshotListener { snap, _ ->
                val docs = snap?.documents ?: return@addSnapshotListener
                scope.launch {
                    val lista = docs.mapNotNull { d ->
                        val id = d.getString("id") ?: d.id
                        AlumnoVinculadoEntity(
                            id = id,
                            apoderadoId = apoderadoUsuarioId,
                            nombreCompleto = d.getString("nombre") ?: return@mapNotNull null,
                            codigoEstudiante = d.getString("codigo") ?: "",
                            carrera = d.getString("carrera") ?: "",
                            ciclo = (d.getLong("ciclo") ?: 1L).toInt(),
                            autorizado = true
                        )
                    }
                    if (lista.isNotEmpty()) db.alumnosVinculados().guardarTodos(lista)
                }
            }

        fs.collection("cursos").addSnapshotListener { snap, _ ->
            val docs = snap?.documents ?: return@addSnapshotListener
            scope.launch {
                val lista = docs.mapNotNull { d ->
                    val id = d.getString("id") ?: d.id
                    val nombre = d.getString("nombre") ?: return@mapNotNull null
                    CursoEntity(
                        id = id,
                        nombre = nombre,
                        facultad = d.getString("facultad") ?: "Ingeniería",
                        ciclo = (d.getLong("ciclo") ?: 1L).toInt(),
                        modalidad = d.getString("modalidad") ?: "Presencial",
                        cupoMaximo = (d.getLong("cupoMaximo") ?: 30L).toInt(),
                        matriculados = (d.getLong("matriculados") ?: 0L).toInt()
                    )
                }
                if (lista.isNotEmpty()) db.cursos().guardarTodos(lista)
            }
        }

        fs.collection("matriculas").addSnapshotListener { snap, _ ->
            val docs = snap?.documents ?: return@addSnapshotListener
            scope.launch {
                val vinculadosIds = db.alumnosVinculados().listar().map { it.id }.toSet()
                docs.forEach { d ->
                    val alumnoId = d.getString("alumnoId") ?: return@forEach
                    if (vinculadosIds.isNotEmpty() && alumnoId !in vinculadosIds) return@forEach
                    val id = d.getString("id") ?: d.id
                    val cursoId = d.getString("cursoId") ?: return@forEach
                    db.matriculas().guardar(
                        MatriculaEntity(
                            id = id,
                            alumnoId = alumnoId,
                            cursoId = cursoId,
                            nota = d.getDouble("nota"),
                            estado = d.getString("estado") ?: "MATRICULADO",
                            notaC1 = d.getDouble("notaC1"),
                            notaEP = d.getDouble("notaEP"),
                            notaC2 = d.getDouble("notaC2"),
                            notaEF = d.getDouble("notaEF")
                        )
                    )
                }
            }
        }

        fs.collection("sesiones").addSnapshotListener { snap, _ ->
            val docs = snap?.documents ?: return@addSnapshotListener
            scope.launch {
                docs.forEach { d ->
                    val id = d.getString("id") ?: d.id
                    val cursoId = d.getString("cursoId") ?: return@forEach
                    db.sesiones().guardar(
                        SesionEntity(
                            id = id,
                            cursoId = cursoId,
                            fecha = d.getString("fecha") ?: "",
                            inicio = d.getString("inicio") ?: "08:00",
                            fin = d.getString("fin"),
                            latitud = d.getDouble("latitud") ?: -12.0453,
                            longitud = d.getDouble("longitud") ?: -77.0311
                        )
                    )
                }
            }
        }

        fs.collection("asistencias").addSnapshotListener { snap, _ ->
            val docs = snap?.documents ?: return@addSnapshotListener
            scope.launch {
                val vinculadosIds = db.alumnosVinculados().listar().map { it.id }.toSet()
                docs.forEach { d ->
                    val alumnoId = d.getString("alumnoId") ?: return@forEach
                    if (vinculadosIds.isNotEmpty() && alumnoId !in vinculadosIds) return@forEach
                    val id = d.getString("id") ?: d.id
                    val sesionId = d.getString("sesionId") ?: return@forEach
                    db.asistencias().guardar(
                        AsistenciaEntity(
                            id = id,
                            sesionId = sesionId,
                            alumnoId = alumnoId,
                            estado = d.getString("estado") ?: "ASISTIO",
                            fechaHora = d.getLong("fechaHora") ?: System.currentTimeMillis(),
                            offline = !(d.getBoolean("sincronizado") ?: true)
                        )
                    )
                }
            }
        }

        fs.collection("pensiones").addSnapshotListener { snap, _ ->
            val docs = snap?.documents ?: return@addSnapshotListener
            scope.launch {
                val vinculadosIds = db.alumnosVinculados().listar().map { it.id }.toSet()
                docs.forEach { d ->
                    val alumnoId = d.getString("alumnoId") ?: return@forEach
                    if (vinculadosIds.isNotEmpty() && alumnoId !in vinculadosIds) return@forEach
                    val id = d.getString("id") ?: d.id
                    db.pensiones().guardar(
                        PensionEntity(
                            id = id,
                            alumnoId = alumnoId,
                            periodo = d.getString("periodo") ?: "",
                            monto = d.getDouble("monto") ?: 450.0,
                            vencimiento = d.getString("vencimiento") ?: "",
                            estado = d.getString("estado") ?: "PENDIENTE",
                            nroOperacionBanco = d.getString("nroOperacionBanco")
                        )
                    )
                }
            }
        }
    }

    suspend fun subirPagoPension(pensionId: String, nroOperacionBanco: String?) {
        runCatching {
            fs.collection("pensiones").document(pensionId).update(
                mapOf(
                    "estado" to "PAGADA",
                    "nroOperacionBanco" to nroOperacionBanco
                )
            ).await()
        }
    }
}
