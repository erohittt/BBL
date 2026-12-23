package com.example.ui.screens

import android.graphics.Bitmap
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LibraryDefaults
import com.example.data.StudentEntity
import com.example.ui.AppRoute
import com.example.ui.CreatedStudentCredentials
import com.example.ui.SbblUiState
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.DetailRow
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LocationStatusBadge
import com.example.ui.components.SbblBackHeader
import com.example.ui.components.SbblCard
import com.example.ui.components.SbblDarkHeader
import com.example.ui.components.ShimmerGoldButton
import com.example.ui.components.StatCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudentAvatar
import com.example.ui.components.bounceClickScale
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.AiBannerBorder
import com.example.ui.theme.AiBannerEnd
import com.example.ui.theme.AiBannerMuted
import com.example.ui.theme.AiBannerStart
import com.example.ui.theme.BrandBlack
import com.example.ui.theme.BrandCanvas
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandGoldBorder
import com.example.ui.theme.BrandGoldDark
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.BrandLine
import com.example.ui.theme.BrandMuted
import com.example.ui.theme.BrandSubtleText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenBorder
import com.example.ui.theme.StatusGreenSoft
import com.example.ui.theme.StatusRed
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.IconButton
import androidx.compose.ui.platform.LocalContext
import com.example.ui.components.LibraryFloorPlanView
import com.example.ui.components.OccupancyAndCollectionCard
import com.example.ui.components.deskPositionLabel
import com.example.ui.components.zoneForSeat
import kotlinx.coroutines.launch

