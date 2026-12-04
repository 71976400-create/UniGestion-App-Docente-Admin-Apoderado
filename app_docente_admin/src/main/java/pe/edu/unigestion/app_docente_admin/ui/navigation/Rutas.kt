package pe.edu.unigestion.app_docente_admin.ui.navigation

sealed class ScreenRoute(val route: String, val title: String) {
    data object Splash : ScreenRoute(Rutas.SPLASH, "Splash")
    data object Login : ScreenRoute(Rutas.LOGIN, "Iniciar Sesión")
    data object Dashboard : ScreenRoute(Rutas.INICIO, "Sesión en Vivo y QR")
    data object QrAsistencia : ScreenRoute(Rutas.QR, "Proyector QR Rotativo 30s")
    data object Notas : ScreenRoute(Rutas.NOTAS, "Gestión de Calificaciones")
    data object Justificaciones : ScreenRoute(Rutas.JUSTIFICACIONES, "Bandeja de Justificaciones")
    data object RiesgoML01 : ScreenRoute(Rutas.RIESGO, "Alerta Temprana ML-01")
    data object Tablero : ScreenRoute(Rutas.TABLERO, "Tablero Administrativo BI")
    data object Morosidad : ScreenRoute(Rutas.MOROSIDAD, "Morosidad y Conciliación")
    data object Cupos : ScreenRoute(Rutas.CUPOS, "Cupos y Secciones")
}

object Rutas {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val INICIO = "inicio"
    const val QR = "qr"
    const val NOTAS = "notas"
    const val JUSTIFICACIONES = "justificaciones"
    const val RIESGO = "riesgo"
    const val TABLERO = "tablero"
    const val MOROSIDAD = "morosidad"
    const val CUPOS = "cupos"
}
