package com.example.core.model

import androidx.annotation.Keep
import com.example.core.i18n.AppStrings
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class UserRole {
    STUDENT, COACH;

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.name == raw } ?: STUDENT
    }
}

enum class MuscleGroup {
    CHEST, BACK, LEGS, SHOULDERS, ARMS, CORE, CARDIO;

    fun label(s: AppStrings): String = when (this) {
        CHEST -> s.muscleChest
        BACK -> s.muscleBack
        LEGS -> s.muscleLegs
        SHOULDERS -> s.muscleShoulders
        ARMS -> s.muscleArms
        CORE -> s.muscleCore
        CARDIO -> s.muscleCardio
    }

    companion object {
        fun fromRaw(raw: String?): MuscleGroup =
            entries.firstOrNull { it.name == raw } ?: CHEST
    }
}

enum class RoutineDifficulty {
    BEGINNER, INTERMEDIATE, ADVANCED;

    fun label(s: AppStrings): String = when (this) {
        BEGINNER -> s.difficultyBeginner
        INTERMEDIATE -> s.difficultyIntermediate
        ADVANCED -> s.difficultyAdvanced
    }

    companion object {
        fun fromRaw(raw: String?): RoutineDifficulty =
            entries.firstOrNull { it.name == raw } ?: INTERMEDIATE
    }
}

enum class GymSessionStatus {
    SCHEDULED, IN_PROGRESS, COMPLETED;

    fun label(s: AppStrings): String = when (this) {
        SCHEDULED -> s.statusScheduled
        IN_PROGRESS -> s.statusInProgress
        COMPLETED -> s.statusCompleted
    }

