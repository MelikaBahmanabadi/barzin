package com.example.core.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class PrimaryGoal {
    FAT_LOSS,
    WEIGHT_GAIN,
    MUSCLE_GAIN,
    WEIGHT_MAINTENANCE,
    STRENGTH,
    MOBILITY,
    GENERAL_FITNESS;

    companion object {
        fun fromRaw(raw: String?): PrimaryGoal =
            entries.firstOrNull { it.name == raw } ?: GENERAL_FITNESS
    }
}

enum class BiologicalSexForBmr {
    UNSPECIFIED,
    MALE,
    FEMALE;

    companion object {
        fun fromRaw(raw: String?): BiologicalSexForBmr =
            entries.firstOrNull { it.name == raw } ?: UNSPECIFIED
    }
}

enum class ActivityLevel(val multiplier: Double) {
    SEDENTARY(1.2),
    LIGHT(1.375),
    MODERATE(1.55),
    ACTIVE(1.725),
    VERY_ACTIVE(1.9);

    companion object {
        fun fromRaw(raw: String?): ActivityLevel =
            entries.firstOrNull { it.name == raw } ?: MODERATE
    }
}

enum class TrainingExperience {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED;

    companion object {
        fun fromRaw(raw: String?): TrainingExperience =
            entries.firstOrNull { it.name == raw } ?: BEGINNER
    }
}

enum class EquipmentType {
    BODYWEIGHT,
    DUMBBELL,
    BARBELL,
    CABLE,
    MACHINE,
    KETTLEBELL,
    RESISTANCE_BAND;

    companion object {
        fun fromRaw(raw: String?): EquipmentType? =
            entries.firstOrNull { it.name == raw }
    }
}

enum class MovementPattern {
    HORIZONTAL_PUSH,
    HORIZONTAL_PULL,
    VERTICAL_PUSH,
    VERTICAL_PULL,
    SQUAT,
    HINGE,
    CORE_STABILITY,
    CONDITIONING,
    MOBILITY;

    companion object {
        fun fromRaw(raw: String?): MovementPattern =
            entries.firstOrNull { it.name == raw } ?: HORIZONTAL_PUSH
    }
}

enum class DietaryPreference {
    NONE,
    HIGH_PROTEIN,
    VEGETARIAN,
    VEGAN,
    PESCATARIAN,
    HALAL_PERSIAN,
    LOW_CARB;

    companion object {
        fun fromRaw(raw: String?): DietaryPreference? =
            entries.firstOrNull { it.name == raw }
    }
}

enum class Weekday(val shortCode: String, val orderIndex: Int) {
    MON("Mon", 0),
    TUE("Tue", 1),
    WED("Wed", 2),
    THU("Thu", 3),
    FRI("Fri", 4),
    SAT("Sat", 5),
    SUN("Sun", 6);

    companion object {
        fun fromRaw(raw: String?): Weekday? =
            entries.firstOrNull { it.name == raw }
    }
}

enum class WeightHistoryPattern {
    NONE,
    STEADY,
    YO_YO_CYCLING;

    companion object {
        fun fromRaw(raw: String?): WeightHistoryPattern =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

@Keep
@IgnoreExtraProperties
data class UserPersonalizationProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val coachId: String? = null,
    val primaryGoal: String = PrimaryGoal.GENERAL_FITNESS.name,
    val ageYears: Long? = null,
    val sexForBmr: String = BiologicalSexForBmr.UNSPECIFIED.name,
    val heightCm: Double? = null,
    val weightKg: Double? = null,
    val targetWeightKg: Double? = null,
    val activityLevel: String = ActivityLevel.MODERATE.name,
    val trainingExperience: String = TrainingExperience.BEGINNER.name,
    val availableEquipment: List<String> = listOf(
        EquipmentType.BODYWEIGHT.name,
        EquipmentType.DUMBBELL.name,
        EquipmentType.BARBELL.name
    ),
    val preferredDays: List<String> = listOf(
        Weekday.MON.name,
        Weekday.WED.name,
        Weekday.FRI.name
    ),
    val dietaryPreferences: List<String> = emptyList(),
    val allergies: List<String> = emptyList(),
    val movementLimitations: List<String> = emptyList(),
    val weightHistoryPattern: String = WeightHistoryPattern.NONE.name,
    val weightHistoryNotes: String = "",
    val schemaVersion: Long = 2L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedGoal: PrimaryGoal get() = PrimaryGoal.fromRaw(primaryGoal)
    val parsedSex: BiologicalSexForBmr get() = BiologicalSexForBmr.fromRaw(sexForBmr)
    val parsedActivity: ActivityLevel get() = ActivityLevel.fromRaw(activityLevel)
    val parsedExperience: TrainingExperience get() = TrainingExperience.fromRaw(trainingExperience)
    val parsedEquipment: Set<EquipmentType>
        get() = availableEquipment.mapNotNull { EquipmentType.fromRaw(it) }.toSet()
            .ifEmpty { setOf(EquipmentType.BODYWEIGHT) }
    val parsedDays: List<Weekday>
        get() = preferredDays.mapNotNull { Weekday.fromRaw(it) }
            .distinct()
            .sortedBy { it.orderIndex }
            .ifEmpty { listOf(Weekday.MON, Weekday.WED, Weekday.FRI) }
    val parsedDietaryPreferences: Set<DietaryPreference>
        get() = dietaryPreferences.mapNotNull { DietaryPreference.fromRaw(it) }.toSet()
    val parsedWeightHistoryPattern: WeightHistoryPattern
        get() = WeightHistoryPattern.fromRaw(weightHistoryPattern)
}

data class PlanInfluenceFactor(
    val factorKey: String,
    val summary: String
)

data class ProposedPlanDiff(
    val title: String,
    val items: List<String>
)

enum class PlannedSessionStatus {
    PLANNED,
    COMPLETED,
    SKIPPED;

