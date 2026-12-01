package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.ui.components.*
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalNexusColors
import com.example.util.Formatters
import java.util.Calendar

private val habitCategories = listOf(
    "Minum air", "Olahraga", "Membaca", "Membersihkan rumah", "Aktivitas bersama anak", "Kebiasaan positif lainnya"
)

@Composable
fun HabitTrackerScreen(
    habits: List<HabitEntity>,
    habitLogs: List<HabitLogEntity>,
    goals: List<FamilyGoalEntity>,
    achievements: List<AchievementEntity>,
    reviews: List<MonthlyReviewEntity>,
    isExpandedTablet: Boolean,
    onUpsertHabit: (HabitEntity) -> Unit,
    onToggleHabitToday: (HabitEntity) -> Unit,
    onDeleteHabit: (HabitEntity) -> Unit,
    onUpsertGoal: (FamilyGoalEntity) -> Unit,
    onDeleteGoal: (FamilyGoalEntity) -> Unit,
    onUpsertReview: (MonthlyReviewEntity) -> Unit
) {
    val nexusColors = LocalNexusColors.current
    var activeTab by remember { mutableStateOf(0) } // 0: Habit Tracker, 1: Family Goals & Achievements, 2: Monthly Review
    var showHabitDialog by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<HabitEntity?>(null) }
    var deletingHabit by remember { mutableStateOf<HabitEntity?>(null) }

    var showGoalDialog by remember { mutableStateOf(false) }
    var deletingGoal by remember { mutableStateOf<FamilyGoalEntity?>(null) }

    val todayKey = Formatters.dateKey()
    val last7Days = remember {
        (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val key = Formatters.dateKey(cal.timeInMillis)
            val label = arrayOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")[cal.get(Calendar.DAY_OF_WEEK) - 1]
            key to label
        }
    }
    val dayCounts = remember(habitLogs, last7Days) {
        last7Days.map { (key, _) -> habitLogs.count { it.dateKey == key && it.completed } }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TabRow(selectedTabIndex = activeTab, containerColor = MaterialTheme.colorScheme.surface) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Habit Tracker") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Goals & Lencana") })
            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("Monthly Family Review") })
        }

        when (activeTab) {
            0 -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val doneToday = habits.count { h -> habitLogs.any { it.habitId == h.id && it.dateKey == todayKey && it.completed } }
                    NexusStatusChip("Hari Ini: $doneToday / ${habits.size} selesai", nexusColors.softBlueSurface, MaterialTheme.colorScheme.onPrimaryContainer)
                    Button(
                        onClick = { editingHabit = null; showHabitDialog = true },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("add_habit_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Tambah Kebiasaan")
                    }
                }

                NexusCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Konsistensi 7 Hari Terakhir", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    HabitConsistencyChart(
                        dayLabels = last7Days.map { it.second },
                        counts = dayCounts,
                        maxCount = maxOf(1, habits.size)
                    )
                }

                if (habits.isEmpty()) {
                    NexusEmptyState(
                        icon = Icons.Default.Favorite,
                        title = "Belum Ada Pelacak Kebiasaan",
                        description = "Bangun kebiasaan positif keluarga seperti minum air cukup, olahraga, membaca, dan aktivitas bersama anak.",
                        actionLabel = "Tambah Kebiasaan Pertama",
                        onAction = { editingHabit = null; showHabitDialog = true }
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        val cols = if (isExpandedTablet) 2 else 1
                        items(habits.chunked(cols)) { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                                row.forEach { habit ->
                                    val isDoneToday = habitLogs.any { it.habitId == habit.id && it.dateKey == todayKey && it.completed }
                                    NexusCard(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Checkbox(checked = isDoneToday, onCheckedChange = { onToggleHabitToday(habit) })
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Text(habit.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    NexusStatusChip(habit.category, nexusColors.softBlueSurface, MaterialTheme.colorScheme.onPrimaryContainer)
                                                    NexusStatusChip("Streak ${habit.currentStreak} (Best ${habit.bestStreak})", nexusColors.successContainer, nexusColors.success)
                                                }
                                            }
                                            IconButton(onClick = { editingHabit = habit; showHabitDialog = true }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                                            }
                                            IconButton(onClick = { deletingHabit = habit }) {
                                                Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = nexusColors.danger)
                                            }
                                        }
                                    }
                                }
                                if (row.size < cols) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            1 -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Family Goals & Pencapaian", style = MaterialTheme.typography.titleLarge)
                    Button(onClick = { showGoalDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Tambah Goal")
                    }
                }

                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                    if (goals.isEmpty()) {
                        item {
                            NexusEmptyState(
                                icon = Icons.Default.Flag,
                                title = "Belum Ada Family Goals",
                                description = "Tetapkan target bersama keluarga seperti membaca 12 buku/tahun atau liburan bebas gadget.",
                                actionLabel = "Buat Family Goal",
                                onAction = { showGoalDialog = true }
                            )
                        }
                    } else {
                        items(goals, key = { it.id }) { goal ->
                            NexusCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(goal.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            NexusStatusChip(goal.category, nexusColors.softBlueSurface, MaterialTheme.colorScheme.onPrimaryContainer)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("${goal.progressPercent}%", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold)
                                            IconButton(onClick = { deletingGoal = goal }) {
                                                Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = nexusColors.danger)
                                            }
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { (goal.progressPercent / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = {
                                            val next = (goal.progressPercent + 10).coerceAtMost(100)
                                            onUpsertGoal(goal.copy(progressPercent = next, isCompleted = next >= 100))
                                        }) { Text("+10% Progress") }
                                        if (!goal.isCompleted) {
                                            Button(onClick = { onUpsertGoal(goal.copy(progressPercent = 100, isCompleted = true)) }) {
                                                Text("Tandai Tercapai")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(6.dp))
                        Text("Family Achievements (${achievements.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    if (achievements.isEmpty()) {
                        item {
                            NexusCard(modifier = Modifier.fillMaxWidth()) {
                                Text("Lencana pencapaian terbuka otomatis saat keluarga menyelesaikan tugas rumah, mencatat keuangan, milestone anak, tabungan, dan kenangan.", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else {
                        items(achievements, key = { it.code }) { ach ->
                            NexusCard(modifier = Modifier.fillMaxWidth(), containerColor = nexusColors.successContainer) {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = nexusColors.success, modifier = Modifier.size(30.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ach.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(ach.description, style = MaterialTheme.typography.bodySmall)
                                        Text("Terbuka: ${Formatters.formatDate(ach.unlockedAtMillis)}", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                MonthlyReviewTab(
                    reviews = reviews,
                    onSaveReview = onUpsertReview,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showHabitDialog) {
        HabitDialog(
            initial = editingHabit,
            onDismiss = { showHabitDialog = false },
            onSave = {
                onUpsertHabit(it)
                showHabitDialog = false
            }
        )
    }

    if (deletingHabit != null) {
        ConfirmDeleteDialog(
            title = "Hapus Kebiasaan?",
            message = "Kebiasaan '${deletingHabit!!.name}' akan dihapus.",
            onConfirm = {
                onDeleteHabit(deletingHabit!!)
                deletingHabit = null
            },
            onDismiss = { deletingHabit = null }
        )
    }

    if (showGoalDialog) {
        FamilyGoalDialog(
            onDismiss = { showGoalDialog = false },
            onSave = {
                onUpsertGoal(it)
                showGoalDialog = false
            }
        )
    }

    if (deletingGoal != null) {
        ConfirmDeleteDialog(
            title = "Hapus Family Goal?",
            message = "Target '${deletingGoal!!.title}' akan dihapus.",
            onConfirm = {
                onDeleteGoal(deletingGoal!!)
                deletingGoal = null
            },
            onDismiss = { deletingGoal = null }
        )
    }
}

@Composable
private fun MonthlyReviewTab(
    reviews: List<MonthlyReviewEntity>,
    onSaveReview: (MonthlyReviewEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentMonthKey = Formatters.monthKey()
    val existing = reviews.find { it.monthKey == currentMonthKey }
    var highlights by remember(existing) { mutableStateOf(existing?.highlights ?: "") }
    var lessons by remember(existing) { mutableStateOf(existing?.lessonsLearned ?: "") }
    var nextFocus by remember(existing) { mutableStateOf(existing?.nextMonthFocus ?: "") }
    var rating by remember(existing) { mutableStateOf(existing?.rating ?: 5) }

    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            NexusCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Monthly Family Review — ${Formatters.monthLabel(currentMonthKey)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = highlights,
                        onValueChange = { highlights = it },
                        label = { Text("Momen Terbaik Bulan Ini") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = lessons,
                        onValueChange = { lessons = it },
                        label = { Text("Evaluasi & Pembelajaran Keluarga") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = nextFocus,
                        onValueChange = { nextFocus = it },
                        label = { Text("Fokus Bulan Depan") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Skor Kepuasan Bulan Ini:", style = MaterialTheme.typography.bodyMedium)
                        (1..5).forEach { star ->
                            IconButton(onClick = { rating = star }) {
                                Icon(
                                    imageVector = if (star <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "Rating $star",
                                    tint = LocalNexusColors.current.warning
                                )
                            }
                        }
                    }
                    Button(
                        onClick = {
                            onSaveReview(
                                MonthlyReviewEntity(
                                    monthKey = currentMonthKey,
                                    highlights = highlights.trim(),
                                    lessonsLearned = lessons.trim(),
                                    nextMonthFocus = nextFocus.trim(),
                                    rating = rating
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simpan Review Bulan Ini")
                    }
                }
            }
        }
        if (reviews.isNotEmpty()) {
            item { Text("Arsip Review Bulanan", style = MaterialTheme.typography.titleSmall) }
            items(reviews, key = { it.monthKey }) { rev ->
                NexusCard(modifier = Modifier.fillMaxWidth()) {
                    Text("${Formatters.monthLabel(rev.monthKey)} • ${rev.rating}/5 ★", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (rev.highlights.isNotBlank()) Text("Sorotan: ${rev.highlights}", style = MaterialTheme.typography.bodySmall)
                    if (rev.nextMonthFocus.isNotBlank()) Text("Fokus Berikutnya: ${rev.nextMonthFocus}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun HabitDialog(
    initial: HabitEntity?,
    onDismiss: () -> Unit,
    onSave: (HabitEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: habitCategories.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Kebiasaan" else "Edit Kebiasaan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Kebiasaan (mis. Minum 2L Air)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(habitCategories) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            HabitEntity(
                                id = initial?.id ?: 0,
                                name = name.trim(),
                                category = category,
                                currentStreak = initial?.currentStreak ?: 0,
                                bestStreak = initial?.bestStreak ?: 0
                            )
                        )
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun FamilyGoalDialog(
    onDismiss: () -> Unit,
    onSave: (FamilyGoalEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Keluarga") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Family Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Target Keluarga") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Keluarga", "Pendidikan", "Kesehatan", "Keuangan", "Rumah")) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(FamilyGoalEntity(title = title.trim(), category = category))
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
