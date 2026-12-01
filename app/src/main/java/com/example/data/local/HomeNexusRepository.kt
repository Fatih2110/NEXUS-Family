package com.example.data.local

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.util.Formatters
import kotlinx.coroutines.flow.Flow

class HomeNexusRepository(
    private val db: HomeNexusDatabase
) {
    private val coreDao = db.coreDao()
    private val houseDao = db.houseDao()
    private val childDao = db.childDao()
    private val financeDao = db.financeDao()
    private val lifeDao = db.lifeDao()

    val profile: Flow<FamilyProfileEntity?> = coreDao.observeProfile()
    val members: Flow<List<FamilyMemberEntity>> = coreDao.observeMembers()
    val houseTasks: Flow<List<HouseTaskEntity>> = houseDao.observeTasks()
    val taskHistory: Flow<List<TaskHistoryEntity>> = houseDao.observeTaskHistory()
    val inventory: Flow<List<InventoryItemEntity>> = houseDao.observeInventory()
    val shoppingItems: Flow<List<ShoppingItemEntity>> = houseDao.observeShoppingItems()
    val children: Flow<List<ChildProfileEntity>> = childDao.observeChildren()
    val childGrowth: Flow<List<ChildGrowthEntity>> = childDao.observeAllGrowth()
    val childMilestones: Flow<List<ChildMilestoneEntity>> = childDao.observeAllMilestones()
    val childActivities: Flow<List<ChildActivityLogEntity>> = childDao.observeAllActivities()
    val childHealth: Flow<List<ChildHealthEntity>> = childDao.observeAllHealth()
    val transactions: Flow<List<FinanceTransactionEntity>> = financeDao.observeTransactions()
    val budgets: Flow<List<MonthlyBudgetEntity>> = financeDao.observeBudgets()
    val savingsGoals: Flow<List<SavingsGoalEntity>> = financeDao.observeSavingsGoals()
    val savingsDeposits: Flow<List<SavingsDepositEntity>> = financeDao.observeSavingsDeposits()
    val installments: Flow<List<InstallmentEntity>> = financeDao.observeInstallments()
    val installmentPayments: Flow<List<InstallmentPaymentEntity>> = financeDao.observeInstallmentPayments()
    val calendarEvents: Flow<List<CalendarEventEntity>> = lifeDao.observeCalendarEvents()
    val reminders: Flow<List<SmartReminderEntity>> = lifeDao.observeReminders()
    val notes: Flow<List<FamilyNoteEntity>> = lifeDao.observeNotes()
    val timelineEvents: Flow<List<TimelineEventEntity>> = lifeDao.observeTimeline()
    val habits: Flow<List<HabitEntity>> = lifeDao.observeHabits()
    val habitLogs: Flow<List<HabitLogEntity>> = lifeDao.observeHabitLogs()
    val familyGoals: Flow<List<FamilyGoalEntity>> = lifeDao.observeFamilyGoals()
    val achievements: Flow<List<AchievementEntity>> = lifeDao.observeAchievements()
    val dailyChecklist: Flow<List<DailyChecklistEntity>> = lifeDao.observeDailyChecklist()
    val monthlyReviews: Flow<List<MonthlyReviewEntity>> = lifeDao.observeMonthlyReviews()

    // Core Profile & Members
    suspend fun saveProfile(profile: FamilyProfileEntity) {
        coreDao.upsertProfile(profile.copy(id = 1, updatedAt = System.currentTimeMillis()))
    }

    suspend fun upsertMember(member: FamilyMemberEntity) = coreDao.upsertMember(member)
    suspend fun deleteMember(member: FamilyMemberEntity) = coreDao.deleteMember(member)

    // House Tasks
    suspend fun upsertHouseTask(task: HouseTaskEntity) = houseDao.upsertTask(task)
    suspend fun deleteHouseTask(task: HouseTaskEntity) = houseDao.deleteTask(task)

    suspend fun toggleHouseTask(task: HouseTaskEntity, completedBy: String) {
        val nowCompleted = !task.isCompleted
        val now = System.currentTimeMillis()
        houseDao.upsertTask(
            task.copy(
                isCompleted = nowCompleted,
                lastCompletedAt = if (nowCompleted) now else task.lastCompletedAt
            )
        )
        if (nowCompleted) {
            houseDao.insertTaskHistory(
                TaskHistoryEntity(
                    taskId = task.id,
                    taskTitle = task.title,
                    category = task.category,
                    completedBy = completedBy.ifBlank { task.assignee.ifBlank { "Keluarga" } },
                    completedAt = now
                )
            )
            unlockAchievement(
                code = "FIRST_CHORE",
                title = "Rumah Terurus",
                description = "Menyelesaikan pekerjaan rumah pertama di Home Nexus."
            )
        }
    }

    // Inventory
    suspend fun upsertInventoryItem(item: InventoryItemEntity) =
        houseDao.upsertInventoryItem(item.copy(updatedAt = System.currentTimeMillis()))

    suspend fun adjustInventoryStock(item: InventoryItemEntity, delta: Double) {
        val nextQty = maxOf(0.0, item.quantity + delta)
        houseDao.upsertInventoryItem(item.copy(quantity = nextQty, updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteInventoryItem(item: InventoryItemEntity) = houseDao.deleteInventoryItem(item)

    // Shopping List
    suspend fun upsertShoppingItem(item: ShoppingItemEntity) = houseDao.upsertShoppingItem(item)
    suspend fun toggleShoppingPurchased(item: ShoppingItemEntity) {
        val purchased = !item.isPurchased
        houseDao.upsertShoppingItem(
            item.copy(
                isPurchased = purchased,
                purchasedAt = if (purchased) System.currentTimeMillis() else null
            )
        )
    }

    suspend fun deleteShoppingItem(item: ShoppingItemEntity) = houseDao.deleteShoppingItem(item)

    // Child Development
    suspend fun upsertChild(child: ChildProfileEntity): Long {
        val id = childDao.upsertChild(child)
        unlockAchievement(
            code = "CHILD_PROFILE",
            title = "Penjaga Tumbuh Kembang",
            description = "Mencatat profil buah hati di Home Nexus."
        )
        return id
    }

    suspend fun deleteChild(child: ChildProfileEntity) = childDao.deleteChild(child)
    suspend fun upsertGrowth(growth: ChildGrowthEntity) = childDao.upsertGrowth(growth)
    suspend fun deleteGrowth(growth: ChildGrowthEntity) = childDao.deleteGrowth(growth)
    suspend fun upsertMilestone(milestone: ChildMilestoneEntity) = childDao.upsertMilestone(milestone)
    suspend fun deleteMilestone(milestone: ChildMilestoneEntity) = childDao.deleteMilestone(milestone)
    suspend fun toggleMilestone(milestone: ChildMilestoneEntity) {
        val next = !milestone.isAchieved
        childDao.upsertMilestone(
            milestone.copy(
                isAchieved = next,
                achievedAtMillis = if (next) System.currentTimeMillis() else null
            )
        )
        if (next) {
            unlockAchievement(
                code = "FIRST_MILESTONE",
                title = "Langkah Emas",
                description = "Mencatat pencapaian milestone perkembangan anak."
            )
        }
    }

    suspend fun upsertChildActivity(activity: ChildActivityLogEntity) = childDao.upsertActivity(activity)
    suspend fun deleteChildActivity(activity: ChildActivityLogEntity) = childDao.deleteActivity(activity)
    suspend fun upsertChildHealth(health: ChildHealthEntity) = childDao.upsertHealth(health)
    suspend fun deleteChildHealth(health: ChildHealthEntity) = childDao.deleteHealth(health)
    suspend fun toggleChildHealth(health: ChildHealthEntity) {
        val next = !health.isCompleted
        childDao.upsertHealth(
            health.copy(
                isCompleted = next,
                completedDateMillis = if (next) System.currentTimeMillis() else null
            )
        )
    }

    // Finance, Savings & Installments
    suspend fun upsertTransaction(tx: FinanceTransactionEntity) {
        financeDao.upsertTransaction(tx)
        unlockAchievement(
            code = "FINANCE_TRACKER",
            title = "Keuangan Tertata",
            description = "Mencatat transaksi keuangan keluarga."
        )
    }

    suspend fun deleteTransaction(tx: FinanceTransactionEntity) = financeDao.deleteTransaction(tx)
    suspend fun upsertBudget(budget: MonthlyBudgetEntity) = financeDao.upsertBudget(budget)
    suspend fun deleteBudget(budget: MonthlyBudgetEntity) = financeDao.deleteBudget(budget)

    suspend fun upsertSavingsGoal(goal: SavingsGoalEntity) = financeDao.upsertSavingsGoal(goal)
    suspend fun deleteSavingsGoal(goal: SavingsGoalEntity) = financeDao.deleteSavingsGoal(goal)

    suspend fun addSavingsDeposit(goal: SavingsGoalEntity, amountIdr: Long, note: String) {
        db.withTransaction {
            financeDao.insertSavingsDeposit(
                SavingsDepositEntity(
                    goalId = goal.id,
                    amountIdr = amountIdr,
                    dateMillis = System.currentTimeMillis(),
                    note = note
                )
            )
            val updated = goal.copy(currentAmountIdr = goal.currentAmountIdr + amountIdr)
            financeDao.upsertSavingsGoal(updated)
            if (updated.currentAmountIdr >= updated.targetAmountIdr && updated.targetAmountIdr > 0) {
                unlockAchievement(
                    code = "SAVINGS_GOAL_HIT",
                    title = "Target Tabungan Tercapai",
                    description = "Berhasil memenuhi target tabungan keluarga!"
                )
            }
        }
    }

    suspend fun upsertInstallment(item: InstallmentEntity) = financeDao.upsertInstallment(item)
    suspend fun deleteInstallment(item: InstallmentEntity) = financeDao.deleteInstallment(item)

    suspend fun payInstallment(item: InstallmentEntity, amountIdr: Long, note: String, recordExpense: Boolean) {
        db.withTransaction {
            val now = System.currentTimeMillis()
            val monthKey = Formatters.monthKey(now)
            financeDao.insertInstallmentPayment(
                InstallmentPaymentEntity(
                    installmentId = item.id,
                    amountIdr = amountIdr,
                    paidAtMillis = now,
                    note = note
                )
            )
            val newRemaining = maxOf(0L, item.remainingLiabilityIdr - amountIdr)
            financeDao.upsertInstallment(
                item.copy(
                    remainingLiabilityIdr = newRemaining,
                    paidMonths = (item.paidMonths + 1).coerceAtMost(item.totalMonths),
                    lastPaidMonthKey = monthKey
                )
            )
            if (recordExpense) {
                financeDao.upsertTransaction(
                    FinanceTransactionEntity(
                        type = "EXPENSE",
                        category = if (item.name.contains("mobil", true)) "Cicilan mobil" else "Cicilan lainnya",
                        amountIdr = amountIdr,
                        dateMillis = now,
                        paymentMethod = "Transfer Bank",
                        description = "Pembayaran cicilan: ${item.name}"
                    )
                )
            }
        }
    }

    // Calendar, Reminders, Notes, Timeline, Habits, Extras
    suspend fun upsertCalendarEvent(event: CalendarEventEntity) = lifeDao.upsertCalendarEvent(event)
    suspend fun deleteCalendarEvent(event: CalendarEventEntity) = lifeDao.deleteCalendarEvent(event)

    suspend fun upsertReminder(reminder: SmartReminderEntity): Long = lifeDao.upsertReminder(reminder)
    suspend fun deleteReminder(reminder: SmartReminderEntity) = lifeDao.deleteReminder(reminder)

    suspend fun upsertNote(note: FamilyNoteEntity) = lifeDao.upsertNote(note.copy(updatedAt = System.currentTimeMillis()))
    suspend fun deleteNote(note: FamilyNoteEntity) = lifeDao.deleteNote(note)

    suspend fun upsertTimelineEvent(event: TimelineEventEntity) {
        lifeDao.upsertTimelineEvent(event)
        unlockAchievement(
            code = "MEMORY_KEEPER",
            title = "Penjaga Kenangan",
            description = "Mengabadikan momen keluarga di Family Timeline."
        )
    }

    suspend fun deleteTimelineEvent(event: TimelineEventEntity) = lifeDao.deleteTimelineEvent(event)

    suspend fun upsertHabit(habit: HabitEntity) = lifeDao.upsertHabit(habit)
    suspend fun deleteHabit(habit: HabitEntity) = lifeDao.deleteHabit(habit)

    suspend fun toggleHabitToday(habit: HabitEntity, existingLogs: List<HabitLogEntity>) {
        val today = Formatters.dateKey()
        val existingToday = existingLogs.find { it.habitId == habit.id && it.dateKey == today }
        if (existingToday != null) {
            lifeDao.deleteHabitLog(existingToday)
            lifeDao.upsertHabit(habit.copy(currentStreak = maxOf(0, habit.currentStreak - 1)))
        } else {
            lifeDao.upsertHabitLog(HabitLogEntity(habitId = habit.id, dateKey = today, completed = true))
            val nextStreak = habit.currentStreak + 1
            lifeDao.upsertHabit(
                habit.copy(
                    currentStreak = nextStreak,
                    bestStreak = maxOf(habit.bestStreak, nextStreak)
                )
            )
            if (nextStreak >= 7) {
                unlockAchievement(
                    code = "HABIT_7_DAYS",
                    title = "Konsisten 7 Hari",
                    description = "Menjaga kebiasaan positif keluarga selama 7 kali berturut-turut."
                )
            }
        }
    }

    suspend fun upsertFamilyGoal(goal: FamilyGoalEntity) = lifeDao.upsertFamilyGoal(goal)
    suspend fun deleteFamilyGoal(goal: FamilyGoalEntity) = lifeDao.deleteFamilyGoal(goal)

    suspend fun upsertDailyChecklist(item: DailyChecklistEntity) = lifeDao.upsertDailyChecklist(item)
    suspend fun deleteDailyChecklist(item: DailyChecklistEntity) = lifeDao.deleteDailyChecklist(item)

    suspend fun upsertMonthlyReview(review: MonthlyReviewEntity) =
        lifeDao.upsertMonthlyReview(review.copy(updatedAt = System.currentTimeMillis()))

    private suspend fun unlockAchievement(code: String, title: String, description: String) {
        lifeDao.insertAchievement(
            AchievementEntity(
                code = code,
                title = title,
                description = description,
                unlockedAtMillis = System.currentTimeMillis()
            )
        )
    }

    // Backup & Restore
    suspend fun exportBackupJson(context: Context, uri: Uri): Boolean =
        BackupManager.exportJsonBackup(context, db, uri)

    suspend fun exportRawDatabase(context: Context, uri: Uri): Boolean =
        BackupManager.exportRawDatabase(context, uri)

    suspend fun restoreBackupJson(context: Context, uri: Uri): Boolean =
        BackupManager.restoreFromJsonUri(context, db, uri)

    suspend fun resetAllData() {
        db.withTransaction {
            coreDao.clearMembers()
            houseDao.clearTasks(); houseDao.clearTaskHistory(); houseDao.clearInventory(); houseDao.clearShopping()
            childDao.clearChildren(); childDao.clearGrowth(); childDao.clearMilestones(); childDao.clearActivities(); childDao.clearHealth()
            financeDao.clearTransactions(); financeDao.clearBudgets(); financeDao.clearSavingsGoals(); financeDao.clearSavingsDeposits()
            financeDao.clearInstallments(); financeDao.clearInstallmentPayments()
            lifeDao.clearCalendarEvents(); lifeDao.clearReminders(); lifeDao.clearNotes(); lifeDao.clearTimeline()
            lifeDao.clearHabits(); lifeDao.clearHabitLogs(); lifeDao.clearFamilyGoals(); lifeDao.clearAchievements()
            lifeDao.clearDailyChecklist(); lifeDao.clearMonthlyReviews()
            coreDao.upsertProfile(FamilyProfileEntity(id = 1, onboardingCompleted = false))
        }
    }
}
