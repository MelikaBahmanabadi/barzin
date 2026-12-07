package com.example.core.data.local

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.model.MuscleGroup
import com.example.core.model.RoutineDifficulty
import com.example.core.model.RoutineExerciseItem
import com.example.core.model.UserProfile
import com.example.core.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private val Context.barzinOfflineSessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "barzin_offline_session_prefs"
)

class OfflineSessionStore private constructor(
    private val dataStore: DataStore<Preferences>
) {
    constructor(context: Context) : this(context.applicationContext.barzinOfflineSessionDataStore)

    companion object {
        private val KEY_ACTIVE_OFFLINE_UID = stringPreferencesKey("active_offline_uid")

        internal fun forTests(dataStore: DataStore<Preferences>): OfflineSessionStore =
            OfflineSessionStore(dataStore)
    }

    val activeOfflineUid: Flow<String?> = dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs -> prefs[KEY_ACTIVE_OFFLINE_UID]?.takeIf { it.isNotBlank() } }

    suspend fun setActiveOfflineUid(uid: String?) {
        dataStore.edit { prefs ->
            if (uid.isNullOrBlank()) {
                prefs.remove(KEY_ACTIVE_OFFLINE_UID)
            } else {
                prefs[KEY_ACTIVE_OFFLINE_UID] = uid
            }
        }
    }
}

object OfflinePasswordHasher {
    private const val ITERATIONS = 10_000
    private const val KEY_LENGTH_BITS = 256
    private val random = SecureRandom()

    fun generateSaltBase64(): String {
        val salt = ByteArray(16)
        random.nextBytes(salt)
        return Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    fun hashPassword(password: String, saltBase64: String): String {
        val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        val (algoTag, factory) = try {
            "v2" to SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        } catch (_: Exception) {
            "v1" to SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
        }
        val hashBytes = factory.generateSecret(spec).encoded
        spec.clearPassword()
        return "$algoTag$${Base64.encodeToString(hashBytes, Base64.NO_WRAP)}"
    }

    fun verifyPassword(password: String, saltBase64: String, storedHash: String): Boolean {
        val parts = storedHash.split("$", limit = 2)
        if (parts.size != 2) return false
        val algo = if (parts[0] == "v2") "PBKDF2WithHmacSHA256" else "PBKDF2WithHmacSHA1"
        val expectedBytes = Base64.decode(parts[1], Base64.NO_WRAP)
        val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            val actualBytes = SecretKeyFactory.getInstance(algo).generateSecret(spec).encoded
            MessageDigest.isEqual(expectedBytes, actualBytes)
        } catch (_: Exception) {
            false
        } finally {
            spec.clearPassword()
        }
    }
}

