package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryDao {
    @Query("SELECT * FROM library_config WHERE id = 1")
    fun observeConfig(): Flow<LibraryConfigEntity?>

    @Query("SELECT * FROM library_config WHERE id = 1")
    suspend fun getConfig(): LibraryConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(config: LibraryConfigEntity)

    @Query("SELECT * FROM students ORDER BY joinedAtMillis DESC")
    fun observeStudents(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE id = :id")
    suspend fun getStudentById(id: String): StudentEntity?

    @Query("SELECT * FROM students WHERE UPPER(id) = UPPER(:identifier) OR (phone != '' AND phone = :identifier) LIMIT 1")
    suspend fun findStudentByIdentifier(identifier: String): StudentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudent(student: StudentEntity)

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Query(
        "UPDATE students SET passwordHash = :passwordHash, tempPasswordHash = :tempPasswordHash, mustChangePassword = :mustChangePassword WHERE id = :id"
    )
    suspend fun updateStudentPassword(
        id: String,
        passwordHash: String,
        tempPasswordHash: String,
        mustChangePassword: Boolean
    )

    @Query(
        "UPDATE students SET locationStatus = :locationStatus, lastDistanceMeters = :lastDistanceMeters, locationError = :locationError, lastLocationAtMillis = :lastLocationAtMillis WHERE id = :id"
    )
    suspend fun updateStudentLocation(
        id: String,
        locationStatus: String,
        lastDistanceMeters: Int?,
        locationError: String,
        lastLocationAtMillis: Long?
    )

    @Query("UPDATE students SET seat = :seat WHERE id = :id")
    suspend fun updateStudentSeat(id: String, seat: Int?)

    @Query("UPDATE students SET active = :active, locationStatus = :locationStatus WHERE id = :id")
    suspend fun updateStudentActive(id: String, active: Boolean, locationStatus: String)

    @Query(
        "UPDATE students SET name = :name, phone = :phone, exam = :exam, guardian = :guardian, guardianPhone = :guardianPhone, address = :address, seat = :seat, discount = :discount WHERE id = :id"
    )
    suspend fun updateStudentProfile(
        id: String,
        name: String,
        phone: String,
        exam: String,
        guardian: String,
        guardianPhone: String,
        address: String,
        seat: Int?,
        discount: Int
    )

    @Query("DELETE FROM students WHERE id = :id")
    suspend fun deleteStudentById(id: String)

    @Query("SELECT * FROM payments ORDER BY submittedAtMillis DESC")
    fun observePayments(): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPayment(payment: PaymentEntity)

    @Query("UPDATE payments SET status = :status, reviewedAtMillis = :reviewedAt WHERE id = :id")
    suspend fun updatePaymentStatus(id: String, status: String, reviewedAt: Long)

    @Query("DELETE FROM payments WHERE studentId = :studentId")
    suspend fun deletePaymentsForStudent(studentId: String)

    // ---- Notices ----
    @Query("SELECT * FROM notices ORDER BY isPinned DESC, createdAtMillis DESC")
    fun observeNotices(): Flow<List<NoticeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotice(notice: NoticeEntity)

    @Query("UPDATE notices SET isPinned = :isPinned WHERE id = :id")
    suspend fun updateNoticePin(id: String, isPinned: Boolean)

    @Query("DELETE FROM notices WHERE id = :id")
    suspend fun deleteNoticeById(id: String)

    // ---- Attendance Logs ----
    @Query("SELECT * FROM attendance_logs ORDER BY timestampMillis DESC LIMIT 120")
    fun observeAttendanceLogs(): Flow<List<AttendanceLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceLog(log: AttendanceLogEntity)

    @Query("DELETE FROM attendance_logs WHERE studentId = :studentId")
    suspend fun deleteAttendanceLogsForStudent(studentId: String)
}
