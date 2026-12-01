package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FamilyProfileEntity::class,
        FamilyMemberEntity::class,
        HouseTaskEntity::class,
        TaskHistoryEntity::class,
        InventoryItemEntity::class,
        ShoppingItemEntity::class,
        ChildProfileEntity::class,
        ChildGrowthEntity::class,
        ChildMilestoneEntity::class,
        ChildActivityLogEntity::class,
        ChildHealthEntity::class,
        FinanceTransactionEntity::class,
        MonthlyBudgetEntity::class,
        SavingsGoalEntity::class,
        SavingsDepositEntity::class,
        InstallmentEntity::class,
        InstallmentPaymentEntity::class,
        CalendarEventEntity::class,
        SmartReminderEntity::class,
        FamilyNoteEntity::class,
        TimelineEventEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        FamilyGoalEntity::class,
        AchievementEntity::class,
        DailyChecklistEntity::class,
        MonthlyReviewEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HomeNexusDatabase : RoomDatabase() {
    abstract fun coreDao(): CoreDao
    abstract fun houseDao(): HouseDao
    abstract fun childDao(): ChildDao
    abstract fun financeDao(): FinanceDao
    abstract fun lifeDao(): LifeDao

    companion object {
        const val DB_NAME = "home_nexus.db"

        @Volatile
        private var INSTANCE: HomeNexusDatabase? = null

        fun getInstance(context: Context): HomeNexusDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HomeNexusDatabase::class.java,
                    DB_NAME
                )
                    .setJournalMode(JournalMode.TRUNCATE)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
