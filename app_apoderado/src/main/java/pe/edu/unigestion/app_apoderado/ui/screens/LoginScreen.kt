package pe.edu.unigestion.app_apoderado.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FamilyRestroom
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
import pe.edu.unigestion.app_apoderado.ui.components.LogoUniGestionApoderado
import pe.edu.unigestion.app_apoderado.ui.components.UniversityCard
import pe.edu.unigestion.app_apoderado.viewmodel.ApoderadoMainViewModel

@Composable
fun LoginScreen(onEntrar: () -> Unit) {
    val vm: ApoderadoMainViewModel = viewModel()
    val mensaje by vm.mensaje.collectAsState()

    var modoRegistro by rememberSaveable { mutableStateOf(false) }
    var nombre by rememberSaveable { mutableStateOf("Rosa Vargas Huamán") }
    var correo by rememberSaveable { mutableStateOf("apoderado@uni.pe") }
    var clave by rememberSaveable { mutableStateOf("apoderado123") }
    var mostrarClave by rememberSaveable { mutableStateOf(false) }

    val correoValido = correo.contains("@") && correo.endsWith(".pe")
    val claveValida = clave.length >= 6

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A0F1D), Color(0xFF2B1C07), Color(0xFF0A0F1D))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        UniversityCard(accentColor = Color(0xFFF59E0B)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF59E0B).copy(alpha = 0.18f))
                        .border(1.5.dp, Color(0xFFFFB547), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    LogoUniGestionApoderado(size = 42.dp)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "UniGestión · Apoderado",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "RN-06: Solo visualiza hijos vinculados y autorizados",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(false to "Iniciar Sesión", true to "Crear Cuenta").forEach { (registro, etiqueta) ->
                        Surface(
                            color = if (modoRegistro == registro) Color(0xFFF59E0B) else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                            onClick = { modoRegistro = registro },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                etiqueta,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (modoRegistro == registro) Color(0xFF1A1205) else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                if (modoRegistro) {
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre completo del apoderado") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    AssistChip(
                        onClick = { correo = "apoderado@uni.pe"; clave = "apoderado123" },
                        label = { Text("Rosa Vargas (Madre de Mateo y Lucía)", maxLines = 1) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text("Correo del apoderado (@uni.pe)") },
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
                        if (modoRegistro) vm.registrar(nombre, correo, clave, onEntrar)
                        else vm.login(correo, clave, onEntrar)
                    },
                    enabled = correoValido && claveValida,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        if (modoRegistro) "Registrar en Room e Ingresar" else "Ingresar al Portal Familiar",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
