package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.security.MessageDigest
import kotlin.math.max

object LibraryDefaults {
    const val DEFAULT_NAME = "Shree Bake Bihari Library"
    const val DEFAULT_ADDRESS = "HR73+3V6, Ambedkar Nagar, Bhind, Madhya Pradesh 477001"
    const val DEFAULT_OPEN_TIME = "6:00 AM"
    const val DEFAULT_CLOSE_TIME = "10:00 PM"
    const val DEFAULT_UPI_ID = "9926229607@ybl"
    const val DEFAULT_MONTHLY_FEE = 500
    const val TOTAL_SEATS = 80

    const val LIBRARY_LAT = 26.563462
    const val LIBRARY_LON = 78.807245
    const val ALLOWED_DISTANCE_METERS = 100
    const val LOCATION_REFRESH_MS = 90_000L

    const val DEFAULT_ADMIN_ID = "MOHIT444"
    const val DEFAULT_ADMIN_PASS = "SBBL@1137"

    fun sha256(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("sbbl_salt_v1:$raw".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}

@Entity(tableName = "library_config")
data class LibraryConfigEntity(
    @PrimaryKey val id: Int = 1,
    val adminId: String = LibraryDefaults.DEFAULT_ADMIN_ID,
    val adminPasswordHash: String = LibraryDefaults.sha256(LibraryDefaults.DEFAULT_ADMIN_PASS),
    val libraryName: String = LibraryDefaults.DEFAULT_NAME,
    val openTime: String = LibraryDefaults.DEFAULT_OPEN_TIME,
    val closeTime: String = LibraryDefaults.DEFAULT_CLOSE_TIME,
    val upiId: String = LibraryDefaults.DEFAULT_UPI_ID,
    val monthlyFee: Int = LibraryDefaults.DEFAULT_MONTHLY_FEE,
    val studentSequence: Int = 0
)

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val aadhaar: String = "",
    val photoPath: String = "",
    val dob: String = "",
    val address: String = "",
    val guardian: String = "",
    val guardianPhone: String = "",
    val exam: String = "",
    val seat: Int? = null,
    val discount: Int = 0,
    val active: Boolean = true,
    val locationStatus: String = "Inactive",
    val lastDistanceMeters: Int? = null,
    val locationError: String = "",
    val lastLocationAtMillis: Long? = null,
    val tempPasswordHash: String = "",
    val passwordHash: String = "",
    val mustChangePassword: Boolean = true,
    val joinedAtMillis: Long = System.currentTimeMillis()
) {
    val isLocationActive: Boolean
        get() = active && locationStatus == "Active"

    fun amountDue(monthlyFee: Int): Int = max(0, monthlyFee - discount)

    val initials: String
        get() = name.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "ST" }
}

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val studentName: String,
    val amount: Int,
    val reference: String,
    val note: String = "",
    val status: String = "Pending", // Pending, Approved, Rejected
    val submittedAtMillis: Long = System.currentTimeMillis(),
    val reviewedAtMillis: Long? = null
)

@Entity(tableName = "notices")
data class NoticeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val category: String = "General", // General, Fees, Timing, Discipline
    val isPinned: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "attendance_logs")
data class AttendanceLogEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val studentName: String,
    val status: String, // Active, Inactive
    val distanceMeters: Int? = null,
    val source: String = "GPS", // GPS, QR
    val timestampMillis: Long = System.currentTimeMillis()
)
