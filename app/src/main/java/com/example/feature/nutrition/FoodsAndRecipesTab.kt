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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.data.FoodAndRecipeCatalog
import com.example.core.domain.NutritionCalculator
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalExtendedStrings
import com.example.core.model.CustomFoodRecord
import com.example.core.model.FoodItem
import com.example.core.model.MealSlot
import com.example.core.model.NutritionDataSource
import com.example.core.model.RecipeItem
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSync
import java.util.Locale

private enum class CatalogFilter {
    ALL, FOODS, RECIPES, IRANIAN
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FoodsAndRecipesTab(
    customFoods: List<CustomFoodRecord>,
    selectedLanguage: AppLanguage,
    onLogFood: (FoodItem, Double, Double, String, MealSlot) -> Unit,
    onLogRecipe: (RecipeItem, Double, MealSlot) -> Unit,
    onCreateCustomFood: (
        nameEn: String,
        nameFa: String,
        category: String,
        servingGrams: Double,
        kcal: Double?,
        protein: Double?,
        carbs: Double?,
        fat: Double?,
        fiber: Double?
    ) -> Unit
) {
    val ext = LocalExtendedStrings.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(CatalogFilter.ALL) }
    var selectedFoodToLog by remember { mutableStateOf<FoodItem?>(null) }
    var selectedRecipeToLog by remember { mutableStateOf<RecipeItem?>(null) }
    var showCustomFoodDialog by remember { mutableStateOf(false) }

    val allFoods = remember(customFoods) {
        FoodAndRecipeCatalog.foods + customFoods.map { it.toFoodItem() }
    }
    val filteredFoods = remember(allFoods, query, filter) {
        if (filter == CatalogFilter.RECIPES) emptyList()
        else allFoods.filter {
            it.matchesQuery(query) &&
                (filter != CatalogFilter.IRANIAN || it.sourceType == NutritionDataSource.DATABASE_IRANIAN_FCT || it.category.contains("Iranian", ignoreCase = true))
        }
    }
    val filteredRecipes = remember(query, filter) {
        if (filter == CatalogFilter.FOODS) emptyList()
        else FoodAndRecipeCatalog.recipes.filter {
            it.matchesQuery(query) &&
                (filter != CatalogFilter.IRANIAN || it.tags.any { t -> t.equals("Iranian", ignoreCase = true) })
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search EN / فارسی / aliases...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("food_recipe_search_input"),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedButton(
                    onClick = { showCustomFoodDialog = true },
                    modifier = Modifier.testTag("open_custom_food_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(ext.addCustomFood)
                }
            }
        }

        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CatalogFilter.entries.forEach { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f.name) },
                        modifier = Modifier.testTag("catalog_filter_${f.name.lowercase()}")
                    )
                }
            }
        }

        if (filteredRecipes.isNotEmpty()) {
            items(filteredRecipes, key = { "rec_${it.id}" }) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    customFoods = allFoods,
                    selectedLanguage = selectedLanguage,
                    onOpenLog = { selectedRecipeToLog = recipe }
                )
            }
        }

        if (filteredFoods.isNotEmpty()) {
            items(filteredFoods, key = { "food_${it.id}" }) { food ->
                FoodCard(
                    food = food,
                    selectedLanguage = selectedLanguage,
                    onOpenLog = { selectedFoodToLog = food }
                )
            }
        }
    }

    val foodTarget = selectedFoodToLog
    if (foodTarget != null) {
        LogFoodDialog(
            food = foodTarget,
            selectedLanguage = selectedLanguage,
            onDismiss = { selectedFoodToLog = null },
            onLog = { grams, servingsCount, measureLabel, slot ->
                onLogFood(foodTarget, grams, servingsCount, measureLabel, slot)
                selectedFoodToLog = null
            }
        )
    }

    val recipeTarget = selectedRecipeToLog
    if (recipeTarget != null) {
        LogRecipeDialog(
            recipe = recipeTarget,
            customFoods = allFoods,
            selectedLanguage = selectedLanguage,
            onDismiss = { selectedRecipeToLog = null },
            onLog = { servingsCount, slot ->
                onLogRecipe(recipeTarget, servingsCount, slot)
                selectedRecipeToLog = null
            }
        )
    }

    if (showCustomFoodDialog) {
        AddCustomFoodDialog(
            onDismiss = { showCustomFoodDialog = false },
            onCreate = { en, fa, cat, srvG, kcal, p, c, f, fib ->
                onCreateCustomFood(en, fa, cat, srvG, kcal, p, c, f, fib)
                showCustomFoodDialog = false
            }
        )
    }
}

