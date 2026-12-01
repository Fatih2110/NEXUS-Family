package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CoreDao {
    @Query("SELECT * FROM family_profile WHERE id = 1")
    fun observeProfile(): Flow<FamilyProfileEntity?>

    @Query("SELECT * FROM family_profile WHERE id = 1")
    suspend fun getProfileOnce(): FamilyProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: FamilyProfileEntity)

    @Query("SELECT * FROM family_members ORDER BY id ASC")
    fun observeMembers(): Flow<List<FamilyMemberEntity>>

    @Query("SELECT * FROM family_members ORDER BY id ASC")
    suspend fun getMembersOnce(): List<FamilyMemberEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMember(member: FamilyMemberEntity): Long

    @Delete
    suspend fun deleteMember(member: FamilyMemberEntity)

    @Query("DELETE FROM family_members")
    suspend fun clearMembers()
}

@Dao
interface HouseDao {
    @Query("SELECT * FROM house_tasks ORDER BY isCompleted ASC, id DESC")
    fun observeTasks(): Flow<List<HouseTaskEntity>>

    @Query("SELECT * FROM house_tasks")
    suspend fun getTasksOnce(): List<HouseTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: HouseTaskEntity): Long

    @Delete
    suspend fun deleteTask(task: HouseTaskEntity)

    @Query("DELETE FROM house_tasks")
    suspend fun clearTasks()

    @Query("SELECT * FROM task_history ORDER BY completedAt DESC LIMIT 100")
    fun observeTaskHistory(): Flow<List<TaskHistoryEntity>>

    @Query("SELECT * FROM task_history ORDER BY completedAt DESC")
    suspend fun getTaskHistoryOnce(): List<TaskHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTaskHistory(entry: TaskHistoryEntity)

    @Query("DELETE FROM task_history")
    suspend fun clearTaskHistory()

    @Query("SELECT * FROM inventory_items ORDER BY (quantity <= minStock) DESC, name ASC")
    fun observeInventory(): Flow<List<InventoryItemEntity>>

    @Query("SELECT * FROM inventory_items")
    suspend fun getInventoryOnce(): List<InventoryItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInventoryItem(item: InventoryItemEntity): Long

    @Delete
    suspend fun deleteInventoryItem(item: InventoryItemEntity)

    @Query("DELETE FROM inventory_items")
    suspend fun clearInventory()

    @Query("SELECT * FROM shopping_items ORDER BY isPurchased ASC, createdAt DESC")
    fun observeShoppingItems(): Flow<List<ShoppingItemEntity>>

    @Query("SELECT * FROM shopping_items")
    suspend fun getShoppingOnce(): List<ShoppingItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShoppingItem(item: ShoppingItemEntity): Long

    @Delete
    suspend fun deleteShoppingItem(item: ShoppingItemEntity)

    @Query("DELETE FROM shopping_items")
    suspend fun clearShopping()
}

@Dao
interface ChildDao {
    @Query("SELECT * FROM child_profiles ORDER BY birthDateMillis ASC")
    fun observeChildren(): Flow<List<ChildProfileEntity>>

    @Query("SELECT * FROM child_profiles")
    suspend fun getChildrenOnce(): List<ChildProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChild(child: ChildProfileEntity): Long

    @Delete
    suspend fun deleteChild(child: ChildProfileEntity)

    @Query("DELETE FROM child_profiles")
    suspend fun clearChildren()

    @Query("SELECT * FROM child_growth ORDER BY measuredAtMillis ASC")
    fun observeAllGrowth(): Flow<List<ChildGrowthEntity>>

    @Query("SELECT * FROM child_growth")
    suspend fun getGrowthOnce(): List<ChildGrowthEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGrowth(growth: ChildGrowthEntity): Long

    @Delete
    suspend fun deleteGrowth(growth: ChildGrowthEntity)

    @Query("DELETE FROM child_growth")
    suspend fun clearGrowth()

    @Query("SELECT * FROM child_milestones ORDER BY isAchieved ASC, id ASC")
    fun observeAllMilestones(): Flow<List<ChildMilestoneEntity>>

    @Query("SELECT * FROM child_milestones")
    suspend fun getMilestonesOnce(): List<ChildMilestoneEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMilestone(milestone: ChildMilestoneEntity): Long

    @Delete
    suspend fun deleteMilestone(milestone: ChildMilestoneEntity)