class OfflineAccountAuthRepository(
    private val db: BarzinLocalDatabase,
    private val sessionStore: OfflineSessionStore
) {
    private val accountDao = db.accountDao()
    private val fitnessDao = db.fitnessDao()

    val activeOfflineUid: Flow<String?> = sessionStore.activeOfflineUid

    suspend fun createOfflineAccount(
        username: String,
        password: String,
        displayName: String,
        role: UserRole,
        preferredLanguage: String,
        gymName: String? = null,
        specialty: String? = null,
        coachCodeInput: String? = null
    ): Result<UserProfile> {
        val cleanUsername = username.trim()
        val normalizedUsername = cleanUsername.lowercase()
        if (cleanUsername.length < 3 || cleanUsername.length > 40) {
            return Result.failure(IllegalArgumentException("Username must be between 3 and 40 characters."))
        }
        if (!normalizedUsername.all { it.isLetterOrDigit() || it == '_' || it == '.' || it == '-' }) {
            return Result.failure(IllegalArgumentException("Username can only contain letters, numbers, '.', '_', or '-'."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }

        val existing = accountDao.getAccountByUsername(normalizedUsername)
        if (existing != null) {
            return Result.failure(IllegalStateException("An offline account with this username already exists on this device."))
        }

        val uid = "sql_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val safeLang = if (preferredLanguage in listOf("en", "fa", "ar", "de")) preferredLanguage else "en"
        val cleanName = displayName.trim().take(60).ifBlank { cleanUsername }
        val cleanGym = gymName?.trim()?.take(60)?.takeIf { it.isNotEmpty() }
        val cleanSpecialty = specialty?.trim()?.take(80)?.takeIf { it.isNotEmpty() }
        val generatedCoachCode = if (role == UserRole.COACH) {
            "COACH-${uid.takeLast(6).uppercase()}"
        } else null

        val coachLink = if (role == UserRole.STUDENT && !coachCodeInput.isNullOrBlank()) {
            accountDao.findCoachByCode(coachCodeInput.trim().uppercase())
        } else null

        val salt = OfflinePasswordHasher.generateSaltBase64()
        val hash = OfflinePasswordHasher.hashPassword(password, salt)
        val nowMs = System.currentTimeMillis()

        val account = OfflineAccountEntity(
            uid = uid,
            username = cleanUsername,
            usernameNormalized = normalizedUsername,
            passwordSalt = salt,
            passwordHash = hash,
            displayName = cleanName,
            role = role.name,
            coachId = coachLink?.uid,
            coachName = coachLink?.displayName,
            coachCode = generatedCoachCode,
            specialty = cleanSpecialty,
            gymName = cleanGym ?: if (role == UserRole.COACH) "Barzin Studio" else null,
            preferredLanguage = safeLang,
            pendingCloudSync = true,
            createdAtMs = nowMs,
            updatedAtMs = nowMs
        )
        accountDao.insertAccount(account)

        val starterRoutine = OfflineRoutineEntity(
            id = "sql_r_${uid}_starter",
            ownerId = uid,
            coachId = coachLink?.uid,
            assignedByName = null,
            title = "Full Body Foundation",
            description = "Core compound lifts saved locally on device",
            targetMusclesJson = LocalJsonCodec.encodeStringList(listOf("CHEST", "BACK", "LEGS", "SHOULDERS")),
            difficulty = RoutineDifficulty.INTERMEDIATE.name,
            estimatedMinutes = 50L,
            exercisesJson = LocalJsonCodec.encodeListOfMaps(
                listOf(
                    RoutineExerciseItem("bench_press", "Barbell Bench Press", MuscleGroup.CHEST, 4, "6-8", 120),
                    RoutineExerciseItem("barbell_row", "Pendlay Barbell Row", MuscleGroup.BACK, 4, "8-10", 90),
                    RoutineExerciseItem("back_squat", "High-Bar Back Squat", MuscleGroup.LEGS, 4, "6-8", 120),
                    RoutineExerciseItem("ohp", "Overhead Barbell Press", MuscleGroup.SHOULDERS, 3, "8-10", 90)
                ).map { it.toFirestoreMap() }
            ),
            createdAtMs = nowMs,
            updatedAtMs = nowMs
        )
        fitnessDao.upsertRoutine(starterRoutine)

        sessionStore.setActiveOfflineUid(uid)
        return Result.success(account.toUserProfile())
    }

    suspend fun signInOfflineAccount(username: String, password: String): Result<UserProfile> {
        val normalized = username.trim().lowercase()
        if (normalized.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter both username and password."))
        }
        val account = accountDao.getAccountByUsername(normalized)
            ?: return Result.failure(IllegalArgumentException("No offline account found with that username on this device."))

        val ok = OfflinePasswordHasher.verifyPassword(password, account.passwordSalt, account.passwordHash)
        if (!ok) {
            return Result.failure(IllegalArgumentException("Incorrect password for offline account."))
        }

        sessionStore.setActiveOfflineUid(account.uid)
        return Result.success(account.toUserProfile())
    }

    suspend fun signOutOfflineAccount() {
        sessionStore.setActiveOfflineUid(null)
    }

    suspend fun listAccounts(): List<OfflineAccountEntity> = accountDao.getAllAccounts()
}
