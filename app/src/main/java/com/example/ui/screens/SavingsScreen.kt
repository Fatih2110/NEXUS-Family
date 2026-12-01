package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.SavingsDepositEntity
import com.example.data.local.SavingsGoalEntity
import com.example.ui.components.*
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalNexusColors
import com.example.util.Formatters

private val savingsCategories = listOf(
    "Dana darurat", "Pendidikan anak", "Liburan", "Kendaraan", "Pembelian barang", "Target lainnya"
)

@Composable
fun SavingsScreen(
    goals: List<SavingsGoalEntity>,
    deposits: List<SavingsDepositEntity>,
    currencyCode: String,
    isExpandedTablet: Boolean,
    onUpsertGoal: (SavingsGoalEntity) -> Unit,
    onAddDeposit: (SavingsGoalEntity, Long, String) -> Unit,
    onDeleteGoal: (SavingsGoalEntity) -> Unit
) {
    val nexusColors = LocalNexusColors.current
    var showGoalDialog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var depositTarget by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var deletingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    val totalSaved = goals.sumOf { it.currentAmountIdr }
    val totalTarget = goals.sumOf { it.targetAmountIdr }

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
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NexusCard {
                    Text("Total Tabungan Terkumpul", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(Formatters.formatCurrency(totalSaved, currencyCode), style = MaterialTheme.typography.titleLarge, fontFamily = JetBrainsMono, color = nexusColors.success)
                }
                NexusCard {
                    Text("Total Target Keluarga", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(Formatters.formatCurrency(totalTarget, currencyCode), style = MaterialTheme.typography.titleLarge, fontFamily = JetBrainsMono)
                }
            }
            Button(
                onClick = { editingGoal = null; showGoalDialog = true },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("add_savings_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Tambah Target")
            }
        }

        if (goals.isEmpty()) {
            NexusEmptyState(
                icon = Icons.Default.Savings,
                title = "Belum Ada Target Tabungan",
                description = "Buat target Dana Darurat, Pendidikan Anak, Liburan, Kendaraan, atau Pembelian Barang dan pantau progresnya.",
                actionLabel = "Buat Target Tabungan",
                onAction = { editingGoal = null; showGoalDialog = true }
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                val cols = if (isExpandedTablet) 2 else 1
                items(goals.chunked(cols)) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { goal ->
                            val pct = if (goal.targetAmountIdr > 0) ((goal.currentAmountIdr.toDouble() / goal.targetAmountIdr) * 100).toInt().coerceIn(0, 100) else 0
                            val goalDeposits = deposits.filter { it.goalId == goal.id }.take(3)
                            NexusCard(modifier = Modifier.weight(1f)) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(goal.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            NexusStatusChip(goal.category, nexusColors.softBlueSurface, MaterialTheme.colorScheme.onPrimaryContainer)
                                        }
                                        Row {
                                            IconButton(onClick = { editingGoal = goal; showGoalDialog = true }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                                            }
                                            IconButton(onClick = { deletingGoal = goal }) {
                                                Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = nexusColors.danger)
                                            }
                                        }
                                    }

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(
                                            "${Formatters.formatCurrency(goal.currentAmountIdr, currencyCode)} / ${Formatters.formatCurrency(goal.targetAmountIdr, currencyCode)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontFamily = JetBrainsMono
                                        )
                                        Text("$pct%", style = MaterialTheme.typography.titleSmall, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = nexusColors.success)
                                    }

                                    LinearProgressIndicator(
                                        progress = { (pct / 100f).coerceIn(0f, 1f) },
                                        color = if (pct >= 100) nexusColors.success else nexusColors.softBlueAccent,
                                        modifier = Modifier.fillMaxWidth().height(9.dp).clip(CircleShape)
                                    )

                                    Button(
                                        onClick = { depositTarget = goal },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Default.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Tambah Setoran")
                                    }

                                    if (goalDeposits.isNotEmpty()) {
                                        HorizontalDivider(color = nexusColors.cardBorder)
                                        Text("Riwayat Setoran Terakhir:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        goalDeposits.forEach { d ->
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("${Formatters.formatDate(d.dateMillis)} ${if (d.note.isNotBlank()) "• ${d.note}" else ""}", style = MaterialTheme.typography.bodySmall)
                                                Text("+ ${Formatters.formatCompactCurrency(d.amountIdr, currencyCode)}", style = MaterialTheme.typography.labelSmall, fontFamily = JetBrainsMono, color = nexusColors.success)
                                            }
                                        }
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

    if (showGoalDialog) {
        SavingsGoalDialog(
            initial = editingGoal,
            onDismiss = { showGoalDialog = false },
            onSave = {
                onUpsertGoal(it)
                showGoalDialog = false
            }
        )
    }

    if (depositTarget != null) {
        DepositDialog(
            goal = depositTarget!!,
            onDismiss = { depositTarget = null },
            onSave = { amt, note ->
                onAddDeposit(depositTarget!!, amt, note)
                depositTarget = null
            }
        )
    }

    if (deletingGoal != null) {
        ConfirmDeleteDialog(
            title = "Hapus Target Tabungan?",
            message = "Target '${deletingGoal!!.name}' akan dihapus.",
            onConfirm = {
                onDeleteGoal(deletingGoal!!)
                deletingGoal = null
            },
            onDismiss = { deletingGoal = null }
        )
    }
}

@Composable
private fun SavingsGoalDialog(
    initial: SavingsGoalEntity?,
    onDismiss: () -> Unit,
    onSave: (SavingsGoalEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: savingsCategories.first()) }
    var targetStr by remember { mutableStateOf(initial?.targetAmountIdr?.toString() ?: "") }
    var currentStr by remember { mutableStateOf(initial?.currentAmountIdr?.toString() ?: "0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Buat Target Tabungan" else "Edit Target Tabungan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Target (mis. Dana Darurat 6 Bulan)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(savingsCategories) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                OutlinedTextField(
                    value = targetStr,
                    onValueChange = { targetStr = it.filter(Char::isDigit) },
                    label = { Text("Target Nominal") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = currentStr,
                    onValueChange = { currentStr = it.filter(Char::isDigit) },
                    label = { Text("Saldo Awal Terkumpul") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = targetStr.toLongOrNull() ?: 0L
                    if (name.isNotBlank() && target > 0) {
                        onSave(
                            SavingsGoalEntity(
                                id = initial?.id ?: 0,
                                name = name.trim(),
                                category = category,
                                targetAmountIdr = target,
                                currentAmountIdr = currentStr.toLongOrNull() ?: 0L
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
private fun DepositDialog(
    goal: SavingsGoalEntity,
    onDismiss: () -> Unit,
    onSave: (Long, String) -> Unit
) {
    var amountStr by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Setoran — ${goal.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it.filter(Char::isDigit) },
                    label = { Text("Nominal Setoran") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Catatan (opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.toLongOrNull() ?: 0L
                    if (amt > 0) onSave(amt, note.trim())
                }
            ) { Text("Setor") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
