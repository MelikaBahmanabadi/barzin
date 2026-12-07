package com.example.feature.workouts

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalAppStrings
import com.example.core.i18n.LocalExtendedStrings
import com.example.core.model.ActiveWorkoutDraft
import com.example.core.model.ExerciseCatalogItem
import com.example.core.model.MuscleGroup
import com.example.core.model.OpenGymExerciseCatalog
import com.example.core.model.RoutineDifficulty
import com.example.core.model.UserPersonalizationProfile
import com.example.core.model.UserProfile
import com.example.core.model.UserRole
import com.example.core.model.Weekday
import com.example.core.model.WeeklyPlanDay
import com.example.core.model.WeeklyTrainingPlan
import com.example.core.model.WorkoutRoutine
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutsScreen(
    profile: UserProfile,
    students: List<UserProfile>,
    routines: List<WorkoutRoutine>,
    activeDraft: ActiveWorkoutDraft?,
    showCreateDialogExternal: Boolean,
    initialAssignStudentId: String?,
    onDismissCreateDialogExternal: () -> Unit,
    onCreateRoutine: (
        title: String,
        description: String,
        difficulty: RoutineDifficulty,
        estimatedMinutes: Int,
        targetMuscles: List<MuscleGroup>,
        exercises: List<ExerciseCatalogItem>,
        assignToStudentId: String?
    ) -> Unit,
    onDeleteRoutine: (String) -> Unit,
    onStartRoutine: (WorkoutRoutine) -> Unit,
    onStartFreeWorkout: () -> Unit,
    onUpdateSet: (setId: String, weightKg: String?, reps: String?, completed: Boolean?) -> Unit,
    onAddSet: (ExerciseCatalogItem) -> Unit,
    onCompleteWorkout: (notes: String) -> Unit,
    onDiscardWorkout: () -> Unit,
    personalization: UserPersonalizationProfile = UserPersonalizationProfile(userId = profile.userId),
    weeklyPlan: WeeklyTrainingPlan? = null,
    selectedLanguage: AppLanguage = AppLanguage.ENGLISH,
    onEditPersonalization: () -> Unit = {},
    onRegeneratePlan: () -> Unit = {},
    onTogglePlanDayComplete: (Weekday) -> Unit = {},
    onStartPlanDayWorkout: (WeeklyPlanDay) -> Unit = {},
    onSwapPlanExercise: (Weekday, Int, ExerciseCatalogItem, String) -> Unit = { _, _, _, _ -> }
) {
    val s = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    var selectedSubTab by remember { mutableIntStateOf(if (activeDraft != null) 3 else 0) }
    var showCreateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(activeDraft) {
        if (activeDraft != null) selectedSubTab = 3
    }

    LaunchedEffect(showCreateDialogExternal) {
        if (showCreateDialogExternal) showCreateDialog = true
    }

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
                text = { Text(ext.tabWeeklyPlan, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("tab_weekly_plan")
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text(s.tabRoutines, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("tab_routines")
            )
            Tab(
                selected = selectedSubTab == 2,
                onClick = { selectedSubTab = 2 },
                text = { Text(s.tabExercises, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("tab_exercises")
            )
            Tab(
                selected = selectedSubTab == 3,
                onClick = { selectedSubTab = 3 },
                text = {
                    Text(
                        if (activeDraft != null) "● ${s.tabActiveSession}" else s.tabActiveSession,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag("tab_active_session")
            )
        }

        when (selectedSubTab) {
            0 -> WeeklyPlanTabContent(
                plan = weeklyPlan,
                personalization = personalization,
                selectedLanguage = selectedLanguage,
                onEditPersonalization = onEditPersonalization,
                onRegeneratePlan = onRegeneratePlan,
                onToggleDayComplete = onTogglePlanDayComplete,
                onStartDayWorkout = { day ->
                    onStartPlanDayWorkout(day)
                    selectedSubTab = 3
                },
                onSwapExercise = onSwapPlanExercise
            )

            1 -> RoutinesTabContent(
                profile = profile,
                routines = routines,
                onStartRoutine = {
                    onStartRoutine(it)
                    selectedSubTab = 3
                },
                onDeleteRoutine = onDeleteRoutine,
                onOpenCreate = { showCreateDialog = true }
            )

            2 -> ExerciseLibraryTabContent(
                activeDraft = activeDraft,
                onAddToActive = { item ->
                    if (activeDraft == null) onStartFreeWorkout()
                    onAddSet(item)
                    selectedSubTab = 3
                }
            )

            3 -> ActiveSessionTabContent(
                activeDraft = activeDraft,
                onStartFreeWorkout = onStartFreeWorkout,
                onUpdateSet = onUpdateSet,
                onAddSet = onAddSet,
                onComplete = onCompleteWorkout,
                onDiscard = onDiscardWorkout
            )
        }
    }

    if (showCreateDialog) {
        CreateRoutineDialog(
            isCoach = profile.userRole == UserRole.COACH,
            students = students,
            initialAssignStudentId = initialAssignStudentId,
            onDismiss = {
                showCreateDialog = false
                onDismissCreateDialogExternal()
            },
            onSave = { title, desc, diff, mins, muscles, exercises, studentId ->
                onCreateRoutine(title, desc, diff, mins, muscles, exercises, studentId)
                showCreateDialog = false
                onDismissCreateDialogExternal()
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoutinesTabContent(
    profile: UserProfile,
    routines: List<WorkoutRoutine>,
    onStartRoutine: (WorkoutRoutine) -> Unit,
    onDeleteRoutine: (String) -> Unit,
    onOpenCreate: () -> Unit
) {
    val s = LocalAppStrings.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = onOpenCreate,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("create_routine_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(s.createRoutine, fontWeight = FontWeight.Bold)
            }
        }

        items(routines, key = { it.id }) { routine ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = routine.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${RoutineDifficulty.fromRaw(routine.difficulty).label(s)} • ${routine.estimatedMinutes} ${s.durationMinLabel} • ${routine.parsedExercises.size} ${s.tabExercises}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        if (routine.ownerId == profile.userId || routine.coachId == profile.userId) {
                            IconButton(
                                onClick = { onDeleteRoutine(routine.id) },
                                modifier = Modifier.testTag("delete_routine_${routine.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = s.deleteRoutine,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    if (!routine.assignedByName.isNullOrBlank()) {
                        Text(
                            text = "${s.linkedCoachTitle}: ${routine.assignedByName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (routine.description.isNotBlank()) {
                        Text(
                            text = routine.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        routine.targetMuscles.forEach { raw ->
                            val mg = MuscleGroup.fromRaw(raw)
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = mg.label(s),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onStartRoutine(routine) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("start_routine_${routine.id}"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.startWorkout, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseLibraryTabContent(
    activeDraft: ActiveWorkoutDraft?,
    onAddToActive: (ExerciseCatalogItem) -> Unit
) {
    val s = LocalAppStrings.current
    var query by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf<MuscleGroup?>(null) }

    val filtered = remember(query, selectedMuscle) {
        OpenGymExerciseCatalog.exercises.filter { item ->
            val matchesMuscle = selectedMuscle == null || item.muscleGroup == selectedMuscle
            val matchesQuery = query.isBlank() ||
                item.name.contains(query, ignoreCase = true) ||
                item.equipment.contains(query, ignoreCase = true)
            matchesMuscle && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(s.searchExercisesHint) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("exercise_search_input"),
                shape = RoundedCornerShape(14.dp)
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedMuscle == null,
                        onClick = { selectedMuscle = null },
                        label = { Text(s.allMuscles) }
                    )
                }
                items(MuscleGroup.entries) { mg ->
                    FilterChip(
                        selected = selectedMuscle == mg,
                        onClick = { selectedMuscle = if (selectedMuscle == mg) null else mg },
                        label = { Text(mg.label(s)) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { item ->
            var expanded by remember { mutableStateOf(false) }
            val ext = LocalExtendedStrings.current
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .clickable { expanded = !expanded }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${item.muscleGroup.label(s)} • ${item.movementPattern.name.replace('_', ' ')} • ${item.difficulty.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${item.equipment} • ${item.defaultSets}×${item.defaultReps} • Rest ${item.defaultRestSeconds}s",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = item.cue,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = { onAddToActive(item) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .testTag("add_exercise_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = if (activeDraft != null) s.addSet else s.startWorkout,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (expanded) {
                        Text(
                            text = ext.techniqueAndAlternatives,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        item.techniqueSteps.forEachIndexed { idx, step ->
                            Text(
                                text = "${idx + 1}. $step",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        val alts = item.alternativeIds.mapNotNull { OpenGymExerciseCatalog.findById(it)?.name }
                        if (alts.isNotEmpty()) {
                            Text(
                                text = "Alternatives: ${alts.joinToString()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveSessionTabContent(
    activeDraft: ActiveWorkoutDraft?,
    onStartFreeWorkout: () -> Unit,
    onUpdateSet: (setId: String, weightKg: String?, reps: String?, completed: Boolean?) -> Unit,
    onAddSet: (ExerciseCatalogItem) -> Unit,
    onComplete: (String) -> Unit,
    onDiscard: () -> Unit
) {
    val s = LocalAppStrings.current
    var notes by remember { mutableStateOf("") }
    var elapsedSec by remember { mutableIntStateOf(0) }

    LaunchedEffect(activeDraft?.startedAtMillis) {
        while (activeDraft != null) {
            elapsedSec = ((System.currentTimeMillis() - activeDraft.startedAtMillis) / 1000L).toInt().coerceAtLeast(0)
            delay(1000L)
        }
    }

    if (activeDraft == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.FitnessCenter,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = s.activeWorkoutTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = s.noActiveWorkout,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onStartFreeWorkout,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_free_session_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(s.startWorkout, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val mins = elapsedSec / 60
    val secs = elapsedSec % 60
    val formattedTimer = "%02d:%02d".format(mins, secs)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeDraft.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${activeDraft.sets.count { it.completed }}/${activeDraft.sets.size} ${s.setsLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = formattedTimer,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        items(activeDraft.sets, key = { it.id }) { entry ->
            Surface(
                color = if (entry.completed) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.exerciseName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = entry.muscleGroup.label(s),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    OutlinedTextField(
                        value = entry.weightKg,
                        onValueChange = { onUpdateSet(entry.id, it.take(6), null, null) },
                        label = { Text(s.weightKgLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.width(76.dp)
                    )
                    OutlinedTextField(
                        value = entry.reps,
                        onValueChange = { onUpdateSet(entry.id, null, it.take(4), null) },
                        label = { Text(s.repsLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(68.dp)
                    )
                    IconButton(
                        onClick = { onUpdateSet(entry.id, null, null, !entry.completed) },
                        modifier = Modifier.testTag("toggle_set_${entry.id}")
                    ) {
                        Icon(
                            imageVector = if (entry.completed) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = "Complete set",
                            tint = if (entry.completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { onAddSet(OpenGymExerciseCatalog.exercises.first()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("add_active_set_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(s.addSet)
            }
        }

        item {
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(300) },
                label = { Text(s.notesLabel) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("active_workout_notes_input"),
                shape = RoundedCornerShape(14.dp)
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDiscard,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("discard_workout_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(s.discardWorkout, color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = { onComplete(notes) },
                    modifier = Modifier
                        .weight(2f)
                        .height(52.dp)
                        .testTag("complete_workout_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(s.finishAndLogWorkout, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateRoutineDialog(
    isCoach: Boolean,
    students: List<UserProfile>,
    initialAssignStudentId: String?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        description: String,
        difficulty: RoutineDifficulty,
        estimatedMinutes: Int,
        targetMuscles: List<MuscleGroup>,
        exercises: List<ExerciseCatalogItem>,
        assignToStudentId: String?
    ) -> Unit
) {
    val s = LocalAppStrings.current
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var minutesText by remember { mutableStateOf("45") }
    var difficulty by remember { mutableStateOf(RoutineDifficulty.INTERMEDIATE) }
    var assignedStudentId by remember { mutableStateOf(initialAssignStudentId) }
    val selectedExercises = remember { mutableStateListOf<ExerciseCatalogItem>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.createRoutine) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text(s.routineTitleLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("routine_title_input")
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it.take(300) },
                    label = { Text(s.routineDescLabel) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = minutesText,
                    onValueChange = { minutesText = it.filter { c -> c.isDigit() }.take(3) },
                    label = { Text(s.estimatedMinutesLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(s.difficultyLabel, style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RoutineDifficulty.entries.forEach { diff ->
                        FilterChip(
                            selected = difficulty == diff,
                            onClick = { difficulty = diff },
                            label = { Text(diff.label(s)) }
                        )
                    }
                }

                if (isCoach && students.isNotEmpty()) {
                    Text(s.assignToStudentLabel, style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = assignedStudentId == null,
                            onClick = { assignedStudentId = null },
                            label = { Text(s.personalRoutineOption) }
                        )
                        students.forEach { st ->
                            FilterChip(
                                selected = assignedStudentId == st.userId,
                                onClick = { assignedStudentId = st.userId },
                                label = { Text(st.displayName) }
                            )
                        }
                    }
                }

                Text(s.selectExercisesLabel, style = MaterialTheme.typography.labelLarge)
                OpenGymExerciseCatalog.exercises.take(8).forEach { ex ->
                    val chosen = ex in selectedExercises
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (chosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                            .clickable {
                                if (chosen) selectedExercises.remove(ex) else selectedExercises.add(ex)
                            }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(ex.name, style = MaterialTheme.typography.bodyMedium)
                        Text(ex.muscleGroup.label(s), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val mins = minutesText.toIntOrNull()?.coerceIn(1, 300) ?: 45
                    val muscles = selectedExercises.map { it.muscleGroup }.distinct().ifEmpty { listOf(MuscleGroup.CHEST) }
                    onSave(title, desc, difficulty, mins, muscles, selectedExercises.toList(), assignedStudentId)
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("save_routine_dialog_btn")
            ) {
                Text(s.saveRoutine)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}
