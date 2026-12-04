package pe.edu.unigestion.app_apoderado.ui.navigation

sealed class ScreenRoute(val route: String, val title: String) {
    data object Splash : ScreenRoute(Rutas.SPLASH, "Splash")
    data object Login : ScreenRoute(Rutas.LOGIN, "Iniciar Sesión")
    data object Dashboard : ScreenRoute(Rutas.INICIO, "Perfil del Alumno Vinculado")
    data object Alumnos : ScreenRoute(Rutas.ALUMNOS, "Autorizaciones RN-06")
    data object Avance : ScreenRoute(Rutas.AVANCE, "Avance y Asistencias")
    data object Inasistencias : ScreenRoute(Rutas.INASISTENCIAS, "Semáforo de Inasistencias")
    data object Alertas : ScreenRoute(Rutas.ALERTAS, "Centro de Alertas")
    data object Pensiones : ScreenRoute(Rutas.PENSIONES, "Caja y Pago de Pensiones")
    data object PagarQr : ScreenRoute(Rutas.PAGAR, "Pasarela QR Banco Andino")
}

object Rutas {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val INICIO = "inicio"
    const val ALUMNOS = "alumnos"
    const val AVANCE = "avance"
    const val INASISTENCIAS = "inasistencias"
    const val PENSIONES = "pensiones"
    const val PAGAR = "pagar"
    const val ALERTAS = "alertas"
}
