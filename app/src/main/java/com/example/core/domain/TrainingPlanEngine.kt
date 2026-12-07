package com.example.core.domain

import com.example.core.model.AssessmentRecord
import com.example.core.model.AssessmentStatus
import com.example.core.model.EquipmentType
import com.example.core.model.ExerciseCatalogItem
import com.example.core.model.OpenGymExerciseCatalog
import com.example.core.model.PlanInfluenceFactor
import com.example.core.model.PlannedExerciseSlot
import com.example.core.model.PlannedSessionStatus
import com.example.core.model.PrimaryGoal
import com.example.core.model.ProposedPlanDiff
import com.example.core.model.RoutineDifficulty
import com.example.core.model.TrainingExperience
import com.example.core.model.UserPersonalizationProfile
import com.example.core.model.Weekday
import com.example.core.model.WeeklyPlanDay
import com.example.core.model.WeeklyTrainingPlan

object TrainingPlanEngine {

    fun findCompatibleExercise(
        desired: ExerciseCatalogItem,
        availableEquipment: Set<EquipmentType>,
        limitations: List<String>
    ): Pair<ExerciseCatalogItem, String?> {
        val equipmentPool = availableEquipment.ifEmpty { setOf(EquipmentType.BODYWEIGHT) }
        val limitText = limitations.joinToString(" ").lowercase()

        fun violatesLimitation(item: ExerciseCatalogItem): Boolean {
            if ("shoulder" in limitText && item.id == "ohp") return true
            if ("knee" in limitText && item.id == "bulgarian_split") return true
            if ("back" in limitText && item.id == "deadlift") return true
            return false
        }

        if (desired.equipmentType in equipmentPool && !violatesLimitation(desired)) {
            return desired to null
        }

        // Try listed alternatives first
        for (altId in desired.alternativeIds) {
            val alt = OpenGymExerciseCatalog.findById(altId) ?: continue
            if (alt.equipmentType in equipmentPool && !violatesLimitation(alt)) {
                val reason = if (desired.equipmentType !in equipmentPool) {
                    "Swapped ${desired.name} → ${alt.name} (fits available equipment: ${alt.equipment})"
                } else {
                    "Swapped ${desired.name} → ${alt.name} (respects movement limitation)"
                }
                return alt to reason
            }
        }

        // Fallback to any compatible exercise in same movement pattern or muscle group
        val fallback = OpenGymExerciseCatalog.exercises.firstOrNull { candidate ->
            candidate.id != desired.id &&
                candidate.equipmentType in equipmentPool &&
                !violatesLimitation(candidate) &&
                (candidate.movementPattern == desired.movementPattern || candidate.muscleGroup == desired.muscleGroup)
        } ?: OpenGymExerciseCatalog.exercises.firstOrNull {
            it.equipmentType == EquipmentType.BODYWEIGHT && !violatesLimitation(it)
        } ?: desired

        val reason = if (fallback.id != desired.id) {
            "Swapped ${desired.name} → ${fallback.name} (compatible with available gear)"
        } else null
        return fallback to reason
    }

