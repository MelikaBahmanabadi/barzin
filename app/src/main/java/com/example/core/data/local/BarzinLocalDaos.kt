package com.example.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OfflineAccountDao {
    @Query("SELECT * FROM offline_accounts WHERE uid = :uid LIMIT 1")
    fun observeAccount(uid: String): Flow<OfflineAccountEntity?>

    @Query("SELECT * FROM offline_accounts WHERE uid = :uid LIMIT 1")
    suspend fun getAccountByUid(uid: String): OfflineAccountEntity?

    @Query("SELECT * FROM offline_accounts WHERE usernameNormalized = :usernameNormalized LIMIT 1")
    suspend fun getAccountByUsername(usernameNormalized: String): OfflineAccountEntity?

    @Query("SELECT * FROM offline_accounts WHERE coachCode = :coachCode AND role = 'COACH' LIMIT 1")
    suspend fun findCoachByCode(coachCode: String): OfflineAccountEntity?

    @Query("SELECT * FROM offline_accounts WHERE coachId = :coachUid AND role = 'STUDENT' ORDER BY displayName ASC")
    fun observeStudentsForCoach(coachUid: String): Flow<List<OfflineAccountEntity>>

    @Query("SELECT * FROM offline_accounts ORDER BY updatedAtMs DESC")
    suspend fun getAllAccounts(): List<OfflineAccountEntity>

    @Query("SELECT * FROM offline_accounts WHERE pendingCloudSync = 1 ORDER BY updatedAtMs DESC LIMIT 1")
    suspend fun getFirstPendingSyncAccount(): OfflineAccountEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: OfflineAccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: OfflineAccountEntity)

    @Query("UPDATE offline_accounts SET preferredLanguage = :langCode, updatedAtMs = :updatedAtMs WHERE uid = :uid")
    suspend fun updatePreferredLanguage(uid: String, langCode: String, updatedAtMs: Long)

    @Query("UPDATE offline_accounts SET coachId = :coachId, coachName = :coachName, pendingCloudSync = 1, updatedAtMs = :updatedAtMs WHERE uid = :uid")
    suspend fun updateCoachLink(uid: String, coachId: String?, coachName: String?, updatedAtMs: Long)

    @Query("UPDATE offline_accounts SET pendingCloudSync = :pending WHERE uid = :uid")
    suspend fun setPendingCloudSync(uid: String, pending: Boolean)
}

@Dao
interface OfflineFitnessDao {
    @Query("SELECT * FROM offline_routines WHERE ownerId = :userId OR coachId = :userId ORDER BY createdAtMs DESC")
    fun observeRoutinesForUser(userId: String): Flow<List<OfflineRoutineEntity>>

    @Query("SELECT * FROM offline_routines WHERE ownerId = :userId OR coachId = :userId ORDER BY createdAtMs DESC")
    suspend fun getRoutinesForUser(userId: String): List<OfflineRoutineEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoutine(routine: OfflineRoutineEntity)

    @Query("DELETE FROM offline_routines WHERE id = :routineId")
    suspend fun deleteRoutine(routineId: String)

    @Query("SELECT * FROM offline_workout_logs WHERE userId = :userId OR coachId = :userId ORDER BY createdAtMs DESC")
    fun observeWorkoutLogsForUser(userId: String): Flow<List<OfflineWorkoutLogEntity>>

    @Query("SELECT * FROM offline_workout_logs WHERE userId = :userId OR coachId = :userId ORDER BY createdAtMs DESC")
    suspend fun getWorkoutLogsForUser(userId: String): List<OfflineWorkoutLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLog(log: OfflineWorkoutLogEntity)

    @Query("SELECT * FROM offline_progress_metrics WHERE userId = :userId OR coachId = :userId ORDER BY createdAtMs DESC")
    fun observeMetricsForUser(userId: String): Flow<List<OfflineProgressMetricEntity>>

