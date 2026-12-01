package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.data.local.InstallmentEntity
import com.example.data.local.InstallmentPaymentEntity
import com.example.ui.components.*
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalNexusColors
import com.example.util.Formatters

@Composable
fun InstallmentsScreen(
    installments: List<InstallmentEntity>,
    payments: List<InstallmentPaymentEntity>,
    currencyCode: String,
    isExpandedTablet: Boolean,
    onUpsertInstallment: (InstallmentEntity) -> Unit,
    onPayInstallment: (InstallmentEntity, Long, String, Boolean) -> Unit,
    onDeleteInstallment: (InstallmentEntity) -> Unit
) {
    val nexusColors = LocalNexusColors.current
    val currentMonthKey = Formatters.monthKey()

    var showDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<InstallmentEntity?>(null) }
    var payTarget by remember { mutableStateOf<InstallmentEntity?>(null) }
    var deletingItem by remember { mutableStateOf<InstallmentEntity?>(null) }

    val totalRemaining = installments.sumOf { it.remainingLiabilityIdr }
    val monthlyCommitment = installments.filter { it.remainingLiabilityIdr > 0 }.sumOf { it.monthlyAmountIdr }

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
                    Text("Total Sisa Kewajiban", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(Formatters.formatCurrency(totalRemaining, currencyCode), style = MaterialTheme.typography.titleLarge, fontFamily = JetBrainsMono, color = nexusColors.danger)
                }
                NexusCard {
                    Text("Cicilan Bulanan Aktif", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(Formatters.formatCurrency(monthlyCommitment, currencyCode), style = MaterialTheme.typography.titleLarge, fontFamily = JetBrainsMono)
                }
            }
            Button(
                onClick = { editingItem = null; showDialog = true },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("add_installment_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Tambah Cicilan")
            }
        }

        if (installments.isEmpty()) {
            NexusEmptyState(
                icon = Icons.Default.CreditScore,
                title = "Belum Ada Cicilan Tercatat",
                description = "Catat cicilan rumah, kendaraan, atau perangkat dengan tanggal jatuh tempo dan pantau progress pelunasannya.",
                actionLabel = "Tambah Cicilan",
                onAction = { editingItem = null; showDialog = true }
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                val cols = if (isExpandedTablet) 2 else 1
                items(installments.chunked(cols)) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { item ->
                            val isPaidThisMonth = item.lastPaidMonthKey == currentMonthKey || item.remainingLiabilityIdr == 0L
                            val paidAmount = (item.totalLiabilityIdr - item.remainingLiabilityIdr).coerceAtLeast(0L)
                            val pct = if (item.totalLiabilityIdr > 0) ((paidAmount.toDouble() / item.totalLiabilityIdr) * 100).toInt().coerceIn(0, 100) else 100
                            val itemPayments = payments.filter { it.installmentId == item.id }.take(3)

                            NexusCard(modifier = Modifier.weight(1f)) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Spacer(Modifier.height(4.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                NexusStatusChip(
                                                    if (item.remainingLiabilityIdr == 0L) "LUNAS" else if (isPaidThisMonth) "Dibayar Bulan Ini" else "Belum Dibayar",
                                                    if (isPaidThisMonth) nexusColors.successContainer else nexusColors.warningContainer,
                                                    if (isPaidThisMonth) nexusColors.success else nexusColors.warning
                                                )
                                                NexusStatusChip("Jatuh tempo tgl ${item.dueDayOfMonth}", nexusColors.subtleSurface, MaterialTheme.colorScheme.onSurface)
                                            }
                                        }
                                        Row {
                                            IconButton(onClick = { editingItem = item; showDialog = true }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                                            }
                                            IconButton(onClick = { deletingItem = item }) {
                                                Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = nexusColors.danger)
                                            }
                                        }
                                    }

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column {
                                            Text("Cicilan/Bulan", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(Formatters.formatCurrency(item.monthlyAmountIdr, currencyCode), style = MaterialTheme.typography.titleSmall, fontFamily = JetBrainsMono)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Sisa Kewajiban", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(Formatters.formatCurrency(item.remainingLiabilityIdr, currencyCode), style = MaterialTheme.typography.titleSmall, fontFamily = JetBrainsMono, color = nexusColors.danger)
                                        }
                                    }

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Progress Pelunasan (${item.paidMonths}/${item.totalMonths} bln)", style = MaterialTheme.typography.labelSmall)
                                        Text("$pct%", style = MaterialTheme.typography.labelSmall, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold)
                                    }
                                    LinearProgressIndicator(
                                        progress = { (pct / 100f).coerceIn(0f, 1f) },
                                        color = if (pct >= 100) nexusColors.success else nexusColors.softBlueAccent,
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                                    )

                                    if (item.remainingLiabilityIdr > 0L) {
                                        Button(
                                            onClick = { payTarget = item },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Catat Pembayaran Cicilan")
                                        }
                                    }

                                    if (itemPayments.isNotEmpty()) {
                                        HorizontalDivider(color = nexusColors.cardBorder)
                                        Text("Riwayat Pembayaran:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        itemPayments.forEach { p ->
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(Formatters.formatDate(p.paidAtMillis), style = MaterialTheme.typography.bodySmall)
                                                Text(Formatters.formatCurrency(p.amountIdr, currencyCode), style = MaterialTheme.typography.labelSmall, fontFamily = JetBrainsMono)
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

    if (showDialog) {
        InstallmentDialog(
            initial = editingItem,
            onDismiss = { showDialog = false },
            onSave = {
                onUpsertInstallment(it)
                showDialog = false
            }
        )
    }

    if (payTarget != null) {
        PayInstallmentDialog(
            item = payTarget!!,
            onDismiss = { payTarget = null },
            onPay = { amt, note, recordExpense ->
                onPayInstallment(payTarget!!, amt, note, recordExpense)
                payTarget = null
            }
        )
    }

    if (deletingItem != null) {
        ConfirmDeleteDialog(
            title = "Hapus Cicilan?",
            message = "Cicilan '${deletingItem!!.name}' akan dihapus.",
            onConfirm = {
                onDeleteInstallment(deletingItem!!)
                deletingItem = null
            },
            onDismiss = { deletingItem = null }
        )
    }
}

@Composable
private fun InstallmentDialog(
    initial: InstallmentEntity?,
    onDismiss: () -> Unit,
    onSave: (InstallmentEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var totalStr by remember { mutableStateOf(initial?.totalLiabilityIdr?.toString() ?: "") }
    var monthlyStr by remember { mutableStateOf(initial?.monthlyAmountIdr?.toString() ?: "") }
    var dueDayStr by remember { mutableStateOf(initial?.dueDayOfMonth?.toString() ?: "10") }
    var totalMonthsStr by remember { mutableStateOf(initial?.totalMonths?.toString() ?: "12") }
    var remainingStr by remember { mutableStateOf(initial?.remainingLiabilityIdr?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Cicilan" else "Edit Cicilan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Cicilan (mis. KPR Rumah / Cicilan Mobil)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = totalStr,
                    onValueChange = { totalStr = it.filter(Char::isDigit) },
                    label = { Text("Total Kewajiban") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = monthlyStr,
                        onValueChange = { monthlyStr = it.filter(Char::isDigit) },
                        label = { Text("Nominal / Bulan") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = remainingStr,
                        onValueChange = { remainingStr = it.filter(Char::isDigit) },
                        label = { Text("Sisa Saat Ini") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dueDayStr,
                        onValueChange = { dueDayStr = it.filter(Char::isDigit) },
                        label = { Text("Jatuh Tempo Tgl (1-31)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = totalMonthsStr,
                        onValueChange = { totalMonthsStr = it.filter(Char::isDigit) },
                        label = { Text("Tenor (Bulan)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val total = totalStr.toLongOrNull() ?: 0L
                    val monthly = monthlyStr.toLongOrNull() ?: 0L
                    if (name.isNotBlank() && total > 0 && monthly > 0) {
                        val rem = remainingStr.toLongOrNull() ?: total
                        onSave(
                            InstallmentEntity(
                                id = initial?.id ?: 0,
                                name = name.trim(),
                                totalLiabilityIdr = total,
                                monthlyAmountIdr = monthly,
                                dueDayOfMonth = (dueDayStr.toIntOrNull() ?: 10).coerceIn(1, 31),
                                remainingLiabilityIdr = rem,
                                totalMonths = (totalMonthsStr.toIntOrNull() ?: 12).coerceAtLeast(1),
                                paidMonths = initial?.paidMonths ?: 0,
                                lastPaidMonthKey = initial?.lastPaidMonthKey ?: ""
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
private fun PayInstallmentDialog(
    item: InstallmentEntity,
    onDismiss: () -> Unit,
    onPay: (Long, String, Boolean) -> Unit
) {
    var amtStr by remember { mutableStateOf(item.monthlyAmountIdr.toString()) }
    var note by remember { mutableStateOf("Cicilan bulan ini") }
    var recordExpense by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bayar Cicilan — ${item.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = amtStr,
                    onValueChange = { amtStr = it.filter(Char::isDigit) },
                    label = { Text("Nominal Pembayaran") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Catatan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Catat otomatis di Pengeluaran Keuangan", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Switch(checked = recordExpense, onCheckedChange = { recordExpense = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amtStr.toLongOrNull() ?: 0L
                    if (amt > 0) onPay(amt, note.trim(), recordExpense)
                }
            ) { Text("Konfirmasi Bayar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
