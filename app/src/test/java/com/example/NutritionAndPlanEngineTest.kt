package com.example

import com.example.core.data.FoodAndRecipeCatalog
import com.example.core.domain.AssessmentEngine
import com.example.core.domain.DomainRuleRegistry
import com.example.core.domain.NutritionCalculator
import com.example.core.domain.TargetValidationStatus
import com.example.core.domain.TrainingPlanEngine
import com.example.core.model.ActivityLevel
import com.example.core.model.AssessmentCategory
import com.example.core.model.AssessmentRecord
import com.example.core.model.AssessmentStatus
import com.example.core.model.BiologicalSexForBmr
import com.example.core.model.CalorieAdjustmentMode
import com.example.core.model.EquipmentType
import com.example.core.model.NutrientProfile
import com.example.core.model.OpenGymAssessmentCatalog
import com.example.core.model.PrimaryGoal
import com.example.core.model.SelectableEatingPattern
import com.example.core.model.TrainingExperience
import com.example.core.model.UserNutritionConfig
import com.example.core.model.UserPersonalizationProfile
import com.example.core.model.UserProfile
import com.example.core.model.Weekday
import com.example.core.model.WorkoutRoutine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionAndPlanEngineTest {

    @Test
    fun `recipe scaling preserves per-serving and scaled totals cleanly`() {
        val ghormeh = FoodAndRecipeCatalog.findRecipe("recipe_ghormeh_sabzi")!!
        val (scaled2, perServingFrom2) = NutritionCalculator.calculateRecipeNutrition(
            recipe = ghormeh,
            desiredServings = 2.0
        )
        val (scaled4, perServingFrom4) = NutritionCalculator.calculateRecipeNutrition(
            recipe = ghormeh,
            desiredServings = 4.0
        )
        val kcal2 = scaled2.totals.energyKcal!!
        val kcal4 = scaled4.totals.energyKcal!!
        assertEquals(kcal2 * 2.0, kcal4, 0.5)
        assertEquals(perServingFrom2.totals.energyKcal!!, perServingFrom4.totals.energyKcal!!, 0.5)
        assertEquals(perServingFrom2.totals.proteinG!!, perServingFrom4.totals.proteinG!!, 0.1)
    }

    @Test
    fun `portion edits and macro energy percentage contributions sum accurately`() {
        val chicken = FoodAndRecipeCatalog.findFood("grilled_chicken_breast")!!
        val p100 = NutritionCalculator.calculateFoodNutrition(chicken, 100.0)
        val p250 = NutritionCalculator.calculateFoodNutrition(chicken, 250.0)
        assertEquals(p100.proteinG!! * 2.5, p250.proteinG!!, 0.01)

        val sample = NutrientProfile(
            energyKcal = 500.0,
            proteinG = 50.0, // 200 kcal -> 40%
            carbsG = 50.0,   // 200 kcal -> 40%
            fatG = 11.1111   // 100 kcal -> 20%
        )
        val share = NutritionCalculator.macroEnergyBreakdown(sample)
        assertEquals(40.0, share.proteinPct!!, 0.5)
        assertEquals(40.0, share.carbsPct!!, 0.5)
        assertEquals(20.0, share.fatPct!!, 0.5)
    }

    @Test
    fun `missing micronutrient values stay null and never coerce to zero`() {
        val allMissing = NutrientProfile(energyKcal = 200.0, proteinG = 20.0, vitaminDUg = null, seleniumUg = null)
        val partialKnown = NutrientProfile(energyKcal = 150.0, proteinG = 10.0, vitaminDUg = 2.5, seleniumUg = null)

        val aggAllMissing = NutritionCalculator.aggregateNutrients(listOf(allMissing, allMissing.copy()))
        assertNull(aggAllMissing.totals.vitaminDUg)
        assertNull(aggAllMissing.totals.seleniumUg)
        assertTrue(aggAllMissing.isFullyUnknown("vitaminDUg"))

        val aggMixed = NutritionCalculator.aggregateNutrients(listOf(allMissing, partialKnown))
        assertEquals(2.5, aggMixed.totals.vitaminDUg!!, 0.01)
        assertTrue(aggMixed.hasPartialUnknown("vitaminDUg"))
        assertNull(aggMixed.totals.seleniumUg)
        assertTrue(aggMixed.isFullyUnknown("seleniumUg"))
    }

    @Test
    fun `skipped incomplete and unscored assessments never produce scores or trigger rules`() {
        val protocol = OpenGymAssessmentCatalog.protocols.first { it.id == "ankle_dorsiflexion_wall" }
        val devRules = DomainRuleRegistry.devFixtureConfig()

        val skippedEval = AssessmentEngine.evaluateScore(protocol, AssessmentStatus.SKIPPED, null, devRules)
        assertNull(skippedEval.scoreLabel)
        assertNull(skippedEval.appliedRuleId)

        val incompleteEval = AssessmentEngine.evaluateScore(protocol, AssessmentStatus.INCOMPLETE, 5.0, devRules)
        assertNull(incompleteEval.scoreLabel)

        val unscoredEval = AssessmentEngine.evaluateScore(protocol, AssessmentStatus.UNSCORED, 6.0, devRules)
        assertNull(unscoredEval.scoreLabel)

        // Ensure skipped records don't trigger exercise swaps in plan generation
        val profile = UserPersonalizationProfile(userId = "u1", primaryGoal = PrimaryGoal.STRENGTH.name)
        val skippedRec = AssessmentRecord(
            id = "a1",
            userId = "u1",
            protocolId = "ankle_dorsiflexion_wall",
            category = AssessmentCategory.STATIC.name,
            status = AssessmentStatus.SKIPPED.name,
            primaryValue = null
        )
        val plan = TrainingPlanEngine.generateWeeklyPlan("u1", null, profile, listOf(skippedRec), devRules)
        assertTrue(plan.appliedRuleIds.none { it == "rule_adapt_squat_ankle" })
    }

    @Test
    fun `equipment substitution and day shift produce clear plan explanations`() {
        val prodRules = DomainRuleRegistry.productionDefault()
        val oldProfile = UserPersonalizationProfile(
            userId = "u1",
            primaryGoal = PrimaryGoal.MUSCLE_GAIN.name,
            availableEquipment = listOf(EquipmentType.BARBELL.name, EquipmentType.BODYWEIGHT.name),
            preferredDays = listOf(Weekday.MON.name, Weekday.WED.name, Weekday.FRI.name)
        )
        val oldPlan = TrainingPlanEngine.generateWeeklyPlan("u1", null, oldProfile, emptyList(), prodRules)

        // User removes barbell (only bodyweight) & switches WED -> THU
        val updatedProfile = oldProfile.copy(
            availableEquipment = listOf(EquipmentType.BODYWEIGHT.name),
            preferredDays = listOf(Weekday.MON.name, Weekday.THU.name, Weekday.FRI.name)
        )
        val newPlan = TrainingPlanEngine.generateWeeklyPlan("u1", null, updatedProfile, emptyList(), prodRules, oldPlan)

        assertTrue(newPlan.explanations.any { it.contains("Rescheduled") })
        assertTrue(newPlan.explanations.any { it.contains("Swapped") })
        val trainingDays = newPlan.parsedDays.filter { it.sessionType == "TRAINING" }
        assertTrue(trainingDays.all { day ->
            day.parsedExercises.all { slot -> slot.equipment == "Bodyweight" }
        })
    }

    @Test
    fun `unreviewed clinical rules stay disabled in production strict mode and activate only in dev fixture mode`() {
        val prodRules = DomainRuleRegistry.productionDefault()
        val devRules = DomainRuleRegistry.devFixtureConfig()

        val maint = 2200.0
        val cfg500 = UserNutritionConfig(
            userId = "u1",
            adjustmentMode = CalorieAdjustmentMode.DEFICIT_ABSOLUTE_KCAL.name,
            adjustmentValue = 500.0
        )
        val cfg1000 = UserNutritionConfig(
            userId = "u1",
            adjustmentMode = CalorieAdjustmentMode.DEFICIT_ABSOLUTE_KCAL.name,
            adjustmentValue = 1000.0
        )

        val prod500 = NutritionCalculator.computeCalorieTarget(maint, cfg500, prodRules)
        assertEquals(TargetValidationStatus.UNREVIEWED_MANUAL_ONLY, prod500.validationStatus)

        val dev500 = NutritionCalculator.computeCalorieTarget(maint, cfg500, devRules)
        assertEquals(TargetValidationStatus.WITHIN_REVIEWED_LIMIT, dev500.validationStatus)
        assertEquals(1700.0, dev500.targetKcal!!, 0.1)

        val dev1000 = NutritionCalculator.computeCalorieTarget(maint, cfg1000, devRules)
        assertEquals(TargetValidationStatus.EXCEEDS_REVIEWED_LIMIT, dev1000.validationStatus)

        // Assessment adaptation rule: inactive in production strict, active in dev fixture
        val lowAnkle = AssessmentRecord(
            id = "a_low",
            userId = "u1",
            protocolId = "ankle_dorsiflexion_wall",
            category = AssessmentCategory.STATIC.name,
            status = AssessmentStatus.COMPLETED.name,
            primaryValue = 5.0,
            unit = "cm"
        )
        val profile = UserPersonalizationProfile(
            userId = "u1",
            primaryGoal = PrimaryGoal.STRENGTH.name,
            availableEquipment = EquipmentType.entries.map { it.name }
        )
        val prodPlan = TrainingPlanEngine.generateWeeklyPlan("u1", null, profile, listOf(lowAnkle), prodRules)
        assertFalse(prodPlan.appliedRuleIds.contains("rule_adapt_squat_ankle"))
        assertTrue(prodPlan.explanations.any { it.contains("disabled pending clinical review") })

        val devPlan = TrainingPlanEngine.generateWeeklyPlan("u1", null, profile, listOf(lowAnkle), devRules)
        assertTrue(devPlan.appliedRuleIds.contains("rule_adapt_squat_ankle"))
    }

    @Test
    fun `yoyo dieting is strictly excluded from selectable eating patterns and carb cycling aligns with training days`() {
        assertFalse(SelectableEatingPattern.entries.any { it.name.contains("YO", ignoreCase = true) })
        assertEquals(SelectableEatingPattern.NONE, SelectableEatingPattern.fromRaw("YO_YO_DIETING"))

        val rules = DomainRuleRegistry.productionDefault()
        val cfg = UserNutritionConfig(
            userId = "u1",
            eatingPattern = SelectableEatingPattern.CARB_CYCLING.name,
            carbCycleHighCarbsG = 280L,
            carbCycleLowCarbsG = 95L,
            proteinPerKgTarget = 1.8
        )
        val trainingTarget = NutritionCalculator.calculatePatternTargets(2400.0, 75.0, cfg, isTrainingDay = true, ruleSet = rules)
        val restTarget = NutritionCalculator.calculatePatternTargets(2400.0, 75.0, cfg, isTrainingDay = false, ruleSet = rules)
        assertTrue(trainingTarget.carbsG!! > restTarget.carbsG!!)
    }

    @Test
    fun `existing user profile and workout routine models remain backward compatible with missing extension fields`() {
        val legacyUser = UserProfile(userId = "legacy_1", displayName = "Ali", role = "STUDENT")
        assertEquals("STUDENT", legacyUser.role)
        assertEquals("en", legacyUser.preferredLanguage)

        val legacyRoutine = WorkoutRoutine(ownerId = "legacy_1", title = "Old Routine")
        assertEquals("Old Routine", legacyRoutine.title)
        assertEquals(45L, legacyRoutine.estimatedMinutes)

        val persProfile = UserPersonalizationProfile(
            userId = "u1",
            ageYears = 30L,
            sexForBmr = BiologicalSexForBmr.MALE.name,
            heightCm = 180.0,
            weightKg = 80.0,
            activityLevel = ActivityLevel.MODERATE.name,
            trainingExperience = TrainingExperience.INTERMEDIATE.name
        )
        assertEquals(2L, persProfile.schemaVersion)
        val est = NutritionCalculator.estimateMaintenance(persProfile, UserNutritionConfig(userId = "u1"))
        assertNotNull(est.tdeeMaintenanceKcal)
        // Mifflin-St Jeor Male: 10*80 + 6.25*180 - 5*30 + 5 = 800 + 1125 - 150 + 5 = 1780 * 1.55 = 2759
        assertEquals(2759.0, est.tdeeMaintenanceKcal!!, 2.0)
    }
}
