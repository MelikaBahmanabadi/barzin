package com.example.feature.personalization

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalExtendedStrings
import com.example.core.model.ActivityLevel
import com.example.core.model.BiologicalSexForBmr
import com.example.core.model.DietaryPreference
import com.example.core.model.EquipmentType
import com.example.core.model.PlanInfluenceFactor
import com.example.core.model.PrimaryGoal
import com.example.core.model.ProposedPlanDiff
import com.example.core.model.TrainingExperience
import com.example.core.model.UserPersonalizationProfile
import com.example.core.model.Weekday
import com.example.core.model.WeightHistoryPattern
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalAndPersonalizationCard(
    profile: UserPersonalizationProfile,
    influenceFactors: List<PlanInfluenceFactor>,
    selectedLanguage: AppLanguage,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedStrings.current
    var showWhyExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ext.goalsAndPersonalization,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${ext.primaryGoalLabel}: ${ext.goalLabel(profile.parsedGoal, selectedLanguage)} • ${profile.parsedDays.size}d/wk",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            OutlinedButton(
                onClick = onEditClick,
                modifier = Modifier.testTag("edit_goals_plan_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Edit, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(ext.editGoalsAndPlan)
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(8.dp)) {
                Text(
                    text = profile.parsedExperience.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                Text(
                    text = profile.parsedDays.joinToString("·") { it.shortCode },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                Text(
                    text = "${profile.parsedEquipment.size} gear types",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        TextButton(
            onClick = { showWhyExpanded = !showWhyExpanded },
            modifier = Modifier.testTag("toggle_why_plan_button")
        ) {
            Icon(Icons.Filled.Info, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(ext.whyThisPlan)
        }

        if (showWhyExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                influenceFactors.forEach { factor ->
                    Text(
                        text = "• ${factor.summary}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PersonalizationEditorDialog(
    initial: UserPersonalizationProfile,
    selectedLanguage: AppLanguage,
    previewDiff: (UserPersonalizationProfile) -> ProposedPlanDiff,
    onDismiss: () -> Unit,
    onConfirmApply: (UserPersonalizationProfile) -> Unit
) {
    val ext = LocalExtendedStrings.current
    var goal by remember { mutableStateOf(initial.parsedGoal) }
    var experience by remember { mutableStateOf(initial.parsedExperience) }
    var selectedDays by remember { mutableStateOf(initial.parsedDays.toSet()) }
    var selectedEquipment by remember { mutableStateOf(initial.parsedEquipment) }

    var includeCalorieInputs by remember {
        mutableStateOf(initial.ageYears != null || initial.weightKg != null || initial.heightCm != null)
    }
    var ageText by remember { mutableStateOf(initial.ageYears?.toString() ?: "") }
    var sex by remember { mutableStateOf(initial.parsedSex) }
    var heightText by remember { mutableStateOf(initial.heightCm?.toInt()?.toString() ?: "") }
    var weightText by remember { mutableStateOf(initial.weightKg?.toString() ?: "") }
    var targetWeightText by remember { mutableStateOf(initial.targetWeightKg?.toString() ?: "") }
    var activityLevel by remember { mutableStateOf(initial.parsedActivity) }

    var dietPrefs by remember { mutableStateOf(initial.parsedDietaryPreferences) }
    var allergiesText by remember { mutableStateOf(initial.allergies.joinToString(", ")) }
    var limitationsText by remember { mutableStateOf(initial.movementLimitations.joinToString(", ")) }
    var weightHistoryPattern by remember { mutableStateOf(initial.parsedWeightHistoryPattern) }
    var weightHistoryNotes by remember { mutableStateOf(initial.weightHistoryNotes) }

    var pendingDiff by remember { mutableStateOf<Pair<UserPersonalizationProfile, ProposedPlanDiff>?>(null) }

    fun buildDraft(): UserPersonalizationProfile {
        val safeDays = selectedDays.ifEmpty { setOf(Weekday.MON, Weekday.WED, Weekday.FRI) }
            .sortedBy { it.orderIndex }
            .map { it.name }
        val safeEquip = selectedEquipment.ifEmpty { setOf(EquipmentType.BODYWEIGHT) }
            .map { it.name }
        return initial.copy(
            primaryGoal = goal.name,
            trainingExperience = experience.name,
            preferredDays = safeDays,
            availableEquipment = safeEquip,
            ageYears = if (includeCalorieInputs) ageText.toLongOrNull()?.coerceIn(13L, 110L) else initial.ageYears,
            sexForBmr = if (includeCalorieInputs) sex.name else initial.sexForBmr,
            heightCm = if (includeCalorieInputs) heightText.toDoubleOrNull()?.coerceIn(80.0, 250.0) else initial.heightCm,
            weightKg = if (includeCalorieInputs) weightText.toDoubleOrNull()?.coerceIn(25.0, 350.0) else initial.weightKg,
            targetWeightKg = if (includeCalorieInputs) targetWeightText.toDoubleOrNull()?.coerceIn(25.0, 350.0) else initial.targetWeightKg,
            activityLevel = activityLevel.name,
            dietaryPreferences = dietPrefs.map { it.name },
            allergies = allergiesText.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(15),
            movementLimitations = limitationsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(15),
            weightHistoryPattern = weightHistoryPattern.name,
            weightHistoryNotes = weightHistoryNotes.trim().take(300)
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(ext.goalsAndPersonalization)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(ext.primaryGoalLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PrimaryGoal.entries.forEach { item ->
                        FilterChip(
                            selected = goal == item,
                            onClick = { goal = item },
                            label = { Text(ext.goalLabel(item, selectedLanguage)) },
                            modifier = Modifier.testTag("goal_chip_${item.name.lowercase()}")
                        )
                    }
                }

                Text(ext.trainingExperienceLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TrainingExperience.entries.forEach { exp ->
                        FilterChip(
                            selected = experience == exp,
                            onClick = { experience = exp },
                            label = { Text(exp.name) }
                        )
                    }
                }

                Text(ext.weeklyAvailabilityLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Weekday.entries.forEach { day ->
                        FilterChip(
                            selected = day in selectedDays,
                            onClick = {
                                selectedDays = if (day in selectedDays) selectedDays - day else selectedDays + day
                            },
                            label = { Text(day.shortCode) },
                            modifier = Modifier.testTag("day_chip_${day.name.lowercase()}")
                        )
                    }
                }

                Text(ext.availableEquipmentLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EquipmentType.entries.forEach { eq ->
                        FilterChip(
                            selected = eq in selectedEquipment,
                            onClick = {
                                selectedEquipment = if (eq in selectedEquipment) selectedEquipment - eq else selectedEquipment + eq
                            },
                            label = { Text(eq.name.replace('_', ' ')) },
                            modifier = Modifier.testTag("equip_chip_${eq.name.lowercase()}")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ext.bodyInputsForBmrTitle,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = includeCalorieInputs,
                        onCheckedChange = { includeCalorieInputs = it },
                        modifier = Modifier.testTag("toggle_bmr_inputs_switch")
                    )
                }

                if (includeCalorieInputs) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { ageText = it.filter(Char::isDigit).take(3) },
                            label = { Text("Age") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("pers_age_input")
                        )
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { heightText = it.filter(Char::isDigit).take(3) },
                            label = { Text("Height cm") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("pers_height_input")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it },
                            label = { Text("Weight kg") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("pers_weight_input")
                        )
                        OutlinedTextField(
                            value = targetWeightText,
                            onValueChange = { targetWeightText = it },
                            label = { Text("Target kg") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        BiologicalSexForBmr.entries.forEach { bmrSex ->
                            FilterChip(
                                selected = sex == bmrSex,
                                onClick = { sex = bmrSex },
                                label = { Text("BMR: ${bmrSex.name}") }
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ActivityLevel.entries.forEach { act ->
                            FilterChip(
                                selected = activityLevel == act,
                                onClick = { activityLevel = act },
                                label = { Text(act.name.replace('_', ' ')) }
                            )
                        }
                    }
                }

                Text(ext.dietaryAndAllergiesLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DietaryPreference.entries.forEach { pref ->
                        FilterChip(
                            selected = pref in dietPrefs,
                            onClick = {
                                dietPrefs = if (pref in dietPrefs) dietPrefs - pref else dietPrefs + pref
                            },
                            label = { Text(pref.name.replace('_', ' ')) }
                        )
                    }
                }
                OutlinedTextField(
                    value = allergiesText,
                    onValueChange = { allergiesText = it.take(160) },
                    label = { Text("Allergies (comma separated)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = limitationsText,
                    onValueChange = { limitationsText = it.take(160) },
                    label = { Text(ext.movementLimitationsLabel) },
                    placeholder = { Text("e.g. Shoulder pain, Knee discomfort") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("pers_limitations_input")
                )

                Text(ext.weightHistoryPatternTitle, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    WeightHistoryPattern.entries.forEach { pat ->
                        FilterChip(
                            selected = weightHistoryPattern == pat,
                            onClick = { weightHistoryPattern = pat },
                            label = { Text(pat.name.replace('_', ' ')) }
                        )
                    }
                }
                if (weightHistoryPattern == WeightHistoryPattern.YO_YO_CYCLING) {
                    Surface(color = AmberContainer, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = ext.yoyoWarningNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberGold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = weightHistoryNotes,
                    onValueChange = { weightHistoryNotes = it.take(300) },
                    label = { Text("History Context Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val draft = buildDraft()
                    pendingDiff = draft to previewDiff(draft)
                },
                modifier = Modifier.testTag("review_plan_changes_button")
            ) {
                Text(ext.reviewProposedChanges)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    val diffPair = pendingDiff
    if (diffPair != null) {
        AlertDialog(
            onDismissRequest = { pendingDiff = null },
            title = { Text(diffPair.second.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    diffPair.second.items.forEach { item ->
                        Text("• $item", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingDiff = null
                        onConfirmApply(diffPair.first)
                        onDismiss()
                    },
                    modifier = Modifier.testTag("confirm_apply_plan_button")
                ) {
                    Text(ext.confirmAndApplyPlan)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDiff = null }) { Text("Back") }
            }
        )
    }
}
