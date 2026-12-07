package com.example.feature.assessments

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.domain.AssessmentComparison
import com.example.core.domain.DomainRuleSet
import com.example.core.domain.RuleEngineMode
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalExtendedStrings
import com.example.core.model.AssessmentCategory
import com.example.core.model.AssessmentProtocol
import com.example.core.model.AssessmentStatus
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSync
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.assessmentsSectionItems(
    comparisons: List<AssessmentComparison>,
    selectedCategory: AssessmentCategory?,
    onSelectCategory: (AssessmentCategory?) -> Unit,
    selectedLanguage: AppLanguage,
    ruleSet: DomainRuleSet,
    onOpenRecordDialog: (AssessmentProtocol) -> Unit
) {
    item {
        val ext = LocalExtendedStrings.current
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onSelectCategory(null) },
                label = { Text("All (${comparisons.size})") },
                modifier = Modifier.testTag("assess_filter_all")
            )
            FilterChip(
                selected = selectedCategory == AssessmentCategory.STATIC,
                onClick = { onSelectCategory(AssessmentCategory.STATIC) },
                label = { Text(ext.staticTestsLabel) },
                modifier = Modifier.testTag("assess_filter_static")
            )
            FilterChip(
                selected = selectedCategory == AssessmentCategory.DYNAMIC,
                onClick = { onSelectCategory(AssessmentCategory.DYNAMIC) },
                label = { Text(ext.dynamicTestsLabel) },
                modifier = Modifier.testTag("assess_filter_dynamic")
            )
        }
    }

    val filtered = comparisons.filter {
        selectedCategory == null || it.protocol.category == selectedCategory
    }

    items(filtered, key = { it.protocol.id }) { comparison ->
        AssessmentProtocolCard(
            comparison = comparison,
            selectedLanguage = selectedLanguage,
            ruleSet = ruleSet,
            onRecordClick = { onOpenRecordDialog(comparison.protocol) }
        )
    }
}

