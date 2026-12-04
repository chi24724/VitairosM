package cl.duoc.vitairosm.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.vitairosm.model.CategoriaSeguimiento
import cl.duoc.vitairosm.model.Emocion
import cl.duoc.vitairosm.model.EstadoCita
import cl.duoc.vitairosm.ui.VitairosUiState

@Composable
fun InicioScreen(
    uiState: VitairosUiState,
    onIrARegistro: () -> Unit,
    onRefrescarConsejo: () -> Unit,
    onSincronizar: () -> Unit
) {
    val proximaCita = uiState.citas.firstOrNull { it.estado == EstadoCita.PROGRAMADA }
    val ultimoRegistro = uiState.registros.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Hola, ${uiState.perfil.alias}", style = MaterialTheme.typography.headlineSmall)
        Text(uiState.perfil.descripcion, style = MaterialTheme.typography.bodyMedium)

        if (uiState.estadoSincronizacion != null) {
            Text(
                text = uiState.estadoSincronizacion,
                style = MaterialTheme.typography.labelMedium
            )
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Tu próximo paso", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (proximaCita != null)
                        "Cita simulada con ${proximaCita.profesional}: ${proximaCita.fecha}"
                    else
                        "No tienes citas simuladas programadas.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Registros guardados: ${uiState.registros.size}",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (ultimoRegistro != null) {
                    Text(
                        text = "Último registro: ${ultimoRegistro.emocion.etiqueta} (${ultimoRegistro.intensidad}/5) · ${ultimoRegistro.fecha}",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = ultimoRegistro.nota,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("API externa · Consejo del día", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = uiState.consejoExterno,
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onRefrescarConsejo) {
                        Text("Nuevo consejo")
                    }
                    OutlinedButton(onClick = onSincronizar) {
                        Text("Sincronizar")
                    }
                }
            }
        }

        Button(onClick = onIrARegistro, modifier = Modifier.fillMaxWidth()) {
            Text("Registrar cómo me siento")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RegistroScreen(
    errorFormulario: String?,
    onLimpiarError: () -> Unit,
    onGuardarRegistro: (
        emocion: Emocion?,
        categoria: CategoriaSeguimiento?,
        intensidad: Int,
        nota: String,
        onExito: () -> Unit
    ) -> Unit,
    onRegistroGuardado: () -> Unit
) {
    var emocionSeleccionada by remember { mutableStateOf<Emocion?>(Emocion.entries.firstOrNull()) }
    var categoriaSeleccionada by remember { mutableStateOf<CategoriaSeguimiento?>(CategoriaSeguimiento.entries.firstOrNull()) }
    var intensidad by remember { mutableIntStateOf(3) }
    var nota by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Registro emocional", style = MaterialTheme.typography.headlineSmall)

        Text("¿Qué emoción sientes?", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Emocion.entries.forEach { item ->
                FilterChip(
                    selected = emocionSeleccionada == item,
                    onClick = {
                        emocionSeleccionada = item
                        onLimpiarError()
                    },
                    label = { Text(item.etiqueta) }
                )
            }
        }

        Text("Categoría", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CategoriaSeguimiento.entries.forEach { cat ->
                FilterChip(
                    selected = categoriaSeleccionada == cat,
                    onClick = {
                        categoriaSeleccionada = cat
                        onLimpiarError()
                    },
                    label = { Text(cat.etiqueta) }
                )
            }
        }

        Text("Intensidad: $intensidad/5", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (1..5).forEach { valor ->
                FilterChip(
                    selected = intensidad == valor,
                    onClick = {
                        intensidad = valor
                        onLimpiarError()
                    },
                    label = { Text(valor.toString()) }
                )
            }
        }

        OutlinedTextField(
            value = nota,
            onValueChange = {
                nota = it
                onLimpiarError()
            },
            label = { Text("Nota o contexto") },
            placeholder = { Text("Escribe cómo te sientes hoy...") },
            isError = errorFormulario != null && nota.trim().isEmpty(),
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        if (errorFormulario != null) {
            Text(
                text = errorFormulario,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = {
                onGuardarRegistro(
                    emocionSeleccionada,
                    categoriaSeleccionada,
                    intensidad,
                    nota
                ) {
                    nota = ""
                    onRegistroGuardado()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar registro")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HistorialScreen(
    uiState: VitairosUiState,
    onSeleccionarFiltro: (Emocion?) -> Unit,
    onEliminarRegistro: (Long) -> Unit
) {
    val registrosFiltrados = if (uiState.filtroEmocion == null) {
        uiState.registros
    } else {
        uiState.registros.filter { it.emocion == uiState.filtroEmocion }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("Historial y continuidad", style = MaterialTheme.typography.headlineSmall)
        }
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = uiState.filtroEmocion == null,
                    onClick = { onSeleccionarFiltro(null) },
                    label = { Text("Todas") }
                )
                Emocion.entries.forEach { emocion ->
                    FilterChip(
                        selected = uiState.filtroEmocion == emocion,
                        onClick = { onSeleccionarFiltro(emocion) },
                        label = { Text(emocion.etiqueta) }
                    )
                }
            }
        }
        if (registrosFiltrados.isEmpty()) {
            item {
                Text(
                    text = "No hay registros para mostrar con este filtro.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        items(registrosFiltrados, key = { it.id }) { registro ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${registro.emocion.etiqueta} · Intensidad ${registro.intensidad}/5",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${registro.fecha} · ${registro.categoria.etiqueta}",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = registro.nota,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedButton(
                        onClick = { onEliminarRegistro(registro.id) }
                    ) {
                        Text("Eliminar")
                    }
                }
            }
        }
    }
}

@Composable
fun AyudaScreen(uiState: VitairosUiState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("Recursos y ayuda", style = MaterialTheme.typography.headlineSmall)
        }
        items(uiState.recursos, key = { it.id }) { recurso ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = recurso.titulo,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = recurso.tipo.etiqueta,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = recurso.descripcion,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}