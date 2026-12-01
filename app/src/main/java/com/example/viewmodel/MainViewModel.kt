package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.HomeNexusApp
import com.example.data.local.*
import com.example.notifications.ReminderScheduler
import com.example.ui.navigation.NexusMenu
import com.example.util.FamilyReportSummary
import com.example.util.Formatters
import com.example.util.ReportExporter
import com.example.util.WeatherService
import com.example.util.WeatherState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class HomeNexusUiState(
    val isLoading: Boolean = true,
    val profile: FamilyProfileEntity = FamilyProfileEntity(),
    val members: List<FamilyMemberEntity> = emptyList(),
    val houseTasks: List<HouseTaskEntity> = emptyList(),
    val taskHistory: List<TaskHistoryEntity> = emptyList(),
    val inventory: List<InventoryItemEntity> = emptyList(),
    val shoppingItems: List<ShoppingItemEntity> = emptyList(),
    val children: List<ChildProfileEntity> = emptyList(),
    val childGrowth: List<ChildGrowthEntity> = emptyList(),
    val childMilestones: List<ChildMilestoneEntity> = emptyList(),
    val childActivities: List<ChildActivityLogEntity> = emptyList(),
    val childHealth: List<ChildHealthEntity> = emptyList(),
    val transactions: List<FinanceTransactionEntity> = emptyList(),
    val budgets: List<MonthlyBudgetEntity> = emptyList(),
    val savingsGoals: List<SavingsGoalEntity> = emptyList(),
    val savingsDeposits: List<SavingsDepositEntity> = emptyList(),
    val installments: List<InstallmentEntity> = emptyList(),
    val installmentPayments: List<InstallmentPaymentEntity> = emptyList(),
    val calendarEvents: List<CalendarEventEntity> = emptyList(),
    val reminders: List<SmartReminderEntity> = emptyList(),
    val notes: List<FamilyNoteEntity> = emptyList(),
    val timelineEvents: List<TimelineEventEntity> = emptyList(),
    val habits: List<HabitEntity> = emptyList(),
    val habitLogs: List<HabitLogEntity> = emptyList(),
    val familyGoals: List<FamilyGoalEntity> = emptyList(),
    val achievements: List<AchievementEntity> = emptyList(),
    val dailyChecklist: List<DailyChecklistEntity> = emptyList(),
    val monthlyReviews: List<MonthlyReviewEntity> = emptyList()
)

