package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DailyChecklistEntity
import com.example.data.local.HouseTaskEntity
import com.example.ui.components.NexusCard
import com.example.ui.components.NexusStatusChip
import com.example.ui.navigation.NexusMenu
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalNexusColors
import com.example.util.Formatters
import com.example.util.WeatherState
import com.example.viewmodel.HomeNexusUiState
import java.util.Calendar

@Composable
fun DashboardScreen(
    state: HomeNexusUiState,
    nowMillis: Long,
    weather: WeatherState,
    isExpandedTablet: Boolean,
    onRefreshWeather: () -> Unit,
    onNavigate: (NexusMenu) -> Unit,
    onToggleHouseTask: (HouseTaskEntity) -> Unit,
    onToggleDailyCheck: (DailyChecklistEntity) -> Unit,
    onAddDailyCheck: (String) -> Unit
) {
    val nexusColors = LocalNexusColors.current
    val cal = remember(nowMillis / 60_000L) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }
    val greeting = Formatters.greetingForHour(cal.get(Calendar.HOUR_OF_DAY))
    val currentMonthKey = Formatters.monthKey(nowMillis)
    val monthTransactions = state.transactions.filter { Formatters.monthKey(it.dateMillis) == currentMonthKey }
    val monthIncome = monthTransactions.filter { it.type == "INCOME" }.sumOf { it.amountIdr }
    val monthExpense = monthTransactions.filter { it.type == "EXPENSE" }.sumOf { it.amountIdr }
    val totalIncome = state.transactions.filter { it.type == "INCOME" }.sumOf { it.amountIdr }
    val totalExpense = state.transactions.filter { it.type == "EXPENSE" }.sumOf { it.amountIdr }
    val netBalance = totalIncome - totalExpense

    val lowStockItems = state.inventory.filter { it.quantity <= it.minStock }
    val unpurchasedShopping = state.shoppingItems.filter { !it.isPurchased }
    val pendingTasks = state.houseTasks.filter { !it.isCompleted }
    val activeReminders = state.reminders.filter { !it.isCompleted && it.isEnabled }
    val todayKey = Formatters.dateKey(nowMillis)
    val todayCheckDone = state.dailyChecklist.count { it.dateKey == todayKey && it.isChecked }
    val todayCheckList = state.dailyChecklist.filter { it.dateKey == todayKey }

    var quickCheckText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Smart Home Hero Banner: Digital Clock, Date, Greeting, Weather & Family Stats
        item {
            NexusCard(
                containerColor = nexusColors.sidebarBg,
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_family_banner),
                        contentDescription = null,
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop,
                        alpha = 0.28f
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        nexusColors.sidebarBg.copy(alpha = 0.92f),
                                        nexusColors.sidebarBg.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "$greeting, Keluarga ${state.profile.familyName.ifBlank { "Home Nexus" }}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = nexusColors.sidebarText
                                )
                                Text(
                                    text = Formatters.formatDateFull(nowMillis),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = nexusColors.sidebarText.copy(alpha = 0.8f)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = Formatters.formatTimeWithSeconds(nowMillis),
                                    style = MaterialTheme.typography.displayMedium,
                                    fontFamily = JetBrainsMono,
                                    color = nexusColors.sidebarText
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(onClick = onRefreshWeather)
                                        .padding(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (weather.isOnline) Icons.Default.WbSunny else Icons.Default.CloudOff,
                                        contentDescription = "Cuaca",
                                        tint = nexusColors.sidebarActiveAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (weather.temperatureC != null) {
                                            "${weather.city}: ${weather.temperatureC}°C • ${weather.conditionLabel}"
                                        } else {
                                            "${weather.city.ifBlank { state.profile.city }} • ${weather.conditionLabel}"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = nexusColors.sidebarText.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }

                        // Family Statistics Strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HeroStatTile(
                                label = "Anggota",
                                value = "${state.members.size + state.children.size}",
                                sub = "${state.children.size} anak",
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(NexusMenu.SETTINGS) }
                            )
                            HeroStatTile(
                                label = "Tugas Rumah",
                                value = "${state.houseTasks.count { it.isCompleted }}/${state.houseTasks.size}",
                                sub = "${pendingTasks.size} menunggu",
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(NexusMenu.HOUSE_MANAGEMENT) }
                            )
                            HeroStatTile(
                                label = "Stok Kritis",
                                value = "${lowStockItems.size}",
                                sub = "${unpurchasedShopping.size} di belanja",
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(NexusMenu.HOUSE_INVENTORY) }
                            )
                            HeroStatTile(
                                label = "Pengingat",
                                value = "${activeReminders.size}",
                                sub = "${state.calendarEvents.size} agenda",
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(NexusMenu.SMART_REMINDER) }
                            )
                        }
                    }
                }
            }
        }

        // 2. Multi-column Bento Grid for Tablet Landscape (or 1 column on Phone)
        item {
            if (isExpandedTablet) {
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        DashboardFinanceCard(
                            currencyCode = state.profile.currencyCode,
                            monthIncome = monthIncome,
                            monthExpense = monthExpense,
                            netBalance = netBalance,
                            savingsCount = state.savingsGoals.size,
                            installmentCount = state.installments.count { it.remainingLiabilityIdr > 0 },
                            onOpenFinance = { onNavigate(NexusMenu.FAMILY_FINANCE) },
                            modifier = Modifier.weight(1f)
                        )
                        DashboardChoresChecklistCard(
                            tasks = state.houseTasks.take(5),
                            dailyChecklist = todayCheckList,
                            quickCheckText = quickCheckText,
                            onQuickCheckTextChange = { quickCheckText = it },
                            onAddDailyCheck = {
                                if (quickCheckText.isNotBlank()) {
                                    onAddDailyCheck(quickCheckText.trim())
                                    quickCheckText = ""
                                }
                            },
                            onToggleHouseTask = onToggleHouseTask,
                            onToggleDailyCheck = onToggleDailyCheck,
                            onOpenHouse = { onNavigate(NexusMenu.HOUSE_MANAGEMENT) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        DashboardScheduleRemindersCard(
                            events = state.calendarEvents.take(4),
                            reminders = activeReminders.take(4),
                            onOpenCalendar = { onNavigate(NexusMenu.FAMILY_CALENDAR) },
                            onOpenReminders = { onNavigate(NexusMenu.SMART_REMINDER) },
                            modifier = Modifier.weight(1f)
                        )
                        DashboardChildSummaryCard(
                            state = state,
                            onOpenChild = { onNavigate(NexusMenu.CHILD_DEVELOPMENT) },
                            modifier = Modifier.weight(1f)
                        )
                        DashboardShoppingInventoryCard(
                            shopping = unpurchasedShopping.take(5),
                            lowStock = lowStockItems.take(4),
                            currencyCode = state.profile.currencyCode,
                            onOpenShopping = { onNavigate(NexusMenu.SHOPPING_LIST) },
                            onOpenInventory = { onNavigate(NexusMenu.HOUSE_INVENTORY) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        DashboardRecentActivityCard(
                            state = state,
                            onOpenTimeline = { onNavigate(NexusMenu.FAMILY_TIMELINE) },
                            modifier = Modifier.weight(1f)
                        )
                        DashboardGoalsHabitsCard(
                            state = state,
                            todayCheckDone = todayCheckDone,
                            onOpenHabits = { onNavigate(NexusMenu.HABIT_TRACKER) },
                            onOpenReport = { onNavigate(NexusMenu.FAMILY_REPORT) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    DashboardFinanceCard(
                        currencyCode = state.profile.currencyCode,
                        monthIncome = monthIncome,
                        monthExpense = monthExpense,
                        netBalance = netBalance,
                        savingsCount = state.savingsGoals.size,
                        installmentCount = state.installments.count { it.remainingLiabilityIdr > 0 },
                        onOpenFinance = { onNavigate(NexusMenu.FAMILY_FINANCE) }
                    )
                    DashboardChoresChecklistCard(
                        tasks = state.houseTasks.take(5),
                        dailyChecklist = todayCheckList,
                        quickCheckText = quickCheckText,
                        onQuickCheckTextChange = { quickCheckText = it },
                        onAddDailyCheck = {
                            if (quickCheckText.isNotBlank()) {
                                onAddDailyCheck(quickCheckText.trim())
                                quickCheckText = ""
                            }
                        },
                        onToggleHouseTask = onToggleHouseTask,
                        onToggleDailyCheck = onToggleDailyCheck,
                        onOpenHouse = { onNavigate(NexusMenu.HOUSE_MANAGEMENT) }
                    )
                    DashboardScheduleRemindersCard(
                        events = state.calendarEvents.take(4),
                        reminders = activeReminders.take(4),
                        onOpenCalendar = { onNavigate(NexusMenu.FAMILY_CALENDAR) },
                        onOpenReminders = { onNavigate(NexusMenu.SMART_REMINDER) }
                    )
                    DashboardChildSummaryCard(
                        state = state,
                        onOpenChild = { onNavigate(NexusMenu.CHILD_DEVELOPMENT) }
                    )
                    DashboardShoppingInventoryCard(
                        shopping = unpurchasedShopping.take(5),
                        lowStock = lowStockItems.take(4),
                        currencyCode = state.profile.currencyCode,
                        onOpenShopping = { onNavigate(NexusMenu.SHOPPING_LIST) },
                        onOpenInventory = { onNavigate(NexusMenu.HOUSE_INVENTORY) }
                    )
                    DashboardRecentActivityCard(
                        state = state,
                        onOpenTimeline = { onNavigate(NexusMenu.FAMILY_TIMELINE) }
                    )
                    DashboardGoalsHabitsCard(
                        state = state,
                        todayCheckDone = todayCheckDone,
                        onOpenHabits = { onNavigate(NexusMenu.HABIT_TRACKER) },
                        onOpenReport = { onNavigate(NexusMenu.FAMILY_REPORT) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatTile(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.09f)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
            Text(value, style = MaterialTheme.typography.titleLarge, fontFamily = JetBrainsMono, color = Color.White)
            Text(sub, style = MaterialTheme.typography.labelSmall, color = LocalNexusColors.current.sidebarActiveAccent, maxLines = 1)
        }
    }
}

@Composable
private fun DashboardFinanceCard(
    currencyCode: String,
    monthIncome: Long,
    monthExpense: Long,
    netBalance: Long,
    savingsCount: Int,
    installmentCount: Int,
    onOpenFinance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nexusColors = LocalNexusColors.current
    NexusCard(modifier = modifier, onClick = onOpenFinance) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = nexusColors.softBlueAccent)
                    Text("Ringkasan Keuangan", style = MaterialTheme.typography.titleMedium)
                }
                Text("Buka →", style = MaterialTheme.typography.labelMedium, color = nexusColors.softBlueAccent)
            }
            Column {
                Text("Saldo Bersih Keluarga", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    Formatters.formatCurrency(netBalance, currencyCode),
                    style = MaterialTheme.typography.headlineSmall,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Surface(
                    color = nexusColors.successContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Pemasukan Bln Ini", style = MaterialTheme.typography.labelSmall, color = nexusColors.success)
                        Text(
                            Formatters.formatCompactCurrency(monthIncome, currencyCode),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = JetBrainsMono,
                            color = nexusColors.success
                        )
                    }
                }
                Surface(
                    color = nexusColors.dangerContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Pengeluaran Bln Ini", style = MaterialTheme.typography.labelSmall, color = nexusColors.danger)
                        Text(
                            Formatters.formatCompactCurrency(monthExpense, currencyCode),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = JetBrainsMono,
                            color = nexusColors.danger
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NexusStatusChip("$savingsCount Target Tabungan", nexusColors.softBlueSurface, MaterialTheme.colorScheme.onPrimaryContainer)
                NexusStatusChip("$installmentCount Cicilan Aktif", nexusColors.subtleSurface, MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun DashboardChoresChecklistCard(
    tasks: List<HouseTaskEntity>,
    dailyChecklist: List<DailyChecklistEntity>,
    quickCheckText: String,
    onQuickCheckTextChange: (String) -> Unit,
    onAddDailyCheck: () -> Unit,
    onToggleHouseTask: (HouseTaskEntity) -> Unit,
    onToggleDailyCheck: (DailyChecklistEntity) -> Unit,
    onOpenHouse: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nexusColors = LocalNexusColors.current
    NexusCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Checklist, contentDescription = null, tint = nexusColors.softBlueAccent)
                    Text("Pekerjaan Rumah & Daily Checklist", style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = onOpenHouse) { Text("Semua") }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = quickCheckText,
                    onValueChange = onQuickCheckTextChange,
                    placeholder = { Text("Tambah checklist cepat hari ini...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("dashboard_quick_check_input"),
                    shape = RoundedCornerShape(12.dp)
                )
                FilledTonalIconButton(
                    onClick = onAddDailyCheck,
                    modifier = Modifier.size(48.dp).testTag("dashboard_quick_check_add")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Checklist")
                }
            }

            if (tasks.isEmpty() && dailyChecklist.isEmpty()) {
                Text(
                    "Belum ada tugas hari ini. Tambahkan checklist cepat di atas atau buat jadwal di House Management.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                dailyChecklist.take(3).forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onToggleDailyCheck(item) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = item.isChecked, onCheckedChange = { onToggleDailyCheck(item) })
                        Text(
                            item.title,
                            style = MaterialTheme.typography.bodyMedium,
                            textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                            modifier = Modifier.weight(1f)
                        )
                        NexusStatusChip("Harian", nexusColors.softBlueSurface, MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
                tasks.forEach { task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onToggleHouseTask(task) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = task.isCompleted, onCheckedChange = { onToggleHouseTask(task) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                task.title,
                                style = MaterialTheme.typography.bodyMedium,
                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${task.assignee.ifBlank { "Keluarga" }} • ${task.scheduledTime}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardScheduleRemindersCard(
    events: List<com.example.data.local.CalendarEventEntity>,
    reminders: List<com.example.data.local.SmartReminderEntity>,
    onOpenCalendar: () -> Unit,
    onOpenReminders: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nexusColors = LocalNexusColors.current
    NexusCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.EventNote, contentDescription = null, tint = nexusColors.softBlueAccent)
                    Text("Jadwal & Pengingat", style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = onOpenCalendar) { Text("Kalender") }
            }
            if (events.isEmpty() && reminders.isEmpty()) {
                Text(
                    "Belum ada agenda atau pengingat aktif.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(onClick = onOpenReminders) {
                    Text("Buat Pengingat")
                }
            } else {
                reminders.forEach { rem ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenReminders)
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = nexusColors.warning, modifier = Modifier.size(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rem.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${rem.category} • ${Formatters.formatDateTime(rem.triggerAtMillis)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                events.forEach { ev ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenCalendar)
                    ) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null, tint = nexusColors.softBlueAccent, modifier = Modifier.size(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ev.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${Formatters.formatDate(ev.dateMillis)} • ${ev.timeLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardChildSummaryCard(
    state: HomeNexusUiState,
    onOpenChild: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nexusColors = LocalNexusColors.current
    NexusCard(modifier = modifier, onClick = onOpenChild) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.ChildCare, contentDescription = null, tint = nexusColors.softBlueAccent)
                    Text("Perkembangan Anak", style = MaterialTheme.typography.titleMedium)
                }
                Text("Detail →", style = MaterialTheme.typography.labelMedium, color = nexusColors.softBlueAccent)
            }
            if (state.children.isEmpty()) {
                Text(
                    "Belum ada profil anak. Ketuk untuk menambahkan profil & pantau tumbuh kembang WHO.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                state.children.take(2).forEach { child ->
                    val latestGrowth = state.childGrowth.filter { it.childId == child.id }.maxByOrNull { it.measuredAtMillis }
                    val achieved = state.childMilestones.count { it.childId == child.id && it.isAchieved }
                    val totalM = state.childMilestones.count { it.childId == child.id }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = nexusColors.subtleSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(child.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(Formatters.calculateAgeLabel(child.birthDateMillis), style = MaterialTheme.typography.labelSmall, color = nexusColors.softBlueAccent)
                            }
                            Text(
                                if (latestGrowth != null) "BB ${latestGrowth.weightKg} kg • TB ${latestGrowth.heightCm} cm"
                                else "Belum ada catatan pengukuran",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                "Milestone tercapai: $achieved/$totalM",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardShoppingInventoryCard(
    shopping: List<com.example.data.local.ShoppingItemEntity>,
    lowStock: List<com.example.data.local.InventoryItemEntity>,
    currencyCode: String,
    onOpenShopping: () -> Unit,
    onOpenInventory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nexusColors = LocalNexusColors.current
    NexusCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = nexusColors.softBlueAccent)
                    Text("Belanja & Stok Rumah", style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = onOpenShopping) { Text("Belanja") }
            }
            if (lowStock.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = nexusColors.warningContainer,
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenInventory)
                ) {
                    Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WarningAmber, contentDescription = null, tint = nexusColors.warning, modifier = Modifier.size(18.dp))
                        Text(
                            "${lowStock.size} stok hampir habis: ${lowStock.joinToString { it.name }}",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (shopping.isEmpty()) {
                Text(
                    "Daftar belanja bersih! Semua kebutuhan sudah terpenuhi.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                shopping.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("• ${item.name} (${item.quantity.toInt()} ${item.unit})", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        Text(Formatters.formatCompactCurrency(item.estimatedPriceIdr, currencyCode), style = MaterialTheme.typography.labelSmall, fontFamily = JetBrainsMono)
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardRecentActivityCard(
    state: HomeNexusUiState,
    onOpenTimeline: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nexusColors = LocalNexusColors.current
    NexusCard(modifier = modifier, onClick = onOpenTimeline) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Timeline, contentDescription = null, tint = nexusColors.softBlueAccent)
                    Text("Aktivitas Terbaru Keluarga", style = MaterialTheme.typography.titleMedium)
                }
                Text("Timeline →", style = MaterialTheme.typography.labelMedium, color = nexusColors.softBlueAccent)
            }
            val recentChores = state.taskHistory.take(2)
            val recentMemories = state.timelineEvents.take(2)
            val recentChildActs = state.childActivities.take(2)
            if (recentChores.isEmpty() && recentMemories.isEmpty() && recentChildActs.isEmpty()) {
                Text(
                    "Aktivitas terbaru keluarga (tugas selesai, momen anak, catatan timeline) akan muncul otomatis di sini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                recentMemories.forEach { ev ->
                    Text("★ ${ev.title} (${Formatters.formatDate(ev.eventDateMillis)})", style = MaterialTheme.typography.bodySmall)
                }
                recentChildActs.forEach { act ->
                    Text("• ${act.activityType}: ${act.title}", style = MaterialTheme.typography.bodySmall)
                }
                recentChores.forEach { h ->
                    Text("✓ ${h.taskTitle} oleh ${h.completedBy}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun DashboardGoalsHabitsCard(
    state: HomeNexusUiState,
    todayCheckDone: Int,
    onOpenHabits: () -> Unit,
    onOpenReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nexusColors = LocalNexusColors.current
    NexusCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = nexusColors.softBlueAccent)
                    Text("Goals, Habit & Pencapaian", style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = onOpenHabits) { Text("Kelola") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NexusStatusChip("${state.habits.size} Habit Aktif", nexusColors.softBlueSurface, MaterialTheme.colorScheme.onPrimaryContainer)
                NexusStatusChip("${state.achievements.size} Lencana", nexusColors.successContainer, nexusColors.success)
                NexusStatusChip("$todayCheckDone Checklist", nexusColors.subtleSurface, MaterialTheme.colorScheme.onSurface)
            }
            if (state.familyGoals.isEmpty()) {
                Text(
                    "Tetapkan Family Goals & ikuti konsistensi kebiasaan positif keluarga setiap hari.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                state.familyGoals.take(2).forEach { goal ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(goal.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                            Text("${goal.progressPercent}%", style = MaterialTheme.typography.labelSmall, fontFamily = JetBrainsMono)
                        }
                        LinearProgressIndicator(
                            progress = { (goal.progressPercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                        )
                    }
                }
            }
            OutlinedButton(onClick = onOpenReport, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Assessment, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Lihat Laporan Keluarga & Ekspor PDF/CSV")
            }
        }
    }
}
