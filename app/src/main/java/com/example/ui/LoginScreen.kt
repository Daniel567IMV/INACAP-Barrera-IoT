package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.theme.InacapCharcoal
import com.example.ui.theme.InacapRed
import com.example.ui.theme.IoTFreeGreen
import com.example.ui.theme.IoTFreeGreenBg
import com.example.ui.theme.IoTFreeGreenDarkBg
import com.example.ui.theme.IoTFreeGreenLight
import com.example.ui.theme.IoTOccupiedRed
import com.example.ui.theme.IoTOccupiedRedBg
import com.example.ui.theme.IoTOccupiedRedDarkBg
import com.example.ui.theme.IoTOccupiedRedLight
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.viewmodel.MainUiState

/**
 * Pantalla de Autenticación Institucional INACAP bajo ISO/IEC 27000 / 27400.
 * Mantiene intactos los parámetros y testTags (`username_input`, `password_input`,
 * `keep_session_checkbox`, `initial_setup_button`, `login_button`, `register_credentials_button`).
 */
@Composable
fun LoginScreen(
    uiState: MainUiState,
    onLoginSubmit: (username: String, password: String, keepSession: Boolean) -> Unit,
    onRegisterOrUpdate: (username: String, password: String, autoSignIn: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val haptic = LocalHapticFeedback.current

    var username by rememberSaveable(uiState.lastRegisteredOperator) {
        mutableStateOf(uiState.lastRegisteredOperator)
    }
    var password by rememberSaveable { mutableStateOf("") }
    var keepSession by rememberSaveable { mutableStateOf(true) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Encabezado Industrial Limpio con Emblema de Barrera Inteligente
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = InacapCharcoal,
                border = BorderStroke(1.dp, Color(0xFF2D313A)),
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF15171C), Color(0xFF2E1216))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = InacapRed,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "INACAP",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = Color.White.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "TI3042 • ES3",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFE5E7EB),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Emblema vectorial minimalista de barrera automatizada
                        BarrierLogoEmblem(modifier = Modifier.size(40.dp))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Barrera IoT Inteligente",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Monitoreo de estacionamiento ESP32, control OT seguro y sincronización offline Room.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFBDC3CE)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 2. Tarjeta Elevada de Autenticación / Registro Inicial
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = "Seguridad ISO 27400",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (uiState.needsInitialSetup) {
                                    "Configuración Inicial de Operador"
                                } else {
                                    "Acceso de Operador OT"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (uiState.needsInitialSetup) {
                                    "Define tu credencial local cifrada (cero claves precargadas)"
                                } else {
                                    "Verificación cifrada AES256-GCM + SHA-256 con Salt"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Operador / ID Institucional") },
                        placeholder = { Text("ej. operador.inacap") },
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = "Icono Operador")
                        },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("username_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Clave de Seguridad (mín. 8 caracteres)") },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = "Icono Clave")
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (passwordVisible) "Ocultar clave" else "Mostrar clave"
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = keepSession,
                            onCheckedChange = { keepSession = it },
                            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("keep_session_checkbox")
                        )
                        Text(
                            text = "Mantener sesión cifrada activa (AES256-GCM)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    AnimatedVisibility(
                        visible = !uiState.authFeedbackMessage.isNullOrBlank(),
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        val msg = uiState.authFeedbackMessage.orEmpty()
                        val feedbackBg = if (uiState.isAuthError) {
                            if (isDark) IoTOccupiedRedDarkBg else IoTOccupiedRedBg
                        } else {
                            if (isDark) IoTFreeGreenDarkBg else IoTFreeGreenBg
                        }
                        val feedbackAccent = if (uiState.isAuthError) {
                            if (isDark) IoTOccupiedRedLight else IoTOccupiedRed
                        } else {
                            if (isDark) IoTFreeGreenLight else IoTFreeGreen
                        }

                        Surface(
                            color = feedbackBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, feedbackAccent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (uiState.isAuthError) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = feedbackAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = msg,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (uiState.needsInitialSetup) {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onRegisterOrUpdate(username, password, true)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = InacapRed),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("initial_setup_button")
                        ) {
                            Icon(Icons.Default.Key, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("REGISTRAR OPERADOR E INGRESAR", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onLoginSubmit(username, password, keepSession)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = InacapRed),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("login_button")
                        ) {
                            Icon(Icons.Default.Key, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("INICIAR SESIÓN SEGURA", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = { onRegisterOrUpdate(username, password, false) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("register_credentials_button")
                        ) {
                            Text("Registrar / Rotar Hash SHA-256 Local")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Resumen Compacto de Evidencia Criptográfica ISO/IEC 27400
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = "ISO 27400",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "PROTECCIÓN ISO/IEC 27000 • 27400 ACTIVA",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "AES256-GCM • SHA-256 + Salt 16B • Huella: ${uiState.sha256Fingerprint}",
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BarrierLogoEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Pedestal
        drawRoundRect(
            color = InacapRed,
            topLeft = Offset(w * 0.14f, h * 0.42f),
            size = Size(w * 0.24f, h * 0.48f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Brazo elevado a 35°
        val pivot = Offset(w * 0.26f, h * 0.54f)
        rotate(degrees = -35f, pivot = pivot) {
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(pivot.x, pivot.y - h * 0.08f),
                size = Size(w * 0.68f, h * 0.16f),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawRect(
                color = InacapRed,
                topLeft = Offset(pivot.x + w * 0.24f, pivot.y - h * 0.08f),
                size = Size(w * 0.14f, h * 0.16f)
            )
            drawRect(
                color = InacapRed,
                topLeft = Offset(pivot.x + w * 0.48f, pivot.y - h * 0.08f),
                size = Size(w * 0.12f, h * 0.16f)
            )
        }
        drawCircle(color = InacapCharcoal, radius = w * 0.07f, center = pivot)
        drawCircle(color = IoTFreeGreenLight, radius = w * 0.06f, center = Offset(w * 0.78f, h * 0.76f))
    }
}
