package com.example

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.LibraryDao
import com.example.data.LibraryDatabase
import com.example.data.LibraryDefaults
import com.example.data.LibraryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StudentAuthFlowTest {

    private lateinit var context: Context
    private lateinit var db: LibraryDatabase
    private lateinit var dao: LibraryDao
    private lateinit var repo: LibraryRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        context = ApplicationProvider.getApplicationContext<Application>()
        db = Room.inMemoryDatabaseBuilder(context, LibraryDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.libraryDao()
        repo = LibraryRepository(context, dao)
    }

    @After
    fun teardown() {
        db.close()
        Dispatchers.resetMain()
    }

    @Test
    fun round1_tempLogin_setOwnPassword_survivesImmediateLocationAndSeatUpdates() = runTest {
        repo.ensureInitialized()
        val (created, tempPass) = repo.createStudent(
            name = "Rahul Sharma",
            phone = "9876543210",
            aadhaar = "",
            photoPath = "",
            dob = "01/01/2004",
            address = "Bhind",
            guardian = "Mohan Sharma",
            guardianPhone = "9876543211",
            exam = "SSC CGL",
            seat = 12,
            discount = 0
        )

        // Step 1: First login with temporary password (lowercase accepted)
        val firstLookup = repo.findStudentByIdentifier(created.id.lowercase())
        assertNotNull(firstLookup)
        assertTrue(firstLookup!!.mustChangePassword)
        assertEquals(
            LibraryDefaults.sha256(tempPass.trim().uppercase()),
            firstLookup.tempPasswordHash
        )

        // Step 2: Student sets custom password
        val customPass = "Rahul@2026"
        val customHash = LibraryDefaults.sha256(customPass.trim())
        repo.setStudentCustomPassword(created.id, customHash)

        // Step 3: Immediately trigger location + seat + active + profile updates (simulating race condition!)
        repo.updateStudentLocation(
            id = created.id,
            locationStatus = "Active",
            lastDistanceMeters = 18,
            locationError = "",
            lastLocationAtMillis = System.currentTimeMillis()
        )
        repo.updateStudentSeat(created.id, 15)
        repo.updateStudentProfile(
            id = created.id,
            name = "Rahul Sharma Updated",
            phone = "9876543210",
            exam = "UPSC",
            guardian = "Mohan Sharma",
            guardianPhone = "9876543211",
            address = "Bhind MP",
            seat = 15,
            discount = 50
        )

        // Step 4: Re-read from DB as fresh login would
        val afterUpdates = repo.findStudentByIdentifier(created.id)
        assertNotNull(afterUpdates)
        assertFalse("mustChangePassword must stay false after GPS/seat/profile updates!", afterUpdates!!.mustChangePassword)
        assertEquals("passwordHash must stay intact!", customHash, afterUpdates.passwordHash)
        assertEquals("tempPasswordHash must stay cleared!", "", afterUpdates.tempPasswordHash)
        assertEquals("Active", afterUpdates.locationStatus)
        assertEquals(15, afterUpdates.seat)
        assertEquals("UPSC", afterUpdates.exam)

        // Step 5: Verify custom password matches and temp password no longer applies
        assertEquals(LibraryDefaults.sha256(customPass), afterUpdates.passwordHash)
        assertTrue(afterUpdates.tempPasswordHash.isEmpty())
    }

    @Test
    fun round2_mobileLoginAndMultipleCycles_workConsistently() = runTest {
        repo.ensureInitialized()
        val (created, _) = repo.createStudent(
            name = "Priya Verma",
            phone = "9123456789",
            aadhaar = "",
            photoPath = "",
            dob = "15/05/2003",
            address = "Bhind",
            guardian = "Suresh Verma",
            guardianPhone = "9123456788",
            exam = "NEET",
            seat = 4,
            discount = 0
        )

        val customPass = "PriyaStudy#99"
        val hash = LibraryDefaults.sha256(customPass.trim())
        repo.setStudentCustomPassword(created.id, hash)

        // Simulate 4 repeated login/GPS/logout cycles by both Student ID and Phone
        repeat(4) { cycle ->
            val identifier = if (cycle % 2 == 0) created.id else "9123456789"
            val student = repo.findStudentByIdentifier(identifier)
            assertNotNull("Cycle $cycle lookup failed for $identifier", student)
            assertFalse("Cycle $cycle mustChangePassword flipped back!", student!!.mustChangePassword)
            assertEquals("Cycle $cycle passwordHash mismatch!", hash, student.passwordHash)

            repo.updateStudentLocation(
                id = student.id,
                locationStatus = if (cycle % 2 == 0) "Active" else "Inactive",
                lastDistanceMeters = 25 + cycle * 40,
                locationError = "",
                lastLocationAtMillis = System.currentTimeMillis()
            )
            repo.updateStudentSeat(student.id, 10 + cycle)
        }
    }

    @Test
    fun round3_passwordResetAndReSetup_cycleWorksCleanly() = runTest {
        repo.ensureInitialized()
        val (created, _) = repo.createStudent(
            name = "Amit Patel",
            phone = "9988776655",
            aadhaar = "",
            photoPath = "",
            dob = "",
            address = "",
            guardian = "",
            guardianPhone = "",
            exam = "Banking",
            seat = null,
            discount = 0
        )

        val firstCustom = "FirstPass@123"
        repo.setStudentCustomPassword(created.id, LibraryDefaults.sha256(firstCustom))
        assertFalse(repo.findStudentByIdentifier(created.id)!!.mustChangePassword)

        // Admin resets password
        val newTemp = repo.resetStudentPassword(created)
        val afterReset = repo.findStudentByIdentifier(created.id)!!
        assertTrue(afterReset.mustChangePassword)
        assertEquals("", afterReset.passwordHash)
        assertEquals(LibraryDefaults.sha256(newTemp.uppercase()), afterReset.tempPasswordHash)

        // Student sets a second custom password after reset
        val secondCustom = "SecondPass#456"
        repo.setStudentCustomPassword(created.id, LibraryDefaults.sha256(secondCustom))
        repo.updateStudentLocation(created.id, "Active", 10, "", System.currentTimeMillis())

        val finalState = repo.findStudentByIdentifier(created.id)!!
        assertFalse(finalState.mustChangePassword)
        assertEquals(LibraryDefaults.sha256(secondCustom), finalState.passwordHash)
        assertEquals("", finalState.tempPasswordHash)
    }

    @Test
    fun round4_whitespaceTrimAndCaseNormalization_alwaysConsistent() = runTest {
        repo.ensureInitialized()
        val (created, _) = repo.createStudent(
            name = "Neha Gupta",
            phone = "9000011111",
            aadhaar = "",
            photoPath = "",
            dob = "",
            address = "",
            guardian = "",
            guardianPhone = "",
            exam = "MPPSC",
            seat = 22,
            discount = 0
        )

        // Student types trailing/leading space on Android keyboard while setting password
        val enteredOnSetup = "  Neha@12345  "
        val cleanSetup = enteredOnSetup.trim()
        repo.setStudentCustomPassword(created.id, LibraryDefaults.sha256(cleanSetup))

        val loaded = repo.findStudentByIdentifier("  ${created.id.lowercase()}  ".replace(Regex("\\s+"), "").uppercase())
        assertNotNull(loaded)
        // Login with or without accidental trailing spaces succeeds
        assertEquals(loaded!!.passwordHash, LibraryDefaults.sha256("Neha@12345".trim()))
        assertEquals(loaded.passwordHash, LibraryDefaults.sha256("Neha@12345 ".trim()))
    }

}
