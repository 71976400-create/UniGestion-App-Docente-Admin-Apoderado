package pe.edu.unigestion.app_docente_admin

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import pe.edu.unigestion.app_docente_admin.remote.FirestoreSync
import pe.edu.unigestion.app_docente_admin.repository.DocenteRepository
import pe.edu.unigestion.app_docente_admin.worker.SyncWorker

class DocenteApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        FirestoreSync.iniciarEscuchaTiempoReal(this)
        appScope.launch {
            DocenteRepository.getInstance(this@DocenteApplication).inicializarSemilla()
        }
        SyncWorker.programarPeriodico(this)
    }
}
