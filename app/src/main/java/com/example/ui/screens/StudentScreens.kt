package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LibraryDefaults
import com.example.data.StudentEntity
import com.example.location.LocationHelper
import com.example.ui.AppRoute
import com.example.ui.MentorChatMessage
import com.example.ui.SbblUiState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Timer
import com.example.data.PaymentEntity
import com.example.ui.components.FeeReceiptDialog
import com.example.ui.components.StudyFocusTimerDialog
import com.example.ui.components.zoneForSeat
import com.example.ui.theme.BrandGoldBorder
import com.example.ui.components.AiThinkingDots
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.DetailRow
import com.example.ui.components.LocationStatusBadge
import com.example.ui.components.SbblBackHeader
import com.example.ui.components.SbblCard
import com.example.ui.components.SbblDarkHeader
import com.example.ui.components.ShimmerGoldButton
import com.example.ui.components.SimpleMarkdownText
import com.example.ui.components.StatCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudentAvatar
import com.example.ui.components.bounceClickScale
import com.example.ui.components.formatDateShort
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.AiBannerBorder
import com.example.ui.theme.AiBannerEnd
import com.example.ui.theme.AiBannerMuted
import com.example.ui.theme.AiBannerStart
import com.example.ui.theme.AiBlue
import com.example.ui.theme.AiBlueBorder
import com.example.ui.theme.AiBlueSoft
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
import com.example.ui.theme.StatusRedSoft
import com.example.ui.theme.StatusRedText
import kotlinx.coroutines.launch

@Composable
private fun rememberLocationPermissionAction(
    onCheckLocation: () -> Unit
): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { onCheckLocation() }

    return {
        if (LocationHelper.hasLocationPermission(context)) {
            onCheckLocation()
        } else {
            launcher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }
}

