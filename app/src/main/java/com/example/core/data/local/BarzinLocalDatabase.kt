package com.example.core.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        OfflineAccountEntity::class,
        OfflineRoutineEntity::class,
        OfflineWorkoutLogEntity::class,
        OfflineProgressMetricEntity::class,
        OfflineGymSessionEntity::class,
        OfflinePersonalizationEntity::class,
        OfflineAssessmentEntity::class,
        OfflineWeeklyPlanEntity::class,
        OfflineNutritionConfigEntity::class,
        OfflineMealLogEntity::class,
        OfflineCustomFoodEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BarzinLocalDatabase : RoomDatabase() {
    abstract fun accountDao(): OfflineAccountDao
    abstract fun fitnessDao(): OfflineFitnessDao
    abstract fun planNutritionDao(): OfflinePlanNutritionDao

    companion object {
        @Volatile
        private var INSTANCE: BarzinLocalDatabase? = null

        fun getInstance(context: Context): BarzinLocalDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BarzinLocalDatabase::class.java,
                    "barzin_local.db"
                ).build().also { INSTANCE = it }
            }

        internal fun inMemoryForTests(context: Context): BarzinLocalDatabase =
            Room.inMemoryDatabaseBuilder(context.applicationContext, BarzinLocalDatabase::class.java)
                .allowMainThreadQueries()
                .build()
    }
}
