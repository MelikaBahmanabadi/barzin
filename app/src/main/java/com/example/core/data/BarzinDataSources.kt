package com.example.core.data

import com.example.core.model.AssessmentRecord
import com.example.core.model.CustomFoodRecord
import com.example.core.model.GymSession
import com.example.core.model.GymSessionStatus
import com.example.core.model.MealLogEntry
import com.example.core.model.MealSlot
import com.example.core.model.MuscleGroup
import com.example.core.model.NutrientProfile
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

interface BarzinCoreDataSource {
    fun observeUserProfile(userId: String): Flow<UserProfile?>
    suspend fun registerUserProfile(
        displayName: String,
        role: UserRole,
        preferredLanguage: String,
        gymName: String?,
        specialty: String?,
        coachCodeInput: String?
    ): Result<UserProfile>
    suspend fun updatePreferredLanguage(userId: String, langCode: String): Result<Unit>
    suspend fun linkStudentToCoach(userId: String, coachCode: String): Result<String>
    suspend fun unlinkCoach(userId: String): Result<Unit>
    fun observeCoachStudents(coachUid: String): Flow<List<UserProfile>>
    fun observeRoutines(userId: String, isCoach: Boolean): Flow<List<WorkoutRoutine>>
    suspend fun saveRoutine(
        ownerId: String,
        coachId: String?,
        assignedByName: String?,
        title: String,
        description: String,
        targetMuscles: List<MuscleGroup>,
        difficulty: RoutineDifficulty,
        estimatedMinutes: Int,
        exercises: List<RoutineExerciseItem>
    ): Result<Unit>
    suspend fun deleteRoutine(routineId: String): Result<Unit>
    fun observeWorkoutLogs(userId: String, isCoach: Boolean): Flow<List<WorkoutSessionLog>>
    suspend fun logWorkoutSession(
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
    ): Result<Unit>
    fun observeProgressMetrics(userId: String, isCoach: Boolean): Flow<List<ProgressMetric>>
    suspend fun addProgressMetric(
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
    ): Result<Unit>
    fun observeGymSessions(userId: String, isCoach: Boolean): Flow<List<GymSession>>
    suspend fun createGymSession(
        coachName: String,
        title: String,
        zone: String,
        scheduleLabel: String,
        capacity: Int,
        rosterStudentUids: List<String>
    ): Result<Unit>
    suspend fun toggleGymSessionEnrollment(
        sessionId: String,
        currentEnrolledUids: List<String>,
        capacity: Long
    ): Result<Unit>
    suspend fun updateGymSessionStatus(sessionId: String, status: GymSessionStatus): Result<Unit>
    fun exportPortableJson(
        profile: UserProfile?,
        routines: List<WorkoutRoutine>,
        logs: List<WorkoutSessionLog>,
        metrics: List<ProgressMetric>
    ): String
    suspend fun importRoutinesFromJson(rawJson: String, ownerId: String): Result<Int>
}

interface BarzinPlanNutritionDataSource {
    fun observePersonalization(userId: String): Flow<UserPersonalizationProfile?>
    suspend fun savePersonalization(profile: UserPersonalizationProfile): Result<Unit>
    fun observeAssessments(userId: String, isCoach: Boolean): Flow<List<AssessmentRecord>>
    suspend fun logAssessment(record: AssessmentRecord): Result<Unit>
    fun observeWeeklyPlan(userId: String): Flow<WeeklyTrainingPlan?>
    suspend fun saveWeeklyPlan(plan: WeeklyTrainingPlan): Result<Unit>
    fun observeNutritionConfig(userId: String): Flow<UserNutritionConfig?>
    suspend fun saveNutritionConfig(config: UserNutritionConfig): Result<Unit>
    fun observeMealLogs(userId: String): Flow<List<MealLogEntry>>
    suspend fun logMealEntry(entry: MealLogEntry): Result<Unit>
    suspend fun updateMealPortion(
        mealId: String,
        mealSlot: MealSlot,
        quantityGrams: Double,
        servingsCount: Double,
        measureLabel: String,
        nutrients: NutrientProfile,
        unknownFieldCount: Long
    ): Result<Unit>
    suspend fun deleteMealEntry(mealId: String): Result<Unit>
    fun observeCustomFoods(userId: String): Flow<List<CustomFoodRecord>>
    suspend fun addCustomFood(
        userId: String,
        coachId: String?,
        nameEn: String,
        nameFa: String,
        category: String,
        servingGrams: Double,
        nutrientsPer100g: NutrientProfile
    ): Result<Unit>
}
