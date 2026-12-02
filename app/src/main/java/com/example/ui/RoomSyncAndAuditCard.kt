package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.theme.InacapCharcoal
import com.example.ui.theme.InacapRed
import com.example.ui.theme.IoTFreeGreen
import com.example.ui.theme.IoTFreeGreenBg
import com.example.ui.theme.IoTFreeGreenDarkBg
import com.example.ui.theme.IoTFreeGreenLight
import com.example.ui.theme.IoTManualAmber
import com.example.ui.theme.IoTManualAmberBg
import com.example.ui.theme.IoTManualAmberDarkBg
import com.example.ui.theme.IoTManualAmberLight
import com.example.ui.theme.IoTOccupiedRed
import com.example.ui.theme.IoTOccupiedRedLight
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.viewmodel.MainUiState

/**
 * Secciones colapsables de Persistencia Local Room (SQLite) + Configuración Segura ISO 27400
 * y Bitácora en Vivo (Telemetría, ACK y ERR) con marca de hora local legible.
 */
@Composable
fun RoomSyncAndAuditCard(
    uiState: MainUiState,
    onSyncPendingRoom: () -> Unit,
    onClearSyncedRoom: () -> Unit,
    onSaveSecureConfig: (syncEndpointUrl: String, sharedOtToken: String) -> Unit,
    onClearAuditLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val haptic = LocalHapticFeedback.current

    var roomSectionExpanded by rememberSaveable { mutableStateOf(false) }
    var auditSectionExpanded by rememberSaveable { mutableStateOf(true) }
    var showSecurityConfig by rememberSaveable { mutableStateOf(false) }
    var endpointUrlInput by rememberSaveable(uiState.configuredSyncEndpoint) {
        mutableStateOf(uiState.configuredSyncEndpoint)
    }
    var sharedTokenInput by rememberSaveable { mutableStateOf("") }

    val pendingAccent = if (isDark) IoTManualAmberLight else IoTManualAmber
    val syncedAccent = if (isDark) IoTFreeGreenLight else IoTFreeGreen
    val errorAccent = if (isDark) IoTOccupiedRedLight else IoTOccupiedRed

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Sección colapsable Room SQLite + Sincronización Offline + ISO 27400
        CollapsibleSectionCard(
            title = "Cola Offline Room (SQLite)",
            subtitle = "Pendientes: ${uiState.roomPendingCount} • Sincronizados: ${uiState.roomSyncedCount}",
            icon = Icons.Default.CloudSync,
            expanded = roomSectionExpanded,
            onToggle = { roomSectionExpanded = !roomSectionExpanded },
            badgeText = if (uiState.roomPendingCount > 0) "${uiState.roomPendingCount} pend." else "Al día",
            badgeColor = if (uiState.roomPendingCount > 0) pendingAccent else syncedAccent
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Estado de Deduplicación Local",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Pendientes (synced=false): ${uiState.roomPendingCount} • Sincronizados: ${uiState.roomSyncedCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("room_sync_counter")
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onClearSyncedRoom()
                        },
                        modifier = Modifier.testTag("btn_clear_synced_room")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Limpiar historial sincronizado",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSyncPendingRoom()
                        },
                        enabled = !uiState.isSyncingRoom && uiState.roomPendingCount > 0,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IoTFreeGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("btn_sync_room_now")
                    ) {
                        Text(
                            text = if (uiState.isSyncingRoom) "Sync..." else "Sincronizar",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.roomRecentRecords.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Sin registros aún en Room SQLite. Cuando el enlace caiga o se envíen eventos se respaldarán con clave única deduplicada.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.roomRecentRecords.take(15).forEach { rec ->
                        val recordBg = if (rec.synced) {
                            if (isDark) IoTFreeGreenDarkBg else IoTFreeGreenBg
                        } else {
                            if (isDark) IoTManualAmberDarkBg else IoTManualAmberBg
                        }
                        val recordAccent = if (rec.synced) syncedAccent else pendingAccent

                        Surface(
                            color = recordBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, recordAccent.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${rec.recordType} • ID:${rec.eventId.take(8)}",
                                        fontFamily = JetBrainsMonoFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Surface(
                                        color = recordAccent.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = if (rec.synced) {
                                                "SYNCED (${rec.syncTarget ?: "OK"})"
                                            } else {
                                                "PENDIENTE (r:${rec.retryCount})"
                                            },
                                            fontFamily = JetBrainsMonoFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = recordAccent,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                val summaryText = if (rec.parkingStatus != null && rec.distanceCm != null) {
                                    "[${rec.formattedCreatedTime()}] ${rec.parkingStatus} • Barrera ${rec.barrierAngle ?: 0}° • Dist ${rec.distanceCm} cm • Plazas ${rec.freeSlots ?: 0}/${rec.totalCapacity ?: 12}"
                                } else {
                                    "[${rec.formattedCreatedTime()}] ${rec.payloadJson.take(96)}"
                                }
                                Text(
                                    text = summaryText,
                                    fontFamily = JetBrainsMonoFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showSecurityConfig = !showSecurityConfig }
                    .padding(vertical = 6.dp)
                    .testTag("toggle_secure_sync_config"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Configuración segura ISO 27400",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Destino Sync y Token OT (ISO 27400)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = if (showSecurityConfig) "Ocultar" else "Configurar",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            AnimatedVisibility(
                visible = showSecurityConfig,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Valores opcionales almacenados exclusivamente en EncryptedSharedPreferences (AES256-GCM), sin secretos hardcodeados.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = endpointUrlInput,
                        onValueChange = { endpointUrlInput = it },
                        label = { Text("URL Endpoint Sync HTTP/HTTPS (opcional)") },
                        placeholder = { Text("https://collector.local/api/parking-sync") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sync_endpoint_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = sharedTokenInput,
                        onValueChange = { sharedTokenInput = it },
                        label = {
                            Text(
                                if (uiState.hasCustomOtToken) {
                                    "Nuevo Token OT Compartido (ya configurado, mín. 8)"
                                } else {
                                    "Token OT Compartido ESP32 (opcional, mín. 8)"
                                }
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("shared_ot_token_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSaveSecureConfig(endpointUrlInput, sharedTokenInput)
                            sharedTokenInput = ""
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_save_secure_config")
                    ) {
                        Text("Guardar en Almacén Cifrado AES256-GCM", fontWeight = FontWeight.SemiBold)
                    }
                    if (!uiState.configFeedbackMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val isConfigError = uiState.configFeedbackMessage.contains("inválida", ignoreCase = true) ||
                            uiState.configFeedbackMessage.contains("mínimo", ignoreCase = true)
                        Text(
                            text = uiState.configFeedbackMessage,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isConfigError) errorAccent else syncedAccent
                        )
                    }
                }
            }
        }

        // 2. Sección colapsable de Bitácora en Vivo (Telemetría, ACK y ERR)
        CollapsibleSectionCard(
            title = "Bitácora en Vivo (JSON)",
            subtitle = "Telemetría, ACK y ERR con hora local legible",
            icon = Icons.Default.Terminal,
            expanded = auditSectionExpanded,
            onToggle = { auditSectionExpanded = !auditSectionExpanded },
            badgeText = "${uiState.auditLogs.size} eventos",
            badgeColor = InacapRed
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CONSOLA DE TRAMAS DELIMITADAS POR '\\n'",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onClearAuditLogs()
                    }
                ) {
                    Text(
                        text = "Limpiar",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Surface(
                color = InacapCharcoal,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF2E323C)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_protocol_audit_log")
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    if (uiState.auditLogs.isEmpty()) {
                        Text(
                            text = "Esperando tramas JSON delimitadas por '\\n' con marca de hora local...",
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF9CA3AF)
                        )
                    } else {
                        uiState.auditLogs.take(30).forEach { log ->
                            val logColor = when {
                                log.isError || log.category == "ERR" -> Color(0xFFFCA5A5)
                                log.isAck || log.category == "ACK" -> Color(0xFF86EFAC)
                                log.category == "TEL" -> Color(0xFF93C5FD)
                                log.category == "SYNC" -> Color(0xFFFDE047)
                                else -> Color(0xFFE5E7EB)
                            }
                            Text(
                                text = "[${log.timestamp}] [${log.category}] ${log.rawFrame}",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = logColor,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
