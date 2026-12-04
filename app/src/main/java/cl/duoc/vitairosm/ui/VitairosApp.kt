package cl.duoc.vitairosm.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import cl.duoc.vitairosm.ui.components.AvisoOrientacion
import cl.duoc.vitairosm.ui.navigation.Ruta
import cl.duoc.vitairosm.ui.screens.AyudaScreen
import cl.duoc.vitairosm.ui.screens.HistorialScreen
import cl.duoc.vitairosm.ui.screens.InicioScreen
import cl.duoc.vitairosm.ui.screens.RegistroScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VitairosApp(viewModel: VitairosViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route

    fun navegarA(ruta: String) {
        navController.navigate(ruta) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("VITAIROS-M") }
            )
        },
        bottomBar = {
            NavigationBar {
                Ruta.items.forEach { destino ->
                    NavigationBarItem(
                        selected = rutaActual == destino.ruta,
                        onClick = { navegarA(destino.ruta) },
                        icon = { Icon(destino.icono, contentDescription = destino.titulo) },
                        label = { Text(destino.titulo) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            AvisoOrientacion(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            NavHost(
                navController = navController,
                startDestination = Ruta.Inicio.ruta
            ) {
                composable(Ruta.Inicio.ruta) {
                    InicioScreen(
                        uiState = uiState,
                        onIrARegistro = { navegarA(Ruta.Registro.ruta) },
                        onRefrescarConsejo = { viewModel.cargarConsejoExterno() },
                        onSincronizar = { viewModel.sincronizarDesdeMicroservicio() }
                    )
                }
                composable(Ruta.Registro.ruta) {
                    RegistroScreen(
                        errorFormulario = uiState.errorFormulario,
                        onLimpiarError = { viewModel.limpiarErrorFormulario() },
                        onGuardarRegistro = { emocion, categoria, intensidad, nota, onExito ->
                            viewModel.guardarRegistroEmocional(
                                emocion = emocion,
                                categoria = categoria,
                                intensidad = intensidad,
                                nota = nota,
                                onExito = onExito
                            )
                        },
                        onRegistroGuardado = {
                            navegarA(Ruta.Historial.ruta)
                        }
                    )
                }
                composable(Ruta.Historial.ruta) {
                    HistorialScreen(
                        uiState = uiState,
                        onSeleccionarFiltro = { emocion -> viewModel.seleccionarFiltroEmocion(emocion) },
                        onEliminarRegistro = { id -> viewModel.eliminarRegistro(id) }
                    )
                }
                composable(Ruta.Ayuda.ruta) {
                    AyudaScreen(uiState = uiState)
                }
            }
        }
    }
}