@Composable
fun StudentHomeScreen(
    state: SbblUiState,
    onNavigate: (AppRoute) -> Unit,
    onRefreshLocation: () -> Unit,
    onQrCheckIn: (String) -> Unit
) {
    val student = state.currentStudent ?: return
    val requestLocation = rememberLocationPermissionAction(onRefreshLocation)
    var showQrDialog by remember { mutableStateOf(false) }
    var showTimerDialog by remember { mutableStateOf(false) }
    var showNoticesDialog by remember { mutableStateOf(false) }
    var qrCodeText by remember { mutableStateOf("") }
    val due = state.netDueForStudent(student)
    val pendingAmt = state.pendingPaidForStudent(student.id)
    val accent = if (student.isLocationActive) StatusGreen else StatusRed

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
    ) {
        SbblDarkHeader(
            title = "Hello, ${student.name.substringBefore(" ")}",
            subtitle = "${student.seat?.let { "Seat $it" } ?: "No seat assigned"} · ${student.id}"
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .offset(y = (-28).dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnimatedEntrance(delayMillis = 40) {
                val animatedAccent by animateColorAsState(
                    targetValue = accent,
                    animationSpec = tween(350),
                    label = "seat_accent"
                )
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, BrandLine),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .fillMaxHeight()
                                .background(animatedAccent)
                        )
                        Column(modifier = Modifier.padding(16.dp).weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StudentAvatar(student = student, size = 56.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onNavigate(AppRoute.STUDENT_SEAT_MAP) }
                                        .padding(vertical = 2.dp, horizontal = 4.dp)
                                        .testTag("student_seat_card_tap")
                                ) {
                                    Text("YOUR SEAT", style = MaterialTheme.typography.labelSmall, color = BrandMuted)
                                    Text(
                                        text = student.seat?.toString() ?: "—",
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 28.sp,
                                        color = BrandBlack
                                    )
                                    Text(
                                        text = student.seat?.let { zoneForSeat(it).label + " · Tap to change" } ?: "Tap to pick seat",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandGoldDark,
                                        maxLines = 1
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    LocationStatusBadge(isActive = student.isLocationActive)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (state.isLocationChecking) "Checking..." else formatTimeShort(student.lastLocationAtMillis),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandMuted
                                    )
                                }
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = BrandLine)
                            Text(
                                text = "Library: ${LibraryDefaults.DEFAULT_ADDRESS}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandMuted
                            )
                            val summary = when {
                                student.locationError.isNotBlank() -> student.locationError
                                student.lastDistanceMeters != null -> {
                                    val within = student.lastDistanceMeters <= LibraryDefaults.ALLOWED_DISTANCE_METERS
                                    "${student.lastDistanceMeters}m from library · ${if (within) "Inside range" else "Outside ${LibraryDefaults.ALLOWED_DISTANCE_METERS}m range"}"
                                }
                                else -> "Tap Refresh to verify your presence inside the library."
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            if (student.locationError.isNotBlank()) {
                                Surface(color = StatusRedSoft, shape = RoundedCornerShape(10.dp)) {
                                    Text(
                                        summary,
                                        color = StatusRedText,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            } else {
                                Text(summary, style = MaterialTheme.typography.bodySmall, color = BrandBlack)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = requestLocation,
                                    enabled = !state.isLocationChecking,
                                    border = BorderStroke(1.dp, BrandLine),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .bounceClickScale(0.97f)
                                        .testTag("student_refresh_location_button")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = BrandBlack)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (state.isLocationChecking) "Checking..." else "Refresh GPS",
                                        color = BrandBlack,
                                        maxLines = 1
                                    )
                                }
                                Button(
                                    onClick = { onNavigate(AppRoute.STUDENT_SEAT_MAP) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BrandGoldSoft,
                                        contentColor = BrandBlack
                                    ),
                                    border = BorderStroke(1.dp, BrandGoldBorder),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .bounceClickScale(0.97f)
                                        .testTag("student_open_floor_plan_button")
                                ) {
                                    Icon(Icons.Rounded.GridView, contentDescription = null, modifier = Modifier.size(16.dp), tint = BrandGoldDark)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (student.seat != null) "Floor Plan" else "Pick Seat",
                                        color = BrandBlack,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnimatedEntrance(delayMillis = 120) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SbblCard(
                        onClick = { onNavigate(AppRoute.STUDENT_FEES) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("MONTHLY FEE", style = MaterialTheme.typography.labelSmall, color = BrandMuted)
                        Spacer(modifier = Modifier.height(4.dp))
                        when {
                            due <= 0 -> Text(
                                "Paid ✓",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                color = StatusGreen
                            )
                            pendingAmt > 0 -> {
                                Text(
                                    "₹$due",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 21.sp,
                                    color = BrandGoldDark
                                )
                                Text(
                                    "Verification pending",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandGoldDark
                                )
                            }
                            else -> Text(
                                "₹$due",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = StatusRed
                            )
                        }
                    }
                    SbblCard(
                        containerColor = BrandGold,
                        borderColor = BrandGold,
                        onClick = { showQrDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("student_scan_qr_card")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = BrandBlack, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Scan QR", style = MaterialTheme.typography.titleMedium, color = BrandBlack)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Check in or out", style = MaterialTheme.typography.labelSmall, color = Color(0xFF5F4D08))
                    }
                }
            }

            state.pinnedNotice?.let { notice ->
                AnimatedEntrance(delayMillis = 155) {
                    PinnedNoticeBanner(
                        notice = notice,
                        totalCount = state.notices.size,
                        onClick = { showNoticesDialog = true }
                    )
                }
            }

            AnimatedEntrance(delayMillis = 185) {
                SbblCard(
                    onClick = { showTimerDialog = true },
                    modifier = Modifier.testTag("student_focus_timer_card")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrandGoldSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = BrandGoldDark, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Study Focus Timer", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "25m Focus · 50m Deep · 5m Break Pomodoro",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandMuted
                            )
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = BrandGoldDark)
                    }
                }
            }

            AnimatedEntrance(delayMillis = 220) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, AiBannerBorder),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .bounceClickScale(0.97f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onNavigate(AppRoute.STUDENT_MENTOR) }
                        .testTag("student_ai_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.linearGradient(listOf(AiBannerStart, AiBannerEnd)))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrandGold, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Gemini AI Study Mentor", color = Color.White, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${student.exam.ifBlank { "Competitive Exams" }} · Ask doubts, attach question photo, or take a 5-Q quiz",
                                color = AiBannerMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = BrandGold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showTimerDialog) {
        StudyFocusTimerDialog(onDismiss = { showTimerDialog = false })
    }

    if (showNoticesDialog) {
        StudentNoticesDialog(
            notices = state.notices,
            onDismiss = { showNoticesDialog = false }
        )
    }

    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            containerColor = Color.White,
            title = { Text("Library Entrance Check-In") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Enter the entrance QR code displayed at ${state.config.libraryName} (example: SBBL-IN). We will also verify your GPS presence.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandMuted
                    )
                    OutlinedTextField(
                        value = qrCodeText,
                        onValueChange = { qrCodeText = it },
                        label = { Text("Entrance Code") },
                        placeholder = { Text("SBBL-IN") },
                        singleLine = true,
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showQrDialog = false
                        onQrCheckIn(qrCodeText)
                        qrCodeText = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGold, contentColor = BrandBlack)
                ) { Text("Verify & Check In") }
            },
            dismissButton = {
                TextButton(onClick = { showQrDialog = false }) { Text("Cancel", color = BrandBlack) }
            }
        )
    }
}

