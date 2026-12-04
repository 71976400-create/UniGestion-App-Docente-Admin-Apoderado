package pe.edu.unigestion.app_apoderado.repository

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pe.edu.unigestion.app_apoderado.local.*
import pe.edu.unigestion.app_apoderado.remote.FirestoreSync
import pe.edu.unigestion.app_apoderado.remote.RetrofitClient
import pe.edu.unigestion.app_apoderado.util.HashUtil
import java.util.UUID

class ApoderadoRepository private constructor(context: Context) {
    private val db = AppDatabase.getInstance(context)

    suspend fun inicializarSemilla() = withContext(Dispatchers.IO) {
        if (db.usuarios().listar().isEmpty()) {
            db.usuarios().guardarTodos(
                listOf(
                    UsuarioEntity("u3", "Rosa Vargas", "apoderado@uni.pe", "apoderado123", "apoderado")
                )
            )
        }

        if (db.apoderados().listar().isEmpty()) {
            // RN-06: solo se muestran alumnos vinculados y autorizados
            db.apoderados().guardar(ApoderadoEntity("apod1", "u3", "u1", true))
            db.alumnosVinculados().guardarTodos(
                listOf(
                    AlumnoVinculadoEntity("u1", "u3", "Mateo Quispe Vargas", "2026-104512", "Ing. de Sistemas", 6, true),
                    AlumnoVinculadoEntity("u2", "u3", "Lucía Quispe Vargas", "2026-108920", "Arquitectura", 3, true)
                )
            )

            // Precarga de catálogo de 30 cursos en Room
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
                    cupoMaximo = 30 + (i % 10),
                    matriculados = 20 + (i % 9)
                )
            }
            db.cursos().guardarTodos(cursosSemilla)

            // Mateo (u1): 5 cursos · Lucía (u2): 4 cursos — cada uno con C1, EP, C2, EF
            listOf(
                MatriculaEntity("m1", "u1", "c1", 16.6, "MATRICULADO", 16.0, 17.0, 16.0, 17.0, "Ing. Carlos Mendoza", "Lab 402 - Pab. A", "Lun/Mié 08:00-10:00"),
                MatriculaEntity("m2", "u1", "c2", 11.4, "MATRICULADO", 12.0, 11.0, 11.0, 11.6, "Dra. Elena Soto", "Aula 305 - Pab. B", "Mar/Jue 10:00-12:00"),
                MatriculaEntity("m3", "u1", "c3", 14.1, "MATRICULADO", 14.0, 14.0, 14.5, 14.0, "Mg. Luis Paredes", "Lab BD 204 - Pab. A", "Mié/Vie 14:00-16:00"),
                MatriculaEntity("m4", "u1", "c4", 9.6, "MATRICULADO", 10.0, 9.0, 10.0, null, "Dr. Roberto Huamán", "Lab IA 201 - Pab. C", "Jue/Vie 16:00-18:00"),
                MatriculaEntity("m5", "u1", "c27", 15.2, "MATRICULADO", 15.0, 15.0, 16.0, null, "Ing. Patricia Quispe", "Aula 504 - Pab. A", "Sáb 08:00-12:00"),
                MatriculaEntity("m6", "u2", "c12", 17.0, "MATRICULADO", 17.0, 17.0, 17.0, null, "Mg. Jorge Salazar", "Aula 201 - Pab. D", "Lun/Mié 10:00-12:00"),
                MatriculaEntity("m7", "u2", "c19", 13.5, "MATRICULADO", 13.0, 14.0, 13.0, null, "Dra. Elena Soto", "Aula 110 - Pab. B", "Mar/Jue 08:00-10:00"),
                MatriculaEntity("m8", "u2", "c29", 18.0, "MATRICULADO", 18.0, 18.0, 18.0, null, "Mg. Luis Paredes", "Auditorio Central", "Vie 14:00-17:00"),
                MatriculaEntity("m9", "u2", "c30", 15.8, "MATRICULADO", 16.0, 15.5, 16.0, null, "Ing. Carlos Mendoza", "Aula 302 - Pab. A", "Mié 16:00-18:00")
            ).forEach { db.matriculas().guardar(it) }

