package com.example.core.domain

import com.example.core.model.AssessmentCategory

enum class RuleReviewStatus {
    REVIEWED,
    UNREVIEWED_DRAFT,
    DEV_FIXTURE
}

enum class RuleCategory {
    ASSESSMENT_SCORING,
    ASSESSMENT_EXERCISE_ADAPTATION,
    TRAINING_PROGRESSION,
    CALORIE_SAFETY_LIMITS,
    DIETARY_ELIGIBILITY
}

enum class RuleEngineMode {
    PRODUCTION_STRICT,
    DEV_FIXTURE_PREVIEW
}

data class DomainRuleMetadata(
    val id: String,
    val category: RuleCategory,
    val title: String,
    val sourceRef: String,
    val reviewerName: String?,
    val version: String,
    val status: RuleReviewStatus,
    val summary: String,
    val requiredDatasetOrDecision: String
)

data class CalorieLimitRuleConfig(
    val metadata: DomainRuleMetadata,
    val maxDeficitKcal: Double,
    val maxDeficitPercent: Double,
    val maxSurplusKcal: Double,
    val maxSurplusPercent: Double,
    val minSafeTargetKcal: Double
)

data class AssessmentThresholdRuleConfig(
    val metadata: DomainRuleMetadata,
    val protocolId: String,
    val category: AssessmentCategory,
    val lowScoreCutoff: Double,
    val strongScoreCutoff: Double,
    val higherIsBetter: Boolean
)

data class AssessmentAdaptationRuleConfig(
    val metadata: DomainRuleMetadata,
    val protocolId: String,
    val triggerWhenBelowCutoff: Double,
    val avoidPattern: String,
    val substituteExerciseId: String,
    val explanationTemplate: String
)

data class DietaryEligibilityRuleConfig(
    val metadata: DomainRuleMetadata,
    val patternKey: String,
    val requiresMedicalScreeningNote: String
)

data class TrainingProgressionRuleConfig(
    val metadata: DomainRuleMetadata,
    val compoundIncrementKg: Double,
    val isolationIncrementKg: Double,
    val progressionTriggerSessions: Int
)

data class DomainRuleSet(
    val mode: RuleEngineMode,
    val calorieLimitRule: CalorieLimitRuleConfig,
    val assessmentThresholds: List<AssessmentThresholdRuleConfig>,
    val assessmentAdaptations: List<AssessmentAdaptationRuleConfig>,
    val dietaryEligibilityRules: List<DietaryEligibilityRuleConfig>,
    val progressionRule: TrainingProgressionRuleConfig
) {
    fun isActive(meta: DomainRuleMetadata): Boolean = when (mode) {
        RuleEngineMode.PRODUCTION_STRICT -> meta.status == RuleReviewStatus.REVIEWED
        RuleEngineMode.DEV_FIXTURE_PREVIEW ->
            meta.status == RuleReviewStatus.REVIEWED || meta.status == RuleReviewStatus.DEV_FIXTURE
    }

    fun allRuleMetadata(): List<DomainRuleMetadata> = buildList {
        add(calorieLimitRule.metadata)
        addAll(assessmentThresholds.map { it.metadata })
        addAll(assessmentAdaptations.map { it.metadata })
        addAll(dietaryEligibilityRules.map { it.metadata })
        add(progressionRule.metadata)
    }
}

object DomainRuleRegistry {
    /**
     * Production default keeps clinical, nutrition, scoring, and exercise-prescription rules
     * UNREVIEWED_DRAFT (disabled for real users) until clinically reviewed & signed off.
     */
    fun productionDefault(): DomainRuleSet = buildRuleSet(
        mode = RuleEngineMode.PRODUCTION_STRICT,
        defaultClinicalStatus = RuleReviewStatus.UNREVIEWED_DRAFT
    )

    /**
     * Clearly labeled Development Fixtures for automated verification and reviewer preview.
     */
    fun devFixtureConfig(): DomainRuleSet = buildRuleSet(
        mode = RuleEngineMode.DEV_FIXTURE_PREVIEW,
        defaultClinicalStatus = RuleReviewStatus.DEV_FIXTURE
    )

