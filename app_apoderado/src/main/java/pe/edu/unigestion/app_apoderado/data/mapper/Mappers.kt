package pe.edu.unigestion.app_apoderado.data.mapper

import pe.edu.unigestion.app_apoderado.local.PensionAlumnoEntity
import pe.edu.unigestion.app_apoderado.local.PensionEntity

fun PensionEntity.aPensionAlumno(codigoRecaudacion: String = "2026-104512"): PensionAlumnoEntity =
    PensionAlumnoEntity(
        id = id,
        alumnoId = alumnoId,
        periodo = periodo,
        monto = monto,
        vencimiento = vencimiento,
        estado = estado,
        codigoRecaudacion = codigoRecaudacion,
        nroOperacionBanco = nroOperacionBanco
    )