    fun generateWeeklyPlan(
        userId: String,
        coachId: String?,
        profile: UserPersonalizationProfile,
        assessments: List<AssessmentRecord>,
        ruleSet: DomainRuleSet,
        previousPlan: WeeklyTrainingPlan? = null
    ): WeeklyTrainingPlan {
        val goal = profile.parsedGoal
        val experience = profile.parsedExperience
        val equipment = profile.parsedEquipment
        val selectedDays = profile.parsedDays

        val explanations = mutableListOf<String>()
        val appliedRules = mutableListOf<String>()

        // Check schedule shifts compared to previous plan
        if (previousPlan != null) {
            val oldTrainingDays = previousPlan.parsedDays
                .filter { it.sessionType == "TRAINING" }
                .map { it.parsedDay }
                .toSet()
            val newTrainingDays = selectedDays.toSet()
            val movedOut = oldTrainingDays - newTrainingDays
            val movedIn = newTrainingDays - oldTrainingDays
            if (movedOut.isNotEmpty() && movedIn.isNotEmpty()) {
                explanations += "Rescheduled session(s) from ${movedOut.joinToString { it.shortCode }} to ${movedIn.joinToString { it.shortCode }} to match weekly availability."
            }
        }

        // Latest completed assessments by protocolId
        val latestAssessments = assessments
            .filter { it.parsedStatus == AssessmentStatus.COMPLETED && it.primaryValue != null }
            .groupBy { it.protocolId }
            .mapValues { (_, list) -> list.first() }

        // Evaluate active assessment adaptation rules ONLY when ruleSet.isActive(...) is true
        val activeAdaptations = mutableMapOf<String, Pair<String, String>>() // exerciseId -> (substituteId, explanation)
        for (rule in ruleSet.assessmentAdaptations) {
            val latest = latestAssessments[rule.protocolId] ?: continue
            val value = latest.primaryValue ?: continue
            if (value < rule.triggerWhenBelowCutoff) {
                if (ruleSet.isActive(rule.metadata)) {
                    activeAdaptations[rule.avoidPattern] = rule.substituteExerciseId to rule.explanationTemplate
                    appliedRules += rule.metadata.id
                    explanations += "${rule.explanationTemplate} [Rule: ${rule.metadata.id}]"
                } else {
                    explanations += "Assessment '${rule.protocolId}' recorded (${value} ${latest.unit}), but automatic exercise adaptation (${rule.metadata.id}) is disabled pending clinical review."
                }
            }
        }

        if (!ruleSet.isActive(ruleSet.progressionRule.metadata)) {
            explanations += "Automated progression load increments are unreviewed & disabled — adjust weights manually or with your coach."
        } else {
            appliedRules += ruleSet.progressionRule.metadata.id
        }

        val templates = buildDayTemplates(goal, experience, selectedDays.size)
        val dayMap = mutableMapOf<Weekday, WeeklyPlanDay>()

        selectedDays.forEachIndexed { idx, weekday ->
            val template = templates[idx % templates.size]
            val dayNotes = mutableListOf<String>()
            val slots = template.exerciseIds.mapNotNull { desiredId ->
                var targetId = desiredId
                activeAdaptations[desiredId]?.let { (subId, exp) ->
                    targetId = subId
                    dayNotes += exp
                }
                val baseExercise = OpenGymExerciseCatalog.findById(targetId) ?: return@mapNotNull null
                val (resolved, swapReason) = findCompatibleExercise(baseExercise, equipment, profile.movementLimitations)
                if (swapReason != null) {
                    dayNotes += swapReason
                    if (swapReason !in explanations) explanations += swapReason
                }
                val tunedSets = tuneSetsForExperienceAndGoal(resolved.defaultSets, experience, goal)
                val tunedReps = tuneRepsForGoal(resolved.defaultReps, goal)
                PlannedExerciseSlot(
                    exerciseId = resolved.id,
                    name = resolved.name,
                    persianName = resolved.persianName,
                    muscleGroup = resolved.muscleGroup.name,
                    movementPattern = resolved.movementPattern.name,
                    equipment = resolved.equipment,
                    sets = tunedSets.toLong(),
                    reps = tunedReps,
                    targetLoadKg = null,
                    durationMinutes = resolved.defaultDurationMinutes?.toLong(),
                    restSeconds = resolved.defaultRestSeconds.toLong(),
                    substitutedFromId = if (resolved.id != desiredId) desiredId else null,
                    substitutionReason = swapReason ?: activeAdaptations[desiredId]?.second
                )
            }

            // Preserve completion status if regenerating on the same weekday
            val prevStatus = previousPlan?.parsedDays?.firstOrNull { it.parsedDay == weekday }?.status
                ?: PlannedSessionStatus.PLANNED.name

            dayMap[weekday] = WeeklyPlanDay(
                weekday = weekday.name,
                focusTitle = template.title,
                sessionType = "TRAINING",
                status = prevStatus,
                estimatedMinutes = (slots.size * 10 + 10).coerceIn(25, 90).toLong(),
                exercises = slots.map { it.toFirestoreMap() },
                adaptationNotes = dayNotes.distinct()
            )
        }

        // Fill remaining days as Recovery / Rest
        val allDays = Weekday.entries.sortedBy { it.orderIndex }.map { day ->
            dayMap[day] ?: WeeklyPlanDay(
                weekday = day.name,
                focusTitle = if (goal == PrimaryGoal.MOBILITY) "Light Mobility & Steps" else "Rest & Recovery",
                sessionType = "REST",
                status = PlannedSessionStatus.PLANNED.name,
                estimatedMinutes = if (goal == PrimaryGoal.MOBILITY) 15L else 0L,
                exercises = if (goal == PrimaryGoal.MOBILITY) {
                    OpenGymExerciseCatalog.findById("thoracic_open_book")?.let {
                        listOf(
                            PlannedExerciseSlot(
                                exerciseId = it.id,
                                name = it.name,
                                persianName = it.persianName,
                                muscleGroup = it.muscleGroup.name,
                                movementPattern = it.movementPattern.name,
                                equipment = it.equipment,
                                sets = 2L,
                                reps = it.defaultReps,
                                durationMinutes = 15L,
                                restSeconds = 30L
                            ).toFirestoreMap()
                        )
                    } ?: emptyList()
                } else emptyList(),
                adaptationNotes = emptyList()
            )
        }

        val planTitle = "${goal.name.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }} • ${selectedDays.size}d/wk"
        return WeeklyTrainingPlan(
            id = previousPlan?.id ?: "",
            userId = userId,
            coachId = coachId,
            title = planTitle,
            goal = goal.name,
            experience = experience.name,
            days = allDays.map { it.toFirestoreMap() },
            explanations = explanations.distinct().take(12),
            appliedRuleIds = appliedRules.distinct().take(12),
            schemaVersion = 2L
        )
    }

