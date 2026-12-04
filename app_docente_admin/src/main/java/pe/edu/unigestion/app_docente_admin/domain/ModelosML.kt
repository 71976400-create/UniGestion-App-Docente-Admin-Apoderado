package pe.edu.unigestion.app_docente_admin.domain

import java.security.MessageDigest
import kotlin.math.exp

object ModeloRiesgoML01 {
    /**
     * Algoritmo de Alerta Temprana ML-01 (Caso 08)
     * z = 1.2 + 0.16 * (% inasistencias) - 0.32 * (nota) + 0.45 * (entregas) + pensionVencida(0 o 0.6) + horario(0 o 0.4)
     * probabilidad = 1 / (1 + e^-z)
     * Clasificación: >60% Riesgo Alto (aviso para tutoría y alerta al apoderado), 30%-60% Riesgo Medio, <30% Riesgo Bajo.
     */
    fun calcularRiesgo(
        pctInasistencias: Double,
        notaParcial: Double,
        entregasFaltantes: Int,
        pensionVencida: Boolean,
        horarioNoche: Boolean
    ): Double {
        val pv = if (pensionVencida) 0.6 else 0.0
        val hn = if (horarioNoche) 0.4 else 0.0
        val z = 1.2 + 0.16 * pctInasistencias - 0.32 * notaParcial + 0.45 * entregasFaltantes + pv + hn
        return 1.0 / (1.0 + exp(-z))
    }

    fun nivelRiesgo(prob: Double): String = when {
        prob > 0.60 -> "ALTO"
        prob >= 0.30 -> "MEDIO"
        else -> "BAJO"
    }
}

object GeneradorQrRotativo {
    private const val SECRETO_QR = "unigestion-qr-solo-servidor"

    fun generarTokenQr(sesionId: String, epochMs: Long = System.currentTimeMillis()): String {
        val ventana = epochMs / 30_000
        val hash = MessageDigest.getInstance("SHA-256")
            .digest("$sesionId|$ventana|$SECRETO_QR".toByteArray())
            .joinToString("") { "%02x".format(it) }
        return "$sesionId.$ventana.$hash"
    }

    fun segundosRestantes(epochMs: Long = System.currentTimeMillis()): Int {
        val rem = 30 - ((epochMs / 1000) % 30)
        return rem.toInt()
    }
}