    companion object {
        fun fromRaw(raw: String?): GymSessionStatus =
            entries.firstOrNull { it.name == raw } ?: SCHEDULED
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val role: String = UserRole.STUDENT.name,
    val coachId: String? = null,
    val coachName: String? = null,
    val coachCode: String? = null,
    val specialty: String? = null,
    val gymName: String? = null,
    val preferredLanguage: String = "en",
    val heightCm: Double? = null,
    val targetWeightKg: Double? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val userRole: UserRole get() = UserRole.fromRaw(role)
}

@Keep
@IgnoreExtraProperties
data class CoachDirectoryEntry(
    @DocumentId val id: String = "",
    val coachId: String = "",
    val coachName: String = "",
    val specialty: String = "",
    val gymName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorkoutRoutine(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val coachId: String? = null,
    val assignedByName: String? = null,
    val title: String = "",
    val description: String = "",
    val targetMuscles: List<String> = emptyList(),
    val difficulty: String = RoutineDifficulty.INTERMEDIATE.name,
    val estimatedMinutes: Long = 45L,
    val exercises: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedExercises: List<RoutineExerciseItem>
        get() = exercises.map { map ->
            RoutineExerciseItem(
                exerciseId = map["exerciseId"] as? String ?: "",
                name = map["name"] as? String ?: "",
                muscleGroup = MuscleGroup.fromRaw(map["muscleGroup"] as? String),
                sets = (map["sets"] as? Number)?.toInt() ?: 3,
                reps = map["reps"] as? String ?: "8-12",
                restSeconds = (map["restSeconds"] as? Number)?.toInt() ?: 90,
                supersetGroup = map["supersetGroup"] as? String ?: ""
            )
        }
}

data class RoutineExerciseItem(
    val exerciseId: String,
    val name: String,
    val muscleGroup: MuscleGroup,
    val sets: Int = 3,
    val reps: String = "8-12",
    val restSeconds: Int = 90,
    val supersetGroup: String = ""
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "exerciseId" to exerciseId,
        "name" to name,
        "muscleGroup" to muscleGroup.name,
        "sets" to sets.toLong(),
        "reps" to reps,
        "restSeconds" to restSeconds.toLong(),
        "supersetGroup" to supersetGroup
    )
}

@Keep
@IgnoreExtraProperties
data class WorkoutSessionLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val coachId: String? = null,
    val routineId: String? = null,
    val routineTitle: String = "",
    val durationMinutes: Long = 0L,
    val totalVolumeKg: Double = 0.0,
    val totalSets: Long = 0L,
    val caloriesBurned: Long = 0L,
    val musclesTrained: List<String> = emptyList(),
    val notes: String = "",
    val sets: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProgressMetric(
    @DocumentId val id: String = "",
    val userId: String = "",
    val coachId: String? = null,
    val recordedBy: String = "",
    val weightKg: Double = 0.0,
    val bodyFatPercent: Double? = null,
    val waistCm: Double? = null,
    val chestCm: Double? = null,
    val armCm: Double? = null,
    val bench1RmKg: Double? = null,
    val squat1RmKg: Double? = null,
    val deadlift1RmKg: Double? = null,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GymSession(
    @DocumentId val id: String = "",
    val coachId: String = "",
    val coachName: String = "",
    val title: String = "",
    val zone: String = "",
    val scheduleLabel: String = "",
    val capacity: Long = 10L,
    val memberUids: List<String> = emptyList(),
    val enrolledUids: List<String> = emptyList(),
    val status: String = GymSessionStatus.SCHEDULED.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: GymSessionStatus get() = GymSessionStatus.fromRaw(status)
}

data class ExerciseCatalogItem(
    val id: String,
    val name: String,
    val muscleGroup: MuscleGroup,
    val equipment: String,
    val cue: String,
    val defaultSets: Int = 3,
    val defaultReps: String = "8-12",
    val persianName: String = name,
    val movementPattern: MovementPattern = MovementPattern.HORIZONTAL_PUSH,
    val supportedGoals: Set<PrimaryGoal> = setOf(PrimaryGoal.GENERAL_FITNESS, PrimaryGoal.MUSCLE_GAIN),
    val difficulty: RoutineDifficulty = RoutineDifficulty.INTERMEDIATE,
    val equipmentType: EquipmentType = EquipmentType.BODYWEIGHT,
    val techniqueSteps: List<String> = listOf(cue),
    val alternativeIds: List<String> = emptyList(),
    val defaultRestSeconds: Int = 90,
    val defaultDurationMinutes: Int? = null
) {
    fun localizedName(langCode: String): String = if (langCode == "fa") persianName else name
}

object OpenGymExerciseCatalog {
    val exercises: List<ExerciseCatalogItem> = listOf(
        ExerciseCatalogItem(
            id = "bench_press",
            name = "Barbell Bench Press",
            persianName = "پرس سینه هالتر",
            muscleGroup = MuscleGroup.CHEST,
            equipment = "Barbell",
            equipmentType = EquipmentType.BARBELL,
            movementPattern = MovementPattern.HORIZONTAL_PUSH,
            supportedGoals = setOf(PrimaryGoal.STRENGTH, PrimaryGoal.MUSCLE_GAIN, PrimaryGoal.WEIGHT_GAIN, PrimaryGoal.GENERAL_FITNESS),
            difficulty = RoutineDifficulty.INTERMEDIATE,
            cue = "Retract scapulae, lower to mid-chest, drive vertically",
            techniqueSteps = listOf(
                "Lie flat with eyes under the bar and feet planted firmly.",
                "Pinch shoulder blades back and down into the bench.",
                "Lower the bar under a 2-second control to the lower-mid sternum.",
                "Press back up to lockout while maintaining upper-back tightness."
            ),
            alternativeIds = listOf("incline_db_press", "push_ups", "band_chest_press"),
            defaultSets = 4,
            defaultReps = "6-8",
            defaultRestSeconds = 120
        ),
        ExerciseCatalogItem(
            id = "incline_db_press",
            name = "Incline Dumbbell Press",
            persianName = "پرس بالاسینه دمبل",
            muscleGroup = MuscleGroup.CHEST,
            equipment = "Dumbbell",
            equipmentType = EquipmentType.DUMBBELL,
            movementPattern = MovementPattern.HORIZONTAL_PUSH,
            supportedGoals = setOf(PrimaryGoal.MUSCLE_GAIN, PrimaryGoal.FAT_LOSS, PrimaryGoal.WEIGHT_GAIN, PrimaryGoal.GENERAL_FITNESS),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "30-degree bench angle, controlled 2s eccentric",
            techniqueSteps = listOf(
                "Set bench to ~30 degrees and kick dumbbells cleanly to shoulder height.",
                "Keep elbows tucked ~45 degrees from your torso.",
                "Lower slowly to chest level and press smoothly without clanging weights."
            ),
            alternativeIds = listOf("push_ups", "bench_press", "band_chest_press"),
            defaultSets = 3,
            defaultReps = "8-12",
            defaultRestSeconds = 90
        ),
        ExerciseCatalogItem(
            id = "push_ups",
            name = "Controlled Tempo Push-Up",
            persianName = "شنا سوئدی کنترل‌شده",
            muscleGroup = MuscleGroup.CHEST,
            equipment = "Bodyweight",
            equipmentType = EquipmentType.BODYWEIGHT,
            movementPattern = MovementPattern.HORIZONTAL_PUSH,
            supportedGoals = setOf(PrimaryGoal.FAT_LOSS, PrimaryGoal.MUSCLE_GAIN, PrimaryGoal.GENERAL_FITNESS, PrimaryGoal.WEIGHT_MAINTENANCE),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "Brace glutes and core, lower chest to floor, press cleanly",
            techniqueSteps = listOf(
                "Place hands slightly wider than shoulders with fingers spread.",
                "Keep a straight line from heels to crown of head.",
                "Lower for 2 seconds and press through full protraction."
            ),
            alternativeIds = listOf("incline_db_press", "band_chest_press", "bench_press"),
            defaultSets = 3,
            defaultReps = "10-15",
            defaultRestSeconds = 75
        ),
        ExerciseCatalogItem(
            id = "band_chest_press",
            name = "Resistance Band Chest Press",
            persianName = "پرس سینه با کش ورزشی",
            muscleGroup = MuscleGroup.CHEST,
            equipment = "Resistance Band",
            equipmentType = EquipmentType.RESISTANCE_BAND,
            movementPattern = MovementPattern.HORIZONTAL_PUSH,
            supportedGoals = setOf(PrimaryGoal.MOBILITY, PrimaryGoal.FAT_LOSS, PrimaryGoal.GENERAL_FITNESS),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "Anchor behind upper back, press forward with steady tension",
            techniqueSteps = listOf(
                "Anchor band securely at chest height behind you.",
                "Step into a staggered stance for balance.",
                "Press hands forward and slightly inward, then control the return."
            ),
            alternativeIds = listOf("push_ups", "incline_db_press"),
            defaultSets = 3,
            defaultReps = "12-15",
            defaultRestSeconds = 60
        ),
        ExerciseCatalogItem(
            id = "cable_fly",
            name = "Cable Chest Fly",
            persianName = "فلای سینه با سیم‌کش",
            muscleGroup = MuscleGroup.CHEST,
            equipment = "Cable",
            equipmentType = EquipmentType.CABLE,
            movementPattern = MovementPattern.HORIZONTAL_PUSH,
            supportedGoals = setOf(PrimaryGoal.MUSCLE_GAIN, PrimaryGoal.FAT_LOSS, PrimaryGoal.WEIGHT_MAINTENANCE),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "Soft elbow bend, squeeze peak contraction",
            techniqueSteps = listOf(
                "Set pulleys at shoulder height and take one controlled step forward.",
                "Keep a soft 15-degree elbow bend as arms arc together.",
                "Pause 1 second at mid-chest before opening under control."
            ),
            alternativeIds = listOf("push_ups", "incline_db_press", "band_chest_press"),
            defaultSets = 3,
            defaultReps = "12-15",
            defaultRestSeconds = 60
        ),
        ExerciseCatalogItem(
            id = "deadlift",
            name = "Conventional Deadlift",
            persianName = "ددلیفت کلاسیک هالتر",
            muscleGroup = MuscleGroup.BACK,
            equipment = "Barbell",
            equipmentType = EquipmentType.BARBELL,
            movementPattern = MovementPattern.HINGE,
            supportedGoals = setOf(PrimaryGoal.STRENGTH, PrimaryGoal.MUSCLE_GAIN, PrimaryGoal.WEIGHT_GAIN),
            difficulty = RoutineDifficulty.ADVANCED,
            cue = "Brace core, pull slack out of bar, push floor away",
            techniqueSteps = listOf(
                "Stand with midfoot under the bar and grip just outside shins.",
                "Take a deep 360-degree breath, wedge hips, and pull bar slack out.",
                "Push the floor away while keeping the bar dragging along thighs."
            ),
            alternativeIds = listOf("kb_deadlift", "rdl", "glute_bridge"),
            defaultSets = 4,
            defaultReps = "5",
            defaultRestSeconds = 150
        ),
        ExerciseCatalogItem(
            id = "kb_deadlift",
            name = "Kettlebell / Dumbbell Hinge Deadlift",
            persianName = "ددلیفت کتل‌بل یا دمبل",
            muscleGroup = MuscleGroup.BACK,
            equipment = "Kettlebell",
            equipmentType = EquipmentType.KETTLEBELL,
            movementPattern = MovementPattern.HINGE,
            supportedGoals = setOf(PrimaryGoal.STRENGTH, PrimaryGoal.FAT_LOSS, PrimaryGoal.GENERAL_FITNESS, PrimaryGoal.MOBILITY),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "Hinge hips back, flat spine, drive hips through",
            techniqueSteps = listOf(
                "Center the kettlebell between ankles.",
                "Push hips straight back while keeping shins near vertical.",
                "Stand tall by squeezing glutes without hyperextending lumbar spine."
            ),
            alternativeIds = listOf("glute_bridge", "rdl", "deadlift"),
            defaultSets = 3,
            defaultReps = "10-12",
            defaultRestSeconds = 90
        ),
        ExerciseCatalogItem(
            id = "pull_ups",
            name = "Weighted Pull-Ups",
            persianName = "بارفیکس",
            muscleGroup = MuscleGroup.BACK,
            equipment = "Bodyweight",
            equipmentType = EquipmentType.BODYWEIGHT,
            movementPattern = MovementPattern.VERTICAL_PULL,
            supportedGoals = setOf(PrimaryGoal.STRENGTH, PrimaryGoal.MUSCLE_GAIN, PrimaryGoal.GENERAL_FITNESS),
            difficulty = RoutineDifficulty.INTERMEDIATE,
            cue = "Full dead hang to chest-to-bar",
            techniqueSteps = listOf(
                "Start from an active hang with shoulders depressed away from ears.",
                "Drive elbows downward toward your pockets until chin clears bar.",
                "Lower fully for 2 seconds between reps."
            ),
            alternativeIds = listOf("band_lat_pulldown", "db_one_arm_row", "barbell_row"),
            defaultSets = 4,
            defaultReps = "6-10",
            defaultRestSeconds = 120
        ),
        ExerciseCatalogItem(
            id = "band_lat_pulldown",
            name = "Band Lat Pulldown / Face Pull",
            persianName = "زیربغل کش ورزشی",
            muscleGroup = MuscleGroup.BACK,
            equipment = "Resistance Band",
            equipmentType = EquipmentType.RESISTANCE_BAND,
            movementPattern = MovementPattern.VERTICAL_PULL,
            supportedGoals = setOf(PrimaryGoal.MOBILITY, PrimaryGoal.FAT_LOSS, PrimaryGoal.GENERAL_FITNESS),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "Pull elbows down and back, keep ribs stacked",
            techniqueSteps = listOf(
                "Anchor band overhead and kneel or sit tall.",
                "Pull elbows smoothly toward sides while squeezing lats.",
                "Pause and control upward stretch."
            ),
            alternativeIds = listOf("pull_ups", "db_one_arm_row"),
            defaultSets = 3,
            defaultReps = "12-15",
            defaultRestSeconds = 60
        ),
        ExerciseCatalogItem(
            id = "barbell_row",
            name = "Pendlay Barbell Row",
            persianName = "زیربغل هالتر خم",
            muscleGroup = MuscleGroup.BACK,
            equipment = "Barbell",
            equipmentType = EquipmentType.BARBELL,
            movementPattern = MovementPattern.HORIZONTAL_PULL,
            supportedGoals = setOf(PrimaryGoal.STRENGTH, PrimaryGoal.MUSCLE_GAIN, PrimaryGoal.WEIGHT_GAIN),
            difficulty = RoutineDifficulty.INTERMEDIATE,
            cue = "Hinge 45 deg, drive elbows toward hips",
            techniqueSteps = listOf(
                "Set torso near parallel with a braced neutral back.",
                "Row explosively toward the lower sternum/navel.",
                "Return the bar cleanly with zero lower-back rounding."
            ),
            alternativeIds = listOf("db_one_arm_row", "band_lat_pulldown", "pull_ups"),
            defaultSets = 4,
            defaultReps = "8-10",
            defaultRestSeconds = 90
        ),
        ExerciseCatalogItem(
            id = "db_one_arm_row",
            name = "Single-Arm Dumbbell Row",
            persianName = "زیربغل دمبل تک‌دست",
            muscleGroup = MuscleGroup.BACK,
            equipment = "Dumbbell",
            equipmentType = EquipmentType.DUMBBELL,
            movementPattern = MovementPattern.HORIZONTAL_PULL,
            supportedGoals = setOf(PrimaryGoal.MUSCLE_GAIN, PrimaryGoal.FAT_LOSS, PrimaryGoal.STRENGTH, PrimaryGoal.GENERAL_FITNESS),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "Support torso on bench, pull dumbbell toward hip",
            techniqueSteps = listOf(
                "Place one knee and hand on a bench with neutral spine.",
                "Sweep the dumbbell up toward your hip pocket, not your shoulder.",
                "Stretch the lat fully at the bottom before the next rep."
            ),
            alternativeIds = listOf("barbell_row", "band_lat_pulldown", "pull_ups"),
            defaultSets = 3,
            defaultReps = "10-12",
            defaultRestSeconds = 75
        ),
        ExerciseCatalogItem(
            id = "back_squat",
            name = "High-Bar Back Squat",
            persianName = "اسکات هالتر از پشت",
            muscleGroup = MuscleGroup.LEGS,
            equipment = "Barbell",
            equipmentType = EquipmentType.BARBELL,
            movementPattern = MovementPattern.SQUAT,
            supportedGoals = setOf(PrimaryGoal.STRENGTH, PrimaryGoal.MUSCLE_GAIN, PrimaryGoal.WEIGHT_GAIN),
            difficulty = RoutineDifficulty.INTERMEDIATE,
            cue = "Track knees over toes, break parallel with braced trunk",
            techniqueSteps = listOf(
                "Rest bar securely across upper traps and brace core.",
                "Sit down between hips while tracking knees in line with toes.",
                "Drive upward through full foot tripod."
            ),
            alternativeIds = listOf("goblet_squat", "bodyweight_squat", "bulgarian_split"),
            defaultSets = 4,
            defaultReps = "5-8",
            defaultRestSeconds = 120
        ),
        ExerciseCatalogItem(
            id = "goblet_squat",
            name = "Goblet Squat (Dumbbell / Kettlebell)",
            persianName = "گابلت اسکات با دمبل",
            muscleGroup = MuscleGroup.LEGS,
            equipment = "Dumbbell",
            equipmentType = EquipmentType.DUMBBELL,
            movementPattern = MovementPattern.SQUAT,
            supportedGoals = setOf(PrimaryGoal.FAT_LOSS, PrimaryGoal.MUSCLE_GAIN, PrimaryGoal.MOBILITY, PrimaryGoal.GENERAL_FITNESS),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "Hold weight at chest, elbows inside knees at bottom",
            techniqueSteps = listOf(
                "Cup one dumbbell vertically at chest height.",
                "Descend upright with heels planted (or small heel wedge if ankle mobility is limited).",
                "Pause briefly in the bottom and stand smoothly."
            ),
            alternativeIds = listOf("bodyweight_squat", "bulgarian_split", "back_squat"),
            defaultSets = 3,
            defaultReps = "10-12",
            defaultRestSeconds = 90
        ),
        ExerciseCatalogItem(
            id = "bodyweight_squat",
            name = "Tempo Bodyweight Squat",
            persianName = "اسکات وزن بدن با تمپو",
            muscleGroup = MuscleGroup.LEGS,
            equipment = "Bodyweight",
            equipmentType = EquipmentType.BODYWEIGHT,
            movementPattern = MovementPattern.SQUAT,
            supportedGoals = setOf(PrimaryGoal.MOBILITY, PrimaryGoal.FAT_LOSS, PrimaryGoal.GENERAL_FITNESS, PrimaryGoal.WEIGHT_MAINTENANCE),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "3-second descent, heels flat, chest proud",
            techniqueSteps = listOf(
                "Stand shoulder-width apart with toes slightly turned out.",
                "Lower for 3 full seconds to a pain-free depth.",
                "Drive evenly through heels and midfoot."
            ),
            alternativeIds = listOf("goblet_squat", "glute_bridge"),
            defaultSets = 3,
            defaultReps = "15",
            defaultRestSeconds = 60
        ),
        ExerciseCatalogItem(
            id = "rdl",
            name = "Romanian Deadlift",
            persianName = "ددلیفت رومانیایی",
            muscleGroup = MuscleGroup.LEGS,
            equipment = "Barbell",
            equipmentType = EquipmentType.BARBELL,
            movementPattern = MovementPattern.HINGE,
            supportedGoals = setOf(PrimaryGoal.MUSCLE_GAIN, PrimaryGoal.STRENGTH, PrimaryGoal.WEIGHT_GAIN),
            difficulty = RoutineDifficulty.INTERMEDIATE,
            cue = "Push hips back, feel hamstring stretch, keep shins vertical",
            techniqueSteps = listOf(
                "Unlock knees slightly and freeze knee angle.",
                "Hinge hips backward until hamstring tension peaks mid-shin.",
                "Drive hips forward without shrugging."
            ),
            alternativeIds = listOf("kb_deadlift", "glute_bridge", "bulgarian_split"),
            defaultSets = 3,
            defaultReps = "8-10",
            defaultRestSeconds = 90
        ),
        ExerciseCatalogItem(
            id = "glute_bridge",
            name = "Single-Leg or Barbell Glute Bridge",
            persianName = "پل باسن کنترل‌شده",
            muscleGroup = MuscleGroup.LEGS,
            equipment = "Bodyweight",
            equipmentType = EquipmentType.BODYWEIGHT,
            movementPattern = MovementPattern.HINGE,
            supportedGoals = setOf(PrimaryGoal.MOBILITY, PrimaryGoal.FAT_LOSS, PrimaryGoal.GENERAL_FITNESS, PrimaryGoal.WEIGHT_MAINTENANCE),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "Drive through heels, pause 2s at top with ribs down",
            techniqueSteps = listOf(
                "Lie supine with knees bent ~90 degrees.",
                "Exhale and press hips up by squeezing glutes.",
                "Avoid arching lower back at lockout."
            ),
            alternativeIds = listOf("kb_deadlift", "rdl"),
            defaultSets = 3,
            defaultReps = "12-15",
            defaultRestSeconds = 60
        ),
        ExerciseCatalogItem(
            id = "bulgarian_split",
            name = "Bulgarian Split Squat",
            persianName = "اسکات بلغاری دمبل",
            muscleGroup = MuscleGroup.LEGS,
            equipment = "Dumbbell",
            equipmentType = EquipmentType.DUMBBELL,
            movementPattern = MovementPattern.SQUAT,
            supportedGoals = setOf(PrimaryGoal.MUSCLE_GAIN, PrimaryGoal.FAT_LOSS, PrimaryGoal.STRENGTH, PrimaryGoal.GENERAL_FITNESS),
            difficulty = RoutineDifficulty.INTERMEDIATE,
            cue = "Upright torso or slight forward lean for glute bias",
            techniqueSteps = listOf(
                "Place back laces on a bench about two feet behind you.",
                "Drop rear knee smoothly toward floor.",
                "Press through the front foot to return."
            ),
            alternativeIds = listOf("goblet_squat", "bodyweight_squat"),
            defaultSets = 3,
            defaultReps = "10/leg",
            defaultRestSeconds = 90
        ),
        ExerciseCatalogItem(
            id = "ohp",
            name = "Overhead Barbell Press",
            persianName = "پرس سرشانه هالتر ایستاده",
            muscleGroup = MuscleGroup.SHOULDERS,
            equipment = "Barbell",
            equipmentType = EquipmentType.BARBELL,
            movementPattern = MovementPattern.VERTICAL_PUSH,
            supportedGoals = setOf(PrimaryGoal.STRENGTH, PrimaryGoal.MUSCLE_GAIN, PrimaryGoal.WEIGHT_GAIN),
            difficulty = RoutineDifficulty.INTERMEDIATE,
            cue = "Squeeze glutes, press straight past face, lock overhead",
            techniqueSteps = listOf(
                "Grip bar just outside shoulders with wrists stacked over forearms.",
                "Brace core and glutes tightly so ribs stay tucked.",
                "Press straight up and push head gently forward once bar clears brow."
            ),
            alternativeIds = listOf("db_shoulder_press", "incline_db_press", "pike_pushup"),
            defaultSets = 4,
            defaultReps = "6-8",
            defaultRestSeconds = 120
        ),
        ExerciseCatalogItem(
            id = "db_shoulder_press",
            name = "Seated Dumbbell Overhead Press",
            persianName = "پرس سرشانه دمبل نشسته",
            muscleGroup = MuscleGroup.SHOULDERS,
            equipment = "Dumbbell",
            equipmentType = EquipmentType.DUMBBELL,
            movementPattern = MovementPattern.VERTICAL_PUSH,
            supportedGoals = setOf(PrimaryGoal.MUSCLE_GAIN, PrimaryGoal.FAT_LOSS, PrimaryGoal.GENERAL_FITNESS),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "Keep elbows slightly forward in scapular plane",
            techniqueSteps = listOf(
                "Sit upright with ribs stacked over pelvis.",
                "Angle elbows ~30 degrees forward rather than straight out.",
                "Press overhead without shrugging traps."
            ),
            alternativeIds = listOf("pike_pushup", "incline_db_press", "ohp"),
            defaultSets = 3,
            defaultReps = "8-12",
            defaultRestSeconds = 90
        ),
        ExerciseCatalogItem(
            id = "pike_pushup",
            name = "Pike Shoulder Push-Up",
            persianName = "شنا پایک سرشانه",
            muscleGroup = MuscleGroup.SHOULDERS,
            equipment = "Bodyweight",
            equipmentType = EquipmentType.BODYWEIGHT,
            movementPattern = MovementPattern.VERTICAL_PUSH,
            supportedGoals = setOf(PrimaryGoal.FAT_LOSS, PrimaryGoal.GENERAL_FITNESS, PrimaryGoal.MOBILITY),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "Hips high in inverted-V, lower crown ahead of hands",
            techniqueSteps = listOf(
                "Start in a high pike with soft knees if hamstrings are tight.",
                "Lower head smoothly forward in front of fingers.",
                "Press back into full shoulder elevation."
            ),
            alternativeIds = listOf("db_shoulder_press", "incline_db_press"),
            defaultSets = 3,
            defaultReps = "8-12",
            defaultRestSeconds = 75
        ),
        ExerciseCatalogItem(
            id = "lateral_raise",
            name = "Cable Lateral Raise",
            persianName = "نشر جانب سیم‌کش",
            muscleGroup = MuscleGroup.SHOULDERS,
            equipment = "Cable",
            equipmentType = EquipmentType.CABLE,
            movementPattern = MovementPattern.VERTICAL_PUSH,
            supportedGoals = setOf(PrimaryGoal.MUSCLE_GAIN, PrimaryGoal.WEIGHT_MAINTENANCE),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "Lead with elbows in scapular plane",
            techniqueSteps = listOf(
                "Stand side-on to a low pulley and sweep arm out slightly forward.",
                "Stop at shoulder level and lower over 2 seconds."
            ),
            alternativeIds = listOf("db_shoulder_press", "pike_pushup"),
            defaultSets = 4,
            defaultReps = "12-15",
            defaultRestSeconds = 60
        ),
        ExerciseCatalogItem(
            id = "face_pull",
            name = "Rope Face Pull",
            persianName = "فیس پول طناب",
            muscleGroup = MuscleGroup.SHOULDERS,
            equipment = "Cable",
            equipmentType = EquipmentType.CABLE,
            movementPattern = MovementPattern.HORIZONTAL_PULL,
            supportedGoals = setOf(PrimaryGoal.MOBILITY, PrimaryGoal.GENERAL_FITNESS, PrimaryGoal.MUSCLE_GAIN),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "External rotate at peak, pull toward forehead",
            techniqueSteps = listOf(
                "Set rope at upper-chest height and pull thumbs backward beside ears.",
                "Hold 1 second in external rotation."
            ),
            alternativeIds = listOf("band_lat_pulldown", "thoracic_open_book"),
            defaultSets = 3,
            defaultReps = "15",
            defaultRestSeconds = 60
        ),
        ExerciseCatalogItem(
            id = "barbell_curl",
            name = "EZ-Bar Bicep Curl",
            persianName = "جلو بازو هالتر لاری",
            muscleGroup = MuscleGroup.ARMS,
            equipment = "Barbell",
            equipmentType = EquipmentType.BARBELL,
            movementPattern = MovementPattern.HORIZONTAL_PULL,
            supportedGoals = setOf(PrimaryGoal.MUSCLE_GAIN, PrimaryGoal.WEIGHT_GAIN),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "Lock upper arms to ribs, zero torso swing",
            techniqueSteps = listOf(
                "Pin elbows beside ribs and curl smoothly without leaning back.",
                "Lower for a full 2-second eccentric."
            ),
            alternativeIds = listOf("db_one_arm_row", "pull_ups"),
            defaultSets = 3,
            defaultReps = "10-12",
            defaultRestSeconds = 60
        ),
        ExerciseCatalogItem(
            id = "tricep_pushdown",
            name = "Rope Tricep Pushdown",
            persianName = "پشت بازو طناب سیم‌کش",
            muscleGroup = MuscleGroup.ARMS,
            equipment = "Cable",
            equipmentType = EquipmentType.CABLE,
            movementPattern = MovementPattern.HORIZONTAL_PUSH,
            supportedGoals = setOf(PrimaryGoal.MUSCLE_GAIN, PrimaryGoal.WEIGHT_MAINTENANCE),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "Split rope at bottom extension",
            techniqueSteps = listOf(
                "Keep elbows tucked at your sides and press handles downward.",
                "Split the rope slightly outward at full extension."
            ),
            alternativeIds = listOf("push_ups", "incline_db_press"),
            defaultSets = 3,
            defaultReps = "12-15",
            defaultRestSeconds = 60
        ),
        ExerciseCatalogItem(
            id = "hanging_leg_raise",
            name = "Hanging Leg Raise",
            persianName = "زیرشکم آویزان",
            muscleGroup = MuscleGroup.CORE,
            equipment = "Bodyweight",
            equipmentType = EquipmentType.BODYWEIGHT,
            movementPattern = MovementPattern.CORE_STABILITY,
            supportedGoals = setOf(PrimaryGoal.MUSCLE_GAIN, PrimaryGoal.STRENGTH, PrimaryGoal.FAT_LOSS),
            difficulty = RoutineDifficulty.INTERMEDIATE,
            cue = "Curl pelvis upward without swinging",
            techniqueSteps = listOf(
                "Hang calmly and tilt pelvis posteriorly to initiate each rep.",
                "Lower slowly to avoid pendulum momentum."
            ),
            alternativeIds = listOf("plank_weighted"),
            defaultSets = 3,
            defaultReps = "12-15",
            defaultRestSeconds = 60
        ),
        ExerciseCatalogItem(
            id = "plank_weighted",
            name = "RKC Forearm Plank",
            persianName = "پلانک ساعد ایزومتریک",
            muscleGroup = MuscleGroup.CORE,
            equipment = "Bodyweight",
            equipmentType = EquipmentType.BODYWEIGHT,
            movementPattern = MovementPattern.CORE_STABILITY,
            supportedGoals = setOf(PrimaryGoal.MOBILITY, PrimaryGoal.GENERAL_FITNESS, PrimaryGoal.FAT_LOSS, PrimaryGoal.STRENGTH),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "Maximal glute and abdominal tension",
            techniqueSteps = listOf(
                "Place elbows under shoulders, clench fists, and pull forearms slightly toward toes.",
                "Maintain steady nasal breathing while holding a flat spine."
            ),
            alternativeIds = listOf("hanging_leg_raise"),
            defaultSets = 3,
            defaultReps = "45s",
            defaultRestSeconds = 60,
            defaultDurationMinutes = 5
        ),
        ExerciseCatalogItem(
            id = "thoracic_open_book",
            name = "Thoracic Open-Book & World's Greatest Stretch",
            persianName = "کشش و موبیلیتی ستون فقرات سینه",
            muscleGroup = MuscleGroup.CORE,
            equipment = "Bodyweight",
            equipmentType = EquipmentType.BODYWEIGHT,
            movementPattern = MovementPattern.MOBILITY,
            supportedGoals = setOf(PrimaryGoal.MOBILITY, PrimaryGoal.GENERAL_FITNESS, PrimaryGoal.WEIGHT_MAINTENANCE),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "Rotate upper chest slowly while keeping knees stacked",
            techniqueSteps = listOf(
                "Lie on your side with top knee supported on floor or block.",
                "Follow your rotating hand with your eyes while exhaling deeply.",
                "Pair with half-kneeling ankle rocks (10/side)."
            ),
            alternativeIds = listOf("plank_weighted", "bodyweight_squat"),
            defaultSets = 3,
            defaultReps = "8/side",
            defaultRestSeconds = 45,
            defaultDurationMinutes = 8
        ),
        ExerciseCatalogItem(
            id = "assault_bike",
            name = "HIIT Assault Bike",
            persianName = "دوچرخه اینتروال",
            muscleGroup = MuscleGroup.CARDIO,
            equipment = "Machine",
            equipmentType = EquipmentType.MACHINE,
            movementPattern = MovementPattern.CONDITIONING,
            supportedGoals = setOf(PrimaryGoal.FAT_LOSS, PrimaryGoal.GENERAL_FITNESS, PrimaryGoal.WEIGHT_MAINTENANCE),
            difficulty = RoutineDifficulty.INTERMEDIATE,
            cue = "20s all-out sprint / 40s active recovery",
            techniqueSteps = listOf(
                "Warm up 3 minutes at steady RPM.",
                "Alternate 20s hard effort with 40s easy spinning for 8 rounds."
            ),
            alternativeIds = listOf("brisk_incline_walk", "rowing_erg"),
            defaultSets = 8,
            defaultReps = "20s/40s",
            defaultRestSeconds = 40,
            defaultDurationMinutes = 12
        ),
        ExerciseCatalogItem(
            id = "rowing_erg",
            name = "Concept2 Row Ergometer",
            persianName = "دستگاه روئینگ کاردیو",
            muscleGroup = MuscleGroup.CARDIO,
            equipment = "Machine",
            equipmentType = EquipmentType.MACHINE,
            movementPattern = MovementPattern.CONDITIONING,
            supportedGoals = setOf(PrimaryGoal.FAT_LOSS, PrimaryGoal.GENERAL_FITNESS, PrimaryGoal.WEIGHT_MAINTENANCE),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "Drive legs first, hinge hips, pull handle to sternum",
            techniqueSteps = listOf(
                "Set damper around 4-5.",
                "Drive 60% legs, 20% hip hinge, 20% arm finish; recover in reverse order."
            ),
            alternativeIds = listOf("brisk_incline_walk", "assault_bike"),
            defaultSets = 1,
            defaultReps = "2000m",
            defaultRestSeconds = 60,
            defaultDurationMinutes = 12
        ),
        ExerciseCatalogItem(
            id = "brisk_incline_walk",
            name = "Zone-2 Conditioning March / Brisk Walk",
            persianName = "راهپیمایی یا کاردیو زون ۲",
            muscleGroup = MuscleGroup.CARDIO,
            equipment = "Bodyweight",
            equipmentType = EquipmentType.BODYWEIGHT,
            movementPattern = MovementPattern.CONDITIONING,
            supportedGoals = setOf(PrimaryGoal.FAT_LOSS, PrimaryGoal.GENERAL_FITNESS, PrimaryGoal.WEIGHT_MAINTENANCE, PrimaryGoal.MOBILITY),
            difficulty = RoutineDifficulty.BEGINNER,
            cue = "Conversational nasal-breathing pace (RPE 5-6/10)",
            techniqueSteps = listOf(
                "Maintain brisk arm swing and tall posture for 15-25 minutes.",
                "Keep effort sustainable so you can speak short sentences comfortably."
            ),
            alternativeIds = listOf("rowing_erg", "assault_bike"),
            defaultSets = 1,
            defaultReps = "20 min",
            defaultRestSeconds = 0,
            defaultDurationMinutes = 20
        )
    )

    fun findById(id: String): ExerciseCatalogItem? = exercises.firstOrNull { it.id == id }
}

data class ActiveSetEntry(
    val id: String,
    val exerciseName: String,
    val muscleGroup: MuscleGroup,
    val weightKg: String,
    val reps: String,
    val completed: Boolean = false
)

data class ActiveWorkoutDraft(
    val routineId: String? = null,
    val title: String,
    val startedAtMillis: Long = System.currentTimeMillis(),
    val sets: List<ActiveSetEntry>
)
