package pe.edu.unigestion.app_apoderado

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import pe.edu.unigestion.app_apoderado.remote.FirestoreSync
import pe.edu.unigestion.app_apoderado.repository.ApoderadoRepository
import pe.edu.unigestion.app_apoderado.worker.SyncWorker

class ApoderadoApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        FirestoreSync.iniciarEscuchaTiempoReal(this)
        appScope.launch {
            ApoderadoRepository.getInstance(this@ApoderadoApplication).inicializarSemilla()
        }
        SyncWorker.programarPeriodico(this)
    }
}
