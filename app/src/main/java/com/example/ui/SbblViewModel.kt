package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.LibraryAiService
import com.example.data.AttendanceLogEntity
import com.example.data.FirestoreRepository
import com.example.data.FsSeatSlot
import com.example.data.FsStudentInvite
import com.example.data.LibraryConfigEntity
import com.example.data.LibraryDefaults
import com.example.data.NoticeEntity
import com.example.data.PaymentEntity
import com.example.data.StudentEntity
import com.example.location.LocationCheckResult
import com.example.location.LocationHelper
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import java.util.Locale
import kotlin.math.min

private const val TAG = "SbblViewModel"

enum class AppRoute {
    AUTH_LOADING,
    STUDENT_ONBOARDING,
    STUDENT_HOME,
    STUDENT_SEAT_MAP,
    STUDENT_ATTENDANCE,
    STUDENT_FEES,
    STUDENT_PAYMENT,
    STUDENT_MENTOR,
    STUDENT_PROFILE,
    ADMIN_DASHBOARD,
    ADMIN_STUDENTS,
    ADD_STUDENT,
    STUDENT_DETAIL,
    SEAT_MAP,
    ADMIN_ATTENDANCE,
    ADMIN_PAYMENTS,
    ADMIN_AI,
    ADMIN_NOTICES,
    ADMIN_SETTINGS
}

data class MentorChatMessage(
    val id: String = System.nanoTime().toString(),
    val isUser: Boolean,
    val text: String,
    val modelName: String = "",
    val imageBitmap: Bitmap? = null,
    val isError: Boolean = false
)

data class CreatedStudentCredentials(
    val student: StudentEntity,
    val tempPassword: String = "",
    val isReset: Boolean = false,
    val invitedEmail: String = ""
)

data class SbblUiState(
    val route: AppRoute = AppRoute.AUTH_LOADING,
    val isAdmin: Boolean = false,
    val isAuthResolving: Boolean = true,
    val isSubmittingOnboarding: Boolean = false,
    val currentUserId: String = "",
    val currentUserEmail: String = "",
    val currentUserDisplayName: String = "",
    val cloudError: String? = null,
    val config: LibraryConfigEntity = LibraryConfigEntity(),
    val students: List<StudentEntity> = emptyList(),
    val seatSlots: List<FsSeatSlot> = emptyList(),
    val invites: List<FsStudentInvite> = emptyList(),
    val pendingInvite: FsStudentInvite? = null,
    val payments: List<PaymentEntity> = emptyList(),
    val notices: List<NoticeEntity> = emptyList(),
    val attendanceLogs: List<AttendanceLogEntity> = emptyList(),
    val currentStudentId: String? = null,
    val selectedStudentId: String? = null,
    val preselectedSeat: Int? = null,
    val isLocationChecking: Boolean = false,
    val mentorMessages: List<MentorChatMessage> = emptyList(),
    val mentorStreamingText: String = "",
    val mentorStreamingModel: String = "",
    val isMentorBusy: Boolean = false,
    val pendingMentorImage: Bitmap? = null,
    val adminAiDraft: String = "",
    val adminAiModel: String = "",
    val adminAiError: String? = null,
    val isAdminAiBusy: Boolean = false,
    val createdCredentials: CreatedStudentCredentials? = null
) {
    val activeStudents: List<StudentEntity>
        get() = students.filter { it.active }

    val currentStudent: StudentEntity?
        get() = students.firstOrNull { it.id == currentStudentId }

    val selectedStudent: StudentEntity?
        get() = students.firstOrNull { it.id == selectedStudentId }

    /**
     * Non-PII map of occupied seats derived from /seats/{seatNo}, safe for student phones.
     * No other student's name, phone, email, or Aadhaar is ever included here.
     */
    val studentFloorPlanMap: Map<Int, StudentEntity>
        get() {
            val map = mutableMapOf<Int, StudentEntity>()
            seatSlots.forEach { slot ->
                val seatNo = slot.seatInt
                if (slot.occupied && seatNo in 1..LibraryDefaults.TOTAL_SEATS) {
                    val mine = slot.ownerUid == currentUserId && currentStudent != null
                    map[seatNo] = if (mine) {
                        currentStudent!!
                    } else {
                        StudentEntity(
                            id = slot.ownerUid.ifBlank { "OCC-$seatNo" },
                            name = "",
                            phone = "",
                            active = true,
                            locationStatus = if (slot.inside) "Active" else "Inactive",
                            seat = seatNo
                        )
                    }
                }
            }
            return map
        }

    val occupiedSeatsCount: Int
        get() {
            val fromSeats = seatSlots.count { it.occupied && it.seatInt in 1..LibraryDefaults.TOTAL_SEATS }
            return if (isAdmin) maxOf(fromSeats, activeStudents.count { it.seat != null }) else fromSeats
        }

    val freeSeats: List<Int>
        get() {
            val occupied = buildSet {
                seatSlots.forEach { slot ->
                    if (slot.occupied && slot.seatInt in 1..LibraryDefaults.TOTAL_SEATS) add(slot.seatInt)
                }
                if (isAdmin) {
                    activeStudents.mapNotNull { it.seat }.forEach { add(it) }
                }
            }
            return (1..LibraryDefaults.TOTAL_SEATS).filterNot { it in occupied }
        }

    val presentNowCount: Int
        get() = activeStudents.count { it.isLocationActive }

    val presentTodayCount: Int
        get() {
            val startOfDay = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val fromLogs = attendanceLogs
                .filter { it.timestampMillis >= startOfDay && it.status == "Active" }
                .map { it.studentId }
                .toSet()
            val liveActive = activeStudents.filter { it.isLocationActive }.map { it.id }.toSet()
            return (fromLogs + liveActive).size
        }

    val collectedRevenue: Int
        get() = payments.filter { it.status == "Approved" }.sumOf { it.amount }

    val totalExpectedRevenue: Int
        get() = activeStudents.sumOf { it.amountDue(config.monthlyFee) }

    val pendingPaymentsCount: Int
        get() = payments.count { it.status == "Pending" }

    val pendingInvites: List<FsStudentInvite>
        get() = invites.filter { !it.claimed }

    val pinnedNotice: NoticeEntity?
        get() = notices.firstOrNull { it.isPinned } ?: notices.firstOrNull()

    fun approvedPaidForStudent(studentId: String): Int =
        payments.filter { it.studentId == studentId && it.status == "Approved" }.sumOf { it.amount }

    fun pendingPaidForStudent(studentId: String): Int =
        payments.filter { it.studentId == studentId && it.status == "Pending" }.sumOf { it.amount }

    fun netDueForStudent(student: StudentEntity): Int =
        (student.amountDue(config.monthlyFee) - approvedPaidForStudent(student.id)).coerceAtLeast(0)

    val totalOutstandingDues: Int
        get() = activeStudents.sumOf { netDueForStudent(it) }
}