@Composable
fun AdminDashboardScreen(
    state: SbblUiState,
    onNavigate: (AppRoute) -> Unit,
    onOpenStudent: (String) -> Unit
) {
    val freeCount = LibraryDefaults.TOTAL_SEATS - state.occupiedSeatsCount
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
    ) {
        SbblDarkHeader(title = "Admin Dashboard", subtitle = "${state.config.libraryName} · Live Cloud")
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = (-28).dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                AnimatedEntrance(delayMillis = 30) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard(
                                value = state.presentNowCount.toString(),
                                animatedNumber = state.presentNowCount,
                                caption = "Present right now",
                                valueColor = StatusGreen,
                                accentColor = StatusGreen,
                                modifier = Modifier.weight(1f)
                            )
                            StatCard(
                                value = freeCount.toString(),
                                animatedNumber = freeCount,
                                suffix = "/${LibraryDefaults.TOTAL_SEATS}",
                                caption = "Free seats",
                                accentColor = BrandGold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard(
                                value = "₹${state.totalOutstandingDues}",
                                animatedNumber = state.totalOutstandingDues,
                                numberPrefix = "₹",
                                caption = "Current dues",
                                valueColor = StatusRed,
                                accentColor = StatusRed,
                                modifier = Modifier.weight(1f)
                            )
                            StatCard(
                                value = state.activeStudents.size.toString(),
                                animatedNumber = state.activeStudents.size,
                                caption = "Active students",
                                accentColor = BrandBlack,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                AnimatedEntrance(delayMillis = 75) {
                    OccupancyAndCollectionCard(
                        occupiedSeats = state.occupiedSeatsCount,
                        totalSeats = LibraryDefaults.TOTAL_SEATS,
                        collectedRevenue = state.collectedRevenue,
                        expectedRevenue = state.totalExpectedRevenue,
                        pendingPayments = state.pendingPaymentsCount,
                        onOpenSeatMap = { onNavigate(AppRoute.SEAT_MAP) },
                        onOpenFees = { onNavigate(AppRoute.ADMIN_PAYMENTS) }
                    )
                }
            }

            item {
                AnimatedEntrance(delayMillis = 120) {
                    SbblCard(
                        containerColor = BrandBlack,
                        borderColor = BrandBlack,
                        onClick = { onNavigate(AppRoute.ADMIN_STUDENTS) },
                        modifier = Modifier.testTag("manage_students_card")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Manage Students",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    "Add, search, edit, record cash or manage seats",
                                    color = BrandSubtleText,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = BrandGold
                            )
                        }
                    }
                }
            }

            item {
                AnimatedEntrance(delayMillis = 165) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, AiBannerBorder),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .bounceClickScale(0.97f)
                            .clickable { onNavigate(AppRoute.ADMIN_AI) }
                            .testTag("admin_ai_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .background(Brush.linearGradient(listOf(AiBannerStart, AiBannerEnd)))
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = BrandGold,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Gemini AI Admin Desk",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    "Draft WhatsApp fee reminders, notices & occupancy insights",
                                    color = AiBannerMuted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = BrandGold
                            )
                        }
                    }
                }
            }

            item {
                AnimatedEntrance(delayMillis = 210) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { onNavigate(AppRoute.ADD_STUDENT) },
                                border = BorderStroke(1.dp, BrandLine),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .bounceClickScale(0.96f)
                                    .testTag("dashboard_add_student_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = BrandBlack, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Student", color = BrandBlack)
                            }
                            OutlinedButton(
                                onClick = { onNavigate(AppRoute.SEAT_MAP) },
                                border = BorderStroke(1.dp, BrandLine),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .bounceClickScale(0.96f)
                                    .testTag("dashboard_seat_map_button")
                            ) {
                                Icon(Icons.Rounded.GridView, contentDescription = null, tint = BrandBlack, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Seat Map", color = BrandBlack)
                            }
                        }
                        OutlinedButton(
                            onClick = { onNavigate(AppRoute.ADMIN_NOTICES) },
                            border = BorderStroke(1.dp, BrandGoldBorder),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .bounceClickScale(0.97f)
                                .testTag("dashboard_notices_button")
                        ) {
                            Icon(Icons.Rounded.Campaign, contentDescription = null, tint = BrandGoldDark, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (state.notices.isEmpty()) "Post Notice Board Announcement"
                                else "Notice Board (${state.notices.size} Published)",
                                color = BrandBlack
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Recently Added Students",
                    style = MaterialTheme.typography.titleSmall,
                    color = BrandBlack
                )
            }

            if (state.students.isEmpty()) {
                item {
                    AnimatedEntrance(delayMillis = 260) {
                        EmptyStateCard(
                            icon = Icons.Rounded.Add,
                            title = "No students added",
                            message = "Tap Add Student to create the first student profile and generate their login ID."
                        )
                    }
                }
            } else {
                items(state.students.take(3), key = { it.id }) { student ->
                    StudentListItemCard(
                        student = student,
                        monthlyFee = state.config.monthlyFee,
                        netDue = state.netDueForStudent(student),
                        pendingAmount = state.pendingPaidForStudent(student.id),
                        onClick = { onOpenStudent(student.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
fun StudentListItemCard(
    student: StudentEntity,
    monthlyFee: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    netDue: Int = student.amountDue(monthlyFee),
    pendingAmount: Int = 0
) {
    val locText = when {
        !student.active -> "Account disabled"
        student.lastDistanceMeters != null -> "${student.lastDistanceMeters}m away"
        student.locationError.isNotBlank() -> "Location unavailable"
        else -> "Not checked in"
    }

    SbblCard(onClick = onClick, modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StudentAvatar(student = student, size = 46.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = student.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${student.id} · ${student.seat?.let { "Seat $it" } ?: "No seat"}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = BrandMuted,
                    maxLines = 1
                )
                Text(
                    text = "${student.phone} · $locText",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrandMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                LocationStatusBadge(isActive = student.isLocationActive)
                Spacer(modifier = Modifier.height(4.dp))
                when {
                    netDue <= 0 -> Text(
                        text = "Paid ✓",
                        style = MaterialTheme.typography.labelSmall,
                        color = StatusGreen,
                        fontWeight = FontWeight.Bold
                    )
                    pendingAmount > 0 -> Text(
                        text = "₹$pendingAmount pending",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandGoldDark,
                        fontWeight = FontWeight.SemiBold
                    )
                    else -> Text(
                        text = "₹$netDue due",
                        style = MaterialTheme.typography.labelSmall,
                        color = StatusRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun AdminStudentsScreen(
    state: SbblUiState,
    onAddStudent: () -> Unit,
    onOpenStudent: (String) -> Unit,
    onDeleteInvite: (String) -> Unit = {}
) {
    var query by rememberSaveable { mutableStateOf("") }
    var activeFilter by rememberSaveable { mutableStateOf("All") }
    val filters = listOf("All", "Inside", "Due", "Paid", "Inactive")

    val filtered = remember(state.students, state.payments, state.config.monthlyFee, query, activeFilter) {
        val q = query.trim().lowercase().replace(" ", "")
        state.students.filter { student ->
            val matchesQuery = q.isEmpty() ||
                student.name.lowercase().replace(" ", "").contains(q) ||
                student.id.lowercase().contains(q) ||
                student.phone.contains(q) ||
                student.aadhaar.contains(q) ||
                (student.seat?.toString() ?: "").contains(q)
            val netDue = state.netDueForStudent(student)
            val matchesFilter = when (activeFilter) {
                "Inside" -> student.isLocationActive
                "Due" -> student.active && netDue > 0
                "Paid" -> student.active && netDue <= 0
                "Inactive" -> !student.active
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
    ) {
        SbblDarkHeader(
            title = "Students",
            subtitle = "${state.students.size} total · ${state.activeStudents.size} active"
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = (-28).dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                AnimatedEntrance(delayMillis = 30) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text("Search name, ID, phone, Aadhaar or seat") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (query.isNotEmpty()) {
                                    IconButton(onClick = { query = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("student_search_input")
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filters.forEach { label ->
                                val selected = activeFilter == label
                                val bg by animateColorAsState(
                                    targetValue = if (selected) BrandBlack else Color.White,
                                    animationSpec = tween(200),
                                    label = "stu_filter_bg"
                                )
                                val fg by animateColorAsState(
                                    targetValue = if (selected) BrandGold else BrandBlack,
                                    animationSpec = tween(200),
                                    label = "stu_filter_fg"
                                )
                                Surface(
                                    color = bg,
                                    shape = RoundedCornerShape(99.dp),
                                    border = BorderStroke(1.dp, if (selected) BrandBlack else BrandLine),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .bounceClickScale(0.94f)
                                        .clip(RoundedCornerShape(99.dp))
                                        .clickable { activeFilter = label }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            color = fg,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    AnimatedEntrance(delayMillis = 100) {
                        EmptyStateCard(
                            icon = Icons.Rounded.Add,
                            title = if (state.students.isEmpty()) "No students added" else "No matching students",
                            message = if (state.students.isEmpty()) {
                                "Tap Add Student below to register your first library member."
                            } else {
                                "Try another filter chip or search term."
                            }
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { student ->
                    StudentListItemCard(
                        student = student,
                        monthlyFee = state.config.monthlyFee,
                        netDue = state.netDueForStudent(student),
                        pendingAmount = state.pendingPaidForStudent(student.id),
                        onClick = { onOpenStudent(student.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }

            if (state.pendingInvites.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Pending Google Invites (${state.pendingInvites.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = BrandBlack
                    )
                }
                items(state.pendingInvites, key = { it.id }) { invite ->
                    SbblCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${invite.name} (${invite.studentId})",
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = invite.email,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandGoldDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val seatLabel = invite.seat?.toInt()?.let { "Seat #$it reserved" } ?: "Seat open"
                                Text(
                                    text = "${invite.phone} · $seatLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandMuted
                                )
                            }
                            IconButton(onClick = { onDeleteInvite(invite.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Remove invite",
                                    tint = StatusRed
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                ShimmerGoldButton(
                    text = "Invite Student (Google Email)",
                    onClick = onAddStudent,
                    testTag = "students_add_button",
                    leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStudentScreen(
    freeSeats: List<Int>,
    preselectedSeat: Int? = null,
    onSavePhoto: suspend (Bitmap) -> String,
    onLoadBitmap: suspend (android.net.Uri) -> Bitmap?,
    onCreateStudent: (
        email: String,
        name: String,
        phone: String,
        aadhaar: String,
        photoPath: String,
        dob: String,
        address: String,
        guardian: String,
        guardianPhone: String,
        exam: String,
        seat: Int?,
        discount: String
    ) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()
    var email by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var aadhaar by rememberSaveable { mutableStateOf("") }
    var dob by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var guardian by rememberSaveable { mutableStateOf("") }
    var guardianPhone by rememberSaveable { mutableStateOf("") }
    var exam by rememberSaveable { mutableStateOf("") }
    var discount by rememberSaveable { mutableStateOf("0") }
    var selectedSeat by rememberSaveable(preselectedSeat) { mutableStateOf<Int?>(preselectedSeat) }
    var seatExpanded by remember { mutableStateOf(false) }

    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var photoPath by rememberSaveable { mutableStateOf("") }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            previewBitmap = bitmap
            scope.launch { photoPath = onSavePhoto(bitmap) }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = onLoadBitmap(uri)
                if (bmp != null) {
                    previewBitmap = bmp
                    photoPath = onSavePhoto(bmp)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
            .imePadding()
    ) {
        SbblBackHeader(title = "Add Student", onBack = onBack)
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
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                                .background(BrandCanvas)
                                .border(3.dp, BrandGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (previewBitmap != null) {
                                Image(
                                    bitmap = previewBitmap!!.asImageBitmap(),
                                    contentDescription = "Selected student photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    "PHOTO",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrandMuted
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { cameraLauncher.launch(null) },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandGold, contentColor = BrandBlack),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .bounceClickScale(0.95f)
                                    .testTag("capture_student_photo_button")
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Camera")
                            }
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                border = BorderStroke(1.dp, BrandLine),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .bounceClickScale(0.95f)
                                    .testTag("pick_student_photo_button")
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = BrandBlack, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Gallery", color = BrandBlack)
                            }
                        }
                    }
                }
            }

            AnimatedEntrance(delayMillis = 120) {
                SbblCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Student Google Email *") },
                            placeholder = { Text("student@gmail.com") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_student_email_input")
                        )
                        Text(
                            text = "Students can also install the app & tap Sign in with Google directly without waiting for an invite.",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandMuted
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name *") },
                            singleLine = true,
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_student_name_input")
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it.filter(Char::isDigit).take(10) },
                            label = { Text("Phone Number * (10 digits)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_student_phone_input")
                        )
                        OutlinedTextField(
                            value = aadhaar,
                            onValueChange = { raw ->
                                val digits = raw.filter(Char::isDigit).take(12)
                                aadhaar = digits.chunked(4).joinToString(" ")
                            },
                            label = { Text("Aadhaar Number (12 digits)") },
                            placeholder = { Text("1234 5678 9012") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = dob,
                            onValueChange = { dob = it },
                            label = { Text("Date of Birth (DD/MM/YYYY)") },
                            singleLine = true,
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = exam,
                            onValueChange = { exam = it },
                            label = { Text("Exam Preparing For") },
                            placeholder = { Text("Example: SSC CGL, UPSC, NEET") },
                            singleLine = true,
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = guardian,
                            onValueChange = { guardian = it },
                            label = { Text("Guardian Name") },
                            singleLine = true,
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = guardianPhone,
                            onValueChange = { guardianPhone = it.filter(Char::isDigit).take(10) },
                            label = { Text("Guardian Phone") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Address") },
                            maxLines = 3,
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ExposedDropdownMenuBox(
                                expanded = seatExpanded,
                                onExpandedChange = { seatExpanded = it },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = selectedSeat?.let { "Seat $it" } ?: "No seat",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Seat") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = seatExpanded) },
                                    colors = sbblTextFieldColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = seatExpanded,
                                    onDismissRequest = { seatExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("No seat") },
                                        onClick = {
                                            selectedSeat = null
                                            seatExpanded = false
                                        }
                                    )
                                    freeSeats.forEach { seatNo ->
                                        DropdownMenuItem(
                                            text = { Text("Seat $seatNo") },
                                            onClick = {
                                                selectedSeat = seatNo
                                                seatExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = discount,
                                onValueChange = { discount = it.filter(Char::isDigit).take(4) },
                                label = { Text("Discount ₹") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = sbblTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        ShimmerGoldButton(
                            text = "Create Cloud Invite",
                            onClick = {
                                onCreateStudent(
                                    email, name, phone, aadhaar, photoPath, dob, address,
                                    guardian, guardianPhone, exam, selectedSeat, discount
                                )
                            },
                            testTag = "create_student_submit_button"
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun CreatedCredentialsDialog(
    credentials: CreatedStudentCredentials,
    onDismiss: () -> Unit,
    onViewStudents: (() -> Unit)? = null
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val emailLine = credentials.invitedEmail.ifBlank { "your Google Account" }
    val shareMsg = buildString {
        appendLine("Welcome to Shree Bake Bihari Library!")
        appendLine("Student Name: ${credentials.student.name}")
        appendLine("Student ID: ${credentials.student.id}")
        appendLine("Sign-In Email: $emailLine")
        appendLine("Seat: ${credentials.student.seat?.let { "Seat $it" } ?: "Choose on live 80-seat map"}")
        append("Install the library app and tap 'Sign in with Google' using $emailLine to access your seat, fees & attendance!")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                StudentAvatar(student = credentials.student, size = 60.dp)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Cloud Invite Created",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(color = BrandCanvas, shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        DetailRow("Student ID", credentials.student.id, monospace = true)
                        DetailRow("Google Email", emailLine)
                        DetailRow("Seat", credentials.student.seat?.let { "Seat $it" } ?: "Open (student picks)")
                    }
                }
                Text(
                    text = "When ${credentials.student.name} opens the app and taps Sign in with Google ($emailLine), their profile & seat link automatically!",
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandMuted
                )
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareMsg)
                        }
                        runCatching { context.startActivity(Intent.createChooser(intent, "Share Library Invite")) }
                    },
                    border = BorderStroke(1.dp, BrandLine),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = BrandBlack, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Send Invite via WhatsApp / Share", color = BrandBlack)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (onViewStudents != null) onViewStudents() else onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandGold, contentColor = BrandBlack)
            ) {
                Text(if (onViewStudents != null) "View Students" else "Close")
            }
        },
        dismissButton = {
            TextButton(onClick = {
                clipboard.setText(AnnotatedString(shareMsg))
            }) {
                Text("Copy Invite", color = BrandBlack)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDetailScreen(
    student: StudentEntity?,
    state: SbblUiState,
    onUpdateStudent: (
        student: StudentEntity,
        name: String,
        phone: String,
        exam: String,
        guardian: String,
        guardianPhone: String,
        address: String,
        seat: Int?,
        discount: String
    ) -> Unit,
    onRecordPayment: (student: StudentEntity, amount: String, mode: String, note: String) -> Unit,
    onToggleActive: (StudentEntity) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showCashDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
    ) {
        SbblBackHeader(title = student?.name ?: "Student Details", onBack = onBack)
        if (student == null) {
            Box(modifier = Modifier.padding(16.dp)) {
                SbblCard { Text("Student not found.") }
            }
            return@Column
        }

        val monthlyDue = student.amountDue(state.config.monthlyFee)
        val paid = state.approvedPaidForStudent(student.id)
        val pending = state.pendingPaidForStudent(student.id)
        val netDue = state.netDueForStudent(student)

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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StudentAvatar(student = student, size = 62.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(student.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${student.id} · ${student.seat?.let { "Seat $it" } ?: "No seat"}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = BrandMuted
                            )
                        }
                        LocationStatusBadge(isActive = student.isLocationActive)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    // 1-tap quick actions row: Call, WhatsApp, Edit
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${student.phone}")))
                                }
                            },
                            border = BorderStroke(1.dp, BrandLine),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).bounceClickScale(0.95f)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = BrandBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Call", color = BrandBlack, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                val waMsg = "Namaste ${student.name}! ${state.config.libraryName} se gentle reminder: " +
                                    if (netDue > 0) "Aapki monthly fee ₹$netDue pending hai (Seat ${student.seat ?: "-"}). UPI: ${state.config.upiId}"
                                    else "Aapki is month ki fee paid hai. Keep studying!"
                                val phoneWithCode = if (student.phone.length == 10) "91${student.phone}" else student.phone
                                val uri = Uri.parse("https://wa.me/$phoneWithCode?text=${Uri.encode(waMsg)}")
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                            },
                            border = BorderStroke(1.dp, StatusGreenBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).bounceClickScale(0.95f)
                        ) {
                            Text("WhatsApp", color = StatusGreen, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showEditDialog = true },
                            border = BorderStroke(1.dp, BrandGoldBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).bounceClickScale(0.95f)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = BrandGoldDark, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit", color = BrandBlack, maxLines = 1)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = BrandLine)
                    DetailRow(
                        "Location Status",
                        if (student.isLocationActive) "Active (Inside Library)" else "Inactive (Outside / Unverified)"
                    )
                    DetailRow(
                        "Distance",
                        student.lastDistanceMeters?.let { "${it}m (Limit ${LibraryDefaults.ALLOWED_DISTANCE_METERS}m)" }
                            ?: "Not checked yet",
                        monospace = true
                    )
                    DetailRow("Last Checked", formatTimeShort(student.lastLocationAtMillis))
                    DetailRow("Phone", student.phone, monospace = true)
                    DetailRow(
                        "Aadhaar",
                        student.aadhaar.ifBlank { "Not added" }.let { if (it.length == 12) it.chunked(4).joinToString(" ") else it },
                        monospace = student.aadhaar.isNotBlank()
                    )
                    DetailRow("Date of Birth", student.dob.ifBlank { "Not added" })
                    DetailRow("Exam", student.exam.ifBlank { "Not added" })
                    DetailRow("Guardian", student.guardian.ifBlank { "Not added" })
                    DetailRow("Guardian Phone", student.guardianPhone.ifBlank { "Not added" })
                    DetailRow("Address", student.address.ifBlank { "Not added" })
                }
            }

            AnimatedEntrance(delayMillis = 90) {
                SbblCard(
                    borderColor = if (netDue <= 0) StatusGreenBorder else BrandLine
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Fee Balance", style = MaterialTheme.typography.titleSmall)
                            Text("Monthly ₹$monthlyDue · Paid ₹$paid", style = MaterialTheme.typography.labelSmall, color = BrandMuted)
                        }
                        if (netDue <= 0) {
                            StatusBadge("Paid", StatusGreen, StatusGreenSoft, showDot = true)
                        } else {
                            StatusBadge("₹$netDue Due", StatusRed, Color(0xFFFBE5E5))
                        }
                    }
                    if (pending > 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("₹$pending awaiting approval in Fees tab", style = MaterialTheme.typography.labelSmall, color = BrandGoldDark)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    ShimmerGoldButton(
                        text = if (netDue > 0) "Record Cash / Desk Payment (₹$netDue)" else "Record Extra Payment",
                        onClick = { showCashDialog = true },
                        height = 48.dp,
                        testTag = "record_cash_payment_button",
                        leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                }
            }

            AnimatedEntrance(delayMillis = 140) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SbblCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LockReset, contentDescription = null, tint = BrandGoldDark)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Auth: Google Sign-In", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Secured by Google. No manual password resets needed.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandMuted
                                )
                            }
                        }
                    }
                    SbblCard(onClick = { onToggleActive(student) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.PersonOff, contentDescription = null, tint = BrandBlack)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                if (student.active) "Deactivate Student" else "Activate Student",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = BrandMuted)
                        }
                    }
                    SbblCard(onClick = { showDeleteConfirm = true }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Delete, contentDescription = null, tint = StatusRed)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Delete Student", style = MaterialTheme.typography.titleSmall, color = StatusRed, modifier = Modifier.weight(1f))
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = BrandMuted)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showDeleteConfirm && student != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = Color.White,
            title = { Text("Delete ${student.name}?", color = StatusRed) },
            text = { Text("This student profile, attendance logs, and related payment records will be permanently removed.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(student.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusRed, contentColor = Color.White)
                ) { Text("Delete Permanently") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel", color = BrandBlack) }
            }
        )
    }

    if (showCashDialog && student != null) {
        val defaultAmt = state.netDueForStudent(student).takeIf { it > 0 } ?: student.amountDue(state.config.monthlyFee)
        var amountText by remember { mutableStateOf(defaultAmt.toString()) }
        var mode by remember { mutableStateOf("Cash") }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCashDialog = false },
            containerColor = Color.White,
            title = { Text("Record Payment · ${student.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Cash", "UPI", "Online").forEach { m ->
                            val selected = mode == m
                            Surface(
                                color = if (selected) BrandBlack else BrandCanvas,
                                shape = RoundedCornerShape(99.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .clickable { mode = m }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        m,
                                        color = if (selected) BrandGold else BrandBlack,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter(Char::isDigit).take(5) },
                        label = { Text("Amount ₹") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note (optional)") },
                        placeholder = { Text("Received at desk") },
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
                        onRecordPayment(student, amountText, mode, note)
                        showCashDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGold, contentColor = BrandBlack)
                ) { Text("Mark Approved") }
            },
            dismissButton = {
                TextButton(onClick = { showCashDialog = false }) { Text("Cancel", color = BrandBlack) }
            }
        )
    }

    if (showEditDialog && student != null) {
        val availableSeats = remember(state.freeSeats, student.seat) {
            (listOfNotNull(student.seat) + state.freeSeats).distinct().sorted()
        }
        var editName by remember { mutableStateOf(student.name) }
        var editPhone by remember { mutableStateOf(student.phone) }
        var editExam by remember { mutableStateOf(student.exam) }
        var editGuardian by remember { mutableStateOf(student.guardian) }
        var editGuardianPhone by remember { mutableStateOf(student.guardianPhone) }
        var editAddress by remember { mutableStateOf(student.address) }
        var editSeat by remember { mutableStateOf(student.seat) }
        var editDiscount by remember { mutableStateOf(student.discount.toString()) }
        var seatExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = Color.White,
            title = { Text("Edit Profile & Seat") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it.filter(Char::isDigit).take(10) },
                        label = { Text("Phone") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExposedDropdownMenuBox(
                            expanded = seatExpanded,
                            onExpandedChange = { seatExpanded = it },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = editSeat?.let { "Seat $it" } ?: "No seat",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Seat") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = seatExpanded) },
                                colors = sbblTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = seatExpanded,
                                onDismissRequest = { seatExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("No seat") },
                                    onClick = { editSeat = null; seatExpanded = false }
                                )
                                availableSeats.forEach { s ->
                                    DropdownMenuItem(
                                        text = { Text("Seat $s") },
                                        onClick = { editSeat = s; seatExpanded = false }
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = editDiscount,
                            onValueChange = { editDiscount = it.filter(Char::isDigit).take(4) },
                            label = { Text("Discount ₹") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = sbblTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = editExam,
                        onValueChange = { editExam = it },
                        label = { Text("Exam") },
                        singleLine = true,
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editGuardian,
                        onValueChange = { editGuardian = it },
                        label = { Text("Guardian Name") },
                        singleLine = true,
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editGuardianPhone,
                        onValueChange = { editGuardianPhone = it.filter(Char::isDigit).take(10) },
                        label = { Text("Guardian Phone") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editAddress,
                        onValueChange = { editAddress = it },
                        label = { Text("Address") },
                        maxLines = 2,
                        colors = sbblTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateStudent(
                            student, editName, editPhone, editExam,
                            editGuardian, editGuardianPhone, editAddress, editSeat, editDiscount
                        )
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGold, contentColor = BrandBlack)
                ) { Text("Save Changes") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel", color = BrandBlack) }
            }
        )
    }
}

@Composable
fun SeatMapScreen(
    state: SbblUiState,
    onAddStudentWithSeat: (Int) -> Unit,
    onOpenStudent: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val occupiedMap = remember(state.activeStudents) {
        state.activeStudents.mapNotNull { s -> s.seat?.let { it to s } }.toMap()
    }
    var selectedSeat by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCanvas)
    ) {
        SbblBackHeader(
            title = "Floor Plan (${state.freeSeats.size} Free)",
            onBack = onBack
        )
        AnimatedEntrance(delayMillis = 40, modifier = Modifier.weight(1f)) {
            LibraryFloorPlanView(
                occupiedMap = occupiedMap,
                currentStudentSeat = null,
                selectedSeat = selectedSeat,
                isAdminView = true,
                onSeatTap = { selectedSeat = it },
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = (-14).dp),
                bottomPaddingDp = 28
            )
        }
    }

    selectedSeat?.let { seatNo ->
        val occupant = occupiedMap[seatNo]
        val zone = zoneForSeat(seatNo)
        val positionLabel = deskPositionLabel(seatNo)
        AlertDialog(
            onDismissRequest = { selectedSeat = null },
            containerColor = Color.White,
            title = {
                Column {
                    Text(if (occupant != null) "Seat #$seatNo Occupied" else "Seat #$seatNo is Free")
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${zone.title} · $positionLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandMuted
                    )
                }
            },
            text = {
                if (occupant != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StudentAvatar(student = occupant, size = 48.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(occupant.name, style = MaterialTheme.typography.titleSmall)
                                Text(occupant.id, style = MaterialTheme.typography.bodySmall, color = BrandMuted)
                            }
                            LocationStatusBadge(isActive = occupant.isLocationActive)
                        }
                        val netDue = state.netDueForStudent(occupant)
                        Text(
                            text = if (netDue <= 0) "Monthly fee: Paid ✓" else "Monthly fee due: ₹$netDue",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (netDue <= 0) StatusGreen else StatusRed
                        )
                        Text(
                            text = zone.amenities,
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandMuted
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("This desk is free. Tap below to register a new student directly with Seat #$seatNo pre-selected.")
                        Surface(
                            color = zone.accentBg,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = zone.amenities,
                                style = MaterialTheme.typography.labelSmall,
                                color = zone.accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedSeat = null
                        if (occupant != null) onOpenStudent(occupant.id) else onAddStudentWithSeat(seatNo)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGold, contentColor = BrandBlack)
                ) {
                    Text(if (occupant != null) "View Student" else "Assign Seat #$seatNo")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedSeat = null }) { Text("Close", color = BrandBlack) }
            }
        )
    }
}
