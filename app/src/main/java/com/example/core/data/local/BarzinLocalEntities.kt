package com.example.core.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.core.model.AssessmentRecord
import com.example.core.model.CustomFoodRecord
import com.example.core.model.GymSession
import com.example.core.model.MealLogEntry
import com.example.core.model.ProgressMetric
import com.example.core.model.UserNutritionConfig
import com.example.core.model.UserPersonalizationProfile
import com.example.core.model.UserProfile
import com.example.core.model.WeeklyTrainingPlan
import com.example.core.model.WorkoutRoutine
import com.example.core.model.WorkoutSessionLog
import com.google.firebase.Timestamp
import org.json.JSONArray
import org.json.JSONObject

@Entity(
    tableName = "offline_accounts",
    indices = [
        Index(value = ["usernameNormalized"], unique = true),
        Index(value = ["coachCode"])
    ]
)
data class OfflineAccountEntity(
    @PrimaryKey val uid: String,
    val username: String,
    val usernameNormalized: String,
    val passwordSalt: String,
    val passwordHash: String,
    val displayName: String,
    val role: String,
    val coachId: String? = null,
    val coachName: String? = null,
    val coachCode: String? = null,
    val specialty: String? = null,
    val gymName: String? = null,
    val preferredLanguage: String = "en",
    val pendingCloudSync: Boolean = true,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
) {
    fun toUserProfile(): UserProfile = UserProfile(
        id = uid,
        userId = uid,
        displayName = displayName,
        role = role,
        coachId = coachId,
        coachName = coachName,
        coachCode = coachCode,
        specialty = specialty,
        gymName = gymName,
        preferredLanguage = preferredLanguage,
        createdAt = Timestamp(createdAtMs / 1000, ((createdAtMs % 1000) * 1_000_000).toInt()),
        updatedAt = Timestamp(updatedAtMs / 1000, ((updatedAtMs % 1000) * 1_000_000).toInt())
    )
}

@Entity(
    tableName = "offline_routines",
    indices = [Index(value = ["ownerId"]), Index(value = ["coachId"])]
)
data class OfflineRoutineEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val coachId: String?,
    val assignedByName: String?,
    val title: String,
    val description: String,
    val targetMusclesJson: String,
    val difficulty: String,
    val estimatedMinutes: Long,
    val exercisesJson: String,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel(): WorkoutRoutine = WorkoutRoutine(
        id = id,
        ownerId = ownerId,
        coachId = coachId,
        assignedByName = assignedByName,
        title = title,
        description = description,
        targetMuscles = LocalJsonCodec.decodeStringList(targetMusclesJson),
        difficulty = difficulty,
        estimatedMinutes = estimatedMinutes,
        exercises = LocalJsonCodec.decodeListOfMaps(exercisesJson),
        createdAt = LocalJsonCodec.msToTimestamp(createdAtMs),
        updatedAt = LocalJsonCodec.msToTimestamp(updatedAtMs)
    )
}

@Entity(
    tableName = "offline_workout_logs",
    indices = [Index(value = ["userId"]), Index(value = ["coachId"])]
)
data class OfflineWorkoutLogEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val coachId: String?,
    val routineId: String?,
    val routineTitle: String,
    val durationMinutes: Long,
    val totalVolumeKg: Double,
    val totalSets: Long,
    val caloriesBurned: Long,
    val musclesTrainedJson: String,
    val notes: String,
    val setsJson: String,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel(): WorkoutSessionLog = WorkoutSessionLog(
        id = id,
        userId = userId,
        coachId = coachId,
        routineId = routineId,
        routineTitle = routineTitle,
        durationMinutes = durationMinutes,
        totalVolumeKg = totalVolumeKg,
        totalSets = totalSets,
        caloriesBurned = caloriesBurned,
        musclesTrained = LocalJsonCodec.decodeStringList(musclesTrainedJson),
        notes = notes,
        sets = LocalJsonCodec.decodeListOfMaps(setsJson),
        createdAt = LocalJsonCodec.msToTimestamp(createdAtMs),
        updatedAt = LocalJsonCodec.msToTimestamp(updatedAtMs)
    )
}