    companion object {
        fun fromRaw(raw: String?): PlannedSessionStatus =
            entries.firstOrNull { it.name == raw } ?: PLANNED
    }
}

@Keep
@IgnoreExtraProperties
data class PlannedExerciseSlot(
    val exerciseId: String = "",
    val name: String = "",
    val persianName: String = "",
    val muscleGroup: String = MuscleGroup.CHEST.name,
    val movementPattern: String = MovementPattern.HORIZONTAL_PUSH.name,
    val equipment: String = EquipmentType.BODYWEIGHT.name,
    val sets: Long = 3L,
    val reps: String = "8-12",
    val targetLoadKg: Double? = null,
    val durationMinutes: Long? = null,
    val restSeconds: Long = 90L,
    val substitutedFromId: String? = null,
    val substitutionReason: String? = null
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "exerciseId" to exerciseId,
        "name" to name,
        "persianName" to persianName,
        "muscleGroup" to muscleGroup,
        "movementPattern" to movementPattern,
        "equipment" to equipment,
        "sets" to sets,
        "reps" to reps,
        "targetLoadKg" to targetLoadKg,
        "durationMinutes" to durationMinutes,
        "restSeconds" to restSeconds,
        "substitutedFromId" to substitutedFromId,
        "substitutionReason" to substitutionReason
    ).filterValues { it != null } as Map<String, Any>

    companion object {
        fun fromMap(map: Map<String, Any>): PlannedExerciseSlot = PlannedExerciseSlot(
            exerciseId = map["exerciseId"] as? String ?: "",
            name = map["name"] as? String ?: "",
            persianName = map["persianName"] as? String ?: "",
            muscleGroup = map["muscleGroup"] as? String ?: MuscleGroup.CHEST.name,
            movementPattern = map["movementPattern"] as? String ?: MovementPattern.HORIZONTAL_PUSH.name,
            equipment = map["equipment"] as? String ?: EquipmentType.BODYWEIGHT.name,
            sets = (map["sets"] as? Number)?.toLong() ?: 3L,
            reps = map["reps"] as? String ?: "8-12",
            targetLoadKg = (map["targetLoadKg"] as? Number)?.toDouble(),
            durationMinutes = (map["durationMinutes"] as? Number)?.toLong(),
            restSeconds = (map["restSeconds"] as? Number)?.toLong() ?: 90L,
            substitutedFromId = map["substitutedFromId"] as? String,
            substitutionReason = map["substitutionReason"] as? String
        )
    }
}

@Keep
@IgnoreExtraProperties
data class WeeklyPlanDay(
    val weekday: String = Weekday.MON.name,
    val focusTitle: String = "",
    val sessionType: String = "TRAINING",
    val status: String = PlannedSessionStatus.PLANNED.name,
    val estimatedMinutes: Long = 45L,
    val exercises: List<Map<String, Any>> = emptyList(),
    val adaptationNotes: List<String> = emptyList()
) {
    val parsedDay: Weekday get() = Weekday.fromRaw(weekday) ?: Weekday.MON
    val parsedStatus: PlannedSessionStatus get() = PlannedSessionStatus.fromRaw(status)
    val parsedExercises: List<PlannedExerciseSlot>
        get() = exercises.map { PlannedExerciseSlot.fromMap(it) }

    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "weekday" to weekday,
        "focusTitle" to focusTitle.take(80),
        "sessionType" to sessionType.take(30),
        "status" to status,
        "estimatedMinutes" to estimatedMinutes.coerceIn(0L, 300L),
        "exercises" to exercises.take(15),
        "adaptationNotes" to adaptationNotes.take(8).map { it.take(180) }
    )

    companion object {
        @Suppress("UNCHECKED_CAST")
        fun fromMap(map: Map<String, Any>): WeeklyPlanDay = WeeklyPlanDay(
            weekday = map["weekday"] as? String ?: Weekday.MON.name,
            focusTitle = map["focusTitle"] as? String ?: "",
            sessionType = map["sessionType"] as? String ?: "TRAINING",
            status = map["status"] as? String ?: PlannedSessionStatus.PLANNED.name,
            estimatedMinutes = (map["estimatedMinutes"] as? Number)?.toLong() ?: 45L,
            exercises = (map["exercises"] as? List<*>)?.mapNotNull { it as? Map<String, Any> } ?: emptyList(),
            adaptationNotes = (map["adaptationNotes"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        )
    }
}

@Keep
@IgnoreExtraProperties
data class WeeklyTrainingPlan(
    @DocumentId val id: String = "",
    val userId: String = "",
    val coachId: String? = null,
    val title: String = "",
    val goal: String = PrimaryGoal.GENERAL_FITNESS.name,
    val experience: String = TrainingExperience.BEGINNER.name,
    val days: List<Map<String, Any>> = emptyList(),
    val explanations: List<String> = emptyList(),
    val appliedRuleIds: List<String> = emptyList(),
    val schemaVersion: Long = 2L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedDays: List<WeeklyPlanDay>
        get() = days.map { WeeklyPlanDay.fromMap(it) }
            .sortedBy { it.parsedDay.orderIndex }
}
