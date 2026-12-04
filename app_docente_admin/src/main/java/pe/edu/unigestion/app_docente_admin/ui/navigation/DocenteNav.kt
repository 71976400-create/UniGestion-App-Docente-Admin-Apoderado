package pe.edu.unigestion.app_docente_admin.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.EventSeat
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Grade
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import pe.edu.unigestion.app_docente_admin.ui.components.DocenteConnectivityState
import pe.edu.unigestion.app_docente_admin.ui.components.LocalOpenEndDrawer
import pe.edu.unigestion.app_docente_admin.ui.screens.*
import pe.edu.unigestion.app_docente_admin.viewmodel.DocenteMainViewModel

private data class DocenteDrawerItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val category: String
)

@Composable
fun DocenteNav() {
    val nav = rememberNavController()
    val vm: DocenteMainViewModel = viewModel()
    val usuario by vm.usuarioActivo.collectAsState()

    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Rutas.SPLASH
    val drawerEnabled = currentRoute != Rutas.SPLASH && currentRoute != Rutas.LOGIN

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val destinations = remember {
        listOf(
            DocenteDrawerItem(Rutas.INICIO, "Vista 1 · Sesión en Vivo y QR", Icons.Outlined.Home, "GESTIÓN DOCENTE DE AULA"),
            DocenteDrawerItem(Rutas.QR, "Proyector QR y Cierre de Acta", Icons.Outlined.QrCode2, "GESTIÓN DOCENTE DE AULA"),
            DocenteDrawerItem(Rutas.NOTAS, "Vista 2 · Gestión de Calificaciones", Icons.Outlined.Grade, "GESTIÓN DOCENTE DE AULA"),
            DocenteDrawerItem(Rutas.JUSTIFICACIONES, "Vista 3 · Bandeja de Justificaciones", Icons.Outlined.FactCheck, "GESTIÓN DOCENTE DE AULA"),
            DocenteDrawerItem(Rutas.RIESGO, "Vista 4 · Alerta Temprana (ML-01)", Icons.Outlined.WarningAmber, "GESTIÓN DOCENTE DE AULA"),
            DocenteDrawerItem(Rutas.TABLERO, "Vista 5 · Tablero Administrativo BI", Icons.Outlined.Analytics, "ADMINISTRACIÓN Y FINANZAS"),
            DocenteDrawerItem(Rutas.MOROSIDAD, "Conciliación y Morosidad (Banco)", Icons.Outlined.AccountBalanceWallet, "ADMINISTRACIÓN Y FINANZAS"),
            DocenteDrawerItem(Rutas.CUPOS, "Secciones y Cupos (30 Cursos)", Icons.Outlined.EventSeat, "ADMINISTRACIÓN Y FINANZAS")
        )
    }

    val openDrawerCallback: () -> Unit = {
        if (drawerEnabled) {
            scope.launch { drawerState.open() }
        }
    }

    val navContent: @Composable () -> Unit = {
        CompositionLocalProvider(LocalOpenEndDrawer provides openDrawerCallback) {
            NavHost(navController = nav, startDestination = Rutas.SPLASH) {
                composable(Rutas.SPLASH) {
                    SplashScreen(
                        onFinished = {
                            nav.navigate(Rutas.LOGIN) {
                                popUpTo(Rutas.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Rutas.LOGIN) {
                    LoginScreen(
                        onEntrar = {
                            nav.navigate(Rutas.INICIO) {
                                popUpTo(Rutas.LOGIN) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Rutas.INICIO) {
                    InicioScreen(
                        onAbrir = { route ->
                            nav.navigate(route) {
                                launchSingleTop = true
                            }
                        },
                        onSalir = {
                            nav.navigate(Rutas.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Rutas.QR) { QrAsistenciaScreen { nav.popBackStack() } }
                composable(Rutas.NOTAS) { NotasScreen { nav.popBackStack() } }
                composable(Rutas.JUSTIFICACIONES) { JustificacionesScreen { nav.popBackStack() } }
                composable(Rutas.RIESGO) { AlumnosRiesgoScreen { nav.popBackStack() } }
                composable(Rutas.TABLERO) { TableroScreen { nav.popBackStack() } }
                composable(Rutas.MOROSIDAD) { MorosidadScreen { nav.popBackStack() } }
                composable(Rutas.CUPOS) { CuposScreen { nav.popBackStack() } }
            }
        }
    }

    if (!drawerEnabled) {
        navContent()
    } else {
        // NAVEGACIÓN LATERAL DERECHA (END NAVIGATION DRAWER) via LayoutDirection.Rtl
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = true,
                drawerContent = {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        ModalDrawerSheet(
                            drawerShape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp),
                            drawerContainerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.width(310.dp)
                        ) {
                            val nombre = usuario?.nombre ?: "Ing. Carlos Mendoza"
                            val rol = (usuario?.rol ?: "docente / admin").uppercase()
                            val online = DocenteConnectivityState.online
                            val dotColor = if (online) Color(0xFF10B981) else Color(0xFFF59E0B)

                            // Cabecera compacta minimalista
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 22.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                                            .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "CM",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = nombre,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = usuario?.correo ?: "docente@uni.pe",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = "ROL: $rol",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(
                                        color = dotColor.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = if (online) "● Sesión Online" else "○ Sesión Offline",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = dotColor,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                            val grouped = destinations.groupBy { it.category }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                grouped.entries.forEachIndexed { idx, (cat, items) ->
                                    if (idx > 0) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                        )
                                    }
                                    Text(
                                        text = cat,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                    items.forEach { dest ->
                                        val selected = currentRoute == dest.route
                                        NavigationDrawerItem(
                                            label = {
                                                Text(
                                                    text = dest.label,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                                            selected = selected,
                                            onClick = {
                                                scope.launch { drawerState.close() }
                                                if (currentRoute != dest.route) {
                                                    nav.navigate(dest.route) {
                                                        launchSingleTop = true
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = NavigationDrawerItemDefaults.colors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary
                                            )
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                            Box(modifier = Modifier.padding(16.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        scope.launch { drawerState.close() }
                                        nav.navigate(Rutas.LOGIN) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Cerrar Sesión", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    navContent()
                }
            }
        }
    }
}
