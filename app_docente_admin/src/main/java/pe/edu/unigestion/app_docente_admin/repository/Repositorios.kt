package pe.edu.unigestion.app_docente_admin.repository

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pe.edu.unigestion.app_docente_admin.domain.ModeloRiesgoML01
import pe.edu.unigestion.app_docente_admin.local.*
import pe.edu.unigestion.app_docente_admin.remote.*
import pe.edu.unigestion.app_docente_admin.util.HashUtil
import java.util.UUID
import kotlin.math.roundToInt

class DocenteRepository private constructor(context: Context) {
    private val db = AppDatabase.getInstance(context)

    suspend fun inicializarSemilla() = withContext(Dispatchers.IO) {
        if (db.usuarios().listar().isEmpty()) {
            db.usuarios().guardarTodos(
                listOf(
                    UsuarioEntity("u2", "Ing. Carlos Mendoza", "docente@uni.pe", "docente123", "docente"),
                    UsuarioEntity("u4", "Lic. Ana Torres", "admin@uni.pe", "admin123", "administrativo")
                )
            )
        }

        if (db.cursos().listar().isEmpty()) {
            val nombres = listOf(
                "Desarrollo de Aplicaciones Móviles", "Arquitectura de Software", "Base de Datos Avanzada",
                "Inteligencia Artificial", "Ciberseguridad", "Sistemas Operativos", "Redes de Computadoras",
                "Gestión de Proyectos de TI", "Contabilidad Financiera", "Marketing Digital",
                "Finanzas Corporativas", "Administración de Empresas", "Derecho Constitucional",
                "Derecho Penal", "Derecho Civil", "Anatomía Humana", "Fisiología", "Farmacología",
                "Psicología General", "Sociología", "Filosofía del Derecho", "Estructura de Datos",
                "Algoritmos y Programación", "Cálculo Multivariable", "Física General",
                "Química Orgánica", "Estadística Aplicada", "Economía General",
                "Liderazgo y Ética", "Comunicación Efectiva"
            )
            val facultades = listOf("Ingeniería", "Ciencias Empresariales", "Derecho", "Salud", "Humanidades")
            val modalidades = listOf("Presencial", "Virtual")

            val cursosSemilla = nombres.mapIndexed { i, nombre ->
                CursoEntity(
                    id = "c${i + 1}",
                    nombre = nombre,
                    facultad = facultades[i % facultades.size],
                    ciclo = (i % 10) + 1,
                    modalidad = modalidades[i % modalidades.size],
                    cupoMaximo = 35 + (i % 6),
                    matriculados = 24 + (i % 8)
                )
            }
            db.cursos().guardarTodos(cursosSemilla)

            // Secciones y Salones asignados a docentes (múltiples cursos por docente)
            db.secciones().guardarTodas(
                listOf(
                    SeccionEntity("sec1", "c1", "NRC-4101", "u2", "Lab 402 - Pab. A", "Lun/Mié 08:00-10:00", 35, 31, "Ing. Carlos Mendoza"),
                    SeccionEntity("sec2", "c2", "NRC-4102", "u2", "Aula 305 - Pab. B", "Mar/Jue 10:00-12:00", 35, 29, "Ing. Carlos Mendoza"),
                    SeccionEntity("sec3", "c3", "NRC-4103", "u2", "Lab BD 204 - Pab. A", "Mié/Vie 14:00-16:00", 40, 34, "Ing. Carlos Mendoza"),
                    SeccionEntity("sec4", "c4", "NRC-4104", "u2", "Lab IA 201 - Pab. C", "Jue/Vie 16:00-18:00", 30, 27, "Dra. Elena Soto"),
                    SeccionEntity("sec5", "c5", "NRC-4105", "u2", "Auditorio Central", "Vie 18:00-21:00", 45, 38, "Mg. Luis Paredes"),
                    SeccionEntity("sec6", "c6", "NRC-4106", "u2", "Aula 504 - Pab. A", "Sáb 08:00-12:00", 35, 25, "Dr. Roberto Huamán")
                )
            )

            // Matrículas con las 4 notas por curso: C1 (20%), EP (25%), C2 (20%), EF (35%)
            val matriculasSemilla = listOf(
                MatriculaEntity("m1", "u1", "c1", 10.6, "MATRICULADO", "Mateo Quispe Vargas", 11.0, 10.0, 11.0, 10.5),
                MatriculaEntity("m2", "u2", "c1", 17.5, "MATRICULADO", "Valeria Ramírez Soto", 17.0, 18.0, 17.0, 17.8),
                MatriculaEntity("m3", "u3", "c1", 14.3, "MATRICULADO", "Diego Huamán Flores", 14.0, 15.0, 14.0, 14.1),
                MatriculaEntity("m4", "u1", "c2", 13.8, "MATRICULADO", "Mateo Quispe Vargas", 14.0, 13.0, 14.0, 14.1),
                MatriculaEntity("m5", "u2", "c2", 16.4, "MATRICULADO", "Valeria Ramírez Soto", 16.0, 17.0, 16.0, 16.4),
                MatriculaEntity("m6", "u3", "c2", 8.9, "MATRICULADO", "Diego Huamán Flores", 9.0, 8.5, 9.0, 9.1),
                MatriculaEntity("m7", "u1", "c3", 15.1, "MATRICULADO", "Mateo Quispe Vargas", 15.0, 15.0, 15.5, 15.0),
                MatriculaEntity("m8", "u2", "c3", 18.2, "MATRICULADO", "Valeria Ramírez Soto", 18.0, 18.5, 18.0, 18.2),
                MatriculaEntity("m9", "u1", "c4", 16.0, "MATRICULADO", "Mateo Quispe Vargas", 16.0, 16.0, 16.0, 16.0),
                MatriculaEntity("m10", "u2", "c5", 15.5, "MATRICULADO", "Valeria Ramírez Soto", 15.0, 16.0, 15.0, 15.7)
            )
            matriculasSemilla.forEach { db.matriculas().guardar(it) }

            db.sesiones().guardar(SesionEntity("s1", "c1", "2026-11-11", "08:00", null, -12.0453, -77.0311))
            db.sesiones().guardar(SesionEntity("s2", "c2", "2026-11-11", "10:00", null, -12.0453, -77.0311))
            db.sesiones().guardar(SesionEntity("s3", "c3", "2026-11-11", "14:00", null, -12.0453, -77.0311))

            db.asistencias().guardar(AsistenciaEntity("as1", "s1", "u1", "FALTA", System.currentTimeMillis() - 86400000, false))
            db.asistencias().guardar(AsistenciaEntity("as2", "s1", "u2", "PRESENTE", System.currentTimeMillis() - 3600000, false))
            db.asistencias().guardar(AsistenciaEntity("as3", "s1", "u3", "PRESENTE", System.currentTimeMillis() - 1800000, false))

            db.justificaciones().guardar(
                JustificacionEntity(
                    "j1",
                    "as1",
                    "Certificado médico EsSalud Huancayo por descanso prescrito",
                    "content://evidencias/certificado_essalud_001.pdf",
                    "PENDIENTE"
                )
            )
            db.justificaciones().guardar(
                JustificacionEntity(
                    "j2",
                    "as2",
                    "Representación estudiantil en hackathon nacional",
                    "content://evidencias/oficio_decanato_ingenieria.pdf",
                    "APROBADA"
                )
            )

            db.pensiones().guardar(PensionEntity("p1", "u1", "2026-02", 650.0, "2026-10-31", "VENCIDA", null))
            db.pensiones().guardar(PensionEntity("p2", "u2", "2026-02", 650.0, "2026-10-31", "PAGADA", "BA-61208"))
            db.pensiones().guardar(PensionEntity("p3", "u3", "2026-03", 650.0, "2026-11-30", "PENDIENTE", null))

            val r1 = ModeloRiesgoML01.calcularRiesgo(18.0, 9.0, 2, true, true)
            val r2 = ModeloRiesgoML01.calcularRiesgo(12.0, 11.5, 1, false, false)
            val r3 = ModeloRiesgoML01.calcularRiesgo(4.0, 17.5, 0, false, false)

            db.riesgos().guardar(RiesgoEntity("r1", "u1", "c1", r1, "18% faltas · EP 10.0 · 2 entregas faltantes · pensión vencida · noche", "2026-11-11"))
            db.riesgos().guardar(RiesgoEntity("r2", "u3", "c2", r2, "12% faltas · EP 8.5 · 1 entrega faltante", "2026-11-11"))
            db.riesgos().guardar(RiesgoEntity("r3", "u2", "c1", r3, "4% faltas · EP 18.0 · 0 entregas faltantes", "2026-11-11"))
        }
        pullDesdeServidor()
    }