@Composable
fun StudentAttendanceScreen(
    state: SbblUiState,
    onRefreshLocation: () -> Unit
) {
    val student = state.currentStudent ?: return
    val requestLocation = rememberLocationPermissionAction(onRefreshLocation)

    val myLogs = remember(state.attendanceLogs, student.id) {
        state.attendanceLogs.filter { it.studentId == student.id }.take(12)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
    ) {
        SbblDarkHeader(title = "Attendance", subtitle = student.name)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = (-28).dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                AnimatedEntrance(delayMillis = 40) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCard(
                            value = if (student.isLocationActive) "Active" else "Inactive",
                            caption = "Location status",
                            valueColor = if (student.isLocationActive) StatusGreen else StatusRed,
                            accentColor = if (student.isLocationActive) StatusGreen else StatusRed,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            value = student.lastDistanceMeters?.let { "${it}m" } ?: "—",
                            caption = "Distance (limit ${LibraryDefaults.ALLOWED_DISTANCE_METERS}m)",
                            animatedNumber = student.lastDistanceMeters,
                            suffix = if (student.lastDistanceMeters != null) "m" else null,
                            accentColor = BrandGold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            item {
                AnimatedEntrance(delayMillis = 120) {
                    SbblCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = BrandGoldDark)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Live GPS Verification", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            LocationStatusBadge(isActive = student.isLocationActive)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Auto-refreshes every ${LibraryDefaults.LOCATION_REFRESH_MS / 1000}s · Last checked: ${formatTimeShort(student.lastLocationAtMillis)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandMuted
                        )
                        if (student.locationError.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(color = StatusRedSoft, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    student.locationError,
                                    color = StatusRedText,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        ShimmerGoldButton(
                            text = if (state.isLocationChecking) "Checking GPS..." else "Check Location Now",
                            enabled = !state.isLocationChecking,
                            onClick = requestLocation,
                            leadingIcon = {
                                Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        )
                    }
                }
            }

            if (myLogs.isNotEmpty()) {
                item {
                    Text(
                        "Recent Check-In History",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(myLogs, key = { it.id }) { log ->
                    val isOk = log.status == "Active"
                    Box(modifier = Modifier.animateItem()) {
                        SbblCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${log.source} Check-In",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        "${log.distanceMeters?.let { "${it}m from library" } ?: "Location unverified"} · ${formatDateShort(log.timestampMillis)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandMuted
                                    )
                                }
                                StatusBadge(
                                    label = if (isOk) "Inside" else "Outside",
                                    textColor = if (isOk) StatusGreen else StatusRed,
                                    backgroundColor = if (isOk) StatusGreenSoft else StatusRedSoft,
                                    showDot = true
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudentFeesScreen(
    state: SbblUiState,
    onPayClick: () -> Unit
) {
    val student = state.currentStudent ?: return
    val monthlyDue = student.amountDue(state.config.monthlyFee)
    val paid = state.approvedPaidForStudent(student.id)
    val pendingAmt = state.pendingPaidForStudent(student.id)
    val due = state.netDueForStudent(student)
    val myPayments = state.payments.filter { it.studentId == student.id }
    var receiptPayment by remember { mutableStateOf<PaymentEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
    ) {
        SbblDarkHeader(title = "Fees", subtitle = "₹${state.config.monthlyFee} Monthly Fee")
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = (-28).dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                AnimatedEntrance(delayMillis = 40) {
                    SbblCard {
                        Text("CURRENT MONTH", style = MaterialTheme.typography.labelSmall, color = BrandMuted)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (due <= 0) "Paid" else "₹$due",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                color = if (due <= 0) StatusGreen else BrandBlack,
                                modifier = Modifier.weight(1f)
                            )
                            when {
                                due <= 0 -> StatusBadge("Paid ✓", StatusGreen, StatusGreenSoft, showDot = true)
                                pendingAmt > 0 -> StatusBadge("Pending", BrandGoldDark, BrandGoldSoft, showDot = true)
                                else -> StatusBadge("Due", StatusRed, StatusRedSoft)
                            }
                        }
                        Text(
                            text = "Monthly ₹$monthlyDue · Paid ₹$paid${if (student.discount > 0) " (₹${student.discount} discount)" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandMuted
                        )
                        if (pendingAmt > 0 && due > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "₹$pendingAmt submitted and awaiting admin verification.",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandGoldDark
                            )
                        }
                        if (due > 0) {
                            Spacer(modifier = Modifier.height(14.dp))
                            ShimmerGoldButton(
                                text = "Pay ₹$due by UPI",
                                onClick = onPayClick,
                                testTag = "student_pay_upi_button"
                            )
                        }
                    }
                }
            }

            if (myPayments.isNotEmpty()) {
                item {
                    AnimatedEntrance(delayMillis = 120) {
                        Text(
                            "Payment History (tap Approved for Receipt)",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
                items(myPayments, key = { it.id }) { payment ->
                    val (bg, fg) = when (payment.status) {
                        "Approved" -> StatusGreenSoft to StatusGreen
                        "Rejected" -> StatusRedSoft to StatusRed
                        else -> BrandGoldSoft to BrandGoldDark
                    }
                    val isApproved = payment.status == "Approved"
                    Box(modifier = Modifier.animateItem()) {
                        SbblCard(
                            onClick = if (isApproved) ({ receiptPayment = payment }) else null
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("₹${payment.amount}", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "UTR: ${payment.reference}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = BrandMuted
                                    )
                                    Text(
                                        formatDateShort(payment.submittedAtMillis),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandMuted
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    StatusBadge(payment.status, fg, bg)
                                    if (isApproved) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = StatusGreen, modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("Receipt", style = MaterialTheme.typography.labelSmall, color = StatusGreen)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    receiptPayment?.let { payment ->
        FeeReceiptDialog(
            payment = payment,
            student = student,
            libraryName = state.config.libraryName,
            onDismiss = { receiptPayment = null }
        )
    }
}

@Composable
fun StudentPaymentScreen(
    state: SbblUiState,
    onSubmitPayment: (String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val student = state.currentStudent ?: return
    val due = state.netDueForStudent(student)
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var reference by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
            .imePadding()
    ) {
        SbblBackHeader(title = "Pay by UPI", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .offset(y = (-24).dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnimatedEntrance(delayMillis = 40) {
                SbblCard {
                    Text(state.config.libraryName, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = BrandCanvas,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BrandLine),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 20.dp, horizontal = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Rounded.QrCode2,
                                contentDescription = "UPI Payment QR",
                                tint = BrandBlack,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Tap Open UPI App below to pay ₹$due directly via PhonePe, GPay, or Paytm.",
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(color = BrandCanvas, shape = RoundedCornerShape(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                state.config.upiId,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { clipboard.setText(AnnotatedString(state.config.upiId)) },
                                modifier = Modifier.bounceClickScale(0.94f)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = BrandBlack)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy", color = BrandBlack)
                            }
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = BrandLine)
                    DetailRow("Amount", "₹$due", monospace = true)
                    Spacer(modifier = Modifier.height(12.dp))
                    ShimmerGoldButton(
                        text = "Open UPI App",
                        onClick = {
                            val upiUri = Uri.parse(
                                "upi://pay?pa=${Uri.encode(state.config.upiId)}&pn=${Uri.encode(state.config.libraryName)}&am=$due&cu=INR"
                            )
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, upiUri)) }
                        }
                    )
                }
            }

            AnimatedEntrance(delayMillis = 120) {
                SbblCard {
                    OutlinedTextField(
                        value = reference,
                        onValueChange = { reference = it },
                        label = { Text("Transaction Reference (UTR)") },
                        placeholder = { Text("Enter 12-digit UTR or txn ID") },
                        singleLine = true,
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note (optional)") },
                        singleLine = true,
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onSubmitPayment(reference, note) },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlack, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .bounceClickScale(0.97f)
                    ) {
                        Text("Submit for Verification")
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentMentorScreen(
    state: SbblUiState,
    onSendPrompt: (String) -> Unit,
    onSendPreset: (String) -> Unit,
    onAttachImage: (Bitmap?) -> Unit,
    onLoadBitmap: suspend (Uri) -> Bitmap?,
    onResetChat: () -> Unit
) {
    val student = state.currentStudent
    val examLabel = student?.exam?.ifBlank { "Competitive Exams" } ?: "Competitive Exams"
    var inputText by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = onLoadBitmap(uri)
                if (bmp != null) onAttachImage(bmp)
            }
        }
    }

    LaunchedEffect(state.mentorMessages.size, state.mentorStreamingText) {
        val target = state.mentorMessages.size + if (state.isMentorBusy) 1 else 0
        if (target > 0) {
            listState.animateScrollToItem(target)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
            .imePadding()
    ) {
        SbblDarkHeader(
            title = "AI Study Mentor",
            subtitle = student?.let { "${it.name.substringBefore(" ")} · $examLabel" } ?: examLabel,
            bottomPadding = 18.dp
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                AnimatedEntrance(delayMillis = 40) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, AiBannerBorder),
                            shadowElevation = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .background(Brush.linearGradient(listOf(AiBannerStart, AiBannerEnd)))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge("gemini-4-hydrogen", BrandGoldDark, BrandGoldSoft, showDot = true, pulseDot = true)
                                Spacer(modifier = Modifier.weight(1f))
                                if (state.mentorMessages.isNotEmpty()) {
                                    TextButton(
                                        onClick = onResetChat,
                                        modifier = Modifier.bounceClickScale(0.94f)
                                    ) {
                                        Text("New Chat", color = Color.White, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AiQuickChip("Today's Study Plan") { onSendPreset("plan") }
                            AiQuickChip("5-Q Practice Quiz") { onSendPreset("quiz") }
                            AiQuickChip("Revision Tips") { onSendPreset("tips") }
                        }
                    }
                }
            }

            if (state.mentorMessages.isEmpty() && !state.isMentorBusy) {
                item {
                    AnimatedEntrance(delayMillis = 120) {
                        SbblCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrandGoldDark, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Your AI Study Mentor", style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Ask any doubt, attach a textbook question photo, or tap a study button above.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            items(state.mentorMessages, key = { it.id }) { msg ->
                Box(modifier = Modifier.animateItem()) {
                    MentorBubble(msg)
                }
            }

            if (state.isMentorBusy) {
                item {
                    Box(modifier = Modifier.animateItem()) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = 4.dp,
                                bottomEnd = 16.dp
                            ),
                            border = BorderStroke(1.dp, BrandLine),
                            shadowElevation = 2.dp,
                            modifier = Modifier.widthIn(max = 310.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Gemini · ${state.mentorStreamingModel.ifBlank { "Thinking..." }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandMuted
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                if (state.mentorStreamingText.isBlank()) {
                                    AiThinkingDots(color = BrandGold)
                                } else {
                                    SimpleMarkdownText(state.mentorStreamingText)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Composer bar
        Surface(color = Color.White, shadowElevation = 6.dp, border = BorderStroke(1.dp, BrandLine)) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                state.pendingMentorImage?.let { bmp ->
                    Surface(
                        color = AiBlueSoft,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AiBlueBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Attached question photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Photo attached · ready to solve",
                                color = AiBlue,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onAttachImage(null) }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = AiBlue)
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            picker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .bounceClickScale(0.92f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, BrandLine, RoundedCornerShape(12.dp))
                            .testTag("mentor_attach_photo_button")
                    ) {
                        Icon(Icons.Rounded.PhotoCamera, contentDescription = "Attach question photo", tint = BrandBlack)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Ask a doubt...") },
                        maxLines = 3,
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mentor_input_field")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        enabled = !state.isMentorBusy,
                        onClick = {
                            val toSend = inputText
                            inputText = ""
                            onSendPrompt(toSend)
                        },
                        modifier = Modifier
                            .bounceClickScale(0.92f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (state.isMentorBusy) BrandLine else BrandGold)
                            .testTag("mentor_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = BrandBlack)
                    }
                }
            }
        }
    }
}

@Composable
private fun MentorBubble(msg: MentorChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = when {
                msg.isUser -> BrandBlack
                msg.isError -> StatusRedSoft
                else -> Color.White
            },
            shape = RoundedCornerShape(
                topStart = 14.dp,
                topEnd = 14.dp,
                bottomStart = if (msg.isUser) 14.dp else 4.dp,
                bottomEnd = if (msg.isUser) 4.dp else 14.dp
            ),
            border = if (msg.isUser) null else BorderStroke(1.dp, if (msg.isError) StatusRed.copy(alpha = 0.4f) else BrandLine),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                msg.imageBitmap?.let { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Question photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .widthIn(max = 180.dp)
                            .height(120.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                if (msg.isUser) {
                    Text(msg.text, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                } else {
                    Text(
                        "Gemini · ${msg.modelName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (msg.isError) StatusRedText else BrandMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SimpleMarkdownText(
                        markdown = msg.text,
                        color = if (msg.isError) StatusRedText else BrandBlack
                    )
                }
            }
        }
    }
}

@Composable
fun StudentProfileScreen(
    student: StudentEntity,
    email: String = "",
    onSignOut: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
    ) {
        SbblDarkHeader(
            title = student.name,
            subtitle = "${student.id}${student.seat?.let { " · Seat $it" } ?: ""}"
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .offset(y = (-28).dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnimatedEntrance(delayMillis = 40) {
                SbblCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StudentAvatar(student = student, size = 62.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(student.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                student.id,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = BrandMuted
                            )
                        }
                        LocationStatusBadge(isActive = student.isLocationActive)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = BrandLine)
                    if (email.isNotBlank()) {
                        DetailRow("Google Email", email)
                    }
                    DetailRow("Presence", if (student.isLocationActive) "Active (Inside Library)" else "Inactive (Outside / Unverified)")
                    DetailRow("Distance", student.lastDistanceMeters?.let { "${it}m away" } ?: "Not checked", monospace = true)
                    DetailRow("Phone", student.phone, monospace = true)
                    DetailRow("Seat", student.seat?.let { "Seat $it" } ?: "Not assigned")
                    DetailRow("Exam", student.exam.ifBlank { "Not added" })
                    DetailRow("Guardian", student.guardian.ifBlank { "Not added" })
                    DetailRow("Address", student.address.ifBlank { "Not added" })
                }
            }
            AnimatedEntrance(delayMillis = 120) {
                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(containerColor = StatusRed, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .bounceClickScale(0.97f)
                        .testTag("student_sign_out_button")
                ) {
                    Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out")
                }
            }
        }
    }
}
