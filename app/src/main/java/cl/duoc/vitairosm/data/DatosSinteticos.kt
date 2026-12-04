package cl.duoc.vitairosm.data

import cl.duoc.vitairosm.model.CategoriaSeguimiento
import cl.duoc.vitairosm.model.Cita
import cl.duoc.vitairosm.model.Emocion
import cl.duoc.vitairosm.model.EstadoCita
import cl.duoc.vitairosm.model.PerfilSimulado
import cl.duoc.vitairosm.model.RecursoAyuda
import cl.duoc.vitairosm.model.RegistroEmocional
import cl.duoc.vitairosm.model.TipoRecurso

/**
 * Todos los datos de este objeto son FICTICIOS / SINTÉTICOS.
 * No contienen nombres, RUT, correos ni registros clínicos reales.
 */
object DatosSinteticos {
    val perfil = PerfilSimulado(
        alias = "Usuario Demo 01",
        descripcion = "Perfil ficticio para pruebas del MVP"
    )

    val registros: List<RegistroEmocional> = listOf(
        RegistroEmocional(5, "2026-08-24 21:10", Emocion.CALMA, 4, CategoriaSeguimiento.GENERAL, "Nota de prueba: día tranquilo (dato sintético)."),
        RegistroEmocional(4, "2026-08-23 19:45", Emocion.CANSANCIO, 3, CategoriaSeguimiento.SUENO, "Nota de prueba: dormí poco (dato sintético)."),
        RegistroEmocional(3, "2026-08-21 08:30", Emocion.INQUIETUD, 3, CategoriaSeguimiento.ESTUDIO_TRABAJO, "Nota de prueba: semana de entregas (dato sintético)."),
        RegistroEmocional(2, "2026-08-19 22:05", Emocion.ALEGRIA, 5, CategoriaSeguimiento.RELACIONES, "Nota de prueba: salida con amistades (dato sintético)."),
        RegistroEmocional(1, "2026-08-17 18:20", Emocion.TRISTEZA, 2, CategoriaSeguimiento.ENERGIA, "Nota de prueba: poca energía (dato sintético).")
    )

    val citas: List<Cita> = listOf(
        Cita(1, "Profesional Demo A", "2026-09-02 16:00", EstadoCita.PROGRAMADA),
        Cita(2, "Profesional Demo B", "2026-08-12 11:30", EstadoCita.COMPLETADA)
    )

    val recursos: List<RecursoAyuda> = listOf(
        RecursoAyuda(1, "Salud Responde", "Orientación en salud del Ministerio de Salud de Chile: 600 360 7777.", TipoRecurso.LINEA_AYUDA),
        RecursoAyuda(2, "Línea de prevención del suicidio", "Línea pública de apoyo del Ministerio de Salud de Chile: marca *4141.", TipoRecurso.LINEA_AYUDA),
        RecursoAyuda(3, "Urgencias médicas", "Si hay riesgo inmediato para ti o para otra persona, llama al 131 (SAMU).", TipoRecurso.EMERGENCIA),
        RecursoAyuda(4, "Higiene del sueño (recurso de prueba)", "Contenido informativo público de ejemplo. No reemplaza atención profesional.", TipoRecurso.INFORMATIVO)
    )
}