package pe.edu.unigestion.app_apoderado.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import pe.edu.unigestion.app_apoderado.repository.ApoderadoRepository

@Database(
    entities = [
        UsuarioEntity::class,
        ApoderadoEntity::class,
        AlumnoVinculadoEntity::class,
        CursoEntity::class,
        CursoAlumnoEntity::class,
        MatriculaEntity::class,
        SesionEntity::class,
        AsistenciaEntity::class,
        PensionEntity::class,
        PensionAlumnoEntity::class,
        AlertaEntity::class,
        OperacionPendienteEntity::class,
        SyncMetadataEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarios(): UsuarioDao
    abstract fun apoderados(): ApoderadoDao
    abstract fun alumnosVinculados(): AlumnoVinculadoDao
    abstract fun cursos(): CursoDao
    abstract fun cursosAlumno(): CursoAlumnoDao
    abstract fun matriculas(): MatriculaDao
    abstract fun sesiones(): SesionDao
    abstract fun asistencias(): AsistenciaDao
    abstract fun pensiones(): PensionDao
    abstract fun pensionesAlumno(): PensionAlumnoDao
    abstract fun alertas(): AlertaDao
    abstract fun operaciones(): OperacionPendienteDao
    abstract fun syncMetadata(): SyncMetadataDao

    companion object {
        const val NOMBRE_BD = "apoderado_unigestion_db"

        @Volatile private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    NOMBRE_BD
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                ApoderadoRepository.getInstance(context.applicationContext).inicializarSemilla()
                            }
                        }

                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                ApoderadoRepository.getInstance(context.applicationContext).inicializarSemilla()
                            }
                        }
                    })
                    .build()
                    .also { instance = it }
            }
    }
}
