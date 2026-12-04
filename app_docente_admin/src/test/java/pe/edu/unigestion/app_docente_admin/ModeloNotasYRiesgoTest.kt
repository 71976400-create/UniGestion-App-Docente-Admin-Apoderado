package pe.edu.unigestion.app_docente_admin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pe.edu.unigestion.app_docente_admin.domain.ModeloRiesgoML01
import pe.edu.unigestion.app_docente_admin.local.MatriculaEntity

class ModeloNotasYRiesgoTest {

    @Test
    fun `formula ponderada oficial C1 EP C2 EF calcula correctamente`() {
        val m = MatriculaEntity(
            id = "m1",
            alumnoId = "u1",
            cursoId = "c1",
            nota = null,
            estado = "MATRICULADO",
            alumnoNombre = "Mateo Quispe",
            notaC1 = 14.0,
            notaEP = 15.0,
            notaC2 = 13.0,
            notaEF = 14.7
        )
        val pf = 0.20 * (m.notaC1 ?: 0.0) + 0.25 * (m.notaEP ?: 0.0) +
            0.20 * (m.notaC2 ?: 0.0) + 0.35 * (m.notaEF ?: 0.0)
        assertEquals(14.295, pf, 0.01)
    }

    @Test
    fun `modelo logistico ML01 detecta riesgo alto con faltas y nota baja`() {
        val prob = ModeloRiesgoML01.calcularRiesgo(
            pctInasistencias = 18.0,
            notaParcial = 9.0,
            entregasFaltantes = 2,
            pensionVencida = true,
            horarioNoche = true
        )
        assertTrue(prob >= 0.60)
        assertEquals("ALTO", ModeloRiesgoML01.nivelRiesgo(prob))
    }
}
