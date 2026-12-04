package pe.edu.unigestion.app_docente_admin.remote

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import pe.edu.unigestion.app_docente_admin.local.*

/**
 * Sincronizador en tiempo real con Cloud Firestore (unigestion-peru-a2c3c) para Docente/Admin.
 */
object FirestoreSync {

    private val fs by lazy { Firebase.firestore }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile private var escuchando = false

    fun iniciarEscuchaTiempoReal(context: Context) {
        if (escuchando) return
        escuchando = true
        val db = AppDatabase.getInstance(context)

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
                docs.forEach { d ->
                    val id = d.getString("id") ?: d.id
                    val alumnoId = d.getString("alumnoId") ?: return@forEach
                    val cursoId = d.getString("cursoId") ?: return@forEach
                    db.matriculas().guardar(
                        MatriculaEntity(
                            id = id,
                            alumnoId = alumnoId,
                            cursoId = cursoId,
                            nota = d.getDouble("nota"),
                            estado = d.getString("estado") ?: "MATRICULADO",
                            alumnoNombre = d.getString("alumnoNombre") ?: "Estudiante ($alumnoId)",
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
                docs.forEach { d ->
                    val id = d.getString("id") ?: d.id
                    val sesionId = d.getString("sesionId") ?: return@forEach
                    val alumnoId = d.getString("alumnoId") ?: return@forEach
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

        fs.collection("justificaciones").addSnapshotListener { snap, _ ->
            val docs = snap?.documents ?: return@addSnapshotListener
            scope.launch {
                docs.forEach { d ->
                    val id = d.getString("id") ?: d.id
                    val asistenciaId = d.getString("asistenciaId") ?: return@forEach
                    db.justificaciones().guardar(
                        JustificacionEntity(
                            id = id,
                            asistenciaId = asistenciaId,
                            motivo = d.getString("motivo") ?: "",
                            evidenciaUrl = d.getString("evidenciaUrl") ?: "",
                            estado = d.getString("estado") ?: "PENDIENTE"
                        )
                    )
                }
            }
        }

        fs.collection("pensiones").addSnapshotListener { snap, _ ->
            val docs = snap?.documents ?: return@addSnapshotListener
            scope.launch {
                docs.forEach { d ->
                    val id = d.getString("id") ?: d.id
                    val alumnoId = d.getString("alumnoId") ?: return@forEach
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

        fs.collection("riesgo_alumno").addSnapshotListener { snap, _ ->
            val docs = snap?.documents ?: return@addSnapshotListener
            scope.launch {
                docs.forEach { d ->
                    val id = d.getString("id") ?: d.id
                    val alumnoId = d.getString("alumnoId") ?: return@forEach
                    val cursoId = d.getString("cursoId") ?: return@forEach
                    db.riesgos().guardar(
                        RiesgoEntity(
                            id = id,
                            alumnoId = alumnoId,
                            cursoId = cursoId,
                            riesgo = d.getDouble("riesgo") ?: 0.0,
                            factoresJson = d.getString("factoresJson") ?: "",
                            fecha = d.getString("fecha") ?: ""
                        )
                    )
                }
            }
        }
    }

    suspend fun subirNotas(matriculaId: String, c1: Double, ep: Double, c2: Double, ef: Double, pf: Double) {
        runCatching {
            fs.collection("matriculas").document(matriculaId).update(
                mapOf(
                    "notaC1" to c1,
                    "notaEP" to ep,
                    "notaC2" to c2,
                    "notaEF" to ef,
                    "nota" to pf
                )
            ).await()
        }
    }

    suspend fun subirJustificacionResuelta(justId: String, estado: String, asistenciaId: String?) {
        runCatching {
            fs.collection("justificaciones").document(justId).update("estado", estado).await()
            if (estado == "APROBADA" && asistenciaId != null) {
                fs.collection("asistencias").document(asistenciaId).update("estado", "JUSTIFICADA").await()
            }
        }
    }

    suspend fun subirCierreSesion(sesionId: String, fin: String, faltas: List<AsistenciaEntity>) {
        runCatching {
            fs.collection("sesiones").document(sesionId).update("fin", fin).await()
            for (f in faltas) {
                fs.collection("asistencias").document(f.id).set(
                    hashMapOf(
                        "id" to f.id,
                        "uuidOperacion" to f.id,
                        "sesionId" to f.sesionId,
                        "alumnoId" to f.alumnoId,
                        "estado" to f.estado,
                        "fechaHora" to f.fechaHora,
                        "sincronizado" to true
                    )
                ).await()
            }
        }
    }

    suspend fun subirAccionApoyo(acc: AccionApoyoEntity) {
        runCatching {
            fs.collection("acciones_apoyo").document(acc.id).set(
                hashMapOf(
                    "id" to acc.id,
                    "alumnoId" to acc.alumnoId,
                    "tipo" to acc.tipo,
                    "nota" to acc.nota,
                    "fecha" to acc.fecha
                )
            ).await()
        }
    }

    suspend fun subirCupoCurso(cursoId: String, cupoMaximo: Int) {
        runCatching {
            fs.collection("cursos").document(cursoId).update("cupoMaximo", cupoMaximo).await()
        }
    }
}