            db.cursosAlumno().guardarTodos(
                listOf(
                    CursoAlumnoEntity("ca1", "u1", "c1", "Desarrollo de Aplicaciones Móviles", 16.5, 10.0, 2),
                    CursoAlumnoEntity("ca2", "u1", "c2", "Base de Datos Avanzada", 11.5, 15.0, 1),
                    CursoAlumnoEntity("ca3", "u1", "c3", "Estadística Aplicada", 14.0, 6.2, 3)
                )
            )

            // 20 sesiones en c2 con 3 faltas -> 15% (alerta 15% al apoderado)
            for (i in 1..20) {
                val sid = "c2_s$i"
                db.sesiones().guardar(SesionEntity(sid, "c2", "2026-10-${(i % 28 + 1).toString().padStart(2, '0')}", "08:00", "10:00", -12.0453, -77.0311))
                val est = if (i <= 3) "FALTA" else "PRESENTE"
                db.asistencias().guardar(AsistenciaEntity("as_c2_$i", sid, "u1", est, System.currentTimeMillis() - i * 86400000L, false))
            }

            // 10 sesiones en c1 con 1 falta -> 10% (alerta 10%)
            for (i in 1..10) {
                val sid = "c1_s$i"
                db.sesiones().guardar(SesionEntity(sid, "c1", "2026-10-${(i % 28 + 1).toString().padStart(2, '0')}", "10:00", "12:00", -12.0453, -77.0311))
                val est = if (i == 1) "FALTA" else "PRESENTE"
                db.asistencias().guardar(AsistenciaEntity("as_c1_$i", sid, "u1", est, System.currentTimeMillis() - i * 86400000L, false))
            }

            db.pensiones().guardar(PensionEntity("p1", "u1", "2026-01 (Septiembre)", 650.0, "2026-09-30", "PAGADA", "BA-50112"))
            db.pensiones().guardar(PensionEntity("p2", "u1", "2026-02 (Octubre)", 650.0, "2026-10-31", "VENCIDA", null))
            db.pensiones().guardar(PensionEntity("p3", "u1", "2026-03 (Noviembre)", 650.0, "2026-11-30", "PENDIENTE", null))

            db.pensionesAlumno().guardarTodas(
                listOf(
                    PensionAlumnoEntity("p1", "u1", "2026-01 (Septiembre)", 650.0, "2026-09-30", "PAGADA", "2026-104512", "BA-50112"),
                    PensionAlumnoEntity("p2", "u1", "2026-02 (Octubre)", 650.0, "2026-10-31", "VENCIDA", "2026-104512", null),
                    PensionAlumnoEntity("p3", "u1", "2026-03 (Noviembre)", 650.0, "2026-11-30", "PENDIENTE", "2026-104512", null)
                )
            )

