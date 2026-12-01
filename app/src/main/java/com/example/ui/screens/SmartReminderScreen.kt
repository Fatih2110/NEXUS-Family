package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.SmartReminderEntity
import com.example.ui.components.*
import com.example.ui.theme.LocalNexusColors
import com.example.util.Formatters
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val reminderCategories = listOf(
    "Tagihan", "Cicilan", "Pekerjaan Rumah", "Jadwal Anak", "Imunisasi", "Belanja", "Agenda Keluarga"
)

@Composable
fun SmartReminderScreen(
    reminders: List<SmartReminderEntity>,
    isExpandedTablet: Boolean,
    onUpsertReminder: (SmartReminderEntity) -> Unit,
    onDeleteReminder: (SmartReminderEntity) -> Unit,
    onSendTestNotification: () -> Unit
) {
    val context = LocalContext.current
    val nexusColors = LocalNexusColors.current
    var categoryFilter by remember { mutableStateOf("Semua") }
    var showDialog by remember { mutableStateOf(false) }
    var editingReminder by remember { mutableStateOf<SmartReminderEntity?>(null) }
    var deletingReminder by remember { mutableStateOf<SmartReminderEntity?>(null) }

    var hasNotifPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> hasNotifPermission = granted }

    val filtered = reminders.filter { categoryFilter == "Semua" || it.category == categoryFilter }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Surface(shape = RoundedCornerShape(14.dp), color = nexusColors.warningContainer, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Izinkan notifikasi Android agar Smart Reminder dapat mengirim pengingat tepat waktu.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                        Text("Izinkan")
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onSendTestNotification()
                    }
                },
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Uji Notifikasi Lokal")
            }
            Button(
                onClick = { editingReminder = null; showDialog = true },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("add_reminder_btn")
            ) {
                Icon(Icons.Default.AddAlert, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Buat Pengingat")
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FilterChip(selected = categoryFilter == "Semua", onClick = { categoryFilter = "Semua" }, label = { Text("Semua") }) }
            items(reminderCategories) { cat ->
                FilterChip(selected = categoryFilter == cat, onClick = { categoryFilter = cat }, label = { Text(cat) })
            }
        }

        if (filtered.isEmpty()) {
            NexusEmptyState(
                icon = Icons.Default.NotificationsActive,
                title = "Belum Ada Pengingat Pintar",
                description = "Jadwalkan notifikasi lokal untuk tagihan, cicilan, pekerjaan rumah, jadwal anak, imunisasi, dan belanja.",
                actionLabel = "Buat Pengingat",
                onAction = { editingReminder = null; showDialog = true }
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                val cols = if (isExpandedTablet) 2 else 1
                items(filtered.chunked(cols)) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { rem ->
                            NexusCard(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Checkbox(
                                        checked = rem.isCompleted,
                                        onCheckedChange = { onUpsertReminder(rem.copy(isCompleted = !rem.isCompleted)) }
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            rem.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            textDecoration = if (rem.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            NexusStatusChip(rem.category, nexusColors.softBlueSurface, MaterialTheme.colorScheme.onPrimaryContainer)
                                            NexusStatusChip(rem.repeatRule, nexusColors.subtleSurface, MaterialTheme.colorScheme.onSurface)
                                        }
                                        Text(Formatters.formatDateTime(rem.triggerAtMillis), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Switch(
                                        checked = rem.isEnabled,
                                        onCheckedChange = { onUpsertReminder(rem.copy(isEnabled = it)) }
                                    )
                                    IconButton(onClick = { editingReminder = rem; showDialog = true }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                                    }
                                    IconButton(onClick = { deletingReminder = rem }) {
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

    if (showDialog) {
        ReminderDialog(
            initial = editingReminder,
            onDismiss = { showDialog = false },
            onSave = {
                onUpsertReminder(it)
                showDialog = false
            }
        )
    }

    if (deletingReminder != null) {
        ConfirmDeleteDialog(
            title = "Hapus Pengingat?",
            message = "Pengingat '${deletingReminder!!.title}' akan dihapus dan jadwal notifikasinya dibatalkan.",
            onConfirm = {
                onDeleteReminder(deletingReminder!!)
                deletingReminder = null
            },
            onDismiss = { deletingReminder = null }
        )
    }
}

@Composable
private fun ReminderDialog(
    initial: SmartReminderEntity?,
    onDismiss: () -> Unit,
    onSave: (SmartReminderEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: reminderCategories.first()) }
    var dateTimeStr by remember {
        mutableStateOf(
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(
                Date(initial?.triggerAtMillis ?: (System.currentTimeMillis() + 3600_000L))
            )
        )
    }
    var repeatRule by remember { mutableStateOf(initial?.repeatRule ?: "Sekali") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Buat Pengingat Pintar" else "Edit Pengingat") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul Pengingat") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(reminderCategories) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                OutlinedTextField(
                    value = dateTimeStr,
                    onValueChange = { dateTimeStr = it },
                    label = { Text("Waktu (YYYY-MM-DD HH:mm)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Sekali", "Harian", "Mingguan", "Bulanan").forEach { r ->
                        FilterChip(selected = repeatRule == r, onClick = { repeatRule = r }, label = { Text(r) })
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val parsedTime = try {
                            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).parse(dateTimeStr.trim())?.time
                        } catch (_: Exception) { null } ?: (System.currentTimeMillis() + 3600_000L)
                        onSave(
                            SmartReminderEntity(
                                id = initial?.id ?: 0,
                                title = title.trim(),
                                category = category,
                                triggerAtMillis = parsedTime,
                                repeatRule = repeatRule,
                                isEnabled = initial?.isEnabled ?: true,
                                isCompleted = initial?.isCompleted ?: false,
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