@Entity(
    tableName = "offline_progress_metrics",
    indices = [Index(value = ["userId"]), Index(value = ["coachId"])]
)
data class OfflineProgressMetricEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val coachId: String?,
    val recordedBy: String,
    val weightKg: Double,
    val bodyFatPercent: Double?,
    val waistCm: Double?,
    val chestCm: Double?,
    val armCm: Double?,
    val bench1RmKg: Double?,
    val squat1RmKg: Double?,
    val deadlift1RmKg: Double?,
    val note: String,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel(): ProgressMetric = ProgressMetric(
        id = id,
        userId = userId,
        coachId = coachId,
        recordedBy = recordedBy,
        weightKg = weightKg,
        bodyFatPercent = bodyFatPercent,
        waistCm = waistCm,
        chestCm = chestCm,
        armCm = armCm,
        bench1RmKg = bench1RmKg,
        squat1RmKg = squat1RmKg,
        deadlift1RmKg = deadlift1RmKg,
        note = note,
        createdAt = LocalJsonCodec.msToTimestamp(createdAtMs),
        updatedAt = LocalJsonCodec.msToTimestamp(updatedAtMs)
    )
}

@Entity(
    tableName = "offline_gym_sessions",
    indices = [Index(value = ["coachId"])]
)
data class OfflineGymSessionEntity(
    @PrimaryKey val id: String,
    val coachId: String,
    val coachName: String,
    val title: String,
    val zone: String,
    val scheduleLabel: String,
    val capacity: Long,
    val memberUidsJson: String,
    val enrolledUidsJson: String,
    val status: String,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel(): GymSession = GymSession(
        id = id,
        coachId = coachId,
        coachName = coachName,
        title = title,
        zone = zone,
        scheduleLabel = scheduleLabel,
        capacity = capacity,
        memberUids = LocalJsonCodec.decodeStringList(memberUidsJson),
        enrolledUids = LocalJsonCodec.decodeStringList(enrolledUidsJson),
        status = status,
        createdAt = LocalJsonCodec.msToTimestamp(createdAtMs),
        updatedAt = LocalJsonCodec.msToTimestamp(updatedAtMs)
    )
}

@Entity(tableName = "offline_personalization")
data class OfflinePersonalizationEntity(
    @PrimaryKey val userId: String,
    val coachId: String?,
    val primaryGoal: String,
    val ageYears: Long?,
    val sexForBmr: String,
    val heightCm: Double?,
    val weightKg: Double?,
    val targetWeightKg: Double?,
    val activityLevel: String,
    val trainingExperience: String,
    val availableEquipmentJson: String,
    val preferredDaysJson: String,
    val dietaryPreferencesJson: String,
    val allergiesJson: String,
    val movementLimitationsJson: String,
    val weightHistoryPattern: String,
    val weightHistoryNotes: String,
    val schemaVersion: Long,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel(): UserPersonalizationProfile = UserPersonalizationProfile(
        id = userId,
        userId = userId,
        coachId = coachId,
        primaryGoal = primaryGoal,
        ageYears = ageYears,
        sexForBmr = sexForBmr,
        heightCm = heightCm,
        weightKg = weightKg,
        targetWeightKg = targetWeightKg,
        activityLevel = activityLevel,
        trainingExperience = trainingExperience,
        availableEquipment = LocalJsonCodec.decodeStringList(availableEquipmentJson),
        preferredDays = LocalJsonCodec.decodeStringList(preferredDaysJson),
        dietaryPreferences = LocalJsonCodec.decodeStringList(dietaryPreferencesJson),
        allergies = LocalJsonCodec.decodeStringList(allergiesJson),
        movementLimitations = LocalJsonCodec.decodeStringList(movementLimitationsJson),
        weightHistoryPattern = weightHistoryPattern,
        weightHistoryNotes = weightHistoryNotes,
        schemaVersion = schemaVersion,
        createdAt = LocalJsonCodec.msToTimestamp(createdAtMs),
        updatedAt = LocalJsonCodec.msToTimestamp(updatedAtMs)
    )
}

