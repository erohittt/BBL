package com.example.ui.components

import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PaymentEntity
import com.example.data.StudentEntity
import com.example.ui.theme.BrandBlack
import com.example.ui.theme.BrandCanvas
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandGoldDark
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.BrandLine
import com.example.ui.theme.BrandMuted
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenSoft
import com.example.ui.theme.StatusRed
import kotlinx.coroutines.delay

/**
 * Animated radial ring chart displaying live seat occupancy vs capacity.
 */
@Composable
fun OccupancyAndCollectionCard(
    occupiedSeats: Int,
    totalSeats: Int,
    collectedRevenue: Int,
    expectedRevenue: Int,
    pendingPayments: Int,
    onOpenSeatMap: () -> Unit,
    onOpenFees: () -> Unit
) {
    val safeTotal = totalSeats.coerceAtLeast(1)
    val seatFraction = (occupiedSeats.toFloat() / safeTotal).coerceIn(0f, 1f)
    val animatedSeatSweep by animateFloatAsState(
        targetValue = seatFraction * 360f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "seat_ring_sweep"
    )
    val occupancyPct = ((seatFraction) * 100).toInt()

    val safeExpected = expectedRevenue.coerceAtLeast(1)
    val collectFraction = if (expectedRevenue > 0) {
        (collectedRevenue.toFloat() / safeExpected).coerceIn(0f, 1f)
    } else 0f
    val animatedCollectProgress by animateFloatAsState(
        targetValue = collectFraction,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "collect_bar"
    )
    val collectPct = (collectFraction * 100).toInt()

    SbblCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .bounceClickScale(0.94f)
                    .clip(CircleShape)
                    .clickable { onOpenSeatMap() },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(82.dp)) {
                    val stroke = 9.dp.toPx()
                    drawCircle(
                        color = StatusGreenSoft,
                        style = Stroke(width = stroke)
                    )
                    if (animatedSeatSweep > 0f) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(BrandGoldDark, BrandGold, Color(0xFFE0B83E), BrandGoldDark)
                            ),
                            startAngle = -90f,
                            sweepAngle = animatedSeatSweep,
                            useCenter = false,
                            topLeft = Offset(stroke / 2f, stroke / 2f),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$occupancyPct%",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = BrandBlack
                    )
                    Text(
                        text = "Full",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandMuted,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Seat Occupancy",
                        style = MaterialTheme.typography.titleSmall,
                        color = BrandBlack
                    )
                    Text(
                        "$occupiedSeats/$totalSeats",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = BrandGoldDark
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${(totalSeats - occupiedSeats).coerceAtLeast(0)} seats ready to assign",
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusGreen
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenFees() },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Fee Collection",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = BrandBlack
                    )
                    Text(
                        "$collectPct%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = StatusGreen
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(BrandCanvas)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedCollectProgress)
                            .height(8.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(
                                Brush.horizontalGradient(listOf(StatusGreen, Color(0xFF2DC777)))
                            )
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (pendingPayments > 0) {
                        "₹$collectedRevenue collected · $pendingPayments pending approval"
                    } else {
                        "₹$collectedRevenue of ₹$expectedRevenue expected"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (pendingPayments > 0) BrandGoldDark else BrandMuted
                )
            }
        }
    }
}

/**
 * Interactive Pomodoro Focus Timer modal designed for library study sessions.
 */
