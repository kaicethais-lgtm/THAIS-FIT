package com.example.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "workout_routines")
data class WorkoutRoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val focus: String,
    val dayOfWeek: String,
    val estimatedMinutes: Int,
    val accentIndex: Int = 0,
    val isCustom: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val muscleGroup: String,
    val equipment: String,
    val animationType: String,
    val description: String,
    val formTips: String,
    val commonMistake: String,
    val defaultSets: Int,
    val defaultReps: Int,
    val currentWeightKg: Float,
    val isCustom: Boolean = false,
)

@Entity(
    tableName = "routine_items",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutRoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("routineId"), Index("exerciseId")],
)
data class RoutineItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val exerciseId: Long,
    val orderIndex: Int,
    val targetSets: Int,
    val targetReps: Int,
    val targetWeightKg: Float,
    val restSeconds: Int = 75,
)

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val routineName: String,
    val completedAtMillis: Long,
    val durationSeconds: Int,
    val totalVolumeKg: Float,
    val totalSetsCompleted: Int,
    val notes: String = "",
)

@Entity(
    tableName = "set_logs",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutLogEntity::class,
            parentColumns = ["id"],
            childColumns = ["workoutLogId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("workoutLogId"), Index("exerciseId")],
)
data class SetLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutLogId: Long,
    val exerciseId: Long,
    val exerciseName: String,
    val setNumber: Int,
    val weightKg: Float,
    val reps: Int,
    val completedAtMillis: Long,
)

data class RoutineItemWithExercise(
    @Embedded val item: RoutineItemEntity,
    @Relation(
        parentColumn = "exerciseId",
        entityColumn = "id",
    )
    val exercise: ExerciseEntity,
)

data class RoutineWithItems(
    @Embedded val routine: WorkoutRoutineEntity,
    @Relation(
        entity = RoutineItemEntity::class,
        parentColumn = "id",
        entityColumn = "routineId",
    )
    val items: List<RoutineItemWithExercise>,
)

data class WorkoutLogWithSets(
    @Embedded val log: WorkoutLogEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "workoutLogId",
    )
    val sets: List<SetLogEntity>,
)
