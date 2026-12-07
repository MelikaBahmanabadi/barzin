package com.example.core.data

import com.example.core.data.local.BarzinLocalDatabase
import com.example.core.data.local.LocalJsonCodec
import com.example.core.data.local.OfflineAssessmentEntity
import com.example.core.data.local.OfflineCustomFoodEntity
import com.example.core.data.local.OfflineGymSessionEntity
import com.example.core.data.local.OfflineMealLogEntity
import com.example.core.data.local.OfflineNutritionConfigEntity
import com.example.core.data.local.OfflinePersonalizationEntity
import com.example.core.data.local.OfflineProgressMetricEntity
import com.example.core.data.local.OfflineRoutineEntity
import com.example.core.data.local.OfflineWeeklyPlanEntity
import com.example.core.data.local.OfflineWorkoutLogEntity
import com.example.core.model.AssessmentRecord
import com.example.core.model.CustomFoodRecord
import com.example.core.model.GymSession
import com.example.core.model.GymSessionStatus
import com.example.core.model.MealLogEntry
import com.example.core.model.MealSlot
import com.example.core.model.MuscleGroup
import com.example.core.model.NutrientProfile
import com.example.core.model.NutritionDataSource
import com.example.core.model.ProgressMetric
import com.example.core.model.RoutineDifficulty
import com.example.core.model.RoutineExerciseItem
import com.example.core.model.UserNutritionConfig
import com.example.core.model.UserPersonalizationProfile
import com.example.core.model.UserProfile
import com.example.core.model.UserRole
import com.example.core.model.WeeklyTrainingPlan
import com.example.core.model.WorkoutRoutine
import com.example.core.model.WorkoutSessionLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class SqliteBarzinDataSource(
    private val db: BarzinLocalDatabase,
    private val activeUid: String
) : BarzinCoreDataSource, BarzinPlanNutritionDataSource {

    private val accountDao = db.accountDao()
    private val fitnessDao = db.fitnessDao()
    private val planDao = db.planNutritionDao()

    override fun observeUserProfile(userId: String): Flow<UserProfile?> =
        accountDao.observeAccount(userId.ifBlank { activeUid }).map { it?.toUserProfile() }

    override suspend fun registerUserProfile(
        displayName: String,
        role: UserRole,
        preferredLanguage: String,
        gymName: String?,
        specialty: String?,
        coachCodeInput: String?
    ): Result<UserProfile> {
        val existing = accountDao.getAccountByUid(activeUid)
            ?: return Result.failure(IllegalStateException("Offline account session not initialized."))
        val safeLang = if (preferredLanguage in listOf("en", "fa", "ar", "de")) preferredLanguage else "en"
        val cleanName = displayName.trim().take(60).ifBlank { existing.displayName }
        val coachLink = if (role == UserRole.STUDENT && !coachCodeInput.isNullOrBlank()) {
            accountDao.findCoachByCode(coachCodeInput.trim().uppercase())
        } else null
        val updated = existing.copy(
            displayName = cleanName,
            role = role.name,
            coachId = coachLink?.uid ?: existing.coachId,
            coachName = coachLink?.displayName ?: existing.coachName,
            coachCode = if (role == UserRole.COACH) (existing.coachCode ?: "COACH-${activeUid.takeLast(6).uppercase()}") else null,
            specialty = specialty?.trim()?.take(80)?.takeIf { it.isNotEmpty() },
            gymName = gymName?.trim()?.take(60)?.takeIf { it.isNotEmpty() },
            preferredLanguage = safeLang,
            pendingCloudSync = true,
            updatedAtMs = System.currentTimeMillis()
        )
        accountDao.upsertAccount(updated)
        return Result.success(updated.toUserProfile())
    }

    override suspend fun updatePreferredLanguage(userId: String, langCode: String): Result<Unit> {
        val safeLang = if (langCode in listOf("en", "fa", "ar", "de")) langCode else "en"
        accountDao.updatePreferredLanguage(userId.ifBlank { activeUid }, safeLang, System.currentTimeMillis())
        return Result.success(Unit)
    }

    override suspend fun linkStudentToCoach(userId: String, coachCode: String): Result<String> {
        val cleanCode = coachCode.trim().uppercase()
        if (cleanCode.isEmpty()) return Result.failure(IllegalArgumentException("Invalid coach code"))
        val coach = accountDao.findCoachByCode(cleanCode)
            ?: return Result.failure(IllegalStateException("No local coach account found for code $cleanCode. Connect online or register a coach account on this device."))
        accountDao.updateCoachLink(userId.ifBlank { activeUid }, coach.uid, coach.displayName, System.currentTimeMillis())
        return Result.success(coach.displayName)
    }

    override suspend fun unlinkCoach(userId: String): Result<Unit> {
        accountDao.updateCoachLink(userId.ifBlank { activeUid }, null, null, System.currentTimeMillis())
        return Result.success(Unit)
    }

    override fun observeCoachStudents(coachUid: String): Flow<List<UserProfile>> =
        accountDao.observeStudentsForCoach(coachUid.ifBlank { activeUid }).map { list ->
            list.map { it.toUserProfile() }
        }

    override fun observeRoutines(userId: String, isCoach: Boolean): Flow<List<WorkoutRoutine>> =
        fitnessDao.observeRoutinesForUser(userId.ifBlank { activeUid }).map { list ->
            list.map { it.toModel() }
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
        val cleanTitle = title.trim().take(80)
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("Title cannot be empty"))
        val nowMs = System.currentTimeMillis()
        fitnessDao.upsertRoutine(
            OfflineRoutineEntity(
                id = "sql_r_${UUID.randomUUID().toString().take(8)}",
                ownerId = ownerId.ifBlank { activeUid },
                coachId = coachId,
                assignedByName = assignedByName?.take(60),
                title = cleanTitle,
                description = description.trim().take(300),
                targetMusclesJson = LocalJsonCodec.encodeStringList(targetMuscles.map { it.name }.distinct().take(10)),
                difficulty = difficulty.name,
                estimatedMinutes = estimatedMinutes.coerceIn(1, 300).toLong(),
                exercisesJson = LocalJsonCodec.encodeListOfMaps(exercises.take(30).map { it.toFirestoreMap() }),
                createdAtMs = nowMs,
                updatedAtMs = nowMs
            )
        )
        accountDao.setPendingCloudSync(activeUid, true)
        return Result.success(Unit)
    }

    override suspend fun deleteRoutine(routineId: String): Result<Unit> {
        fitnessDao.deleteRoutine(routineId)
        return Result.success(Unit)
    }

    override fun observeWorkoutLogs(userId: String, isCoach: Boolean): Flow<List<WorkoutSessionLog>> =
        fitnessDao.observeWorkoutLogsForUser(userId.ifBlank { activeUid }).map { list ->
            list.map { it.toModel() }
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
        val nowMs = System.currentTimeMillis()
        fitnessDao.insertWorkoutLog(
            OfflineWorkoutLogEntity(
                id = "sql_w_${UUID.randomUUID().toString().take(8)}",
                userId = userId.ifBlank { activeUid },
                coachId = coachId,
                routineId = routineId?.takeIf { it.isNotBlank() },
                routineTitle = routineTitle.trim().take(80).ifBlank { "Training Session" },
                durationMinutes = durationMinutes.coerceIn(0, 600).toLong(),
                totalVolumeKg = totalVolumeKg.coerceIn(0.0, 500000.0),
                totalSets = totalSets.coerceIn(0, 200).toLong(),
                caloriesBurned = caloriesBurned.coerceIn(0, 5000).toLong(),
                musclesTrainedJson = LocalJsonCodec.encodeStringList(musclesTrained.map { it.name }.distinct().take(10)),
                notes = notes.trim().take(300),
                setsJson = LocalJsonCodec.encodeListOfMaps(setsPayload.take(60)),
                createdAtMs = nowMs,
                updatedAtMs = nowMs
            )
        )
        accountDao.setPendingCloudSync(activeUid, true)
        return Result.success(Unit)
    }

    override fun observeProgressMetrics(userId: String, isCoach: Boolean): Flow<List<ProgressMetric>> =
        fitnessDao.observeMetricsForUser(userId.ifBlank { activeUid }).map { list ->
            list.map { it.toModel() }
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
        val nowMs = System.currentTimeMillis()
        fitnessDao.insertMetric(
            OfflineProgressMetricEntity(
                id = "sql_m_${UUID.randomUUID().toString().take(8)}",
                userId = targetStudentUid.ifBlank { activeUid },
                coachId = coachId,
                recordedBy = activeUid,
                weightKg = weightKg.coerceIn(20.0, 350.0),
                bodyFatPercent = bodyFatPercent?.coerceIn(2.0, 70.0),
                waistCm = waistCm?.coerceIn(30.0, 250.0),
                chestCm = chestCm?.coerceIn(40.0, 250.0),
                armCm = armCm?.coerceIn(15.0, 100.0),
                bench1RmKg = bench1RmKg?.coerceIn(0.0, 500.0),
                squat1RmKg = squat1RmKg?.coerceIn(0.0, 600.0),
                deadlift1RmKg = deadlift1RmKg?.coerceIn(0.0, 600.0),
                note = note.trim().take(200),
                createdAtMs = nowMs,
                updatedAtMs = nowMs
            )
        )
        accountDao.setPendingCloudSync(activeUid, true)
        return Result.success(Unit)
    }

    override fun observeGymSessions(userId: String, isCoach: Boolean): Flow<List<GymSession>> {
        val uid = userId.ifBlank { activeUid }
        return fitnessDao.observeAllGymSessions().map { list ->
            list.map { it.toModel() }.filter { session ->
                if (isCoach) session.coachId == uid
                else uid in session.memberUids || session.coachId == uid
            }
        }
    }

    override suspend fun createGymSession(
        coachName: String,
        title: String,
        zone: String,
        scheduleLabel: String,
        capacity: Int,
        rosterStudentUids: List<String>
    ): Result<Unit> {
        val nowMs = System.currentTimeMillis()
        fitnessDao.upsertGymSession(
            OfflineGymSessionEntity(
                id = "sql_g_${UUID.randomUUID().toString().take(8)}",
                coachId = activeUid,
                coachName = coachName.trim().take(60).ifBlank { "Coach" },
                title = title.trim().take(80),
                zone = zone.trim().take(60),
                scheduleLabel = scheduleLabel.trim().take(60),
                capacity = capacity.coerceIn(1, 50).toLong(),
                memberUidsJson = LocalJsonCodec.encodeStringList((listOf(activeUid) + rosterStudentUids).distinct()),
                enrolledUidsJson = LocalJsonCodec.encodeStringList(emptyList()),
                status = GymSessionStatus.SCHEDULED.name,
                createdAtMs = nowMs,
                updatedAtMs = nowMs
            )
        )
        return Result.success(Unit)
    }

    override suspend fun toggleGymSessionEnrollment(
        sessionId: String,
        currentEnrolledUids: List<String>,
        capacity: Long
    ): Result<Unit> {
        val session = fitnessDao.getGymSession(sessionId)
            ?: return Result.failure(IllegalArgumentException("Session not found"))
        val enrolled = LocalJsonCodec.decodeStringList(session.enrolledUidsJson)
        val next = if (activeUid in enrolled) {
            enrolled - activeUid
        } else {
            if (enrolled.size >= session.capacity) {
                return Result.failure(IllegalStateException("Class is at full capacity."))
            }
            (enrolled + activeUid).distinct()
        }
        fitnessDao.upsertGymSession(
            session.copy(
                enrolledUidsJson = LocalJsonCodec.encodeStringList(next),
                updatedAtMs = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    override suspend fun updateGymSessionStatus(sessionId: String, status: GymSessionStatus): Result<Unit> {
        fitnessDao.updateGymSessionStatus(sessionId, status.name, System.currentTimeMillis())
        return Result.success(Unit)
    }

    override fun exportPortableJson(
        profile: UserProfile?,
        routines: List<WorkoutRoutine>,
        logs: List<WorkoutSessionLog>,
        metrics: List<ProgressMetric>
    ): String {
        val root = JSONObject()
        root.put("schema", "barzin-sqlite-export-v1")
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
                        for (m in 0 until musclesJson.length()) add(MuscleGroup.fromRaw(musclesJson.optString(m)))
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
                    ownerId = ownerId.ifBlank { activeUid },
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
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observePersonalization(userId: String): Flow<UserPersonalizationProfile?> =
        planDao.observePersonalization(userId.ifBlank { activeUid }).map { it?.toModel() }

    override suspend fun savePersonalization(profile: UserPersonalizationProfile): Result<Unit> {
        val uid = profile.userId.ifBlank { activeUid }
        val existing = planDao.getPersonalization(uid)
        val nowMs = System.currentTimeMillis()
        planDao.upsertPersonalization(
            OfflinePersonalizationEntity(
                userId = uid,
                coachId = profile.coachId,
                primaryGoal = profile.primaryGoal,
                ageYears = profile.ageYears,
                sexForBmr = profile.sexForBmr,
                heightCm = profile.heightCm,
                weightKg = profile.weightKg,
                targetWeightKg = profile.targetWeightKg,
                activityLevel = profile.activityLevel,
                trainingExperience = profile.trainingExperience,
                availableEquipmentJson = LocalJsonCodec.encodeStringList(profile.availableEquipment),
                preferredDaysJson = LocalJsonCodec.encodeStringList(profile.preferredDays),
                dietaryPreferencesJson = LocalJsonCodec.encodeStringList(profile.dietaryPreferences),
                allergiesJson = LocalJsonCodec.encodeStringList(profile.allergies),
                movementLimitationsJson = LocalJsonCodec.encodeStringList(profile.movementLimitations),
                weightHistoryPattern = profile.weightHistoryPattern,
                weightHistoryNotes = profile.weightHistoryNotes,
                schemaVersion = profile.schemaVersion,
                createdAtMs = existing?.createdAtMs ?: nowMs,
                updatedAtMs = nowMs
            )
        )
        accountDao.setPendingCloudSync(activeUid, true)
        return Result.success(Unit)
    }

    override fun observeAssessments(userId: String, isCoach: Boolean): Flow<List<AssessmentRecord>> =
        planDao.observeAssessments(userId.ifBlank { activeUid }).map { list ->
            list.map { it.toModel() }
        }

    override suspend fun logAssessment(record: AssessmentRecord): Result<Unit> {
        val nowMs = System.currentTimeMillis()
        val uid = record.userId.ifBlank { activeUid }
        planDao.insertAssessment(
            OfflineAssessmentEntity(
                id = "sql_a_${UUID.randomUUID().toString().take(8)}",
                userId = uid,
                coachId = record.coachId,
                recordedBy = activeUid,
                protocolId = record.protocolId,
                category = record.category,
                status = record.status,
                primaryValue = record.primaryValue,
                unit = record.unit,
                secondaryValue = record.secondaryValue,
                secondaryUnit = record.secondaryUnit,
                skipOrStopReason = record.skipOrStopReason,
                computedScoreLabel = record.computedScoreLabel,
                appliedRuleId = record.appliedRuleId,
                notes = record.notes,
                schemaVersion = record.schemaVersion,
                createdAtMs = nowMs,
                updatedAtMs = nowMs
            )
        )
        accountDao.setPendingCloudSync(activeUid, true)
        return Result.success(Unit)
    }

    override fun observeWeeklyPlan(userId: String): Flow<WeeklyTrainingPlan?> =
        planDao.observeWeeklyPlan(userId.ifBlank { activeUid }).map { it?.toModel() }

    override suspend fun saveWeeklyPlan(plan: WeeklyTrainingPlan): Result<Unit> {
        val uid = plan.userId.ifBlank { activeUid }
        val existing = planDao.getWeeklyPlan(uid)
        val nowMs = System.currentTimeMillis()
        planDao.upsertWeeklyPlan(
            OfflineWeeklyPlanEntity(
                userId = uid,
                coachId = plan.coachId,
                title = plan.title,
                goal = plan.goal,
                experience = plan.experience,
                daysJson = LocalJsonCodec.encodeListOfMaps(plan.days),
                explanationsJson = LocalJsonCodec.encodeStringList(plan.explanations),
                appliedRuleIdsJson = LocalJsonCodec.encodeStringList(plan.appliedRuleIds),
                schemaVersion = plan.schemaVersion,
                createdAtMs = existing?.createdAtMs ?: nowMs,
                updatedAtMs = nowMs
            )
        )
        accountDao.setPendingCloudSync(activeUid, true)
        return Result.success(Unit)
    }

    override fun observeNutritionConfig(userId: String): Flow<UserNutritionConfig?> =
        planDao.observeNutritionConfig(userId.ifBlank { activeUid }).map { it?.toModel() }

    override suspend fun saveNutritionConfig(config: UserNutritionConfig): Result<Unit> {
        val uid = config.userId.ifBlank { activeUid }
        val existing = planDao.getNutritionConfig(uid)
        val nowMs = System.currentTimeMillis()
        planDao.upsertNutritionConfig(
            OfflineNutritionConfigEntity(
                userId = uid,
                coachId = config.coachId,
                adjustmentMode = config.adjustmentMode,
                adjustmentValue = config.adjustmentValue,
                manualMaintenanceKcalOverride = config.manualMaintenanceKcalOverride,
                eatingPattern = config.eatingPattern,
                fastingWindowStartHour = config.fastingWindowStartHour,
                fastingWindowEndHour = config.fastingWindowEndHour,
                ketoMaxCarbsG = config.ketoMaxCarbsG,
                atkinsPhaseNetCarbCapG = config.atkinsPhaseNetCarbCapG,
                carbCycleHighCarbsG = config.carbCycleHighCarbsG,
                carbCycleLowCarbsG = config.carbCycleLowCarbsG,
                alignCarbCycleWithTrainingDays = config.alignCarbCycleWithTrainingDays,
                proteinPerKgTarget = config.proteinPerKgTarget,
                schemaVersion = config.schemaVersion,
                createdAtMs = existing?.createdAtMs ?: nowMs,
                updatedAtMs = nowMs
            )
        )
        accountDao.setPendingCloudSync(activeUid, true)
        return Result.success(Unit)
    }

    override fun observeMealLogs(userId: String): Flow<List<MealLogEntry>> =
        planDao.observeMealLogs(userId.ifBlank { activeUid }).map { list ->
            list.map { it.toModel() }
        }

    override suspend fun logMealEntry(entry: MealLogEntry): Result<Unit> {
        val nowMs = System.currentTimeMillis()
        planDao.upsertMealLog(
            OfflineMealLogEntity(
                id = "sql_ml_${UUID.randomUUID().toString().take(8)}",
                userId = entry.userId.ifBlank { activeUid },
                coachId = entry.coachId,
                dateKey = entry.dateKey,
                mealSlot = entry.mealSlot,
                itemType = entry.itemType,
                refId = entry.refId,
                itemNameEn = entry.itemNameEn,
                itemNameFa = entry.itemNameFa,
                quantityGrams = entry.quantityGrams,
                servingsCount = entry.servingsCount,
                measureLabel = entry.measureLabel,
                sourceType = entry.sourceType,
                sourceCitation = entry.sourceCitation,
                nutrientsJson = LocalJsonCodec.encodeAnyMap(entry.nutrients),
                unknownFieldCount = entry.unknownFieldCount,
                schemaVersion = entry.schemaVersion,
                createdAtMs = nowMs,
                updatedAtMs = nowMs
            )
        )
        accountDao.setPendingCloudSync(activeUid, true)
        return Result.success(Unit)
    }

    override suspend fun updateMealPortion(
        mealId: String,
        mealSlot: MealSlot,
        quantityGrams: Double,
        servingsCount: Double,
        measureLabel: String,
        nutrients: NutrientProfile,
        unknownFieldCount: Long
    ): Result<Unit> {
        val existing = planDao.getMealLogById(mealId)
            ?: return Result.failure(IllegalArgumentException("Meal entry not found"))
        planDao.upsertMealLog(
            existing.copy(
                mealSlot = mealSlot.name,
                quantityGrams = quantityGrams.coerceIn(0.0, 10000.0),
                servingsCount = servingsCount.coerceIn(0.1, 50.0),
                measureLabel = measureLabel.trim().take(80).ifBlank { "g" },
                nutrientsJson = LocalJsonCodec.encodeAnyMap(nutrients.toFirestoreMap()),
                unknownFieldCount = unknownFieldCount.coerceIn(0L, 30L),
                updatedAtMs = System.currentTimeMillis()
            )
        )
        accountDao.setPendingCloudSync(activeUid, true)
        return Result.success(Unit)
    }

    override suspend fun deleteMealEntry(mealId: String): Result<Unit> {
        planDao.deleteMealLog(mealId)
        return Result.success(Unit)
    }

    override fun observeCustomFoods(userId: String): Flow<List<CustomFoodRecord>> =
        planDao.observeCustomFoods(userId.ifBlank { activeUid }).map { list ->
            list.map { it.toModel() }
        }

    override suspend fun addCustomFood(
        userId: String,
        coachId: String?,
        nameEn: String,
        nameFa: String,
        category: String,
        servingGrams: Double,
        nutrientsPer100g: NutrientProfile
    ): Result<Unit> {
        val nowMs = System.currentTimeMillis()
        planDao.insertCustomFood(
            OfflineCustomFoodEntity(
                id = "sql_cf_${UUID.randomUUID().toString().take(8)}",
                userId = userId.ifBlank { activeUid },
                coachId = coachId,
                nameEn = nameEn.trim().take(120),
                nameFa = nameFa.trim().take(120),
                category = category.trim().take(60).ifBlank { "Custom" },
                sourceType = NutritionDataSource.USER_ESTIMATE.name,
                sourceCitation = "User Entered Estimate",
                servingGrams = servingGrams.coerceIn(1.0, 5000.0),
                nutrientsPer100gJson = LocalJsonCodec.encodeAnyMap(nutrientsPer100g.toFirestoreMap()),
                schemaVersion = 2L,
                createdAtMs = nowMs,
                updatedAtMs = nowMs
            )
        )
        accountDao.setPendingCloudSync(activeUid, true)
        return Result.success(Unit)
    }
}
