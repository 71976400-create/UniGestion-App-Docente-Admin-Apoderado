package pe.edu.unigestion.app_apoderado.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val correo: String,
    val clave: String,
    val rol: String
)

@Entity(tableName = "apoderados")
data class ApoderadoEntity(
    @PrimaryKey val id: String,
    val usuarioId: String,
    val alumnoId: String,
    val autorizado: Boolean
)

@Entity(tableName = "alumnos_vinculados")
data class AlumnoVinculadoEntity(
    @PrimaryKey val id: String,
    val apoderadoId: String,
    val nombreCompleto: String,
    val codigoEstudiante: String,
    val carrera: String,
    val ciclo: Int,
    val autorizado: Boolean
)

@Entity(tableName = "cursos")
data class CursoEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val facultad: String,
    val ciclo: Int,
    val modalidad: String,
    val cupoMaximo: Int,
    val matriculados: Int
)

@Entity(tableName = "cursos_alumno")
data class CursoAlumnoEntity(
    @PrimaryKey val id: String,
    val alumnoId: String,
    val cursoId: String,
    val nombreCurso: String,
    val notaParcial: Double?,
    val porcentajeInasistencia: Double,
    val faltasRestantes: Int
)

@Entity(tableName = "matriculas")
data class MatriculaEntity(
    @PrimaryKey val id: String,
    val alumnoId: String,
    val cursoId: String,
    val nota: Double?,
    val estado: String,
    val notaC1: Double? = null,
    val notaEP: Double? = null,
    val notaC2: Double? = null,
    val notaEF: Double? = null,
    val docente: String = "Ing. Carlos Mendoza",
    val aula: String = "Lab 402 - Pab. A",
    val horario: String = "Lun/Mié 08:00-10:00"
) {
    /** Promedio Final ponderado: 20% C1 + 25% EP + 20% C2 + 35% EF */
    val promedioFinal: Double?
        get() {
            if (notaC1 == null && notaEP == null && notaC2 == null && notaEF == null) return nota
            return 0.20 * (notaC1 ?: 0.0) + 0.25 * (notaEP ?: 0.0) +
                0.20 * (notaC2 ?: 0.0) + 0.35 * (notaEF ?: 0.0)
        }
}

@Entity(tableName = "sesiones")
data class SesionEntity(
    @PrimaryKey val id: String,
    val cursoId: String,
    val fecha: String,
    val inicio: String,
    val fin: String?,
    val latitud: Double,
    val longitud: Double
)

@Entity(tableName = "asistencias")
data class AsistenciaEntity(
    @PrimaryKey val id: String,
    val sesionId: String,
    val alumnoId: String,
    val estado: String,
    val fechaHora: Long,
    val offline: Boolean
)

@Entity(tableName = "pensiones")
data class PensionEntity(
    @PrimaryKey val id: String,
    val alumnoId: String,
    val periodo: String,
    val monto: Double,
    val vencimiento: String,
    val estado: String,
    val nroOperacionBanco: String?
)

@Entity(tableName = "pensiones_alumno")
data class PensionAlumnoEntity(
    @PrimaryKey val id: String,
    val alumnoId: String,
    val periodo: String,
    val monto: Double,
    val vencimiento: String,
    val estado: String,
    val codigoRecaudacion: String,
    val nroOperacionBanco: String?
)

@Entity(tableName = "alertas")
data class AlertaEntity(
    @PrimaryKey val id: String,
    val alumnoId: String,
    val cursoNombre: String,
    val porcentajeInasistencia: Double,
    val nivel: String,
    val mensaje: String,
    val fechaHora: Long
)

@Entity(
    tableName = "operaciones_pendientes",
    indices = [Index(value = ["uuidOperacion"], unique = true)]
)
data class OperacionPendienteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val uuidOperacion: String,
    val entidad: String,
    val idEntidadLocal: String,
    val tipoOperacion: String,
    val payloadJson: String,
    val fechaRegistro: Long = System.currentTimeMillis(),
    val estado: String = ESTADO_PENDIENTE,
    val intentos: Int = 0,
    val mensajeError: String? = null
) {
    companion object {
        const val ESTADO_PENDIENTE = "PENDIENTE"
        const val ESTADO_ENVIANDO = "ENVIANDO"
        const val ESTADO_SINCRONIZADO = "SINCRONIZADO"
        const val ESTADO_ERROR = "ERROR"
    }
}

@Entity(tableName = "sync_metadata")
data class SyncMetadataEntity(
    @PrimaryKey val recurso: String,
    val ultimaSincronizacionExitosa: Long,
    val cursorRemoto: String?
)

/**
 * POJO Relacional Room: Apoderado con sus Alumnos Hijos vinculados (@Relation 1:N).
 */
data class ApoderadoConAlumnos(
    @androidx.room.Embedded val apoderado: ApoderadoEntity,
    @androidx.room.Relation(
        parentColumn = "usuarioId",
        entityColumn = "apoderadoId"
    )
    val alumnos: List<AlumnoVinculadoEntity>
)

/**
 * POJO Relacional Room: Alumno vinculado con sus Pensiones registradas (@Relation 1:N).
 */
data class AlumnoConPensiones(
    @androidx.room.Embedded val alumno: AlumnoVinculadoEntity,
    @androidx.room.Relation(
        parentColumn = "id",
        entityColumn = "alumnoId"
    )
    val pensiones: List<PensionAlumnoEntity>
)
