package cl.duoc.vitairosm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import cl.duoc.vitairosm.ui.VitairosApp
import cl.duoc.vitairosm.ui.theme.VitairosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VitairosTheme {
                VitairosApp()
            }
        }
    }
}