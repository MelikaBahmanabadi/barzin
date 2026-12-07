package com.example.core.domain

import com.example.core.model.AssessmentProtocol
import com.example.core.model.AssessmentRecord
import com.example.core.model.AssessmentStatus
import kotlin.math.abs

data class AssessmentScoreEvaluation(
    val scoreLabel: String?,
    val appliedRuleId: String?,
    val statusExplanation: String
)

data class AssessmentComparison(
    val protocol: AssessmentProtocol,
    val baseline: AssessmentRecord?,
    val latest: AssessmentRecord?,
    val allRecords: List<AssessmentRecord>,
    val deltaPrimary: Double?,
    val improved: Boolean?,
    val completedCount: Int,
    val skippedOrIncompleteCount: Int
)

object AssessmentEngine {
    fun evaluateScore(
        protocol: AssessmentProtocol,
        status: AssessmentStatus,
        primaryValue: Double?,
        ruleSet: DomainRuleSet
    ): AssessmentScoreEvaluation {
        if (status != AssessmentStatus.COMPLETED || primaryValue == null) {
            return AssessmentScoreEvaluation(
                scoreLabel = null,
                appliedRuleId = null,
                statusExplanation = "Recorded as ${status.name.lowercase()} (unscored)"
            )
        }

        val rule = ruleSet.assessmentThresholds.firstOrNull { it.protocolId == protocol.id }
            ?: return AssessmentScoreEvaluation(
                scoreLabel = null,
                appliedRuleId = null,
                statusExplanation = "No threshold rule configured; raw measurement saved"
            )

        if (!ruleSet.isActive(rule.metadata)) {
            return AssessmentScoreEvaluation(
                scoreLabel = null,
                appliedRuleId = null,
                statusExplanation = "Scoring threshold (${rule.metadata.id}) is unreviewed & disabled — raw measurement tracked without automatic score"
            )
        }

        val label = if (rule.higherIsBetter) {
            when {
                primaryValue >= rule.strongScoreCutoff -> "Strong"
                primaryValue >= rule.lowScoreCutoff -> "Developing"
                else -> "Needs Focus"
            }
        } else {
            when {
                primaryValue <= rule.strongScoreCutoff -> "Strong"
                primaryValue <= rule.lowScoreCutoff -> "Developing"
                else -> "Needs Focus"
            }
        }

        return AssessmentScoreEvaluation(
            scoreLabel = label,
            appliedRuleId = rule.metadata.id,
            statusExplanation = "Scored '$label' by ${rule.metadata.title} (${rule.metadata.sourceRef})"
        )
    }

    fun compareProtocolHistory(
        protocol: AssessmentProtocol,
        records: List<AssessmentRecord>
    ): AssessmentComparison {
        val matching = records.filter { it.protocolId == protocol.id }
        val completed = matching.filter {
            it.parsedStatus == AssessmentStatus.COMPLETED && it.primaryValue != null
        }
        // Records from repository are sorted newest-first; baseline is oldest completed
        val latest = completed.firstOrNull()
        val baseline = completed.lastOrNull()
        val delta = if (latest != null && baseline != null && latest.id != baseline.id) {
            (latest.primaryValue ?: 0.0) - (baseline.primaryValue ?: 0.0)
        } else if (latest != null && baseline != null && completed.size > 1) {
            (latest.primaryValue ?: 0.0) - (baseline.primaryValue ?: 0.0)
        } else {
            null
        }
        val improved = delta?.let { d ->
            if (abs(d) < 1e-6) null
            else if (protocol.higherIsBetter) d > 0 else d < 0
        }
        val skippedOrIncomplete = matching.count { it.parsedStatus != AssessmentStatus.COMPLETED }

        return AssessmentComparison(
            protocol = protocol,
            baseline = baseline,
            latest = latest,
            allRecords = matching,
            deltaPrimary = delta,
            improved = improved,
            completedCount = completed.size,
            skippedOrIncompleteCount = skippedOrIncomplete
        )
    }
}
