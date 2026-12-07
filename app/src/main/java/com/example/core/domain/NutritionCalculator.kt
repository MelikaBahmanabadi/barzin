package com.example.core.domain

import com.example.core.data.FoodAndRecipeCatalog
import com.example.core.model.BiologicalSexForBmr
import com.example.core.model.CalorieAdjustmentMode
import com.example.core.model.FoodItem
import com.example.core.model.NutrientProfile
import com.example.core.model.RecipeItem
import com.example.core.model.SelectableEatingPattern
import com.example.core.model.UserPersonalizationProfile
import com.example.core.model.UserNutritionConfig
import kotlin.math.roundToInt

enum class TargetValidationStatus {
    WITHIN_REVIEWED_LIMIT,
    EXCEEDS_REVIEWED_LIMIT,
    UNREVIEWED_MANUAL_ONLY
}

data class MaintenanceEstimate(
    val methodLabel: String,
    val inputsSummary: String,
    val missingInputs: List<String>,
    val bmrKcal: Double?,
    val tdeeMaintenanceKcal: Double?,
    val effectiveMaintenanceKcal: Double?,
    val isManualOverride: Boolean
)

data class CalorieTargetSummary(
    val maintenanceKcal: Double?,
    val targetKcal: Double?,
    val deltaFromMaintenanceKcal: Double?,
    val deltaPercent: Double?,
    val validationStatus: TargetValidationStatus,
    val validationNote: String
)

data class MacroEnergyShare(
    val proteinG: Double?,
    val proteinKcal: Double?,
    val proteinPct: Double?,
    val carbsG: Double?,
    val carbsKcal: Double?,
    val carbsPct: Double?,
    val fatG: Double?,
    val fatKcal: Double?,
    val fatPct: Double?
)

data class NutrientAggregateResult(
    val totals: NutrientProfile,
    val unknownContributorCountByField: Map<String, Int>,
    val totalContributorCount: Int
) {
    fun isFullyUnknown(fieldKey: String): Boolean {
        if (totalContributorCount == 0) return false
        return (unknownContributorCountByField[fieldKey] ?: 0) >= totalContributorCount
    }

    fun hasPartialUnknown(fieldKey: String): Boolean {
        val unknown = unknownContributorCountByField[fieldKey] ?: 0
        return unknown in 1 until totalContributorCount
    }
}

data class PatternDailyMacroTarget(
    val pattern: SelectableEatingPattern,
    val dayTypeLabel: String,
    val targetKcal: Double?,
    val proteinG: Double?,
    val carbsG: Double?,
    val fatG: Double?,
    val constraintSummary: String,
    val eligibilityNote: String?
)

object NutritionCalculator {

    fun estimateMaintenance(
        profile: UserPersonalizationProfile,
        config: UserNutritionConfig
    ): MaintenanceEstimate {
        val manual = config.manualMaintenanceKcalOverride?.takeIf { it > 400.0 }
        val age = profile.ageYears?.toDouble()
        val height = profile.heightCm
        val weight = profile.weightKg
        val sex = profile.parsedSex
        val activity = profile.parsedActivity

        val missing = buildList {
            if (age == null) add("Age")
            if (height == null) add("Height (cm)")
            if (weight == null) add("Weight (kg)")
            if (sex == BiologicalSexForBmr.UNSPECIFIED) add("Biological sex for BMR")
        }

        val bmr = if (age != null && height != null && weight != null && sex != BiologicalSexForBmr.UNSPECIFIED) {
            val sConst = if (sex == BiologicalSexForBmr.MALE) 5.0 else -161.0
            (10.0 * weight) + (6.25 * height) - (5.0 * age) + sConst
        } else null

        val tdee = bmr?.let { (it * activity.multiplier).roundToInt().toDouble() }
        val effective = manual ?: tdee

        val inputsDesc = buildString {
            append("Age: ${age?.toInt() ?: "?"}y")
            append(" • Sex: ${sex.name}")
            append(" • H: ${height?.toInt() ?: "?"}cm")
            append(" • W: ${weight ?: "?"}kg")
            append(" • Activity: ${activity.name} (×${activity.multiplier})")
        }

        return MaintenanceEstimate(
            methodLabel = if (manual != null) "Manual Maintenance Override (Formula: Mifflin-St Jeor reference)" else "Mifflin-St Jeor Equation × Activity Multiplier",
            inputsSummary = inputsDesc,
            missingInputs = missing,
            bmrKcal = bmr?.roundToInt()?.toDouble(),
            tdeeMaintenanceKcal = tdee,
            effectiveMaintenanceKcal = effective,
            isManualOverride = manual != null
        )
    }

