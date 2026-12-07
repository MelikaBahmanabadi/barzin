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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.unit.dp
import com.example.core.domain.CalorieTargetSummary
import com.example.core.domain.MaintenanceEstimate
import com.example.core.domain.NutrientAggregateResult
import com.example.core.domain.NutritionCalculator
import com.example.core.domain.PatternDailyMacroTarget
import com.example.core.domain.TargetValidationStatus
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalExtendedStrings
import com.example.core.model.MealLogEntry
import com.example.core.model.MealSlot
import com.example.core.model.NutritionDataSource
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSync
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyNutritionTab(
    selectedDateKey: String,
    maintenance: MaintenanceEstimate,
    targetSummary: CalorieTargetSummary,
    patternTarget: PatternDailyMacroTarget,
    dailyAggregate: NutrientAggregateResult,
    dailyMeals: List<MealLogEntry>,
    selectedLanguage: AppLanguage,
    onUpdatePortion: (MealLogEntry, Double, MealSlot) -> Unit,
    onDeleteMeal: (String) -> Unit,
    onJumpToAddFood: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    var showMicros by remember { mutableStateOf(false) }
    var editingMeal by remember { mutableStateOf<MealLogEntry?>(null) }

    val totals = dailyAggregate.totals
    val macroShare = remember(totals) { NutritionCalculator.macroEnergyBreakdown(totals) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(ext.calorieTargetTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "$selectedDateKey • ${patternTarget.dayTypeLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onJumpToAddFood,
                        modifier = Modifier.testTag("daily_add_food_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(ext.addToMealButton)
                    }
                }

                val targetKcal = targetSummary.targetKcal
                val loggedKcal = totals.energyKcal
                Text(
                    text = "${loggedKcal?.toInt() ?: 0} / ${targetKcal?.toInt()?.toString() ?: "--"} kcal",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                if (targetKcal != null && targetKcal > 0.0) {
                    val progress = ((loggedKcal ?: 0.0) / targetKcal).toFloat().coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                }

                Text(
                    text = "Maintenance: ${maintenance.effectiveMaintenanceKcal?.toInt() ?: "--"} kcal (${maintenance.methodLabel})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                targetSummary.deltaFromMaintenanceKcal?.let { delta ->
                    val sign = if (delta > 0) "+" else ""
                    val pct = targetSummary.deltaPercent?.let { " (${sign}${"%.1f".format(Locale.US, it)}%)" } ?: ""
                    Text(
                        text = "Target Delta: $sign${delta.toInt()} kcal$pct",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Surface(
                    color = when (targetSummary.validationStatus) {
                        TargetValidationStatus.WITHIN_REVIEWED_LIMIT -> EmeraldContainer
                        else -> AmberContainer
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = targetSummary.validationNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = when (targetSummary.validationStatus) {
                            TargetValidationStatus.WITHIN_REVIEWED_LIMIT -> EmeraldSync
                            else -> AmberGold
                        },
                        modifier = Modifier.padding(10.dp)
                    )
                }

                // Macro breakdown in grams + % energy contribution
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MacroTile(
                        label = "Protein",
                        grams = macroShare.proteinG,
                        pct = macroShare.proteinPct,
                        targetG = patternTarget.proteinG,
                        modifier = Modifier.weight(1f)
                    )
                    MacroTile(
                        label = "Carbs",
                        grams = macroShare.carbsG,
                        pct = macroShare.carbsPct,
                        targetG = patternTarget.carbsG,
                        modifier = Modifier.weight(1f)
                    )
                    MacroTile(
                        label = "Fat",
                        grams = macroShare.fatG,
                        pct = macroShare.fatPct,
                        targetG = patternTarget.fatG,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = "Fiber: ${totals.fiberG?.let { "${"%.1f".format(Locale.US, it)} g" } ?: ext.unknownNutrientText} • ${patternTarget.constraintSummary}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Micronutrients Card (Vitamins, Major Minerals, Trace Minerals) with Unknown preservation
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${ext.vitaminsLabel} • ${ext.majorMineralsLabel} • ${ext.traceMineralsLabel}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = { showMicros = !showMicros },
                        modifier = Modifier.testTag("toggle_micronutrients_button")
                    ) {
                        Icon(
                            if (showMicros) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Toggle micronutrients"
                        )
                    }
                }
                if (showMicros) {
                    Text(ext.vitaminsLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    MicroRow("Vitamin C", totals.vitaminCMg, "mg", dailyAggregate, "vitaminCMg", ext.unknownNutrientText)
                    MicroRow("Vitamin D", totals.vitaminDUg, "µg", dailyAggregate, "vitaminDUg", ext.unknownNutrientText)
                    MicroRow("Vitamin B12", totals.vitaminB12Ug, "µg", dailyAggregate, "vitaminB12Ug", ext.unknownNutrientText)
                    MicroRow("Folate", totals.folateUg, "µg", dailyAggregate, "folateUg", ext.unknownNutrientText)
                    MicroRow("Vitamin A", totals.vitaminAUg, "µg", dailyAggregate, "vitaminAUg", ext.unknownNutrientText)

                    Spacer(Modifier.height(4.dp))
                    Text(ext.majorMineralsLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    MicroRow("Calcium", totals.calciumMg, "mg", dailyAggregate, "calciumMg", ext.unknownNutrientText)
                    MicroRow("Potassium", totals.potassiumMg, "mg", dailyAggregate, "potassiumMg", ext.unknownNutrientText)
                    MicroRow("Magnesium", totals.magnesiumMg, "mg", dailyAggregate, "magnesiumMg", ext.unknownNutrientText)
                    MicroRow("Sodium", totals.sodiumMg, "mg", dailyAggregate, "sodiumMg", ext.unknownNutrientText)

                    Spacer(Modifier.height(4.dp))
                    Text(ext.traceMineralsLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    MicroRow("Iron", totals.ironMg, "mg", dailyAggregate, "ironMg", ext.unknownNutrientText)
                    MicroRow("Zinc", totals.zincMg, "mg", dailyAggregate, "zincMg", ext.unknownNutrientText)
                    MicroRow("Selenium", totals.seleniumUg, "µg", dailyAggregate, "seleniumUg", ext.unknownNutrientText)
                }
            }
        }

        if (dailyMeals.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No meals logged for $selectedDateKey yet. Add a food or Iranian/international recipe.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(dailyMeals, key = { it.id }) { meal ->
                val title = if (selectedLanguage == AppLanguage.PERSIAN && meal.itemNameFa.isNotBlank()) {
                    "${meal.itemNameFa} (${meal.itemNameEn})"
                } else meal.itemNameEn
                val sourceBadge = when (meal.parsedSource) {
                    NutritionDataSource.USER_ESTIMATE -> ext.userEstimateLabel
                    NutritionDataSource.DEV_FIXTURE -> ext.devFixtureLabel
                    else -> ext.databaseBackedLabel
                }
                val n = meal.parsedNutrients

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = meal.mealSlot,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Surface(
                                    color = if (meal.parsedSource == NutritionDataSource.USER_ESTIMATE) AmberContainer else EmeraldContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = sourceBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (meal.parsedSource == NutritionDataSource.USER_ESTIMATE) AmberGold else EmeraldSync,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${meal.measureLabel} (${meal.quantityGrams.toInt()}g) • ${meal.sourceCitation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row {
                            IconButton(
                                onClick = { editingMeal = meal },
                                modifier = Modifier.testTag("edit_meal_${meal.id}")
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit portion")
                            }
                            IconButton(
                                onClick = { onDeleteMeal(meal.id) },
                                modifier = Modifier.testTag("delete_meal_${meal.id}")
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete meal", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }

                    Text(
                        text = "${n.energyKcal?.toInt() ?: "?"} kcal • P: ${n.proteinG?.toInt() ?: "?"}g • C: ${n.carbsG?.toInt() ?: "?"}g • F: ${n.fatG?.toInt() ?: "?"}g" +
                            if (meal.unknownFieldCount > 0) " • ${meal.unknownFieldCount} ${ext.unknownNutrientText} fields" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }

    val mealToEdit = editingMeal
    if (mealToEdit != null) {
        var servingsText by remember(mealToEdit.id) { mutableStateOf(mealToEdit.servingsCount.toString()) }
        var slot by remember(mealToEdit.id) { mutableStateOf(mealToEdit.parsedMealSlot) }

        AlertDialog(
            onDismissRequest = { editingMeal = null },
            title = { Text("Adjust Portion") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(mealToEdit.itemNameEn, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = servingsText,
                        onValueChange = { servingsText = it },
                        label = { Text(ext.servingsLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_portion_servings_input")
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MealSlot.entries.forEach { mSlot ->
                            FilterChip(
                                selected = slot == mSlot,
                                onClick = { slot = mSlot },
                                label = { Text(mSlot.name) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val srv = servingsText.toDoubleOrNull()?.coerceIn(0.1, 50.0) ?: mealToEdit.servingsCount
                        onUpdatePortion(mealToEdit, srv, slot)
                        editingMeal = null
                    },
                    modifier = Modifier.testTag("confirm_edit_portion_button")
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingMeal = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun MacroTile(
    label: String,
    grams: Double?,
    pct: Double?,
    targetG: Double?,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = "${grams?.toInt() ?: 0}g" + (targetG?.let { " / ${it.toInt()}g" } ?: ""),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = pct?.let { "${it.toInt()}% kcal" } ?: "--% kcal",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun MicroRow(
    name: String,
    value: Double?,
    unit: String,
    aggregate: NutrientAggregateResult,
    key: String,
    unknownLabel: String
) {
    val valText = when {
        value == null -> unknownLabel
        aggregate.hasPartialUnknown(key) -> "${"%.1f".format(Locale.US, value)} $unit (+$unknownLabel in ${aggregate.unknownContributorCountByField[key]})"
        else -> "${"%.1f".format(Locale.US, value)} $unit"
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = valText,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = if (value == null) AmberGold else MaterialTheme.colorScheme.onSurface
        )
    }
}
