package pe.edu.unigestion.app_docente_admin.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import pe.edu.unigestion.app_docente_admin.repository.DocenteRepository

@Database(
    entities = [
        UsuarioEntity::class,
        CursoEntity::class,
        SeccionEntity::class,
        MatriculaEntity::class,
        SesionEntity::class,
        AsistenciaEntity::class,
        JustificacionEntity::class,
        PensionEntity::class,
        RiesgoEntity::class,
        AccionApoyoEntity::class,
        OperacionPendienteEntity::class,
        SyncMetadataEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarios(): UsuarioDao
    abstract fun cursos(): CursoDao
    abstract fun secciones(): SeccionDao
    abstract fun matriculas(): MatriculaDao
    abstract fun sesiones(): SesionDao
    abstract fun asistencias(): AsistenciaDao
    abstract fun justificaciones(): JustificacionDao
    abstract fun pensiones(): PensionDao
    abstract fun riesgos(): RiesgoDao
    abstract fun acciones(): AccionApoyoDao
    abstract fun operaciones(): OperacionPendienteDao
    abstract fun syncMetadata(): SyncMetadataDao

    companion object {
        const val NOMBRE_BD = "docente_unigestion_db"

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
                                DocenteRepository.getInstance(context.applicationContext).inicializarSemilla()
                            }
                        }

                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                DocenteRepository.getInstance(context.applicationContext).inicializarSemilla()
                            }
                        }
                    })
                    .build()
                    .also { instance = it }
            }
    }
}
