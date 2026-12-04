package cl.duoc.vitairosm

import cl.duoc.vitairosm.network.ConsejoExternoDto
import cl.duoc.vitairosm.network.RegistroRemotoDto
import cl.duoc.vitairosm.network.RespuestaConsejoExterna
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RegistroRemotoDtoTest {

    @Test
    fun registroRemotoDto_asignaCamposCorrectamente() {
        val dto = RegistroRemotoDto(
            id = 10L,
            fecha = "2026-12-04",
            emocion = "Calma",
            intensidad = 4,
            categoria = "Bienestar",
            nota = "Día tranquilo"
        )

        assertEquals(10L, dto.id)
        assertEquals("2026-12-04", dto.fecha)
        assertEquals("Calma", dto.emocion)
        assertEquals(4, dto.intensidad)
        assertEquals("Bienestar", dto.categoria)
        assertEquals("Día tranquilo", dto.nota)
    }

    @Test
    fun registroRemotoDto_idPorDefectoEsNull() {
        val dto = RegistroRemotoDto(
            fecha = "2026-12-04",
            emocion = "Enfoque",
            intensidad = 3,
            categoria = "Estudio",
            nota = ""
        )

        assertNull(dto.id)
    }

    @Test
    fun respuestaConsejoExterna_permiteSlipNulo() {
        val respuesta = RespuestaConsejoExterna(slip = ConsejoExternoDto(id = 1, advice = "Respira hondo"))
        assertEquals("Respira hondo", respuesta.slip?.advice)
    }
}