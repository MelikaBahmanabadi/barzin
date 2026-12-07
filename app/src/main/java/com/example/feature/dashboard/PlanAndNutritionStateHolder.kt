package com.example.feature.dashboard

import android.util.Log
import com.example.core.data.FoodAndRecipeCatalog
import com.example.core.data.OpenGymPlanAndNutritionRepository
import com.example.core.domain.AssessmentComparison
import com.example.core.domain.AssessmentEngine
import com.example.core.domain.CalorieTargetSummary
import com.example.core.domain.DomainRuleRegistry
import com.example.core.domain.DomainRuleSet
import com.example.core.domain.MaintenanceEstimate
import com.example.core.domain.NutrientAggregateResult
import com.example.core.domain.NutritionCalculator
import com.example.core.domain.PatternDailyMacroTarget
import com.example.core.domain.RuleEngineMode
import com.example.core.domain.TrainingPlanEngine
import com.example.core.model.AssessmentProtocol
import com.example.core.model.AssessmentRecord
import com.example.core.model.AssessmentStatus
import com.example.core.model.CustomFoodRecord
import com.example.core.model.ExerciseCatalogItem
import com.example.core.model.FoodItem
import com.example.core.model.MealLogEntry
import com.example.core.model.MealSlot
import com.example.core.model.NutrientProfile
import com.example.core.model.OpenGymAssessmentCatalog
import com.example.core.model.PlanInfluenceFactor
import com.example.core.model.PlannedSessionStatus
import com.example.core.model.ProposedPlanDiff
import com.example.core.model.RecipeItem
import com.example.core.model.UserNutritionConfig
import com.example.core.model.UserPersonalizationProfile
import com.example.core.model.UserProfile
import com.example.core.model.UserRole
import com.example.core.model.Weekday
import com.example.core.model.WeeklyPlanDay
import com.example.core.model.WeeklyTrainingPlan
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class PlanAndNutritionStateHolder(
    private val planRepository: OpenGymPlanAndNutritionRepository,
    private val scope: CoroutineScope,
    private val currentUserId: String,
    private val profileState: StateFlow<UiState<UserProfile?>>,
    private val setBusy: (Boolean) -> Unit,
    private val postFeedback: (String) -> Unit,
    private val postError: (String) -> Unit
) {
    private val _ruleSet = MutableStateFlow(DomainRuleRegistry.productionDefault())
    val ruleSet: StateFlow<DomainRuleSet> = _ruleSet.asStateFlow()

    private val _selectedDateKey = MutableStateFlow(todayDateKey())
    val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fs == null && error is CancellationException) throw error
                val root = fs ?: error
                Log.w("PlanNutritionHolder", "Error observing $label", root)
                emit(UiState.Error(root.message ?: "Failed to load $label"))
            }
            .stateIn(scope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val personalizationState: StateFlow<UiState<UserPersonalizationProfile?>> =
        planRepository.observePersonalization(currentUserId).toUiState("personalization")

    val assessmentsState: StateFlow<UiState<List<AssessmentRecord>>> = profileState
        .flatMapLatest { state ->
            val profile = (state as? UiState.Success)?.data
            if (profile != null) {
                planRepository.observeAssessments(currentUserId, profile.userRole == UserRole.COACH)
                    .map<List<AssessmentRecord>, UiState<List<AssessmentRecord>>> { UiState.Success(it) }
            } else {
                flowOf(UiState.Success(emptyList()))
            }
        }
        .catch { error ->
            val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fs == null && error is CancellationException) throw error
            emit(UiState.Error((fs ?: error).message ?: "Failed to load assessments"))
        }
        .stateIn(scope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val weeklyPlanState: StateFlow<UiState<WeeklyTrainingPlan?>> =
        planRepository.observeWeeklyPlan(currentUserId).toUiState("weeklyPlan")

    val nutritionConfigState: StateFlow<UiState<UserNutritionConfig?>> =
        planRepository.observeNutritionConfig(currentUserId).toUiState("nutritionConfig")

    val mealLogsState: StateFlow<UiState<List<MealLogEntry>>> =
        planRepository.observeMealLogs(currentUserId).toUiState("mealLogs")

    val customFoodsState: StateFlow<UiState<List<CustomFoodRecord>>> =
        planRepository.observeCustomFoods(currentUserId).toUiState("customFoods")

    val effectivePersonalization: StateFlow<UserPersonalizationProfile> = combine(
        profileState,
        personalizationState
    ) { pState, persState ->
        val user = (pState as? UiState.Success)?.data
        val saved = (persState as? UiState.Success)?.data
        saved ?: UserPersonalizationProfile(
            id = currentUserId,
            userId = currentUserId,
            coachId = user?.coachId,
            heightCm = user?.heightCm,
            targetWeightKg = user?.targetWeightKg
        )
    }.stateIn(scope, SharingStarted.WhileSubscribed(5000L), UserPersonalizationProfile(userId = currentUserId))

    val effectiveNutritionConfig: StateFlow<UserNutritionConfig> = nutritionConfigState.map { state ->
        (state as? UiState.Success)?.data ?: UserNutritionConfig(id = currentUserId, userId = currentUserId)
    }.stateIn(scope, SharingStarted.WhileSubscribed(5000L), UserNutritionConfig(userId = currentUserId))

    val maintenanceEstimate: StateFlow<MaintenanceEstimate> = combine(
        effectivePersonalization,
        effectiveNutritionConfig
    ) { pers, cfg ->
        NutritionCalculator.estimateMaintenance(pers, cfg)
    }.stateIn(
        scope,
        SharingStarted.WhileSubscribed(5000L),
        NutritionCalculator.estimateMaintenance(
            UserPersonalizationProfile(userId = currentUserId),
            UserNutritionConfig(userId = currentUserId)
        )
    )

    val calorieTargetSummary: StateFlow<CalorieTargetSummary> = combine(
        maintenanceEstimate,
        effectiveNutritionConfig,
        ruleSet
    ) { maint, cfg, rules ->
        NutritionCalculator.computeCalorieTarget(maint.effectiveMaintenanceKcal, cfg, rules)
    }.stateIn(
        scope,
        SharingStarted.WhileSubscribed(5000L),
        NutritionCalculator.computeCalorieTarget(
            null,
            UserNutritionConfig(userId = currentUserId),
            DomainRuleRegistry.productionDefault()
        )
    )

    val isTodayTrainingDay: StateFlow<Boolean> = combine(
        weeklyPlanState,
        effectivePersonalization
    ) { planState, pers ->
        val today = currentWeekday()
        val savedPlan = (planState as? UiState.Success)?.data
        if (savedPlan != null) {
            savedPlan.parsedDays.firstOrNull { it.parsedDay == today }?.sessionType == "TRAINING"
        } else {
            today in pers.parsedDays
        }
    }.stateIn(scope, SharingStarted.WhileSubscribed(5000L), true)

    val patternDailyTarget: StateFlow<PatternDailyMacroTarget> = combine(
        calorieTargetSummary,
        effectivePersonalization,
        effectiveNutritionConfig,
        isTodayTrainingDay,
        ruleSet
    ) { calSummary, pers, cfg, isTrainDay, rules ->
        NutritionCalculator.calculatePatternTargets(
            targetKcal = calSummary.targetKcal,
            weightKg = pers.weightKg,
            config = cfg,
            isTrainingDay = isTrainDay,
            ruleSet = rules
        )
    }.stateIn(
        scope,
        SharingStarted.WhileSubscribed(5000L),
        NutritionCalculator.calculatePatternTargets(
            null,
            null,
            UserNutritionConfig(userId = currentUserId),
            true,
            DomainRuleRegistry.productionDefault()
        )
    )

    val dailyMealLogs: StateFlow<List<MealLogEntry>> = combine(
        mealLogsState,
        selectedDateKey
    ) { state, dateKey ->
        val all = (state as? UiState.Success)?.data ?: emptyList()
        all.filter { it.dateKey == dateKey }
    }.stateIn(scope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val dailyNutrientAggregate: StateFlow<NutrientAggregateResult> = dailyMealLogs.map { logs ->
        NutritionCalculator.aggregateNutrients(logs.map { it.parsedNutrients })
    }.stateIn(scope, SharingStarted.WhileSubscribed(5000L), NutrientAggregateResult(NutrientProfile(), emptyMap(), 0))

    val planInfluenceFactors: StateFlow<List<PlanInfluenceFactor>> = combine(
        effectivePersonalization,
        assessmentsState,
        ruleSet
    ) { pers, assessState, rules ->
        val records = (assessState as? UiState.Success)?.data ?: emptyList()
        TrainingPlanEngine.buildInfluenceFactors(pers, records, rules)
    }.stateIn(scope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val assessmentComparisons: StateFlow<List<AssessmentComparison>> = assessmentsState.map { state ->
        val records = (state as? UiState.Success)?.data ?: emptyList()
        OpenGymAssessmentCatalog.protocols.map { protocol ->
            AssessmentEngine.compareProtocolHistory(protocol, records)
        }
    }.stateIn(scope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun toggleDevFixtureRulePreview(enabled: Boolean) {
        _ruleSet.value = if (enabled) {
            DomainRuleRegistry.devFixtureConfig()
        } else {
            DomainRuleRegistry.productionDefault()
        }
        postFeedback(
            if (enabled) "DEV_FIXTURE rule preview enabled (for testing only)"
            else "Switched to Production Strict mode (unreviewed rules disabled)"
        )
    }

    fun selectDateKey(dateKey: String) {
        _selectedDateKey.value = dateKey
    }

    fun previewProposedDiff(draft: UserPersonalizationProfile): ProposedPlanDiff {
        val current = (personalizationState.value as? UiState.Success)?.data
        return TrainingPlanEngine.buildProposedDiff(current, draft)
    }

    fun savePersonalizationAndRegeneratePlan(draft: UserPersonalizationProfile) {
        val user = (profileState.value as? UiState.Success)?.data
        val enriched = draft.copy(
            id = currentUserId,
            userId = currentUserId,
            coachId = draft.coachId ?: user?.coachId
        )
        val assessments = (assessmentsState.value as? UiState.Success)?.data ?: emptyList()
        val prevPlan = (weeklyPlanState.value as? UiState.Success)?.data
        val newPlan = TrainingPlanEngine.generateWeeklyPlan(
            userId = currentUserId,
            coachId = enriched.coachId,
            profile = enriched,
            assessments = assessments,
            ruleSet = _ruleSet.value,
            previousPlan = prevPlan
        )

        scope.launch {
            setBusy(true)
            val resPers = planRepository.savePersonalization(enriched)
            val resPlan = if (resPers.isSuccess) planRepository.saveWeeklyPlan(newPlan) else Result.success(Unit)
            setBusy(false)
            if (resPers.isSuccess && resPlan.isSuccess) {
                postFeedback("Goals & weekly plan updated")
            } else {
                val err = resPers.exceptionOrNull() ?: resPlan.exceptionOrNull()
                postError(err?.localizedMessage ?: "Failed to save personalization")
            }
        }
    }

    fun regenerateWeeklyPlan() {
        val pers = effectivePersonalization.value
        val assessments = (assessmentsState.value as? UiState.Success)?.data ?: emptyList()
        val prevPlan = (weeklyPlanState.value as? UiState.Success)?.data
        val generated = TrainingPlanEngine.generateWeeklyPlan(
            userId = currentUserId,
            coachId = pers.coachId,
            profile = pers,
            assessments = assessments,
            ruleSet = _ruleSet.value,
            previousPlan = prevPlan
        )
        scope.launch {
            setBusy(true)
            val res = planRepository.saveWeeklyPlan(generated)
            setBusy(false)
            res.onSuccess { postFeedback("Weekly training plan updated") }
                .onFailure { postError(it.localizedMessage ?: "Could not save weekly plan") }
        }
    }

    fun swapPlanExercise(
        weekday: Weekday,
        slotIndex: Int,
        replacement: ExerciseCatalogItem,
        reason: String
    ) {
        val currentPlan = (weeklyPlanState.value as? UiState.Success)?.data ?: return
        val updated = TrainingPlanEngine.substituteExerciseInPlan(
            plan = currentPlan,
            weekday = weekday,
            slotIndex = slotIndex,
            replacement = replacement,
            reason = reason.ifBlank { "Manual swap → ${replacement.name}" }
        )
        scope.launch {
            setBusy(true)
            val res = planRepository.saveWeeklyPlan(updated)
            setBusy(false)
            res.onSuccess { postFeedback("Exercise swapped") }
                .onFailure { postError(it.localizedMessage ?: "Swap failed") }
        }
    }

    fun togglePlanDayCompletion(weekday: Weekday) {
        val currentPlan = (weeklyPlanState.value as? UiState.Success)?.data ?: return
        val updatedDays = currentPlan.parsedDays.map { day ->
            if (day.parsedDay == weekday) {
                val nextStatus = if (day.parsedStatus == PlannedSessionStatus.COMPLETED) {
                    PlannedSessionStatus.PLANNED.name
                } else {
                    PlannedSessionStatus.COMPLETED.name
                }
                day.copy(status = nextStatus)
            } else day
        }
        val updated = currentPlan.copy(days = updatedDays.map { it.toFirestoreMap() })
        scope.launch {
            val res = planRepository.saveWeeklyPlan(updated)
            res.onFailure { postError(it.localizedMessage ?: "Update failed") }
        }
    }

    fun recordAssessment(
        protocol: AssessmentProtocol,
        status: AssessmentStatus,
        primaryValue: Double?,
        secondaryValue: Double?,
        skipOrStopReason: String,
        notes: String,
        targetStudentUid: String?
    ) {
        val user = (profileState.value as? UiState.Success)?.data ?: return
        val resolvedUid = if (user.userRole == UserRole.COACH && !targetStudentUid.isNullOrBlank()) {
            targetStudentUid
        } else {
            currentUserId
        }
        val resolvedCoachId = if (user.userRole == UserRole.COACH) currentUserId else user.coachId
        val evaluation = AssessmentEngine.evaluateScore(
            protocol = protocol,
            status = status,
            primaryValue = primaryValue,
            ruleSet = _ruleSet.value
        )
        val record = AssessmentRecord(
            userId = resolvedUid,
            coachId = resolvedCoachId,
            recordedBy = currentUserId,
            protocolId = protocol.id,
            category = protocol.category.name,
            status = status.name,
            primaryValue = if (status == AssessmentStatus.COMPLETED) primaryValue else null,
            unit = protocol.primaryUnit,
            secondaryValue = if (status == AssessmentStatus.COMPLETED) secondaryValue else null,
            secondaryUnit = protocol.secondaryUnit,
            skipOrStopReason = skipOrStopReason,
            computedScoreLabel = evaluation.scoreLabel,
            appliedRuleId = evaluation.appliedRuleId,
            notes = notes
        )
        scope.launch {
            setBusy(true)
            val res = planRepository.logAssessment(record)
            setBusy(false)
            res.onSuccess { postFeedback(evaluation.statusExplanation) }
                .onFailure { postError(it.localizedMessage ?: "Could not save assessment") }
        }
    }

    fun saveNutritionConfig(config: UserNutritionConfig) {
        val user = (profileState.value as? UiState.Success)?.data
        val cleaned = config.copy(
            id = currentUserId,
            userId = currentUserId,
            coachId = config.coachId ?: user?.coachId
        )
        scope.launch {
            setBusy(true)
            val res = planRepository.saveNutritionConfig(cleaned)
            setBusy(false)
            res.onSuccess { postFeedback("Nutrition settings saved") }
                .onFailure { postError(it.localizedMessage ?: "Failed to save nutrition config") }
        }
    }

    fun logFoodMeal(
        food: FoodItem,
        grams: Double,
        servingsCount: Double,
        measureLabel: String,
        mealSlot: MealSlot
    ) {
        val user = (profileState.value as? UiState.Success)?.data
        val profile = NutritionCalculator.calculateFoodNutrition(food, grams)
        val unknownCount = countUnknownFields(profile)
        val entry = MealLogEntry(
            userId = currentUserId,
            coachId = user?.coachId,
            dateKey = _selectedDateKey.value,
            mealSlot = mealSlot.name,
            itemType = "FOOD",
            refId = food.id,
            itemNameEn = food.nameEn,
            itemNameFa = food.nameFa,
            quantityGrams = grams,
            servingsCount = servingsCount,
            measureLabel = measureLabel,
            sourceType = food.sourceType.name,
            sourceCitation = food.sourceCitation,
            nutrients = profile.toFirestoreMap(),
            unknownFieldCount = unknownCount.toLong()
        )
        scope.launch {
            setBusy(true)
            val res = planRepository.logMealEntry(entry)
            setBusy(false)
            res.onSuccess { postFeedback("Logged ${food.nameEn}") }
                .onFailure { postError(it.localizedMessage ?: "Failed to log meal") }
        }
    }

    fun logRecipeMeal(
        recipe: RecipeItem,
        servingsCount: Double,
        mealSlot: MealSlot
    ) {
        val user = (profileState.value as? UiState.Success)?.data
        val customFoodItems = ((customFoodsState.value as? UiState.Success)?.data ?: emptyList()).map { it.toFoodItem() }
        val (scaledAggregate, _) = NutritionCalculator.calculateRecipeNutrition(
            recipe = recipe,
            desiredServings = servingsCount,
            customFoods = customFoodItems
        )
        val totalGrams = recipe.ingredients.sumOf { it.grams } * (servingsCount / recipe.baseServings.coerceAtLeast(1))
        val unknownFields = scaledAggregate.unknownContributorCountByField.size.toLong()
        val entry = MealLogEntry(
            userId = currentUserId,
            coachId = user?.coachId,
            dateKey = _selectedDateKey.value,
            mealSlot = mealSlot.name,
            itemType = "RECIPE",
            refId = recipe.id,
            itemNameEn = recipe.nameEn,
            itemNameFa = recipe.nameFa,
            quantityGrams = totalGrams,
            servingsCount = servingsCount,
            measureLabel = "${"%.1f".format(Locale.US, servingsCount)} srv",
            sourceType = recipe.sourceType.name,
            sourceCitation = recipe.sourceCitation,
            nutrients = scaledAggregate.totals.toFirestoreMap(),
            unknownFieldCount = unknownFields
        )
        scope.launch {
            setBusy(true)
            val res = planRepository.logMealEntry(entry)
            setBusy(false)
            res.onSuccess { postFeedback("Logged ${recipe.nameEn}") }
                .onFailure { postError(it.localizedMessage ?: "Failed to log recipe") }
        }
    }

    fun updateMealLogPortion(
        entry: MealLogEntry,
        newServings: Double,
        newSlot: MealSlot
    ) {
        val safeServings = newServings.coerceIn(0.1, 50.0)
        val ratio = safeServings / entry.servingsCount.coerceAtLeast(0.1)
        val scaledNutrients = entry.parsedNutrients.scale(ratio)
        val newGrams = entry.quantityGrams * ratio
        val label = if (entry.itemType == "RECIPE") "${"%.1f".format(Locale.US, safeServings)} srv" else "${newGrams.toInt()}g"
        scope.launch {
            val res = planRepository.updateMealPortion(
                mealId = entry.id,
                mealSlot = newSlot,
                quantityGrams = newGrams,
                servingsCount = safeServings,
                measureLabel = label,
                nutrients = scaledNutrients,
                unknownFieldCount = entry.unknownFieldCount
            )
            res.onSuccess { postFeedback("Portion updated") }
                .onFailure { postError(it.localizedMessage ?: "Failed to update portion") }
        }
    }

    fun deleteMealLog(mealId: String) {
        scope.launch {
            val res = planRepository.deleteMealEntry(mealId)
            res.onFailure { postError(it.localizedMessage ?: "Failed to delete meal") }
        }
    }

    fun createCustomFood(
        nameEn: String,
        nameFa: String,
        category: String,
        servingGrams: Double,
        kcalPer100g: Double?,
        proteinPer100g: Double?,
        carbsPer100g: Double?,
        fatPer100g: Double?,
        fiberPer100g: Double?
    ) {
        val user = (profileState.value as? UiState.Success)?.data
        val profile = NutrientProfile(
            energyKcal = kcalPer100g,
            proteinG = proteinPer100g,
            carbsG = carbsPer100g,
            fatG = fatPer100g,
            fiberG = fiberPer100g
        )
        scope.launch {
            setBusy(true)
            val res = planRepository.addCustomFood(
                userId = currentUserId,
                coachId = user?.coachId,
                nameEn = nameEn,
                nameFa = nameFa,
                category = category,
                servingGrams = servingGrams,
                nutrientsPer100g = profile
            )
            setBusy(false)
            res.onSuccess { postFeedback("Custom food saved (User Estimate)") }
                .onFailure { postError(it.localizedMessage ?: "Failed to save custom food") }
        }
    }

    private fun countUnknownFields(p: NutrientProfile): Int {
        val fields = listOf(
            p.energyKcal, p.proteinG, p.fatG, p.carbsG, p.fiberG,
            p.vitaminCMg, p.vitaminDUg, p.vitaminB12Ug, p.folateUg, p.vitaminAUg,
            p.calciumMg, p.potassiumMg, p.magnesiumMg, p.sodiumMg,
            p.ironMg, p.zincMg, p.seleniumUg
        )
        return fields.count { it == null }
    }

    companion object {
        fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        fun currentWeekday(): Weekday {
            return when (SimpleDateFormat("EEE", Locale.US).format(Date()).lowercase()) {
                "mon" -> Weekday.MON
                "tue" -> Weekday.TUE
                "wed" -> Weekday.WED
                "thu" -> Weekday.THU
                "fri" -> Weekday.FRI
                "sat" -> Weekday.SAT
                else -> Weekday.SUN
            }
        }
    }
}
