package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.TimelineEventEntity
import com.example.ui.components.*
import com.example.ui.theme.LocalNexusColors
import com.example.util.Formatters
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val timelineCategories = listOf(
    "Foto Anak", "Momen Pertama", "Perkembangan Anak", "Acara Keluarga", "Perjalanan", "Pencapaian Penting"
)

@Composable
fun FamilyTimelineScreen(
    events: List<TimelineEventEntity>,
    onUpsertEvent: (TimelineEventEntity) -> Unit,
    onDeleteEvent: (TimelineEventEntity) -> Unit
) {
    val nexusColors = LocalNexusColors.current
    var categoryFilter by remember { mutableStateOf("Semua") }
    var showDialog by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<TimelineEventEntity?>(null) }
    var deletingEvent by remember { mutableStateOf<TimelineEventEntity?>(null) }

    val filtered = events.filter { categoryFilter == "Semua" || it.category == categoryFilter }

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
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                item { FilterChip(selected = categoryFilter == "Semua", onClick = { categoryFilter = "Semua" }, label = { Text("Semua (${events.size})") }) }
                items(timelineCategories) { cat ->
                    FilterChip(selected = categoryFilter == cat, onClick = { categoryFilter = cat }, label = { Text(cat) })
                }
            }
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = { editingEvent = null; showDialog = true },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("add_timeline_btn")
            ) {
                Icon(Icons.Default.AddAPhoto, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Abadikan Momen")
            }
        }

        if (filtered.isEmpty()) {
            NexusEmptyState(
                icon = Icons.Default.HistoryEdu,
                title = "Timeline Keluarga Masih Kosong",
                description = "Abadikan momen pertama anak, perjalanan liburan, acara keluarga, dan pencapaian penting sepanjang waktu.",
                actionLabel = "Tambah Momen Pertama",
                onAction = { editingEvent = null; showDialog = true }
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.id }) { ev ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(84.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(nexusColors.softBlueAccent)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                Formatters.formatDate(ev.eventDateMillis),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        NexusCard(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
                                if (!ev.photoUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = File(ev.photoUri),
                                        contentDescription = ev.title,
                                        modifier = Modifier.size(110.dp).clip(RoundedCornerShape(14.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            NexusStatusChip(ev.category, nexusColors.softBlueSurface, MaterialTheme.colorScheme.onPrimaryContainer)
                                            if (ev.memberName.isNotBlank()) {
                                                NexusStatusChip(ev.memberName, nexusColors.subtleSurface, MaterialTheme.colorScheme.onSurface)
                                            }
                                        }
                                        Row {
                                            IconButton(onClick = { editingEvent = ev; showDialog = true }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                                            }
                                            IconButton(onClick = { deletingEvent = ev }) {
                                                Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = nexusColors.danger)
                                            }
                                        }
                                    }
                                    Text(ev.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    if (ev.description.isNotBlank()) {
                                        Text(ev.description, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        TimelineDialog(
            initial = editingEvent,
            onDismiss = { showDialog = false },
            onSave = {
                onUpsertEvent(it)
                showDialog = false
            }
        )
    }

    if (deletingEvent != null) {
        ConfirmDeleteDialog(
            title = "Hapus Momen Timeline?",
            message = "Kenangan '${deletingEvent!!.title}' akan dihapus dari timeline keluarga.",
            onConfirm = {
                onDeleteEvent(deletingEvent!!)
                deletingEvent = null
            },
            onDismiss = { deletingEvent = null }
        )
    }
}

@Composable
private fun TimelineDialog(
    initial: TimelineEventEntity?,
    onDismiss: () -> Unit,
    onSave: (TimelineEventEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: timelineCategories.first()) }
    var dateStr by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(initial?.eventDateMillis ?: System.currentTimeMillis())))
    }
    var memberName by remember { mutableStateOf(initial?.memberName ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var photoPath by remember { mutableStateOf(initial?.photoUri) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Abadikan Momen Keluarga" else "Edit Momen") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul Momen (mis. Langkah Pertama)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(timelineCategories) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dateStr,
                        onValueChange = { dateStr = it },
                        label = { Text("Tanggal (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = memberName,
                        onValueChange = { memberName = it },
                        label = { Text("Anggota Terkait") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Cerita Momen") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                PhotoPickerField(
                    photoPath = photoPath,
                    onPhotoSelected = { photoPath = it },
                    label = "Pilih Foto Momen"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            TimelineEventEntity(
                                id = initial?.id ?: 0,
                                title = title.trim(),
                                category = category,
                                eventDateMillis = Formatters.parseDateInput(dateStr) ?: System.currentTimeMillis(),
                                description = description.trim(),
                                memberName = memberName.trim(),
                                photoUri = photoPath
                            )
                        )
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
