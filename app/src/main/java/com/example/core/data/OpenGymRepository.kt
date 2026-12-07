package com.example.core.data

import com.example.core.model.CoachDirectoryEntry
import com.example.core.model.GymSession
import com.example.core.model.GymSessionStatus
import com.example.core.model.MuscleGroup
import com.example.core.model.ProgressMetric
import com.example.core.model.RoutineDifficulty
import com.example.core.model.RoutineExerciseItem
import com.example.core.model.UserProfile
import com.example.core.model.UserRole
import com.example.core.model.WorkoutRoutine
import com.example.core.model.WorkoutSessionLog
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject

class OpenGymRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : BarzinCoreDataSource {
    internal val firestoreDb: FirebaseFirestore get() = db

    init {
        try {
            db.firestoreSettings = firestoreSettings {
                setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
            }
        } catch (_: IllegalStateException) {
            // Firestore already initialized with settings
        }
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Barzin data.")
    }

    private fun <T> Flow<T>.guardFirestoreErrors(op: OperationType, path: String, uid: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    override fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Session mismatch" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .guardFirestoreErrors(OperationType.GET, path, uid)
        )
    }

    override suspend fun registerUserProfile(
        displayName: String,
        role: UserRole,
        preferredLanguage: String,
        gymName: String?,
        specialty: String?,
        coachCodeInput: String?
    ): Result<UserProfile> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(60).ifBlank { "Barzin Athlete" }
            val safeLang = if (preferredLanguage in listOf("en", "fa", "ar", "de")) preferredLanguage else "en"
            val cleanGym = gymName?.trim()?.take(60)?.takeIf { it.isNotEmpty() }
            val cleanSpecialty = specialty?.trim()?.take(80)?.takeIf { it.isNotEmpty() }

            var resolvedCoachId: String? = null
            var resolvedCoachName: String? = null
            var generatedCoachCode: String? = null

            if (role == UserRole.COACH) {
                val suffix = uid.take(4).uppercase().replace(Regex("[^A-Z0-9]"), "X")
                val randDigits = (1000..9999).random()
                generatedCoachCode = "COACH-$suffix$randDigits".take(20)
            } else if (!coachCodeInput.isNullOrBlank()) {
                val code = coachCodeInput.trim().uppercase()
                if (code.matches(Regex("^[a-zA-Z0-9_\\-]{1,128}$"))) {
                    val coachDoc = db.collection("coach_directory").document(code).get().await()
                    if (coachDoc.exists()) {
                        resolvedCoachId = coachDoc.getString("coachId")
                        resolvedCoachName = coachDoc.getString("coachName")
                    }
                }
            }

            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            val payload = mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "role" to role.name,
                "coachId" to resolvedCoachId,
                "coachName" to resolvedCoachName,
                "coachCode" to generatedCoachCode,
                "specialty" to cleanSpecialty,
                "gymName" to cleanGym,
                "preferredLanguage" to safeLang,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            userRef.set(payload).await()

            if (role == UserRole.COACH && generatedCoachCode != null) {
                val dirRef = db.collection("coach_directory").document(generatedCoachCode)
                val dirPayload = mapOf(
                    "coachId" to uid,
                    "coachName" to cleanName,
                    "specialty" to (cleanSpecialty ?: "Strength & Conditioning"),
                    "gymName" to (cleanGym ?: "Barzin Studio"),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                dirRef.set(dirPayload).await()
            }

            // Seed one starter routine so first-time users immediately have an actionable routine
            seedStarterRoutine(uid, resolvedCoachId, resolvedCoachName)

            Result.success(
                UserProfile(
                    id = uid,
                    userId = uid,
                    displayName = cleanName,
                    role = role.name,
                    coachId = resolvedCoachId,
                    coachName = resolvedCoachName,
                    coachCode = generatedCoachCode,
                    specialty = cleanSpecialty,
                    gymName = cleanGym,
                    preferredLanguage = safeLang
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun seedStarterRoutine(uid: String, coachId: String?, coachName: String?) {
        val starterExercises = listOf(
            RoutineExerciseItem("bench_press", "Barbell Bench Press", MuscleGroup.CHEST, 4, "6-8", 120),
            RoutineExerciseItem("barbell_row", "Pendlay Barbell Row", MuscleGroup.BACK, 4, "8-10", 90),
            RoutineExerciseItem("back_squat", "High-Bar Back Squat", MuscleGroup.LEGS, 4, "6-8", 120),
            RoutineExerciseItem("ohp", "Overhead Barbell Press", MuscleGroup.SHOULDERS, 3, "8-10", 90)
        ).map { it.toFirestoreMap() }

        val docRef = db.collection("routines").document()
        val payload = mapOf(
            "ownerId" to uid,
            "coachId" to coachId,
            "assignedByName" to coachName,
            "title" to "Full Body Foundation",
            "description" to "Core compound lifts for strength and hypertrophy",
            "targetMuscles" to listOf("CHEST", "BACK", "LEGS", "SHOULDERS"),
            "difficulty" to RoutineDifficulty.INTERMEDIATE.name,
            "estimatedMinutes" to 50L,
            "exercises" to starterExercises,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null } as Map<String, Any>
        runCatching {
            withTimeoutOrNull(2000L) { docRef.set(payload).await() }
        }
    }

    override suspend fun updatePreferredLanguage(userId: String, langCode: String): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user write blocked" }
            val safeLang = if (langCode in listOf("en", "fa", "ar", "de")) langCode else "en"
            val task = db.collection("users").document(uid)
                .update(mapOf("preferredLanguage" to safeLang, "updatedAt" to FieldValue.serverTimestamp()))
            task.addOnFailureListener { handleFirestoreError(it, OperationType.UPDATE, docPath) }
            withTimeoutOrNull(2000L) { task.await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun linkStudentToCoach(userId: String, coachCode: String): Result<String> {
        val cleanCode = coachCode.trim().uppercase()
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user write blocked" }
            require(cleanCode.matches(Regex("^[a-zA-Z0-9_\\-]{1,128}$"))) { "Invalid coach code format" }
            val dirSnap = db.collection("coach_directory").document(cleanCode).get().await()
            if (!dirSnap.exists()) {
                return Result.failure(IllegalArgumentException("Coach code '$cleanCode' was not found."))
            }
            val coachId = dirSnap.getString("coachId") ?: return Result.failure(IllegalStateException("Missing coachId"))
            val coachName = dirSnap.getString("coachName") ?: "Coach"
            db.collection("users").document(uid).update(
                mapOf(
                    "coachId" to coachId,
                    "coachName" to coachName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(coachName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun unlinkCoach(userId: String): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user write blocked" }
            val task = db.collection("users").document(uid).update(
                mapOf(
                    "coachId" to FieldValue.delete(),
                    "coachName" to FieldValue.delete(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            task.addOnFailureListener { handleFirestoreError(it, OperationType.UPDATE, docPath) }
            withTimeoutOrNull(2000L) { task.await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override fun observeCoachStudents(coachUid: String): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        check(uid == coachUid) { "Cross-user query blocked" }
        val path = "users"
        emitAll(
            db.collection("users")
                .whereEqualTo("coachId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.displayName.lowercase() }
                }
                .guardFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    override fun observeRoutines(userId: String, isCoach: Boolean): Flow<List<WorkoutRoutine>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Cross-user query blocked" }
        val path = "routines"
        val ownFlow = db.collection("routines")
            .whereEqualTo("ownerId", uid)
            .snapshots()
            .map { it.toObjects(WorkoutRoutine::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .guardFirestoreErrors(OperationType.LIST, path, uid)

        if (!isCoach) {
            emitAll(ownFlow.map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } })
        } else {
            val assignedFlow = db.collection("routines")
                .whereEqualTo("coachId", uid)
                .snapshots()
                .map { it.toObjects(WorkoutRoutine::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardFirestoreErrors(OperationType.LIST, path, uid)

            emitAll(
                combine(ownFlow, assignedFlow) { own, assigned ->
                    (own + assigned)
                        .distinctBy { it.id }
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
            )
        }
    }

    override suspend fun saveRoutine(
        ownerId: String,
        coachId: String?,
        assignedByName: String?,
        title: String,
        description: String,
        targetMuscles: List<MuscleGroup>,
        difficulty: RoutineDifficulty,
        estimatedMinutes: Int,
        exercises: List<RoutineExerciseItem>
    ): Result<Unit> {
        var docPath = "routines"
        return try {
            requireUserId()
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.isNotEmpty()) { "Title cannot be empty" }
            val cleanDesc = description.trim().take(300)
            val safeMuscles = targetMuscles.map { it.name }.distinct().take(10)
            val safeExercises = exercises.take(30).map { it.toFirestoreMap() }
            val safeMinutes = estimatedMinutes.coerceIn(1, 300).toLong()

            val docRef = db.collection("routines").document()
            docPath = docRef.path
            val payload = mapOf(
                "ownerId" to ownerId,
                "coachId" to coachId,
                "assignedByName" to assignedByName?.take(60),
                "title" to cleanTitle,
                "description" to cleanDesc,
                "targetMuscles" to safeMuscles,
                "difficulty" to difficulty.name,
                "estimatedMinutes" to safeMinutes,
                "exercises" to safeExercises,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            val task = docRef.set(payload)
            task.addOnFailureListener { handleFirestoreError(it, OperationType.CREATE, docPath) }
            withTimeoutOrNull(2500L) { task.await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun deleteRoutine(routineId: String): Result<Unit> {
        val docPath = "routines/$routineId"
        return try {
            requireUserId()
            require(routineId.isNotBlank())
            val task = db.collection("routines").document(routineId).delete()
            task.addOnFailureListener { handleFirestoreError(it, OperationType.DELETE, docPath) }
            withTimeoutOrNull(2000L) { task.await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    override fun observeWorkoutLogs(userId: String, isCoach: Boolean): Flow<List<WorkoutSessionLog>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Cross-user query blocked" }
        val path = "workout_logs"
        val ownFlow = db.collection("workout_logs")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { it.toObjects(WorkoutSessionLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .guardFirestoreErrors(OperationType.LIST, path, uid)

        if (!isCoach) {
            emitAll(ownFlow.map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } })
        } else {
            val studentFlow = db.collection("workout_logs")
                .whereEqualTo("coachId", uid)
                .snapshots()
                .map { it.toObjects(WorkoutSessionLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardFirestoreErrors(OperationType.LIST, path, uid)

            emitAll(
                combine(ownFlow, studentFlow) { own, student ->
                    (own + student)
                        .distinctBy { it.id }
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
            )
        }
    }

    override suspend fun logWorkoutSession(
        userId: String,
        coachId: String?,
        routineId: String?,
        routineTitle: String,
        durationMinutes: Int,
        totalVolumeKg: Double,
        totalSets: Int,
        caloriesBurned: Int,
        musclesTrained: List<MuscleGroup>,
        notes: String,
        setsPayload: List<Map<String, Any>>
    ): Result<Unit> {
        var docPath = "workout_logs"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("workout_logs").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "coachId" to coachId,
                "routineId" to routineId?.takeIf { it.isNotBlank() },
                "routineTitle" to routineTitle.trim().take(80).ifBlank { "Training Session" },
                "durationMinutes" to durationMinutes.coerceIn(0, 600).toLong(),
                "totalVolumeKg" to totalVolumeKg.coerceIn(0.0, 500000.0),
                "totalSets" to totalSets.coerceIn(0, 200).toLong(),
                "caloriesBurned" to caloriesBurned.coerceIn(0, 5000).toLong(),
                "musclesTrained" to musclesTrained.map { it.name }.distinct().take(10),
                "notes" to notes.trim().take(300),
                "sets" to setsPayload.take(60),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            val task = docRef.set(payload)
            task.addOnFailureListener { handleFirestoreError(it, OperationType.CREATE, docPath) }
            withTimeoutOrNull(2500L) { task.await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override fun observeProgressMetrics(userId: String, isCoach: Boolean): Flow<List<ProgressMetric>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "progress_metrics"
        val ownFlow = db.collection("progress_metrics")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { it.toObjects(ProgressMetric::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .guardFirestoreErrors(OperationType.LIST, path, uid)

        if (!isCoach) {
            emitAll(ownFlow.map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } })
        } else {
            val studentFlow = db.collection("progress_metrics")
                .whereEqualTo("coachId", uid)
                .snapshots()
                .map { it.toObjects(ProgressMetric::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardFirestoreErrors(OperationType.LIST, path, uid)
            emitAll(
                combine(ownFlow, studentFlow) { own, student ->
                    (own + student)
                        .distinctBy { it.id }
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
            )
        }
    }

    override suspend fun addProgressMetric(
        targetStudentUid: String,
        coachId: String?,
        weightKg: Double,
        bodyFatPercent: Double?,
        waistCm: Double?,
        chestCm: Double?,
        armCm: Double?,
        bench1RmKg: Double?,
        squat1RmKg: Double?,
        deadlift1RmKg: Double?,
        note: String
    ): Result<Unit> {
        var docPath = "progress_metrics"
        return try {
            val uid = requireUserId()
            val safeWeight = weightKg.coerceIn(20.0, 350.0)
            val docRef = db.collection("progress_metrics").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to targetStudentUid,
                "coachId" to coachId,
                "recordedBy" to uid,
                "weightKg" to safeWeight,
                "bodyFatPercent" to bodyFatPercent?.coerceIn(2.0, 70.0),
                "waistCm" to waistCm?.coerceIn(30.0, 250.0),
                "chestCm" to chestCm?.coerceIn(40.0, 250.0),
                "armCm" to armCm?.coerceIn(15.0, 100.0),
                "bench1RmKg" to bench1RmKg?.coerceIn(0.0, 500.0),
                "squat1RmKg" to squat1RmKg?.coerceIn(0.0, 600.0),
                "deadlift1RmKg" to deadlift1RmKg?.coerceIn(0.0, 600.0),
                "note" to note.trim().take(200),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            val task = docRef.set(payload)
            task.addOnFailureListener { handleFirestoreError(it, OperationType.CREATE, docPath) }
            withTimeoutOrNull(2500L) { task.await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override fun observeGymSessions(userId: String, isCoach: Boolean): Flow<List<GymSession>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "gym_sessions"
        val query = if (isCoach) {
            db.collection("gym_sessions").whereEqualTo("coachId", uid)
        } else {
            db.collection("gym_sessions").whereArrayContains("memberUids", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(GymSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .guardFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    override suspend fun createGymSession(
        coachName: String,
        title: String,
        zone: String,
        scheduleLabel: String,
        capacity: Int,
        rosterStudentUids: List<String>
    ): Result<Unit> {
        var docPath = "gym_sessions"
        return try {
            val uid = requireUserId()
            val members = (listOf(uid) + rosterStudentUids).distinct().take(50)
            val docRef = db.collection("gym_sessions").document()
            docPath = docRef.path
            val payload = mapOf(
                "coachId" to uid,
                "coachName" to coachName.trim().take(60).ifBlank { "Coach" },
                "title" to title.trim().take(80),
                "zone" to zone.trim().take(60),
                "scheduleLabel" to scheduleLabel.trim().take(60),
                "capacity" to capacity.coerceIn(1, 50).toLong(),
                "memberUids" to members,
                "enrolledUids" to emptyList<String>(),
                "status" to GymSessionStatus.SCHEDULED.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val task = docRef.set(payload)
            task.addOnFailureListener { handleFirestoreError(it, OperationType.CREATE, docPath) }
            withTimeoutOrNull(2500L) { task.await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun toggleGymSessionEnrollment(
        sessionId: String,
        currentEnrolledUids: List<String>,
        capacity: Long
    ): Result<Unit> {
        val docPath = "gym_sessions/$sessionId"
        return try {
            val uid = requireUserId()
            val updated = if (uid in currentEnrolledUids) {
                currentEnrolledUids - uid
            } else {
                if (currentEnrolledUids.size >= capacity) {
                    return Result.failure(IllegalStateException("Class is at full capacity."))
                }
                (currentEnrolledUids + uid).distinct()
            }
            val task = db.collection("gym_sessions").document(sessionId).update(
                mapOf(
                    "enrolledUids" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            task.addOnFailureListener { handleFirestoreError(it, OperationType.UPDATE, docPath) }
            withTimeoutOrNull(2000L) { task.await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateGymSessionStatus(sessionId: String, status: GymSessionStatus): Result<Unit> {
        val docPath = "gym_sessions/$sessionId"
        return try {
            requireUserId()
            val task = db.collection("gym_sessions").document(sessionId).update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            task.addOnFailureListener { handleFirestoreError(it, OperationType.UPDATE, docPath) }
            withTimeoutOrNull(2000L) { task.await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override fun exportPortableJson(
        profile: UserProfile?,
        routines: List<WorkoutRoutine>,
        logs: List<WorkoutSessionLog>,
        metrics: List<ProgressMetric>
    ): String {
        val root = JSONObject()
        root.put("schema", "opengym-export-v1")
        root.put("displayName", profile?.displayName ?: "")
        root.put("role", profile?.role ?: UserRole.STUDENT.name)

        val routinesArr = JSONArray()
        routines.forEach { r ->
            routinesArr.put(JSONObject().apply {
                put("title", r.title)
                put("description", r.description)
                put("difficulty", r.difficulty)
                put("estimatedMinutes", r.estimatedMinutes)
                put("targetMuscles", JSONArray(r.targetMuscles))
                val exArr = JSONArray()
                r.parsedExercises.forEach { ex ->
                    exArr.put(JSONObject().apply {
                        put("exerciseId", ex.exerciseId)
                        put("name", ex.name)
                        put("muscleGroup", ex.muscleGroup.name)
                        put("sets", ex.sets)
                        put("reps", ex.reps)
                    })
                }
                put("exercises", exArr)
            })
        }
        root.put("routines", routinesArr)
        root.put("workoutLogsCount", logs.size)
        root.put("progressMetricsCount", metrics.size)
        return root.toString(2)
    }

    override suspend fun importRoutinesFromJson(rawJson: String, ownerId: String): Result<Int> {
        return try {
            requireUserId()
            val root = JSONObject(rawJson)
            val arr = root.optJSONArray("routines") ?: return Result.failure(IllegalArgumentException("Missing 'routines' array"))
            var imported = 0
            for (i in 0 until minOf(arr.length(), 10)) {
                val obj = arr.getJSONObject(i)
                val title = obj.optString("title").trim()
                if (title.isEmpty()) continue
                val desc = obj.optString("description", "")
                val diff = RoutineDifficulty.fromRaw(obj.optString("difficulty"))
                val mins = obj.optInt("estimatedMinutes", 45)
                val musclesJson = obj.optJSONArray("targetMuscles")
                val muscles = buildList {
                    if (musclesJson != null) {
                        for (m in 0 until musclesJson.length()) {
                            add(MuscleGroup.fromRaw(musclesJson.optString(m)))
                        }
                    }
                }
                val exJson = obj.optJSONArray("exercises")
                val exercises = buildList {
                    if (exJson != null) {
                        for (e in 0 until exJson.length()) {
                            val exObj = exJson.getJSONObject(e)
                            add(
                                RoutineExerciseItem(
                                    exerciseId = exObj.optString("exerciseId", "custom_$e"),
                                    name = exObj.optString("name", "Exercise"),
                                    muscleGroup = MuscleGroup.fromRaw(exObj.optString("muscleGroup")),
                                    sets = exObj.optInt("sets", 3),
                                    reps = exObj.optString("reps", "8-12")
                                )
                            )
                        }
                    }
                }
                saveRoutine(
                    ownerId = ownerId,
                    coachId = null,
                    assignedByName = null,
                    title = title,
                    description = desc,
                    targetMuscles = muscles.ifEmpty { listOf(MuscleGroup.CHEST) },
                    difficulty = diff,
                    estimatedMinutes = mins,
                    exercises = exercises
                )
                imported++
            }
            Result.success(imported)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
