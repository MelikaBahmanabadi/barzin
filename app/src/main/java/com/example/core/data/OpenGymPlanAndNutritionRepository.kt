package com.example.core.data

import com.example.core.model.AssessmentRecord
import com.example.core.model.CustomFoodRecord
import com.example.core.model.MealLogEntry
import com.example.core.model.MealSlot
import com.example.core.model.NutrientProfile
import com.example.core.model.NutritionDataSource
import com.example.core.model.UserNutritionConfig
import com.example.core.model.UserPersonalizationProfile
import com.example.core.model.WeeklyTrainingPlan
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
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

class OpenGymPlanAndNutritionRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : BarzinPlanNutritionDataSource {
    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in before accessing OpenGym plan/nutrition data.")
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

    override fun observePersonalization(userId: String): Flow<UserPersonalizationProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Session mismatch" }
        val path = "user_personalization/$uid"
        emitAll(
            db.collection("user_personalization").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserPersonalizationProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .guardFirestoreErrors(OperationType.GET, path, uid)
        )
    }

    override suspend fun savePersonalization(profile: UserPersonalizationProfile): Result<Unit> {
        val docPath = "user_personalization/${profile.userId}"
        return try {
            requireUserId()
            val docRef = db.collection("user_personalization").document(profile.userId)
            val cachedExists = runCatching { docRef.get(Source.CACHE).await().exists() }.getOrNull()
            val exists = cachedExists ?: (runCatching { withTimeoutOrNull(800L) { docRef.get().await().exists() } }.getOrNull() == true)

            val mutableFields = mutableMapOf<String, Any>(
                "primaryGoal" to profile.primaryGoal,
                "sexForBmr" to profile.sexForBmr,
                "activityLevel" to profile.activityLevel,
                "trainingExperience" to profile.trainingExperience,
                "availableEquipment" to profile.availableEquipment.take(10),
                "preferredDays" to profile.preferredDays.take(7),
                "dietaryPreferences" to profile.dietaryPreferences.take(10),
                "allergies" to profile.allergies.take(15),
                "movementLimitations" to profile.movementLimitations.take(15),
                "weightHistoryPattern" to profile.weightHistoryPattern,
                "weightHistoryNotes" to profile.weightHistoryNotes.trim().take(300),
                "schemaVersion" to profile.schemaVersion,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            profile.coachId?.takeIf { it.isNotBlank() }?.let { mutableFields["coachId"] = it }
            profile.ageYears?.let { mutableFields["ageYears"] = it.coerceIn(13L, 110L) }
            profile.heightCm?.let { mutableFields["heightCm"] = it.coerceIn(80.0, 250.0) }
            profile.weightKg?.let { mutableFields["weightKg"] = it.coerceIn(25.0, 350.0) }
            profile.targetWeightKg?.let { mutableFields["targetWeightKg"] = it.coerceIn(25.0, 350.0) }

            val task = if (exists) {
                docRef.update(mutableFields)
            } else {
                mutableFields["userId"] = profile.userId
                mutableFields["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(mutableFields)
            }
            task.addOnFailureListener {
                handleFirestoreError(it, if (exists) OperationType.UPDATE else OperationType.CREATE, docPath)
            }
            withTimeoutOrNull(2500L) { task.await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override fun observeAssessments(userId: String, isCoach: Boolean): Flow<List<AssessmentRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Cross-user query blocked" }
        val path = "assessments"
        val ownFlow = db.collection("assessments")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { it.toObjects(AssessmentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .guardFirestoreErrors(OperationType.LIST, path, uid)

        if (!isCoach) {
            emitAll(ownFlow.map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } })
        } else {
            val studentFlow = db.collection("assessments")
                .whereEqualTo("coachId", uid)
                .snapshots()
                .map { it.toObjects(AssessmentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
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

    override suspend fun logAssessment(record: AssessmentRecord): Result<Unit> {
        var docPath = "assessments"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("assessments").document()
            docPath = docRef.path
            val payload = mutableMapOf<String, Any>(
                "userId" to record.userId,
                "recordedBy" to uid,
                "protocolId" to record.protocolId.take(80),
                "category" to record.category,
                "status" to record.status,
                "unit" to record.unit.take(20),
                "skipOrStopReason" to record.skipOrStopReason.trim().take(200),
                "notes" to record.notes.trim().take(300),
                "schemaVersion" to record.schemaVersion,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            record.coachId?.takeIf { it.isNotBlank() }?.let { payload["coachId"] = it }
            record.primaryValue?.let { payload["primaryValue"] = it.coerceIn(0.0, 5000.0) }
            record.secondaryValue?.let { payload["secondaryValue"] = it.coerceIn(0.0, 5000.0) }
            record.secondaryUnit?.takeIf { it.isNotBlank() }?.let { payload["secondaryUnit"] = it.take(20) }
            record.computedScoreLabel?.takeIf { it.isNotBlank() }?.let { payload["computedScoreLabel"] = it.take(40) }
            record.appliedRuleId?.takeIf { it.isNotBlank() }?.let { payload["appliedRuleId"] = it.take(80) }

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

    override fun observeWeeklyPlan(userId: String): Flow<WeeklyTrainingPlan?> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "weekly_plans/$uid"
        emitAll(
            db.collection("weekly_plans").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(WeeklyTrainingPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .guardFirestoreErrors(OperationType.GET, path, uid)
        )
    }

    override suspend fun saveWeeklyPlan(plan: WeeklyTrainingPlan): Result<Unit> {
        val docPath = "weekly_plans/${plan.userId}"
        return try {
            requireUserId()
            val docRef = db.collection("weekly_plans").document(plan.userId)
            val cachedExists = runCatching { docRef.get(Source.CACHE).await().exists() }.getOrNull()
            val exists = cachedExists ?: (runCatching { withTimeoutOrNull(800L) { docRef.get().await().exists() } }.getOrNull() == true)

            val fields = mutableMapOf<String, Any>(
                "title" to plan.title.trim().take(100).ifBlank { "Weekly Plan" },
                "goal" to plan.goal,
                "experience" to plan.experience,
                "days" to plan.days.take(7),
                "explanations" to plan.explanations.take(20).map { it.take(220) },
                "appliedRuleIds" to plan.appliedRuleIds.take(20).map { it.take(80) },
                "schemaVersion" to plan.schemaVersion,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            plan.coachId?.takeIf { it.isNotBlank() }?.let { fields["coachId"] = it }

            val task = if (exists) {
                docRef.update(fields)
            } else {
                fields["userId"] = plan.userId
                fields["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(fields)
            }
            task.addOnFailureListener {
                handleFirestoreError(it, if (exists) OperationType.UPDATE else OperationType.CREATE, docPath)
            }
            withTimeoutOrNull(2500L) { task.await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override fun observeNutritionConfig(userId: String): Flow<UserNutritionConfig?> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "nutrition_configs/$uid"
        emitAll(
            db.collection("nutrition_configs").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserNutritionConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .guardFirestoreErrors(OperationType.GET, path, uid)
        )
    }

    override suspend fun saveNutritionConfig(config: UserNutritionConfig): Result<Unit> {
        val docPath = "nutrition_configs/${config.userId}"
        return try {
            requireUserId()
            val docRef = db.collection("nutrition_configs").document(config.userId)
            val cachedExists = runCatching { docRef.get(Source.CACHE).await().exists() }.getOrNull()
            val exists = cachedExists ?: (runCatching { withTimeoutOrNull(800L) { docRef.get().await().exists() } }.getOrNull() == true)

            val fields = mutableMapOf<String, Any>(
                "adjustmentMode" to config.adjustmentMode,
                "adjustmentValue" to config.adjustmentValue.coerceIn(0.0, 3000.0),
                "eatingPattern" to config.eatingPattern,
                "fastingWindowStartHour" to config.fastingWindowStartHour.coerceIn(0L, 23L),
                "fastingWindowEndHour" to config.fastingWindowEndHour.coerceIn(0L, 23L),
                "ketoMaxCarbsG" to config.ketoMaxCarbsG.coerceIn(5L, 150L),
                "atkinsPhaseNetCarbCapG" to config.atkinsPhaseNetCarbCapG.coerceIn(5L, 200L),
                "carbCycleHighCarbsG" to config.carbCycleHighCarbsG.coerceIn(30L, 800L),
                "carbCycleLowCarbsG" to config.carbCycleLowCarbsG.coerceIn(10L, 500L),
                "alignCarbCycleWithTrainingDays" to config.alignCarbCycleWithTrainingDays,
                "proteinPerKgTarget" to config.proteinPerKgTarget.coerceIn(0.5, 4.0),
                "schemaVersion" to config.schemaVersion,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            config.coachId?.takeIf { it.isNotBlank() }?.let { fields["coachId"] = it }
            config.manualMaintenanceKcalOverride?.let {
                fields["manualMaintenanceKcalOverride"] = it.coerceIn(500.0, 10000.0)
            }

            val task = if (exists) {
                if (config.manualMaintenanceKcalOverride == null) {
                    fields["manualMaintenanceKcalOverride"] = FieldValue.delete()
                }
                docRef.update(fields)
            } else {
                fields["userId"] = config.userId
                fields["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(fields)
            }
            task.addOnFailureListener {
                handleFirestoreError(it, if (exists) OperationType.UPDATE else OperationType.CREATE, docPath)
            }
            withTimeoutOrNull(2500L) { task.await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override fun observeMealLogs(userId: String): Flow<List<MealLogEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "meal_logs"
        emitAll(
            db.collection("meal_logs")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MealLogEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .guardFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    override suspend fun logMealEntry(entry: MealLogEntry): Result<Unit> {
        var docPath = "meal_logs"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("meal_logs").document()
            docPath = docRef.path
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "dateKey" to entry.dateKey.take(10),
                "mealSlot" to entry.mealSlot,
                "itemType" to entry.itemType,
                "refId" to entry.refId.take(120),
                "itemNameEn" to entry.itemNameEn.trim().take(120).ifBlank { "Meal Item" },
                "itemNameFa" to entry.itemNameFa.trim().take(120),
                "quantityGrams" to entry.quantityGrams.coerceIn(0.0, 10000.0),
                "servingsCount" to entry.servingsCount.coerceIn(0.1, 50.0),
                "measureLabel" to entry.measureLabel.trim().take(80).ifBlank { "g" },
                "sourceType" to entry.sourceType,
                "sourceCitation" to entry.sourceCitation.trim().take(160),
                "nutrients" to entry.nutrients,
                "unknownFieldCount" to entry.unknownFieldCount.coerceIn(0L, 30L),
                "schemaVersion" to entry.schemaVersion,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            entry.coachId?.takeIf { it.isNotBlank() }?.let { payload["coachId"] = it }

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

    override suspend fun updateMealPortion(
        mealId: String,
        mealSlot: MealSlot,
        quantityGrams: Double,
        servingsCount: Double,
        measureLabel: String,
        nutrients: NutrientProfile,
        unknownFieldCount: Long
    ): Result<Unit> {
        val docPath = "meal_logs/$mealId"
        return try {
            requireUserId()
            val task = db.collection("meal_logs").document(mealId).update(
                mapOf(
                    "mealSlot" to mealSlot.name,
                    "quantityGrams" to quantityGrams.coerceIn(0.0, 10000.0),
                    "servingsCount" to servingsCount.coerceIn(0.1, 50.0),
                    "measureLabel" to measureLabel.trim().take(80).ifBlank { "g" },
                    "nutrients" to nutrients.toFirestoreMap(),
                    "unknownFieldCount" to unknownFieldCount.coerceIn(0L, 30L),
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

    override suspend fun deleteMealEntry(mealId: String): Result<Unit> {
        val docPath = "meal_logs/$mealId"
        return try {
            requireUserId()
            val task = db.collection("meal_logs").document(mealId).delete()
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

    override fun observeCustomFoods(userId: String): Flow<List<CustomFoodRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "custom_foods"
        emitAll(
            db.collection("custom_foods")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CustomFoodRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .guardFirestoreErrors(OperationType.LIST, path, uid)
        )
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
        var docPath = "custom_foods"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("custom_foods").document()
            docPath = docRef.path
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "nameEn" to nameEn.trim().take(120),
                "nameFa" to nameFa.trim().take(120),
                "category" to category.trim().take(60).ifBlank { "Custom" },
                "sourceType" to NutritionDataSource.USER_ESTIMATE.name,
                "sourceCitation" to "User Entered Estimate",
                "servingGrams" to servingGrams.coerceIn(1.0, 5000.0),
                "nutrientsPer100g" to nutrientsPer100g.toFirestoreMap(),
                "schemaVersion" to 2L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            coachId?.takeIf { it.isNotBlank() }?.let { payload["coachId"] = it }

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
}
