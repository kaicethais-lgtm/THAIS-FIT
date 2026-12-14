package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.ExerciseEntity
import com.example.data.model.RoutineItemEntity
import com.example.data.model.RoutineWithItems
import com.example.data.model.SetLogEntity
import com.example.data.model.WorkoutLogEntity
import com.example.data.model.WorkoutLogWithSets
import com.example.data.model.WorkoutRoutineEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Transaction
    @Query("SELECT * FROM workout_routines ORDER BY id ASC")
    fun observeRoutinesWithItems(): Flow<List<RoutineWithItems>>

    @Transaction
    @Query("SELECT * FROM workout_routines WHERE id = :routineId")
    fun observeRoutineById(routineId: Long): Flow<RoutineWithItems?>

    @Query("SELECT * FROM workout_routines ORDER BY id ASC")
    suspend fun getAllRoutinesOnce(): List<WorkoutRoutineEntity>

    @Query("SELECT * FROM exercises ORDER BY muscleGroup ASC, name ASC")
    fun observeExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises ORDER BY id ASC")
    suspend fun getAllExercisesOnce(): List<ExerciseEntity>

    @Transaction
    @Query("SELECT * FROM workout_logs ORDER BY completedAtMillis DESC")
    fun observeWorkoutLogsWithSets(): Flow<List<WorkoutLogWithSets>>

    @Query("SELECT * FROM set_logs ORDER BY completedAtMillis ASC")
    fun observeAllSetLogs(): Flow<List<SetLogEntity>>

    @Query("SELECT COUNT(*) FROM workout_routines")
    suspend fun countRoutines(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: WorkoutRoutineEntity): Long

    @Update
    suspend fun updateRoutine(routine: WorkoutRoutineEntity)

    @Query("DELETE FROM workout_routines WHERE id = :routineId")
    suspend fun deleteRoutine(routineId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: ExerciseEntity): Long

    @Query("UPDATE exercises SET currentWeightKg = :weightKg WHERE id = :exerciseId")
    suspend fun updateExerciseWeight(exerciseId: Long, weightKg: Float)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineItem(item: RoutineItemEntity): Long

    @Query(
        "UPDATE routine_items SET targetSets = :sets, targetReps = :reps, targetWeightKg = :weightKg WHERE id = :itemId"
    )
    suspend fun updateRoutineItemTargets(itemId: Long, sets: Int, reps: Int, weightKg: Float)

    @Query("DELETE FROM routine_items WHERE id = :itemId")
    suspend fun deleteRoutineItem(itemId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLog(log: WorkoutLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetLogs(sets: List<SetLogEntity>)

    @Query("SELECT * FROM workout_logs ORDER BY completedAtMillis DESC")
    suspend fun getAllWorkoutLogsOnce(): List<WorkoutLogEntity>

    @Query("SELECT * FROM set_logs ORDER BY completedAtMillis ASC")
    suspend fun getAllSetLogsOnce(): List<SetLogEntity>

    @Query("SELECT * FROM routine_items ORDER BY id ASC")
    suspend fun getAllRoutineItemsOnce(): List<RoutineItemEntity>
}
