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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.FamilyNoteEntity
import com.example.ui.components.*
import com.example.ui.theme.LocalNexusColors
import com.example.util.Formatters
import java.io.File

private val noteCategories = listOf(
    "Catatan Keluarga", "Perkembangan Anak", "Ide Kegiatan", "Rencana Keluarga"
)

@Composable
fun FamilyNotesScreen(
    notes: List<FamilyNoteEntity>,
    isExpandedTablet: Boolean,
    onUpsertNote: (FamilyNoteEntity) -> Unit,
    onDeleteNote: (FamilyNoteEntity) -> Unit
) {
    val nexusColors = LocalNexusColors.current
    var searchQuery by remember { mutableStateOf("") }
    var categoryFilter by remember { mutableStateOf("Semua") }
    var showDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<FamilyNoteEntity?>(null) }
    var deletingNote by remember { mutableStateOf<FamilyNoteEntity?>(null) }

    val filtered = remember(notes, searchQuery, categoryFilter) {
        notes.filter { n ->
            (categoryFilter == "Semua" || n.category == categoryFilter) &&
                (searchQuery.isBlank() || n.title.contains(searchQuery, true) || n.content.contains(searchQuery, true))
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
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NexusSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Cari catatan, ide kegiatan, atau rencana keluarga...",
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { editingNote = null; showDialog = true },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("add_note_btn")
            ) {
                Icon(Icons.Default.NoteAdd, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Tambah Catatan")
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FilterChip(selected = categoryFilter == "Semua", onClick = { categoryFilter = "Semua" }, label = { Text("Semua") }) }
            items(noteCategories) { cat ->
                FilterChip(selected = categoryFilter == cat, onClick = { categoryFilter = cat }, label = { Text(cat) })
            }
        }

        if (filtered.isEmpty()) {
            NexusEmptyState(
                icon = Icons.Default.Description,
                title = "Belum Ada Catatan Keluarga",
                description = "Simpan catatan penting, ide kegiatan akhir pekan, rencana liburan, dan dokumentasi foto.",
                actionLabel = "Tulis Catatan Pertama",
                onAction = { editingNote = null; showDialog = true }
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                val cols = if (isExpandedTablet) 2 else 1
                items(filtered.chunked(cols)) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { note ->
                            NexusCard(modifier = Modifier.weight(1f)) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        NexusStatusChip(note.category, nexusColors.softBlueSurface, MaterialTheme.colorScheme.onPrimaryContainer)
                                        Row {
                                            IconButton(onClick = { onUpsertNote(note.copy(isPinned = !note.isPinned)) }) {
                                                Icon(
                                                    Icons.Default.PushPin,
                                                    contentDescription = "Sematkan",
                                                    tint = if (note.isPinned) nexusColors.warning else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            IconButton(onClick = { editingNote = note; showDialog = true }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                                            }
                                            IconButton(onClick = { deletingNote = note }) {
                                                Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = nexusColors.danger)
                                            }
                                        }
                                    }
                                    if (!note.photoUri.isNullOrBlank()) {
                                        AsyncImage(
                                            model = File(note.photoUri),
                                            contentDescription = note.title,
                                            modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(12.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                    Text(note.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(note.content, style = MaterialTheme.typography.bodyMedium)
                                    Text("Diperbarui: ${Formatters.formatDateTime(note.updatedAt)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
        NoteDialog(
            initial = editingNote,
            onDismiss = { showDialog = false },
            onSave = {
                onUpsertNote(it)
                showDialog = false
            }
        )
    }

    if (deletingNote != null) {
        ConfirmDeleteDialog(
            title = "Hapus Catatan?",
            message = "Catatan '${deletingNote!!.title}' akan dihapus permanen.",
            onConfirm = {
                onDeleteNote(deletingNote!!)
                deletingNote = null
            },
            onDismiss = { deletingNote = null }
        )
    }
}

@Composable
private fun NoteDialog(
    initial: FamilyNoteEntity?,
    onDismiss: () -> Unit,
    onSave: (FamilyNoteEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var content by remember { mutableStateOf(initial?.content ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: noteCategories.first()) }
    var photoPath by remember { mutableStateOf(initial?.photoUri) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tulis Catatan Keluarga" else "Edit Catatan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul Catatan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(noteCategories) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Isi Catatan") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                PhotoPickerField(
                    photoPath = photoPath,
                    onPhotoSelected = { photoPath = it },
                    label = "Lampirkan Foto"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            FamilyNoteEntity(
                                id = initial?.id ?: 0,
                                title = title.trim(),
                                content = content.trim(),
                                category = category,
                                photoUri = photoPath,
                                isPinned = initial?.isPinned ?: false
                            )
                        )
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
