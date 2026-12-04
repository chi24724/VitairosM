package cl.duoc.vitairosm.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Ruta(val ruta: String, val titulo: String, val icono: ImageVector) {
    object Inicio : Ruta("inicio", "Inicio", Icons.Filled.Home)
    object Registro : Ruta("registro", "Registro", Icons.Filled.Edit)
    object Historial : Ruta("historial", "Historial", Icons.AutoMirrored.Filled.List)
    object Ayuda : Ruta("ayuda", "Ayuda", Icons.Filled.Info)

    companion object {
        val items: List<Ruta> by lazy { listOf(Inicio, Registro, Historial, Ayuda) }
    }
}