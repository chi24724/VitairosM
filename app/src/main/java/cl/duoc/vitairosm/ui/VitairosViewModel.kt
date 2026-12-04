package cl.duoc.vitairosm.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vitairosm.data.DatosSinteticos
import cl.duoc.vitairosm.model.CategoriaSeguimiento
import cl.duoc.vitairosm.model.Cita
import cl.duoc.vitairosm.model.Emocion
import cl.duoc.vitairosm.model.PerfilSimulado
import cl.duoc.vitairosm.model.RecursoAyuda
import cl.duoc.vitairosm.model.RegistroEmocional
import cl.duoc.vitairosm.network.ProveedorRed
import cl.duoc.vitairosm.network.RegistroRemotoDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class VitairosUiState(
    val perfil: PerfilSimulado,
    val registros: List<RegistroEmocional>,
    val citas: List<Cita>,
    val recursos: List<RecursoAyuda>,
    val errorFormulario: String? = null,
    val filtroEmocion: Emocion? = null,
    val consejoExterno: String = "Cargando consejo externo...",
    val estadoSincronizacion: String? = null
)

class VitairosViewModel(application: Application) : AndroidViewModel(application) {

    private val archivoRegistros = File(application.filesDir, "registros_vitairos.json")

    private val _uiState = MutableStateFlow(
        VitairosUiState(
            perfil = DatosSinteticos.perfil,
            registros = DatosSinteticos.registros,
            citas = DatosSinteticos.citas,
            recursos = DatosSinteticos.recursos
        )
    )
    val uiState: StateFlow<VitairosUiState> = _uiState.asStateFlow()

    init {
        cargarRegistrosGuardados()
        cargarConsejoExterno()
        sincronizarDesdeMicroservicio()
    }

    fun limpiarErrorFormulario() {
        _uiState.update { it.copy(errorFormulario = null) }
    }

    fun seleccionarFiltroEmocion(emocion: Emocion?) {
        _uiState.update { it.copy(filtroEmocion = emocion) }
    }

