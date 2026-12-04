package pe.edu.unigestion.app_apoderado

import org.junit.Assert.assertEquals
import org.junit.Test
import pe.edu.unigestion.app_apoderado.local.MatriculaEntity

class ApoderadoCalculoTest {

    @Test
    fun `promedioFinal ponderado en app apoderado`() {
        val mat = MatriculaEntity(
            id = "m1",
            alumnoId = "u1",
            cursoId = "c1",
            nota = null,
            estado = "MATRICULADO",
            notaC1 = 16.0,
            notaEP = 17.0,
            notaC2 = 16.0,
            notaEF = 17.0
        )
        assertEquals(16.6, mat.promedioFinal ?: 0.0, 0.01)
    }
}