class SbblViewModel(
    private val application: Application,
    private val repo: FirestoreRepository,
    private val currentUserId: String,
    private val currentUserEmail: String,
    private val currentUserDisplayName: String,
    private val isEmailVerified: Boolean
) : ViewModel() {

    private val aiService = LibraryAiService()

    private val _uiState = MutableStateFlow(
        SbblUiState(
            currentUserId = currentUserId,
            currentUserEmail = currentUserEmail,
            currentUserDisplayName = currentUserDisplayName
        )
    )
    val uiState: StateFlow<SbblUiState> = _uiState.asStateFlow()

    private val _toasts = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toasts: SharedFlow<String> = _toasts.asSharedFlow()

    private val mentorHistory = mutableListOf<Content>()
    private var locationLoopJob: Job? = null
    private var hasCheckedInvite = false

    init {
        bootstrapSession()
    }

    private fun handleStreamFailure(error: Throwable, label: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) {
            throw error
        }
        val msg = firestoreError?.localizedMessage ?: error.localizedMessage ?: "Cloud sync error ($label)."
        Log.e(TAG, "Stream error in $label", firestoreError ?: error)
        _uiState.update { it.copy(cloudError = msg) }
    }

    private fun bootstrapSession() {
        viewModelScope.launch {
            val isAdmin = repo.checkIsAdmin(currentUserId, currentUserEmail, isEmailVerified)
            _uiState.update { it.copy(isAdmin = isAdmin, isAuthResolving = false, cloudError = null) }

            // Shared realtime streams accessible to any signed-in user
            launch {
                repo.observeConfig()
                    .catch { handleStreamFailure(it, "config") }
                    .collect { cfg -> _uiState.update { it.copy(config = cfg.toEntity()) } }
            }
            launch {
                repo.observeSeats()
                    .catch { handleStreamFailure(it, "seats") }
                    .collect { slots -> _uiState.update { it.copy(seatSlots = slots) } }
            }
            launch {
                repo.observeNotices()
                    .catch { handleStreamFailure(it, "notices") }
                    .collect { list -> _uiState.update { it.copy(notices = list.map { n -> n.toEntity() }) } }
            }

            if (isAdmin) {
                repo.ensureConfigSeeded()
                _uiState.update { it.copy(route = AppRoute.ADMIN_DASHBOARD) }
                launch {
                    repo.observeAllStudents()
                        .catch { handleStreamFailure(it, "users") }
                        .collect { list -> _uiState.update { it.copy(students = list.map { s -> s.toEntity() }) } }
                }
                launch {
                    repo.observeAllPayments()
                        .catch { handleStreamFailure(it, "payments") }
                        .collect { list -> _uiState.update { it.copy(payments = list.map { p -> p.toEntity() }) } }
                }
                launch {
                    repo.observeAllAttendanceLogs()
                        .catch { handleStreamFailure(it, "attendance_logs") }
                        .collect { list -> _uiState.update { it.copy(attendanceLogs = list.map { l -> l.toEntity() }) } }
                }
                launch {
                    repo.observeInvites()
                        .catch { handleStreamFailure(it, "invites") }
                        .collect { list -> _uiState.update { it.copy(invites = list) } }
                }
            } else {
                launch {
                    repo.observeMyPayments(currentUserId)
                        .catch { handleStreamFailure(it, "my_payments") }
                        .collect { list -> _uiState.update { it.copy(payments = list.map { p -> p.toEntity() }) } }
                }
                launch {
                    repo.observeMyAttendanceLogs(currentUserId)
                        .catch { handleStreamFailure(it, "my_attendance") }
                        .collect { list -> _uiState.update { it.copy(attendanceLogs = list.map { l -> l.toEntity() }) } }
                }
                launch {
                    repo.observeMyProfile(currentUserId)
                        .catch { handleStreamFailure(it, "my_profile") }
                        .collect { profile ->
                            if (profile == null) {
                                if (!hasCheckedInvite) {
                                    hasCheckedInvite = true
                                    val invite = if (isEmailVerified) {
                                        repo.findInviteForVerifiedEmail(currentUserEmail)
                                    } else null
                                    _uiState.update {
                                        it.copy(
                                            pendingInvite = invite,
                                            students = emptyList(),
                                            currentStudentId = null,
                                            route = AppRoute.STUDENT_ONBOARDING
                                        )
                                    }
                                } else {
                                    _uiState.update {
                                        it.copy(
                                            students = emptyList(),
                                            currentStudentId = null,
                                            route = AppRoute.STUDENT_ONBOARDING
                                        )
                                    }
                                }
                            } else {
                                val entity = profile.toEntity()
                                val shouldRouteHome = _uiState.value.route in setOf(
                                    AppRoute.AUTH_LOADING,
                                    AppRoute.STUDENT_ONBOARDING
                                )
                                _uiState.update {
                                    it.copy(
                                        students = listOf(entity),
                                        currentStudentId = entity.id,
                                        pendingInvite = null,
                                        route = if (shouldRouteHome) AppRoute.STUDENT_HOME else it.route
                                    )
                                }
                                if (locationLoopJob == null && entity.active) {
                                    startLocationTracking()
                                }
                            }
                        }
                }
            }
        }
    }

    private fun toast(message: String) {
        _toasts.tryEmit(message)
    }

    fun navigate(route: AppRoute) {
        _uiState.update { it.copy(route = route) }
    }

    fun openAddStudentWithSeat(seat: Int? = null) {
        _uiState.update { it.copy(preselectedSeat = seat, route = AppRoute.ADD_STUDENT) }
    }

    fun openStudentDetail(studentId: String) {
        _uiState.update { it.copy(selectedStudentId = studentId, route = AppRoute.STUDENT_DETAIL) }
    }

    fun clearCredentialsDialog() {
        _uiState.update { it.copy(createdCredentials = null) }
    }

    fun prepareSignOut() {
        stopLocationTracking()
        mentorHistory.clear()
    }

    // ---- Student Onboarding ----
    fun completeStudentOnboarding(
        name: String,
        phoneRaw: String,
        exam: String,
        guardian: String,
        guardianPhoneRaw: String,
        address: String,
        dob: String,
        aadhaarRaw: String
    ) {
        val phone = phoneRaw.filter { it.isDigit() }
        val aadhaar = aadhaarRaw.filter { it.isDigit() }
        val guardianPhone = guardianPhoneRaw.filter { it.isDigit() }

        if (name.trim().length < 2) {
            toast("Please enter your full name.")
            return
        }
        if (phone.length != 10) {
            toast("Please enter a valid 10-digit mobile number.")
            return
        }
        if (aadhaar.isNotEmpty() && aadhaar.length != 12) {
            toast("Please complete the 12-digit Aadhaar number or leave it blank.")
            return
        }
        if (guardianPhone.isNotEmpty() && guardianPhone.length != 10) {
            toast("Please complete the 10-digit guardian phone or leave it blank.")
            return
        }

        val invite = _uiState.value.pendingInvite
        _uiState.update { it.copy(isSubmittingOnboarding = true, cloudError = null) }
        viewModelScope.launch {
            val result = repo.registerStudentProfile(
                email = currentUserEmail,
                name = name,
                phone = phone,
                exam = exam,
                guardian = guardian,
                guardianPhone = guardianPhone,
                address = address,
                dob = dob,
                aadhaar = aadhaar,
                invite = invite
            )
            _uiState.update { it.copy(isSubmittingOnboarding = false) }
            result.onSuccess {
                toast("Welcome to ${_uiState.value.config.libraryName}!")
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "Failed to save profile. Please try again."
                _uiState.update { it.copy(cloudError = msg) }
                toast(msg)
            }
        }
    }

    // ---- Settings (Admin) ----
    fun saveLibrarySettings(
        name: String,
        openTime: String,
        closeTime: String,
        upiId: String,
        monthlyFeeText: String
    ) {
        val cfg = _uiState.value.config
        val fee = monthlyFeeText.toIntOrNull()?.takeIf { it > 0 } ?: cfg.monthlyFee
        viewModelScope.launch {
            repo.saveConfig(
                libraryName = name,
                openTime = openTime,
                closeTime = closeTime,
                upiId = upiId,
                monthlyFee = fee,
                studentSequence = cfg.studentSequence
            ).onSuccess {
                toast("Library settings synced to cloud.")
            }.onFailure { err ->
                toast(err.localizedMessage ?: "Could not save settings.")
            }
        }
    }

    // ---- Media helpers (kept local for photos & AI Mentor) ----
    suspend fun savePhotoFromBitmap(bitmap: Bitmap): String = withContext(Dispatchers.IO) {
        val dir = File(application.filesDir, "student_photos").apply { mkdirs() }
        val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
        val cropSize = min(bitmap.width, bitmap.height)
        val x = (bitmap.width - cropSize) / 2
        val y = (bitmap.height - cropSize) / 2
        val square = Bitmap.createBitmap(bitmap, x, y, cropSize, cropSize)
        val scaled = Bitmap.createScaledBitmap(square, 280, 280, true)
        FileOutputStream(file).use { out -> scaled.compress(Bitmap.CompressFormat.JPEG, 78, out) }
        file.absolutePath
    }

    suspend fun loadBitmapFromUri(uri: Uri, maxSide: Int = 1024): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            application.contentResolver.openInputStream(uri)?.use { stream ->
                val raw = BitmapFactory.decodeStream(stream) ?: return@use null
                val scale = min(1f, maxSide.toFloat() / maxOf(raw.width, raw.height).coerceAtLeast(1))
                if (scale < 1f) {
                    Bitmap.createScaledBitmap(
                        raw,
                        (raw.width * scale).toInt().coerceAtLeast(1),
                        (raw.height * scale).toInt().coerceAtLeast(1),
                        true
                    )
                } else raw
            }
        }.getOrNull()
    }

    // ---- Student Management & Invites (Admin) ----
    fun createStudentInvite(
        emailRaw: String,
        name: String,
        phoneRaw: String,
        aadhaarRaw: String,
        photoPath: String,
        dob: String,
        address: String,
        guardian: String,
        guardianPhoneRaw: String,
        exam: String,
        seat: Int?,
        discountRaw: String
    ) {
        val email = emailRaw.trim().lowercase(Locale.ROOT)
        val phone = phoneRaw.filter { it.isDigit() }
        val aadhaar = aadhaarRaw.filter { it.isDigit() }
        val guardianPhone = guardianPhoneRaw.filter { it.isDigit() }
        val state = _uiState.value

        if (email.isBlank() || !email.contains("@") || !email.contains(".")) {
            toast("Please enter the student's Google Email address.")
            return
        }
        if (name.trim().length < 2) {
            toast("Please enter the student's full name.")
            return
        }
        if (phone.length != 10) {
            toast("Please enter a valid 10-digit phone number.")
            return
        }
        if (aadhaar.isNotEmpty() && aadhaar.length != 12) {
            toast("Please complete the 12-digit Aadhaar number.")
            return
        }
        if (guardianPhone.isNotEmpty() && guardianPhone.length != 10) {
            toast("Please complete the 10-digit guardian phone number.")
            return
        }
        if (seat != null && seat !in state.freeSeats) {
            toast("Seat $seat is already occupied.")
            return
        }

        val discount = discountRaw.toIntOrNull()?.coerceIn(0, state.config.monthlyFee) ?: 0
        viewModelScope.launch {
            repo.createInvite(
                email = email,
                name = name,
                phone = phone,
                aadhaar = aadhaar,
                dob = dob,
                address = address,
                guardian = guardian,
                guardianPhone = guardianPhone,
                exam = exam,
                seat = seat,
                discount = discount,
                studentSequence = state.config.studentSequence
            ).onSuccess { invite ->
                val previewStudent = StudentEntity(
                    id = invite.studentId,
                    name = invite.name,
                    phone = invite.phone,
                    photoPath = photoPath,
                    exam = exam.trim(),
                    seat = seat,
                    discount = discount
                )
                _uiState.update {
                    it.copy(
                        preselectedSeat = null,
                        createdCredentials = CreatedStudentCredentials(
                            student = previewStudent,
                            invitedEmail = invite.email
                        )
                    )
                }
                toast("Cloud invite created for ${invite.email}!")
            }.onFailure { err ->
                toast(err.localizedMessage ?: "Could not create invite.")
            }
        }
    }

    fun deleteInvite(inviteId: String) {
        viewModelScope.launch {
            repo.deleteInvite(inviteId)
                .onSuccess { toast("Invite removed.") }
                .onFailure { err -> toast(err.localizedMessage ?: "Failed to remove invite.") }
        }
    }

    fun updateStudentDetails(
        student: StudentEntity,
        name: String,
        phoneRaw: String,
        exam: String,
        guardian: String,
        guardianPhoneRaw: String,
        address: String,
        seat: Int?,
        discountRaw: String
    ) {
        val phone = phoneRaw.filter { it.isDigit() }
        val guardianPhone = guardianPhoneRaw.filter { it.isDigit() }
        val state = _uiState.value

        if (name.trim().length < 2) {
            toast("Please enter the student's full name.")
            return
        }
        if (phone.length != 10) {
            toast("Please enter a valid 10-digit phone number.")
            return
        }
        if (seat != null && seat != student.seat && seat !in state.freeSeats) {
            toast("Seat $seat is already assigned to another student.")
            return
        }
        val discount = discountRaw.toIntOrNull()?.coerceIn(0, state.config.monthlyFee) ?: 0
        viewModelScope.launch {
            repo.updateStudentProfileByAdmin(
                targetUid = student.id,
                oldSeat = student.seat,
                newSeat = seat,
                name = name,
                phone = phone,
                exam = exam,
                guardian = guardian,
                guardianPhone = guardianPhone,
                address = address,
                discount = discount
            ).onSuccess {
                toast("Student profile synced to cloud.")
            }.onFailure { err ->
                toast(err.localizedMessage ?: "Could not update student.")
            }
        }
    }

    fun toggleStudentActive(student: StudentEntity) {
        viewModelScope.launch {
            val newActive = !student.active
            repo.toggleStudentActive(student.id, newActive, student.locationStatus)
                .onSuccess { toast(if (newActive) "Student activated." else "Student deactivated.") }
                .onFailure { err -> toast(err.localizedMessage ?: "Could not update status.") }
        }
    }

    fun selectSeatForCurrentStudent(seatNo: Int) {
        val state = _uiState.value
        val student = state.currentStudent ?: run {
            toast("Complete your profile first.")
            return
        }
        if (seatNo !in 1..LibraryDefaults.TOTAL_SEATS) {
            toast("Invalid seat number.")
            return
        }
        if (student.seat == seatNo) {
            toast("Seat $seatNo is already your current seat.")
            return
        }
        val previousSeat = student.seat
        viewModelScope.launch {
            repo.claimSeatAtomic(
                uid = student.id,
                oldSeat = previousSeat,
                newSeat = seatNo
            ).onSuccess {
                val msg = if (previousSeat != null) {
                    "Switched from Seat $previousSeat to Seat $seatNo!"
                } else {
                    "Seat $seatNo confirmed for you!"
                }
                toast(msg)
            }.onFailure { err ->
                toast(err.localizedMessage ?: "Seat $seatNo is no longer available. Pick another free seat.")
            }
        }
    }

    fun releaseSeatForCurrentStudent() {
        val student = _uiState.value.currentStudent ?: return
        val oldSeat = student.seat ?: return
        viewModelScope.launch {
            repo.releaseSeatAtomic(student.id, oldSeat)
                .onSuccess { toast("Seat $oldSeat released. You can pick another seat anytime.") }
                .onFailure { err -> toast(err.localizedMessage ?: "Could not release seat.") }
        }
    }

    fun deleteStudent(studentId: String) {
        val seat = _uiState.value.students.firstOrNull { it.id == studentId }?.seat
        viewModelScope.launch {
            repo.deleteStudent(studentId, seat)
                .onSuccess {
                    toast("Student deleted from cloud.")
                    _uiState.update { it.copy(selectedStudentId = null, route = AppRoute.ADMIN_STUDENTS) }
                }
                .onFailure { err ->
                    toast(err.localizedMessage ?: "Could not delete student.")
                }
        }
    }

    // ---- Payments ----
    fun submitPayment(reference: String, note: String) {
        val student = _uiState.value.currentStudent ?: run {
            toast("Complete your profile first.")
            return
        }
        val cleanRef = reference.trim()
        if (cleanRef.length < 8) {
            toast("Enter a valid UTR / transaction reference (min 8 chars).")
            return
        }
        val due = _uiState.value.netDueForStudent(student)
        if (due <= 0) {
            toast("Your monthly fee is already marked as paid!")
            return
        }
        viewModelScope.launch {
            repo.submitStudentPayment(
                uid = student.id,
                studentCode = student.id.takeLast(6).uppercase(Locale.ROOT),
                studentName = student.name,
                amount = due,
                reference = cleanRef,
                note = note
            ).onSuccess {
                toast("Payment submitted! Admin will see it instantly.")
                navigate(AppRoute.STUDENT_FEES)
            }.onFailure { err ->
                toast(err.localizedMessage ?: "Could not submit payment.")
            }
        }
    }

    fun recordManualPayment(student: StudentEntity, amountRaw: String, mode: String, note: String) {
        val amount = amountRaw.toIntOrNull()
        if (amount == null || amount <= 0) {
            toast("Enter a valid payment amount.")
            return
        }
        viewModelScope.launch {
            repo.recordAdminPayment(
                targetUid = student.id,
                studentCode = student.id.takeLast(6).uppercase(Locale.ROOT),
                studentName = student.name,
                amount = amount,
                mode = mode,
                note = note
            ).onSuccess {
                toast("₹$amount ($mode) recorded as Approved.")
            }.onFailure { err ->
                toast(err.localizedMessage ?: "Could not record payment.")
            }
        }
    }

    fun reviewPayment(paymentId: String, approve: Boolean) {
        viewModelScope.launch {
            repo.reviewPayment(paymentId, approve)
                .onSuccess { toast("Payment marked as ${if (approve) "Approved" else "Rejected"}.") }
                .onFailure { err -> toast(err.localizedMessage ?: "Could not update payment.") }
        }
    }

    // ---- Notices ----
    fun postNotice(title: String, message: String, category: String, isPinned: Boolean) {
        if (title.trim().length < 2 || message.trim().length < 4) {
            toast("Enter both a notice title and message.")
            return
        }
        viewModelScope.launch {
            repo.postNotice(title, message, category, isPinned)
                .onSuccess { toast("Notice broadcast live to all students!") }
                .onFailure { err -> toast(err.localizedMessage ?: "Could not post notice.") }
        }
    }

    fun publishAiDraftAsNotice(message: String) {
        val clean = message.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            repo.postNotice(
                title = "Library Announcement",
                message = clean,
                category = "General",
                pinned = true
            ).onSuccess {
                toast("Posted live to Student Notice Board!")
            }.onFailure { err ->
                toast(err.localizedMessage ?: "Could not publish notice.")
            }
        }
    }

    fun toggleNoticePin(notice: NoticeEntity) {
        viewModelScope.launch {
            repo.toggleNoticePin(notice.id, !notice.isPinned)
                .onSuccess { toast(if (notice.isPinned) "Notice unpinned." else "Notice pinned to top.") }
                .onFailure { err -> toast(err.localizedMessage ?: "Could not update notice.") }
        }
    }

    fun deleteNotice(id: String) {
        viewModelScope.launch {
            repo.deleteNotice(id)
                .onSuccess { toast("Notice removed.") }
                .onFailure { err -> toast(err.localizedMessage ?: "Could not delete notice.") }
        }
    }

    // ---- Location Geofence ----
    fun startLocationTracking() {
        stopLocationTracking()
        locationLoopJob = viewModelScope.launch {
            while (isActive) {
                checkStudentLocation(manual = false)
                delay(LibraryDefaults.LOCATION_REFRESH_MS)
            }
        }
    }

    fun stopLocationTracking() {
        locationLoopJob?.cancel()
        locationLoopJob = null
        _uiState.update { it.copy(isLocationChecking = false) }
    }

    fun checkStudentLocation(manual: Boolean = true, source: String = "GPS") {
        val student = _uiState.value.currentStudent ?: return
        if (_uiState.value.isLocationChecking) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLocationChecking = true) }
            val result = LocationHelper.checkLibraryDistance(application)
            val prev = student.locationStatus
            val now = System.currentTimeMillis()
            val newStatus: String
            val newDistance: Int?
            val newError: String
            when (result) {
                is LocationCheckResult.Verified -> {
                    newStatus = if (result.isInsideLibrary) "Active" else "Inactive"
                    newDistance = result.distanceMeters
                    newError = ""
                }
                is LocationCheckResult.Unavailable -> {
                    newStatus = "Inactive"
                    newDistance = null
                    newError = result.reason
                }
            }
            repo.updateStudentLocation(
                uid = student.id,
                seatNo = student.seat,
                status = newStatus,
                distanceMeters = newDistance,
                error = newError,
                timestampMillis = now
            )
            if (manual || newStatus != prev) {
                repo.addAttendanceLog(
                    uid = student.id,
                    studentCode = student.id.takeLast(6).uppercase(Locale.ROOT),
                    studentName = student.name,
                    status = newStatus,
                    distanceMeters = newDistance,
                    source = source
                )
            }
            _uiState.update { it.copy(isLocationChecking = false) }

            if (manual || newStatus != prev) {
                val msg = when (result) {
                    is LocationCheckResult.Verified -> {
                        if (result.isInsideLibrary) {
                            "Verified inside library (${result.distanceMeters}m) · Active"
                        } else {
                            "Outside range (${result.distanceMeters}m > ${LibraryDefaults.ALLOWED_DISTANCE_METERS}m) · Inactive"
                        }
                    }
                    is LocationCheckResult.Unavailable -> result.reason
                }
                toast(msg)
            }
        }
    }

    fun handleQrCheckIn(code: String) {
        val clean = code.trim().uppercase(Locale.ROOT)
        if (clean.isEmpty()) {
            toast("Enter the library entrance QR code (e.g. SBBL-IN).")
            return
        }
        toast("QR Check-in ($clean) recorded. Verifying GPS...")
        checkStudentLocation(manual = true, source = "QR")
    }

    // ---- Student AI Study Mentor (Firebase AI Logic) ----
    fun attachMentorImage(bitmap: Bitmap?) {
        _uiState.update { it.copy(pendingMentorImage = bitmap) }
    }

    fun resetMentorChat() {
        mentorHistory.clear()
        _uiState.update {
            it.copy(
                mentorMessages = emptyList(),
                mentorStreamingText = "",
                mentorStreamingModel = "",
                pendingMentorImage = null
            )
        }
    }

    fun sendMentorPreset(kind: String) {
        val exam = _uiState.value.currentStudent?.exam?.ifBlank { "Competitive Exams" } ?: "Competitive Exams"
        val prompt = when (kind) {
            "plan" -> "Make a focused 4-hour library study plan for today for $exam."
            "quiz" -> "Give me a 5-question practice quiz for $exam with answers at the bottom."
            else -> "Explain the most important high-weightage topics to revise first for $exam in Hinglish."
        }
        sendMentorPrompt(prompt)
    }

    fun sendMentorPrompt(rawText: String) {
        val state = _uiState.value
        if (state.isMentorBusy) return
        val attached = state.pendingMentorImage
        val promptText = rawText.trim().ifEmpty {
            if (attached != null) "Please solve and explain the question shown in this image step by step."
            else ""
        }
        if (promptText.isEmpty()) {
            toast("Type a question or attach a photo first.")
            return
        }

        val student = state.currentStudent
        val studentLabel = student?.let { "${it.name} (${it.id})" } ?: "Guest Student"
        val examLabel = student?.exam?.ifBlank { "Competitive Exams" } ?: "Competitive Exams"

        _uiState.update {
            it.copy(
                mentorMessages = it.mentorMessages + MentorChatMessage(
                    isUser = true,
                    text = promptText,
                    imageBitmap = attached
                ),
                pendingMentorImage = null,
                isMentorBusy = true,
                mentorStreamingText = "",
                mentorStreamingModel = ""
            )
        }

        viewModelScope.launch {
            try {
                val reply = aiService.streamMentorChat(
                    studentName = studentLabel,
                    examLabel = examLabel,
                    history = mentorHistory.toList(),
                    promptText = promptText,
                    attachedImage = attached
                ) { partial, modelName ->
                    _uiState.update {
                        it.copy(mentorStreamingText = partial, mentorStreamingModel = modelName)
                    }
                }
                if (reply.text.isNotBlank()) {
                    mentorHistory.add(content("user") {
                        if (attached != null) image(attached)
                        text(promptText)
                    })
                    mentorHistory.add(content("model") { text(reply.text) })
                    _uiState.update {
                        it.copy(
                            mentorMessages = it.mentorMessages + MentorChatMessage(
                                isUser = false,
                                text = reply.text,
                                modelName = reply.modelName
                            ),
                            isMentorBusy = false,
                            mentorStreamingText = ""
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            mentorMessages = it.mentorMessages + MentorChatMessage(
                                isUser = false,
                                text = "Gemini returned an empty response. Please try again.",
                                modelName = reply.modelName,
                                isError = true
                            ),
                            isMentorBusy = false,
                            mentorStreamingText = ""
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Mentor chat timed out", e)
                _uiState.update {
                    it.copy(
                        mentorMessages = it.mentorMessages + MentorChatMessage(
                            isUser = false,
                            text = "Request timed out. Please check your connection and try again.",
                            modelName = "Timeout",
                            isError = true
                        ),
                        isMentorBusy = false,
                        mentorStreamingText = ""
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Mentor chat failed", e)
                _uiState.update {
                    it.copy(
                        mentorMessages = it.mentorMessages + MentorChatMessage(
                            isUser = false,
                            text = e.localizedMessage ?: "Could not reach Gemini AI right now.",
                            modelName = "Error",
                            isError = true
                        ),
                        isMentorBusy = false,
                        mentorStreamingText = ""
                    )
                }
            }
        }
    }

    // ---- Admin AI Desk (Firebase AI Logic) ----
    fun runAdminAiDraft(kind: String, customPrompt: String = "") {
        val state = _uiState.value
        if (state.isAdminAiBusy) return
        val cfg = state.config
        val active = state.activeStudents
        val occupied = state.occupiedSeatsCount
        val free = LibraryDefaults.TOTAL_SEATS - occupied
        val due = state.totalOutstandingDues
        val roster = active.take(12).joinToString("; ") {
            "${it.name.substringBefore(" ")} (${it.id}, Seat ${it.seat ?: "None"}, ₹${it.amountDue(cfg.monthlyFee)})"
        }.ifEmpty { "No active students added yet" }

        val prompt = when (kind) {
            "reminder_hinglish" ->
                "Write a short, polite WhatsApp fee reminder message in natural Hinglish from ${cfg.libraryName} (UPI: ${cfg.upiId}, monthly fee ₹${cfg.monthlyFee}). Include placeholders [Name] and [Amount]."
            "reminder_english" ->
                "Write a concise, polite WhatsApp fee reminder message in English from ${cfg.libraryName} (UPI: ${cfg.upiId}, monthly fee ₹${cfg.monthlyFee}). Include [Name], [Seat], and [Amount]."
            "notice" ->
                "Write a crisp library notice board / WhatsApp group announcement for ${cfg.libraryName} (${cfg.openTime} to ${cfg.closeTime}) reminding students about silent study, keeping seats clean, and scanning the entrance QR code."
            "summary" ->
                "Give a concise 4-bullet operational summary and suggested next action for ${cfg.libraryName} based on live stats: Active students=${active.size}, Occupied seats=$occupied/80, Free seats=$free, Collected=₹${state.collectedRevenue}, Pending approvals=${state.pendingPaymentsCount}, Outstanding dues=₹$due. Sample roster: $roster"
            else -> customPrompt.trim()
        }
        if (prompt.isEmpty()) {
            toast("Enter a prompt or tap a quick draft button.")
            return
        }

        _uiState.update {
            it.copy(isAdminAiBusy = true, adminAiDraft = "", adminAiError = null)
        }
        viewModelScope.launch {
            try {
                val reply = aiService.streamAdminDraft(prompt) { partial, modelName ->
                    _uiState.update { it.copy(adminAiDraft = partial, adminAiModel = modelName) }
                }
                _uiState.update {
                    it.copy(
                        adminAiDraft = reply.text.ifBlank { "No output returned." },
                        adminAiModel = reply.modelName,
                        isAdminAiBusy = false
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Admin AI draft timed out", e)
                _uiState.update {
                    it.copy(
                        isAdminAiBusy = false,
                        adminAiError = "Generation timed out. Please try again."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Admin AI draft failed", e)
                _uiState.update {
                    it.copy(
                        isAdminAiBusy = false,
                        adminAiError = e.localizedMessage ?: "Failed to generate draft."
                    )
                }
            }
        }
    }

    override fun onCleared() {
        stopLocationTracking()
        super.onCleared()
    }
}
