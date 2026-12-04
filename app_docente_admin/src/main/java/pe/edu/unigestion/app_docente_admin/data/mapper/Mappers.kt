package pe.edu.unigestion.app_docente_admin.data.mapper

import pe.edu.unigestion.app_docente_admin.local.CursoEntity
import pe.edu.unigestion.app_docente_admin.local.RiesgoEntity
import pe.edu.unigestion.app_docente_admin.remote.RiesgoResponse

fun RiesgoResponse.aEntity(id: String = "${alumnoId}_$cursoId", fecha: String = "2026-11-11"): RiesgoEntity =
    RiesgoEntity(
        id = id,
        alumnoId = alumnoId,
        cursoId = cursoId,
        riesgo = riesgo,
        factoresJson = factoresJson,
        fecha = fecha
    )

fun CursoEntity.vacantesDisponibles(): Int = (cupoMaximo - matriculados).coerceAtLeast(0)