class MainViewModel(
    application: Application,
    val repository: HomeNexusRepository
) : AndroidViewModel(application) {

    private val _currentMenu = MutableStateFlow(NexusMenu.DASHBOARD)
    val currentMenu: StateFlow<NexusMenu> = _currentMenu.asStateFlow()

    private val _navigationHistory = MutableStateFlow<List<NexusMenu>>(emptyList())
    val canNavigateBack: StateFlow<Boolean> = _navigationHistory
        .map { it.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _appUnlocked = MutableStateFlow(false)
    val appUnlocked: StateFlow<Boolean> = _appUnlocked.asStateFlow()

    private val _financeUnlocked = MutableStateFlow(false)
    val financeUnlocked: StateFlow<Boolean> = _financeUnlocked.asStateFlow()

    private val _weatherState = MutableStateFlow(WeatherState())
    val weatherState: StateFlow<WeatherState> = _weatherState.asStateFlow()

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private val _statusMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val statusMessage: SharedFlow<String> = _statusMessage.asSharedFlow()

    private val groupCore = combine(
        repository.profile,
        repository.members,
        repository.houseTasks,
        repository.taskHistory,
        repository.inventory
    ) { profile, members, tasks, history, inv ->
        CoreBundle(profile, members, tasks, history, inv)
    }

    private val groupHouseChild = combine(
        repository.shoppingItems,
        repository.children,
        repository.childGrowth,
        repository.childMilestones,
        repository.childActivities
    ) { shopping, children, growth, milestones, activities ->
        HouseChildBundle(shopping, children, growth, milestones, activities)
    }

    private val groupFinance = combine(
        repository.childHealth,
        repository.transactions,
        repository.budgets,
        repository.savingsGoals,
        repository.savingsDeposits
    ) { health, tx, budgets, goals, deposits ->
        FinanceBundle(health, tx, budgets, goals, deposits)
    }

    private val groupInstallLife = combine(
        repository.installments,
        repository.installmentPayments,
        repository.calendarEvents,
        repository.reminders,
        repository.notes
    ) { inst, instPay, cal, rem, notes ->
        InstallLifeBundle(inst, instPay, cal, rem, notes)
    }

    private val groupLifeExtra = combine(
        repository.timelineEvents,
        repository.habits,
        repository.habitLogs,
        repository.familyGoals,
        repository.achievements
    ) { timeline, habits, habitLogs, famGoals, ach ->
        LifeExtraBundle(timeline, habits, habitLogs, famGoals, ach)
    }

    private val groupChecklistReview = combine(
        repository.dailyChecklist,
        repository.monthlyReviews
    ) { checklist, reviews ->
        checklist to reviews
    }

    val uiState: StateFlow<HomeNexusUiState> = combine(
        groupCore,
        groupHouseChild,
        groupFinance,
        groupInstallLife,
        combine(groupLifeExtra, groupChecklistReview) { a, b -> a to b }
    ) { core, hc, fin, il, extraPair ->
        val (extra, cr) = extraPair
        val prof = core.profile ?: FamilyProfileEntity()
        HomeNexusUiState(
            isLoading = false,
            profile = prof,
            members = core.members,
            houseTasks = core.tasks,
            taskHistory = core.history,
            inventory = core.inv,
            shoppingItems = hc.shopping,
            children = hc.children,
            childGrowth = hc.growth,
            childMilestones = hc.milestones,
            childActivities = hc.activities,
            childHealth = fin.health,
            transactions = fin.tx,
            budgets = fin.budgets,
            savingsGoals = fin.goals,
            savingsDeposits = fin.deposits,
            installments = il.installments,
            installmentPayments = il.payments,
            calendarEvents = il.calendarEvents,
            reminders = il.reminders,
            notes = il.notes,
            timelineEvents = extra.timeline,
            habits = extra.habits,
            habitLogs = extra.habitLogs,
            familyGoals = extra.familyGoals,
            achievements = extra.achievements,
            dailyChecklist = cr.first,
            monthlyReviews = cr.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeNexusUiState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            while (true) {
                _nowMillis.value = System.currentTimeMillis()
                delay(1000L)
            }
        }
        viewModelScope.launch {
            repository.profile.collect { profile ->
                if (profile != null && profile.city.isNotBlank() && _weatherState.value.city != profile.city) {
                    refreshWeather(profile.city)
                } else if (profile == null) {
                    refreshWeather("Jakarta")
                }
            }
        }
    }

    fun selectMenu(menu: NexusMenu) {
        val current = _currentMenu.value
        if (current != menu) {
            _navigationHistory.update { (it + current).takeLast(12) }
            _currentMenu.value = menu
        }
    }

    fun navigateBack(): Boolean {
        val history = _navigationHistory.value
        return if (history.isNotEmpty()) {
            _currentMenu.value = history.last()
            _navigationHistory.value = history.dropLast(1)
            true
        } else if (_currentMenu.value != NexusMenu.DASHBOARD) {
            _currentMenu.value = NexusMenu.DASHBOARD
            true
        } else {
            false
        }
    }

    fun refreshWeather(city: String = uiState.value.profile.city.ifBlank { "Jakarta" }) {
        viewModelScope.launch {
            _weatherState.update { it.copy(isLoading = true) }
            val result = WeatherService.fetchWeather(getApplication(), city)
            _weatherState.value = result
        }
    }

    fun verifyAppPin(pin: String): Boolean {
        val stored = uiState.value.profile.pinHash
        val ok = stored.isEmpty() || Formatters.sha256(pin) == stored
        if (ok) _appUnlocked.value = true
        return ok
    }

    fun lockApp() {
        if (uiState.value.profile.pinHash.isNotEmpty()) {
            _appUnlocked.value = false
            _financeUnlocked.value = false
        }
    }

    fun verifyFinancePin(pin: String): Boolean {
        val stored = uiState.value.profile.pinHash
        val ok = stored.isEmpty() || Formatters.sha256(pin) == stored
        if (ok) _financeUnlocked.value = true
        return ok
    }

    fun lockFinance() {
        _financeUnlocked.value = false
    }

    fun completeOnboarding(
        familyName: String,
        city: String,
        currencyCode: String,
        pin: String,
        lockFinance: Boolean,
        firstMemberName: String,
        firstMemberRole: String,
        childName: String,
        childBirthMillis: Long?,
        childGender: String
    ) {
        viewModelScope.launch {
            val profile = FamilyProfileEntity(
                id = 1,
                familyName = familyName.trim(),
                city = city.trim().ifBlank { "Jakarta" },
                currencyCode = currencyCode,
                darkMode = uiState.value.profile.darkMode,
                pinHash = if (pin.isNotBlank()) Formatters.sha256(pin) else "",
                lockFinancePage = lockFinance && pin.isNotBlank(),
                notificationsEnabled = true,
                onboardingCompleted = true
            )
            repository.saveProfile(profile)
            _appUnlocked.value = true
            if (firstMemberName.isNotBlank()) {
                repository.upsertMember(
                    FamilyMemberEntity(name = firstMemberName.trim(), role = firstMemberRole)
                )
            }
            if (childName.isNotBlank() && childBirthMillis != null) {
                repository.upsertChild(
                    ChildProfileEntity(
                        name = childName.trim(),
                        birthDateMillis = childBirthMillis,
                        gender = childGender
                    )
                )
            }
            refreshWeather(profile.city)
            _statusMessage.tryEmit("Selamat datang di Home Nexus, Keluarga ${profile.familyName}!")
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            val current = uiState.value.profile
            repository.saveProfile(current.copy(darkMode = !current.darkMode))
        }
    }

    fun updateProfile(profile: FamilyProfileEntity) {
        viewModelScope.launch {
            repository.saveProfile(profile)
            refreshWeather(profile.city)
            _statusMessage.tryEmit("Pengaturan profil tersimpan")
        }
    }

    fun upsertMember(member: FamilyMemberEntity) = viewModelScope.launch {
        repository.upsertMember(member)
        _statusMessage.tryEmit("Anggota keluarga tersimpan")
    }

    fun deleteMember(member: FamilyMemberEntity) = viewModelScope.launch {
        repository.deleteMember(member)
        _statusMessage.tryEmit("Anggota keluarga dihapus")
    }

    // House Management
    fun upsertHouseTask(task: HouseTaskEntity) = viewModelScope.launch {
        repository.upsertHouseTask(task)
        _statusMessage.tryEmit("Jadwal pekerjaan rumah tersimpan")
    }

    fun toggleHouseTask(task: HouseTaskEntity, completedBy: String) = viewModelScope.launch {
        repository.toggleHouseTask(task, completedBy)
    }

    fun deleteHouseTask(task: HouseTaskEntity) = viewModelScope.launch {
        repository.deleteHouseTask(task)
        _statusMessage.tryEmit("Pekerjaan rumah dihapus")
    }

    // Inventory
    fun upsertInventoryItem(item: InventoryItemEntity) = viewModelScope.launch {
        repository.upsertInventoryItem(item)
        _statusMessage.tryEmit("Stok inventaris tersimpan")
    }

    fun adjustInventoryStock(item: InventoryItemEntity, delta: Double) = viewModelScope.launch {
        repository.adjustInventoryStock(item, delta)
    }

    fun deleteInventoryItem(item: InventoryItemEntity) = viewModelScope.launch {
        repository.deleteInventoryItem(item)
        _statusMessage.tryEmit("Item inventaris dihapus")
    }

    // Shopping
    fun upsertShoppingItem(item: ShoppingItemEntity) = viewModelScope.launch {
        repository.upsertShoppingItem(item)
        _statusMessage.tryEmit("Daftar belanja diperbarui")
    }

    fun toggleShoppingItem(item: ShoppingItemEntity) = viewModelScope.launch {
        repository.toggleShoppingPurchased(item)
    }

    fun deleteShoppingItem(item: ShoppingItemEntity) = viewModelScope.launch {
        repository.deleteShoppingItem(item)
        _statusMessage.tryEmit("Item belanja dihapus")
    }

    // Child Development
    fun upsertChild(child: ChildProfileEntity) = viewModelScope.launch {
        repository.upsertChild(child)
        _statusMessage.tryEmit("Profil anak tersimpan")
    }

    fun deleteChild(child: ChildProfileEntity) = viewModelScope.launch {
        repository.deleteChild(child)
        _statusMessage.tryEmit("Profil anak dihapus")
    }

    fun upsertGrowth(growth: ChildGrowthEntity) = viewModelScope.launch {
        repository.upsertGrowth(growth)
        _statusMessage.tryEmit("Data pertumbuhan tersimpan")
    }

    fun deleteGrowth(growth: ChildGrowthEntity) = viewModelScope.launch {
        repository.deleteGrowth(growth)
    }

    fun upsertMilestone(milestone: ChildMilestoneEntity) = viewModelScope.launch {
        repository.upsertMilestone(milestone)
    }

    fun toggleMilestone(milestone: ChildMilestoneEntity) = viewModelScope.launch {
        repository.toggleMilestone(milestone)
    }

    fun deleteMilestone(milestone: ChildMilestoneEntity) = viewModelScope.launch {
        repository.deleteMilestone(milestone)
    }

    fun upsertChildActivity(activity: ChildActivityLogEntity) = viewModelScope.launch {
        repository.upsertChildActivity(activity)
        _statusMessage.tryEmit("Aktivitas anak tercatat")
    }

    fun deleteChildActivity(activity: ChildActivityLogEntity) = viewModelScope.launch {
        repository.deleteChildActivity(activity)
    }

    fun upsertChildHealth(health: ChildHealthEntity) = viewModelScope.launch {
        repository.upsertChildHealth(health)
        _statusMessage.tryEmit("Catatan kesehatan anak tersimpan")
    }

    fun toggleChildHealth(health: ChildHealthEntity) = viewModelScope.launch {
        repository.toggleChildHealth(health)
    }

    fun deleteChildHealth(health: ChildHealthEntity) = viewModelScope.launch {
        repository.deleteChildHealth(health)
    }

    // Finance, Savings, Installments
    fun upsertTransaction(tx: FinanceTransactionEntity) = viewModelScope.launch {
        repository.upsertTransaction(tx)
        _statusMessage.tryEmit("Transaksi keuangan tersimpan")
    }

    fun deleteTransaction(tx: FinanceTransactionEntity) = viewModelScope.launch {
        repository.deleteTransaction(tx)
        _statusMessage.tryEmit("Transaksi dihapus")
    }

    fun upsertBudget(budget: MonthlyBudgetEntity) = viewModelScope.launch {
        repository.upsertBudget(budget)
        _statusMessage.tryEmit("Anggaran bulanan disimpan")
    }

    fun deleteBudget(budget: MonthlyBudgetEntity) = viewModelScope.launch {
        repository.deleteBudget(budget)
    }

    fun upsertSavingsGoal(goal: SavingsGoalEntity) = viewModelScope.launch {
        repository.upsertSavingsGoal(goal)
        _statusMessage.tryEmit("Target tabungan tersimpan")
    }

    fun addSavingsDeposit(goal: SavingsGoalEntity, amount: Long, note: String) = viewModelScope.launch {
        repository.addSavingsDeposit(goal, amount, note)
        _statusMessage.tryEmit("Setoran tabungan dicatat")
    }

    fun deleteSavingsGoal(goal: SavingsGoalEntity) = viewModelScope.launch {
        repository.deleteSavingsGoal(goal)
        _statusMessage.tryEmit("Target tabungan dihapus")
    }

    fun upsertInstallment(item: InstallmentEntity) = viewModelScope.launch {
        repository.upsertInstallment(item)
        _statusMessage.tryEmit("Data cicilan tersimpan")
    }

    fun payInstallment(item: InstallmentEntity, amount: Long, note: String, recordExpense: Boolean) = viewModelScope.launch {
        repository.payInstallment(item, amount, note, recordExpense)
        _statusMessage.tryEmit("Pembayaran cicilan tercatat")
    }

    fun deleteInstallment(item: InstallmentEntity) = viewModelScope.launch {
        repository.deleteInstallment(item)
        _statusMessage.tryEmit("Cicilan dihapus")
    }

    // Calendar & Reminders
    fun upsertCalendarEvent(event: CalendarEventEntity) = viewModelScope.launch {
        repository.upsertCalendarEvent(event)
        _statusMessage.tryEmit("Agenda kalender tersimpan")
    }

    fun deleteCalendarEvent(event: CalendarEventEntity) = viewModelScope.launch {
        repository.deleteCalendarEvent(event)
    }

    fun upsertReminder(reminder: SmartReminderEntity) = viewModelScope.launch {
        val id = repository.upsertReminder(reminder)
        val saved = reminder.copy(id = if (reminder.id == 0L) id else reminder.id)
        if (uiState.value.profile.notificationsEnabled) {
            ReminderScheduler.scheduleReminder(getApplication(), saved)
        }
        _statusMessage.tryEmit("Pengingat dijadwalkan")
    }

    fun deleteReminder(reminder: SmartReminderEntity) = viewModelScope.launch {
        ReminderScheduler.cancelReminder(getApplication(), reminder.id)
        repository.deleteReminder(reminder)
    }

    fun sendTestNotification() {
        ReminderScheduler.sendImmediateTestNotification(getApplication())
        _statusMessage.tryEmit("Notifikasi uji coba dikirim")
    }

    // Notes, Timeline, Habits, Extras
    fun upsertNote(note: FamilyNoteEntity) = viewModelScope.launch {
        repository.upsertNote(note)
        _statusMessage.tryEmit("Catatan keluarga tersimpan")
    }

    fun deleteNote(note: FamilyNoteEntity) = viewModelScope.launch {
        repository.deleteNote(note)
    }

    fun upsertTimelineEvent(event: TimelineEventEntity) = viewModelScope.launch {
        repository.upsertTimelineEvent(event)
        _statusMessage.tryEmit("Momen timeline tersimpan")
    }

    fun deleteTimelineEvent(event: TimelineEventEntity) = viewModelScope.launch {
        repository.deleteTimelineEvent(event)
    }

    fun upsertHabit(habit: HabitEntity) = viewModelScope.launch {
        repository.upsertHabit(habit)
        _statusMessage.tryEmit("Kebiasaan keluarga disimpan")
    }

    fun toggleHabitToday(habit: HabitEntity) = viewModelScope.launch {
        repository.toggleHabitToday(habit, uiState.value.habitLogs)
    }

    fun deleteHabit(habit: HabitEntity) = viewModelScope.launch {
        repository.deleteHabit(habit)
    }

    fun upsertFamilyGoal(goal: FamilyGoalEntity) = viewModelScope.launch {
        repository.upsertFamilyGoal(goal)
    }

    fun deleteFamilyGoal(goal: FamilyGoalEntity) = viewModelScope.launch {
        repository.deleteFamilyGoal(goal)
    }

    fun upsertDailyChecklist(item: DailyChecklistEntity) = viewModelScope.launch {
        repository.upsertDailyChecklist(item)
    }

    fun deleteDailyChecklist(item: DailyChecklistEntity) = viewModelScope.launch {
        repository.deleteDailyChecklist(item)
    }

    fun upsertMonthlyReview(review: MonthlyReviewEntity) = viewModelScope.launch {
        repository.upsertMonthlyReview(review)
        _statusMessage.tryEmit("Review bulanan keluarga tersimpan")
    }

    // Exports, Backup & Restore
    fun buildReportSummary(): FamilyReportSummary {
        val s = uiState.value
        val income = s.transactions.filter { it.type == "INCOME" }.sumOf { it.amountIdr }
        val expense = s.transactions.filter { it.type == "EXPENSE" }.sumOf { it.amountIdr }
        val topCategory = s.transactions
            .filter { it.type == "EXPENSE" }
            .groupBy { it.category }
            .mapValues { it.value.sumOf { tx -> tx.amountIdr } }
            .maxByOrNull { it.value }
        return FamilyReportSummary(
            familyName = s.profile.familyName,
            currencyCode = s.profile.currencyCode,
            totalIncome = income,
            totalExpense = expense,
            balance = income - expense,
            topExpenseCategory = topCategory?.key ?: "-",
            topExpenseAmount = topCategory?.value ?: 0L,
            savingsGoals = s.savingsGoals,
            installments = s.installments,
            completedHouseTasks = s.houseTasks.count { it.isCompleted },
            totalHouseTasks = s.houseTasks.size,
            children = s.children,
            growthRecords = s.childGrowth,
            milestones = s.childMilestones,
            transactions = s.transactions,
            houseTasks = s.houseTasks
        )
    }

    fun exportPdf(uri: Uri) = viewModelScope.launch {
        val ok = ReportExporter.exportPdf(getApplication(), uri, buildReportSummary())
        _statusMessage.tryEmit(if (ok) "Laporan PDF berhasil diekspor" else "Gagal mengekspor laporan PDF")
    }

    fun exportCsv(uri: Uri) = viewModelScope.launch {
        val ok = ReportExporter.exportCsv(getApplication(), uri, buildReportSummary())
        _statusMessage.tryEmit(if (ok) "Laporan CSV/Excel berhasil diekspor" else "Gagal mengekspor laporan CSV")
    }

    fun exportBackupJson(uri: Uri) = viewModelScope.launch {
        val ok = repository.exportBackupJson(getApplication(), uri)
        _statusMessage.tryEmit(if (ok) "Backup JSON berhasil disimpan" else "Gagal menyimpan backup")
    }

    fun exportRawDb(uri: Uri) = viewModelScope.launch {
        val ok = repository.exportRawDatabase(getApplication(), uri)
        _statusMessage.tryEmit(if (ok) "Database SQLite (.db) berhasil diekspor" else "Gagal mengekspor database")
    }

    fun restoreBackupJson(uri: Uri) = viewModelScope.launch {
        val ok = repository.restoreBackupJson(getApplication(), uri)
        _statusMessage.tryEmit(if (ok) "Data berhasil dipulihkan dari backup" else "File backup tidak valid atau rusak")
    }

    fun resetAllData() = viewModelScope.launch {
        repository.resetAllData()
        _currentMenu.value = NexusMenu.DASHBOARD
        _statusMessage.tryEmit("Seluruh data lokal telah direset")
    }

    private data class CoreBundle(
        val profile: FamilyProfileEntity?,
        val members: List<FamilyMemberEntity>,
        val tasks: List<HouseTaskEntity>,
        val history: List<TaskHistoryEntity>,
        val inv: List<InventoryItemEntity>
    )

    private data class HouseChildBundle(
        val shopping: List<ShoppingItemEntity>,
        val children: List<ChildProfileEntity>,
        val growth: List<ChildGrowthEntity>,
        val milestones: List<ChildMilestoneEntity>,
        val activities: List<ChildActivityLogEntity>
    )

    private data class FinanceBundle(
        val health: List<ChildHealthEntity>,
        val tx: List<FinanceTransactionEntity>,
        val budgets: List<MonthlyBudgetEntity>,
        val goals: List<SavingsGoalEntity>,
        val deposits: List<SavingsDepositEntity>
    )

    private data class InstallLifeBundle(
        val installments: List<InstallmentEntity>,
        val payments: List<InstallmentPaymentEntity>,
        val calendarEvents: List<CalendarEventEntity>,
        val reminders: List<SmartReminderEntity>,
        val notes: List<FamilyNoteEntity>
    )

    private data class LifeExtraBundle(
        val timeline: List<TimelineEventEntity>,
        val habits: List<HabitEntity>,
        val habitLogs: List<HabitLogEntity>,
        val familyGoals: List<FamilyGoalEntity>,
        val achievements: List<AchievementEntity>
    )
}

class HomeNexusViewModelFactory(private val app: HomeNexusApp) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            return MainViewModel(app, app.repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