@Composable
private fun FoodCard(
    food: FoodItem,
    selectedLanguage: AppLanguage,
    onOpenLog: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    val n = food.nutrientsPer100g
    val badge = when (food.sourceType) {
        NutritionDataSource.USER_ESTIMATE -> ext.userEstimateLabel
        NutritionDataSource.DEV_FIXTURE -> ext.devFixtureLabel
        else -> ext.databaseBackedLabel
    }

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
                Text(
                    text = "${food.nameEn} • ${food.nameFa}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${food.category} • $badge (${food.sourceCitation})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onOpenLog,
                modifier = Modifier.testTag("log_food_${food.id}"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(ext.addToMealButton)
            }
        }
        Text(
            text = "Per 100g: ${n.energyKcal?.toInt() ?: "?"} kcal • P ${n.proteinG ?: "?"}g • C ${n.carbsG ?: "?"}g • F ${n.fatG ?: "?"}g",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary
        )
        if (food.householdMeasures.isNotEmpty()) {
            Text(
                text = "Measures: ${food.householdMeasures.joinToString { it.localizedLabel(selectedLanguage.code) }}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RecipeCard(
    recipe: RecipeItem,
    customFoods: List<FoodItem>,
    selectedLanguage: AppLanguage,
    onOpenLog: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    var expanded by remember { mutableStateOf(false) }
    val (totalAgg, perSrvAgg) = remember(recipe.id, customFoods) {
        NutritionCalculator.calculateRecipeNutrition(recipe, recipe.baseServings.toDouble(), customFoods)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(color = EmeraldContainer, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = "Recipe • ${recipe.baseServings} ${ext.servingsLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldSync,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = "${recipe.nameEn} • ${recipe.nameFa}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = recipe.sourceCitation,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onOpenLog,
                modifier = Modifier.testTag("log_recipe_${recipe.id}"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(ext.addToMealButton)
            }
        }

        val s = perSrvAgg.totals
        val t = totalAgg.totals
        Text(
            text = "${ext.perServingLabel}: ${s.energyKcal?.toInt() ?: "?"} kcal (P ${s.proteinG?.toInt() ?: "?"}g • C ${s.carbsG?.toInt() ?: "?"}g • F ${s.fatG?.toInt() ?: "?"}g)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "${ext.totalRecipeLabel} (${recipe.baseServings} srv): ${t.energyKcal?.toInt() ?: "?"} kcal",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        TextButton(onClick = { expanded = !expanded }) {
            Text(if (expanded) "Hide Ingredients & Steps" else "Ingredients & Prep Steps")
        }

        if (expanded) {
            recipe.ingredients.forEach { ing ->
                val fName = FoodAndRecipeCatalog.findFood(ing.foodId, customFoods)?.localizedName(selectedLanguage.code) ?: ing.foodId
                val note = if (selectedLanguage == AppLanguage.PERSIAN) ing.householdNoteFa else ing.householdNoteEn
                Text("• $fName: ${ing.grams.toInt()}g ($note)", style = MaterialTheme.typography.bodySmall)
            }
            val steps = if (selectedLanguage == AppLanguage.PERSIAN) recipe.prepStepsFa else recipe.prepStepsEn
            steps.forEachIndexed { i, step ->
                Text("${i + 1}. $step", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LogFoodDialog(
    food: FoodItem,
    selectedLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onLog: (Double, Double, String, MealSlot) -> Unit
) {
    var selectedMeasure by remember { mutableStateOf(food.householdMeasures.firstOrNull()) }
    var servingsText by remember { mutableStateOf("1.0") }
    var customGramsText by remember { mutableStateOf((selectedMeasure?.grams ?: 100.0).toInt().toString()) }
    var useCustomGrams by remember { mutableStateOf(food.householdMeasures.isEmpty()) }
    var mealSlot by remember { mutableStateOf(MealSlot.LUNCH) }

    val servings = servingsText.toDoubleOrNull()?.coerceIn(0.1, 20.0) ?: 1.0
    val grams = if (useCustomGrams) {
        (customGramsText.toDoubleOrNull() ?: 100.0).coerceIn(1.0, 5000.0)
    } else {
        (selectedMeasure?.grams ?: 100.0) * servings
    }
    val preview = NutritionCalculator.calculateFoodNutrition(food, grams)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(food.localizedName(selectedLanguage.code)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (food.householdMeasures.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        food.householdMeasures.forEach { m ->
                            FilterChip(
                                selected = !useCustomGrams && selectedMeasure?.id == m.id,
                                onClick = {
                                    selectedMeasure = m
                                    useCustomGrams = false
                                },
                                label = { Text(m.localizedLabel(selectedLanguage.code)) }
                            )
                        }
                        FilterChip(
                            selected = useCustomGrams,
                            onClick = { useCustomGrams = true },
                            label = { Text("Grams (g)") }
                        )
                    }
                }
                if (useCustomGrams) {
                    OutlinedTextField(
                        value = customGramsText,
                        onValueChange = { customGramsText = it },
                        label = { Text("Grams (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    OutlinedTextField(
                        value = servingsText,
                        onValueChange = { servingsText = it },
                        label = { Text("Count / Servings") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MealSlot.entries.forEach { slot ->
                        FilterChip(
                            selected = mealSlot == slot,
                            onClick = { mealSlot = slot },
                            label = { Text(slot.name) }
                        )
                    }
                }

                Text(
                    text = "Total (${grams.toInt()}g): ${preview.energyKcal?.toInt() ?: "?"} kcal • P ${preview.proteinG?.toInt() ?: "?"}g • C ${preview.carbsG?.toInt() ?: "?"}g • F ${preview.fatG?.toInt() ?: "?"}g",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val label = if (useCustomGrams) "${grams.toInt()}g" else "${"%.1f".format(Locale.US, servings)} × ${selectedMeasure?.localizedLabel(selectedLanguage.code) ?: "g"}"
                    onLog(grams, if (useCustomGrams) 1.0 else servings, label, mealSlot)
                },
                modifier = Modifier.testTag("confirm_log_food_button")
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LogRecipeDialog(
    recipe: RecipeItem,
    customFoods: List<FoodItem>,
    selectedLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onLog: (Double, MealSlot) -> Unit
) {
    val ext = LocalExtendedStrings.current
    var desiredServings by remember { mutableDoubleStateOf(1.0) }
    var mealSlot by remember { mutableStateOf(MealSlot.DINNER) }
    val (scaledAgg, perSrvAgg) = remember(desiredServings, customFoods) {
        NutritionCalculator.calculateRecipeNutrition(recipe, desiredServings, customFoods)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(recipe.localizedName(selectedLanguage.code)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${ext.servingsLabel}: ${"%.1f".format(Locale.US, desiredServings)} (base ${recipe.baseServings})")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { desiredServings = (desiredServings - 0.5).coerceAtLeast(0.5) }) { Text("-0.5") }
                    OutlinedButton(onClick = { desiredServings = (desiredServings + 0.5).coerceAtMost(12.0) }) { Text("+0.5") }
                    OutlinedButton(onClick = { desiredServings = recipe.baseServings.toDouble() }) { Text("Full (${recipe.baseServings})") }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MealSlot.entries.forEach { slot ->
                        FilterChip(selected = mealSlot == slot, onClick = { mealSlot = slot }, label = { Text(slot.name) })
                    }
                }
                Text(
                    text = "Scaled Portion: ${scaledAgg.totals.energyKcal?.toInt() ?: "?"} kcal • P ${scaledAgg.totals.proteinG?.toInt() ?: "?"}g • C ${scaledAgg.totals.carbsG?.toInt() ?: "?"}g • F ${scaledAgg.totals.fatG?.toInt() ?: "?"}g",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${ext.perServingLabel}: ${perSrvAgg.totals.energyKcal?.toInt() ?: "?"} kcal",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onLog(desiredServings, mealSlot) },
                modifier = Modifier.testTag("confirm_log_recipe_button")
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddCustomFoodDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Double, Double?, Double?, Double?, Double?, Double?) -> Unit
) {
    var nameEn by remember { mutableStateOf("") }
    var nameFa by remember { mutableStateOf("") }
    var servingG by remember { mutableStateOf("100") }
    var kcal by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var fiber by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Custom Food (User Estimate)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(color = AmberContainer, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = "Saved as USER_ESTIMATE (distinct from database-backed foods). Leave blank fields unknown.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberGold,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                OutlinedTextField(value = nameEn, onValueChange = { nameEn = it.take(100) }, label = { Text("Name (EN)") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("custom_food_en_input"))
                OutlinedTextField(value = nameFa, onValueChange = { nameFa = it.take(100) }, label = { Text("Name (فارسی)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = servingG, onValueChange = { servingG = it }, label = { Text("Default Serving (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = kcal, onValueChange = { kcal = it }, label = { Text("kcal/100g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = protein, onValueChange = { protein = it }, label = { Text("Protein g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = carbs, onValueChange = { carbs = it }, label = { Text("Carbs g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fat, onValueChange = { fat = it }, label = { Text("Fat g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = fiber, onValueChange = { fiber = it }, label = { Text("Fiber g (optional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(
                        nameEn.trim(),
                        nameFa.trim(),
                        "Custom",
                        servingG.toDoubleOrNull() ?: 100.0,
                        kcal.toDoubleOrNull(),
                        protein.toDoubleOrNull(),
                        carbs.toDoubleOrNull(),
                        fat.toDoubleOrNull(),
                        fiber.toDoubleOrNull()
                    )
                },
                enabled = nameEn.isNotBlank(),
                modifier = Modifier.testTag("save_custom_food_button")
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