    fun cargarConsejoExterno() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val respuesta = ProveedorRed.apiExterna.obtenerConsejoAleatorio()
                val texto = respuesta.slip?.advice?.takeIf { it.isNotBlank() }
                    ?: "Tómate un respiro breve y revisa cómo te sientes hoy."
                withContext(Dispatchers.Main) {
                    _uiState.update { it.copy(consejoExterno = texto) }
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    _uiState.update {
                        it.copy(consejoExterno = "Consejo sin conexión: respira profundo y haz una pausa corta.")
                    }
                }
            }
        }
    }

    fun sincronizarDesdeMicroservicio() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val remotos = ProveedorRed.microservicioRegistros.listarRegistros()
                val mapeados = remotos.mapIndexed { idx, dto ->
                    val emocion = Emocion.entries.firstOrNull { it.name == dto.emocion }
                        ?: Emocion.entries.first()
                    val categoria = CategoriaSeguimiento.entries.firstOrNull { it.name == dto.categoria }
                        ?: CategoriaSeguimiento.entries.first()
                    RegistroEmocional(
                        id = dto.id ?: (System.currentTimeMillis() + idx),
                        fecha = dto.fecha,
                        emocion = emocion,
                        intensidad = dto.intensidad.coerceIn(1, 5),
                        categoria = categoria,
                        nota = dto.nota
                    )
                }
                if (mapeados.isNotEmpty()) {
                    guardarEnDisco(mapeados)
                    withContext(Dispatchers.Main) {
                        _uiState.update {
                            it.copy(
                                registros = mapeados,
                                estadoSincronizacion = "Sincronizado con microservicio"
                            )
                        }
                    }
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    _uiState.update {
                        it.copy(estadoSincronizacion = "Modo local activo (sin conexión al microservicio)")
                    }
                }
            }
        }
    }

    fun agregarRegistro(registro: RegistroEmocional) {
        _uiState.update {
            val nuevaLista = listOf(registro) + it.registros
            guardarEnDisco(nuevaLista)
            it.copy(registros = nuevaLista, errorFormulario = null)
        }
        enviarRegistroAlMicroservicio(registro)
    }

    private fun enviarRegistroAlMicroservicio(registro: RegistroEmocional) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val dto = RegistroRemotoDto(
                    id = null,
                    fecha = registro.fecha,
                    emocion = registro.emocion.name,
                    intensidad = registro.intensidad,
                    categoria = registro.categoria.name,
                    nota = registro.nota
                )
                val creado = ProveedorRed.microservicioRegistros.crearRegistro(dto)
                val idRemoto = creado.id
                if (idRemoto != null) {
                    withContext(Dispatchers.Main) {
                        _uiState.update { state ->
                            val actualizada = state.registros.map { item ->
                                if (item.id == registro.id) item.copy(id = idRemoto) else item
                            }
                            guardarEnDisco(actualizada)
                            state.copy(
                                registros = actualizada,
                                estadoSincronizacion = "Guardado en local y microservicio"
                            )
                        }
                    }
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    _uiState.update {
                        it.copy(estadoSincronizacion = "Guardado localmente (microservicio no disponible)")
                    }
                }
            }
        }
    }

    fun eliminarRegistro(id: Long) {
        _uiState.update {
            val nuevaLista = it.registros.filterNot { item -> item.id == id }
            guardarEnDisco(nuevaLista)
            it.copy(registros = nuevaLista)
        }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                ProveedorRed.microservicioRegistros.eliminarRegistro(id)
            } catch (_: Exception) {
            }
        }
    }

    fun guardarRegistroEmocional(
        emocion: Emocion?,
        categoria: CategoriaSeguimiento?,
        intensidad: Int,
        nota: String,
        onExito: () -> Unit
    ) {
        val notaLimpia = nota.trim()

        when {
            emocion == null -> {
                _uiState.update { it.copy(errorFormulario = "Selecciona una emoción.") }
                return
            }
            categoria == null -> {
                _uiState.update { it.copy(errorFormulario = "Selecciona una categoría.") }
                return
            }
            intensidad !in 1..5 -> {
                _uiState.update { it.copy(errorFormulario = "La intensidad debe estar entre 1 y 5.") }
                return
            }
            notaLimpia.isEmpty() -> {
                _uiState.update { it.copy(errorFormulario = "Escribe una nota breve antes de guardar.") }
                return
            }
        }

        val fechaActual = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        val nuevoRegistro = RegistroEmocional(
            id = System.currentTimeMillis(),
            fecha = fechaActual,
            emocion = emocion,
            intensidad = intensidad,
            categoria = categoria,
            nota = notaLimpia
        )

        agregarRegistro(nuevoRegistro)
        onExito()
    }

    private fun cargarRegistrosGuardados() {
        viewModelScope.launch(Dispatchers.IO) {
            if (!archivoRegistros.exists()) return@launch
            try {
                val texto = archivoRegistros.readText(Charsets.UTF_8)
                val array = JSONArray(texto)
                val guardados = mutableListOf<RegistroEmocional>()

                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val emocion = Emocion.entries.firstOrNull { it.name == obj.optString("emocion") }
                        ?: Emocion.entries.first()
                    val categoria = CategoriaSeguimiento.entries.firstOrNull { it.name == obj.optString("categoria") }
                        ?: CategoriaSeguimiento.entries.first()

                    guardados.add(
                        RegistroEmocional(
                            id = obj.optLong("id", System.currentTimeMillis() + i),
                            fecha = obj.optString("fecha", ""),
                            emocion = emocion,
                            intensidad = obj.optInt("intensidad", 3).coerceIn(1, 5),
                            categoria = categoria,
                            nota = obj.optString("nota", "")
                        )
                    )
                }

                if (guardados.isNotEmpty()) {
                    withContext(Dispatchers.Main) {
                        _uiState.update { it.copy(registros = guardados) }
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun guardarEnDisco(lista: List<RegistroEmocional>) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val array = JSONArray()
                lista.forEach { item ->
                    val obj = JSONObject().apply {
                        put("id", item.id)
                        put("fecha", item.fecha)
                        put("emocion", item.emocion.name)
                        put("intensidad", item.intensidad)
                        put("categoria", item.categoria.name)
                        put("nota", item.nota)
                    }
                    array.put(obj)
                }
                archivoRegistros.writeText(array.toString(), Charsets.UTF_8)
            } catch (_: Exception) {
            }
        }
    }
}