    /**
     * Computes target kcal from maintenance and validates against configurable safety bounds.
     * Never defaults to a 500 or 1,000 kcal deficit and never auto-escalates a deficit.
     */
    fun computeCalorieTarget(
        maintenanceKcal: Double?,
        config: UserNutritionConfig,
        ruleSet: DomainRuleSet
    ): CalorieTargetSummary {
        if (maintenanceKcal == null || maintenanceKcal <= 0.0) {
            return CalorieTargetSummary(
                maintenanceKcal = null,
                targetKcal = null,
                deltaFromMaintenanceKcal = null,
                deltaPercent = null,
                validationStatus = TargetValidationStatus.UNREVIEWED_MANUAL_ONLY,
                validationNote = "Complete body inputs (or set a manual maintenance kcal) to calculate calorie targets."
            )
        }

        val rawVal = config.adjustmentValue.coerceAtLeast(0.0)
        val delta = when (config.parsedAdjustmentMode) {
            CalorieAdjustmentMode.MAINTENANCE -> 0.0
            CalorieAdjustmentMode.DEFICIT_ABSOLUTE_KCAL -> -rawVal
            CalorieAdjustmentMode.DEFICIT_PERCENT -> -(maintenanceKcal * (rawVal.coerceIn(0.0, 50.0) / 100.0))
            CalorieAdjustmentMode.SURPLUS_ABSOLUTE_KCAL -> rawVal
            CalorieAdjustmentMode.SURPLUS_PERCENT -> (maintenanceKcal * (rawVal.coerceIn(0.0, 50.0) / 100.0))
        }
        val target = (maintenanceKcal + delta).roundToInt().toDouble().coerceAtLeast(0.0)
        val deltaPct = (delta / maintenanceKcal) * 100.0

        val limitRule = ruleSet.calorieLimitRule
        if (!ruleSet.isActive(limitRule.metadata)) {
            return CalorieTargetSummary(
                maintenanceKcal = maintenanceKcal,
                targetKcal = target,
                deltaFromMaintenanceKcal = delta.roundToInt().toDouble(),
                deltaPercent = deltaPct,
                validationStatus = TargetValidationStatus.UNREVIEWED_MANUAL_ONLY,
                validationNote = "Calorie limit rule (${limitRule.metadata.id}) is unreviewed & disabled — verify your ${delta.roundToInt()} kcal adjustment manually. Deficits are never auto-escalated."
            )
        }

        val violations = mutableListOf<String>()
        if (target < limitRule.minSafeTargetKcal) {
            violations += "Target ${target.toInt()} kcal is below rule floor (${limitRule.minSafeTargetKcal.toInt()} kcal)."
        }
        if (delta < 0) {
            val absDeficit = -delta
            val absPct = -deltaPct
            if (absDeficit > limitRule.maxDeficitKcal) {
                violations += "Deficit ${absDeficit.toInt()} kcal exceeds rule cap (${limitRule.maxDeficitKcal.toInt()} kcal)."
            }
            if (absPct > limitRule.maxDeficitPercent) {
                violations += "Deficit ${"%.1f".format(absPct)}% exceeds rule cap (${limitRule.maxDeficitPercent.toInt()}%)."
            }
        } else if (delta > 0) {
            if (delta > limitRule.maxSurplusKcal) {
                violations += "Surplus ${delta.toInt()} kcal exceeds rule cap (${limitRule.maxSurplusKcal.toInt()} kcal)."
            }
            if (deltaPct > limitRule.maxSurplusPercent) {
                violations += "Surplus ${"%.1f".format(deltaPct)}% exceeds rule cap (${limitRule.maxSurplusPercent.toInt()}%)."
            }
        }

        return if (violations.isEmpty()) {
            CalorieTargetSummary(
                maintenanceKcal = maintenanceKcal,
                targetKcal = target,
                deltaFromMaintenanceKcal = delta.roundToInt().toDouble(),
                deltaPercent = deltaPct,
                validationStatus = TargetValidationStatus.WITHIN_REVIEWED_LIMIT,
                validationNote = "Within ${limitRule.metadata.title} (${limitRule.metadata.sourceRef})."
            )
        } else {
            CalorieTargetSummary(
                maintenanceKcal = maintenanceKcal,
                targetKcal = target,
                deltaFromMaintenanceKcal = delta.roundToInt().toDouble(),
                deltaPercent = deltaPct,
                validationStatus = TargetValidationStatus.EXCEEDS_REVIEWED_LIMIT,
                validationNote = violations.joinToString(" ")
            )
        }
    }