    fun substituteExerciseInPlan(
        plan: WeeklyTrainingPlan,
        weekday: Weekday,
        slotIndex: Int,
        replacement: ExerciseCatalogItem,
        reason: String
    ): WeeklyTrainingPlan {
        val updatedDays = plan.parsedDays.map { day ->
            if (day.parsedDay != weekday) {
                day
            } else {
                val updatedSlots = day.parsedExercises.mapIndexed { idx, slot ->
                    if (idx == slotIndex) {
                        slot.copy(
                            exerciseId = replacement.id,
                            name = replacement.name,
                            persianName = replacement.persianName,
                            muscleGroup = replacement.muscleGroup.name,
                            movementPattern = replacement.movementPattern.name,
                            equipment = replacement.equipment,
                            durationMinutes = replacement.defaultDurationMinutes?.toLong(),
                            restSeconds = replacement.defaultRestSeconds.toLong(),
                            substitutedFromId = slot.substitutedFromId ?: slot.exerciseId,
                            substitutionReason = reason
                        )
                    } else slot
                }
                day.copy(
                    exercises = updatedSlots.map { it.toFirestoreMap() },
                    adaptationNotes = (day.adaptationNotes + reason).distinct().take(8)
                )
            }
        }
        return plan.copy(
            days = updatedDays.map { it.toFirestoreMap() },
            explanations = (plan.explanations + reason).distinct().take(12)
        )
    }

    fun buildInfluenceFactors(
        profile: UserPersonalizationProfile,
        assessments: List<AssessmentRecord>,
        ruleSet: DomainRuleSet
    ): List<PlanInfluenceFactor> = buildList {
        add(PlanInfluenceFactor("goal", "Primary Goal: ${profile.parsedGoal.name.replace('_', ' ')}"))
        add(PlanInfluenceFactor("experience", "Training Experience: ${profile.parsedExperience.name} (${profile.parsedDays.size} days/wk: ${profile.parsedDays.joinToString { it.shortCode }})"))
        add(PlanInfluenceFactor("equipment", "Available Equipment: ${profile.parsedEquipment.joinToString { it.name }}"))
        if (profile.movementLimitations.isNotEmpty()) {
            add(PlanInfluenceFactor("limitations", "Movement Limitations: ${profile.movementLimitations.joinToString()}"))
        }
        val completedAssessments = assessments.count { it.parsedStatus == AssessmentStatus.COMPLETED }
        val activeRules = ruleSet.assessmentAdaptations.count { ruleSet.isActive(it.metadata) }
        add(
            PlanInfluenceFactor(
                "assessments",
                if (completedAssessments == 0) {
                    "Assessments: None logged yet (baseline pending)"
                } else if (activeRules == 0) {
                    "Assessments: $completedAssessments completed (clinical auto-adaptation rules unreviewed & disabled)"
                } else {
                    "Assessments: $completedAssessments completed ($activeRules active adaptation rule(s))"
                }
            )
        )
        if (profile.dietaryPreferences.isNotEmpty() || profile.allergies.isNotEmpty()) {
            add(
                PlanInfluenceFactor(
                    "nutrition",
                    "Diet Prefs: ${profile.dietaryPreferences.joinToString().ifBlank { "None" }} | Allergies: ${profile.allergies.joinToString().ifBlank { "None" }}"
                )
            )
        }
    }

    fun buildProposedDiff(
        oldProfile: UserPersonalizationProfile?,
        newProfile: UserPersonalizationProfile
    ): ProposedPlanDiff {
        val changes = mutableListOf<String>()
        if (oldProfile == null) {
            changes += "Create initial weekly plan for ${newProfile.parsedGoal.name.replace('_', ' ')} (${newProfile.parsedDays.size} days/wk)."
        } else {
            if (oldProfile.primaryGoal != newProfile.primaryGoal) {
                changes += "Primary goal: ${oldProfile.primaryGoal} → ${newProfile.primaryGoal}"
            }
            if (oldProfile.preferredDays != newProfile.preferredDays) {
                changes += "Weekly schedule: ${oldProfile.parsedDays.joinToString { it.shortCode }} → ${newProfile.parsedDays.joinToString { it.shortCode }}"
            }
            if (oldProfile.availableEquipment != newProfile.availableEquipment) {
                changes += "Equipment filter updated — incompatible lifts will be swapped to available alternatives."
            }
            if (oldProfile.movementLimitations != newProfile.movementLimitations) {
                changes += "Movement limitations updated: ${newProfile.movementLimitations.joinToString().ifBlank { "None" }}"
            }
            if (oldProfile.weightKg != newProfile.weightKg || oldProfile.activityLevel != newProfile.activityLevel) {
                changes += "Energy & maintenance calorie estimate will recalculate from updated body/activity inputs."
            }
        }
        if (changes.isEmpty()) {
            changes += "Refresh weekly plan and nutrition estimates with current settings."
        }
        return ProposedPlanDiff("Proposed Plan Changes", changes)
    }

