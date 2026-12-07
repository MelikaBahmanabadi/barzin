package com.example.feature.nutrition

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import com.example.core.domain.CalorieTargetSummary
import com.example.core.domain.DomainRuleSet
import com.example.core.domain.MaintenanceEstimate
import com.example.core.domain.NutrientAggregateResult
import com.example.core.domain.PatternDailyMacroTarget
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalExtendedStrings
import com.example.core.model.CustomFoodRecord
import com.example.core.model.FoodItem
import com.example.core.model.MealLogEntry
import com.example.core.model.MealSlot
import com.example.core.model.RecipeItem
import com.example.core.model.UserNutritionConfig

@Composable
fun NutritionScreen(
    selectedDateKey: String,
    config: UserNutritionConfig,
    maintenance: MaintenanceEstimate,
    targetSummary: CalorieTargetSummary,
    patternTarget: PatternDailyMacroTarget,
    isTodayTrainingDay: Boolean,
    dailyAggregate: NutrientAggregateResult,
    dailyMeals: List<MealLogEntry>,
    customFoods: List<CustomFoodRecord>,
    ruleSet: DomainRuleSet,
    selectedLanguage: AppLanguage,
    onEditBodyInputs: () -> Unit,
    onSaveConfig: (UserNutritionConfig) -> Unit,
    onLogFood: (FoodItem, Double, Double, String, MealSlot) -> Unit,
    onLogRecipe: (RecipeItem, Double, MealSlot) -> Unit,
    onUpdatePortion: (MealLogEntry, Double, MealSlot) -> Unit,
    onDeleteMeal: (String) -> Unit,
    onCreateCustomFood: (String, String, String, Double, Double?, Double?, Double?, Double?, Double?) -> Unit,
    onToggleDevFixtureMode: (Boolean) -> Unit
) {
    val ext = LocalExtendedStrings.current
    var selectedSubTab by remember { mutableIntStateOf(0) }

    if (selectedSubTab != 0) {
        BackHandler { selectedSubTab = 0 }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = { Text(ext.nutritionTabDaily, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("nutrition_tab_daily")
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text(ext.nutritionTabFoodsRecipes, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("nutrition_tab_foods")
            )
            Tab(
                selected = selectedSubTab == 2,
                onClick = { selectedSubTab = 2 },
                text = { Text(ext.nutritionTabTargetsPatterns, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("nutrition_tab_targets")
            )
        }

        when (selectedSubTab) {
            0 -> DailyNutritionTab(
                selectedDateKey = selectedDateKey,
                maintenance = maintenance,
                targetSummary = targetSummary,
                patternTarget = patternTarget,
                dailyAggregate = dailyAggregate,
                dailyMeals = dailyMeals,
                selectedLanguage = selectedLanguage,
                onUpdatePortion = onUpdatePortion,
                onDeleteMeal = onDeleteMeal,
                onJumpToAddFood = { selectedSubTab = 1 }
            )

            1 -> FoodsAndRecipesTab(
                customFoods = customFoods,
                selectedLanguage = selectedLanguage,
                onLogFood = { f, g, srv, lbl, slot ->
                    onLogFood(f, g, srv, lbl, slot)
                    selectedSubTab = 0
                },
                onLogRecipe = { r, srv, slot ->
                    onLogRecipe(r, srv, slot)
                    selectedSubTab = 0
                },
                onCreateCustomFood = onCreateCustomFood
            )

            2 -> TargetsPatternsAndRulesTab(
                config = config,
                maintenance = maintenance,
                targetSummary = targetSummary,
                patternTarget = patternTarget,
                isTodayTrainingDay = isTodayTrainingDay,
                ruleSet = ruleSet,
                selectedLanguage = selectedLanguage,
                onEditBodyInputs = onEditBodyInputs,
                onSaveConfig = onSaveConfig,
                onToggleDevFixtureMode = onToggleDevFixtureMode
            )
        }
    }
}