    fun calculateFoodNutrition(food: FoodItem, grams: Double): NutrientProfile {
        val safeGrams = grams.coerceAtLeast(0.0)
        return food.nutrientsPer100g.scale(safeGrams / 100.0)
    }

    /**
     * Computes both total scaled recipe nutrition (for `desiredServings`) and single-serving nutrition.
     */
    fun calculateRecipeNutrition(
        recipe: RecipeItem,
        desiredServings: Double,
        customFoods: List<FoodItem> = emptyList()
    ): Pair<NutrientAggregateResult, NutrientAggregateResult> {
        val safeServings = desiredServings.coerceAtLeast(0.1)
        val scaleFactor = safeServings / recipe.baseServings.coerceAtLeast(1).toDouble()

        val perBaseIngredients = recipe.ingredients.mapNotNull { ing ->
            val food = FoodAndRecipeCatalog.findFood(ing.foodId, customFoods) ?: return@mapNotNull null
            calculateFoodNutrition(food, ing.grams * scaleFactor)
        }
        val scaledTotal = aggregateNutrients(perBaseIngredients)
        val perSingleServing = NutrientAggregateResult(
            totals = scaledTotal.totals.scale(1.0 / safeServings),
            unknownContributorCountByField = scaledTotal.unknownContributorCountByField,
            totalContributorCount = scaledTotal.totalContributorCount
        )
        return scaledTotal to perSingleServing
    }

