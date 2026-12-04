package pe.edu.unigestion.app_apoderado.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import pe.edu.unigestion.app_apoderado.ui.components.LocalOpenEndDrawer
import pe.edu.unigestion.app_apoderado.ui.screens.*
import pe.edu.unigestion.app_apoderado.viewmodel.ApoderadoMainViewModel

private data class ApoderadoDrawerEntry(
    val route: String,
    val label: String,
    val subtitle: String,
    val icon: ImageVector,
    val category: String
)

@Composable
fun ApoderadoNav() {
    val nav = rememberNavController()
    val vm: ApoderadoMainViewModel = viewModel()
    val usuario by vm.usuarioActivo.collectAsState()
    val conectado by vm.conectado.collectAsState()

    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Rutas.SPLASH
    val showEndDrawer = currentRoute != Rutas.SPLASH && currentRoute != Rutas.LOGIN

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val drawerEntries = remember {
        listOf(
            ApoderadoDrawerEntry(
                route = Rutas.INICIO,
                label = "Perfil del Alumno Vinculado",
                subtitle = "Selector de hijos y resumen RN-06",
                icon = Icons.Outlined.FamilyRestroom,
                category = "SEGUIMIENTO FAMILIAR"
            ),
            ApoderadoDrawerEntry(
                route = Rutas.AVANCE,
                label = "Avance y Asistencias",
                subtitle = "Notas parciales y faltas por asignatura",
                icon = Icons.Outlined.BarChart,
                category = "SEGUIMIENTO FAMILIAR"
            ),
            ApoderadoDrawerEntry(
                route = Rutas.INASISTENCIAS,
                label = "Semáforo de Inasistencias",
                subtitle = "Control <10%, 10-20% y >20% (RN-02)",
                icon = Icons.Outlined.FactCheck,
                category = "SEGUIMIENTO FAMILIAR"
            ),
            ApoderadoDrawerEntry(
                route = Rutas.ALERTAS,
                label = "Centro de Alertas",
                subtitle = "Avisos preventivos al 10% y 15%",
                icon = Icons.Outlined.NotificationsActive,
                category = "ALERTAS Y AUTORIZACIONES"
            ),
            ApoderadoDrawerEntry(
                route = Rutas.ALUMNOS,
                label = "Autorizaciones RN-06",
                subtitle = "Estudiantes vinculados y consentimiento",
                icon = Icons.Outlined.VerifiedUser,
                category = "ALERTAS Y AUTORIZACIONES"
            ),
            ApoderadoDrawerEntry(
                route = Rutas.PENSIONES,
                label = "Caja y Pago de Pensiones",
                subtitle = "Estado de cuenta y pasarela Banco Andino",
                icon = Icons.Outlined.AccountBalanceWallet,
                category = "FINANZAS · BANCO ANDINO"
            ),
            ApoderadoDrawerEntry(
                route = Rutas.PAGAR,
                label = "Pagar con QR Banco Andino",
                subtitle = "Generación de orden QR y conciliación",
                icon = Icons.Outlined.QrCode2,
                category = "FINANZAS · BANCO ANDINO"
            )
        )
    }

    val openEndDrawer: () -> Unit = {
        scope.launch { drawerState.open() }
    }

    CompositionLocalProvider(
        LocalOpenEndDrawer provides if (showEndDrawer) openEndDrawer else null
    ) {
        // Configuración expresa hacia el lado DERECHO mediante LayoutDirection.Rtl
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = showEndDrawer,
                drawerContent = {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        ModalDrawerSheet(
                            drawerShape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp),
                            drawerContainerColor = MaterialTheme.colorScheme.surface,
                            drawerTonalElevation = 4.dp,
                            modifier = Modifier.width(315.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .padding(horizontal = 16.dp, vertical = 20.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    // Cabecera compacta moderna
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        border = BorderStroke(
                                            1.dp,
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(46.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.linearGradient(
                                                            listOf(Color(0xFFF59E0B), Color(0xFFD97706))
                                                        )
                                                    )
                                                    .border(
                                                        1.5.dp,
                                                        Color(0xFFFFB547),
                                                        CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = (usuario?.nombre ?: "Rosa Vargas")
                                                        .split(" ")
                                                        .take(2)
                                                        .joinToString("") { it.take(1).uppercase() },
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color(0xFF1A1204)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = usuario?.nombre ?: "Rosa Vargas",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "Rol: Apoderado Vinculado (RN-06)",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(7.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (conectado) Color(0xFF10B981) else Color(0xFFF59E0B)
                                                            )
                                                    )
                                                    Text(
                                                        text = if (conectado) "Sesión Activa · Online" else "Sesión Activa · Offline",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (conectado) Color(0xFF10B981) else Color(0xFFF59E0B)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Destinos divididos por categorías lógicas con HorizontalDivider
                                    val grouped = drawerEntries.groupBy { it.category }
                                    grouped.entries.forEachIndexed { index, (category, items) ->
                                        if (index > 0) {
                                            HorizontalDivider(
                                                modifier = Modifier.padding(vertical = 4.dp),
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                            )
                                        }
                                        Text(
                                            text = category,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(start = 12.dp, top = 6.dp, bottom = 2.dp)
                                        )
                                        items.forEach { item ->
                                            val selected = currentRoute == item.route
                                            NavigationDrawerItem(
                                                selected = selected,
                                                onClick = {
                                                    scope.launch { drawerState.close() }
                                                    if (currentRoute != item.route) {
                                                        nav.navigate(item.route) {
                                                            launchSingleTop = true
                                                        }
                                                    }
                                                },
                                                icon = {
                                                    Icon(
                                                        imageVector = item.icon,
                                                        contentDescription = item.label
                                                    )
                                                },
                                                label = {
                                                    Column {
                                                        Text(
                                                            text = item.label,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                        )
                                                        Text(
                                                            text = item.subtitle,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                },
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier.padding(vertical = 1.dp)
                                            )
                                        }
                                    }
                                }

                                // Botón de cierre de sesión al fondo del drawer
                                Column {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(bottom = 12.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            scope.launch { drawerState.close() }
                                            nav.navigate(Rutas.LOGIN) {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = MaterialTheme.colorScheme.error
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Cerrar Sesión", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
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
                                onAbrir = { nav.navigate(it) },
                                onSalir = {
                                    nav.navigate(Rutas.LOGIN) {
                                        popUpTo(Rutas.INICIO) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(Rutas.ALUMNOS) { MisAlumnosScreen { nav.popBackStack() } }
                        composable(Rutas.AVANCE) { AvanceCursoScreen { nav.popBackStack() } }
                        composable(Rutas.INASISTENCIAS) { InasistenciasScreen { nav.popBackStack() } }
                        composable(Rutas.PENSIONES) { PensionesScreen { nav.popBackStack() } }
                        composable(Rutas.PAGAR) { PagarQrScreen { nav.popBackStack() } }
                        composable(Rutas.ALERTAS) { AlertasScreen { nav.popBackStack() } }
                    }
                }
            }
        }
    }
}