    suspend fun login(correo: String, clave: String): Result<UsuarioEntity> = withContext(Dispatchers.IO) {
        inicializarSemilla()
        val u = db.usuarios().login(correo.trim(), clave.trim(), HashUtil.sha256(clave.trim()))
            ?: return@withContext Result.failure(IllegalStateException("Credenciales inválidas para Docente/Admin"))
        if (u.rol != "docente" && u.rol != "administrativo") {
            return@withContext Result.failure(IllegalStateException("Rol no autorizado en este módulo"))
        }
        Result.success(u)
    }

    suspend fun registrarUsuario(nombre: String, correo: String, clave: String, rol: String): Result<UsuarioEntity> =
        withContext(Dispatchers.IO) {
            inicializarSemilla()
            val correoLimpio = correo.trim().lowercase()
            if (nombre.trim().length < 3) {
                return@withContext Result.failure(IllegalStateException("Ingresa el nombre completo (mín. 3 letras)"))
            }
            if (!correoLimpio.contains("@") || !correoLimpio.endsWith(".pe")) {
                return@withContext Result.failure(IllegalStateException("Usa un correo institucional terminado en .pe"))
            }
            if (clave.length < 6) {
                return@withContext Result.failure(IllegalStateException("La contraseña debe tener al menos 6 caracteres"))
            }
            val rolValido = if (rol == "administrativo") "administrativo" else "docente"
            val nuevo = UsuarioEntity(
                id = "u_${UUID.randomUUID().toString().take(6)}",
                nombre = nombre.trim(),
                correo = correoLimpio,
                clave = HashUtil.sha256(clave.trim()),
                rol = rolValido
            )
            db.usuarios().guardarTodos(listOf(nuevo))
            Result.success(nuevo)
        }