    /**
     * Aggregates multiple NutrientProfiles while preserving explicit `null` when ALL items lack a nutrient,
     * and recording `unknownContributorCountByField` when SOME items have `null` ("Unknown").
     */
    fun aggregateNutrients(items: List<NutrientProfile>): NutrientAggregateResult {
        if (items.isEmpty()) {
            return NutrientAggregateResult(NutrientProfile(), emptyMap(), 0)
        }
        val unknownMap = mutableMapOf<String, Int>()
        fun sumField(key: String, selector: (NutrientProfile) -> Double?): Double? {
            var sum = 0.0
            var knownCount = 0
            var unknownCount = 0
            for (item in items) {
                val v = selector(item)
                if (v == null) {
                    unknownCount++
                } else {
                    sum += v
                    knownCount++
                }
            }
            if (unknownCount > 0) unknownMap[key] = unknownCount
            return if (knownCount == 0) null else sum
        }

        val aggregated = NutrientProfile(
            energyKcal = sumField("energyKcal") { it.energyKcal },
            proteinG = sumField("proteinG") { it.proteinG },
            fatG = sumField("fatG") { it.fatG },
            carbsG = sumField("carbsG") { it.carbsG },
            fiberG = sumField("fiberG") { it.fiberG },
            vitaminCMg = sumField("vitaminCMg") { it.vitaminCMg },
            vitaminDUg = sumField("vitaminDUg") { it.vitaminDUg },
            vitaminB12Ug = sumField("vitaminB12Ug") { it.vitaminB12Ug },
            folateUg = sumField("folateUg") { it.folateUg },
            vitaminAUg = sumField("vitaminAUg") { it.vitaminAUg },
            calciumMg = sumField("calciumMg") { it.calciumMg },
            potassiumMg = sumField("potassiumMg") { it.potassiumMg },
            magnesiumMg = sumField("magnesiumMg") { it.magnesiumMg },
            sodiumMg = sumField("sodiumMg") { it.sodiumMg },
            ironMg = sumField("ironMg") { it.ironMg },
            zincMg = sumField("zincMg") { it.zincMg },
            seleniumUg = sumField("seleniumUg") { it.seleniumUg }
        )
        return NutrientAggregateResult(aggregated, unknownMap, items.size)
    }

    fun macroEnergyBreakdown(profile: NutrientProfile): MacroEnergyShare {
        val pKcal = profile.proteinG?.times(4.0)
        val cKcal = profile.carbsG?.times(4.0)
        val fKcal = profile.fatG?.times(9.0)
        val totalMacroKcal = listOfNotNull(pKcal, cKcal, fKcal).sum().takeIf { it > 0.0 }
        return MacroEnergyShare(
            proteinG = profile.proteinG,
            proteinKcal = pKcal,
            proteinPct = if (pKcal != null && totalMacroKcal != null) (pKcal / totalMacroKcal) * 100.0 else null,
            carbsG = profile.carbsG,
            carbsKcal = cKcal,
            carbsPct = if (cKcal != null && totalMacroKcal != null) (cKcal / totalMacroKcal) * 100.0 else null,
            fatG = profile.fatG,
            fatKcal = fKcal,
            fatPct = if (fKcal != null && totalMacroKcal != null) (fKcal / totalMacroKcal) * 100.0 else null
        )
    }