    @Query("SELECT * FROM offline_progress_metrics WHERE userId = :userId OR coachId = :userId ORDER BY createdAtMs DESC")
    suspend fun getMetricsForUser(userId: String): List<OfflineProgressMetricEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMetric(metric: OfflineProgressMetricEntity)

    @Query("SELECT * FROM offline_gym_sessions ORDER BY createdAtMs DESC")
    fun observeAllGymSessions(): Flow<List<OfflineGymSessionEntity>>

    @Query("SELECT * FROM offline_gym_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getGymSession(sessionId: String): OfflineGymSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGymSession(session: OfflineGymSessionEntity)

    @Query("UPDATE offline_gym_sessions SET status = :status, updatedAtMs = :updatedAtMs WHERE id = :sessionId")
    suspend fun updateGymSessionStatus(sessionId: String, status: String, updatedAtMs: Long)
}

@Dao
interface OfflinePlanNutritionDao {
    @Query("SELECT * FROM offline_personalization WHERE userId = :userId LIMIT 1")
    fun observePersonalization(userId: String): Flow<OfflinePersonalizationEntity?>

    @Query("SELECT * FROM offline_personalization WHERE userId = :userId LIMIT 1")
    suspend fun getPersonalization(userId: String): OfflinePersonalizationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersonalization(entity: OfflinePersonalizationEntity)

    @Query("SELECT * FROM offline_assessments WHERE userId = :userId OR coachId = :userId ORDER BY createdAtMs DESC")
    fun observeAssessments(userId: String): Flow<List<OfflineAssessmentEntity>>

    @Query("SELECT * FROM offline_assessments WHERE userId = :userId OR coachId = :userId ORDER BY createdAtMs DESC")
    suspend fun getAssessments(userId: String): List<OfflineAssessmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessment(entity: OfflineAssessmentEntity)

    @Query("SELECT * FROM offline_weekly_plans WHERE userId = :userId LIMIT 1")
    fun observeWeeklyPlan(userId: String): Flow<OfflineWeeklyPlanEntity?>

    @Query("SELECT * FROM offline_weekly_plans WHERE userId = :userId LIMIT 1")
    suspend fun getWeeklyPlan(userId: String): OfflineWeeklyPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeeklyPlan(entity: OfflineWeeklyPlanEntity)

    @Query("SELECT * FROM offline_nutrition_configs WHERE userId = :userId LIMIT 1")
    fun observeNutritionConfig(userId: String): Flow<OfflineNutritionConfigEntity?>

    @Query("SELECT * FROM offline_nutrition_configs WHERE userId = :userId LIMIT 1")
    suspend fun getNutritionConfig(userId: String): OfflineNutritionConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNutritionConfig(entity: OfflineNutritionConfigEntity)

    @Query("SELECT * FROM offline_meal_logs WHERE userId = :userId ORDER BY createdAtMs DESC")
    fun observeMealLogs(userId: String): Flow<List<OfflineMealLogEntity>>

    @Query("SELECT * FROM offline_meal_logs WHERE userId = :userId ORDER BY createdAtMs DESC")
    suspend fun getMealLogs(userId: String): List<OfflineMealLogEntity>

    @Query("SELECT * FROM offline_meal_logs WHERE id = :mealId LIMIT 1")
    suspend fun getMealLogById(mealId: String): OfflineMealLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMealLog(entity: OfflineMealLogEntity)

    @Query("DELETE FROM offline_meal_logs WHERE id = :mealId")
    suspend fun deleteMealLog(mealId: String)

    @Query("SELECT * FROM offline_custom_foods WHERE userId = :userId ORDER BY createdAtMs DESC")
    fun observeCustomFoods(userId: String): Flow<List<OfflineCustomFoodEntity>>

    @Query("SELECT * FROM offline_custom_foods WHERE userId = :userId ORDER BY createdAtMs DESC")
    suspend fun getCustomFoods(userId: String): List<OfflineCustomFoodEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomFood(entity: OfflineCustomFoodEntity)
}