    suspend fun obtenerCursos() = withContext(Dispatchers.IO) { db.cursos().listar() }
    suspend fun obtenerSecciones() = withContext(Dispatchers.IO) { db.secciones().listar() }
    suspend fun obtenerMatriculas() = withContext(Dispatchers.IO) { db.matriculas().listar() }
    suspend fun obtenerSesiones() = withContext(Dispatchers.IO) { db.sesiones().listar() }
    suspend fun obtenerAsistencias() = withContext(Dispatchers.IO) { db.asistencias().listar() }
    suspend fun obtenerJustificaciones() = withContext(Dispatchers.IO) { db.justificaciones().listar() }
    suspend fun obtenerPensiones() = withContext(Dispatchers.IO) { db.pensiones().listar() }
    suspend fun obtenerRiesgos() = withContext(Dispatchers.IO) { db.riesgos().listar() }
    suspend fun obtenerAcciones() = withContext(Dispatchers.IO) { db.acciones().listar() }
    suspend fun obtenerOperacionesPendientes() = withContext(Dispatchers.IO) { db.operaciones().pendientes() }

    /**
     * Cierra la sesión activa (RN-01 / RF-D02):
     * Los alumnos matriculados en el curso que no hayan marcado PRESENTE pasan automáticamente a FALTA.
     */
    suspend fun cerrarSesionAsistencia(sesionId: String) = withContext(Dispatchers.IO) {
        val sesiones = db.sesiones().listar()
        val sesion = sesiones.find { it.id == sesionId } ?: sesiones.firstOrNull() ?: return@withContext
        db.sesiones().guardar(sesion.copy(fin = "10:00"))

        val matriculadosCurso = db.matriculas().listar().filter { it.cursoId == sesion.cursoId }
        val asistenciasSesion = db.asistencias().listar().filter { it.sesionId == sesion.id }
        val marcadosIds = asistenciasSesion.map { it.alumnoId }.toSet()

        val faltasGeneradas = mutableListOf<AsistenciaEntity>()
        for (mat in matriculadosCurso) {
            if (mat.alumnoId !in marcadosIds) {
                val falta = AsistenciaEntity(
                    id = UUID.randomUUID().toString(),
                    sesionId = sesion.id,
                    alumnoId = mat.alumnoId,
                    estado = "FALTA",
                    fechaHora = System.currentTimeMillis(),
                    offline = false
                )
                db.asistencias().guardar(falta)
                faltasGeneradas += falta
            }
        }
        FirestoreSync.subirCierreSesion(sesion.id, "10:00", faltasGeneradas)

        val uuidOp = UUID.randomUUID().toString()
        val okRemoto = runCatching {
            RetrofitClient.api.cerrar("Bearer demo-jwt", sesion.id, CierreRequest(uuidOp)).isSuccessful
        }.getOrDefault(false)
        db.operaciones().guardar(
            OperacionPendienteEntity(
                uuidOperacion = uuidOp,
                entidad = "SESION",
                idEntidadLocal = sesion.id,
                tipoOperacion = "CIERRE_SESION",
                payloadJson = """{"sesionId":"${sesion.id}","fin":"10:00"}""",
                estado = if (okRemoto) OperacionPendienteEntity.ESTADO_SINCRONIZADO else OperacionPendienteEntity.ESTADO_PENDIENTE
            )
        )
    }