    @Query("DELETE FROM child_milestones")
    suspend fun clearMilestones()

    @Query("SELECT * FROM child_activities ORDER BY timestamp DESC")
    fun observeAllActivities(): Flow<List<ChildActivityLogEntity>>

    @Query("SELECT * FROM child_activities")
    suspend fun getActivitiesOnce(): List<ChildActivityLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActivity(activity: ChildActivityLogEntity): Long

    @Delete
    suspend fun deleteActivity(activity: ChildActivityLogEntity)

    @Query("DELETE FROM child_activities")
    suspend fun clearActivities()

    @Query("SELECT * FROM child_health ORDER BY isCompleted ASC, scheduledDateMillis ASC")
    fun observeAllHealth(): Flow<List<ChildHealthEntity>>

    @Query("SELECT * FROM child_health")
    suspend fun getHealthOnce(): List<ChildHealthEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHealth(health: ChildHealthEntity): Long

    @Delete
    suspend fun deleteHealth(health: ChildHealthEntity)

    @Query("DELETE FROM child_health")
    suspend fun clearHealth()
}

@Dao
interface FinanceDao {
    @Query("SELECT * FROM finance_transactions ORDER BY dateMillis DESC, id DESC")
    fun observeTransactions(): Flow<List<FinanceTransactionEntity>>

    @Query("SELECT * FROM finance_transactions")
    suspend fun getTransactionsOnce(): List<FinanceTransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransaction(tx: FinanceTransactionEntity): Long

    @Delete
    suspend fun deleteTransaction(tx: FinanceTransactionEntity)

    @Query("DELETE FROM finance_transactions")
    suspend fun clearTransactions()

    @Query("SELECT * FROM monthly_budgets ORDER BY monthKey DESC, category ASC")
    fun observeBudgets(): Flow<List<MonthlyBudgetEntity>>

    @Query("SELECT * FROM monthly_budgets")
    suspend fun getBudgetsOnce(): List<MonthlyBudgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: MonthlyBudgetEntity): Long

    @Delete
    suspend fun deleteBudget(budget: MonthlyBudgetEntity)

    @Query("DELETE FROM monthly_budgets")
    suspend fun clearBudgets()

    @Query("SELECT * FROM savings_goals ORDER BY createdAt DESC")
    fun observeSavingsGoals(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals")
    suspend fun getSavingsGoalsOnce(): List<SavingsGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavingsGoal(goal: SavingsGoalEntity): Long

    @Delete
    suspend fun deleteSavingsGoal(goal: SavingsGoalEntity)

    @Query("DELETE FROM savings_goals")
    suspend fun clearSavingsGoals()

    @Query("SELECT * FROM savings_deposits ORDER BY dateMillis DESC")
    fun observeSavingsDeposits(): Flow<List<SavingsDepositEntity>>

    @Query("SELECT * FROM savings_deposits")
    suspend fun getSavingsDepositsOnce(): List<SavingsDepositEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsDeposit(deposit: SavingsDepositEntity): Long

    @Query("DELETE FROM savings_deposits")
    suspend fun clearSavingsDeposits()

    @Query("SELECT * FROM installments ORDER BY dueDayOfMonth ASC")
    fun observeInstallments(): Flow<List<InstallmentEntity>>

    @Query("SELECT * FROM installments")
    suspend fun getInstallmentsOnce(): List<InstallmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInstallment(item: InstallmentEntity): Long

    @Delete
    suspend fun deleteInstallment(item: InstallmentEntity)

    @Query("DELETE FROM installments")
    suspend fun clearInstallments()

    @Query("SELECT * FROM installment_payments ORDER BY paidAtMillis DESC")
    fun observeInstallmentPayments(): Flow<List<InstallmentPaymentEntity>>

    @Query("SELECT * FROM installment_payments")
    suspend fun getInstallmentPaymentsOnce(): List<InstallmentPaymentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInstallmentPayment(payment: InstallmentPaymentEntity): Long

    @Query("DELETE FROM installment_payments")
    suspend fun clearInstallmentPayments()
}

@Dao
interface LifeDao {
    @Query("SELECT * FROM calendar_events ORDER BY dateMillis ASC")
    fun observeCalendarEvents(): Flow<List<CalendarEventEntity>>

    @Query("SELECT * FROM calendar_events")
    suspend fun getCalendarEventsOnce(): List<CalendarEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCalendarEvent(event: CalendarEventEntity): Long

