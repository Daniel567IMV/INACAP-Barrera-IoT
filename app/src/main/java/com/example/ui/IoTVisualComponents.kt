package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ConnectionState
import com.example.data.UiConnectionHealth
import com.example.ui.theme.InacapCharcoal
import com.example.ui.theme.InacapDarkSurface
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
import com.example.ui.theme.IoTOccupiedRedBg
import com.example.ui.theme.IoTOccupiedRedDarkBg
import com.example.ui.theme.IoTOccupiedRedLight
import com.example.ui.theme.IoTStaleOrange
import com.example.ui.theme.IoTStaleOrangeBg
import com.example.ui.theme.IoTStaleOrangeDarkBg
import com.example.ui.theme.IoTStaleOrangeLight
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LcdBacklightGreen
import com.example.ui.theme.LcdBezelDark
import com.example.ui.theme.LcdBezelRim
import com.example.ui.theme.LcdCellGhost
import com.example.ui.theme.LcdCharBright
import com.example.ui.theme.LcdMatrixBg
import com.example.ui.theme.LcdMatrixDeep
import com.example.ui.theme.TwinCanvasBottom
import com.example.ui.theme.TwinCanvasTop
import com.example.ui.theme.TwinGridLine
import com.example.ui.theme.TwinSensorBlue
import com.example.ui.theme.TwinVehicleIdle

/**
 * Contenedor colapsable reutilizable estilo Industrial Material 3 (bordes 16.dp, chevron animado y pill resumen).
 */
@Composable
fun CollapsibleSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    badgeColor: Color = InacapRed,
    headerTestTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "accordion_chevron"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (headerTestTag != null) Modifier.testTag(headerTestTag) else Modifier)
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!badgeText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = badgeColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Contraer sección" else "Expandir sección",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(chevronRotation)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = tween(220)) + fadeIn(animationSpec = tween(180)),
                exit = shrinkVertically(animationSpec = tween(200)) + fadeOut(animationSpec = tween(150))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        content = content
                    )
                }
            }
        }
    }
}

/**
 * Panel Inteligente de Entrada del Estacionamiento:
 * Destaca plazas libres / capacidad total con progreso animado, pill de estado y reloj de última telemetría.
 */
@Composable
fun ParkingEntranceHeaderCard(
    freeSlots: Int,
    totalCapacity: Int,
    parkingStatus: String,
    lastTelemetryTimestamp: String,
    modifier: Modifier = Modifier
) {
    val safeCapacity = totalCapacity.coerceAtLeast(1)
    val safeFree = freeSlots.coerceIn(0, safeCapacity)
    val occupiedCount = safeCapacity - safeFree
    val availabilityRatio = safeFree.toFloat() / safeCapacity.toFloat()
    val animatedRatio by animateFloatAsState(
        targetValue = availabilityRatio,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "parking_availability_ratio"
    )

    val isFull = safeFree == 0
    val isLow = !isFull && availabilityRatio <= 0.25f
    val accentColor = when {
        isFull -> IoTOccupiedRedLight
        isLow -> IoTManualAmberLight
        else -> IoTFreeGreenLight
    }
    val statusChipLabel = when {
        isFull -> "COMPLETO"
        isLow -> "BAJA DISPONIBILIDAD"
        else -> "DISPONIBLE"
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("parking_entrance_card"),
        shape = RoundedCornerShape(16.dp),
        color = InacapCharcoal,
        border = BorderStroke(1.dp, Color(0xFF2D313A)),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF17191E), Color(0xFF24171A))
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = InacapRed,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.LocalParking,
                                contentDescription = "Estacionamiento Inteligente",
                                tint = Color.White,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "ENTRADA ESTACIONAMIENTO",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA6AEBC),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = accentColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = statusChipLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accentColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // Contador principal Plazas Libres / Total
                Surface(
                    color = Color(0xFF101216),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "$safeFree",
                            style = MaterialTheme.typography.displaySmall,
                            fontFamily = JetBrainsMonoFamily,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("free_slots_value")
                        )
                        Text(
                            text = " / $safeCapacity",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = JetBrainsMonoFamily,
                            color = Color(0xFFB4BCC9),
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LinearProgressIndicator(
                progress = { animatedRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = accentColor,
                trackColor = Color(0xFF2D323C)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ocupadas: $occupiedCount  •  Acceso: $parkingStatus",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFD1D5DB)
                )
                Surface(
                    color = Color(0xFF242830),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "Hora de última telemetría",
                            tint = Color(0xFFA6AEBC),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = lastTelemetryTimestamp,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE5E7EB),
                            modifier = Modifier.testTag("last_telemetry_timestamp")
                        )
                    }
                }
            }
        }
    }
}

