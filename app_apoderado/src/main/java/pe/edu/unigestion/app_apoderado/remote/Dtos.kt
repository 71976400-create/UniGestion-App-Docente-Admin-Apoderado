package pe.edu.unigestion.app_apoderado.remote

data class LoginRequest(val email: String, val password: String)

data class LoginResponse(val token: String, val rol: String, val nombre: String)

data class InasistenciaResponse(
    val cursoId: String,
    val porcentaje: Double,
    val faltas: Int,
    val sesiones: Int
)

data class PensionResponse(
    val id: String,
    val alumnoId: String,
    val periodo: String,
    val monto: Double,
    val vencimiento: String,
    val estado: String,
    val nroOperacionBanco: String?
)

data class CobroResponse(val payload: String, val monto: Double, val codigoAlumno: String)

data class PagoBancoResponse(
    val aceptado: Boolean = true,
    val nroOperacionBanco: String? = null,
    val codigoRecaudacion: String? = null,
    val mensaje: String = ""
)

data class AlumnoVinculadoRemoteDto(
    val id: String,
    val apoderadoId: String,
    val nombre: String,
    val codigo: String,
    val carrera: String,
    val ciclo: Int,
    val autorizado: Boolean
)

data class CursoApodRemoteDto(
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

data class MatriculaApodRemoteDto(
    val id: String,
    val alumnoId: String,
    val cursoId: String,
    val nota: Double?,
    val estado: String,
    val notaC1: Double? = null,
    val notaEP: Double? = null,
    val notaC2: Double? = null,
    val notaEF: Double? = null
)

data class SesionApodRemoteDto(
    val id: String,
    val cursoId: String,
    val fecha: String,
    val inicio: String,
    val fin: String?,
    val latitud: Double,
    val longitud: Double
)

data class AsistenciaApodRemoteDto(
    val id: String,
    val sesionId: String,
    val alumnoId: String,
    val estado: String,
    val fechaHora: Long,
    val sincronizado: Boolean = true
)

data class ApoderadoResumenDto(
    val alumnosVinculados: List<AlumnoVinculadoRemoteDto> = emptyList(),
    val cursos: List<CursoApodRemoteDto> = emptyList(),
    val matriculas: List<MatriculaApodRemoteDto> = emptyList(),
    val sesiones: List<SesionApodRemoteDto> = emptyList(),
    val asistencias: List<AsistenciaApodRemoteDto> = emptyList(),
    val pensiones: List<PensionResponse> = emptyList()
)