@Entity(
    tableName = "offline_assessments",
    indices = [Index(value = ["userId"]), Index(value = ["coachId"])]
)
data class OfflineAssessmentEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val coachId: String?,
    val recordedBy: String,
    val protocolId: String,
    val category: String,
    val status: String,
    val primaryValue: Double?,
    val unit: String,
    val secondaryValue: Double?,
    val secondaryUnit: String?,
    val skipOrStopReason: String,
    val computedScoreLabel: String?,
    val appliedRuleId: String?,
    val notes: String,
    val schemaVersion: Long,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel(): AssessmentRecord = AssessmentRecord(
        id = id,
        userId = userId,
        coachId = coachId,
        recordedBy = recordedBy,
        protocolId = protocolId,
        category = category,
        status = status,
        primaryValue = primaryValue,
        unit = unit,
        secondaryValue = secondaryValue,
        secondaryUnit = secondaryUnit,
        skipOrStopReason = skipOrStopReason,
        computedScoreLabel = computedScoreLabel,
        appliedRuleId = appliedRuleId,
        notes = notes,
        schemaVersion = schemaVersion,
        createdAt = LocalJsonCodec.msToTimestamp(createdAtMs),
        updatedAt = LocalJsonCodec.msToTimestamp(updatedAtMs)
    )
}

@Entity(tableName = "offline_weekly_plans")
data class OfflineWeeklyPlanEntity(
    @PrimaryKey val userId: String,
    val coachId: String?,
    val title: String,
    val goal: String,
    val experience: String,
    val daysJson: String,
    val explanationsJson: String,
    val appliedRuleIdsJson: String,
    val schemaVersion: Long,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel(): WeeklyTrainingPlan = WeeklyTrainingPlan(
        id = userId,
        userId = userId,
        coachId = coachId,
        title = title,
        goal = goal,
        experience = experience,
        days = LocalJsonCodec.decodeListOfMaps(daysJson),
        explanations = LocalJsonCodec.decodeStringList(explanationsJson),
        appliedRuleIds = LocalJsonCodec.decodeStringList(appliedRuleIdsJson),
        schemaVersion = schemaVersion,
        createdAt = LocalJsonCodec.msToTimestamp(createdAtMs),
        updatedAt = LocalJsonCodec.msToTimestamp(updatedAtMs)
    )
}

@Entity(tableName = "offline_nutrition_configs")
data class OfflineNutritionConfigEntity(
    @PrimaryKey val userId: String,
    val coachId: String?,
    val adjustmentMode: String,
    val adjustmentValue: Double,
    val manualMaintenanceKcalOverride: Double?,
    val eatingPattern: String,
    val fastingWindowStartHour: Long,
    val fastingWindowEndHour: Long,
    val ketoMaxCarbsG: Long,
    val atkinsPhaseNetCarbCapG: Long,
    val carbCycleHighCarbsG: Long,
    val carbCycleLowCarbsG: Long,
    val alignCarbCycleWithTrainingDays: Boolean,
    val proteinPerKgTarget: Double,
    val schemaVersion: Long,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel(): UserNutritionConfig = UserNutritionConfig(
        id = userId,
        userId = userId,
        coachId = coachId,
        adjustmentMode = adjustmentMode,
        adjustmentValue = adjustmentValue,
        manualMaintenanceKcalOverride = manualMaintenanceKcalOverride,
        eatingPattern = eatingPattern,
        fastingWindowStartHour = fastingWindowStartHour,
        fastingWindowEndHour = fastingWindowEndHour,
        ketoMaxCarbsG = ketoMaxCarbsG,
        atkinsPhaseNetCarbCapG = atkinsPhaseNetCarbCapG,
        carbCycleHighCarbsG = carbCycleHighCarbsG,
        carbCycleLowCarbsG = carbCycleLowCarbsG,
        alignCarbCycleWithTrainingDays = alignCarbCycleWithTrainingDays,
        proteinPerKgTarget = proteinPerKgTarget,
        schemaVersion = schemaVersion,
        createdAt = LocalJsonCodec.msToTimestamp(createdAtMs),
        updatedAt = LocalJsonCodec.msToTimestamp(updatedAtMs)
    )
}

