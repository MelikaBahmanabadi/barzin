package com.example.feature.nutrition

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import com.example.core.domain.CalorieTargetSummary
import com.example.core.domain.DomainRuleSet
import com.example.core.domain.MaintenanceEstimate
import com.example.core.domain.NutritionCalculator
import com.example.core.domain.PatternDailyMacroTarget
import com.example.core.domain.RuleEngineMode
import com.example.core.domain.RuleReviewStatus
import com.example.core.domain.TargetValidationStatus
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalExtendedStrings
import com.example.core.model.CalorieAdjustmentMode
import com.example.core.model.SelectableEatingPattern
import com.example.core.model.UserNutritionConfig
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSync

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TargetsPatternsAndRulesTab(
    config: UserNutritionConfig,
    maintenance: MaintenanceEstimate,
    targetSummary: CalorieTargetSummary,
    patternTarget: PatternDailyMacroTarget,
    isTodayTrainingDay: Boolean,
    ruleSet: DomainRuleSet,
    selectedLanguage: AppLanguage,
    onEditBodyInputs: () -> Unit,
    onSaveConfig: (UserNutritionConfig) -> Unit,
    onToggleDevFixtureMode: (Boolean) -> Unit
) {
    val ext = LocalExtendedStrings.current

    var adjustmentMode by remember(config.adjustmentMode) { mutableStateOf(config.parsedAdjustmentMode) }
    var adjustmentValueText by remember(config.adjustmentValue) {
        mutableStateOf(if (config.adjustmentValue == 0.0) "" else config.adjustmentValue.toInt().toString())
    }
    var manualMaintText by remember(config.manualMaintenanceKcalOverride) {
        mutableStateOf(config.manualMaintenanceKcalOverride?.toInt()?.toString() ?: "")
    }
    var pattern by remember(config.eatingPattern) { mutableStateOf(config.parsedEatingPattern) }
    var ifStartText by remember(config.fastingWindowStartHour) { mutableStateOf(config.fastingWindowStartHour.toString()) }
    var ifEndText by remember(config.fastingWindowEndHour) { mutableStateOf(config.fastingWindowEndHour.toString()) }
    var ketoCapText by remember(config.ketoMaxCarbsG) { mutableStateOf(config.ketoMaxCarbsG.toString()) }
    var atkinsCapText by remember(config.atkinsPhaseNetCarbCapG) { mutableStateOf(config.atkinsPhaseNetCarbCapG.toString()) }
    var carbHighText by remember(config.carbCycleHighCarbsG) { mutableStateOf(config.carbCycleHighCarbsG.toString()) }
    var carbLowText by remember(config.carbCycleLowCarbsG) { mutableStateOf(config.carbCycleLowCarbsG.toString()) }
    var alignCarbCycle by remember(config.alignCarbCycleWithTrainingDays) {
        mutableStateOf(config.alignCarbCycleWithTrainingDays)
    }

    fun buildConfigDraft(): UserNutritionConfig = config.copy(
        adjustmentMode = adjustmentMode.name,
        adjustmentValue = if (adjustmentMode == CalorieAdjustmentMode.MAINTENANCE) 0.0 else (adjustmentValueText.toDoubleOrNull() ?: 0.0),
        manualMaintenanceKcalOverride = manualMaintText.toDoubleOrNull()?.takeIf { it >= 500.0 },
        eatingPattern = pattern.name,
        fastingWindowStartHour = ifStartText.toLongOrNull()?.coerceIn(0L, 23L) ?: 12L,
        fastingWindowEndHour = ifEndText.toLongOrNull()?.coerceIn(0L, 23L) ?: 20L,
        ketoMaxCarbsG = ketoCapText.toLongOrNull()?.coerceIn(5L, 150L) ?: 35L,
        atkinsPhaseNetCarbCapG = atkinsCapText.toLongOrNull()?.coerceIn(5L, 200L) ?: 25L,
        carbCycleHighCarbsG = carbHighText.toLongOrNull()?.coerceIn(30L, 800L) ?: 260L,
        carbCycleLowCarbsG = carbLowText.toLongOrNull()?.coerceIn(10L, 500L) ?: 100L,
        alignCarbCycleWithTrainingDays = alignCarbCycle
    )

    val livePreviewSummary = remember(
        adjustmentMode,
        adjustmentValueText,
        manualMaintText,
        maintenance.effectiveMaintenanceKcal,
        ruleSet
    ) {
        val draftMaint = manualMaintText.toDoubleOrNull()?.takeIf { it >= 500.0 } ?: maintenance.tdeeMaintenanceKcal
        NutritionCalculator.computeCalorieTarget(draftMaint, buildConfigDraft(), ruleSet)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("targets_lazy_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Maintenance Estimation & Inputs Transparency
        item {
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
                    Text(ext.maintenanceEstimateTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedButton(
                        onClick = onEditBodyInputs,
                        modifier = Modifier.testTag("targets_edit_body_inputs_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Body Inputs")
                    }
                }

                Text(
                    text = "Method: ${maintenance.methodLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = maintenance.inputsSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (maintenance.missingInputs.isNotEmpty() && manualMaintText.isBlank()) {
                    Surface(color = AmberContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Needed for BMR calculation: ${maintenance.missingInputs.joinToString()} (or enter manual maintenance kcal below).",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberGold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                Text(
                    text = "Estimated BMR: ${maintenance.bmrKcal?.toInt() ?: "--"} kcal • Maintenance: ${maintenance.effectiveMaintenanceKcal?.toInt() ?: "--"} kcal",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = manualMaintText,
                    onValueChange = { manualMaintText = it.filter(Char::isDigit).take(5) },
                    label = { Text("Manual Maintenance Override (kcal/day, optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("manual_maintenance_input")
                )
            }
        }

        // 2. Calorie Deficit / Surplus Configuration (validated, never auto-escalated)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(ext.calorieTargetTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CalorieAdjustmentMode.entries.forEach { mode ->
                        FilterChip(
                            selected = adjustmentMode == mode,
                            onClick = { adjustmentMode = mode },
                            label = { Text(mode.name.replace('_', ' ')) },
                            modifier = Modifier.testTag("cal_mode_${mode.name.lowercase()}")
                        )
                    }
                }

                if (adjustmentMode != CalorieAdjustmentMode.MAINTENANCE) {
                    val unitHint = if (adjustmentMode.name.endsWith("PERCENT")) "%" else "kcal"
                    OutlinedTextField(
                        value = adjustmentValueText,
                        onValueChange = { adjustmentValueText = it.filter(Char::isDigit).take(4) },
                        label = { Text("Adjustment ($unitHint — e.g. 300, 500, or 15%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("calorie_adjustment_value_input")
                    )
                }

                Text(
                    text = "Preview Target: ${livePreviewSummary.targetKcal?.toInt() ?: "--"} kcal (Delta: ${livePreviewSummary.deltaFromMaintenanceKcal?.toInt() ?: 0} kcal)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Surface(
                    color = if (livePreviewSummary.validationStatus == TargetValidationStatus.WITHIN_REVIEWED_LIMIT) EmeraldContainer else AmberContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = livePreviewSummary.validationNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (livePreviewSummary.validationStatus == TargetValidationStatus.WITHIN_REVIEWED_LIMIT) EmeraldSync else AmberGold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        // 3. Selectable Eating Patterns (Yo-Yo strictly excluded)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(ext.eatingPatternsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SelectableEatingPattern.entries.forEach { pat ->
                        FilterChip(
                            selected = pattern == pat,
                            onClick = { pattern = pat },
                            label = { Text(ext.patternLabel(pat, selectedLanguage)) },
                            modifier = Modifier.testTag("eating_pattern_${pat.name.lowercase()}")
                        )
                    }
                }

                when (pattern) {
                    SelectableEatingPattern.INTERMITTENT_FASTING -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = ifStartText,
                                onValueChange = { ifStartText = it.filter(Char::isDigit).take(2) },
                                label = { Text("Window Start (0-23h)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = ifEndText,
                                onValueChange = { ifEndText = it.filter(Char::isDigit).take(2) },
                                label = { Text("Window End (0-23h)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    SelectableEatingPattern.KETOGENIC -> {
                        OutlinedTextField(
                            value = ketoCapText,
                            onValueChange = { ketoCapText = it.filter(Char::isDigit).take(3) },
                            label = { Text("Daily Carb Ceiling (g)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    SelectableEatingPattern.ATKINS_STYLE -> {
                        OutlinedTextField(
                            value = atkinsCapText,
                            onValueChange = { atkinsCapText = it.filter(Char::isDigit).take(3) },
                            label = { Text("Net Carb Phase Cap (g)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    SelectableEatingPattern.CARB_CYCLING -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = carbHighText,
                                onValueChange = { carbHighText = it.filter(Char::isDigit).take(3) },
                                label = { Text("Training Day Carbs (g)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = carbLowText,
                                onValueChange = { carbLowText = it.filter(Char::isDigit).take(3) },
                                label = { Text("Rest Day Carbs (g)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Align with Weekly Plan (${if (isTodayTrainingDay) "Today: Training" else "Today: Rest"})", modifier = Modifier.weight(1f))
                            Switch(checked = alignCarbCycle, onCheckedChange = { alignCarbCycle = it })
                        }
                    }
                    else -> Unit
                }

                patternTarget.eligibilityNote?.let { note ->
                    Surface(color = AmberContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(note, style = MaterialTheme.typography.bodySmall, color = AmberGold, modifier = Modifier.padding(10.dp))
                    }
                }

                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = ext.yoyoNotSelectableHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Button(
                    onClick = { onSaveConfig(buildConfigDraft()) },
                    modifier = Modifier.fillMaxWidth().testTag("save_nutrition_config_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Nutrition Targets & Pattern")
                }
            }
        }

        // 4. Domain Rules & Clinical Review Governance
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(ext.domainRulesGovernanceTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ext.devFixturePreviewSwitch,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = ruleSet.mode == RuleEngineMode.DEV_FIXTURE_PREVIEW,
                        onCheckedChange = onToggleDevFixtureMode,
                        modifier = Modifier.testTag("dev_fixture_rules_switch")
                    )
                }

                ruleSet.allRuleMetadata().forEach { meta ->
                    val statusColor = when (meta.status) {
                        RuleReviewStatus.REVIEWED -> EmeraldSync
                        RuleReviewStatus.DEV_FIXTURE -> AmberGold
                        RuleReviewStatus.UNREVIEWED_DRAFT -> MaterialTheme.colorScheme.error
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(meta.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(meta.status.name, style = MaterialTheme.typography.labelSmall, color = statusColor)
                            }
                            Text("${meta.id} • ${meta.sourceRef}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Pending input: ${meta.requiredDatasetOrDecision}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
