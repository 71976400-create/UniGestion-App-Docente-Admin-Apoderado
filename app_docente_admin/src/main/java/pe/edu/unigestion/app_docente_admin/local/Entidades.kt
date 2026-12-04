package pe.edu.unigestion.app_docente_admin.local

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

@Entity(tableName = "secciones", indices = [Index("cursoId")])
data class SeccionEntity(
    @PrimaryKey val id: String,
    val cursoId: String,
    val codigoSeccion: String,
    val docenteId: String,
    val aula: String,
    val horario: String,
    val cupoMaximo: Int,
    val matriculados: Int,
    val docenteNombre: String = "Ing. Carlos Mendoza"
)

@Entity(tableName = "matriculas")
data class MatriculaEntity(
    @PrimaryKey val id: String,
    val alumnoId: String,
    val cursoId: String,
    val nota: Double?,
    val estado: String,
    val alumnoNombre: String = "Estudiante Universitario",
    val notaC1: Double? = null,
    val notaEP: Double? = null,
    val notaC2: Double? = null,
    val notaEF: Double? = null
)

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

@Entity(tableName = "justificaciones")
data class JustificacionEntity(
    @PrimaryKey val id: String,
    val asistenciaId: String,
    val motivo: String,
    val evidenciaUrl: String,
    val estado: String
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

@Entity(tableName = "riesgo_alumno")
data class RiesgoEntity(
    @PrimaryKey val id: String,
    val alumnoId: String,
    val cursoId: String,
    val riesgo: Double,
    val factoresJson: String,
    val fecha: String
)

@Entity(tableName = "acciones_apoyo")
data class AccionApoyoEntity(
    @PrimaryKey val id: String,
    val alumnoId: String,
    val tipo: String,
    val nota: String,
    val fecha: String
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
 * POJO Relacional Room: Curso con sus Secciones/Aulas asignadas (@Relation 1:N).
 */
data class CursoConSecciones(
    @androidx.room.Embedded val curso: CursoEntity,
    @androidx.room.Relation(
        parentColumn = "id",
        entityColumn = "cursoId"
    )
    val secciones: List<SeccionEntity>
)

/**
 * POJO Relacional Room: Curso con sus Alumnos/Matrículas registradas (@Relation 1:N).
 */
data class CursoConMatriculas(
    @androidx.room.Embedded val curso: CursoEntity,
    @androidx.room.Relation(
        parentColumn = "id",
        entityColumn = "cursoId"
    )
    val matriculas: List<MatriculaEntity>
)
