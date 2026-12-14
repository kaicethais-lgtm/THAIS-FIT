package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ExerciseEntity
import com.example.data.model.RoutineItemEntity
import com.example.data.model.SetLogEntity
import com.example.data.model.WorkoutLogEntity
import com.example.data.model.WorkoutRoutineEntity

@Database(
    entities = [
        WorkoutRoutineEntity::class,
        ExerciseEntity::class,
        RoutineItemEntity::class,
        WorkoutLogEntity::class,
        SetLogEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class TreinoToonDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao

    companion object {
        @Volatile
        private var INSTANCE: TreinoToonDatabase? = null

        fun getInstance(context: Context): TreinoToonDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TreinoToonDatabase::class.java,
                    "treinotoon_offline.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