    fun calculatePatternTargets(
        targetKcal: Double?,
        weightKg: Double?,
        config: UserNutritionConfig,
        isTrainingDay: Boolean,
        ruleSet: DomainRuleSet
    ): PatternDailyMacroTarget {
        val pattern = config.parsedEatingPattern
        val effectiveWeight = weightKg ?: 70.0
        val baseProteinG = (effectiveWeight * config.proteinPerKgTarget).roundToInt().toDouble()

        val eligibilityRule = ruleSet.dietaryEligibilityRules.firstOrNull { it.patternKey == pattern.name }
        val eligibilityNote = when {
            eligibilityRule == null -> null
            !ruleSet.isActive(eligibilityRule.metadata) ->
                "Eligibility rule (${eligibilityRule.metadata.id}) unreviewed & disabled — verify medical suitability manually."
            else ->
                "${eligibilityRule.requiresMedicalScreeningNote} [${eligibilityRule.metadata.sourceRef}]"
        }

        val dayLabel = if (pattern == SelectableEatingPattern.CARB_CYCLING) {
            if (isTrainingDay) "Training Day (High-Carb)" else "Rest Day (Low-Carb)"
        } else {
            if (isTrainingDay) "Training Day" else "Rest Day"
        }

        if (targetKcal == null || targetKcal <= 0.0) {
            return PatternDailyMacroTarget(
                pattern = pattern,
                dayTypeLabel = dayLabel,
                targetKcal = null,
                proteinG = null,
                carbsG = null,
                fatG = null,
                constraintSummary = patternSummaryText(config, isTrainingDay),
                eligibilityNote = eligibilityNote
            )
        }

        val (proteinG, carbsG, fatG) = when (pattern) {
            SelectableEatingPattern.KETOGENIC -> {
                val c = config.ketoMaxCarbsG.toDouble().coerceAtLeast(10.0)
                val p = baseProteinG.coerceAtMost((targetKcal * 0.30) / 4.0)
                val f = ((targetKcal - p * 4.0 - c * 4.0) / 9.0).coerceAtLeast(25.0)
                Triple(p, c, f)
            }
            SelectableEatingPattern.ATKINS_STYLE -> {
                val c = config.atkinsPhaseNetCarbCapG.toDouble().coerceAtLeast(15.0)
                val p = baseProteinG.coerceAtMost((targetKcal * 0.35) / 4.0)
                val f = ((targetKcal - p * 4.0 - c * 4.0) / 9.0).coerceAtLeast(25.0)
                Triple(p, c, f)
            }
            SelectableEatingPattern.CARB_CYCLING -> {
                val p = baseProteinG
                val desiredCarbs = if (isTrainingDay) config.carbCycleHighCarbsG.toDouble() else config.carbCycleLowCarbsG.toDouble()
                val maxPossibleCarbs = ((targetKcal - p * 4.0 - 25.0 * 9.0) / 4.0).coerceAtLeast(30.0)
                val c = desiredCarbs.coerceAtMost(maxPossibleCarbs)
                val f = ((targetKcal - p * 4.0 - c * 4.0) / 9.0).coerceAtLeast(25.0)
                Triple(p, c, f)
            }
            SelectableEatingPattern.MEDITERRANEAN -> {
                val p = (targetKcal * 0.25) / 4.0
                val f = (targetKcal * 0.35) / 9.0
                val c = (targetKcal * 0.40) / 4.0
                Triple(p, c, f)
            }
            SelectableEatingPattern.INTERMITTENT_FASTING,
            SelectableEatingPattern.NONE -> {
                val p = baseProteinG.coerceAtMost((targetKcal * 0.40) / 4.0)
                val f = (targetKcal * 0.28) / 9.0
                val c = ((targetKcal - p * 4.0 - f * 9.0) / 4.0).coerceAtLeast(20.0)
                Triple(p, c, f)
            }
        }

        return PatternDailyMacroTarget(
            pattern = pattern,
            dayTypeLabel = dayLabel,
            targetKcal = targetKcal,
            proteinG = proteinG.roundToInt().toDouble(),
            carbsG = carbsG.roundToInt().toDouble(),
            fatG = fatG.roundToInt().toDouble(),
            constraintSummary = patternSummaryText(config, isTrainingDay),
            eligibilityNote = eligibilityNote
        )
    }

    private fun patternSummaryText(config: UserNutritionConfig, isTrainingDay: Boolean): String =
        when (config.parsedEatingPattern) {
            SelectableEatingPattern.NONE -> "Flexible tracking — no named eating pattern enforced."
            SelectableEatingPattern.MEDITERRANEAN -> "Mediterranean focus: extra virgin olive oil, legumes, herbs, fish & whole grains (~35% healthy fats)."
            SelectableEatingPattern.INTERMITTENT_FASTING ->
                "Eating window ${"%02d:00".format(config.fastingWindowStartHour)} – ${"%02d:00".format(config.fastingWindowEndHour)}."
            SelectableEatingPattern.KETOGENIC ->
                "Carb ceiling ≤ ${config.ketoMaxCarbsG}g/day with moderate protein & high fat."
            SelectableEatingPattern.ATKINS_STYLE ->
                "Atkins net-carb phase cap ≤ ${config.atkinsPhaseNetCarbCapG}g/day."
            SelectableEatingPattern.CARB_CYCLING ->
                if (isTrainingDay) {
                    "Training Day carb target: ${config.carbCycleHighCarbsG}g (aligned with Weekly Plan)."
                } else {
                    "Rest Day carb target: ${config.carbCycleLowCarbsG}g (aligned with Weekly Plan)."
                }
        }
}