            db.alertas().guardarTodas(
                listOf(
                    AlertaEntity(
                        id = "al1",
                        alumnoId = "u1",
                        cursoNombre = "Base de Datos Avanzada",
                        porcentajeInasistencia = 15.0,
                        nivel = "ALERTA_15",
                        mensaje = "Mateo Quispe acumuló 15% de inasistencias. Le queda 1 falta antes del límite del 20% (RN-02).",
                        fechaHora = System.currentTimeMillis() - 3600000L
                    ),
                    AlertaEntity(
                        id = "al2",
                        alumnoId = "u1",
                        cursoNombre = "Desarrollo de Aplicaciones Móviles",
                        porcentajeInasistencia = 10.0,
                        nivel = "ADVERTENCIA_10",
                        mensaje = "Advertencia preventiva al 10% de inasistencias. Le quedan 2 faltas antes del límite del 20%.",
                        fechaHora = System.currentTimeMillis() - 7200000L
                    )
                )
            )
        }
        pullDesdeServidor("u3")
    }

    suspend fun login(correo: String, clave: String): Result<UsuarioEntity> = withContext(Dispatchers.IO) {
        inicializarSemilla()
        val u = db.usuarios().login(correo.trim(), clave.trim(), HashUtil.sha256(clave.trim()))
            ?: return@withContext Result.failure(IllegalStateException("Credenciales inválidas para Apoderado"))
        if (u.rol != "apoderado") {
            return@withContext Result.failure(IllegalStateException("Esta app es exclusiva para el rol apoderado"))
        }
        Result.success(u)
    }

    /** RFA02: registro de un nuevo apoderado en la tabla `usuarios` de Room. */
    suspend fun registrarApoderado(nombre: String, correo: String, clave: String): Result<UsuarioEntity> =
        withContext(Dispatchers.IO) {
            inicializarSemilla()
            val correoLimpio = correo.trim().lowercase()
            if (nombre.trim().length < 3) return@withContext Result.failure(IllegalStateException("Ingresa tu nombre completo"))
            if (!correoLimpio.contains("@") || !correoLimpio.endsWith(".pe")) {
                return@withContext Result.failure(IllegalStateException("Usa un correo válido terminado en .pe"))
            }
            if (clave.length < 6) return@withContext Result.failure(IllegalStateException("La contraseña requiere mínimo 6 caracteres"))
            // Se vincula al expediente familiar demo (u3) para conservar RN-06
            val nuevo = UsuarioEntity("u3", nombre.trim(), correoLimpio, HashUtil.sha256(clave.trim()), "apoderado")
            db.usuarios().guardarTodos(listOf(nuevo))
            Result.success(nuevo)
        }

    /** Guarda la referencia (URI) del voucher/foto adjuntado por el apoderado a una pensión. */
    suspend fun adjuntarVoucher(pensionId: String, uri: String) = withContext(Dispatchers.IO) {
        db.operaciones().guardar(
            OperacionPendienteEntity(
                uuidOperacion = UUID.randomUUID().toString(),
                entidad = "PENSION",
                idEntidadLocal = pensionId,
                tipoOperacion = "ADJUNTAR_VOUCHER",
                payloadJson = """{"pensionId":"$pensionId","voucherUri":"$uri"}"""
            )
        )
    }

    /** RN-06: Filtra únicamente a los hijos vinculados y con autorización activa. */
    suspend fun obtenerApoderados() = withContext(Dispatchers.IO) {
        db.apoderados().listar().filter { it.autorizado }
    }

    suspend fun obtenerCursos() = withContext(Dispatchers.IO) { db.cursos().listar() }
    suspend fun obtenerMatriculas() = withContext(Dispatchers.IO) { db.matriculas().listar() }
    suspend fun obtenerSesiones() = withContext(Dispatchers.IO) { db.sesiones().listar() }
    suspend fun obtenerAsistencias() = withContext(Dispatchers.IO) { db.asistencias().listar() }
    suspend fun obtenerPensiones() = withContext(Dispatchers.IO) { db.pensiones().listar() }
    suspend fun obtenerOperacionesPendientes() = withContext(Dispatchers.IO) { db.operaciones().pendientes() }

    /**
     * RN-04 / RN-08: Pago de pensión confirmado con el núcleo de Banco Andino vía backend Neon.
     * Solo envía código de recaudación y monto, jamás notas ni asistencias.
     */
    suspend fun pagarPension(pensionId: String, nroOperacion: String): Result<Unit> = withContext(Dispatchers.IO) {
        val lista = db.pensiones().listar()
        val pen = lista.find { it.id == pensionId } ?: return@withContext Result.failure(Exception("Pensión no encontrada"))

        val respRemota = runCatching {
            RetrofitClient.api.qrPension("Bearer demo-jwt", pensionId)
        }.getOrNull()

        val nroFinal = respRemota?.body()?.nroOperacionBanco ?: nroOperacion
        val okRemoto = respRemota?.isSuccessful == true

        val uuid = UUID.randomUUID().toString()
        db.operaciones().guardar(
            OperacionPendienteEntity(
                uuidOperacion = uuid,
                entidad = "PENSION",
                idEntidadLocal = pensionId,
                tipoOperacion = "PAGO_QR_BANCO_ANDINO",
                payloadJson = """{"pensionId":"$pensionId","codigoRecaudacion":"2026104512","monto":${pen.monto},"nroOperacionBanco":"$nroFinal"}""",
                estado = if (okRemoto) OperacionPendienteEntity.ESTADO_SINCRONIZADO else OperacionPendienteEntity.ESTADO_PENDIENTE
            )
        )
        db.pensiones().guardar(pen.copy(estado = "PAGADA", nroOperacionBanco = nroFinal))
        FirestoreSync.subirPagoPension(pensionId, nroFinal)
        Result.success(Unit)
    }

    /** Descarga los datos actualizados de los hijos vinculados desde Neon PostgreSQL hacia Room. */
    suspend fun pullDesdeServidor(usuarioId: String = "u3") = withContext(Dispatchers.IO) {
        runCatching {
            val resp = RetrofitClient.api.resumenApoderado(usuarioId)
            if (!resp.isSuccessful) return@runCatching
            val body = resp.body() ?: return@runCatching
            if (body.alumnosVinculados.isNotEmpty()) {
                db.alumnosVinculados().guardarTodos(body.alumnosVinculados.map {
                    AlumnoVinculadoEntity(it.id, it.apoderadoId, it.nombre, it.codigo, it.carrera, it.ciclo, it.autorizado)
                })
                body.alumnosVinculados.forEach {
                    db.apoderados().guardar(ApoderadoEntity("apod_${it.id}", it.apoderadoId, it.id, it.autorizado))
                }
            }
            if (body.cursos.isNotEmpty()) {
                db.cursos().guardarTodos(body.cursos.map {
                    CursoEntity(it.id, it.nombre, it.facultad, it.ciclo, it.modalidad, it.cupoMaximo, it.matriculados)
                })
            }
            val cursoMap = body.cursos.associateBy { it.id }
            body.matriculas.forEach { m ->
                val c = cursoMap[m.cursoId]
                db.matriculas().guardar(
                    MatriculaEntity(
                        id = m.id,
                        alumnoId = m.alumnoId,
                        cursoId = m.cursoId,
                        nota = m.nota,
                        estado = m.estado,
                        notaC1 = m.notaC1,
                        notaEP = m.notaEP,
                        notaC2 = m.notaC2,
                        notaEF = m.notaEF,
                        docente = c?.docente ?: "Ing. Carlos Mendoza",
                        aula = c?.aula ?: "Lab 402",
                        horario = c?.horario ?: "Lun/Mié 08:00-10:00"
                    )
                )
            }
            body.sesiones.forEach { s ->
                db.sesiones().guardar(SesionEntity(s.id, s.cursoId, s.fecha, s.inicio, s.fin, s.latitud, s.longitud))
            }
            body.asistencias.forEach { a ->
                db.asistencias().guardar(AsistenciaEntity(a.id, a.sesionId, a.alumnoId, a.estado, a.fechaHora, !a.sincronizado))
            }
            body.pensiones.forEach { p ->
                db.pensiones().guardar(PensionEntity(p.id, p.alumnoId, p.periodo, p.monto, p.vencimiento, p.estado, p.nroOperacionBanco))
            }
            db.syncMetadata().guardar(SyncMetadataEntity("apoderado_sync", System.currentTimeMillis(), "neon_v1"))
        }
    }

    suspend fun sincronizarPendientes(): Int = withContext(Dispatchers.IO) {
        val pends = db.operaciones().pendientes()
        var procesadas = 0
        for (op in pends) {
            db.operaciones().actualizar(op.copy(estado = OperacionPendienteEntity.ESTADO_ENVIANDO))
            val ok = runCatching {
                RetrofitClient.api.qrPension("Bearer demo-jwt", op.idEntidadLocal).isSuccessful
            }.getOrDefault(false)
            if (ok) {
                db.operaciones().actualizar(op.copy(estado = OperacionPendienteEntity.ESTADO_SINCRONIZADO))
                procesadas++
            } else {
                db.operaciones().actualizar(op.copy(estado = OperacionPendienteEntity.ESTADO_PENDIENTE))
            }
        }
        pullDesdeServidor("u3")
        procesadas
    }

    companion object {
        @Volatile private var instance: ApoderadoRepository? = null
        fun getInstance(context: Context): ApoderadoRepository {
            return instance ?: synchronized(this) {
                instance ?: ApoderadoRepository(context).also { instance = it }
            }
        }
    }
}
