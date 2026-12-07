package com.example.feature.workouts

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalExtendedStrings
import com.example.core.model.ExerciseCatalogItem
import com.example.core.model.OpenGymExerciseCatalog
import com.example.core.model.PlannedExerciseSlot
import com.example.core.model.PlannedSessionStatus
import com.example.core.model.UserPersonalizationProfile
import com.example.core.model.Weekday
import com.example.core.model.WeeklyPlanDay
import com.example.core.model.WeeklyTrainingPlan
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSync

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WeeklyPlanTabContent(
    plan: WeeklyTrainingPlan?,
    personalization: UserPersonalizationProfile,
    selectedLanguage: AppLanguage,
    onEditPersonalization: () -> Unit,
    onRegeneratePlan: () -> Unit,
    onToggleDayComplete: (Weekday) -> Unit,
    onStartDayWorkout: (WeeklyPlanDay) -> Unit,
    onSwapExercise: (Weekday, Int, ExerciseCatalogItem, String) -> Unit
) {
    val ext = LocalExtendedStrings.current
    var swapTarget by remember { mutableStateOf<Triple<Weekday, Int, PlannedExerciseSlot>?>(null) }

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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = plan?.title ?: "${ext.goalLabel(personalization.parsedGoal, selectedLanguage)} • ${personalization.parsedDays.size}d/wk",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${personalization.parsedExperience.name} • ${personalization.parsedDays.joinToString("·") { it.shortCode }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = onEditPersonalization,
                            modifier = Modifier.testTag("weekly_plan_edit_goals_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = ext.editGoalsAndPlan)
                        }
                        Button(
                            onClick = onRegeneratePlan,
                            modifier = Modifier.testTag("regenerate_weekly_plan_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(ext.regeneratePlan)
                        }
                    }
                }

                if (plan != null && plan.explanations.isNotEmpty()) {
                    Surface(
                        color = AmberContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = ext.whyThisPlan,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = AmberGold
                            )
                            plan.explanations.forEach { msg ->
                                Text("• $msg", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
        }

        if (plan == null) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Generate your personalized 7-day plan based on your goals, schedule, and equipment.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onRegeneratePlan,
                        modifier = Modifier.testTag("generate_initial_plan_button")
                    ) {
                        Text(ext.regeneratePlan)
                    }
                }
            }
        } else {
            items(plan.parsedDays, key = { it.weekday }) { day ->
                val isCompleted = day.parsedStatus == PlannedSessionStatus.COMPLETED
                val isTraining = day.sessionType == "TRAINING"
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
                        .border(
                            width = 1.dp,
                            color = if (isCompleted) EmeraldSync else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = if (isTraining) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = day.parsedDay.shortCode,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = day.focusTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (day.estimatedMinutes > 0) {
                                Text(
                                    text = "${day.estimatedMinutes} min",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (isTraining || day.parsedExercises.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onToggleDayComplete(day.parsedDay) },
                                    modifier = Modifier.testTag("complete_plan_day_${day.weekday.lowercase()}"),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = ext.markDayCompleted,
                                        tint = if (isCompleted) EmeraldSync else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isCompleted) ext.dayCompletedLabel else ext.markDayCompleted)
                                }
                                Button(
                                    onClick = { onStartDayWorkout(day) },
                                    modifier = Modifier.testTag("start_plan_day_${day.weekday.lowercase()}"),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = ext.startPlanDayWorkout)
                                }
                            }
                        }
                    }

                    day.parsedExercises.forEachIndexed { idx, slot ->
                        val title = if (selectedLanguage == AppLanguage.PERSIAN && slot.persianName.isNotBlank()) {
                            "${slot.persianName} (${slot.name})"
                        } else slot.name
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        val durationText = slot.durationMinutes?.let { " • ${it}m" } ?: ""
                                        Text(
                                            text = "${slot.sets}×${slot.reps} • Rest ${slot.restSeconds}s • ${slot.equipment}$durationText",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    TextButton(
                                        onClick = { swapTarget = Triple(day.parsedDay, idx, slot) },
                                        modifier = Modifier.testTag("swap_slot_${day.weekday.lowercase()}_$idx")
                                    ) {
                                        Icon(Icons.Filled.SwapHoriz, contentDescription = ext.swapExercise)
                                        Spacer(Modifier.width(4.dp))
                                        Text(ext.swapExercise)
                                    }
                                }
                                if (slot.substitutionReason != null) {
                                    Surface(color = EmeraldContainer, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = slot.substitutionReason,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldSync,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val swap = swapTarget
    if (swap != null) {
        val (day, idx, slot) = swap
        val currentCatalog = OpenGymExerciseCatalog.findById(slot.exerciseId)
        val candidates = remember(slot.exerciseId) {
            val listed = currentCatalog?.alternativeIds?.mapNotNull { OpenGymExerciseCatalog.findById(it) } ?: emptyList()
            val others = OpenGymExerciseCatalog.exercises.filter {
                it.id != slot.exerciseId && it !in listed && it.muscleGroup.name == slot.muscleGroup
            }
            (listed + others).ifEmpty { OpenGymExerciseCatalog.exercises.take(6) }
        }

        AlertDialog(
            onDismissRequest = { swapTarget = null },
            title = { Text("${ext.swapExercise}: ${slot.name}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    candidates.forEach { alt ->
                        OutlinedButton(
                            onClick = {
                                onSwapExercise(
                                    day,
                                    idx,
                                    alt,
                                    "Substituted ${slot.name} → ${alt.name} (user choice)"
                                )
                                swapTarget = null
                            },
                            modifier = Modifier.fillMaxWidth().testTag("pick_alt_${alt.id}"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(alt.name, fontWeight = FontWeight.Bold)
                                Text("${alt.equipment} • ${alt.difficulty.name}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { swapTarget = null }) { Text("Cancel") } }
        )
    }
}
