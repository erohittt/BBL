package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.SecureRandom
import kotlin.math.min

class LibraryRepository(
    private val context: Context,
    private val dao: LibraryDao
) {
    private val random = SecureRandom()

    val configFlow: Flow<LibraryConfigEntity> = dao.observeConfig()
        .map { it ?: LibraryConfigEntity() }

    val studentsFlow: Flow<List<StudentEntity>> = dao.observeStudents()

    val paymentsFlow: Flow<List<PaymentEntity>> = dao.observePayments()

    val noticesFlow: Flow<List<NoticeEntity>> = dao.observeNotices()

    val attendanceLogsFlow: Flow<List<AttendanceLogEntity>> = dao.observeAttendanceLogs()

    suspend fun ensureInitialized() {
        if (dao.getConfig() == null) {
            dao.upsertConfig(LibraryConfigEntity())
        }
    }

    suspend fun saveConfig(config: LibraryConfigEntity) {
        dao.upsertConfig(config)
    }

    suspend fun getConfig(): LibraryConfigEntity {
        return dao.getConfig() ?: LibraryConfigEntity().also { dao.upsertConfig(it) }
    }

    fun generateTempPassword(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString(8) {
            repeat(8) {
                append(chars[random.nextInt(chars.length)])
            }
        }
    }

    suspend fun createStudent(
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
        discount: Int
    ): Pair<StudentEntity, String> {
        val config = getConfig()
        val nextSeq = config.studentSequence + 1
        val id = "SBL" + nextSeq.toString().padStart(4, '0')
        val tempPassword = generateTempPassword()

        val student = StudentEntity(
            id = id,
            name = name.trim(),
            phone = phone.trim(),
            aadhaar = aadhaar.trim(),
            photoPath = photoPath,
            dob = dob.trim(),
            address = address.trim(),
            guardian = guardian.trim(),
            guardianPhone = guardianPhone.trim(),
            exam = exam.trim(),
            seat = seat,
            discount = discount.coerceIn(0, config.monthlyFee),
            active = true,
            locationStatus = "Inactive",
            tempPasswordHash = LibraryDefaults.sha256(tempPassword.uppercase()),
            passwordHash = "",
            mustChangePassword = true,
            joinedAtMillis = System.currentTimeMillis()
        )
        dao.upsertConfig(config.copy(studentSequence = nextSeq))
        dao.upsertStudent(student)
        return student to tempPassword
    }

    suspend fun updateStudent(student: StudentEntity) {
        dao.updateStudent(student)
    }

    suspend fun getStudentById(id: String): StudentEntity? = dao.getStudentById(id)

    suspend fun findStudentByIdentifier(identifier: String): StudentEntity? =
        dao.findStudentByIdentifier(identifier)

    suspend fun setStudentCustomPassword(id: String, passwordHash: String) {
        dao.updateStudentPassword(
            id = id,
            passwordHash = passwordHash,
            tempPasswordHash = "",
            mustChangePassword = false
        )
    }

    suspend fun updateStudentLocation(
        id: String,
        locationStatus: String,
        lastDistanceMeters: Int?,
        locationError: String,
        lastLocationAtMillis: Long?
    ) {
        dao.updateStudentLocation(
            id = id,
            locationStatus = locationStatus,
            lastDistanceMeters = lastDistanceMeters,
            locationError = locationError,
            lastLocationAtMillis = lastLocationAtMillis
        )
    }

    suspend fun updateStudentSeat(id: String, seat: Int?) {
        dao.updateStudentSeat(id, seat)
    }

    suspend fun updateStudentActive(id: String, active: Boolean, locationStatus: String) {
        dao.updateStudentActive(id, active, locationStatus)
    }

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
    ) {
        dao.updateStudentProfile(
            id = id,
            name = name,
            phone = phone,
            exam = exam,
            guardian = guardian,
            guardianPhone = guardianPhone,
            address = address,
            seat = seat,
            discount = discount
        )
    }

    suspend fun resetStudentPassword(student: StudentEntity): String {
        val tempPassword = generateTempPassword()
        dao.updateStudentPassword(
            id = student.id,
            passwordHash = "",
            tempPasswordHash = LibraryDefaults.sha256(tempPassword.uppercase()),
            mustChangePassword = true
        )
        return tempPassword
    }

    suspend fun deleteStudent(id: String) {
        val student = dao.getStudentById(id)
        if (student != null && student.photoPath.isNotBlank()) {
            withContext(Dispatchers.IO) {
                runCatching { File(student.photoPath).delete() }
            }
        }
        dao.deletePaymentsForStudent(id)
        dao.deleteAttendanceLogsForStudent(id)
        dao.deleteStudentById(id)
    }

    suspend fun submitPayment(student: StudentEntity, amount: Int, reference: String, note: String) {
        val payment = PaymentEntity(
            id = "PAY${System.currentTimeMillis()}",
            studentId = student.id,
            studentName = student.name,
            amount = amount,
            reference = reference.trim(),
            note = note.trim(),
            status = "Pending",
            submittedAtMillis = System.currentTimeMillis()
        )
        dao.upsertPayment(payment)
    }

    suspend fun recordCashPayment(student: StudentEntity, amount: Int, mode: String, note: String) {
        val now = System.currentTimeMillis()
        val payment = PaymentEntity(
            id = "PAY$now",
            studentId = student.id,
            studentName = student.name,
            amount = amount,
            reference = "${mode.uppercase()}-${now.toString().takeLast(6)}",
            note = note.trim().ifEmpty { "Recorded by admin ($mode)" },
            status = "Approved",
            submittedAtMillis = now,
            reviewedAtMillis = now
        )
        dao.upsertPayment(payment)
    }

    suspend fun updatePaymentStatus(paymentId: String, status: String) {
        dao.updatePaymentStatus(paymentId, status, System.currentTimeMillis())
    }

    suspend fun postNotice(title: String, message: String, category: String, isPinned: Boolean) {
        val notice = NoticeEntity(
            id = "NTC${System.currentTimeMillis()}",
            title = title.trim(),
            message = message.trim(),
            category = category.ifBlank { "General" },
            isPinned = isPinned,
            createdAtMillis = System.currentTimeMillis()
        )
        dao.upsertNotice(notice)
    }

    suspend fun toggleNoticePin(notice: NoticeEntity) {
        dao.updateNoticePin(notice.id, !notice.isPinned)
    }

    suspend fun deleteNotice(id: String) {
        dao.deleteNoticeById(id)
    }

    suspend fun recordAttendanceLog(
        student: StudentEntity,
        status: String,
        distanceMeters: Int?,
        source: String
    ) {
        val now = System.currentTimeMillis()
        dao.insertAttendanceLog(
            AttendanceLogEntity(
                id = "ATT$now-${student.id}",
                studentId = student.id,
                studentName = student.name,
                status = status,
                distanceMeters = distanceMeters,
                source = source,
                timestampMillis = now
            )
        )
    }

    suspend fun saveStudentPhoto(bitmap: Bitmap): String = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "student_photos").apply { mkdirs() }
        val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
        val cropped = centerCropSquare(bitmap, 280)
        FileOutputStream(file).use { out ->
            cropped.compress(Bitmap.CompressFormat.JPEG, 78, out)
        }
        file.absolutePath
    }

    suspend fun decodeScaledBitmap(uri: Uri, maxSide: Int = 1024): Bitmap? =
        withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val raw = BitmapFactory.decodeStream(stream) ?: return@use null
                    val scale = min(1f, maxSide.toFloat() / maxOf(raw.width, raw.height).coerceAtLeast(1))
                    if (scale < 1f) {
                        Bitmap.createScaledBitmap(
                            raw,
                            (raw.width * scale).toInt().coerceAtLeast(1),
                            (raw.height * scale).toInt().coerceAtLeast(1),
                            true
                        )
                    } else {
                        raw
                    }
                }
            }.getOrNull()
        }

    private fun centerCropSquare(source: Bitmap, targetSize: Int): Bitmap {
        val cropSize = min(source.width, source.height)
        val x = (source.width - cropSize) / 2
        val y = (source.height - cropSize) / 2
        val square = Bitmap.createBitmap(source, x, y, cropSize, cropSize)
        return Bitmap.createScaledBitmap(square, targetSize, targetSize, true)
    }
}