    suspend fun actualizarJustificacion(id: String, estado: String) = withContext(Dispatchers.IO) {
        val lista = db.justificaciones().listar()
        val item = lista.find { it.id == id } ?: return@withContext
        val mod = item.copy(estado = estado)
        db.justificaciones().guardar(mod)

        if (estado == "APROBADA") {
            val asisList = db.asistencias().listar()
            val asis = asisList.find { it.id == item.asistenciaId }
            if (asis != null) {
                db.asistencias().guardar(asis.copy(estado = "JUSTIFICADA"))
            }
        }
        FirestoreSync.subirJustificacionResuelta(id, estado, item.asistenciaId)

        val uuidOp = UUID.randomUUID().toString()
        val okRemoto = runCatching {
            RetrofitClient.api.resolverJustificacion("Bearer demo-jwt", id, ResolverJustificacionRequest(uuidOp, estado)).isSuccessful
        }.getOrDefault(false)
        db.operaciones().guardar(
            OperacionPendienteEntity(
                uuidOperacion = uuidOp,
                entidad = "JUSTIFICACION",
                idEntidadLocal = id,
                tipoOperacion = "RESOLUCION",
                payloadJson = """{"id":"$id","estado":"$estado"}""",
                estado = if (okRemoto) OperacionPendienteEntity.ESTADO_SINCRONIZADO else OperacionPendienteEntity.ESTADO_PENDIENTE
            )
        )
    }

    suspend fun actualizarNota(matriculaId: String, nuevaNota: Double) = withContext(Dispatchers.IO) {
        val matList = db.matriculas().listar()
        val mat = matList.find { it.id == matriculaId } ?: return@withContext
        db.matriculas().guardar(mat.copy(nota = nuevaNota))

        val uuidOp = UUID.randomUUID().toString()
        db.operaciones().guardar(
            OperacionPendienteEntity(
                uuidOperacion = uuidOp,
                entidad = "MATRICULA",
                idEntidadLocal = matriculaId,
                tipoOperacion = "ACTUALIZAR_NOTA",
                payloadJson = """{"matriculaId":"$matriculaId","nota":$nuevaNota}"""
            )
        )
    }

    /**
     * Actualiza las 4 evaluaciones del curso: C1 (20%), EP (25%), C2 (20%) y EF (35%),
     * calculando el Promedio Final ponderado (PF) automáticamente y recalculando el riesgo ML-01.
     */
    suspend fun actualizarNotasEvaluacion(
        matriculaId: String,
        c1: Double,
        ep: Double,
        c2: Double,
        ef: Double
    ): Double = withContext(Dispatchers.IO) {
        val pf = ((0.20 * c1 + 0.25 * ep + 0.20 * c2 + 0.35 * ef) * 10.0).roundToInt() / 10.0
        val matList = db.matriculas().listar()
        val mat = matList.find { it.id == matriculaId } ?: return@withContext pf
        db.matriculas().guardar(
            mat.copy(
                nota = pf,
                notaC1 = c1,
                notaEP = ep,
                notaC2 = c2,
                notaEF = ef
            )
        )
        FirestoreSync.subirNotas(matriculaId, c1, ep, c2, ef, pf)

        val uuidOp = UUID.randomUUID().toString()
        val okRemoto = runCatching {
            RetrofitClient.api.actualizarNotas(
                matriculaId,
                NotasUpdateRequest(c1, ep, c2, ef, pf)
            ).isSuccessful
        }.getOrDefault(false)
        db.operaciones().guardar(
            OperacionPendienteEntity(
                uuidOperacion = uuidOp,
                entidad = "MATRICULA",
                idEntidadLocal = matriculaId,
                tipoOperacion = "ACTUALIZAR_NOTAS_4",
                payloadJson = """{"matriculaId":"$matriculaId","c1":$c1,"ep":$ep,"c2":$c2,"ef":$ef,"pf":$pf}""",
                estado = if (okRemoto) OperacionPendienteEntity.ESTADO_SINCRONIZADO else OperacionPendienteEntity.ESTADO_PENDIENTE
            )
        )
        pf
    }

