package pe.edu.unigestion.app_docente_admin.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.edu.unigestion.app_docente_admin.ui.components.LogoUniGestionDocente
import pe.edu.unigestion.app_docente_admin.ui.components.UniversityCard
import pe.edu.unigestion.app_docente_admin.viewmodel.DocenteMainViewModel

@Composable
fun LoginScreen(onEntrar: () -> Unit) {
    val vm: DocenteMainViewModel = viewModel()
    val mensaje by vm.mensaje.collectAsState()

    var modoRegistro by rememberSaveable { mutableStateOf(false) }
    var nombre by rememberSaveable { mutableStateOf("Ing. Carlos Mendoza") }
    var rolRegistro by rememberSaveable { mutableStateOf("docente") }
    var correo by rememberSaveable { mutableStateOf("docente@uni.pe") }
    var clave by rememberSaveable { mutableStateOf("docente123") }
    var mostrarClave by rememberSaveable { mutableStateOf(false) }

    val correoValido = correo.contains("@") && correo.endsWith(".pe")
    val claveValida = clave.length >= 6

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A0F1D), Color(0xFF0F2547), Color(0xFF0A0F1D))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        UniversityCard(accentColor = Color(0xFF2563EB)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2563EB).copy(alpha = 0.18f))
                        .border(1.5.dp, Color(0xFF5AA9FF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    LogoUniGestionDocente(size = 42.dp)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "UniGestión · Docente & Admin",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Roles autorizados: Docente de Aula y Administrativo BI",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Selector Iniciar Sesión / Crear Cuenta (RFA02)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = if (!modoRegistro) Color(0xFF2563EB) else Color.Transparent,
                        shape = RoundedCornerShape(10.dp),
                        onClick = { modoRegistro = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Iniciar Sesión",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (!modoRegistro) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    Surface(
                        color = if (modoRegistro) Color(0xFF2563EB) else Color.Transparent,
                        shape = RoundedCornerShape(10.dp),
                        onClick = { modoRegistro = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Crear Cuenta",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (modoRegistro) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (!modoRegistro) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        FilterChip(
                            selected = correo == "docente@uni.pe",
                            onClick = { correo = "docente@uni.pe"; clave = "docente123" },
                            label = { Text("Sesión Docente", maxLines = 1) }
                        )
                        FilterChip(
                            selected = correo == "admin@uni.pe",
                            onClick = { correo = "admin@uni.pe"; clave = "admin123" },
                            label = { Text("Sesión Admin BI", maxLines = 1) }
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        FilterChip(
                            selected = rolRegistro == "docente",
                            onClick = { rolRegistro = "docente" },
                            label = { Text("Rol: Docente", maxLines = 1) }
                        )
                        FilterChip(
                            selected = rolRegistro == "administrativo",
                            onClick = { rolRegistro = "administrativo" },
                            label = { Text("Rol: Administrativo", maxLines = 1) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                AnimatedVisibility(visible = modoRegistro) {
                    Column {
                        OutlinedTextField(
                            value = nombre,
                            onValueChange = { nombre = it },
                            label = { Text("Nombre completo") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text("Correo institucional (@uni.pe)") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    isError = correo.isNotEmpty() && !correoValido,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = clave,
                    onValueChange = { clave = it },
                    label = { Text("Contraseña") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { mostrarClave = !mostrarClave }) {
                            Icon(
                                imageVector = if (mostrarClave) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Alternar visibilidad"
                            )
                        }
                    },
                    visualTransformation = if (mostrarClave) VisualTransformation.None else PasswordVisualTransformation(),
                    isError = clave.isNotEmpty() && !claveValida,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                mensaje?.let { msg ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(msg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = {
                        if (modoRegistro) {
                            vm.registrarUsuario(nombre, correo, clave, rolRegistro, onEntrar)
                        } else {
                            vm.login(correo, clave, onEntrar)
                        }
                    },
                    enabled = correoValido && claveValida,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        if (modoRegistro) "Registrar en Room e Ingresar" else "Ingresar a Consola Docente / BI",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
