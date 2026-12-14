package com.example.data.repository

import com.example.data.local.SeedData
import com.example.data.local.WorkoutDao
import com.example.data.model.ExerciseEntity
import com.example.data.model.RoutineItemEntity
import com.example.data.model.RoutineWithItems
import com.example.data.model.SetLogEntity
import com.example.data.model.WorkoutLogEntity
import com.example.data.model.WorkoutLogWithSets
import com.example.data.model.WorkoutRoutineEntity
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

data class ActiveSetInput(
    val setNumber: Int,
    val weightKg: Float,
    val reps: Int,
    val completed: Boolean,
)

data class ActiveExerciseEntry(
    val routineItemId: Long,
    val exercise: ExerciseEntity,
    val sets: List<ActiveSetInput>,
    val restSeconds: Int,
)

class WorkoutRepository(private val dao: WorkoutDao) {

    val routinesFlow: Flow<List<RoutineWithItems>> = dao.observeRoutinesWithItems()
    val exercisesFlow: Flow<List<ExerciseEntity>> = dao.observeExercises()
    val workoutLogsFlow: Flow<List<WorkoutLogWithSets>> = dao.observeWorkoutLogsWithSets()
    val setLogsFlow: Flow<List<SetLogEntity>> = dao.observeAllSetLogs()

    fun observeRoutine(routineId: Long): Flow<RoutineWithItems?> = dao.observeRoutineById(routineId)

    suspend fun ensureSeeded() {
        SeedData.populateIfEmpty(dao)
        SeedData.ensureAdvancedLowerBodyWorkouts(dao)
    }

    suspend fun createRoutine(
        name: String,
        focus: String,
        dayOfWeek: String,
        estimatedMinutes: Int,
        exerciseIds: List<Long>,
    ): Long {
        val routineId = dao.insertRoutine(
            WorkoutRoutineEntity(
                name = name.trim(),
                focus = focus.trim().ifBlank { "Treino Personalizado" },
                dayOfWeek = dayOfWeek.trim().ifBlank { "Flexível" },
                estimatedMinutes = estimatedMinutes.coerceIn(15, 180),
                accentIndex = (System.currentTimeMillis() % 3).toInt(),
                isCustom = true,
            )
        )
        val allExercises = dao.getAllExercisesOnce().associateBy { it.id }
        exerciseIds.forEachIndexed { index, exId ->
            val ex = allExercises[exId] ?: return@forEachIndexed
            dao.insertRoutineItem(
                RoutineItemEntity(
                    routineId = routineId,
                    exerciseId = ex.id,
                    orderIndex = index,
                    targetSets = ex.defaultSets,
                    targetReps = ex.defaultReps,
                    targetWeightKg = ex.currentWeightKg,
                )
            )
        }
        return routineId
    }

    suspend fun deleteRoutine(routineId: Long) {
        dao.deleteRoutine(routineId)
    }

    suspend fun addExerciseToRoutine(routineId: Long, exercise: ExerciseEntity, currentSize: Int) {
        dao.insertRoutineItem(
            RoutineItemEntity(
                routineId = routineId,
                exerciseId = exercise.id,
                orderIndex = currentSize,
                targetSets = exercise.defaultSets,
                targetReps = exercise.defaultReps,
                targetWeightKg = exercise.currentWeightKg,
            )
        )
    }

    suspend fun removeRoutineItem(itemId: Long) {
        dao.deleteRoutineItem(itemId)
    }

    suspend fun updateRoutineItemTargets(itemId: Long, exerciseId: Long, sets: Int, reps: Int, weightKg: Float) {
        dao.updateRoutineItemTargets(itemId, sets, reps, weightKg)
        dao.updateExerciseWeight(exerciseId, weightKg)
    }

    suspend fun completeWorkoutSession(
        routineId: Long,
        routineName: String,
        durationSeconds: Int,
        entries: List<ActiveExerciseEntry>,
        notes: String,
    ): Long {
        val now = System.currentTimeMillis()
        val completedSets = entries.flatMap { entry ->
            entry.sets.filter { it.completed }.map { set ->
                entry to set
            }
        }
        val totalVolume = completedSets.sumOf { (_, set) ->
            (set.weightKg.coerceAtLeast(0f) * set.reps.coerceAtLeast(1)).toDouble()
        }.toFloat()

        val logId = dao.insertWorkoutLog(
            WorkoutLogEntity(
                routineId = routineId,
                routineName = routineName,
                completedAtMillis = now,
                durationSeconds = durationSeconds.coerceAtLeast(1),
                totalVolumeKg = totalVolume,
                totalSetsCompleted = completedSets.size,
                notes = notes.trim(),
            )
        )

        val setEntities = completedSets.map { (entry, set) ->
            SetLogEntity(
                workoutLogId = logId,
                exerciseId = entry.exercise.id,
                exerciseName = entry.exercise.name,
                setNumber = set.setNumber,
                weightKg = set.weightKg,
                reps = set.reps,
                completedAtMillis = now,
            )
        }
        if (setEntities.isNotEmpty()) {
            dao.insertSetLogs(setEntities)
        }

        // Persist latest working weights and targets for progressive overload next session
        entries.forEach { entry ->
            val maxWeight = entry.sets.filter { it.completed }.maxOfOrNull { it.weightKg }
                ?: entry.sets.maxOfOrNull { it.weightKg }
                ?: entry.exercise.currentWeightKg
            val targetReps = entry.sets.firstOrNull()?.reps ?: entry.exercise.defaultReps
            dao.updateRoutineItemTargets(
                itemId = entry.routineItemId,
                sets = entry.sets.size.coerceAtLeast(1),
                reps = targetReps,
                weightKg = maxWeight,
            )
            dao.updateExerciseWeight(entry.exercise.id, maxWeight)
        }

        return logId
    }

