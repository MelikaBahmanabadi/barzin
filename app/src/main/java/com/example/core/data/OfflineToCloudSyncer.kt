package com.example.core.data

import com.example.core.data.local.BarzinLocalDatabase
import com.example.core.model.MuscleGroup
import com.example.core.model.NutrientProfile
import com.example.core.model.RoutineDifficulty
import kotlinx.coroutines.CancellationException

object OfflineToCloudSyncer {
    suspend fun syncPendingFromSqliteIfNeeded(
        db: BarzinLocalDatabase,
        cloudCore: BarzinCoreDataSource,
        cloudPlan: BarzinPlanNutritionDataSource,
        targetUid: String
    ): Result<Int> {
        return try {
            val accountDao = db.accountDao()
            val pendingAccount = accountDao.getFirstPendingSyncAccount() ?: return Result.success(0)
            val localUid = pendingAccount.uid
            val fitnessDao = db.fitnessDao()
            val planDao = db.planNutritionDao()

            var syncedCount = 0
            fitnessDao.getRoutinesForUser(localUid)
                .filter { !it.id.endsWith("_starter") }
                .forEach { entity ->
                    val r = entity.toModel()
                    val res = cloudCore.saveRoutine(
                        ownerId = targetUid,
                        coachId = r.coachId,
                        assignedByName = r.assignedByName,
                        title = r.title,
                        description = r.description,
                        targetMuscles = r.targetMuscles.map { MuscleGroup.fromRaw(it) },
                        difficulty = RoutineDifficulty.fromRaw(r.difficulty),
                        estimatedMinutes = r.estimatedMinutes.toInt(),
                        exercises = r.parsedExercises
                    )
                    if (res.isSuccess) syncedCount++
                }

            fitnessDao.getWorkoutLogsForUser(localUid).forEach { entity ->
                val log = entity.toModel()
                val res = cloudCore.logWorkoutSession(
                    userId = targetUid,
                    coachId = log.coachId,
                    routineId = log.routineId,
                    routineTitle = log.routineTitle,
                    durationMinutes = log.durationMinutes.toInt(),
                    totalVolumeKg = log.totalVolumeKg,
                    totalSets = log.totalSets.toInt(),
                    caloriesBurned = log.caloriesBurned.toInt(),
                    musclesTrained = log.musclesTrained.map { MuscleGroup.fromRaw(it) },
                    notes = log.notes,
                    setsPayload = log.sets
                )
                if (res.isSuccess) syncedCount++
            }

            fitnessDao.getMetricsForUser(localUid).forEach { entity ->
                val m = entity.toModel()
                val res = cloudCore.addProgressMetric(
                    targetStudentUid = targetUid,
                    coachId = m.coachId,
                    weightKg = m.weightKg,
                    bodyFatPercent = m.bodyFatPercent,
                    waistCm = m.waistCm,
                    chestCm = m.chestCm,
                    armCm = m.armCm,
                    bench1RmKg = m.bench1RmKg,
                    squat1RmKg = m.squat1RmKg,
                    deadlift1RmKg = m.deadlift1RmKg,
                    note = m.note
                )
                if (res.isSuccess) syncedCount++
            }

            planDao.getPersonalization(localUid)?.let { entity ->
                val res = cloudPlan.savePersonalization(entity.toModel().copy(id = targetUid, userId = targetUid))
                if (res.isSuccess) syncedCount++
            }

            planDao.getAssessments(localUid).forEach { entity ->
                val res = cloudPlan.logAssessment(entity.toModel().copy(userId = targetUid, recordedBy = targetUid))
                if (res.isSuccess) syncedCount++
            }

            planDao.getWeeklyPlan(localUid)?.let { entity ->
                val res = cloudPlan.saveWeeklyPlan(entity.toModel().copy(id = targetUid, userId = targetUid))
                if (res.isSuccess) syncedCount++
            }

            planDao.getNutritionConfig(localUid)?.let { entity ->
                val res = cloudPlan.saveNutritionConfig(entity.toModel().copy(id = targetUid, userId = targetUid))
                if (res.isSuccess) syncedCount++
            }

            planDao.getMealLogs(localUid).forEach { entity ->
                val res = cloudPlan.logMealEntry(entity.toModel().copy(userId = targetUid))
                if (res.isSuccess) syncedCount++
            }

            planDao.getCustomFoods(localUid).forEach { entity ->
                val cf = entity.toModel()
                val res = cloudPlan.addCustomFood(
                    userId = targetUid,
                    coachId = cf.coachId,
                    nameEn = cf.nameEn,
                    nameFa = cf.nameFa,
                    category = cf.category,
                    servingGrams = cf.servingGrams,
                    nutrientsPer100g = NutrientProfile.fromMap(cf.nutrientsPer100g)
                )
                if (res.isSuccess) syncedCount++
            }

            accountDao.setPendingCloudSync(localUid, false)
            Result.success(syncedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