@Entity(
    tableName = "offline_meal_logs",
    indices = [Index(value = ["userId"]), Index(value = ["dateKey"])]
)
data class OfflineMealLogEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val coachId: String?,
    val dateKey: String,
    val mealSlot: String,
    val itemType: String,
    val refId: String,
    val itemNameEn: String,
    val itemNameFa: String,
    val quantityGrams: Double,
    val servingsCount: Double,
    val measureLabel: String,
    val sourceType: String,
    val sourceCitation: String,
    val nutrientsJson: String,
    val unknownFieldCount: Long,
    val schemaVersion: Long,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel(): MealLogEntry = MealLogEntry(
        id = id,
        userId = userId,
        coachId = coachId,
        dateKey = dateKey,
        mealSlot = mealSlot,
        itemType = itemType,
        refId = refId,
        itemNameEn = itemNameEn,
        itemNameFa = itemNameFa,
        quantityGrams = quantityGrams,
        servingsCount = servingsCount,
        measureLabel = measureLabel,
        sourceType = sourceType,
        sourceCitation = sourceCitation,
        nutrients = LocalJsonCodec.decodeAnyMap(nutrientsJson),
        unknownFieldCount = unknownFieldCount,
        schemaVersion = schemaVersion,
        createdAt = LocalJsonCodec.msToTimestamp(createdAtMs),
        updatedAt = LocalJsonCodec.msToTimestamp(updatedAtMs)
    )
}

@Entity(
    tableName = "offline_custom_foods",
    indices = [Index(value = ["userId"])]
)
data class OfflineCustomFoodEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val coachId: String?,
    val nameEn: String,
    val nameFa: String,
    val category: String,
    val sourceType: String,
    val sourceCitation: String,
    val servingGrams: Double,
    val nutrientsPer100gJson: String,
    val schemaVersion: Long,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel(): CustomFoodRecord = CustomFoodRecord(
        id = id,
        userId = userId,
        coachId = coachId,
        nameEn = nameEn,
        nameFa = nameFa,
        category = category,
        sourceType = sourceType,
        sourceCitation = sourceCitation,
        servingGrams = servingGrams,
        nutrientsPer100g = LocalJsonCodec.decodeAnyMap(nutrientsPer100gJson),
        schemaVersion = schemaVersion,
        createdAt = LocalJsonCodec.msToTimestamp(createdAtMs),
        updatedAt = LocalJsonCodec.msToTimestamp(updatedAtMs)
    )
}

object LocalJsonCodec {
    fun timestampToMs(ts: Timestamp?): Long =
        ts?.let { it.seconds * 1000L + it.nanoseconds / 1_000_000L } ?: System.currentTimeMillis()

    fun msToTimestamp(ms: Long): Timestamp =
        Timestamp(ms / 1000L, ((ms % 1000L) * 1_000_000L).toInt())

    fun encodeStringList(items: List<String>): String = JSONArray(items).toString()

    fun decodeStringList(raw: String): List<String> = runCatching {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) add(arr.optString(i))
        }
    }.getOrDefault(emptyList())

    fun encodeListOfMaps(items: List<Map<String, Any>>): String {
        val arr = JSONArray()
        items.forEach { arr.put(encodeMapToJson(it)) }
        return arr.toString()
    }

    fun decodeListOfMaps(raw: String): List<Map<String, Any>> = runCatching {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                add(jsonObjectToMap(obj))
            }
        }
    }.getOrDefault(emptyList())

    fun encodeAnyMap(map: Map<String, Any>): String = encodeMapToJson(map).toString()

    fun decodeAnyMap(raw: String): Map<String, Any> = runCatching {
        jsonObjectToMap(JSONObject(raw))
    }.getOrDefault(emptyMap())

    private fun encodeMapToJson(map: Map<String, Any>): JSONObject {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, encodeAny(v)) }
        return obj
    }

    private fun encodeAny(value: Any?): Any = when (value) {
        null -> JSONObject.NULL
        is Map<*, *> -> JSONObject().apply {
            value.forEach { (k, v) -> if (k is String) put(k, encodeAny(v)) }
        }
        is List<*> -> JSONArray().apply {
            value.forEach { put(encodeAny(it)) }
        }
        else -> value
    }

    private fun jsonObjectToMap(obj: JSONObject): Map<String, Any> {
        val out = LinkedHashMap<String, Any>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val v = obj.opt(k)
            if (v != null && v != JSONObject.NULL) {
                out[k] = decodeJsonVal(v)
            }
        }
        return out
    }

    private fun decodeJsonVal(v: Any): Any = when (v) {
        is JSONObject -> jsonObjectToMap(v)
        is JSONArray -> buildList<Any> {
            for (i in 0 until v.length()) {
                val item = v.opt(i)
                if (item != null && item != JSONObject.NULL) add(decodeJsonVal(item))
            }
        }
        is Int -> v.toLong()
        else -> v
    }
}