@Composable
fun StudyFocusTimerDialog(onDismiss: () -> Unit) {
    val presets = remember {
        listOf(
            "25m Focus" to 25 * 60,
            "50m Deep" to 50 * 60,
            "5m Break" to 5 * 60
        )
    }
    var selectedSeconds by remember { mutableIntStateOf(25 * 60) }
    var remainingSeconds by remember { mutableIntStateOf(25 * 60) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning, remainingSeconds) {
        if (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
            if (remainingSeconds == 0) {
                isRunning = false
            }
        }
    }

    val progress = if (selectedSeconds > 0) {
        (remainingSeconds.toFloat() / selectedSeconds).coerceIn(0f, 1f)
    } else 0f
    val animatedSweep by animateFloatAsState(
        targetValue = progress * 360f,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "timer_sweep"
    )
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formatted = "%02d:%02d".format(mins, secs)

    AlertDialog(
        onDismissRequest = {
            isRunning = false
            onDismiss()
        },
        containerColor = Color.White,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Timer, contentDescription = null, tint = BrandGoldDark)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Study Focus Timer", style = MaterialTheme.typography.titleMedium)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    presets.forEach { (label, seconds) ->
                        val active = selectedSeconds == seconds
                        val bg by animateColorAsState(
                            targetValue = if (active) BrandBlack else BrandCanvas,
                            animationSpec = tween(220),
                            label = "timer_preset_bg"
                        )
                        val fg by animateColorAsState(
                            targetValue = if (active) BrandGold else BrandBlack,
                            animationSpec = tween(220),
                            label = "timer_preset_fg"
                        )
                        Surface(
                            color = bg,
                            shape = RoundedCornerShape(99.dp),
                            border = BorderStroke(1.dp, if (active) BrandBlack else BrandLine),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .bounceClickScale(0.94f)
                                .clip(RoundedCornerShape(99.dp))
                                .clickable {
                                    isRunning = false
                                    selectedSeconds = seconds
                                    remainingSeconds = seconds
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Text(
                                    text = label,
                                    color = fg,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Box(modifier = Modifier.size(164.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(156.dp)) {
                        val stroke = 10.dp.toPx()
                        drawCircle(
                            color = BrandGoldSoft,
                            style = Stroke(width = stroke)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(BrandGoldDark, BrandGold, Color(0xFFE9C752), BrandGoldDark)
                            ),
                            startAngle = -90f,
                            sweepAngle = animatedSweep,
                            useCenter = false,
                            topLeft = Offset(stroke / 2f, stroke / 2f),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatted,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            color = BrandBlack
                        )
                        Text(
                            text = when {
                                remainingSeconds == 0 -> "Session Complete!"
                                isRunning -> "Stay Focused"
                                else -> "Ready"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (remainingSeconds == 0) StatusGreen else BrandMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            isRunning = false
                            remainingSeconds = selectedSeconds
                        },
                        modifier = Modifier
                            .bounceClickScale(0.9f)
                            .clip(CircleShape)
                            .background(BrandCanvas)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset timer", tint = BrandBlack)
                    }
                    Button(
                        onClick = {
                            if (remainingSeconds == 0) remainingSeconds = selectedSeconds
                            isRunning = !isRunning
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRunning) BrandBlack else BrandGold,
                            contentColor = if (isRunning) Color.White else BrandBlack
                        ),
                        shape = RoundedCornerShape(99.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .width(136.dp)
                            .bounceClickScale(0.95f)
                            .testTag("focus_timer_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isRunning) "Pause" else "Start")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                isRunning = false
                onDismiss()
            }) {
                Text("Close", color = BrandBlack)
            }
        }
    )
}

/**
 * Digital Fee Payment Receipt dialog with native Android Share intent.
 */
@Composable
fun FeeReceiptDialog(
    payment: PaymentEntity,
    student: StudentEntity,
    libraryName: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val dateStr = formatDateShort(payment.reviewedAtMillis ?: payment.submittedAtMillis)
    val shareText = buildString {
        appendLine("PAYMENT RECEIPT - $libraryName")
        appendLine("--------------------------------")
        appendLine("Receipt ID: ${payment.id}")
        appendLine("Student: ${student.name} (${student.id})")
        appendLine("Seat: ${student.seat?.let { "Seat $it" } ?: "Not assigned"}")
        appendLine("Amount Paid: ₹${payment.amount}")
        appendLine("Reference / UTR: ${payment.reference}")
        appendLine("Status: ${payment.status}")
        appendLine("Date: $dateStr")
        append("Thank you for studying at $libraryName!")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(StatusGreenSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = "Approved payment",
                        tint = StatusGreen,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Fee Receipt", style = MaterialTheme.typography.titleMedium)
                Text(libraryName, style = MaterialTheme.typography.labelSmall, color = BrandMuted)
            }
        },
        text = {
            Surface(
                color = BrandCanvas,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BrandLine)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "₹${payment.amount}",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            color = StatusGreen
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BrandLine)
                    DetailRow("Receipt ID", payment.id, monospace = true)
                    DetailRow("Student", student.name)
                    DetailRow("Student ID", student.id, monospace = true)
                    DetailRow("Seat", student.seat?.let { "Seat $it" } ?: "Not assigned")
                    DetailRow("Ref / UTR", payment.reference, monospace = true)
                    DetailRow("Date", dateStr)
                    if (payment.note.isNotBlank()) {
                        DetailRow("Note", payment.note)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Fee Receipt - ${payment.id}")
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    runCatching { context.startActivity(Intent.createChooser(intent, "Share Receipt")) }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandGold, contentColor = BrandBlack)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Receipt")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = BrandBlack)
            }
        }
    )
}
