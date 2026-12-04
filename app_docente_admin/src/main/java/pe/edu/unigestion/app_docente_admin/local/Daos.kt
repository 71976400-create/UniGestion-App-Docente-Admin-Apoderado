package pe.edu.unigestion.app_docente_admin.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {
    @Query("SELECT * FROM usuarios WHERE correo = :correo AND (clave = :clave OR clave = :claveHash) LIMIT 1")
    suspend fun login(correo: String, clave: String, claveHash: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE correo = :correo AND clave = :clave LIMIT 1")
    suspend fun login(correo: String, clave: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    suspend fun porCorreo(correo: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios")
    fun listarFlow(): Flow<List<UsuarioEntity>>

    @Query("SELECT * FROM usuarios")
    suspend fun listar(): List<UsuarioEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodos(items: List<UsuarioEntity>)
}

@Dao
interface CursoDao {
    @Query("SELECT * FROM cursos ORDER BY nombre")
    fun listarFlow(): Flow<List<CursoEntity>>

    @Query("SELECT * FROM cursos ORDER BY nombre")
    suspend fun listar(): List<CursoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(item: CursoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodos(items: List<CursoEntity>)

    @androidx.room.Transaction
    @Query("SELECT * FROM cursos WHERE id = :cursoId LIMIT 1")
    fun porIdConSeccionesFlow(cursoId: String): Flow<CursoConSecciones?>
}

@Dao
interface SeccionDao {
    @Query("SELECT * FROM secciones ORDER BY codigoSeccion")
    fun listarFlow(): Flow<List<SeccionEntity>>

    @Query("SELECT * FROM secciones ORDER BY codigoSeccion")
    suspend fun listar(): List<SeccionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(item: SeccionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodas(items: List<SeccionEntity>)

    @Query("DELETE FROM secciones WHERE id = :id")
    suspend fun eliminarPorId(id: String)
}

@Dao
interface MatriculaDao {
    @Query("SELECT * FROM matriculas")
    fun listarFlow(): Flow<List<MatriculaEntity>>

    @Query("SELECT * FROM matriculas")
    suspend fun listar(): List<MatriculaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(item: MatriculaEntity)
}

@Dao
interface SesionDao {
    @Query("SELECT * FROM sesiones")
    fun listarFlow(): Flow<List<SesionEntity>>

    @Query("SELECT * FROM sesiones")
    suspend fun listar(): List<SesionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(item: SesionEntity)
}

@Dao
interface AsistenciaDao {
    @Query("SELECT * FROM asistencias ORDER BY fechaHora DESC")
    fun listarFlow(): Flow<List<AsistenciaEntity>>

    @Query("SELECT * FROM asistencias ORDER BY fechaHora DESC")
    suspend fun listar(): List<AsistenciaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(item: AsistenciaEntity)
}

@Dao
interface JustificacionDao {
    @Query("SELECT * FROM justificaciones")
    fun listarFlow(): Flow<List<JustificacionEntity>>

    @Query("SELECT * FROM justificaciones")
    suspend fun listar(): List<JustificacionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(item: JustificacionEntity)
}

@Dao
interface PensionDao {
    @Query("SELECT * FROM pensiones")
    fun listarFlow(): Flow<List<PensionEntity>>

    @Query("SELECT * FROM pensiones")
    suspend fun listar(): List<PensionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(item: PensionEntity)
}

@Dao
interface RiesgoDao {
    @Query("SELECT * FROM riesgo_alumno ORDER BY riesgo DESC")
    fun listarFlow(): Flow<List<RiesgoEntity>>

    @Query("SELECT * FROM riesgo_alumno ORDER BY riesgo DESC")
    suspend fun listar(): List<RiesgoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(item: RiesgoEntity)
}

@Dao
interface AccionApoyoDao {
    @Query("SELECT * FROM acciones_apoyo")
    fun listarFlow(): Flow<List<AccionApoyoEntity>>

    @Query("SELECT * FROM acciones_apoyo")
    suspend fun listar(): List<AccionApoyoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(item: AccionApoyoEntity)
}

@Dao
interface OperacionPendienteDao {
    @Query("SELECT * FROM operaciones_pendientes WHERE estado != 'SINCRONIZADO' ORDER BY fechaRegistro")
    fun pendientesFlow(): Flow<List<OperacionPendienteEntity>>

    @Query("SELECT * FROM operaciones_pendientes WHERE estado IN ('PENDIENTE', 'ENVIANDO') ORDER BY fechaRegistro")
    suspend fun pendientes(): List<OperacionPendienteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(item: OperacionPendienteEntity)

    @Update
    suspend fun actualizar(item: OperacionPendienteEntity)
}

@Dao
interface SyncMetadataDao {
    @Query("SELECT * FROM sync_metadata ORDER BY recurso")
    fun listarFlow(): Flow<List<SyncMetadataEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(item: SyncMetadataEntity)
}
