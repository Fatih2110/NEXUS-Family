package com.example.ui.screens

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.FamilyMemberEntity
import com.example.data.local.HouseTaskEntity
import com.example.data.local.TaskHistoryEntity
import com.example.ui.components.*
import com.example.ui.theme.LocalNexusColors
import com.example.util.Formatters

private val houseCategories = listOf(
    "Menyapu & Mengepel",
    "Mencuci",
    "Memasak",
    "Membersihkan Kamar",
    "Membersihkan Kamar Mandi",
    "Membersihkan Dapur",
    "Membuang Sampah",
    "Perawatan Kendaraan",
    "Lainnya"
)

private val houseFrequencies = listOf("Semua", "Harian", "Mingguan", "Bulanan")

@Composable
fun HouseManagementScreen(
    tasks: List<HouseTaskEntity>,
    history: List<TaskHistoryEntity>,
    members: List<FamilyMemberEntity>,
    isExpandedTablet: Boolean,
    onUpsertTask: (HouseTaskEntity) -> Unit,
    onToggleTask: (HouseTaskEntity, String) -> Unit,
    onDeleteTask: (HouseTaskEntity) -> Unit
) {
    val nexusColors = LocalNexusColors.current
    var selectedFrequency by remember { mutableStateOf("Semua") }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }
    var showHistoryTab by remember { mutableStateOf(false) }

    var editingTask by remember { mutableStateOf<HouseTaskEntity?>(null) }
    var showTaskDialog by remember { mutableStateOf(false) }
    var deletingTask by remember { mutableStateOf<HouseTaskEntity?>(null) }

    val filteredTasks = remember(tasks, selectedFrequency, selectedCategory, searchQuery) {
        tasks.filter { task ->
            (selectedFrequency == "Semua" || task.frequency == selectedFrequency) &&
                (selectedCategory == "Semua" || task.category == selectedCategory) &&
                (searchQuery.isBlank() || task.title.contains(searchQuery, true) || task.assignee.contains(searchQuery, true))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Action Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !showHistoryTab,
                    onClick = { showHistoryTab = false },
                    label = { Text("Daftar & Jadwal (${tasks.size})") },
                    leadingIcon = { Icon(Icons.Default.Checklist, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = showHistoryTab,
                    onClick = { showHistoryTab = true },
                    label = { Text("Riwayat (${history.size})") },
                    leadingIcon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }
            Button(
                onClick = { editingTask = null; showTaskDialog = true },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("add_house_task_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Tambah Tugas")
            }
        }

        if (!showHistoryTab) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NexusSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Cari tugas atau penanggung jawab...",
                    modifier = Modifier.weight(1f)
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(houseFrequencies) { freq ->
                    FilterChip(
                        selected = selectedFrequency == freq,
                        onClick = { selectedFrequency = freq },
                        label = { Text(freq) }
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == "Semua",
                        onClick = { selectedCategory = "Semua" },
                        label = { Text("Semua Kategori") }
                    )
                }
                items(houseCategories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }

            if (filteredTasks.isEmpty()) {
                NexusEmptyState(
                    icon = Icons.Default.CleaningServices,
                    title = "Belum Ada Jadwal Pekerjaan Rumah",
                    description = "Tambahkan jadwal menyapu, mencuci, memasak, kebersihan kamar mandi, dapur, sampah, atau perawatan kendaraan.",
                    actionLabel = "Buat Tugas Rumah",
                    onAction = { editingTask = null; showTaskDialog = true }
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    val chunkSize = if (isExpandedTablet) 2 else 1
                    val rows = filteredTasks.chunked(chunkSize)
                    items(rows) { rowTasks ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowTasks.forEach { task ->
                                NexusCard(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Checkbox(
                                            checked = task.isCompleted,
                                            onCheckedChange = {
                                                onToggleTask(task, task.assignee.ifBlank { "Keluarga" })
                                            },
                                            modifier = Modifier.testTag("toggle_task_${task.id}")
                                        )
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = task.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                NexusStatusChip(task.category, nexusColors.softBlueSurface, MaterialTheme.colorScheme.onPrimaryContainer)
                                                NexusStatusChip(task.frequency, nexusColors.subtleSurface, MaterialTheme.colorScheme.onSurface)
                                            }
                                            Text(
                                                text = "PJ: ${task.assignee.ifBlank { "Semua" }} • Jam ${task.scheduledTime}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { editingTask = task; showTaskDialog = true }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit Tugas")
                                        }
                                        IconButton(onClick = { deletingTask = task }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus Tugas", tint = nexusColors.danger)
                                        }
                                    }
                                }
                            }
                            if (rowTasks.size < chunkSize) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        } else {
            if (history.isEmpty()) {
                NexusEmptyState(
                    icon = Icons.Default.History,
                    title = "Belum Ada Riwayat Pekerjaan",
                    description = "Setiap pekerjaan rumah yang dicentang selesai akan tercatat di sini beserta penanggung jawab dan waktunya."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(history, key = { it.id }) { item ->
                        NexusCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(item.taskTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text("${item.category} • Diselesaikan oleh ${item.completedBy}", style = MaterialTheme.typography.bodySmall)
                                }
                                Text(
                                    Formatters.formatDateTime(item.completedAt),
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

    if (showTaskDialog) {
        HouseTaskDialog(
            initial = editingTask,
            members = members,
            onDismiss = { showTaskDialog = false },
            onSave = { task ->
                onUpsertTask(task)
                showTaskDialog = false
            }
        )
    }

    if (deletingTask != null) {
        ConfirmDeleteDialog(
            title = "Hapus Tugas Rumah?",
            message = "Tugas '${deletingTask!!.title}' akan dihapus permanen dari jadwal.",
            onConfirm = {
                onDeleteTask(deletingTask!!)
                deletingTask = null
            },
            onDismiss = { deletingTask = null }
        )
    }
}

@Composable
private fun HouseTaskDialog(
    initial: HouseTaskEntity?,
    members: List<FamilyMemberEntity>,
    onDismiss: () -> Unit,
    onSave: (HouseTaskEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: houseCategories.first()) }
    var frequency by remember { mutableStateOf(initial?.frequency ?: "Harian") }
    var assignee by remember { mutableStateOf(initial?.assignee ?: members.firstOrNull()?.name ?: "") }
    var time by remember { mutableStateOf(initial?.scheduledTime ?: "08:00") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Tugas Rumah" else "Edit Tugas Rumah") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nama Pekerjaan (mis. Menyapu Ruang Tamu)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Kategori", style = MaterialTheme.typography.labelSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(houseCategories) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                category = cat
                                if (title.isBlank()) title = cat
                            },
                            label = { Text(cat) }
                        )
                    }
                }
                Text("Frekuensi Jadwal", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Harian", "Mingguan", "Bulanan").forEach { freq ->
                        FilterChip(
                            selected = frequency == freq,
                            onClick = { frequency = freq },
                            label = { Text(freq) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = assignee,
                        onValueChange = { assignee = it },
                        label = { Text("Penanggung Jawab") },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("Jam") },
                        singleLine = true,
                        modifier = Modifier.weight(0.7f)
                    )
                }
                if (members.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(members) { m ->
                            AssistChip(onClick = { assignee = m.name }, label = { Text(m.name) })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            (initial ?: HouseTaskEntity(title = "", category = category, frequency = frequency, assignee = assignee)).copy(
                                title = title.trim(),
                                category = category,
                                frequency = frequency,
                                assignee = assignee.trim().ifBlank { "Keluarga" },
                                scheduledTime = time.trim().ifBlank { "08:00" }
                            )
                        )
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
