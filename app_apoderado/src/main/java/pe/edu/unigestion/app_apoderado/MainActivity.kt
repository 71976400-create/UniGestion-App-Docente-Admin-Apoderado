package pe.edu.unigestion.app_apoderado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import pe.edu.unigestion.app_apoderado.ui.navigation.ApoderadoNav
import pe.edu.unigestion.app_apoderado.ui.theme.ApoderadoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ApoderadoTheme {
                ApoderadoNav()
            }
        }
    }
}
