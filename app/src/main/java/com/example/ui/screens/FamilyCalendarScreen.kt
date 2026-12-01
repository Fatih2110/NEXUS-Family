package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.CalendarEventEntity
import com.example.data.local.ChildHealthEntity
import com.example.data.local.InstallmentEntity
import com.example.ui.components.*
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalNexusColors
import com.example.util.Formatters
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val calendarCategories = listOf(
    "Agenda Keluarga", "Jadwal Anak", "Imunisasi", "Belanja",
    "Pembayaran", "Pekerjaan Rumah", "Acara Keluarga", "Ulang Tahun"
)

@Composable
fun FamilyCalendarScreen(
    events: List<CalendarEventEntity>,
    childHealth: List<ChildHealthEntity>,
    installments: List<InstallmentEntity>,
    isExpandedTablet: Boolean,
    onUpsertEvent: (CalendarEventEntity) -> Unit,
    onDeleteEvent: (CalendarEventEntity) -> Unit
) {
    val nexusColors = LocalNexusColors.current
    var viewMode by remember { mutableStateOf("BULANAN") } // HARIAN, MINGGUAN, BULANAN
    var selectedDateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var currentMonthOffset by remember { mutableStateOf(0) }
    var showDialog by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<CalendarEventEntity?>(null) }
    var deletingEvent by remember { mutableStateOf<CalendarEventEntity?>(null) }

    val monthCal = remember(currentMonthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, currentMonthOffset)
        }
    }
    val selectedDayKey = Formatters.dateKey(selectedDateMillis)

    // Combine user calendar events with auto-derived immunization & installment due events for the selected month
    val derivedEvents = remember(childHealth, installments, currentMonthOffset) {
        val list = mutableListOf<CalendarEventEntity>()
        childHealth.filter { !it.isCompleted }.forEach { h ->
            list.add(
                CalendarEventEntity(
                    id = -1000L - h.id,
                    title = "Imunisasi/Kesehatan: ${h.title}",
                    category = "Imunisasi",
                    dateMillis = h.scheduledDateMillis,
                    timeLabel = "Jadwal",
                    notes = h.notes
                )
            )
        }
        installments.filter { it.remainingLiabilityIdr > 0 }.forEach { inst ->
            val c = (monthCal.clone() as Calendar).apply {
                val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
                set(Calendar.DAY_OF_MONTH, inst.dueDayOfMonth.coerceIn(1, maxDay))
            }
            list.add(
                CalendarEventEntity(
                    id = -2000L - inst.id,
                    title = "Jatuh Tempo: ${inst.name}",
                    category = "Pembayaran",
                    dateMillis = c.timeInMillis,
                    timeLabel = "Tgl ${inst.dueDayOfMonth}",
                    notes = "Cicilan bulanan"
                )
            )
        }
        list
    }

    val allEvents = remember(events, derivedEvents) {
        (events + derivedEvents).sortedBy { it.dateMillis }
    }

    val visibleEvents = remember(allEvents, viewMode, selectedDateMillis, selectedDayKey) {
        when (viewMode) {
            "HARIAN" -> allEvents.filter { Formatters.dateKey(it.dateMillis) == selectedDayKey }
            "MINGGUAN" -> {
                val cal = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
                val targetWeek = cal.get(Calendar.WEEK_OF_YEAR)
                val targetYear = cal.get(Calendar.YEAR)
                allEvents.filter {
                    val c = Calendar.getInstance().apply { timeInMillis = it.dateMillis }
                    c.get(Calendar.WEEK_OF_YEAR) == targetWeek && c.get(Calendar.YEAR) == targetYear
                }
            }
            else -> {
                val targetMonth = Formatters.monthKey(monthCal.timeInMillis)
                allEvents.filter { Formatters.monthKey(it.dateMillis) == targetMonth }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("HARIAN" to "Harian", "MINGGUAN" to "Mingguan", "BULANAN" to "Bulanan").forEach { (k, lbl) ->
                    FilterChip(selected = viewMode == k, onClick = { viewMode = k }, label = { Text(lbl) })
                }
            }
            Button(
                onClick = { editingEvent = null; showDialog = true },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("add_calendar_event_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Tambah Agenda")
            }
        }

        if (isExpandedTablet) {
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                MonthGridCard(
                    monthCal = monthCal,
                    selectedDayKey = selectedDayKey,
                    allEvents = allEvents,
                    onPrevMonth = { currentMonthOffset -= 1 },
                    onNextMonth = { currentMonthOffset += 1 },
                    onSelectDay = { selectedDateMillis = it },
                    modifier = Modifier.weight(1.05f)
                )
                EventListColumn(
                    viewMode = viewMode,
                    selectedDateMillis = selectedDateMillis,
                    events = visibleEvents,
                    onEdit = { editingEvent = it; showDialog = true },
                    onDelete = { deletingEvent = it },
                    onAdd = { editingEvent = null; showDialog = true },
                    modifier = Modifier.weight(0.95f).fillMaxHeight()
                )
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                item {
                    MonthGridCard(
                        monthCal = monthCal,
                        selectedDayKey = selectedDayKey,
                        allEvents = allEvents,
                        onPrevMonth = { currentMonthOffset -= 1 },
                        onNextMonth = { currentMonthOffset += 1 },
                        onSelectDay = { selectedDateMillis = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Text(
                        "Agenda (${viewMode.lowercase().replaceFirstChar { it.uppercase() }} • ${Formatters.formatDate(selectedDateMillis)})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                if (visibleEvents.isEmpty()) {
                    item {
                        NexusEmptyState(
                            icon = Icons.Default.CalendarMonth,
                            title = "Tidak Ada Agenda",
                            description = "Tambahkan acara keluarga, ulang tahun, jadwal anak, atau belanja.",
                            actionLabel = "Tambah Agenda",
                            onAction = { editingEvent = null; showDialog = true }
                        )
                    }
                } else {
                    items(visibleEvents, key = { it.id }) { ev ->
                        CalendarEventCard(
                            ev = ev,
                            onEdit = { editingEvent = ev; showDialog = true },
                            onDelete = { deletingEvent = ev }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        CalendarEventDialog(
            initial = editingEvent,
            defaultDateMillis = selectedDateMillis,
            onDismiss = { showDialog = false },
            onSave = {
                onUpsertEvent(it)
                showDialog = false
            }
        )
    }

    if (deletingEvent != null) {
        ConfirmDeleteDialog(
            title = "Hapus Agenda?",
            message = "Agenda '${deletingEvent!!.title}' akan dihapus dari kalender.",
            onConfirm = {
                onDeleteEvent(deletingEvent!!)
                deletingEvent = null
            },
            onDismiss = { deletingEvent = null }
        )
    }
}

@Composable
private fun MonthGridCard(
    monthCal: Calendar,
    selectedDayKey: String,
    allEvents: List<CalendarEventEntity>,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDay: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val nexusColors = LocalNexusColors.current
    val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = monthCal.get(Calendar.DAY_OF_WEEK) // 1=Sun..7=Sat
    val leadingBlanks = (firstDayOfWeek - Calendar.SUNDAY).coerceAtLeast(0)
    val eventKeys = remember(allEvents) { allEvents.map { Formatters.dateKey(it.dateMillis) }.toSet() }

    NexusCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevMonth) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Bulan sebelumnya")
            }
            Text(
                Formatters.monthLabel(Formatters.monthKey(monthCal.timeInMillis)),
                style = MaterialTheme.typography.titleLarge
            )
            IconButton(onClick = onNextMonth) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Bulan berikutnya")
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab").forEach { d ->
                Text(
                    d,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        val totalCells = leadingBlanks + daysInMonth
        val weeks = (totalCells + 6) / 7
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(weeks) { week ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(7) { dow ->
                        val cellIndex = week * 7 + dow
                        val dayNum = cellIndex - leadingBlanks + 1
                        if (dayNum in 1..daysInMonth) {
                            val cellCal = (monthCal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, dayNum) }
                            val cellKey = Formatters.dateKey(cellCal.timeInMillis)
                            val isSelected = cellKey == selectedDayKey
                            val hasEvent = eventKeys.contains(cellKey)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    .clickable { onSelectDay(cellCal.timeInMillis) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        "$dayNum",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontFamily = JetBrainsMono,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (hasEvent) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) Color.White else nexusColors.softBlueAccent)
                                        )
                                    }
                                }
                            }
                        } else {
                            Spacer(Modifier.weight(1f).height(48.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EventListColumn(
    viewMode: String,
    selectedDateMillis: Long,
    events: List<CalendarEventEntity>,
    onEdit: (CalendarEventEntity) -> Unit,
    onDelete: (CalendarEventEntity) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "Agenda (${viewMode.lowercase().replaceFirstChar { it.uppercase() }} • ${Formatters.formatDate(selectedDateMillis)})",
            style = MaterialTheme.typography.titleMedium
        )
        if (events.isEmpty()) {
            NexusEmptyState(
                icon = Icons.Default.EventAvailable,
                title = "Belum Ada Agenda di Periode Ini",
                description = "Tambahkan agenda keluarga, ulang tahun, jadwal anak, atau jadwal belanja.",
                actionLabel = "Tambah Agenda",
                onAction = onAdd
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(events, key = { it.id }) { ev ->
                    CalendarEventCard(ev, { onEdit(ev) }, { onDelete(ev) })
                }
            }
        }
    }
}

@Composable
private fun CalendarEventCard(
    ev: CalendarEventEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val nexusColors = LocalNexusColors.current
    val isDerived = ev.id < 0
    NexusCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NexusStatusChip(ev.category, nexusColors.softBlueSurface, MaterialTheme.colorScheme.onPrimaryContainer)
                    if (isDerived) {
                        NexusStatusChip("Otomatis", nexusColors.subtleSurface, MaterialTheme.colorScheme.onSurface)
                    }
                }
                Text(ev.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "${Formatters.formatDate(ev.dateMillis)} • ${ev.timeLabel}" +
                        if (ev.location.isNotBlank()) " • ${ev.location}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (ev.notes.isNotBlank()) Text(ev.notes, style = MaterialTheme.typography.bodySmall)
            }
            if (!isDerived) {
                Row {
                    IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit") }
                    IconButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = nexusColors.danger) }
                }
            }
        }
    }
}