@Composable
private fun AssessmentProtocolCard(
    comparison: AssessmentComparison,
    selectedLanguage: AppLanguage,
    ruleSet: DomainRuleSet,
    onRecordClick: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    val p = comparison.protocol
    val scoringRule = ruleSet.assessmentThresholds.firstOrNull { it.protocolId == p.id }
    val ruleActive = scoringRule?.let { ruleSet.isActive(it.metadata) } == true
    val instructions = if (selectedLanguage == AppLanguage.PERSIAN) p.instructionsFa else p.instructionsEn

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    color = if (p.category == AssessmentCategory.STATIC) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (p.category == AssessmentCategory.STATIC) ext.staticTestsLabel else ext.dynamicTestsLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = p.localizedTitle(selectedLanguage.code),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Button(
                onClick = onRecordClick,
                modifier = Modifier.testTag("record_assess_${p.id}"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(ext.recordAssessment)
            }
        }

        Text(
            text = instructions,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "${p.primaryMetricLabel} (${p.primaryUnit}) • Gear: ${p.equipment}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Surface(
            color = if (ruleActive && ruleSet.mode == RuleEngineMode.DEV_FIXTURE_PREVIEW) AmberContainer else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = when {
                    scoringRule == null -> p.scoringCriteriaSummary
                    !ruleActive -> "Scoring rule (${scoringRule.metadata.id}) is UNREVIEWED — results stored unscored until clinical sign-off."
                    else -> "DEV_FIXTURE scoring active (${scoringRule.metadata.id}) — testing only."
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (ruleActive) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(10.dp)
            )
        }

        if (p.stopAndSkipConditions.isNotEmpty()) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = AmberGold)
                Column {
                    Text(ext.stopConditionsLabel, style = MaterialTheme.typography.labelSmall, color = AmberGold, fontWeight = FontWeight.Bold)
                    p.stopAndSkipConditions.forEach { cond ->
                        Text("• $cond", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Baseline vs Latest comparison
        val latest = comparison.latest
        val baseline = comparison.baseline
        if (latest != null || comparison.skippedOrIncompleteCount > 0) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(ext.baselineVsLatest, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    if (latest != null) {
                        val baseTxt = baseline?.primaryValue?.let { "${"%.1f".format(Locale.US, it)} ${p.primaryUnit}" } ?: "--"
                        val latestTxt = latest.primaryValue?.let { "${"%.1f".format(Locale.US, it)} ${p.primaryUnit}" } ?: "--"
                        val deltaTxt = comparison.deltaPrimary?.let { d ->
                            val sign = if (d > 0) "+" else ""
                            " ($sign${"%.1f".format(Locale.US, d)} ${p.primaryUnit})"
                        } ?: ""
                        Text(
                            text = "Baseline: $baseTxt → Latest: $latestTxt$deltaTxt",
                            style = MaterialTheme.typography.bodyMedium,
                            color = when (comparison.improved) {
                                true -> EmeraldSync
                                false -> AmberGold
                                null -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                        latest.computedScoreLabel?.let { lbl ->
                            Surface(color = EmeraldContainer, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = "Score: $lbl (${latest.appliedRuleId ?: ""})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSync,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    if (comparison.skippedOrIncompleteCount > 0) {
                        Text(
                            text = "Skipped / Incomplete / Unscored logs: ${comparison.skippedOrIncompleteCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecordAssessmentDialog(
    protocol: AssessmentProtocol,
    selectedLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (
        status: AssessmentStatus,
        primaryValue: Double?,
        secondaryValue: Double?,
        skipOrStopReason: String,
        notes: String
    ) -> Unit
) {
    val ext = LocalExtendedStrings.current
    var status by remember { mutableStateOf(AssessmentStatus.COMPLETED) }
    var primaryText by remember { mutableStateOf("") }
    var secondaryText by remember { mutableStateOf("") }
    var skipReason by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    fun statusLabel(st: AssessmentStatus): String = when (st) {
        AssessmentStatus.COMPLETED -> ext.statusCompleted
        AssessmentStatus.SKIPPED -> ext.statusSkipped
        AssessmentStatus.INCOMPLETE -> ext.statusIncomplete
        AssessmentStatus.UNSCORED -> ext.statusUnscored
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(protocol.localizedTitle(selectedLanguage.code)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AssessmentStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(statusLabel(st)) },
                            modifier = Modifier.testTag("assess_status_${st.name.lowercase()}")
                        )
                    }
                }

                if (status == AssessmentStatus.COMPLETED) {
                    OutlinedTextField(
                        value = primaryText,
                        onValueChange = { primaryText = it },
                        label = { Text("${protocol.primaryMetricLabel} (${protocol.primaryUnit})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("assess_primary_value_input")
                    )
                    if (protocol.secondaryMetricLabel != null) {
                        OutlinedTextField(
                            value = secondaryText,
                            onValueChange = { secondaryText = it },
                            label = { Text("${protocol.secondaryMetricLabel} (${protocol.secondaryUnit ?: ""})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = skipReason,
                        onValueChange = { skipReason = it.take(200) },
                        label = { Text(ext.skipReasonLabel) },
                        placeholder = { Text("e.g. Joint discomfort, missing dowel") },
                        modifier = Modifier.fillMaxWidth().testTag("assess_skip_reason_input")
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(300) },
                    label = { Text("Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val primary = if (status == AssessmentStatus.COMPLETED) primaryText.toDoubleOrNull() else null
                    val secondary = if (status == AssessmentStatus.COMPLETED) secondaryText.toDoubleOrNull() else null
                    onSave(status, primary, secondary, skipReason, notes)
                },
                enabled = status != AssessmentStatus.COMPLETED || primaryText.toDoubleOrNull() != null,
                modifier = Modifier.testTag("save_assessment_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
