package com.example

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.example.core.data.SqliteBarzinDataSource
import com.example.core.data.local.BarzinLocalDatabase
import com.example.core.data.local.OfflineAccountAuthRepository
import com.example.core.data.local.OfflineSessionStore
import com.example.core.model.AssessmentRecord
import com.example.core.model.AssessmentStatus
import com.example.core.model.CalorieAdjustmentMode
import com.example.core.model.MealLogEntry
import com.example.core.model.MealSlot
import com.example.core.model.MuscleGroup
import com.example.core.model.NutrientProfile
import com.example.core.model.NutritionDataSource
import com.example.core.model.PrimaryGoal
import com.example.core.model.RoutineDifficulty
import com.example.core.model.RoutineExerciseItem
import com.example.core.model.UserNutritionConfig
import com.example.core.model.UserPersonalizationProfile
import com.example.core.model.UserRole
import com.example.core.model.Weekday
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OfflineModeTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var db: BarzinLocalDatabase
    private lateinit var sessionStore: OfflineSessionStore
    private lateinit var authRepo: OfflineAccountAuthRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = BarzinLocalDatabase.inMemoryForTests(context)
        val dsFile = File(tempFolder.root, "offline_session.preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(
            scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
            produceFile = { dsFile }
        )
        sessionStore = OfflineSessionStore.forTests(dataStore)
        authRepo = OfflineAccountAuthRepository(db, sessionStore)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `create offline SQLite account hashes password seeds routine and supports login`() = runBlocking {
        val createRes = authRepo.createOfflineAccount(
            username = "sara_fit",
            password = "MyStrongPassword1",
            displayName = "Sara",
            role = UserRole.STUDENT,
            preferredLanguage = "fa"
        )
        assertTrue(createRes.isSuccess)
        val created = createRes.getOrThrow()
        assertEquals("Sara", created.displayName)
        assertEquals("fa", created.preferredLanguage)
        assertEquals(created.userId, sessionStore.activeOfflineUid.first())

        val storedEntity = db.accountDao().getAccountByUsername("sara_fit")
        assertNotNull(storedEntity)
        assertNotEquals("MyStrongPassword1", storedEntity?.passwordHash)

        // Duplicate username rejected
        val dupRes = authRepo.createOfflineAccount(
            username = "Sara_Fit",
            password = "AnotherPassword2",
            displayName = "Duplicate",
            role = UserRole.STUDENT,
            preferredLanguage = "en"
        )
        assertTrue(dupRes.isFailure)

        // Sign out and verify wrong password fails, right password succeeds
        authRepo.signOutOfflineAccount()
        assertNull(sessionStore.activeOfflineUid.first())

        val badPass = authRepo.signInOfflineAccount("sara_fit", "WrongPass")
        assertTrue(badPass.isFailure)

        val goodPass = authRepo.signInOfflineAccount("sara_fit", "MyStrongPassword1")
        assertTrue(goodPass.isSuccess)
        assertEquals(created.userId, sessionStore.activeOfflineUid.first())
    }

    @Test
    fun `offline SQLite database isolates multiple user accounts and persists full domain data`() = runBlocking {
        val accountA = authRepo.createOfflineAccount(
            username = "athlete_a",
            password = "passwordA1",
            displayName = "Ali",
            role = UserRole.STUDENT,
            preferredLanguage = "en"
        ).getOrThrow()

        val repoA = SqliteBarzinDataSource(db, accountA.userId)
        assertTrue(
            repoA.saveRoutine(
                ownerId = accountA.userId,
                coachId = null,
                assignedByName = null,
                title = "Upper Push",
                description = "Saved in SQLite",
                targetMuscles = listOf(MuscleGroup.CHEST),
                difficulty = RoutineDifficulty.INTERMEDIATE,
                estimatedMinutes = 40,
                exercises = listOf(RoutineExerciseItem("pushup", "Push-Up", MuscleGroup.CHEST, 3, "12", 60))
            ).isSuccess
        )
        assertTrue(
            repoA.logWorkoutSession(
                userId = accountA.userId,
                coachId = null,
                routineId = null,
                routineTitle = "Upper Push",
                durationMinutes = 35,
                totalVolumeKg = 1800.0,
                totalSets = 9,
                caloriesBurned = 220,
                musclesTrained = listOf(MuscleGroup.CHEST),
                notes = "Felt strong",
                setsPayload = emptyList()
            ).isSuccess
        )
        assertTrue(
            repoA.addProgressMetric(
                targetStudentUid = accountA.userId,
                coachId = null,
                weightKg = 76.5,
                bodyFatPercent = 16.0,
                waistCm = 82.0,
                chestCm = null,
                armCm = null,
                bench1RmKg = 90.0,
                squat1RmKg = null,
                deadlift1RmKg = null,
                note = "Morning check"
            ).isSuccess
        )
        assertTrue(
            repoA.savePersonalization(
                UserPersonalizationProfile(
                    userId = accountA.userId,
                    primaryGoal = PrimaryGoal.FAT_LOSS.name,
                    weightKg = 76.5,
                    heightCm = 178.0,
                    ageYears = 29L,
                    preferredDays = listOf(Weekday.MON.name, Weekday.WED.name, Weekday.FRI.name, Weekday.SAT.name)
                )
            ).isSuccess
        )
        assertTrue(
            repoA.logAssessment(
                AssessmentRecord(
                    userId = accountA.userId,
                    protocolId = "wall_posture_screen",
                    category = "STATIC",
                    status = AssessmentStatus.SKIPPED.name,
                    primaryValue = null,
                    unit = "cm",
                    skipOrStopReason = "Neck discomfort",
                    notes = "Skipped"
                )
            ).isSuccess
        )
        assertTrue(
            repoA.saveNutritionConfig(
                UserNutritionConfig(
                    userId = accountA.userId,
                    adjustmentMode = CalorieAdjustmentMode.DEFICIT_ABSOLUTE_KCAL.name,
                    adjustmentValue = 400.0
                )
            ).isSuccess
        )
        assertTrue(
            repoA.logMealEntry(
                MealLogEntry(
                    userId = accountA.userId,
                    dateKey = "2026-12-07",
                    mealSlot = MealSlot.LUNCH.name,
                    itemType = "RECIPE",
                    refId = "ghormeh_sabzi",
                    itemNameEn = "Ghormeh Sabzi",
                    itemNameFa = "قورمه‌سبزی",
                    quantityGrams = 350.0,
                    servingsCount = 1.0,
                    measureLabel = "1 plate",
                    sourceType = NutritionDataSource.DATABASE_IRANIAN_FCT.name,
                    nutrients = NutrientProfile(energyKcal = 540.0, proteinG = 28.0, carbsG = 58.0, fatG = 21.0, zincMg = null).toFirestoreMap(),
                    unknownFieldCount = 3
                )
            ).isSuccess
        )

        // Create second local account and verify strict SQLite per-user isolation
        val accountB = authRepo.createOfflineAccount(
            username = "athlete_b",
            password = "passwordB1",
            displayName = "Reza",
            role = UserRole.STUDENT,
            preferredLanguage = "en"
        ).getOrThrow()
        val repoB = SqliteBarzinDataSource(db, accountB.userId)

        assertEquals(2, repoA.observeRoutines(accountA.userId, isCoach = false).first().size)
        assertEquals(1, repoB.observeRoutines(accountB.userId, isCoach = false).first().size)
        assertEquals(1, repoA.observeWorkoutLogs(accountA.userId, isCoach = false).first().size)
        assertEquals(0, repoB.observeWorkoutLogs(accountB.userId, isCoach = false).first().size)
        assertEquals(1, repoA.observeMealLogs(accountA.userId).first().size)
        assertEquals(0, repoB.observeMealLogs(accountB.userId).first().size)
        assertNull(repoA.observeMealLogs(accountA.userId).first().first().parsedNutrients.zincMg)
        assertEquals(AssessmentStatus.SKIPPED.name, repoA.observeAssessments(accountA.userId, false).first().first().status)
    }
}