    suspend fun registrarAccionApoyo(alumnoId: String, tipo: String, nota: String) = withContext(Dispatchers.IO) {
        val uuid = UUID.randomUUID().toString()
        val acc = AccionApoyoEntity(uuid, alumnoId, tipo, nota, "2026-11-25")
        db.acciones().guardar(acc)
        FirestoreSync.subirAccionApoyo(acc)
        val okRemoto = runCatching {
            RetrofitClient.api.registrarAccionApoyo(AccionApoyoRequest(uuid, alumnoId, tipo, nota, acc.fecha)).isSuccessful
        }.getOrDefault(false)
        db.operaciones().guardar(
            OperacionPendienteEntity(
                uuidOperacion = uuid,
                entidad = "ACCION_APOYO",
                idEntidadLocal = uuid,
                tipoOperacion = "CREACION",
                payloadJson = """{"alumnoId":"$alumnoId","tipo":"$tipo","nota":"$nota"}""",
                estado = if (okRemoto) OperacionPendienteEntity.ESTADO_SINCRONIZADO else OperacionPendienteEntity.ESTADO_PENDIENTE
            )
        )
    }

    suspend fun actualizarCupo(cursoId: String, nuevoCupo: Int) = withContext(Dispatchers.IO) {
        val cList = db.cursos().listar()
        val c = cList.find { it.id == cursoId } ?: return@withContext
        db.cursos().guardar(c.copy(cupoMaximo = nuevoCupo))
        FirestoreSync.subirCupoCurso(cursoId, nuevoCupo)
        runCatching {
            RetrofitClient.api.actualizarCurso(cursoId, CursoUpdateRequest(cupoMaximo = nuevoCupo))
        }
    }

    /**
     * CRUD Administrativo de Salones, Secciones, Asignación de Docentes, Horarios y Cupos.
     */
    suspend fun guardarSeccion(seccion: SeccionEntity) = withContext(Dispatchers.IO) {
        db.secciones().guardar(seccion)
        val c = db.cursos().listar().find { it.id == seccion.cursoId }
        if (c != null) {
            db.cursos().guardar(c.copy(cupoMaximo = seccion.cupoMaximo))
        }
        val uuidOp = UUID.randomUUID().toString()
        db.operaciones().guardar(
            OperacionPendienteEntity(
                uuidOperacion = uuidOp,
                entidad = "SECCION",
                idEntidadLocal = seccion.id,
                tipoOperacion = "UPSERT_SECCION",
                payloadJson = """{"id":"${seccion.id}","cursoId":"${seccion.cursoId}","aula":"${seccion.aula}","docente":"${seccion.docenteNombre}","cupo":${seccion.cupoMaximo}}"""
            )
        )
    }

    suspend fun eliminarSeccion(seccionId: String) = withContext(Dispatchers.IO) {
        db.secciones().eliminarPorId(seccionId)
        val uuidOp = UUID.randomUUID().toString()
        db.operaciones().guardar(
            OperacionPendienteEntity(
                uuidOperacion = uuidOp,
                entidad = "SECCION",
                idEntidadLocal = seccionId,
                tipoOperacion = "DELETE_SECCION",
                payloadJson = """{"id":"$seccionId"}"""
            )
        )
    }

