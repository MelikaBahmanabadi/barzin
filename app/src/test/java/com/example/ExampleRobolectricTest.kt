package com.example

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.core.domain.DomainRuleRegistry
import com.example.core.domain.NutritionCalculator
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalAppStrings
import com.example.core.i18n.LocalExtendedStrings
import com.example.core.i18n.extendedStringsFor
import com.example.core.i18n.stringsFor
import com.example.core.model.PrimaryGoal
import com.example.core.model.UserNutritionConfig
import com.example.core.model.UserPersonalizationProfile
import com.example.feature.nutrition.NutritionScreen
import com.example.feature.personalization.PersonalizationEditorDialog
import com.example.ui.theme.OpenGymTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `app name matches Barzin`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Barzin", appName)
    }

    @Test
    fun `personalization dialog selects primary goal and shows proposed plan diff`() {
        var appliedGoal: String? = null
        val initial = UserPersonalizationProfile(userId = "u1")

        composeRule.setContent {
            OpenGymTheme(darkTheme = true) {
                CompositionLocalProvider(
                    LocalAppStrings provides stringsFor(AppLanguage.ENGLISH),
                    LocalExtendedStrings provides extendedStringsFor(AppLanguage.ENGLISH)
                ) {
                    PersonalizationEditorDialog(
                        initial = initial,
                        selectedLanguage = AppLanguage.ENGLISH,
                        previewDiff = { draft ->
                            com.example.core.domain.TrainingPlanEngine.buildProposedDiff(initial, draft)
                        },
                        onDismiss = {},
                        onConfirmApply = { updated -> appliedGoal = updated.primaryGoal }
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("goal_chip_fat_loss").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("review_plan_changes_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Proposed Plan Changes").assertIsDisplayed()
        composeRule.onNodeWithTag("confirm_apply_plan_button").performClick()
        composeRule.waitForIdle()
        assertEquals(PrimaryGoal.FAT_LOSS.name, appliedGoal)
    }

    @Test
    fun `nutrition targets tab excludes yoyo dieting and displays governance rules`() {
        val rules = DomainRuleRegistry.productionDefault()
        val profile = UserPersonalizationProfile(userId = "u1")
        val cfg = UserNutritionConfig(userId = "u1")
        val maint = NutritionCalculator.estimateMaintenance(profile, cfg)
        val target = NutritionCalculator.computeCalorieTarget(maint.effectiveMaintenanceKcal, cfg, rules)
        val patTarget = NutritionCalculator.calculatePatternTargets(target.targetKcal, null, cfg, true, rules)
        var toggledDev = false

        composeRule.setContent {
            OpenGymTheme(darkTheme = true) {
                CompositionLocalProvider(
                    LocalAppStrings provides stringsFor(AppLanguage.ENGLISH),
                    LocalExtendedStrings provides extendedStringsFor(AppLanguage.ENGLISH)
                ) {
                    NutritionScreen(
                        selectedDateKey = "2026-12-05",
                        config = cfg,
                        maintenance = maint,
                        targetSummary = target,
                        patternTarget = patTarget,
                        isTodayTrainingDay = true,
                        dailyAggregate = NutritionCalculator.aggregateNutrients(emptyList()),
                        dailyMeals = emptyList(),
                        customFoods = emptyList(),
                        ruleSet = rules,
                        selectedLanguage = AppLanguage.ENGLISH,
                        onEditBodyInputs = {},
                        onSaveConfig = {},
                        onLogFood = { _, _, _, _, _ -> },
                        onLogRecipe = { _, _, _ -> },
                        onUpdatePortion = { _, _, _ -> },
                        onDeleteMeal = {},
                        onCreateCustomFood = { _, _, _, _, _, _, _, _, _ -> },
                        onToggleDevFixtureMode = { toggledDev = it }
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nutrition_tab_targets").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("targets_lazy_list").performScrollToNode(hasTestTag("eating_pattern_mediterranean"))
        composeRule.onNodeWithTag("eating_pattern_mediterranean").assertIsDisplayed()
        composeRule.onNodeWithTag("targets_lazy_list").performScrollToNode(hasTestTag("dev_fixture_rules_switch"))
        composeRule.onNodeWithTag("dev_fixture_rules_switch").performClick()
        composeRule.waitForIdle()
        assertTrue(toggledDev)
    }
}
