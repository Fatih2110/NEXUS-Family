package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.ui.components.PhotoPickerField
import com.example.util.Formatters
import com.example.util.MilestoneTemplates
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChildProfileDialog(
    initial: ChildProfileEntity?,
    onDismiss: () -> Unit,
    onSave: (ChildProfileEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var birthStr by remember {
        mutableStateOf(
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(initial?.birthDateMillis ?: System.currentTimeMillis()))
        )
    }
    var gender by remember { mutableStateOf(initial?.gender ?: "L") }
    var photoPath by remember { mutableStateOf(initial?.photoUri) }
    var notes by remember { mutableStateOf(initial?.importantNotes ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Profil Anak" else "Edit Profil Anak") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Nama Lengkap Anak") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = birthStr,
                    onValueChange = { birthStr = it; errorMsg = null },
                    label = { Text("Tanggal Lahir (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = gender == "L", onClick = { gender = "L" }, label = { Text("Laki-laki") })
                    FilterChip(selected = gender == "P", onClick = { gender = "P" }, label = { Text("Perempuan") })
                }
                PhotoPickerField(
                    photoPath = photoPath,
                    onPhotoSelected = { photoPath = it },
                    label = "Foto Anak"
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan Penting (Alergi, Gol. Darah, dll.)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = Formatters.parseDateInput(birthStr)
                    if (name.isBlank()) {
                        errorMsg = "Nama anak wajib diisi."
                    } else if (parsed == null) {
                        errorMsg = "Format tanggal harus YYYY-MM-DD (mis. 2024-05-14)."
                    } else {
                        onSave(
                            ChildProfileEntity(
                                id = initial?.id ?: 0,
                                name = name.trim(),
                                photoUri = photoPath,
                                birthDateMillis = parsed,
                                gender = gender,
                                importantNotes = notes.trim()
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
fun GrowthInputDialog(
    childId: Long,
    onDismiss: () -> Unit,
    onSave: (ChildGrowthEntity) -> Unit
) {
    var dateStr by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())) }
    var weightStr by remember { mutableStateOf("") }
    var heightStr by remember { mutableStateOf("") }
    var headStr by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Catat Pengukuran Pertumbuhan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = dateStr,
                    onValueChange = { dateStr = it },
                    label = { Text("Tanggal Ukur (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weightStr,
                        onValueChange = { weightStr = it },
                        label = { Text("Berat (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = heightStr,
                        onValueChange = { heightStr = it },
                        label = { Text("Tinggi (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = headStr,
                    onValueChange = { headStr = it },
                    label = { Text("Lingkar Kepala (cm, opsional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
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
                    val w = weightStr.toDoubleOrNull() ?: 0.0
                    val h = heightStr.toDoubleOrNull() ?: 0.0
                    if (w > 0 && h > 0) {
                        onSave(
                            ChildGrowthEntity(
                                childId = childId,
                                measuredAtMillis = Formatters.parseDateInput(dateStr) ?: System.currentTimeMillis(),
                                weightKg = w,
                                heightCm = h,
                                headCircumferenceCm = headStr.toDoubleOrNull() ?: 0.0,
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

@Composable
fun MilestoneDialog(
    childId: Long,
    onDismiss: () -> Unit,
    onSave: (ChildMilestoneEntity) -> Unit
) {
    var domain by remember { mutableStateOf(MilestoneTemplates.domains.first()) }
    var ageBand by remember { mutableStateOf(MilestoneTemplates.ageBands.first()) }
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Milestone Perkembangan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Aspek Perkembangan", style = MaterialTheme.typography.labelSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MilestoneTemplates.domains) { d ->
                        FilterChip(selected = domain == d, onClick = { domain = d }, label = { Text(d) })
                    }
                }
                Text("Rentang Usia", style = MaterialTheme.typography.labelSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MilestoneTemplates.ageBands) { b ->
                        FilterChip(selected = ageBand == b, onClick = { ageBand = b }, label = { Text(b) })
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Deskripsi Milestone") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan Pencapaian (opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            ChildMilestoneEntity(
                                childId = childId,
                                domain = domain,
                                ageBandMonths = ageBand,
                                title = title.trim(),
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

@Composable
fun ChildActivityDialog(
    childId: Long,
    onDismiss: () -> Unit,
    onSave: (ChildActivityLogEntity) -> Unit
) {
    val types = listOf("Tidur", "Makan", "ASI/Susu", "MPASI", "Bermain", "Momen Penting")
    var type by remember { mutableStateOf(types.first()) }
    var title by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf("") }
    var photoPath by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Catat Aktivitas / Momen Anak") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(types) { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul (mis. MPASI Bubur Salmon / Tidur Siang)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = detail,
                    onValueChange = { detail = it },
                    label = { Text("Detail (Durasi / Volume / Menu / Reaksi)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                PhotoPickerField(
                    photoPath = photoPath,
                    onPhotoSelected = { photoPath = it },
                    label = "Tambah Foto Momen"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            ChildActivityLogEntity(
                                childId = childId,
                                activityType = type,
                                title = title.trim(),
                                detail = detail.trim(),
                                photoUri = photoPath,
                                timestamp = System.currentTimeMillis()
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
fun ChildHealthDialog(
    childId: Long,
    onDismiss: () -> Unit,
    onSave: (ChildHealthEntity) -> Unit
) {
    val types = listOf("Imunisasi", "Pemeriksaan", "Vitamin & Obat", "Catatan Kesehatan")
    var type by remember { mutableStateOf("Imunisasi") }
    var title by remember { mutableStateOf("") }
    var dateStr by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())) }
    var providerOrDose by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Catat Kesehatan / Imunisasi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(types) { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nama Vaksin / Pemeriksaan / Vitamin") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dateStr,
                    onValueChange = { dateStr = it },
                    label = { Text("Tanggal Jadwal (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = providerOrDose,
                    onValueChange = { providerOrDose = it },
                    label = { Text("Dosis / Klinik / Dokter") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan Orang Tua") },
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
                            ChildHealthEntity(
                                childId = childId,
                                recordType = type,
                                title = title.trim(),
                                scheduledDateMillis = Formatters.parseDateInput(dateStr) ?: System.currentTimeMillis(),
                                providerOrDose = providerOrDose.trim(),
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
