package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.DailyChecklistEntity
import com.example.ui.components.NexusShell
import com.example.ui.components.PinLockScreen
import com.example.ui.navigation.NexusMenu
import com.example.ui.screens.*
import com.example.ui.theme.HomeNexusTheme
import com.example.util.Formatters
import com.example.viewmodel.HomeNexusViewModelFactory
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        HomeNexusViewModelFactory(application as HomeNexusApp)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val currentMenu by viewModel.currentMenu.collectAsStateWithLifecycle()
            val canNavigateBack by viewModel.canNavigateBack.collectAsStateWithLifecycle()
            val appUnlocked by viewModel.appUnlocked.collectAsStateWithLifecycle()
            val financeUnlocked by viewModel.financeUnlocked.collectAsStateWithLifecycle()
            val weather by viewModel.weatherState.collectAsStateWithLifecycle()
            val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(Unit) {
                viewModel.statusMessage.collect { msg ->
                    snackbarHostState.showSnackbar(msg)
                }
            }

            HomeNexusTheme(darkTheme = state.profile.darkMode) {
                when {
                    state.isLoading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }

                    !state.profile.onboardingCompleted -> {
                        OnboardingScreen(onComplete = viewModel::completeOnboarding)
                    }

                    state.profile.pinHash.isNotEmpty() && !appUnlocked -> {
                        PinLockScreen(
                            title = "Home Nexus Terkunci",
                            subtitle = "Masukkan PIN keluarga Anda untuk membuka akses pusat kendali rumah tangga.",
                            onVerify = viewModel::verifyAppPin
                        )
                    }

                    else -> {
                        BackHandler(enabled = currentMenu != NexusMenu.DASHBOARD || canNavigateBack) {
                            viewModel.navigateBack()
                        }

                        val lowStockCount = state.inventory.count { it.quantity <= it.minStock }
                        val pendingRemindersCount = state.reminders.count { !it.isCompleted && it.isEnabled }

                        NexusShell(
                            currentMenu = currentMenu,
                            canNavigateBack = canNavigateBack,
                            onNavigateBack = { viewModel.navigateBack() },
                            onSelectMenu = viewModel::selectMenu,
                            familyName = state.profile.familyName,
                            nowMillis = nowMillis,
                            weather = weather,
                            onRefreshWeather = { viewModel.refreshWeather() },
                            darkMode = state.profile.darkMode,
                            onToggleDarkMode = viewModel::toggleDarkMode,
                            hasPin = state.profile.pinHash.isNotEmpty(),
                            onLockApp = viewModel::lockApp,
                            lowStockCount = lowStockCount,
                            pendingRemindersCount = pendingRemindersCount,
                            snackbarHostState = snackbarHostState
                        ) { isExpandedTablet ->
                            Crossfade(
                                targetState = currentMenu,
                                animationSpec = tween(220),
                                label = "menu_crossfade"
                            ) { menu ->
                                when (menu) {
                                    NexusMenu.DASHBOARD -> DashboardScreen(
                                        state = state,
                                        nowMillis = nowMillis,
                                        weather = weather,
                                        isExpandedTablet = isExpandedTablet,
                                        onRefreshWeather = { viewModel.refreshWeather() },
                                        onNavigate = viewModel::selectMenu,
                                        onToggleHouseTask = { task ->
                                            viewModel.toggleHouseTask(task, task.assignee.ifBlank { "Keluarga" })
                                        },
                                        onToggleDailyCheck = { item ->
                                            viewModel.upsertDailyChecklist(item.copy(isChecked = !item.isChecked))
                                        },
                                        onAddDailyCheck = { title ->
                                            viewModel.upsertDailyChecklist(
                                                DailyChecklistEntity(
                                                    title = title,
                                                    dateKey = Formatters.dateKey(nowMillis),
                                                    isChecked = false
                                                )
                                            )
                                        }
                                    )

                                    NexusMenu.HOUSE_MANAGEMENT -> HouseManagementScreen(
                                        tasks = state.houseTasks,
                                        history = state.taskHistory,
                                        members = state.members,
                                        isExpandedTablet = isExpandedTablet,
                                        onUpsertTask = viewModel::upsertHouseTask,
                                        onToggleTask = viewModel::toggleHouseTask,
                                        onDeleteTask = viewModel::deleteHouseTask
                                    )

                                    NexusMenu.HOUSE_INVENTORY -> HouseInventoryScreen(
                                        items = state.inventory,
                                        currencyCode = state.profile.currencyCode,
                                        isExpandedTablet = isExpandedTablet,
                                        onUpsertItem = viewModel::upsertInventoryItem,
                                        onAdjustStock = viewModel::adjustInventoryStock,
                                        onDeleteItem = viewModel::deleteInventoryItem
                                    )

                                    NexusMenu.SHOPPING_LIST -> ShoppingListScreen(
                                        items = state.shoppingItems,
                                        currencyCode = state.profile.currencyCode,
                                        isExpandedTablet = isExpandedTablet,
                                        onUpsertItem = viewModel::upsertShoppingItem,
                                        onTogglePurchased = viewModel::toggleShoppingItem,
                                        onDeleteItem = viewModel::deleteShoppingItem
                                    )

                                    NexusMenu.CHILD_DEVELOPMENT -> ChildDevelopmentScreen(
                                        state = state,
                                        isExpandedTablet = isExpandedTablet,
                                        onUpsertChild = viewModel::upsertChild,
                                        onDeleteChild = viewModel::deleteChild,
                                        onUpsertGrowth = viewModel::upsertGrowth,
                                        onDeleteGrowth = viewModel::deleteGrowth,
                                        onUpsertMilestone = viewModel::upsertMilestone,
                                        onToggleMilestone = viewModel::toggleMilestone,
                                        onDeleteMilestone = viewModel::deleteMilestone,
                                        onUpsertActivity = viewModel::upsertChildActivity,
                                        onDeleteActivity = viewModel::deleteChildActivity,
                                        onUpsertHealth = viewModel::upsertChildHealth,
                                        onToggleHealth = viewModel::toggleChildHealth,
                                        onDeleteHealth = viewModel::deleteChildHealth
                                    )

                                    NexusMenu.FAMILY_FINANCE -> {
                                        if (state.profile.lockFinancePage && state.profile.pinHash.isNotEmpty() && !financeUnlocked) {
                                            PinLockScreen(
                                                title = "Halaman Keuangan Terkunci",
                                                subtitle = "Masukkan PIN keluarga untuk membuka data pemasukan, pengeluaran, dan anggaran.",
                                                onVerify = viewModel::verifyFinancePin
                                            )
                                        } else {
                                            FamilyFinanceScreen(
                                                transactions = state.transactions,
                                                budgets = state.budgets,
                                                currencyCode = state.profile.currencyCode,
                                                isExpandedTablet = isExpandedTablet,
                                                onUpsertTransaction = viewModel::upsertTransaction,
                                                onDeleteTransaction = viewModel::deleteTransaction,
                                                onUpsertBudget = viewModel::upsertBudget,
                                                onDeleteBudget = viewModel::deleteBudget,
                                                onLockFinance = if (state.profile.lockFinancePage && state.profile.pinHash.isNotEmpty()) viewModel::lockFinance else null
                                            )
                                        }
                                    }

                                    NexusMenu.SAVINGS -> SavingsScreen(
                                        goals = state.savingsGoals,
                                        deposits = state.savingsDeposits,
                                        currencyCode = state.profile.currencyCode,
                                        isExpandedTablet = isExpandedTablet,
                                        onUpsertGoal = viewModel::upsertSavingsGoal,
                                        onAddDeposit = viewModel::addSavingsDeposit,
                                        onDeleteGoal = viewModel::deleteSavingsGoal
                                    )

                                    NexusMenu.INSTALLMENTS -> InstallmentsScreen(
                                        installments = state.installments,
                                        payments = state.installmentPayments,
                                        currencyCode = state.profile.currencyCode,
                                        isExpandedTablet = isExpandedTablet,
                                        onUpsertInstallment = viewModel::upsertInstallment,
                                        onPayInstallment = viewModel::payInstallment,
                                        onDeleteInstallment = viewModel::deleteInstallment
                                    )

                                    NexusMenu.FAMILY_CALENDAR -> FamilyCalendarScreen(
                                        events = state.calendarEvents,
                                        childHealth = state.childHealth,
                                        installments = state.installments,
                                        isExpandedTablet = isExpandedTablet,
                                        onUpsertEvent = viewModel::upsertCalendarEvent,
                                        onDeleteEvent = viewModel::deleteCalendarEvent
                                    )

                                    NexusMenu.SMART_REMINDER -> SmartReminderScreen(
                                        reminders = state.reminders,
                                        isExpandedTablet = isExpandedTablet,
                                        onUpsertReminder = viewModel::upsertReminder,
                                        onDeleteReminder = viewModel::deleteReminder,
                                        onSendTestNotification = viewModel::sendTestNotification
                                    )

                                    NexusMenu.FAMILY_NOTES -> FamilyNotesScreen(
                                        notes = state.notes,
                                        isExpandedTablet = isExpandedTablet,
                                        onUpsertNote = viewModel::upsertNote,
                                        onDeleteNote = viewModel::deleteNote
                                    )

                                    NexusMenu.FAMILY_TIMELINE -> FamilyTimelineScreen(
                                        events = state.timelineEvents,
                                        onUpsertEvent = viewModel::upsertTimelineEvent,
                                        onDeleteEvent = viewModel::deleteTimelineEvent
                                    )

                                    NexusMenu.HABIT_TRACKER -> HabitTrackerScreen(
                                        habits = state.habits,
                                        habitLogs = state.habitLogs,
                                        goals = state.familyGoals,
                                        achievements = state.achievements,
                                        reviews = state.monthlyReviews,
                                        isExpandedTablet = isExpandedTablet,
                                        onUpsertHabit = viewModel::upsertHabit,
                                        onToggleHabitToday = viewModel::toggleHabitToday,
                                        onDeleteHabit = viewModel::deleteHabit,
                                        onUpsertGoal = viewModel::upsertFamilyGoal,
                                        onDeleteGoal = viewModel::deleteFamilyGoal,
                                        onUpsertReview = viewModel::upsertMonthlyReview
                                    )

                                    NexusMenu.FAMILY_REPORT -> FamilyReportScreen(
                                        state = state,
                                        isExpandedTablet = isExpandedTablet,
                                        onExportPdf = viewModel::exportPdf,
                                        onExportCsv = viewModel::exportCsv
                                    )

                                    NexusMenu.SETTINGS -> SettingsScreen(
                                        state = state,
                                        isExpandedTablet = isExpandedTablet,
                                        onUpdateProfile = viewModel::updateProfile,
                                        onUpsertMember = viewModel::upsertMember,
                                        onDeleteMember = viewModel::deleteMember,
                                        onNavigateToChild = { viewModel.selectMenu(NexusMenu.CHILD_DEVELOPMENT) },
                                        onExportBackupJson = viewModel::exportBackupJson,
                                        onRestoreBackupJson = viewModel::restoreBackupJson,
                                        onExportRawDb = viewModel::exportRawDb,
                                        onResetAllData = viewModel::resetAllData
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