    private fun buildRuleSet(
        mode: RuleEngineMode,
        defaultClinicalStatus: RuleReviewStatus
    ): DomainRuleSet {
        val reviewer = if (defaultClinicalStatus == RuleReviewStatus.DEV_FIXTURE) {
            "DEV_FIXTURE (Testing Only — Not Clinically Approved)"
        } else {
            null
        }
        val sourcePrefix = if (defaultClinicalStatus == RuleReviewStatus.DEV_FIXTURE) {
            "Fixture v0.1-test"
        } else {
            "Pending Clinical & Sports-Science Board Sign-off"
        }

        return DomainRuleSet(
            mode = mode,
            calorieLimitRule = CalorieLimitRuleConfig(
                metadata = DomainRuleMetadata(
                    id = "rule_calorie_safety_bounds",
                    category = RuleCategory.CALORIE_SAFETY_LIMITS,
                    title = "Calorie Deficit & Surplus Safety Guardrails",
                    sourceRef = sourcePrefix,
                    reviewerName = reviewer,
                    version = "0.1",
                    status = defaultClinicalStatus,
                    summary = "Validates user-requested kcal or % deficit/surplus (e.g. 500 or 1,000 kcal) against reviewed floor & max rate bounds; never auto-escalates deficits.",
                    requiredDatasetOrDecision = "Reviewed clinical min floor (kcal/day) and max safe deficit/surplus bounds per BMI/goal."
                ),
                maxDeficitKcal = 750.0,
                maxDeficitPercent = 25.0,
                maxSurplusKcal = 500.0,
                maxSurplusPercent = 20.0,
                minSafeTargetKcal = 1200.0
            ),
            assessmentThresholds = listOf(
                AssessmentThresholdRuleConfig(
                    metadata = DomainRuleMetadata(
                        id = "rule_assess_overhead_squat_score",
                        category = RuleCategory.ASSESSMENT_SCORING,
                        title = "Overhead Squat Screen Scoring Cutoffs",
                        sourceRef = sourcePrefix,
                        reviewerName = reviewer,
                        version = "0.1",
                        status = defaultClinicalStatus,
                        summary = "Classifies clean bodyweight overhead squat reps when reviewed normative cutoffs are enabled.",
                        requiredDatasetOrDecision = "Age/sex-stratified movement screening cutoff table from sports physiotherapist."
                    ),
                    protocolId = "overhead_squat_screen",
                    category = AssessmentCategory.DYNAMIC,
                    lowScoreCutoff = 3.0,
                    strongScoreCutoff = 5.0,
                    higherIsBetter = true
                ),
                AssessmentThresholdRuleConfig(
                    metadata = DomainRuleMetadata(
                        id = "rule_assess_ankle_dorsiflexion_score",
                        category = RuleCategory.ASSESSMENT_SCORING,
                        title = "Knee-to-Wall Ankle Dorsiflexion Cutoffs",
                        sourceRef = sourcePrefix,
                        reviewerName = reviewer,
                        version = "0.1",
                        status = defaultClinicalStatus,
                        summary = "Evaluates ankle mobility clearance distance in cm.",
                        requiredDatasetOrDecision = "Reviewed ankle mobility cm threshold and asymmetry limit."
                    ),
                    protocolId = "ankle_dorsiflexion_wall",
                    category = AssessmentCategory.STATIC,
                    lowScoreCutoff = 8.0,
                    strongScoreCutoff = 12.0,
                    higherIsBetter = true
                ),
                AssessmentThresholdRuleConfig(
                    metadata = DomainRuleMetadata(
                        id = "rule_assess_plank_score",
                        category = RuleCategory.ASSESSMENT_SCORING,
                        title = "Plank Endurance Hold Cutoffs",
                        sourceRef = sourcePrefix,
                        reviewerName = reviewer,
                        version = "0.1",
                        status = defaultClinicalStatus,
                        summary = "Scores trunk isometric endurance hold in seconds.",
                        requiredDatasetOrDecision = "Reviewed normative isometric core endurance table."
                    ),
                    protocolId = "plank_hold_test",
                    category = AssessmentCategory.DYNAMIC,
                    lowScoreCutoff = 35.0,
                    strongScoreCutoff = 75.0,
                    higherIsBetter = true
                ),
                AssessmentThresholdRuleConfig(
                    metadata = DomainRuleMetadata(
                        id = "rule_assess_pushup_score",
                        category = RuleCategory.ASSESSMENT_SCORING,
                        title = "Push-Up Capacity Cutoffs",
                        sourceRef = sourcePrefix,
                        reviewerName = reviewer,
                        version = "0.1",
                        status = defaultClinicalStatus,
                        summary = "Scores strict push-up endurance repetitions.",
                        requiredDatasetOrDecision = "Reviewed age/sex push-up normative brackets."
                    ),
                    protocolId = "pushup_endurance_test",
                    category = AssessmentCategory.DYNAMIC,
                    lowScoreCutoff = 8.0,
                    strongScoreCutoff = 20.0,
                    higherIsBetter = true
                )
            ),
            assessmentAdaptations = listOf(
                AssessmentAdaptationRuleConfig(
                    metadata = DomainRuleMetadata(
                        id = "rule_adapt_squat_ankle",
                        category = RuleCategory.ASSESSMENT_EXERCISE_ADAPTATION,
                        title = "Ankle Mobility → Squat Variation Substitution",
                        sourceRef = sourcePrefix,
                        reviewerName = reviewer,
                        version = "0.1",
                        status = defaultClinicalStatus,
                        summary = "Substitutes High-Bar Back Squat with Goblet Squat + heel-elevated mobility cue when ankle dorsiflexion is below threshold.",
                        requiredDatasetOrDecision = "Clinician-approved exercise contraindication and regression matrix."
                    ),
                    protocolId = "ankle_dorsiflexion_wall",
                    triggerWhenBelowCutoff = 8.0,
                    avoidPattern = "back_squat",
                    substituteExerciseId = "goblet_squat",
                    explanationTemplate = "Swapped Back Squat for Goblet Squat based on Knee-to-Wall ankle test (< 8 cm)."
                ),
                AssessmentAdaptationRuleConfig(
                    metadata = DomainRuleMetadata(
                        id = "rule_adapt_overhead_mobility",
                        category = RuleCategory.ASSESSMENT_EXERCISE_ADAPTATION,
                        title = "Overhead Screen → Vertical Press Adaptation",
                        sourceRef = sourcePrefix,
                        reviewerName = reviewer,
                        version = "0.1",
                        status = defaultClinicalStatus,
                        summary = "Replaces Overhead Barbell Press with Landmine / Incline Dumbbell Press when overhead screen score is below threshold.",
                        requiredDatasetOrDecision = "Physiotherapy clearance criteria for overhead loading."
                    ),
                    protocolId = "overhead_squat_screen",
                    triggerWhenBelowCutoff = 3.0,
                    avoidPattern = "ohp",
                    substituteExerciseId = "incline_db_press",
                    explanationTemplate = "Swapped Overhead Press for Incline Dumbbell Press per Overhead Squat Screen (< 3 clean reps)."
                )
            ),
            dietaryEligibilityRules = listOf(
                DietaryEligibilityRuleConfig(
                    metadata = DomainRuleMetadata(
                        id = "rule_diet_ketogenic_eligibility",
                        category = RuleCategory.DIETARY_ELIGIBILITY,
                        title = "Ketogenic Pattern Eligibility Screening",
                        sourceRef = sourcePrefix,
                        reviewerName = reviewer,
                        version = "0.1",
                        status = defaultClinicalStatus,
                        summary = "Screens contraindications (diabetes medications, kidney/hepatic history, pregnancy) before recommending ketogenic macro caps.",
                        requiredDatasetOrDecision = "Registered Dietitian clinical screening questionnaire & contraindication rules."
                    ),
                    patternKey = "KETOGENIC",
                    requiresMedicalScreeningNote = "Requires dietitian/medical clearance for very-low-carb targets."
                ),
                DietaryEligibilityRuleConfig(
                    metadata = DomainRuleMetadata(
                        id = "rule_diet_if_eligibility",
                        category = RuleCategory.DIETARY_ELIGIBILITY,
                        title = "Intermittent Fasting Eligibility Screening",
                        sourceRef = sourcePrefix,
                        reviewerName = reviewer,
                        version = "0.1",
                        status = defaultClinicalStatus,
                        summary = "Flags eating-disorder history, pregnancy, or hypoglycemia risk before recommending fasting windows.",
                        requiredDatasetOrDecision = "Clinical screening questions for time-restricted eating."
                    ),
                    patternKey = "INTERMITTENT_FASTING",
                    requiresMedicalScreeningNote = "Confirm time-restricted eating suits medical & training schedule."
                ),
                DietaryEligibilityRuleConfig(
                    metadata = DomainRuleMetadata(
                        id = "rule_diet_atkins_eligibility",
                        category = RuleCategory.DIETARY_ELIGIBILITY,
                        title = "Atkins-Style Carb Restriction Screening",
                        sourceRef = sourcePrefix,
                        reviewerName = reviewer,
                        version = "0.1",
                        status = defaultClinicalStatus,
                        summary = "Requires clinical nutrition sign-off for induction-phase net-carb restriction.",
                        requiredDatasetOrDecision = "Reviewed phase transition criteria & fiber adequacy bounds."
                    ),
                    patternKey = "ATKINS_STYLE",
                    requiresMedicalScreeningNote = "Phase-based net carb cap requires nutritionist verification."
                )
            ),
            progressionRule = TrainingProgressionRuleConfig(
                metadata = DomainRuleMetadata(
                    id = "rule_training_progression_auto",
                    category = RuleCategory.TRAINING_PROGRESSION,
                    title = "Automated Progressive Overload Load Step",
                    sourceRef = sourcePrefix,
                    reviewerName = reviewer,
                    version = "0.1",
                    status = defaultClinicalStatus,
                    summary = "Suggests +2.5 kg compound / +1.25 kg isolation increments after consistent completed sessions.",
                    requiredDatasetOrDecision = "Sports-science double-progression criteria by experience & recovery metrics."
                ),
                compoundIncrementKg = 2.5,
                isolationIncrementKg = 1.25,
                progressionTriggerSessions = 2
            )
        )
    }
}