    @Delete
    suspend fun deleteCalendarEvent(event: CalendarEventEntity)

    @Query("DELETE FROM calendar_events")
    suspend fun clearCalendarEvents()

    @Query("SELECT * FROM smart_reminders ORDER BY isCompleted ASC, triggerAtMillis ASC")
    fun observeReminders(): Flow<List<SmartReminderEntity>>

    @Query("SELECT * FROM smart_reminders")
    suspend fun getRemindersOnce(): List<SmartReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: SmartReminderEntity): Long

    @Delete
    suspend fun deleteReminder(reminder: SmartReminderEntity)

    @Query("DELETE FROM smart_reminders")
    suspend fun clearReminders()

    @Query("SELECT * FROM family_notes ORDER BY isPinned DESC, updatedAt DESC")
    fun observeNotes(): Flow<List<FamilyNoteEntity>>

    @Query("SELECT * FROM family_notes")
    suspend fun getNotesOnce(): List<FamilyNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: FamilyNoteEntity): Long

    @Delete
    suspend fun deleteNote(note: FamilyNoteEntity)

    @Query("DELETE FROM family_notes")
    suspend fun clearNotes()

    @Query("SELECT * FROM timeline_events ORDER BY eventDateMillis DESC")
    fun observeTimeline(): Flow<List<TimelineEventEntity>>

    @Query("SELECT * FROM timeline_events")
    suspend fun getTimelineOnce(): List<TimelineEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTimelineEvent(event: TimelineEventEntity): Long

    @Delete
    suspend fun deleteTimelineEvent(event: TimelineEventEntity)

    @Query("DELETE FROM timeline_events")
    suspend fun clearTimeline()

    @Query("SELECT * FROM habits ORDER BY id ASC")
    fun observeHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits")
    suspend fun getHabitsOnce(): List<HabitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabit(habit: HabitEntity): Long

    @Delete
    suspend fun deleteHabit(habit: HabitEntity)

    @Query("DELETE FROM habits")
    suspend fun clearHabits()

    @Query("SELECT * FROM habit_logs ORDER BY dateKey DESC")
    fun observeHabitLogs(): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs")
    suspend fun getHabitLogsOnce(): List<HabitLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabitLog(log: HabitLogEntity): Long

    @Delete
    suspend fun deleteHabitLog(log: HabitLogEntity)

    @Query("DELETE FROM habit_logs")
    suspend fun clearHabitLogs()

    @Query("SELECT * FROM family_goals ORDER BY isCompleted ASC, createdAt DESC")
    fun observeFamilyGoals(): Flow<List<FamilyGoalEntity>>

    @Query("SELECT * FROM family_goals")
    suspend fun getFamilyGoalsOnce(): List<FamilyGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFamilyGoal(goal: FamilyGoalEntity): Long

    @Delete
    suspend fun deleteFamilyGoal(goal: FamilyGoalEntity)

    @Query("DELETE FROM family_goals")
    suspend fun clearFamilyGoals()

    @Query("SELECT * FROM family_achievements ORDER BY unlockedAtMillis DESC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM family_achievements")
    suspend fun getAchievementsOnce(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(achievement: AchievementEntity)

    @Query("DELETE FROM family_achievements")
    suspend fun clearAchievements()

    @Query("SELECT * FROM daily_checklist ORDER BY isChecked ASC, id DESC")
    fun observeDailyChecklist(): Flow<List<DailyChecklistEntity>>

    @Query("SELECT * FROM daily_checklist")
    suspend fun getDailyChecklistOnce(): List<DailyChecklistEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyChecklist(item: DailyChecklistEntity): Long

    @Delete
    suspend fun deleteDailyChecklist(item: DailyChecklistEntity)

    @Query("DELETE FROM daily_checklist")
    suspend fun clearDailyChecklist()

    @Query("SELECT * FROM monthly_reviews ORDER BY monthKey DESC")
    fun observeMonthlyReviews(): Flow<List<MonthlyReviewEntity>>

    @Query("SELECT * FROM monthly_reviews")
    suspend fun getMonthlyReviewsOnce(): List<MonthlyReviewEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMonthlyReview(review: MonthlyReviewEntity)

    @Query("DELETE FROM monthly_reviews")
    suspend fun clearMonthlyReviews()
}
