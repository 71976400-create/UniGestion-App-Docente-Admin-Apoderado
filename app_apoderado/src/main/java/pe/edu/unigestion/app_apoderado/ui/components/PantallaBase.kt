package pe.edu.unigestion.app_apoderado.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pe.edu.unigestion.app_apoderado.ui.theme.ApoderadoThemeState

/**
 * CompositionLocal que permite abrir el End Navigation Drawer (Drawer lateral derecho)
 * desde el extremo derecho de cualquier `UniTopAppBar`.
 */
val LocalOpenEndDrawer = compositionLocalOf<(() -> Unit)?> { null }

@Composable
fun PantallaBase(titulo: String, detalle: String, onVolver: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(titulo, style = MaterialTheme.typography.headlineSmall)
        Text(detalle)
        Button(onClick = onVolver) { Text("Volver") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniTopAppBar(
    title: String,
    subtitle: String? = null,
    conectado: Boolean = true,
    pendientesCount: Int = 0,
    onBack: (() -> Unit)? = null,
    onSyncNow: (() -> Unit)? = null,
    onOpenDrawer: (() -> Unit)? = null
) {
    val openDrawerCallback = onOpenDrawer ?: LocalOpenEndDrawer.current
    val badgeColor = if (conectado) Color(0xFF10B981) else Color(0xFFF59E0B)

    Column {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
                titleContentColor = MaterialTheme.colorScheme.onBackground
            ),
            title = {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            },
            navigationIcon = {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            },
            actions = {
                // Indicador de conectividad online/offline discreto tipo píldora
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = badgeColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .then(if (onSyncNow != null) Modifier.clickable { onSyncNow() } else Modifier)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(badgeColor)
                        )
                        Text(
                            text = if (conectado) {
                                if (pendientesCount > 0) "Sync ($pendientesCount)" else "Online"
                            } else {
                                "Offline"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeColor
                        )
                    }
                }

                // Alternancia de tema Claro / Oscuro
                IconButton(onClick = { ApoderadoThemeState.toggle() }) {
                    Icon(
                        imageVector = if (ApoderadoThemeState.isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = "Alternar tema claro/oscuro",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (onSyncNow != null) {
                    IconButton(onClick = onSyncNow) {
                        Icon(
                            imageVector = Icons.Outlined.Sync,
                            contentDescription = "Sincronizar ahora",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Botón de menú hamburguesa en el extremo DERECHO para abrir el drawer derecho
                if (openDrawerCallback != null) {
                    IconButton(onClick = openDrawerCallback) {
                        Icon(
                            imageVector = Icons.Outlined.Menu,
                            contentDescription = "Abrir menú lateral derecho",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        )
        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )
    }
}

@Composable
fun ConnectivityBanner(
    conectado: Boolean,
    pendientesCount: Int,
    onToggleModoOffline: () -> Unit,
    onForzarSync: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (conectado) Color(0xFF0A2E22).copy(alpha = 0.16f) else Color(0xFF332110).copy(alpha = 0.25f),
        animationSpec = tween(400),
        label = "ColorConnectivityApoderado"
    )
    val accentColor by animateColorAsState(
        targetValue = if (conectado) Color(0xFF10B981) else Color(0xFFF59E0B),
        animationSpec = tween(400),
        label = "AccentConnectivityApoderado"
    )

    Surface(
        color = bgColor,
        modifier = Modifier
            .fillMaxWidth()
            .border(0.5.dp, accentColor.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(accentColor))
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (conectado) Icons.Default.CloudDone else Icons.Default.CloudOff,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (conectado) {
                        if (pendientesCount == 0) "Conectado y sincronizado"
                        else "Conectado · $pendientesCount cambio(s) en cola"
                    } else {
                        "Modo sin conexión · Cambios en Room ($pendientesCount)"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = onToggleModoOffline,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        if (conectado) "Simular Offline" else "Conectar",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor
                    )
                }
                TextButton(
                    onClick = onForzarSync,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        "Sync",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun UniversityCard(
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val borderStroke = BorderStroke(
        width = 1.dp,
        color = (accentColor ?: MaterialTheme.colorScheme.outlineVariant).copy(alpha = 0.35f)
    )
    val cardModifier = modifier
        .fillMaxWidth()
        .shadow(
            elevation = 3.dp,
            shape = shape,
            ambientColor = (accentColor ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.2f),
            spotColor = (accentColor ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.2f)
        )
        .then(if (onClick != null) Modifier.clip(shape).clickable { onClick() } else Modifier)

    Surface(
        modifier = cardModifier,
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = borderStroke,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (accentColor != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Brush.horizontalGradient(listOf(accentColor, accentColor.copy(alpha = 0.15f))))
                )
            }
            Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), content = content)
        }
    }
}

@Composable
fun ShimmerLoadingList(itemsCount: Int = 3, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "ShimmerApoderado")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ShimmerTranslateApoderado"
    )
    val brush = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        ),
        start = Offset.Zero,
        end = Offset(x = translateAnim, y = translateAnim)
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = modifier.fillMaxWidth()) {
        repeat(itemsCount) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(brush))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.fillMaxWidth(0.7f).height(16.dp).clip(RoundedCornerShape(6.dp)).background(brush))
                        Box(modifier = Modifier.fillMaxWidth(0.9f).height(12.dp).clip(RoundedCornerShape(6.dp)).background(brush))
                    }
                }
            }
        }
    }
}