@Composable
private fun CalendarEventDialog(
    initial: CalendarEventEntity?,
    defaultDateMillis: Long,
    onDismiss: () -> Unit,
    onSave: (CalendarEventEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: calendarCategories.first()) }
    var dateStr by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(initial?.dateMillis ?: defaultDateMillis)))
    }
    var timeLabel by remember { mutableStateOf(initial?.timeLabel ?: "09:00") }
    var location by remember { mutableStateOf(initial?.location ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Agenda Kalender" else "Edit Agenda Kalender") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul Agenda") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(calendarCategories) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dateStr,
                        onValueChange = { dateStr = it },
                        label = { Text("Tanggal (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                    OutlinedTextField(
                        value = timeLabel,
                        onValueChange = { timeLabel = it },
                        label = { Text("Jam") },
                        singleLine = true,
                        modifier = Modifier.weight(0.7f)
                    )
                }
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Lokasi (opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            CalendarEventEntity(
                                id = initial?.id ?: 0,
                                title = title.trim(),
                                category = category,
                                dateMillis = Formatters.parseDateInput(dateStr) ?: defaultDateMillis,
                                timeLabel = timeLabel.trim().ifBlank { "09:00" },
                                location = location.trim(),
                                notes = notes.trim()
                            )
                        )
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
