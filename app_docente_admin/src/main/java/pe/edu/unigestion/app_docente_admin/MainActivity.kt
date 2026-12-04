package pe.edu.unigestion.app_docente_admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import pe.edu.unigestion.app_docente_admin.ui.navigation.DocenteNav
import pe.edu.unigestion.app_docente_admin.ui.theme.DocenteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DocenteTheme {
                DocenteNav()
            }
        }
    }
}
