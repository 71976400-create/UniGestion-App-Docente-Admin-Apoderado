package pe.edu.unigestion.app_docente_admin.remote

data class LoginRequest(val email: String, val password: String)

data class LoginResponse(val token: String, val rol: String, val nombre: String)

data class SesionRequest(val uuid: String, val cursoId: String)

data class QrResponse(val token: String, val segundos: Int, val sesionId: String)

data class CierreRequest(val uuid: String)

data class ResolverJustificacionRequest(val uuid: String, val estado: String = "APROBADA")

data class RiesgoResponse(
    val alumnoId: String,
    val cursoId: String,
    val riesgo: Double,
    val factoresJson: String
)

data class TableroResponse(
    val inasistenciaPromedio: Double,
    val alumnosSobreLimite: Int,
    val promedioGeneral: Double,
    val pensionesAlDia: Double
)

data class MensajeResponse(val mensaje: String)

data class NotasUpdateRequest(
    val notaC1: Double,
    val notaEP: Double,
    val notaC2: Double,
    val notaEF: Double,
    val nota: Double
)

data class CursoUpdateRequest(
    val cupoMaximo: Int? = null,
    val docente: String? = null,
    val aula: String? = null,
    val horario: String? = null
)

data class AccionApoyoRequest(
    val id: String,
    val alumnoId: String,
    val tipo: String,
    val nota: String,
    val fecha: String
)

data class CursoRemoteDto(
    val id: String,
    val nombre: String,
    val facultad: String,
    val ciclo: Int,
    val modalidad: String,
    val cupoMaximo: Int,
    val matriculados: Int,
    val docente: String = "Ing. Carlos Mendoza",
    val aula: String = "Lab 402",
    val horario: String = "Lun/Mié 08:00-10:00"
)

data class MatriculaRemoteDto(
    val id: String,
    val alumnoId: String,
    val cursoId: String,
    val nota: Double?,
    val estado: String,
    val alumnoNombre: String? = null,
    val notaC1: Double? = null,
    val notaEP: Double? = null,
    val notaC2: Double? = null,
    val notaEF: Double? = null
)

data class SesionRemoteDto(
    val id: String,
    val cursoId: String,
    val fecha: String,
    val inicio: String,
    val fin: String?,
    val latitud: Double,
    val longitud: Double
)

data class AsistenciaRemoteDto(
    val id: String,
    val sesionId: String,
    val alumnoId: String,
    val estado: String,
    val fechaHora: Long,
    val sincronizado: Boolean = true
)

data class JustificacionRemoteDto(
    val id: String,
    val asistenciaId: String,
    val motivo: String,
    val evidenciaUrl: String,
    val estado: String
)

data class PensionRemoteDto(
    val id: String,
    val alumnoId: String,
    val periodo: String,
    val monto: Double,
    val vencimiento: String,
    val estado: String,
    val nroOperacionBanco: String?
)

data class RiesgoRemoteDto(
    val id: String,
    val alumnoId: String,
    val cursoId: String,
    val riesgo: Double,
    val factoresJson: String,
    val fecha: String
)

data class AccionApoyoRemoteDto(
    val id: String,
    val alumnoId: String,
    val tipo: String,
    val nota: String,
    val fecha: String
)

data class DocenteResumenDto(
    val cursos: List<CursoRemoteDto> = emptyList(),
    val matriculas: List<MatriculaRemoteDto> = emptyList(),
    val sesiones: List<SesionRemoteDto> = emptyList(),
    val asistencias: List<AsistenciaRemoteDto> = emptyList(),
    val justificaciones: List<JustificacionRemoteDto> = emptyList(),
    val pensiones: List<PensionRemoteDto> = emptyList(),
    val riesgos: List<RiesgoRemoteDto> = emptyList(),
    val accionesApoyo: List<AccionApoyoRemoteDto> = emptyList()
)
