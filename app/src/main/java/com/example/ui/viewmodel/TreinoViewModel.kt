package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.PreferencesRepository
import com.example.data.local.TreinoToonDatabase
import com.example.data.local.UserPreferencesState
import com.example.data.model.ExerciseEntity
import com.example.data.model.RoutineWithItems
import com.example.data.model.SetLogEntity
import com.example.data.model.WorkoutLogWithSets
import com.example.data.repository.ActiveExerciseEntry
import com.example.data.repository.ActiveSetInput
import com.example.data.repository.WorkoutRepository
import com.example.notifications.NotificationHelper
import com.example.notifications.WorkoutReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class WeeklyWeightPoint(
    val weekLabel: String,
    val maxWeightKg: Float,
)

data class WeeklyVolumePoint(
    val weekLabel: String,
    val totalVolumeKg: Float,
    val workoutsCount: Int,
)

data class ProgressDashboardState(
    val totalWorkouts: Int = 0,
    val totalVolumeKg: Float = 0f,
    val personalRecordKg: Float = 0f,
    val loggedExercises: List<ExerciseEntity> = emptyList(),
    val selectedExerciseId: Long? = null,
    val weeklyWeightSeries: List<WeeklyWeightPoint> = emptyList(),
    val weeklyVolumeSeries: List<WeeklyVolumePoint> = emptyList(),
    val workoutHistory: List<WorkoutLogWithSets> = emptyList(),
)