@Composable
fun AttendanceTrafficLight(
    cursoNombre: String,
    porcentajeInasistencia: Double,
    faltasRestantes: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val semaforoColor = when {
        porcentajeInasistencia > 20.0 -> Color(0xFFEF4444)
        porcentajeInasistencia >= 10.0 -> Color(0xFFF59E0B)
        else -> Color(0xFF10B981)
    }
    val estadoChip = when {
        porcentajeInasistencia > 20.0 -> "Riesgo de desaprobación (>20% · RN-02)"
        porcentajeInasistencia >= 10.0 -> "Quedan $faltasRestantes falta(s) antes del límite"
        else -> "Asistencia al día (<10%)"
    }
    val progresoAnimado by animateFloatAsState(
        targetValue = (porcentajeInasistencia.toFloat() / 25f).coerceIn(0f, 1f),
        animationSpec = tween(700),
        label = "ProgresoSemaforoApoderado"
    )

    UniversityCard(modifier = modifier, accentColor = semaforoColor, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = semaforoColor.copy(alpha = 0.18f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = semaforoColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progresoAnimado,
                        useCenter = false,
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "${String.format("%.0f", porcentajeInasistencia)}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = semaforoColor
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(cursoNombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { progresoAnimado },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(999.dp)),
                    color = semaforoColor,
                    trackColor = semaforoColor.copy(alpha = 0.16f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (porcentajeInasistencia >= 10.0) Icons.Default.Warning else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = semaforoColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(estadoChip, style = MaterialTheme.typography.labelSmall, color = semaforoColor)
                }
            }
        }
    }
}

@Composable
fun CountdownTimerQR(
    contenidoQr: String,
    segundosRestantes: Int = 30,
    subtitulo: String? = null
) {
    UniversityCard(accentColor = MaterialTheme.colorScheme.primary) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val grid = 15
                    val cellW = size.width / grid
                    val cellH = size.height / grid
                    val seed = contenidoQr.hashCode()
                    for (r in 0 until grid) {
                        for (c in 0 until grid) {
                            val isCorner = (r < 4 && c < 4) || (r < 4 && c >= grid - 4) || (r >= grid - 4 && c < 4)
                            val bit = ((seed shr ((r * grid + c) % 28)) and 1) == 1 || isCorner
                            if (bit) {
                                drawRect(
                                    color = Color(0xFF0A0F1D),
                                    topLeft = Offset(c * cellW, r * cellH),
                                    size = Size(cellW * 0.9f, cellH * 0.9f)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(contenidoQr, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall)
            if (subtitulo != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    subtitulo,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun QRDisplayView(
    contenidoQr: String,
    subtitulo: String? = null
) {
    CountdownTimerQR(contenidoQr = contenidoQr, subtitulo = subtitulo)
}

@Composable
fun ItemCard(
    titulo: String,
    subtitulo: String,
    etiqueta: String? = null,
    colorEtiqueta: Color = MaterialTheme.colorScheme.primary,
    onClick: (() -> Unit)? = null,
    contenidoExtra: (@Composable ColumnScope.() -> Unit)? = null
) {
    UniversityCard(
        accentColor = if (etiqueta != null) colorEtiqueta else null,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            if (etiqueta != null) {
                Surface(color = colorEtiqueta.copy(alpha = 0.16f), shape = RoundedCornerShape(999.dp)) {
                    Text(
                        text = etiqueta,
                        color = colorEtiqueta,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (contenidoExtra != null) {
            Spacer(modifier = Modifier.height(12.dp))
            contenidoExtra()
        }
    }
}

@Composable
fun EmptyStateView(mensaje: String) {
    UniversityCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Inbox, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(mensaje, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        }
    }
}
