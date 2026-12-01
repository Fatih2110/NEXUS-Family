package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.Formatters
import com.example.util.WhoGrowthStandards
import com.example.viewmodel.HomeNexusUiState

@Composable
fun FamilyReportScreen(
    state: HomeNexusUiState,
    isExpandedTablet: Boolean,
    onExportPdf: (Uri) -> Unit,
    onExportCsv: (Uri) -> Unit
) {
    val nexusColors = LocalNexusColors.current
    val currency = state.profile.currencyCode

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri -> uri?.let(onExportPdf) }

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> uri?.let(onExportCsv) }

    val totalIncome = state.transactions.filter { it.type == "INCOME" }.sumOf { it.amountIdr }
    val totalExpense = state.transactions.filter { it.type == "EXPENSE" }.sumOf { it.amountIdr }
    val balance = totalIncome - totalExpense
    val topExpense = state.transactions
        .filter { it.type == "EXPENSE" }
        .groupBy { it.category }
        .mapValues { it.value.sumOf { tx -> tx.amountIdr } }
        .maxByOrNull { it.value }

    val completedTasks = state.houseTasks.count { it.isCompleted }
    val totalTasks = state.houseTasks.size
    val achievedMilestones = state.childMilestones.count { it.isAchieved }
    val totalMilestones = state.childMilestones.size

    val chartColors = listOf(SoftBlue, CoralDanger, AmberWarning, SageSuccess, TealAccent, LavenderAccent)
    val expenseSlices = remember(state.transactions) {
        state.transactions.filter { it.type == "EXPENSE" }
            .groupBy { it.category }
            .mapValues { it.value.sumOf { tx -> tx.amountIdr } }
            .entries
            .sortedByDescending { it.value }
            .mapIndexed { idx, e -> DonutSlice(e.key, e.value, chartColors[idx % chartColors.size]) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Export Buttons Header
        item {
            NexusCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Laporan Visual Keluarga ${state.profile.familyName}", style = MaterialTheme.typography.titleLarge)
                        Text("Ringkasan aktual dari seluruh modul database lokal SQLite.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { pdfLauncher.launch("Laporan_HomeNexus_${Formatters.dateKey()}.pdf") },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("export_pdf_btn")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Ekspor PDF")
                        }
                        OutlinedButton(
                            onClick = { csvLauncher.launch("Laporan_HomeNexus_${Formatters.dateKey()}.csv") },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("export_csv_btn")
                        ) {
                            Icon(Icons.Default.TableChart, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Ekspor Excel/CSV")
                        }
                    }
                }
            }
        }

        // Financial Metrics Row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NexusCard(modifier = Modifier.weight(1f), containerColor = nexusColors.successContainer) {
                    Text("Total Pemasukan", style = MaterialTheme.typography.labelSmall, color = nexusColors.success)
                    Text(Formatters.formatCurrency(totalIncome, currency), style = MaterialTheme.typography.titleLarge, fontFamily = JetBrainsMono, color = nexusColors.success)
                }
                NexusCard(modifier = Modifier.weight(1f), containerColor = nexusColors.dangerContainer) {
                    Text("Total Pengeluaran", style = MaterialTheme.typography.labelSmall, color = nexusColors.danger)
                    Text(Formatters.formatCurrency(totalExpense, currency), style = MaterialTheme.typography.titleLarge, fontFamily = JetBrainsMono, color = nexusColors.danger)
                }
                NexusCard(modifier = Modifier.weight(1f)) {
                    Text("Saldo Bersih", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(Formatters.formatCurrency(balance, currency), style = MaterialTheme.typography.titleLarge, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold)
                }
                NexusCard(modifier = Modifier.weight(1f)) {
                    Text("Pengeluaran Terbesar", style = MaterialTheme.typography.labelSmall, color = nexusColors.warning)
                    Text(topExpense?.key ?: "-", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(Formatters.formatCurrency(topExpense?.value ?: 0L, currency), style = MaterialTheme.typography.bodyMedium, fontFamily = JetBrainsMono)
                }
            }
        }

        // Expense Donut + House/Activity Overview
        item {
            val leftCard: @Composable (Modifier) -> Unit = { mod ->
                NexusCard(modifier = mod) {
                    Text("Komposisi Pengeluaran", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    ExpenseDonutChart(slices = expenseSlices, currencyCode = currency)
                }
            }
            val rightCard: @Composable (Modifier) -> Unit = { mod ->
                NexusCard(modifier = mod) {
                    Text("Ringkasan Aktivitas & Rumah Tangga", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    Text("• Pekerjaan Rumah Selesai: $completedTasks / $totalTasks tugas (${state.taskHistory.size} riwayat)")
                    Text("• Milestone Anak Tercapai: $achievedMilestones / $totalMilestones milestone")
                    Text("• Catatan Keluarga: ${state.notes.size} catatan | Timeline: ${state.timelineEvents.size} momen")
                    Text("• Kebiasaan Positif Aktif: ${state.habits.size} | Lencana Terbuka: ${state.achievements.size}")
                    Text("• Agenda Kalender: ${state.calendarEvents.size} | Pengingat: ${state.reminders.size}")
                }
            }
            if (isExpandedTablet) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    leftCard(Modifier.weight(1f))
                    rightCard(Modifier.weight(1f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    leftCard(Modifier.fillMaxWidth())
                    rightCard(Modifier.fillMaxWidth())
                }
            }
        }

        // Savings & Installments Progress
        item {
            val savingsCard: @Composable (Modifier) -> Unit = { mod ->
                NexusCard(modifier = mod) {
                    Text("Progress Target Tabungan", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    if (state.savingsGoals.isEmpty()) {
                        Text("Belum ada target tabungan.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        state.savingsGoals.forEach { g ->
                            val pct = if (g.targetAmountIdr > 0) ((g.currentAmountIdr * 100f) / g.targetAmountIdr).toInt().coerceIn(0, 100) else 0
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(g.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                    Text("$pct%", style = MaterialTheme.typography.labelSmall, fontFamily = JetBrainsMono)
                                }
                                LinearProgressIndicator(progress = { pct / 100f }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape))
                            }
                        }
                    }
                }
            }
            val instCard: @Composable (Modifier) -> Unit = { mod ->
                NexusCard(modifier = mod) {
                    Text("Progress Pelunasan Cicilan", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    if (state.installments.isEmpty()) {
                        Text("Tidak ada cicilan aktif.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        state.installments.forEach { i ->
                            val paid = (i.totalLiabilityIdr - i.remainingLiabilityIdr).coerceAtLeast(0L)
                            val pct = if (i.totalLiabilityIdr > 0) ((paid * 100f) / i.totalLiabilityIdr).toInt().coerceIn(0, 100) else 100
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${i.name} (Sisa ${Formatters.formatCompactCurrency(i.remainingLiabilityIdr, currency)})", style = MaterialTheme.typography.bodySmall)
                                    Text("$pct%", style = MaterialTheme.typography.labelSmall, fontFamily = JetBrainsMono)
                                }
                                LinearProgressIndicator(progress = { pct / 100f }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape))
                            }
                        }
                    }
                }
            }
            if (isExpandedTablet) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    savingsCard(Modifier.weight(1f))
                    instCard(Modifier.weight(1f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    savingsCard(Modifier.fillMaxWidth())
                    instCard(Modifier.fillMaxWidth())
                }
            }
        }

        // Child Growth Curves Summary
        if (state.children.isNotEmpty()) {
            item {
                val firstChild = state.children.first()
                val plots = state.childGrowth
                    .filter { it.childId == firstChild.id }
                    .map {
                        ChildMeasurementPlot(
                            ageMonths = Formatters.ageInMonths(firstChild.birthDateMillis, it.measuredAtMillis).toFloat(),
                            value = it.weightKg.toFloat(),
                            label = Formatters.formatDate(it.measuredAtMillis)
                        )
                    }
                NexusCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Grafik Perkembangan Berat Badan — ${firstChild.name}", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    WhoGrowthChart(
                        curve = WhoGrowthStandards.getWeightCurve(firstChild.gender),
                        measurements = plots,
                        unitLabel = "kg"
                    )
                }
            }
        }
    }
}
