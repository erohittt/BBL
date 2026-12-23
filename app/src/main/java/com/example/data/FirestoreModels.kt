package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val BOOTSTRAPPED_ADMIN_EMAIL = "rohitprajspati4@gmail.com"

@Keep
@IgnoreExtraProperties
data class FsLibraryConfig(
    @DocumentId val id: String = "",
    val libraryName: String = LibraryDefaults.DEFAULT_NAME,
    val openTime: String = LibraryDefaults.DEFAULT_OPEN_TIME,
    val closeTime: String = LibraryDefaults.DEFAULT_CLOSE_TIME,
    val upiId: String = LibraryDefaults.DEFAULT_UPI_ID,
    val monthlyFee: Long = LibraryDefaults.DEFAULT_MONTHLY_FEE.toLong(),
    val studentSequence: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toEntity(): LibraryConfigEntity = LibraryConfigEntity(
        id = 1,
        adminId = BOOTSTRAPPED_ADMIN_EMAIL,
        adminPasswordHash = "",
        libraryName = libraryName.ifBlank { LibraryDefaults.DEFAULT_NAME },
        openTime = openTime.ifBlank { LibraryDefaults.DEFAULT_OPEN_TIME },
        closeTime = closeTime.ifBlank { LibraryDefaults.DEFAULT_CLOSE_TIME },
        upiId = upiId.ifBlank { LibraryDefaults.DEFAULT_UPI_ID },
        monthlyFee = monthlyFee.toInt().coerceAtLeast(1),
        studentSequence = studentSequence.toInt().coerceAtLeast(0)
    )
}

@Keep
@IgnoreExtraProperties
data class FsSeatSlot(
    @DocumentId val id: String = "",
    val seatNumber: Long = 0L,
    val occupied: Boolean = false,
    val ownerUid: String = "",
    val inside: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val seatInt: Int
        get() = seatNumber.toInt().takeIf { it in 1..LibraryDefaults.TOTAL_SEATS }
            ?: id.toIntOrNull()?.takeIf { it in 1..LibraryDefaults.TOTAL_SEATS }
            ?: 0
}

@Keep
@IgnoreExtraProperties
data class FsStudentProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val studentId: String = "",
    val name: String = "",
    val phone: String = "",
    val aadhaar: String = "",
    val dob: String = "",
    val address: String = "",
    val guardian: String = "",
    val guardianPhone: String = "",
    val exam: String = "",
    val seat: Long? = null,
    val discount: Long = 0L,
    val active: Boolean = true,
    val role: String = "student",
    val locationStatus: String = "Inactive",
    val lastDistanceMeters: Long? = null,
    val locationError: String = "",
    val lastLocationAtMillis: Long? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toEntity(): StudentEntity = StudentEntity(
        id = uid.ifBlank { id },
        name = name,
        phone = phone,
        aadhaar = aadhaar,
        photoPath = "",
        dob = dob,
        address = address,
        guardian = guardian,
        guardianPhone = guardianPhone,
        exam = exam,
        seat = seat?.toInt()?.takeIf { it in 1..LibraryDefaults.TOTAL_SEATS },
        discount = discount.toInt().coerceAtLeast(0),
        active = active,
        locationStatus = if (locationStatus == "Active") "Active" else "Inactive",
        lastDistanceMeters = lastDistanceMeters?.toInt(),
        locationError = locationError,
        lastLocationAtMillis = lastLocationAtMillis,
        tempPasswordHash = "",
        passwordHash = "",
        mustChangePassword = false,
        joinedAtMillis = createdAt?.toDate()?.time ?: System.currentTimeMillis()
    )
}

@Keep
@IgnoreExtraProperties
data class FsStudentInvite(
    @DocumentId val id: String = "",
    val email: String = "",
    val studentId: String = "",
    val name: String = "",
    val phone: String = "",
    val aadhaar: String = "",
    val dob: String = "",
    val address: String = "",
    val guardian: String = "",
    val guardianPhone: String = "",
    val exam: String = "",
    val seat: Long? = null,
    val discount: Long = 0L,
    val claimed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsPaymentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val amount: Long = 0L,
    val reference: String = "",
    val note: String = "",
    val status: String = "Pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val reviewedAt: Timestamp? = null
) {
    fun toEntity(): PaymentEntity = PaymentEntity(
        id = id,
        studentId = userId,
        studentName = studentName,
        amount = amount.toInt().coerceAtLeast(0),
        reference = reference,
        note = note,
        status = when (status) {
            "Approved" -> "Approved"
            "Rejected" -> "Rejected"
            else -> "Pending"
        },
        submittedAtMillis = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
        reviewedAtMillis = reviewedAt?.toDate()?.time
    )
}

@Keep
@IgnoreExtraProperties
data class FsNoticeItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = "General",
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toEntity(): NoticeEntity = NoticeEntity(
        id = id,
        title = title,
        message = message,
        category = category.ifBlank { "General" },
        isPinned = pinned,
        createdAtMillis = createdAt?.toDate()?.time ?: System.currentTimeMillis()
    )
}

@Keep
@IgnoreExtraProperties
data class FsAttendanceLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val status: String = "Inactive",
    val distanceMeters: Long? = null,
    val source: String = "GPS",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toEntity(): AttendanceLogEntity = AttendanceLogEntity(
        id = id,
        studentId = userId,
        studentName = studentName,
        status = if (status == "Active") "Active" else "Inactive",
        distanceMeters = distanceMeters?.toInt(),
        source = if (source == "QR") "QR" else "GPS",
        timestampMillis = createdAt?.toDate()?.time ?: System.currentTimeMillis()
    )
}