    suspend fun exportBackupJson(): String {
        val routines = dao.getAllRoutinesOnce()
        val exercises = dao.getAllExercisesOnce()
        val items = dao.getAllRoutineItemsOnce()
        val logs = dao.getAllWorkoutLogsOnce()
        val sets = dao.getAllSetLogsOnce()

        val root = JSONObject().apply {
            put("app", "TreinoToon")
            put("version", 1)
            put("exportedAtMillis", System.currentTimeMillis())
            put("routinesCount", routines.size)
            put("logsCount", logs.size)
            put(
                "routines",
                JSONArray().apply {
                    routines.forEach { r ->
                        put(
                            JSONObject().apply {
                                put("id", r.id)
                                put("name", r.name)
                                put("focus", r.focus)
                                put("dayOfWeek", r.dayOfWeek)
                                put("estimatedMinutes", r.estimatedMinutes)
                            }
                        )
                    }
                }
            )
            put(
                "exercises",
                JSONArray().apply {
                    exercises.forEach { e ->
                        put(
                            JSONObject().apply {
                                put("id", e.id)
                                put("name", e.name)
                                put("muscleGroup", e.muscleGroup)
                                put("currentWeightKg", e.currentWeightKg)
                            }
                        )
                    }
                }
            )
            put("routineItemsCount", items.size)
            put(
                "workoutLogs",
                JSONArray().apply {
                    logs.forEach { l ->
                        put(
                            JSONObject().apply {
                                put("id", l.id)
                                put("routineId", l.routineId)
                                put("routineName", l.routineName)
                                put("completedAtMillis", l.completedAtMillis)
                                put("durationSeconds", l.durationSeconds)
                                put("totalVolumeKg", l.totalVolumeKg)
                                put("totalSetsCompleted", l.totalSetsCompleted)
                                put("notes", l.notes)
                            }
                        )
                    }
                }
            )
            put(
                "setLogs",
                JSONArray().apply {
                    sets.forEach { s ->
                        put(
                            JSONObject().apply {
                                put("workoutLogId", s.workoutLogId)
                                put("exerciseId", s.exerciseId)
                                put("exerciseName", s.exerciseName)
                                put("setNumber", s.setNumber)
                                put("weightKg", s.weightKg)
                                put("reps", s.reps)
                                put("completedAtMillis", s.completedAtMillis)
                            }
                        )
                    }
                }
            )
        }
        return root.toString(2)
    }

    suspend fun importBackupJson(jsonText: String): Result<Int> {
        return try {
            val root = JSONObject(jsonText)
            val logsArray = root.optJSONArray("workoutLogs") ?: return Result.failure(
                IllegalArgumentException("Arquivo de backup inválido.")
            )
            val existingTimestamps = dao.getAllWorkoutLogsOnce().map { it.completedAtMillis }.toSet()
            val setsArray = root.optJSONArray("setLogs") ?: JSONArray()
            val setsByOldLogId = mutableMapOf<Long, MutableList<JSONObject>>()
            for (i in 0 until setsArray.length()) {
                val obj = setsArray.getJSONObject(i)
                val oldLogId = obj.optLong("workoutLogId", -1L)
                setsByOldLogId.getOrPut(oldLogId) { mutableListOf() }.add(obj)
            }

            var importedCount = 0
            for (i in 0 until logsArray.length()) {
                val obj = logsArray.getJSONObject(i)
                val ts = obj.getLong("completedAtMillis")
                if (ts in existingTimestamps) continue
                val oldId = obj.optLong("id", -1L)
                val newLogId = dao.insertWorkoutLog(
                    WorkoutLogEntity(
                        routineId = obj.optLong("routineId", 1L),
                        routineName = obj.optString("routineName", "Treino Importado"),
                        completedAtMillis = ts,
                        durationSeconds = obj.optInt("durationSeconds", 1800),
                        totalVolumeKg = obj.optDouble("totalVolumeKg", 0.0).toFloat(),
                        totalSetsCompleted = obj.optInt("totalSetsCompleted", 0),
                        notes = obj.optString("notes", ""),
                    )
                )
                val childSets = setsByOldLogId[oldId].orEmpty().map { sObj ->
                    SetLogEntity(
                        workoutLogId = newLogId,
                        exerciseId = sObj.optLong("exerciseId", 1L),
                        exerciseName = sObj.optString("exerciseName", "Exercício"),
                        setNumber = sObj.optInt("setNumber", 1),
                        weightKg = sObj.optDouble("weightKg", 0.0).toFloat(),
                        reps = sObj.optInt("reps", 10),
                        completedAtMillis = sObj.optLong("completedAtMillis", ts),
                    )
                }
                if (childSets.isNotEmpty()) {
                    dao.insertSetLogs(childSets)
                }
                importedCount++
            }
            Result.success(importedCount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
