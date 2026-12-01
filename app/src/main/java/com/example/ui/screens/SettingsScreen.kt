package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.FamilyMemberEntity
import com.example.data.local.FamilyProfileEntity
import com.example.ui.components.*
import com.example.ui.navigation.NexusMenu
import com.example.ui.theme.LocalNexusColors
import com.example.util.Formatters
import com.example.viewmodel.HomeNexusUiState

@Composable
fun SettingsScreen(
    state: HomeNexusUiState,
    isExpandedTablet: Boolean,
    onUpdateProfile: (FamilyProfileEntity) -> Unit,
    onUpsertMember: (FamilyMemberEntity) -> Unit,
    onDeleteMember: (FamilyMemberEntity) -> Unit,
    onNavigateToChild: () -> Unit,
    onExportBackupJson: (Uri) -> Unit,
    onRestoreBackupJson: (Uri) -> Unit,
    onExportRawDb: (Uri) -> Unit,
    onResetAllData: () -> Unit
) {
    val nexusColors = LocalNexusColors.current
    val profile = state.profile

    var familyName by remember(profile.familyName) { mutableStateOf(profile.familyName) }
    var city by remember(profile.city) { mutableStateOf(profile.city) }
    var currency by remember(profile.currencyCode) { mutableStateOf(profile.currencyCode) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showMemberDialog by remember { mutableStateOf(false) }
    var pendingRestoreUri by remember { mutableStateOf<Uri?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val backupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(onExportBackupJson) }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) pendingRestoreUri = uri }

    val rawDbLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri -> uri?.let(onExportRawDb) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile & Currency
        item {
            NexusCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Profil Keluarga & Preferensi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = familyName,
                            onValueChange = { familyName = it },
                            label = { Text("Nama Keluarga") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("Kota (Cuaca)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text("Mata Uang", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("IDR", "USD", "SGD", "MYR").forEach { code ->
                            FilterChip(selected = currency == code, onClick = { currency = code }, label = { Text(code) })
                        }
                    }
                    Button(
                        onClick = {
                            onUpdateProfile(
                                profile.copy(
                                    familyName = familyName.trim(),
                                    city = city.trim().ifBlank { "Jakarta" },
                                    currencyCode = currency
                                )
                            )
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("Simpan Profil Keluarga")
                    }
                }
            }
        }

        // Members & Children
        item {
            NexusCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Anggota Keluarga & Profil Anak", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onNavigateToChild) { Text("Kelola Profil Anak (${state.children.size})") }
                            Button(onClick = { showMemberDialog = true }) { Text("+ Anggota") }
                        }
                    }
                    if (state.members.isEmpty()) {
                        Text("Belum ada anggota keluarga ditambahkan.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        state.members.forEach { m ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${m.name} (${m.role})", style = MaterialTheme.typography.bodyMedium)
                                IconButton(onClick = { onDeleteMember(m) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus anggota", tint = nexusColors.danger)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Appearance, Security & Notifications
        item {
            NexusCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Tampilan, Keamanan & Notifikasi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dark Mode", style = MaterialTheme.typography.bodyLarge)
                            Text("Tema gelap navy elegan untuk kenyamanan mata di malam hari", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = profile.darkMode,
                            onCheckedChange = { onUpdateProfile(profile.copy(darkMode = it)) },
                            modifier = Modifier.testTag("settings_dark_mode_switch")
                        )
                    }
                    HorizontalDivider(color = nexusColors.cardBorder)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("PIN Keamanan Aplikasi", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                if (profile.pinHash.isNotEmpty()) "PIN aktif (melindungi privasi data keluarga)" else "Belum diatur",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { showPinDialog = true }) {
                                Text(if (profile.pinHash.isNotEmpty()) "Ubah PIN" else "Atur PIN")
                            }
                            if (profile.pinHash.isNotEmpty()) {
                                TextButton(onClick = { onUpdateProfile(profile.copy(pinHash = "", lockFinancePage = false)) }) {
                                    Text("Nonaktifkan", color = nexusColors.danger)
                                }
                            }
                        }
                    }
                    if (profile.pinHash.isNotEmpty()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Kunci Khusus Halaman Keuangan", style = MaterialTheme.typography.bodyLarge)
                                Text("Wajibkan PIN setiap membuka menu Family Finance", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = profile.lockFinancePage,
                                onCheckedChange = { onUpdateProfile(profile.copy(lockFinancePage = it)) }
                            )
                        }
                    }
                    HorizontalDivider(color = nexusColors.cardBorder)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Notifikasi Pengingat Lokal", style = MaterialTheme.typography.bodyLarge)
                            Text("Jadwalkan pengingat di perangkat tanpa server eksternal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = profile.notificationsEnabled,
                            onCheckedChange = { onUpdateProfile(profile.copy(notificationsEnabled = it)) }
                        )
                    }
                }
            }
        }

        // Backup, Restore & Database Export
        item {
            NexusCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Backup, Restore & Database Lokal SQLite", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Seluruh data tersimpan permanen secara lokal di SQLite perangkat Anda dan tidak dikirim ke server eksternal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { backupLauncher.launch("HomeNexus_Backup_${Formatters.dateKey()}.json") },
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("backup_json_btn")
                        ) {
                            Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Backup Data (JSON)")
                        }
                        OutlinedButton(
                            onClick = { restoreLauncher.launch(arrayOf("application/json")) },
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("restore_json_btn")
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Restore Data")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { rawDbLauncher.launch("home_nexus_${Formatters.dateKey()}.db") },
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.Storage, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ekspor Database (.db)")
                        }
                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = nexusColors.danger),
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Reset Semua Data")
                        }
                    }
                }
            }
        }

        // App Info
        item {
            NexusCard(modifier = Modifier.fillMaxWidth()) {
                Text("HOME NEXUS — FAMILY LIFE MANAGER", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("ONE HOME. ONE FAMILY. ONE CONNECTED LIFE.", style = MaterialTheme.typography.labelSmall, color = nexusColors.softBlueAccent)
                Spacer(Modifier.height(4.dp))
                Text("Versi 1.0 • Penyimpanan Permanen Room SQLite • Offline-First", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    if (showPinDialog) {
        SetPinDialog(
            onDismiss = { showPinDialog = false },
            onSave = { newPin ->
                onUpdateProfile(profile.copy(pinHash = Formatters.sha256(newPin)))
                showPinDialog = false
            }
        )
    }

    if (showMemberDialog) {
        AddMemberDialog(
            onDismiss = { showMemberDialog = false },
            onSave = {
                onUpsertMember(it)
                showMemberDialog = false
            }
        )
    }

    if (pendingRestoreUri != null) {
        AlertDialog(
            onDismissRequest = { pendingRestoreUri = null },
            title = { Text("Pulihkan Data dari Backup?") },
            text = { Text("Data saat ini akan digantikan oleh isi file backup JSON yang Anda pilih. Pastikan file berasal dari Home Nexus.") },
            confirmButton = {
                Button(onClick = {
                    onRestoreBackupJson(pendingRestoreUri!!)
                    pendingRestoreUri = null
                }) { Text("Pulihkan") }
            },
            dismissButton = { TextButton(onClick = { pendingRestoreUri = null }) { Text("Batal") } }
        )
    }

    if (showResetConfirm) {
        ConfirmDeleteDialog(
            title = "Reset Seluruh Data?",
            message = "Semua data keluarga, transaksi, anak, tabungan, catatan, dan jadwal akan dihapus permanen. Lakukan Backup JSON terlebih dahulu jika perlu.",
            onConfirm = {
                onResetAllData()
                showResetConfirm = false
            },
            onDismiss = { showResetConfirm = false }
        )
    }
}

@Composable
private fun SetPinDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Atur PIN Keamanan (4-6 Digit)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) { pin = it; err = null } },
                    label = { Text("PIN Baru") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) { confirm = it; err = null } },
                    label = { Text("Ulangi PIN") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(onClick = {
                when {
                    pin.length < 4 -> err = "PIN minimal 4 digit."
                    pin != confirm -> err = "Konfirmasi PIN tidak cocok."
                    else -> onSave(pin)
                }
            }) { Text("Simpan PIN") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun AddMemberDialog(onDismiss: () -> Unit, onSave: (FamilyMemberEntity) -> Unit) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Ayah") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Anggota Keluarga") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Anggota") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Ayah", "Ibu", "Anak", "Lainnya").forEach { r ->
                        FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r) })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) onSave(FamilyMemberEntity(name = name.trim(), role = role))
            }) { Text("Tambah") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
