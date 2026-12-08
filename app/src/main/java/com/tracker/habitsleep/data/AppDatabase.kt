package com.tracker.habitsleep.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.tracker.habitsleep.data.dao.HabitDao
import com.tracker.habitsleep.data.dao.SleepDao
import com.tracker.habitsleep.data.entity.HabitEntity
import com.tracker.habitsleep.data.entity.HabitLogEntity
import com.tracker.habitsleep.data.entity.SleepRecordEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [HabitEntity::class, HabitLogEntity::class, SleepRecordEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao
    abstract fun sleepDao(): SleepDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE habits ADD COLUMN isQuitHabit INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "habit_sleep_tracker.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(AppDatabaseCallback(scope))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class AppDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database.habitDao(), database.sleepDao())
                    }
                }
            }
        }

        private suspend fun populateInitialData(habitDao: HabitDao, sleepDao: SleepDao) {
            habitDao.insertHabit(
                HabitEntity(
                    title = "Выпить 2л воды",
                    description = "Поддерживать водный баланс в течение дня",
                    category = "Здоровье",
                    colorHex = 0xFF2196F3,
                    targetDaysPerWeek = 7,
                    isQuitHabit = false
                )
            )
            habitDao.insertHabit(
                HabitEntity(
                    title = "Утренняя зарядка",
                    description = "15 минут легкой разминки и растяжки",
                    category = "Спорт",
                    colorHex = 0xFFFF9800,
                    targetDaysPerWeek = 5,
                    isQuitHabit = false
                )
            )
            habitDao.insertHabit(
                HabitEntity(
                    title = "Чтение книги",
                    description = "Минимум 20 минут перед сном",
                    category = "Разум",
                    colorHex = 0xFF9C27B0,
                    targetDaysPerWeek = 7,
                    isQuitHabit = false
                )
            )
            habitDao.insertHabit(
                HabitEntity(
                    title = "Отбой до 23:30",
                    description = "Регулярный режим для качественного сна",
                    category = "Сон",
                    colorHex = 0xFF673AB7,
                    targetDaysPerWeek = 7,
                    isQuitHabit = false
                )
            )
            habitDao.insertHabit(
                HabitEntity(
                    title = "Отказ от сахара и фастфуда",
                    description = "Чистое питание без вредных перекусов",
                    category = "Отказ",
                    colorHex = 0xFFEF4444,
                    targetDaysPerWeek = 7,
                    isQuitHabit = true
                )
            )
        }
    }
}