class TreinoViewModel(
    private val appContext: Context,
    private val repository: WorkoutRepository,
    private val prefsRepository: PreferencesRepository,
) : ViewModel() {

    private val _selectedExerciseId = MutableStateFlow<Long?>(null)
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val routines: StateFlow<List<RoutineWithItems>> = repository.routinesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val exercises: StateFlow<List<ExerciseEntity>> = repository.exercisesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val preferences: StateFlow<UserPreferencesState> = prefsRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UserPreferencesState())

    val progressState: StateFlow<ProgressDashboardState> = combine(
        repository.workoutLogsFlow,
        repository.setLogsFlow,
        repository.exercisesFlow,
        _selectedExerciseId,
    ) { logsWithSets, setLogs, allExercises, chosenId ->
        val exerciseIdsWithLogs = setLogs.map { it.exerciseId }.toSet()
        val loggedExercises = allExercises.filter { it.id in exerciseIdsWithLogs }
            .ifEmpty { allExercises }
        val activeExerciseId = chosenId?.takeIf { id -> loggedExercises.any { it.id == id } }
            ?: loggedExercises.firstOrNull()?.id

        val exerciseSetLogs = if (activeExerciseId != null) {
            setLogs.filter { it.exerciseId == activeExerciseId }
        } else {
            emptyList()
        }

        val weeklyWeights = buildWeeklyWeightProgression(exerciseSetLogs)
        val weeklyVolumes = buildWeeklyVolumeSeries(logsWithSets)
        val pr = exerciseSetLogs.maxOfOrNull { it.weightKg } ?: 0f

        ProgressDashboardState(
            totalWorkouts = logsWithSets.size,
            totalVolumeKg = logsWithSets.sumOf { it.log.totalVolumeKg.toDouble() }.toFloat(),
            personalRecordKg = pr,
            loggedExercises = loggedExercises,
            selectedExerciseId = activeExerciseId,
            weeklyWeightSeries = weeklyWeights,
            weeklyVolumeSeries = weeklyVolumes,
            workoutHistory = logsWithSets,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ProgressDashboardState())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectProgressExercise(exerciseId: Long) {
        _selectedExerciseId.value = exerciseId
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun observeRoutine(routineId: Long): StateFlow<RoutineWithItems?> =
        repository.observeRoutine(routineId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    fun createRoutine(
        name: String,
        focus: String,
        dayOfWeek: String,
        estimatedMinutes: Int,
        exerciseIds: List<Long>,
    ) {
        if (name.isBlank() || exerciseIds.isEmpty()) return
        viewModelScope.launch {
            repository.createRoutine(name, focus, dayOfWeek, estimatedMinutes, exerciseIds)
            _statusMessage.value = "Rotina \"$name\" salva offline!"
        }
    }

    fun deleteRoutine(routineId: Long) {
        viewModelScope.launch {
            repository.deleteRoutine(routineId)
            _statusMessage.value = "Rotina removida."
        }
    }

    fun addExerciseToRoutine(routineId: Long, exercise: ExerciseEntity, currentSize: Int) {
        viewModelScope.launch {
            repository.addExerciseToRoutine(routineId, exercise, currentSize)
            _statusMessage.value = "${exercise.name} adicionado à rotina."
        }
    }

    fun completeWorkoutSession(
        routineId: Long,
        routineName: String,
        durationSeconds: Int,
        entries: List<ActiveExerciseEntry>,
        notes: String,
    ) {
        viewModelScope.launch {
            repository.completeWorkoutSession(
                routineId = routineId,
                routineName = routineName,
                durationSeconds = durationSeconds,
                entries = entries,
                notes = notes,
            )
            _statusMessage.value = "Treino concluído e salvo no histórico!"
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setDarkTheme(enabled)
        }
    }

    fun updateReminderSettings(
        enabled: Boolean,
        hour: Int,
        minute: Int,
        routineName: String,
        motivationalStyle: String,
    ) {
        viewModelScope.launch {
            prefsRepository.updateReminder(enabled, hour, minute, routineName, motivationalStyle)
            if (enabled) {
                WorkoutReminderScheduler.scheduleDailyReminder(
                    context = appContext,
                    hour = hour,
                    minute = minute,
                    routineName = routineName,
                    motivationalStyle = motivationalStyle,
                )
                val formatted = "%02d:%02d".format(hour, minute)
                _statusMessage.value = "Lembrete diário agendado para $formatted!"
            } else {
                WorkoutReminderScheduler.cancelDailyReminder(appContext)
                _statusMessage.value = "Lembretes diários desativados."
            }
        }
    }

    fun sendTestNotificationNow(routineName: String, motivationalStyle: String) {
        NotificationHelper.showDailyWorkoutNotification(
            context = appContext,
            routineName = routineName,
            motivationalStyle = motivationalStyle,
        )
        _statusMessage.value = "Notificação de teste enviada!"
    }

    suspend fun generateBackupJson(): String {
        val json = repository.exportBackupJson()
        prefsRepository.recordBackupTimestamp(System.currentTimeMillis())
        return json
    }

    fun importBackupJson(jsonText: String) {
        viewModelScope.launch {
            val result = repository.importBackupJson(jsonText)
            result.onSuccess { count ->
                prefsRepository.recordBackupTimestamp(System.currentTimeMillis())
                _statusMessage.value = if (count > 0) {
                    "$count treino(s) restaurado(s) do backup!"
                } else {
                    "Backup verificado. Todos os treinos já estão sincronizados."
                }
            }.onFailure { err ->
                _statusMessage.value = "Falha ao importar backup: ${err.localizedMessage}"
            }
        }
    }

    private fun buildWeeklyWeightProgression(logs: List<SetLogEntity>): List<WeeklyWeightPoint> {
        if (logs.isEmpty()) return emptyList()
        val cal = Calendar.getInstance()
        val grouped = linkedMapOf<Pair<Int, Int>, MutableList<Float>>()
        logs.sortedBy { it.completedAtMillis }.forEach { log ->
            cal.timeInMillis = log.completedAtMillis
            val year = cal.get(Calendar.YEAR)
            val week = cal.get(Calendar.WEEK_OF_YEAR)
            grouped.getOrPut(year to week) { mutableListOf() }.add(log.weightKg)
        }
        return grouped.entries.toList().takeLast(8).mapIndexed { idx, (_, weights) ->
            WeeklyWeightPoint(
                weekLabel = "Sem ${idx + 1}",
                maxWeightKg = weights.maxOrNull() ?: 0f,
            )
        }
    }

    private fun buildWeeklyVolumeSeries(logs: List<WorkoutLogWithSets>): List<WeeklyVolumePoint> {
        if (logs.isEmpty()) return emptyList()
        val cal = Calendar.getInstance()
        val grouped = linkedMapOf<Pair<Int, Int>, MutableList<Float>>()
        logs.sortedBy { it.log.completedAtMillis }.forEach { item ->
            cal.timeInMillis = item.log.completedAtMillis
            val year = cal.get(Calendar.YEAR)
            val week = cal.get(Calendar.WEEK_OF_YEAR)
            grouped.getOrPut(year to week) { mutableListOf() }.add(item.log.totalVolumeKg)
        }
        return grouped.entries.toList().takeLast(8).mapIndexed { idx, (_, volumes) ->
            WeeklyVolumePoint(
                weekLabel = "Sem ${idx + 1}",
                totalVolumeKg = volumes.sum(),
                workoutsCount = volumes.size,
            )
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                val db = TreinoToonDatabase.getInstance(app)
                TreinoViewModel(
                    appContext = app.applicationContext,
                    repository = WorkoutRepository(db.workoutDao()),
                    prefsRepository = PreferencesRepository(app.applicationContext),
                )
            }
        }
    }
}

fun RoutineWithItems.toActiveEntries(): List<ActiveExerciseEntry> =
    items.sortedBy { it.item.orderIndex }.map { itemWithEx ->
        val targetSets = itemWithEx.item.targetSets.coerceAtLeast(1)
        ActiveExerciseEntry(
            routineItemId = itemWithEx.item.id,
            exercise = itemWithEx.exercise,
            restSeconds = itemWithEx.item.restSeconds,
            sets = (1..targetSets).map { num ->
                ActiveSetInput(
                    setNumber = num,
                    weightKg = itemWithEx.item.targetWeightKg,
                    reps = itemWithEx.item.targetReps,
                    completed = false,
                )
            },
        )
    }