    /** Descarga el estado más reciente desde backend_unigestion (Neon PostgreSQL) hacia Room. */
    suspend fun pullDesdeServidor() = withContext(Dispatchers.IO) {
        runCatching {
            val resp = RetrofitClient.api.resumenDocente()
            if (!resp.isSuccessful) return@runCatching
            val body = resp.body() ?: return@runCatching
            if (body.cursos.isNotEmpty()) {
                db.cursos().guardarTodos(body.cursos.map {
                    CursoEntity(it.id, it.nombre, it.facultad, it.ciclo, it.modalidad, it.cupoMaximo, it.matriculados)
                })
            }
            body.matriculas.forEach {
                db.matriculas().guardar(
                    MatriculaEntity(
                        id = it.id,
                        alumnoId = it.alumnoId,
                        cursoId = it.cursoId,
                        nota = it.nota,
                        estado = it.estado,
                        alumnoNombre = it.alumnoNombre ?: "Estudiante (${it.alumnoId})",
                        notaC1 = it.notaC1,
                        notaEP = it.notaEP,
                        notaC2 = it.notaC2,
                        notaEF = it.notaEF
                    )
                )
            }
            body.sesiones.forEach {
                db.sesiones().guardar(SesionEntity(it.id, it.cursoId, it.fecha, it.inicio, it.fin, it.latitud, it.longitud))
            }
            body.asistencias.forEach {
                db.asistencias().guardar(AsistenciaEntity(it.id, it.sesionId, it.alumnoId, it.estado, it.fechaHora, !it.sincronizado))
            }
            body.justificaciones.forEach {
                db.justificaciones().guardar(JustificacionEntity(it.id, it.asistenciaId, it.motivo, it.evidenciaUrl, it.estado))
            }
            body.pensiones.forEach {
                db.pensiones().guardar(PensionEntity(it.id, it.alumnoId, it.periodo, it.monto, it.vencimiento, it.estado, it.nroOperacionBanco))
            }
            body.riesgos.forEach {
                db.riesgos().guardar(RiesgoEntity(it.id, it.alumnoId, it.cursoId, it.riesgo, it.factoresJson, it.fecha))
            }
            body.accionesApoyo.forEach {
                db.acciones().guardar(AccionApoyoEntity(it.id, it.alumnoId, it.tipo, it.nota, it.fecha))
            }
            db.syncMetadata().guardar(SyncMetadataEntity("docente_sync", System.currentTimeMillis(), "neon_v1"))
        }
    }

    suspend fun sincronizarPendientes(): Int = withContext(Dispatchers.IO) {
        val pends = db.operaciones().pendientes()
        var procesadas = 0
        for (op in pends) {
            db.operaciones().actualizar(op.copy(estado = OperacionPendienteEntity.ESTADO_ENVIANDO))
            val ok = runCatching {
                when (op.entidad) {
                    "SESION" -> RetrofitClient.api.cerrar("Bearer demo-jwt", op.idEntidadLocal, CierreRequest(op.uuidOperacion)).isSuccessful
                    "JUSTIFICACION" -> RetrofitClient.api.resolverJustificacion("Bearer demo-jwt", op.idEntidadLocal, ResolverJustificacionRequest(op.uuidOperacion, "APROBADA")).isSuccessful
                    "MATRICULA" -> {
                        val m = db.matriculas().listar().find { it.id == op.idEntidadLocal }
                        if (m != null) {
                            RetrofitClient.api.actualizarNotas(
                                m.id,
                                NotasUpdateRequest(m.notaC1 ?: 0.0, m.notaEP ?: 0.0, m.notaC2 ?: 0.0, m.notaEF ?: 0.0, m.nota ?: 0.0)
                            ).isSuccessful
                        } else true
                    }
                    "ACCION_APOYO" -> {
                        val a = db.acciones().listar().find { it.id == op.idEntidadLocal }
                        if (a != null) {
                            RetrofitClient.api.registrarAccionApoyo(AccionApoyoRequest(a.id, a.alumnoId, a.tipo, a.nota, a.fecha)).isSuccessful
                        } else true
                    }
                    else -> true
                }
            }.getOrDefault(false)
            if (ok) {
                db.operaciones().actualizar(op.copy(estado = OperacionPendienteEntity.ESTADO_SINCRONIZADO))
                procesadas++
            } else {
                db.operaciones().actualizar(op.copy(estado = OperacionPendienteEntity.ESTADO_PENDIENTE))
            }
        }
        pullDesdeServidor()
        procesadas
    }

    companion object {
        @Volatile private var instance: DocenteRepository? = null
        fun getInstance(context: Context): DocenteRepository {
            return instance ?: synchronized(this) {
                instance ?: DocenteRepository(context).also { instance = it }
            }
        }
    }
}
