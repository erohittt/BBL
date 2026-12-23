package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale

class FirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to access cloud data.")

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "doc_${System.currentTimeMillis()}" }

    suspend fun checkIsAdmin(uid: String, email: String?, emailVerified: Boolean): Boolean {
        if (emailVerified && email?.lowercase(Locale.ROOT) == BOOTSTRAPPED_ADMIN_EMAIL) {
            return true
        }
        return try {
            val snap = db.collection("admins").document(uid).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/$uid")
            false
        }
    }

    // ---- Realtime Streams (First-Party snapshots() Flows with ESTIMATE timestamps) ----

    fun observeConfig(): Flow<FsLibraryConfig> = flow {
        val uid = requireUserId()
        val path = "config/library"
        emitAll(
            db.collection("config").document("library")
                .snapshots()
                .map { snap ->
                    snap.toObject(FsLibraryConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: FsLibraryConfig()
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeSeats(): Flow<List<FsSeatSlot>> = flow {
        val uid = requireUserId()
        val path = "seats"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FsSeatSlot::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.seatInt in 1..LibraryDefaults.TOTAL_SEATS }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeMyProfile(uid: String): Flow<FsStudentProfile?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(FsStudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeAllStudents(): Flow<List<FsStudentProfile>> = flow {
        val uid = requireUserId()
        val path = "users"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FsStudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.role != "admin" }
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeInvites(): Flow<List<FsStudentInvite>> = flow {
        val uid = requireUserId()
        val path = "invites"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FsStudentInvite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeMyPayments(uid: String): Flow<List<FsPaymentRecord>> = flow {
        val path = "payments"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FsPaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeAllPayments(): Flow<List<FsPaymentRecord>> = flow {
        val uid = requireUserId()
        val path = "payments"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FsPaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeNotices(): Flow<List<FsNoticeItem>> = flow {
        val uid = requireUserId()
        val path = "notices"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FsNoticeItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<FsNoticeItem> { it.pinned }
                                .thenByDescending { it.createdAt?.toDate()?.time ?: 0L }
                        )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeMyAttendanceLogs(uid: String): Flow<List<FsAttendanceLog>> = flow {
        val path = "attendance_logs"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FsAttendanceLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                        .take(120)
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeAllAttendanceLogs(): Flow<List<FsAttendanceLog>> = flow {
        val uid = requireUserId()
        val path = "attendance_logs"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FsAttendanceLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                        .take(120)
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    private fun logStreamError(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception) ?: return
        if (auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    // ---- Config (Admin) ----

    suspend fun ensureConfigSeeded(existing: FsLibraryConfig? = null): Result<Unit> = runCatching {
        val ref = db.collection("config").document("library")
        val snap = ref.get().await()
        if (!snap.exists()) {
            val base = existing ?: FsLibraryConfig()
            val payload = mapOf(
                "libraryName" to base.libraryName.ifBlank { LibraryDefaults.DEFAULT_NAME },
                "openTime" to base.openTime.ifBlank { LibraryDefaults.DEFAULT_OPEN_TIME },
                "closeTime" to base.closeTime.ifBlank { LibraryDefaults.DEFAULT_CLOSE_TIME },
                "upiId" to base.upiId.ifBlank { LibraryDefaults.DEFAULT_UPI_ID },
                "monthlyFee" to base.monthlyFee.coerceAtLeast(1L),
                "studentSequence" to base.studentSequence.coerceAtLeast(0L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
        }
    }.onFailure { e ->
        if (e is CancellationException) throw e
        handleFirestoreError(e, OperationType.WRITE, "config/library")
    }

    suspend fun saveConfig(
        libraryName: String,
        openTime: String,
        closeTime: String,
        upiId: String,
        monthlyFee: Int,
        studentSequence: Int
    ): Result<Unit> = try {
        requireUserId()
        val ref = db.collection("config").document("library")
        val payload = mapOf(
            "libraryName" to libraryName.trim().ifEmpty { LibraryDefaults.DEFAULT_NAME }.take(120),
            "openTime" to openTime.trim().ifEmpty { LibraryDefaults.DEFAULT_OPEN_TIME }.take(40),
            "closeTime" to closeTime.trim().ifEmpty { LibraryDefaults.DEFAULT_CLOSE_TIME }.take(40),
            "upiId" to upiId.trim().ifEmpty { LibraryDefaults.DEFAULT_UPI_ID }.take(120),
            "monthlyFee" to monthlyFee.coerceIn(1, 100000).toLong(),
            "studentSequence" to studentSequence.coerceIn(0, 1000000).toLong(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        ref.set(payload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "config/library")
        Result.failure(e)
    }

    // ---- Invites (Admin pre-registration by email) ----

    suspend fun findInviteForVerifiedEmail(email: String): FsStudentInvite? {
        val clean = email.trim().lowercase(Locale.ROOT)
        if (clean.isEmpty()) return null
        return try {
            val snap = db.collection("invites")
                .whereEqualTo("email", clean)
                .get()
                .await()
            snap.toObjects(FsStudentInvite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .firstOrNull { !it.claimed }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "invites")
            null
        }
    }

    suspend fun createInvite(
        email: String,
        name: String,
        phone: String,
        aadhaar: String,
        dob: String,
        address: String,
        guardian: String,
        guardianPhone: String,
        exam: String,
        seat: Int?,
        discount: Int,
        studentSequence: Int
    ): Result<FsStudentInvite> = try {
        requireUserId()
        val nextSeq = studentSequence + 1
        val code = "SBL" + nextSeq.toString().padStart(4, '0')
        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        val inviteId = sanitizeId("inv_${System.currentTimeMillis()}_$nextSeq")
        val payload = buildMap<String, Any> {
            put("email", cleanEmail)
            put("studentId", code)
            put("name", name.trim().take(120))
            put("phone", phone.trim().take(20))
            if (aadhaar.isNotBlank()) put("aadhaar", aadhaar.trim().take(20))
            if (dob.isNotBlank()) put("dob", dob.trim().take(30))
            if (address.isNotBlank()) put("address", address.trim().take(300))
            if (guardian.isNotBlank()) put("guardian", guardian.trim().take(120))
            if (guardianPhone.isNotBlank()) put("guardianPhone", guardianPhone.trim().take(20))
            if (exam.isNotBlank()) put("exam", exam.trim().take(100))
            if (seat != null && seat in 1..LibraryDefaults.TOTAL_SEATS) put("seat", seat.toLong())
            put("discount", discount.coerceIn(0, 100000).toLong())
            put("claimed", false)
            put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
        }
        db.collection("invites").document(inviteId).set(payload).await()
        db.collection("config").document("library").update(
            mapOf("studentSequence" to nextSeq.toLong(), "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        Result.success(
            FsStudentInvite(
                id = inviteId,
                email = cleanEmail,
                studentId = code,
                name = name.trim(),
                phone = phone.trim(),
                seat = seat?.toLong(),
                discount = discount.toLong()
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "invites")
        Result.failure(e)
    }

    suspend fun deleteInvite(inviteId: String): Result<Unit> = try {
        requireUserId()
        db.collection("invites").document(inviteId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "invites/$inviteId")
        Result.failure(e)
    }

    // ---- Student Onboarding & Profile ----

    suspend fun registerStudentProfile(
        email: String,
        name: String,
        phone: String,
        exam: String,
        guardian: String,
        guardianPhone: String,
        address: String,
        dob: String,
        aadhaar: String,
        invite: FsStudentInvite?
    ): Result<Unit> = try {
        val uid = requireUserId()
        val studentCode = invite?.studentId?.ifBlank { null }
            ?: ("SBL" + uid.takeLast(4).uppercase(Locale.ROOT))
        val docRef = db.collection("users").document(uid)
        val payload = buildMap<String, Any> {
            put("uid", uid)
            put("email", email.trim().lowercase(Locale.ROOT).take(200))
            put("studentId", studentCode.take(40))
            put("name", name.trim().take(120))
            put("phone", phone.trim().take(20))
            if (aadhaar.isNotBlank()) put("aadhaar", aadhaar.trim().take(20))
            if (dob.isNotBlank()) put("dob", dob.trim().take(30))
            if (address.isNotBlank()) put("address", address.trim().take(300))
            if (guardian.isNotBlank()) put("guardian", guardian.trim().take(120))
            if (guardianPhone.isNotBlank()) put("guardianPhone", guardianPhone.trim().take(20))
            if (exam.isNotBlank()) put("exam", exam.trim().take(100))
            put("discount", 0L)
            put("active", true)
            put("role", "student")
            put("locationStatus", "Inactive")
            put("locationError", "")
            put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
        }
        docRef.set(payload).await()
        if (invite != null && invite.id.isNotBlank()) {
            runCatching {
                db.collection("invites").document(invite.id).update(
                    mapOf("claimed" to true, "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }
            val invitedSeat = invite.seat?.toInt()?.takeIf { it in 1..LibraryDefaults.TOTAL_SEATS }
            if (invitedSeat != null) {
                claimSeatAtomic(uid, oldSeat = null, newSeat = invitedSeat)
            }
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "users/${auth.currentUser?.uid}")
        Result.failure(e)
    }

    suspend fun updateStudentProfileByAdmin(
        targetUid: String,
        oldSeat: Int?,
        newSeat: Int?,
        name: String,
        phone: String,
        exam: String,
        guardian: String,
        guardianPhone: String,
        address: String,
        discount: Int
    ): Result<Unit> = try {
        requireUserId()
        val payload = buildMap<String, Any> {
            put("name", name.trim().take(120))
            put("phone", phone.trim().take(20))
            put("exam", exam.trim().take(100))
            put("guardian", guardian.trim().take(120))
            put("guardianPhone", guardianPhone.trim().take(20))
            put("address", address.trim().take(300))
            put("discount", discount.coerceIn(0, 100000).toLong())
            if (newSeat != null && newSeat in 1..LibraryDefaults.TOTAL_SEATS) {
                put("seat", newSeat.toLong())
            } else {
                put("seat", FieldValue.delete())
            }
            put("updatedAt", FieldValue.serverTimestamp())
        }
        db.collection("users").document(targetUid).update(payload).await()
        if (oldSeat != newSeat) {
            if (oldSeat != null && oldSeat in 1..LibraryDefaults.TOTAL_SEATS) {
                val oldSeatRef = db.collection("seats").document(oldSeat.toString())
                if (oldSeatRef.get().await().exists()) {
                    oldSeatRef.update(
                        mapOf(
                            "occupied" to false,
                            "ownerUid" to "",
                            "inside" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            if (newSeat != null && newSeat in 1..LibraryDefaults.TOTAL_SEATS) {
                val newSeatRef = db.collection("seats").document(newSeat.toString())
                newSeatRef.set(
                    mapOf(
                        "seatNumber" to newSeat.toLong(),
                        "occupied" to true,
                        "ownerUid" to targetUid,
                        "inside" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "users/$targetUid")
        Result.failure(e)
    }

    suspend fun toggleStudentActive(targetUid: String, newActive: Boolean, currentStatus: String): Result<Unit> = try {
        requireUserId()
        db.collection("users").document(targetUid).update(
            mapOf(
                "active" to newActive,
                "locationStatus" to if (newActive) currentStatus else "Inactive",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "users/$targetUid")
        Result.failure(e)
    }

    suspend fun deleteStudent(targetUid: String, seatNo: Int?): Result<Unit> = try {
        requireUserId()
        if (seatNo != null && seatNo in 1..LibraryDefaults.TOTAL_SEATS) {
            val seatRef = db.collection("seats").document(seatNo.toString())
            if (seatRef.get().await().exists()) {
                seatRef.update(
                    mapOf(
                        "occupied" to false,
                        "ownerUid" to "",
                        "inside" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
        db.collection("users").document(targetUid).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "users/$targetUid")
        Result.failure(e)
    }

    // ---- Atomic 80-Seat Floor Plan Transactions (Prevents Double Booking!) ----

    suspend fun claimSeatAtomic(uid: String, oldSeat: Int?, newSeat: Int): Result<Unit> = try {
        requireUserId()
        require(newSeat in 1..LibraryDefaults.TOTAL_SEATS) { "Invalid seat number." }

        val newSeatRef = db.collection("seats").document(newSeat.toString())
        val userRef = db.collection("users").document(uid)
        val oldSeatRef = oldSeat?.takeIf { it in 1..LibraryDefaults.TOTAL_SEATS && it != newSeat }
            ?.let { db.collection("seats").document(it.toString()) }

        db.runTransaction { tx ->
            val newSnap = tx.get(newSeatRef)
            val alreadyOccupied = newSnap.exists() && newSnap.getBoolean("occupied") == true
            val currentOwner = if (newSnap.exists()) newSnap.getString("ownerUid").orEmpty() else ""
            if (alreadyOccupied && currentOwner != uid) {
                throw IllegalStateException("Seat $newSeat was just taken by another student.")
            }

            if (oldSeatRef != null) {
                val oldSnap = tx.get(oldSeatRef)
                if (oldSnap.exists() && oldSnap.getString("ownerUid") == uid) {
                    tx.update(
                        oldSeatRef,
                        mapOf(
                            "occupied" to false,
                            "ownerUid" to "",
                            "inside" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            if (newSnap.exists()) {
                tx.update(
                    newSeatRef,
                    mapOf(
                        "occupied" to true,
                        "ownerUid" to uid,
                        "inside" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                tx.set(
                    newSeatRef,
                    mapOf(
                        "seatNumber" to newSeat.toLong(),
                        "occupied" to true,
                        "ownerUid" to uid,
                        "inside" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            tx.update(
                userRef,
                mapOf(
                    "seat" to newSeat.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }.await()

        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "seats/$newSeat")
        Result.failure(e)
    }

    suspend fun releaseSeatAtomic(uid: String, seatNo: Int): Result<Unit> = try {
        requireUserId()
        require(seatNo in 1..LibraryDefaults.TOTAL_SEATS) { "Invalid seat number." }

        val seatRef = db.collection("seats").document(seatNo.toString())
        val userRef = db.collection("users").document(uid)
        db.runTransaction { tx ->
            val snap = tx.get(seatRef)
            if (snap.exists() && snap.getString("ownerUid") == uid) {
                tx.update(
                    seatRef,
                    mapOf(
                        "occupied" to false,
                        "ownerUid" to "",
                        "inside" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            tx.update(
                userRef,
                mapOf(
                    "seat" to FieldValue.delete(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }.await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "seats/$seatNo")
        Result.failure(e)
    }

    // ---- Location & Attendance Logs ----

    suspend fun updateStudentLocation(
        uid: String,
        seatNo: Int?,
        status: String,
        distanceMeters: Int?,
        error: String,
        timestampMillis: Long
    ): Result<Unit> = try {
        requireUserId()
        val payload = buildMap<String, Any> {
            put("locationStatus", if (status == "Active") "Active" else "Inactive")
            if (distanceMeters != null) {
                put("lastDistanceMeters", distanceMeters.coerceIn(0, 25_000_000).toLong())
            } else {
                put("lastDistanceMeters", FieldValue.delete())
            }
            put("locationError", error.take(300))
            put("lastLocationAtMillis", timestampMillis.coerceIn(0L, 4_102_444_800_000L))
            put("updatedAt", FieldValue.serverTimestamp())
        }
        db.collection("users").document(uid).update(payload).await()
        if (seatNo != null && seatNo in 1..LibraryDefaults.TOTAL_SEATS) {
            val seatRef = db.collection("seats").document(seatNo.toString())
            val snap = runCatching { seatRef.get().await() }.getOrNull()
            if (snap != null && snap.exists() && snap.getString("ownerUid") == uid) {
                runCatching {
                    seatRef.update(
                        mapOf(
                            "inside" to (status == "Active"),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
        Result.failure(e)
    }

    suspend fun addAttendanceLog(
        uid: String,
        studentCode: String,
        studentName: String,
        status: String,
        distanceMeters: Int?,
        source: String
    ): Result<Unit> = try {
        requireUserId()
        val logId = sanitizeId("att_${System.currentTimeMillis()}_${uid.takeLast(6)}")
        val payload = buildMap<String, Any> {
            put("userId", uid)
            put("studentId", studentCode.ifBlank { "SBL" }.take(40))
            put("studentName", studentName.ifBlank { "Student" }.take(120))
            put("status", if (status == "Active") "Active" else "Inactive")
            if (distanceMeters != null) put("distanceMeters", distanceMeters.coerceIn(0, 25_000_000).toLong())
            put("source", if (source == "QR") "QR" else "GPS")
            put("createdAt", FieldValue.serverTimestamp())
        }
        db.collection("attendance_logs").document(logId).set(payload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "attendance_logs")
        Result.failure(e)
    }

    // ---- Payments ----

    suspend fun submitStudentPayment(
        uid: String,
        studentCode: String,
        studentName: String,
        amount: Int,
        reference: String,
        note: String
    ): Result<Unit> = try {
        requireUserId()
        val payId = sanitizeId("pay_${System.currentTimeMillis()}_${uid.takeLast(5)}")
        val payload = buildMap<String, Any> {
            put("userId", uid)
            put("studentId", studentCode.ifBlank { "SBL" }.take(40))
            put("studentName", studentName.ifBlank { "Student" }.take(120))
            put("amount", amount.coerceAtLeast(1).toLong())
            put("reference", reference.trim().take(100))
            if (note.isNotBlank()) put("note", note.trim().take(300))
            put("status", "Pending")
            put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
        }
        db.collection("payments").document(payId).set(payload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "payments")
        Result.failure(e)
    }

    suspend fun recordAdminPayment(
        targetUid: String,
        studentCode: String,
        studentName: String,
        amount: Int,
        mode: String,
        note: String
    ): Result<Unit> = try {
        requireUserId()
        val now = System.currentTimeMillis()
        val payId = sanitizeId("pay_${now}_${targetUid.takeLast(5)}")
        val payload = mapOf(
            "userId" to targetUid,
            "studentId" to studentCode.ifBlank { "SBL" }.take(40),
            "studentName" to studentName.ifBlank { "Student" }.take(120),
            "amount" to amount.coerceAtLeast(1).toLong(),
            "reference" to "${mode.uppercase(Locale.ROOT)}-${now.toString().takeLast(6)}",
            "note" to note.trim().ifEmpty { "Recorded by admin ($mode)" }.take(300),
            "status" to "Approved",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
            "reviewedAt" to FieldValue.serverTimestamp()
        )
        db.collection("payments").document(payId).set(payload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "payments")
        Result.failure(e)
    }

    suspend fun reviewPayment(paymentId: String, approve: Boolean): Result<Unit> = try {
        requireUserId()
        db.collection("payments").document(paymentId).update(
            mapOf(
                "status" to if (approve) "Approved" else "Rejected",
                "reviewedAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "payments/$paymentId")
        Result.failure(e)
    }

    // ---- Notices ----

    suspend fun postNotice(
        title: String,
        message: String,
        category: String,
        pinned: Boolean
    ): Result<Unit> = try {
        requireUserId()
        val id = sanitizeId("ntc_${System.currentTimeMillis()}")
        val payload = mapOf(
            "title" to title.trim().take(150),
            "message" to message.trim().take(2000),
            "category" to category.ifBlank { "General" }.take(40),
            "pinned" to pinned,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("notices").document(id).set(payload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "notices")
        Result.failure(e)
    }

    suspend fun toggleNoticePin(noticeId: String, newPinned: Boolean): Result<Unit> = try {
        requireUserId()
        db.collection("notices").document(noticeId).update(
            mapOf(
                "pinned" to newPinned,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "notices/$noticeId")
        Result.failure(e)
    }

    suspend fun deleteNotice(noticeId: String): Result<Unit> = try {
        requireUserId()
        db.collection("notices").document(noticeId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "notices/$noticeId")
        Result.failure(e)
    }
}
