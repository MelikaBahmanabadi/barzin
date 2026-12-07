package com.example.feature.dashboard

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.BarzinCoreDataSource
import com.example.core.data.BarzinPlanNutritionDataSource
import com.example.core.data.NetworkMonitor
import com.example.core.model.ActiveSetEntry
import com.example.core.model.ActiveWorkoutDraft
import com.example.core.model.ExerciseCatalogItem
import com.example.core.model.GymSession
import com.example.core.model.GymSessionStatus
import com.example.core.model.MuscleGroup
import com.example.core.model.OpenGymExerciseCatalog
import com.example.core.model.ProgressMetric
import com.example.core.model.RoutineDifficulty
import com.example.core.model.RoutineExerciseItem
import com.example.core.model.UserProfile
import com.example.core.model.UserRole
import com.example.core.model.WeeklyPlanDay
import com.example.core.model.WorkoutRoutine
import com.example.core.model.WorkoutSessionLog
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: BarzinCoreDataSource,
    networkMonitor: NetworkMonitor,
    val currentUserId: String,
    planRepository: BarzinPlanNutritionDataSource,
    val isLocalOfflineMode: Boolean = false
) : ViewModel() {

    val isOnline: StateFlow<Boolean> = if (isLocalOfflineMode) {
        MutableStateFlow(false).asStateFlow()
    } else {
        networkMonitor.isOnline
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), true)
    }

    private fun <T> Flow<T>.asUiState(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to observe $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).asUiState("profile")

    val studentsState: StateFlow<UiState<List<UserProfile>>> = profileState
        .flatMapLatest { state ->
            val profile = (state as? UiState.Success)?.data
            if (profile?.userRole == UserRole.COACH) {
                repository.observeCoachStudents(currentUserId).map<List<UserProfile>, UiState<List<UserProfile>>> {
                    UiState.Success(it)
                }
            } else {
                flowOf(UiState.Success(emptyList()))
            }
        }
        .catch { error ->
            val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fs == null && error is CancellationException) throw error
            emit(UiState.Error((fs ?: error).message ?: "Failed to load students"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val routinesState: StateFlow<UiState<List<WorkoutRoutine>>> = profileState
        .flatMapLatest { state ->
            val profile = (state as? UiState.Success)?.data
            if (profile != null) {
                repository.observeRoutines(currentUserId, profile.userRole == UserRole.COACH)
                    .map<List<WorkoutRoutine>, UiState<List<WorkoutRoutine>>> { UiState.Success(it) }
            } else {
                flowOf(UiState.Success(emptyList()))
            }
        }
        .catch { error ->
            val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fs == null && error is CancellationException) throw error
            emit(UiState.Error((fs ?: error).message ?: "Failed to load routines"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val workoutLogsState: StateFlow<UiState<List<WorkoutSessionLog>>> = profileState
        .flatMapLatest { state ->
            val profile = (state as? UiState.Success)?.data
            if (profile != null) {
                repository.observeWorkoutLogs(currentUserId, profile.userRole == UserRole.COACH)
                    .map<List<WorkoutSessionLog>, UiState<List<WorkoutSessionLog>>> { UiState.Success(it) }
            } else {
                flowOf(UiState.Success(emptyList()))
            }
        }
        .catch { error ->
            val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fs == null && error is CancellationException) throw error
            emit(UiState.Error((fs ?: error).message ?: "Failed to load workout logs"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val progressMetricsState: StateFlow<UiState<List<ProgressMetric>>> = profileState
        .flatMapLatest { state ->
            val profile = (state as? UiState.Success)?.data
            if (profile != null) {
                repository.observeProgressMetrics(currentUserId, profile.userRole == UserRole.COACH)
                    .map<List<ProgressMetric>, UiState<List<ProgressMetric>>> { UiState.Success(it) }
            } else {
                flowOf(UiState.Success(emptyList()))
            }
        }
        .catch { error ->
            val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fs == null && error is CancellationException) throw error
            emit(UiState.Error((fs ?: error).message ?: "Failed to load metrics"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val gymSessionsState: StateFlow<UiState<List<GymSession>>> = profileState
        .flatMapLatest { state ->
            val profile = (state as? UiState.Success)?.data
            if (profile != null) {
                repository.observeGymSessions(currentUserId, profile.userRole == UserRole.COACH)
                    .map<List<GymSession>, UiState<List<GymSession>>> { UiState.Success(it) }
            } else {
                flowOf(UiState.Success(emptyList()))
            }
        }
        .catch { error ->
            val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fs == null && error is CancellationException) throw error
            emit(UiState.Error((fs ?: error).message ?: "Failed to load gym sessions"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    private val _selectedStudentId = MutableStateFlow<String?>(null)
    val selectedStudentId: StateFlow<String?> = _selectedStudentId.asStateFlow()

    private val _activeDraft = MutableStateFlow<ActiveWorkoutDraft?>(null)
    val activeDraft: StateFlow<ActiveWorkoutDraft?> = _activeDraft.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _errorBanner = MutableStateFlow<String?>(null)
    val errorBanner: StateFlow<String?> = _errorBanner.asStateFlow()

    val planAndNutrition = PlanAndNutritionStateHolder(
        planRepository = planRepository,
        scope = viewModelScope,
        currentUserId = currentUserId,
        profileState = profileState,
        setBusy = { _isBusy.value = it },
        postFeedback = { _feedbackMessage.value = it },
        postError = { _errorBanner.value = it }
    )

    fun selectStudentFilter(studentUid: String?) {
        _selectedStudentId.value = studentUid
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
        _errorBanner.value = null
    }

    fun registerProfile(
        displayName: String,
        role: UserRole,
        languageCode: String,
        gymName: String,
        specialty: String,
        coachCode: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            _errorBanner.value = null
            val res = repository.registerUserProfile(
                displayName = displayName,
                role = role,
                preferredLanguage = languageCode,
                gymName = gymName,
                specialty = specialty,
                coachCodeInput = coachCode
            )
            _isBusy.value = false
            res.onFailure { _errorBanner.value = it.localizedMessage ?: "Registration failed" }
        }
    }

    fun syncLanguagePreference(langCode: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        if (profile.preferredLanguage == langCode) return
        viewModelScope.launch {
            repository.updatePreferredLanguage(currentUserId, langCode)
        }
    }

    fun linkToCoach(coachCode: String) {
        viewModelScope.launch {
            _isBusy.value = true
            _errorBanner.value = null
            val res = repository.linkStudentToCoach(currentUserId, coachCode)
            _isBusy.value = false
            res.onSuccess { coachName -> _feedbackMessage.value = "Linked to $coachName" }
                .onFailure { _errorBanner.value = it.localizedMessage ?: "Failed to link coach" }
        }
    }

    fun unlinkCoach() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.unlinkCoach(currentUserId)
            _isBusy.value = false
            res.onFailure { _errorBanner.value = it.localizedMessage }
        }
    }

    fun createRoutine(
        title: String,
        description: String,
        difficulty: RoutineDifficulty,
        estimatedMinutes: Int,
        targetMuscles: List<MuscleGroup>,
        selectedExercises: List<ExerciseCatalogItem>,
        assignToStudentId: String?
    ) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val isCoachAssigning = profile.userRole == UserRole.COACH && !assignToStudentId.isNullOrBlank()
        val ownerId = if (isCoachAssigning) assignToStudentId else currentUserId
        val coachId = if (profile.userRole == UserRole.COACH) currentUserId else profile.coachId
        val assignedBy = if (isCoachAssigning) profile.displayName else null

        val exerciseItems = selectedExercises.ifEmpty {
            listOf(OpenGymExerciseCatalog.exercises.first())
        }.map {
            RoutineExerciseItem(
                exerciseId = it.id,
                name = it.name,
                muscleGroup = it.muscleGroup,
                sets = it.defaultSets,
                reps = it.defaultReps
            )
        }

        val muscles = targetMuscles.ifEmpty {
            exerciseItems.map { it.muscleGroup }.distinct()
        }

        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveRoutine(
                ownerId = ownerId,
                coachId = coachId,
                assignedByName = assignedBy,
                title = title,
                description = description,
                targetMuscles = muscles,
                difficulty = difficulty,
                estimatedMinutes = estimatedMinutes,
                exercises = exerciseItems
            )
            _isBusy.value = false
            res.onSuccess { _feedbackMessage.value = "Routine saved" }
                .onFailure { _errorBanner.value = it.localizedMessage ?: "Could not save routine" }
        }
    }

    fun deleteRoutine(routineId: String) {
        viewModelScope.launch {
            val res = repository.deleteRoutine(routineId)
            res.onFailure { _errorBanner.value = it.localizedMessage }
        }
    }

    fun startWorkoutFromRoutine(routine: WorkoutRoutine) {
        val entries = buildList {
            val items = routine.parsedExercises
            if (items.isEmpty()) {
                add(ActiveSetEntry(UUID.randomUUID().toString(), "Free Set", MuscleGroup.CHEST, "40", "10", false))
            } else {
                items.forEach { ex ->
                    repeat(ex.sets.coerceIn(1, 6)) {
                        add(
                            ActiveSetEntry(
                                id = UUID.randomUUID().toString(),
                                exerciseName = ex.name,
                                muscleGroup = ex.muscleGroup,
                                weightKg = "60",
                                reps = ex.reps.filter { ch -> ch.isDigit() }.take(2).ifBlank { "10" },
                                completed = false
                            )
                        )
                    }
                }
            }
        }
        _activeDraft.value = ActiveWorkoutDraft(
            routineId = routine.id,
            title = routine.title,
            sets = entries
        )
    }

    fun startFreeWorkout(title: String = "Barzin Free Session") {
        _activeDraft.value = ActiveWorkoutDraft(
            routineId = null,
            title = title,
            sets = listOf(
                ActiveSetEntry(UUID.randomUUID().toString(), "Barbell Bench Press", MuscleGroup.CHEST, "60", "8"),
                ActiveSetEntry(UUID.randomUUID().toString(), "High-Bar Back Squat", MuscleGroup.LEGS, "80", "8"),
                ActiveSetEntry(UUID.randomUUID().toString(), "Pendlay Barbell Row", MuscleGroup.BACK, "60", "10")
            )
        )
    }

    fun startWorkoutFromPlanDay(day: WeeklyPlanDay) {
        val entries = buildList {
            val slots = day.parsedExercises
            if (slots.isEmpty()) {
                add(ActiveSetEntry(UUID.randomUUID().toString(), "Mobility Flow", MuscleGroup.CORE, "0", "10", false))
            } else {
                slots.forEach { slot ->
                    val muscle = MuscleGroup.fromRaw(slot.muscleGroup)
                    repeat(slot.sets.toInt().coerceIn(1, 6)) {
                        add(
                            ActiveSetEntry(
                                id = UUID.randomUUID().toString(),
                                exerciseName = slot.name,
                                muscleGroup = muscle,
                                weightKg = slot.targetLoadKg?.toInt()?.toString() ?: "40",
                                reps = slot.reps.filter { ch -> ch.isDigit() }.take(2).ifBlank { "10" },
                                completed = false
                            )
                        )
                    }
                }
            }
        }
        _activeDraft.value = ActiveWorkoutDraft(
            routineId = null,
            title = "${day.parsedDay.shortCode}: ${day.focusTitle}".take(80),
            sets = entries
        )
    }

    fun updateActiveSet(setId: String, weightKg: String? = null, reps: String? = null, completed: Boolean? = null) {
        _activeDraft.update { draft ->
            draft?.copy(
                sets = draft.sets.map { entry ->
                    if (entry.id == setId) {
                        entry.copy(
                            weightKg = weightKg ?: entry.weightKg,
                            reps = reps ?: entry.reps,
                            completed = completed ?: entry.completed
                        )
                    } else entry
                }
            )
        }
    }

    fun addSetToActiveDraft(exercise: ExerciseCatalogItem) {
        _activeDraft.update { draft ->
            draft?.copy(
                sets = draft.sets + ActiveSetEntry(
                    id = UUID.randomUUID().toString(),
                    exerciseName = exercise.name,
                    muscleGroup = exercise.muscleGroup,
                    weightKg = "50",
                    reps = "10",
                    completed = false
                )
            )
        }
    }

    fun discardActiveDraft() {
        _activeDraft.value = null
    }

    fun completeActiveWorkout(notes: String) {
        val draft = _activeDraft.value ?: return
        val profile = (profileState.value as? UiState.Success)?.data ?: return

        val elapsedMinutes = ((System.currentTimeMillis() - draft.startedAtMillis) / 60000L)
            .toInt()
            .coerceIn(1, 600)
        val completedSets = draft.sets.filter { it.completed }.ifEmpty { draft.sets }
        var volume = 0.0
        val setsPayload = completedSets.take(60).map { entry ->
            val w = entry.weightKg.toDoubleOrNull()?.coerceIn(0.0, 1000.0) ?: 0.0
            val r = entry.reps.toIntOrNull()?.coerceIn(0, 200) ?: 0
            volume += w * r
            mapOf(
                "exerciseName" to entry.exerciseName.take(60),
                "muscleGroup" to entry.muscleGroup.name,
                "weightKg" to w,
                "reps" to r.toLong(),
                "completed" to entry.completed
            )
        }
        val muscles = completedSets.map { it.muscleGroup }.distinct()
        val calories = (elapsedMinutes * 7 + completedSets.size * 12).coerceIn(10, 5000)

        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.logWorkoutSession(
                userId = currentUserId,
                coachId = profile.coachId,
                routineId = draft.routineId,
                routineTitle = draft.title,
                durationMinutes = elapsedMinutes,
                totalVolumeKg = volume,
                totalSets = completedSets.size,
                caloriesBurned = calories,
                musclesTrained = muscles,
                notes = notes,
                setsPayload = setsPayload
            )
            _isBusy.value = false
            res.onSuccess {
                _activeDraft.value = null
                _feedbackMessage.value = "Session logged"
            }.onFailure {
                _errorBanner.value = it.localizedMessage ?: "Failed to save session"
            }
        }
    }

    fun createGymSession(title: String, zone: String, scheduleLabel: String, capacity: Int) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        if (profile.userRole != UserRole.COACH) return
        val rosterIds = (studentsState.value as? UiState.Success)?.data?.map { it.userId } ?: emptyList()

        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createGymSession(
                coachName = profile.displayName,
                title = title,
                zone = zone,
                scheduleLabel = scheduleLabel,
                capacity = capacity,
                rosterStudentUids = rosterIds
            )
            _isBusy.value = false
            res.onSuccess { _feedbackMessage.value = "Class scheduled" }
                .onFailure { _errorBanner.value = it.localizedMessage }
        }
    }

    fun toggleGymSessionBooking(session: GymSession) {
        viewModelScope.launch {
            val res = repository.toggleGymSessionEnrollment(
                sessionId = session.id,
                currentEnrolledUids = session.enrolledUids,
                capacity = session.capacity
            )
            res.onFailure { _errorBanner.value = it.localizedMessage }
        }
    }

    fun updateGymSessionStatus(sessionId: String, status: GymSessionStatus) {
        viewModelScope.launch {
            val res = repository.updateGymSessionStatus(sessionId, status)
            res.onFailure { _errorBanner.value = it.localizedMessage }
        }
    }

    fun logProgressMetric(
        targetStudentUid: String?,
        weightKg: Double,
        bodyFat: Double?,
        waistCm: Double?,
        chestCm: Double?,
        armCm: Double?,
        bench1Rm: Double?,
        squat1Rm: Double?,
        deadlift1Rm: Double?,
        note: String
    ) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val resolvedStudentUid = if (profile.userRole == UserRole.COACH && !targetStudentUid.isNullOrBlank()) {
            targetStudentUid
        } else {
            currentUserId
        }
        val resolvedCoachId = if (profile.userRole == UserRole.COACH) currentUserId else profile.coachId

        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addProgressMetric(
                targetStudentUid = resolvedStudentUid,
                coachId = resolvedCoachId,
                weightKg = weightKg,
                bodyFatPercent = bodyFat,
                waistCm = waistCm,
                chestCm = chestCm,
                armCm = armCm,
                bench1RmKg = bench1Rm,
                squat1RmKg = squat1Rm,
                deadlift1RmKg = deadlift1Rm,
                note = note
            )
            _isBusy.value = false
            res.onSuccess { _feedbackMessage.value = "Metric saved" }
                .onFailure { _errorBanner.value = it.localizedMessage }
        }
    }

    fun exportDataJson(): String {
        val profile = (profileState.value as? UiState.Success)?.data
        val routines = (routinesState.value as? UiState.Success)?.data ?: emptyList()
        val logs = (workoutLogsState.value as? UiState.Success)?.data ?: emptyList()
        val metrics = (progressMetricsState.value as? UiState.Success)?.data ?: emptyList()
        return repository.exportPortableJson(profile, routines, logs, metrics)
    }

    fun importRoutinesJson(rawJson: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.importRoutinesFromJson(rawJson, currentUserId)
            _isBusy.value = false
            res.onSuccess { count -> _feedbackMessage.value = "Imported $count routine(s)" }
                .onFailure { _errorBanner.value = it.localizedMessage ?: "Invalid JSON" }
        }
    }

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