/**
 * Barra de estado de conexión moderna con pill badge animado y pulso en vivo para los 4 estados:
 * `CONECTADO`, `RECONECTANDO`, `DESCONECTADO` y `SIN DATOS RECIENTES`.
 */
@Composable
fun ConnectionStatusBanner(
    connectionState: ConnectionState,
    connectionHealth: UiConnectionHealth,
    secondsSinceLastTelemetry: Long,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()

    val infiniteTransition = rememberInfiniteTransition(label = "conn_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "conn_dot_alpha"
    )

    val detailText = when (connectionHealth) {
        UiConnectionHealth.CONNECTED -> {
            val endpoint = (connectionState as? ConnectionState.Connected)?.endpointName ?: "Nodo OT"
            "$endpoint • Telemetría activa (${secondsSinceLastTelemetry}s)"
        }
        UiConnectionHealth.RECONNECTING -> {
            when (connectionState) {
                is ConnectionState.Reconnecting ->
                    "Intento #${connectionState.attempt} • Backoff ${connectionState.nextRetryMs / 1000}s (máx 30s)"
                is ConnectionState.Connecting ->
                    "Conectando socket hacia ${connectionState.targetName}..."
                else -> "Restableciendo enlace en segundo plano..."
            }
        }
        UiConnectionHealth.NO_RECENT_DATA -> {
            if (secondsSinceLastTelemetry > 0L) {
                "Hace ${secondsSinceLastTelemetry}s sin telemetría válida"
            } else {
                "Enlace abierto • Esperando primera trama JSON"
            }
        }
        UiConnectionHealth.DISCONNECTED -> {
            "Sin enlace • Eventos respaldados en Room SQLite"
        }
    }

    val (containerBg, accentColor, icon) = when (connectionHealth) {
        UiConnectionHealth.CONNECTED -> Triple(
            if (isDark) IoTFreeGreenDarkBg else IoTFreeGreenBg,
            if (isDark) IoTFreeGreenLight else IoTFreeGreen,
            Icons.Default.BluetoothConnected
        )
        UiConnectionHealth.RECONNECTING -> Triple(
            if (isDark) IoTManualAmberDarkBg else IoTManualAmberBg,
            if (isDark) IoTManualAmberLight else IoTManualAmber,
            Icons.Default.Sync
        )
        UiConnectionHealth.NO_RECENT_DATA -> Triple(
            if (isDark) IoTStaleOrangeDarkBg else IoTStaleOrangeBg,
            if (isDark) IoTStaleOrangeLight else IoTStaleOrange,
            Icons.Default.HourglassEmpty
        )
        UiConnectionHealth.DISCONNECTED -> Triple(
            if (isDark) IoTOccupiedRedDarkBg else IoTOccupiedRedBg,
            if (isDark) IoTOccupiedRedLight else IoTOccupiedRed,
            Icons.Default.ErrorOutline
        )
    }

    val shouldPulse = connectionHealth == UiConnectionHealth.CONNECTED ||
        connectionHealth == UiConnectionHealth.RECONNECTING

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("connection_status_banner"),
        color = containerBg,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Pill badge moderno de estado
            Surface(
                color = accentColor,
                shape = RoundedCornerShape(999.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .alpha(if (shouldPulse) pulseAlpha else 1f)
                            .clip(CircleShape)
                            .background(if (isDark) InacapCharcoal else Color.White)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = connectionHealth.displayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDark) InacapCharcoal else Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("connection_health_label")
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = detailText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = icon,
                contentDescription = connectionHealth.displayLabel,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Tira compacta de confirmaciones `ACK` y errores `ERR` con hora local legible y soporte Claro/Oscuro.
 */
@Composable
fun AckErrStatusStrip(
    lastAckSummary: String?,
    lastAckTimestamp: String?,
    lastErrSummary: String?,
    lastErrTimestamp: String?,
    modifier: Modifier = Modifier
) {
    if (lastAckSummary == null && lastErrSummary == null) return
    val isDark = isSystemInDarkTheme()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (lastAckSummary != null) {
            val ackBg = if (isDark) IoTFreeGreenDarkBg else IoTFreeGreenBg
            val ackAccent = if (isDark) IoTFreeGreenLight else IoTFreeGreen
            Surface(
                color = ackBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ackAccent.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("last_ack_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Último ACK",
                        tint = ackAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lastAckSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (lastAckTimestamp != null) {
                            Text(
                                text = "Hora local: $lastAckTimestamp",
                                style = MaterialTheme.typography.labelSmall,
                                color = ackAccent
                            )
                        }
                    }
                }
            }
        }

        if (lastErrSummary != null) {
            val errBg = if (isDark) IoTOccupiedRedDarkBg else IoTOccupiedRedBg
            val errAccent = if (isDark) IoTOccupiedRedLight else IoTOccupiedRed
            Surface(
                color = errBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, errAccent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("last_err_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ReportProblem,
                        contentDescription = "Último ERR",
                        tint = errAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lastErrSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (lastErrTimestamp != null) {
                            Text(
                                text = "Hora local: $lastErrTimestamp",
                                style = MaterialTheme.typography.labelSmall,
                                color = errAccent
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Gemelo Digital Animado (Canvas):
 * - Transiciones suaves con `animateFloatAsState` para ángulo del servo (0°–90°) y posición del vehículo.
 * - Cuadrícula técnica de fondo, indicador de umbral de 10 cm, haz ultrasónico animado y LED de estado.
 */
@Composable
fun AnimatedSmartBarrierCanvas(
    distanceCm: Int,
    barrierAngle: Int,
    parkingStatus: String,
    operationMode: String,
    modifier: Modifier = Modifier
) {
    val animatedAngle by animateFloatAsState(
        targetValue = barrierAngle.toFloat().coerceIn(0f, 90f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "servo_angle_anim"
    )

    val animatedDistance by animateFloatAsState(
        targetValue = distanceCm.coerceIn(0, 100).toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "vehicle_distance_anim"
    )

    val radarTransition = rememberInfiniteTransition(label = "ultrasonic_radar")
    val radarPhase by radarTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ultrasonic_wave_phase"
    )

    val isOccupied = parkingStatus.equals("OCUPADO", ignoreCase = true)
    val statusColor = if (isOccupied) IoTOccupiedRedLight else IoTFreeGreenLight
    val modeColor = if (operationMode.equals("MANUAL", ignoreCase = true)) IoTManualAmberLight else IoTFreeGreenLight

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("smart_barrier_visualizer"),
        shape = RoundedCornerShape(16.dp),
        color = TwinCanvasTop,
        border = BorderStroke(1.dp, Color(0xFF2B313C)),
        tonalElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GEMELO DIGITAL • SERVO PIN 15",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE5E7EB),
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        color = statusColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "${distanceCm} cm",
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = modeColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = operationMode,
                            style = MaterialTheme.typography.labelSmall,
                            color = modeColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(TwinCanvasTop, TwinCanvasBottom)
                        )
                    )
            ) {
                val w = size.width
                val h = size.height
                val groundY = h - 22.dp.toPx()

                // 1. Cuadrícula técnica sutil de telemetría
                val gridStep = 24.dp.toPx()
                var gx = gridStep
                while (gx < w) {
                    drawLine(
                        color = TwinGridLine.copy(alpha = 0.45f),
                        start = Offset(gx, 0f),
                        end = Offset(gx, groundY),
                        strokeWidth = 1f
                    )
                    gx += gridStep
                }
                var gy = gridStep
                while (gy < groundY) {
                    drawLine(
                        color = TwinGridLine.copy(alpha = 0.45f),
                        start = Offset(0f, gy),
                        end = Offset(w, gy),
                        strokeWidth = 1f
                    )
                    gy += gridStep
                }

                // 2. Calzada / línea de suelo con marcas de regla
                drawLine(
                    color = Color(0xFF4B5563),
                    start = Offset(10.dp.toPx(), groundY),
                    end = Offset(w - 10.dp.toPx(), groundY),
                    strokeWidth = 2.5.dp.toPx()
                )
                drawLine(
                    color = Color(0xFF9CA3AF).copy(alpha = 0.35f),
                    start = Offset(16.dp.toPx(), groundY + 7.dp.toPx()),
                    end = Offset(w - 16.dp.toPx(), groundY + 7.dp.toPx()),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                )

                // 3. Sensor Ultrasónico HC-SR04 (derecha)
                val sensorX = w - 26.dp.toPx()
                val sensorY = groundY - 34.dp.toPx()

                // Geometría de recorrido del vehículo y marcador visual del umbral de 10 cm
                val pillarX = 34.dp.toPx()
                val pillarWidth = 30.dp.toPx()
                val maxTravel = (sensorX - pillarX - pillarWidth - 76.dp.toPx()).coerceAtLeast(36f)
                val thresholdX = sensorX - 24.dp.toPx() - (0.10f * maxTravel)

                // Zona sombreada de detección (< 10 cm)
                drawRect(
                    color = IoTOccupiedRed.copy(alpha = if (isOccupied) 0.16f else 0.07f),
                    topLeft = Offset(thresholdX, 12.dp.toPx()),
                    size = Size((sensorX - 10.dp.toPx() - thresholdX).coerceAtLeast(4f), groundY - 12.dp.toPx())
                )
                drawLine(
                    color = IoTOccupiedRedLight.copy(alpha = 0.65f),
                    start = Offset(thresholdX, 14.dp.toPx()),
                    end = Offset(thresholdX, groundY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                )

                // 4. Pedestal de la barrera (izquierda) + LED superior de estado
                val pillarHeight = 70.dp.toPx()
                val pillarTopY = groundY - pillarHeight

                drawRoundRect(
                    color = Color(0xFF4B5563),
                    topLeft = Offset(pillarX - 6.dp.toPx(), groundY - 9.dp.toPx()),
                    size = Size(pillarWidth + 12.dp.toPx(), 9.dp.toPx()),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(InacapRed, Color(0xFFA3040E))
                    ),
                    topLeft = Offset(pillarX, pillarTopY),
                    size = Size(pillarWidth, pillarHeight - 7.dp.toPx()),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                // LED indicador de estado en la cima del pedestal
                drawCircle(
                    color = statusColor.copy(alpha = 0.3f),
                    radius = 9.dp.toPx(),
                    center = Offset(pillarX + pillarWidth / 2f, pillarTopY - 2.dp.toPx())
                )
                drawCircle(
                    color = statusColor,
                    radius = 4.dp.toPx(),
                    center = Offset(pillarX + pillarWidth / 2f, pillarTopY - 2.dp.toPx())
                )

                // 5. Brazo articulado del Servomotor (Pin 15)
                val pivotCenter = Offset(pillarX + pillarWidth / 2f, pillarTopY + 19.dp.toPx())
                val armLength = (w * 0.48f).coerceAtMost(192.dp.toPx())
                val armThickness = 11.dp.toPx()

                rotate(degrees = -animatedAngle, pivot = pivotCenter) {
                    drawRoundRect(
                        color = Color(0xFFF9FAFB),
                        topLeft = Offset(pivotCenter.x, pivotCenter.y - armThickness / 2f),
                        size = Size(armLength, armThickness),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    val stripeWidth = armLength / 7f
                    for (i in 0..2) {
                        val startX = pivotCenter.x + (i * 2 + 1) * stripeWidth
                        drawRect(
                            color = InacapRed,
                            topLeft = Offset(startX, pivotCenter.y - armThickness / 2f),
                            size = Size(stripeWidth, armThickness)
                        )
                    }
                    // Punta reflectante LED del brazo
                    drawCircle(
                        color = statusColor,
                        radius = 3.2.dp.toPx(),
                        center = Offset(pivotCenter.x + armLength - 4.dp.toPx(), pivotCenter.y)
                    )
                }

                // Articulación metálica central
                drawCircle(color = Color(0xFF0F1115), radius = 8.dp.toPx(), center = pivotCenter)
                drawCircle(color = Color(0xFFE5E7EB), radius = 3.5.dp.toPx(), center = pivotCenter)

                // 6. Carcasa del sensor ultrasónico HC-SR04 y ondas pulsantes
                drawRoundRect(
                    color = TwinSensorBlue,
                    topLeft = Offset(sensorX - 9.dp.toPx(), sensorY - 18.dp.toPx()),
                    size = Size(16.dp.toPx(), 36.dp.toPx()),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Transductores T/R del HC-SR04
                drawCircle(
                    color = Color(0xFFE0F2FE),
                    radius = 3.5.dp.toPx(),
                    center = Offset(sensorX - 1.dp.toPx(), sensorY - 8.dp.toPx())
                )
                drawCircle(
                    color = Color(0xFFE0F2FE),
                    radius = 3.5.dp.toPx(),
                    center = Offset(sensorX - 1.dp.toPx(), sensorY + 8.dp.toPx())
                )

                val waveColor = if (isOccupied) IoTOccupiedRedLight else IoTFreeGreenLight
                for (waveIdx in 0..2) {
                    val phase = (radarPhase + waveIdx * 0.33f) % 1f
                    val arcRadius = (12f + phase * 44f).dp.toPx()
                    val arcAlpha = (1f - phase) * 0.85f
                    drawArc(
                        color = waveColor.copy(alpha = arcAlpha),
                        startAngle = 140f,
                        sweepAngle = 80f,
                        useCenter = false,
                        topLeft = Offset(sensorX - arcRadius - 8.dp.toPx(), sensorY - arcRadius),
                        size = Size(arcRadius * 2, arcRadius * 2),
                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // 7. Vehículo con posición suavemente interpolada + haz de medición
                val normalizedDist = (animatedDistance / 100f).coerceIn(0f, 1f)
                val carRightX = sensorX - 24.dp.toPx() - (normalizedDist * maxTravel)
                val carWidth = 54.dp.toPx()
                val carHeight = 22.dp.toPx()

                if (distanceCm > 0) {
                    // Línea guía de distancia medida (sensor <-> parachoques)
                    drawLine(
                        color = waveColor.copy(alpha = 0.7f),
                        start = Offset(carRightX + 3.dp.toPx(), sensorY),
                        end = Offset(sensorX - 11.dp.toPx(), sensorY),
                        strokeWidth = 1.6.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
                    )

                    val carColor = if (isOccupied) IoTOccupiedRedLight else TwinVehicleIdle
                    // Cabina superior del vehículo
                    drawRoundRect(
                        color = carColor.copy(alpha = 0.85f),
                        topLeft = Offset(carRightX - carWidth + 10.dp.toPx(), groundY - carHeight - 13.dp.toPx()),
                        size = Size(carWidth - 20.dp.toPx(), 13.dp.toPx()),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    // Carrocería principal
                    drawRoundRect(
                        color = carColor,
                        topLeft = Offset(carRightX - carWidth, groundY - carHeight - 4.dp.toPx()),
                        size = Size(carWidth, carHeight),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    // Faro delantero
                    drawCircle(
                        color = Color(0xFFFEF08A),
                        radius = 2.6.dp.toPx(),
                        center = Offset(carRightX - 3.dp.toPx(), groundY - 14.dp.toPx())
                    )
                    // Ruedas
                    drawCircle(
                        color = Color(0xFF111827),
                        radius = 6.dp.toPx(),
                        center = Offset(carRightX - carWidth + 12.dp.toPx(), groundY - 4.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFFE5E7EB),
                        radius = 2.8.dp.toPx(),
                        center = Offset(carRightX - carWidth + 12.dp.toPx(), groundY - 4.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFF111827),
                        radius = 6.dp.toPx(),
                        center = Offset(carRightX - 12.dp.toPx(), groundY - 4.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFFE5E7EB),
                        radius = 2.8.dp.toPx(),
                        center = Offset(carRightX - 12.dp.toPx(), groundY - 4.dp.toPx())
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Barra de distancia rápida + leyenda de umbral
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HC-SR04 (Trig 5 / Echo 18) • Ángulo ${barrierAngle}°",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF9CA3AF)
                )
                Text(
                    text = if (isOccupied) "Zona <10 cm • CERRADA" else "Zona ≥10 cm • ABIERTA",
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Display LCD 16x2 I2C (0x27) realista con bisel metálico, matriz de 16 celdas y brillo fósforo verde.
 */
@Composable
fun VirtualI2cLcdDisplay(
    line1: String,
    line2: String,
    crcStatus: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("virtual_lcd_display"),
        shape = RoundedCornerShape(16.dp),
        color = LcdBezelDark,
        border = BorderStroke(1.5.dp, LcdBezelRim),
        tonalElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(LcdCharBright)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "LCD 1602 I2C (0x27) • SDA 21 / SCL 22",
                        style = MaterialTheme.typography.labelSmall,
                        color = LcdBacklightGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    color = Color(0xFF1D2329),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "CRC $crcStatus",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFA6AEBC),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Marco hundido del panel LCD retroiluminado con matriz fantasma 16x2
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(LcdMatrixBg, LcdMatrixDeep)
                        )
                    )
                    .border(2.dp, LcdBacklightGreen.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    LcdCharacterRow(
                        text = line1.padEnd(16, ' ').take(16),
                        testTag = "lcd_line_1"
                    )
                    LcdCharacterRow(
                        text = line2.padEnd(16, ' ').take(16),
                        testTag = "lcd_line_2"
                    )
                }
            }
        }
    }
}

@Composable
private fun LcdCharacterRow(
    text: String,
    testTag: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(LcdCellGhost.copy(alpha = 0.55f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            letterSpacing = 1.6.sp,
            color = LcdCharBright,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.testTag(testTag)
        )
    }
}
