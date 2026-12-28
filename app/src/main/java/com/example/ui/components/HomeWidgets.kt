package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SystemTelemetryProvider
import com.example.model.SystemTelemetry
import com.example.ui.theme.AmberTint
import com.example.ui.theme.AzureBlue
import com.example.ui.theme.CoralTint
import com.example.ui.theme.EmeraldTint
import com.example.ui.theme.IndigoTint
import com.example.ui.theme.LocalGlassPalette
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ClockDateWidget(
    timeMillis: Long,
    useAnalog: Boolean,
    onToggleClockStyle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val date = remember(timeMillis / 60_000L) { Date(timeMillis) }
    val timeText = remember(date) {
        SimpleDateFormat("HH:mm", Locale.FRANCE).format(date)
    }
    val dayOfWeek = remember(date) {
        SimpleDateFormat("EEEE", Locale.FRANCE).format(date).replaceFirstChar { it.uppercase() }
    }
    val dateLine = remember(date) {
        SimpleDateFormat("d MMMM", Locale.FRANCE).format(date)
    }

    Box(
        modifier = modifier
            .glassCard(RoundedCornerShape(26.dp))
            .clickable(onClick = onToggleClockStyle)
            .padding(18.dp)
            .testTag("widget_clock"),
    ) {
        if (useAnalog) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AnalogClockFace(timeMillis = timeMillis, size = 82.dp)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = dayOfWeek,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.accent,
                    )
                    Text(
                        text = dateLine,
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.onGlass,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.onGlassMuted,
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "$dayOfWeek $dateLine".uppercase(Locale.FRANCE),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                    color = palette.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.displayLarge,
                    color = palette.onGlass,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun AnalogClockFace(
    timeMillis: Long,
    size: Dp,
) {
    val palette = LocalGlassPalette.current
    val cal = remember(timeMillis / 1_000L) {
        Calendar.getInstance().apply { this.timeInMillis = timeMillis }
    }
    val hour = cal.get(Calendar.HOUR)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)

    Canvas(modifier = Modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val radius = this.size.minDimension / 2f - 2.dp.toPx()

        drawCircle(
            color = palette.chipFill,
            radius = radius,
            center = center,
        )
        drawCircle(
            color = palette.border,
            radius = radius,
            center = center,
            style = Stroke(width = 1.5.dp.toPx()),
        )

        // Hour ticks
        for (i in 0 until 12) {
            val angle = (i * 30.0 - 90.0) * PI / 180.0
            val outer = Offset(
                x = center.x + (radius * 0.88f) * cos(angle).toFloat(),
                y = center.y + (radius * 0.88f) * sin(angle).toFloat(),
            )
            val innerLen = if (i % 3 == 0) 0.72f else 0.78f
            val inner = Offset(
                x = center.x + (radius * innerLen) * cos(angle).toFloat(),
                y = center.y + (radius * innerLen) * sin(angle).toFloat(),
            )
            drawLine(
                color = if (i % 3 == 0) palette.onGlass else palette.onGlassMuted.copy(alpha = 0.6f),
                start = inner,
                end = outer,
                strokeWidth = if (i % 3 == 0) 2.2.dp.toPx() else 1.2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }

        // Hour hand
        val hourAngle = (((hour + minute / 60f) * 30f) - 90f) * PI / 180.0
        drawLine(
            color = palette.onGlass,
            start = center,
            end = Offset(
                center.x + radius * 0.46f * cos(hourAngle).toFloat(),
                center.y + radius * 0.46f * sin(hourAngle).toFloat(),
            ),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // Minute hand
        val minAngle = ((minute * 6f) - 90f) * PI / 180.0
        drawLine(
            color = palette.onGlass,
            start = center,
            end = Offset(
                center.x + radius * 0.68f * cos(minAngle).toFloat(),
                center.y + radius * 0.68f * sin(minAngle).toFloat(),
            ),
            strokeWidth = 2.4.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // Second hand
        val secAngle = ((second * 6f) - 90f) * PI / 180.0
        drawLine(
            color = AmberTint,
            start = center,
            end = Offset(
                center.x + radius * 0.75f * cos(secAngle).toFloat(),
                center.y + radius * 0.75f * sin(secAngle).toFloat(),
            ),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round,
        )

        drawCircle(color = AmberTint, radius = 3.dp.toPx(), center = center)
    }
}

@Composable
fun BatteryMemoryWidget(
    telemetry: SystemTelemetry,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val batteryColor = when {
        telemetry.isCharging -> EmeraldTint
        telemetry.batteryPercent <= 20 -> CoralTint
        telemetry.batteryPercent <= 45 -> AmberTint
        else -> EmeraldTint
    }

    Row(
        modifier = modifier
            .glassCard(RoundedCornerShape(26.dp))
            .clickable(onClick = onOpenSettings)
            .padding(16.dp)
            .testTag("widget_battery_memory"),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GaugeTile(
            fraction = telemetry.batteryPercent / 100f,
            accent = batteryColor,
            valueLabel = "${telemetry.batteryPercent}%",
            caption = stringResource(
                if (telemetry.isCharging) R.string.widget_battery_charging else R.string.widget_battery
            ),
            icon = {
                Icon(
                    imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    contentDescription = null,
                    tint = batteryColor,
                    modifier = Modifier.size(16.dp),
                )
            },
            modifier = Modifier.weight(1f),
        )

        GaugeTile(
            fraction = telemetry.ramFraction,
            accent = AzureBlue,
            valueLabel = "${(telemetry.ramFraction * 100).toInt()}%",
            caption = stringResource(R.string.widget_memory),
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Memory,
                    contentDescription = null,
                    tint = AzureBlue,
                    modifier = Modifier.size(16.dp),
                )
            },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun GaugeTile(
    fraction: Float,
    accent: Color,
    valueLabel: String,
    caption: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(modifier = Modifier.size(56.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 5.5.dp.toPx()
                val inset = stroke / 2f
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(
                    color = palette.chipFill,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = (fraction.coerceIn(0f, 1f) * 360f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
            icon()
        }
        Text(
            text = valueLabel,
            style = MaterialTheme.typography.titleMedium,
            color = palette.onGlass,
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.labelSmall,
            color = palette.onGlassMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun StorageBarWidget(
    telemetry: SystemTelemetry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val freeText = remember(telemetry.storageFreeBytes) {
        SystemTelemetryProvider.formatBytesFr(telemetry.storageFreeBytes)
    }

    Column(
        modifier = modifier
            .glassCard(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag("widget_storage"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Storage,
                    contentDescription = null,
                    tint = IndigoTint,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.widget_storage),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.onGlass,
                )
            }
            Text(
                text = stringResource(R.string.widget_storage_free, freeText),
                style = MaterialTheme.typography.labelMedium,
                color = palette.onGlassMuted,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(palette.chipFill),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(telemetry.storageUsedFraction.coerceIn(0.05f, 1f))
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(IndigoTint),
            )
        }
    }
}

@Composable
fun CalendarMonthWidget(
    timeMillis: Long,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val cal = remember(timeMillis / 60_000L) {
        Calendar.getInstance(Locale.FRANCE).apply { this.timeInMillis = timeMillis }
    }
    val monthTitle = remember(cal.get(Calendar.MONTH), cal.get(Calendar.YEAR)) {
        SimpleDateFormat("MMMM yyyy", Locale.FRANCE)
            .format(cal.time)
            .replaceFirstChar { it.uppercase() }
    }
    val today = cal.get(Calendar.DAY_OF_MONTH)
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOffset = remember(cal.get(Calendar.MONTH), cal.get(Calendar.YEAR)) {
        val c = cal.clone() as Calendar
        c.set(Calendar.DAY_OF_MONTH, 1)
        // Monday-first offset for French locale
        val dow = c.get(Calendar.DAY_OF_WEEK)
        if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
    }
    val weekdays = listOf("L", "M", "M", "J", "V", "S", "D")

    Column(
        modifier = modifier
            .glassCard(RoundedCornerShape(26.dp))
            .padding(16.dp)
            .testTag("widget_calendar"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = null,
                tint = CoralTint,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = monthTitle,
                style = MaterialTheme.typography.titleSmall,
                color = palette.onGlass,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            weekdays.forEach { d ->
                Text(
                    text = d,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.onGlassMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        val totalCells = firstDayOffset + daysInMonth
        val rows = (totalCells + 6) / 7
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            for (r in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    for (c in 0 until 7) {
                        val dayNum = r * 7 + c - firstDayOffset + 1
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(22.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (dayNum in 1..daysInMonth) {
                                val isToday = dayNum == today
                                Box(
                                    modifier = Modifier
                                        .size(21.dp)
                                        .clip(CircleShape)
                                        .background(if (isToday) CoralTint else Color.Transparent),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = dayNum.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                        color = if (isToday) Color.White else palette.onGlass,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickNotesWidget(
    note: String,
    onNoteChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    Column(
        modifier = modifier
            .glassCard(RoundedCornerShape(26.dp))
            .padding(16.dp)
            .testTag("widget_quick_notes"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.EditNote,
                contentDescription = null,
                tint = AmberTint,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(R.string.widget_notes),
                style = MaterialTheme.typography.titleSmall,
                color = palette.onGlass,
            )
        }
        BasicTextField(
            value = note,
            onValueChange = onNoteChange,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.onGlass),
            cursorBrush = SolidColor(palette.accent),
            maxLines = 4,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .testTag("quick_notes_input"),
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.fillMaxSize()) {
                    if (note.isEmpty()) {
                        Text(
                            text = stringResource(R.string.widget_notes_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.onGlassMuted.copy(alpha = 0.72f),
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}
