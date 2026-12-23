package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.LibraryDefaults
import com.example.data.PaymentEntity
import com.example.ui.AppRoute
import com.example.ui.SbblUiState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.clip
import com.example.ui.components.AiThinkingDots
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.DetailRow
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SbblBackHeader
import com.example.ui.components.SbblCard
import com.example.ui.components.SbblDarkHeader
import com.example.ui.components.ShimmerGoldButton
import com.example.ui.components.SimpleMarkdownText
import com.example.ui.components.StatCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.bounceClickScale
import com.example.ui.components.formatDateShort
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
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenSoft
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedSoft
import com.example.ui.theme.StatusRedText

@Composable
fun AdminAttendanceScreen(
    state: SbblUiState,
    onOpenStudent: (String) -> Unit
) {
    val active = state.activeStudents

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
    ) {
        SbblDarkHeader(
            title = "Attendance Register",
            subtitle = "Live GPS · ${LibraryDefaults.ALLOWED_DISTANCE_METERS}m radius"
        )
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
                            value = state.presentNowCount.toString(),
                            caption = "Inside now",
                            valueColor = StatusGreen,
                            animatedNumber = state.presentNowCount,
                            accentColor = StatusGreen,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            value = state.presentTodayCount.toString(),
                            caption = "Present today",
                            animatedNumber = state.presentTodayCount,
                            accentColor = BrandGold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            item {
                AnimatedEntrance(delayMillis = 100) {
                    Text(
                        "Live Student Presence",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
            if (active.isEmpty()) {
                item {
                    AnimatedEntrance(delayMillis = 150) {
                        EmptyStateCard(
                            icon = Icons.Rounded.FactCheck,
                            title = "No active students yet",
                            message = "Students registered from the Students tab will appear here with live GPS status."
                        )
                    }
                }
            } else {
                items(active, key = { it.id }) { student ->
                    Box(modifier = Modifier.animateItem()) {
                        StudentListItemCard(
                            student = student,
                            monthlyFee = state.config.monthlyFee,
                            netDue = state.netDueForStudent(student),
                            pendingAmount = state.pendingPaidForStudent(student.id),
                            onClick = { onOpenStudent(student.id) }
                        )
                    }
                }
            }

            if (state.attendanceLogs.isNotEmpty()) {
                item {
                    Text(
                        "Recent Check-In Activity",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(state.attendanceLogs.take(15), key = { it.id }) { log ->
                    val isOk = log.status == "Active"
                    Box(modifier = Modifier.animateItem()) {
                        SbblCard(onClick = { onOpenStudent(log.studentId) }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(log.studentName, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${log.source} · ${log.distanceMeters?.let { "${it}m away" } ?: "GPS unverified"} · ${formatDateShort(log.timestampMillis)}",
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
fun AdminPaymentsScreen(
    state: SbblUiState,
    onOpenAiDesk: () -> Unit,
    onReviewPayment: (String, Boolean) -> Unit,
    onOpenStudent: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
    ) {
        SbblDarkHeader(title = "Fees", subtitle = "Monthly Fee ₹${state.config.monthlyFee}")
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
                            value = "₹${state.collectedRevenue}",
                            caption = "Collected",
                            valueColor = StatusGreen,
                            animatedNumber = state.collectedRevenue,
                            numberPrefix = "₹",
                            accentColor = StatusGreen,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            value = "₹${state.totalOutstandingDues}",
                            caption = "Outstanding",
                            valueColor = StatusRed,
                            animatedNumber = state.totalOutstandingDues,
                            numberPrefix = "₹",
                            accentColor = StatusRed,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            item {
                AnimatedEntrance(delayMillis = 100) {
                    Button(
                        onClick = onOpenAiDesk,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlack, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .bounceClickScale(0.97f)
                            .testTag("fees_draft_ai_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrandGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Draft Fee Reminders with Gemini AI")
                    }
                }
            }

            if (state.payments.isNotEmpty()) {
                item {
                    AnimatedEntrance(delayMillis = 140) {
                        Text(
                            "Submitted Payments (${state.pendingPaymentsCount} Pending)",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
                items(state.payments, key = { it.id }) { payment ->
                    Box(modifier = Modifier.animateItem()) {
                        PaymentReviewCard(
                            payment = payment,
                            onApprove = { onReviewPayment(payment.id, true) },
                            onReject = { onReviewPayment(payment.id, false) }
                        )
                    }
                }
            }

            item {
                AnimatedEntrance(delayMillis = 170) {
                    Text(
                        "Active Students Fee Status",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
            if (state.activeStudents.isEmpty()) {
                item {
                    AnimatedEntrance(delayMillis = 210) {
                        EmptyStateCard(
                            icon = Icons.Rounded.CurrencyRupee,
                            title = "No student dues yet",
                            message = "Add students to track monthly fees and approve their submitted UPI references."
                        )
                    }
                }
            } else {
                items(state.activeStudents, key = { it.id }) { student ->
                    Box(modifier = Modifier.animateItem()) {
                        StudentListItemCard(
                            student = student,
                            monthlyFee = state.config.monthlyFee,
                            netDue = state.netDueForStudent(student),
                            pendingAmount = state.pendingPaidForStudent(student.id),
                            onClick = { onOpenStudent(student.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentReviewCard(
    payment: PaymentEntity,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val (bg, fg) = when (payment.status) {
        "Approved" -> StatusGreenSoft to StatusGreen
        "Rejected" -> StatusRedSoft to StatusRed
        else -> BrandGoldSoft to BrandGoldDark
    }
    SbblCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(payment.studentName, style = MaterialTheme.typography.titleSmall)
                Text(
                    "${payment.studentId} · ₹${payment.amount}",
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandMuted
                )
                Text(
                    "UTR: ${payment.reference}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = BrandBlack
                )
                if (payment.note.isNotBlank()) {
                    Text(payment.note, style = MaterialTheme.typography.labelSmall, color = BrandMuted)
                }
                Text(
                    formatDateShort(payment.submittedAtMillis),
                    style = MaterialTheme.typography.labelSmall,
                    color = BrandMuted
                )
            }
            StatusBadge(payment.status, fg, bg)
        }
        if (payment.status == "Pending") {
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onApprove,
                    colors = ButtonDefaults.buttonColors(containerColor = StatusGreen, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .bounceClickScale(0.95f)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Approve")
                }
                OutlinedButton(
                    onClick = onReject,
                    border = BorderStroke(1.dp, StatusRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .bounceClickScale(0.95f)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = StatusRed, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reject", color = StatusRed)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminAiDeskScreen(
    state: SbblUiState,
    onRunDraft: (kind: String, customPrompt: String) -> Unit,
    onPublishNotice: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var customPrompt by rememberSaveable { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
            .imePadding()
    ) {
        SbblBackHeader(title = "Gemini AI Admin Desk", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .offset(y = (-24).dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnimatedEntrance(delayMillis = 40) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, AiBannerBorder),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .background(Brush.linearGradient(listOf(AiBannerStart, AiBannerEnd)))
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StatusBadge("gemini-4-hydrogen", BrandGoldDark, BrandGoldSoft)
                            Spacer(modifier = Modifier.weight(1f))
                            StatusBadge("Firebase AI Ready", StatusGreen, StatusGreenSoft, showDot = true, pulseDot = true)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Library Smart Operations", color = Color.White, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${state.activeStudents.size} active · ${state.occupiedSeatsCount}/${LibraryDefaults.TOTAL_SEATS} seats · ₹${state.totalOutstandingDues} dues",
                            color = AiBannerMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            AnimatedEntrance(delayMillis = 100) {
                SbblCard {
                    Text("1-Tap AI Drafts", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AiQuickChip("Fee Reminder (Hinglish)") { onRunDraft("reminder_hinglish", "") }
                        AiQuickChip("Fee Reminder (English)") { onRunDraft("reminder_english", "") }
                        AiQuickChip("Discipline Notice") { onRunDraft("notice", "") }
                        AiQuickChip("Occupancy Report") { onRunDraft("summary", "") }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = customPrompt,
                        onValueChange = { customPrompt = it },
                        label = { Text("Custom Admin Request") },
                        placeholder = { Text("Write a Diwali holiday timing notice...") },
                        minLines = 2,
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_ai_prompt_input")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    if (state.isAdminAiBusy && state.adminAiDraft.isBlank()) {
                        Surface(
                            color = AiBlueSoft,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AiBlueBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AiThinkingDots(color = AiBlue)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    "Gemini is drafting...",
                                    color = AiBlue,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    } else {
                        ShimmerGoldButton(
                            text = if (state.isAdminAiBusy) "Streaming Draft..." else "Generate Draft",
                            enabled = !state.isAdminAiBusy,
                            onClick = { onRunDraft("custom", customPrompt) },
                            testTag = "admin_ai_generate_button",
                            leadingIcon = {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = state.adminAiError != null,
                enter = fadeIn(tween(240)) + expandVertically(),
                exit = fadeOut(tween(180)) + shrinkVertically()
            ) {
                state.adminAiError?.let { errorMsg ->
                    SbblCard(containerColor = StatusRedSoft, borderColor = StatusRed.copy(alpha = 0.35f)) {
                        Text(errorMsg, color = StatusRedText, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            AnimatedVisibility(
                visible = state.adminAiDraft.isNotBlank(),
                enter = fadeIn(tween(300)) + expandVertically(),
                exit = fadeOut(tween(180)) + shrinkVertically()
            ) {
                SbblCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Generated Output", style = MaterialTheme.typography.titleSmall)
                            if (state.adminAiModel.isNotBlank()) {
                                Text(state.adminAiModel, style = MaterialTheme.typography.labelSmall, color = BrandMuted)
                            }
                        }
                        OutlinedButton(
                            onClick = { clipboard.setText(AnnotatedString(state.adminAiDraft)) },
                            border = BorderStroke(1.dp, BrandLine),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .bounceClickScale(0.95f)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp), tint = BrandBlack)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy", color = BrandBlack)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = Color(0xFFF8F9FC),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AiBlueBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.padding(14.dp)) {
                            SimpleMarkdownText(markdown = state.adminAiDraft)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onPublishNotice(state.adminAiDraft) },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlack, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .bounceClickScale(0.96f)
                            .testTag("publish_ai_notice_button")
                    ) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, tint = BrandGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Post Draft to Student Notice Board")
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun AiQuickChip(label: String, onClick: () -> Unit) {
    Surface(
        color = AiBlueSoft,
        shape = RoundedCornerShape(99.dp),
        border = BorderStroke(1.dp, AiBlueBorder),
        modifier = Modifier
            .height(48.dp)
            .bounceClickScale(0.94f)
            .clip(RoundedCornerShape(99.dp))
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = AiBlue,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
            )
        }
    }
}

@Composable
fun AdminSettingsScreen(
    state: SbblUiState,
    onSaveSettings: (name: String, openTime: String, closeTime: String, upiId: String, fee: String) -> Unit,
    onOpenAiDesk: () -> Unit,
    onOpenNotices: () -> Unit,
    onSignOut: () -> Unit
) {
    val cfg = state.config
    var libName by rememberSaveable(cfg.libraryName) { mutableStateOf(cfg.libraryName) }
    var openTime by rememberSaveable(cfg.openTime) { mutableStateOf(cfg.openTime) }
    var closeTime by rememberSaveable(cfg.closeTime) { mutableStateOf(cfg.closeTime) }
    var upiId by rememberSaveable(cfg.upiId) { mutableStateOf(cfg.upiId) }
    var feeText by rememberSaveable(cfg.monthlyFee) { mutableStateOf(cfg.monthlyFee.toString()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
            .imePadding()
    ) {
        SbblDarkHeader(title = "Settings", subtitle = "Admin Only")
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
                    Text("Library Details", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = libName,
                        onValueChange = { libName = it },
                        label = { Text("Library Name") },
                        singleLine = true,
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = openTime,
                            onValueChange = { openTime = it },
                            label = { Text("Opening") },
                            singleLine = true,
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = closeTime,
                            onValueChange = { closeTime = it },
                            label = { Text("Closing") },
                            singleLine = true,
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            AnimatedEntrance(delayMillis = 100) {
                SbblCard {
                    Text("Payments", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { upiId = it },
                        label = { Text("UPI ID") },
                        singleLine = true,
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = feeText,
                        onValueChange = { feeText = it.filter(Char::isDigit).take(5) },
                        label = { Text("Monthly Fee ₹") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ShimmerGoldButton(
                        text = "Save Settings",
                        onClick = { onSaveSettings(libName, openTime, closeTime, upiId, feeText) },
                        height = 50.dp
                    )
                }
            }

            AnimatedEntrance(delayMillis = 160) {
                SbblCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Cloud Sync & Auth", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        StatusBadge("Live Cloud", StatusGreen, StatusGreenSoft, showDot = true, pulseDot = true)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    DetailRow("Admin Google", state.currentUserEmail.ifBlank { "Verified Admin" })
                    DetailRow("Synced Seats", "${state.occupiedSeatsCount} / ${LibraryDefaults.TOTAL_SEATS}")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = BrandLine)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Gemini AI Integration", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        StatusBadge("Connected", StatusGreen, StatusGreenSoft, showDot = true, pulseDot = true)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Powered securely by Firebase AI Logic (gemini-4-hydrogen with automatic flash-lite failover). No API key needed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onOpenAiDesk,
                        border = BorderStroke(1.dp, BrandLine),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .bounceClickScale(0.97f)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp), tint = BrandBlack)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open AI Admin Desk", color = BrandBlack)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onOpenNotices,
                        border = BorderStroke(1.dp, BrandLine),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .bounceClickScale(0.97f)
                    ) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(16.dp), tint = BrandGoldDark)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Manage Notice Board", color = BrandBlack)
                    }
                }
            }

            AnimatedEntrance(delayMillis = 220) {
                SbblCard {
                    Text("Library Location & Geofence", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(LibraryDefaults.DEFAULT_ADDRESS, style = MaterialTheme.typography.bodySmall, color = BrandMuted)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BrandLine)
                    DetailRow("Coordinates", "${LibraryDefaults.LIBRARY_LAT}, ${LibraryDefaults.LIBRARY_LON}", monospace = true)
                    DetailRow("Allowed Radius", "${LibraryDefaults.ALLOWED_DISTANCE_METERS} meters")
                    DetailRow("Auto Refresh", "${LibraryDefaults.LOCATION_REFRESH_MS / 1000}s interval")
                }
            }

            AnimatedEntrance(delayMillis = 270) {
                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(containerColor = StatusRed, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .bounceClickScale(0.97f)
                        .testTag("admin_sign_out_button")
                ) {
                    Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