    private data class DayTemplate(val title: String, val exerciseIds: List<String>)

    private fun buildDayTemplates(
        goal: PrimaryGoal,
        experience: TrainingExperience,
        dayCount: Int
    ): List<DayTemplate> {
        return when (goal) {
            PrimaryGoal.MOBILITY -> listOf(
                DayTemplate("Thoracic, Hip & Ankle Mobility", listOf("thoracic_open_book", "goblet_squat", "glute_bridge", "face_pull")),
                DayTemplate("Full-Body Control & Core", listOf("plank_weighted", "db_one_arm_row", "push_ups", "brisk_incline_walk"))
            )
            PrimaryGoal.STRENGTH -> if (dayCount >= 4) {
                listOf(
                    DayTemplate("Upper Strength (Push/Pull)", listOf("bench_press", "barbell_row", "ohp", "pull_ups")),
                    DayTemplate("Lower Strength (Squat Focus)", listOf("back_squat", "rdl", "bulgarian_split", "plank_weighted")),
                    DayTemplate("Upper Press & Back Lockout", listOf("ohp", "pull_ups", "incline_db_press", "face_pull")),
                    DayTemplate("Posterior Hinge & Core", listOf("deadlift", "goblet_squat", "hanging_leg_raise", "barbell_curl"))
                )
            } else {
                listOf(
                    DayTemplate("Strength Full Body A", listOf("back_squat", "bench_press", "barbell_row", "plank_weighted")),
                    DayTemplate("Strength Full Body B", listOf("deadlift", "ohp", "pull_ups", "goblet_squat"))
                )
            }
            PrimaryGoal.FAT_LOSS -> listOf(
                DayTemplate("Metabolic Full Body + Zone 2", listOf("goblet_squat", "incline_db_press", "db_one_arm_row", "assault_bike")),
                DayTemplate("Posterior Chain & Conditioning", listOf("kb_deadlift", "push_ups", "band_lat_pulldown", "brisk_incline_walk")),
                DayTemplate("Upper Circuit & Core", listOf("db_shoulder_press", "bulgarian_split", "plank_weighted", "rowing_erg"))
            )
            else -> if (dayCount >= 4 && experience != TrainingExperience.BEGINNER) {
                listOf(
                    DayTemplate("Upper Hypertrophy", listOf("bench_press", "barbell_row", "incline_db_press", "face_pull", "tricep_pushdown")),
                    DayTemplate("Lower Hypertrophy", listOf("back_squat", "rdl", "bulgarian_split", "plank_weighted")),
                    DayTemplate("Push & Shoulders", listOf("ohp", "incline_db_press", "lateral_raise", "tricep_pushdown")),
                    DayTemplate("Pull & Posterior", listOf("pull_ups", "db_one_arm_row", "kb_deadlift", "barbell_curl"))
                )
            } else {
                listOf(
                    DayTemplate("Full Body Foundation A", listOf("back_squat", "bench_press", "barbell_row", "plank_weighted")),
                    DayTemplate("Full Body Foundation B", listOf("rdl", "ohp", "pull_ups", "goblet_squat")),
                    DayTemplate("Full Body Conditioning & Arms", listOf("incline_db_press", "db_one_arm_row", "bulgarian_split", "brisk_incline_walk"))
                )
            }
        }
    }

    private fun tuneSetsForExperienceAndGoal(baseSets: Int, exp: TrainingExperience, goal: PrimaryGoal): Int {
        val adj = when (exp) {
            TrainingExperience.BEGINNER -> -1
            TrainingExperience.INTERMEDIATE -> 0
            TrainingExperience.ADVANCED -> 1
        }
        val minS = if (goal == PrimaryGoal.MOBILITY) 2 else 2
        return (baseSets + adj).coerceIn(minS, 5)
    }

    private fun tuneRepsForGoal(defaultReps: String, goal: PrimaryGoal): String {
        if (defaultReps.contains("s") || defaultReps.contains("min") || defaultReps.contains("m")) return defaultReps
        return when (goal) {
            PrimaryGoal.STRENGTH -> "4-6"
            PrimaryGoal.FAT_LOSS -> "10-15"
            PrimaryGoal.MOBILITY -> "8-12"
            else -> defaultReps
        }
    }
}
