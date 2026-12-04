package cl.duoc.vitairosm.model

enum class Emocion(val etiqueta: String) {
    CALMA("Calma"),
    ALEGRIA("Alegría"),
    CANSANCIO("Cansancio"),
    INQUIETUD("Inquietud"),
    TRISTEZA("Tristeza"),
    ENOJO("Enojo")
}

enum class CategoriaSeguimiento(val etiqueta: String) {
    SUENO("Sueño"),
    ESTUDIO_TRABAJO("Estudio / Trabajo"),
    RELACIONES("Relaciones"),
    ENERGIA("Energía"),
    GENERAL("General")
}

enum class EstadoCita(val etiqueta: String) {
    PROGRAMADA("Programada"),
    COMPLETADA("Completada"),
    CANCELADA("Cancelada")
}

enum class TipoRecurso(val etiqueta: String) {
    INFORMATIVO("Informativo"),
    LINEA_AYUDA("Línea de ayuda"),
    EMERGENCIA("Emergencia")
}

data class PerfilSimulado(
    val alias: String,
    val descripcion: String
)

data class RegistroEmocional(
    val id: Long,
    val fecha: String, // formato "yyyy-MM-dd HH:mm", dato sintético
    val emocion: Emocion,
    val intensidad: Int, // 1..5
    val categoria: CategoriaSeguimiento,
    val nota: String
)

data class Cita(
    val id: Long,
    val profesional: String, // alias ficticio
    val fecha: String,
    val estado: EstadoCita
)

data class RecursoAyuda(
    val id: Long,
    val titulo: String,
    val descripcion: String,
    val tipo: TipoRecurso
)