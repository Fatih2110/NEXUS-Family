package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.FinanceTransactionEntity
import com.example.data.local.MonthlyBudgetEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.Formatters
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val incomeCategories = listOf(
    "Gaji suami", "Gaji istri", "Bonus", "Penghasilan tambahan", "Pemasukan lainnya"
)

private val expenseCategories = listOf(
    "Belanja dapur", "Kebutuhan anak", "Listrik", "Air", "Internet",
    "Bensin", "Cicilan mobil", "Cicilan lainnya", "Pendidikan", "Kesehatan",
    "Hiburan", "Pengeluaran tak terduga"
)

private val paymentMethods = listOf("Transfer Bank", "Tunai", "QRIS", "Kartu Debit", "E-Wallet")

@Composable
fun FamilyFinanceScreen(
    transactions: List<FinanceTransactionEntity>,
    budgets: List<MonthlyBudgetEntity>,
    currencyCode: String,
    isExpandedTablet: Boolean,
    onUpsertTransaction: (FinanceTransactionEntity) -> Unit,
    onDeleteTransaction: (FinanceTransactionEntity) -> Unit,
    onUpsertBudget: (MonthlyBudgetEntity) -> Unit,
    onDeleteBudget: (MonthlyBudgetEntity) -> Unit,
    onLockFinance: (() -> Unit)? = null
) {
    val nexusColors = LocalNexusColors.current
    var searchQuery by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf("ALL") } // ALL, INCOME, EXPENSE
    var chartMode by remember { mutableStateOf("MONTHLY") } // MONTHLY, WEEKLY
    var showTxDialog by remember { mutableStateOf(false) }
    var editingTx by remember { mutableStateOf<FinanceTransactionEntity?>(null) }
    var deletingTx by remember { mutableStateOf<FinanceTransactionEntity?>(null) }
    var showBudgetDialog by remember { mutableStateOf(false) }

    val currentMonthKey = Formatters.monthKey()
    val totalIncome = transactions.filter { it.type == "INCOME" }.sumOf { it.amountIdr }
    val totalExpense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amountIdr }
    val balance = totalIncome - totalExpense

    val thisMonthTx = transactions.filter { Formatters.monthKey(it.dateMillis) == currentMonthKey }
    val monthIncome = thisMonthTx.filter { it.type == "INCOME" }.sumOf { it.amountIdr }
    val monthExpense = thisMonthTx.filter { it.type == "EXPENSE" }.sumOf { it.amountIdr }
    val currentMonthBudgets = budgets.filter { it.monthKey == currentMonthKey }

    // Month-over-month comparison
    val prevMonthKey = remember {
        val c = Calendar.getInstance().apply { add(Calendar.MONTH, -1) }
        Formatters.monthKey(c.timeInMillis)
    }
    val prevMonthExpense = transactions.filter { it.type == "EXPENSE" && Formatters.monthKey(it.dateMillis) == prevMonthKey }.sumOf { it.amountIdr }

    val barData = remember(transactions, chartMode) {
        if (chartMode == "MONTHLY") {
            val cal = Calendar.getInstance()
            val keys = (5 downTo 0).map { offset ->
                val c = (cal.clone() as Calendar).apply { add(Calendar.MONTH, -offset) }
                Formatters.monthKey(c.timeInMillis)
            }
            keys.map { key ->
                val list = transactions.filter { Formatters.monthKey(it.dateMillis) == key }
                MonthlyFinanceBarData(
                    label = key.takeLast(2) + "/" + key.substring(2, 4),
                    income = list.filter { it.type == "INCOME" }.sumOf { it.amountIdr },
                    expense = list.filter { it.type == "EXPENSE" }.sumOf { it.amountIdr }
                )
            }
        } else {
            val now = System.currentTimeMillis()
            val dayMs = 24L * 60 * 60 * 1000
            (3 downTo 0).map { weekOffset ->
                val start = now - ((weekOffset + 1) * 7L * dayMs)
                val end = now - (weekOffset * 7L * dayMs)
                val list = transactions.filter { it.dateMillis in start..end }
                MonthlyFinanceBarData(
                    label = "M-${4 - weekOffset}",
                    income = list.filter { it.type == "INCOME" }.sumOf { it.amountIdr },
                    expense = list.filter { it.type == "EXPENSE" }.sumOf { it.amountIdr }
                )
            }
        }
    }

    val chartColors = listOf(SoftBlue, CoralDanger, AmberWarning, SageSuccess, TealAccent, LavenderAccent)
    val expenseSlices = remember(thisMonthTx) {
        thisMonthTx.filter { it.type == "EXPENSE" }
            .groupBy { it.category }
            .mapValues { it.value.sumOf { tx -> tx.amountIdr } }
            .entries
            .sortedByDescending { it.value }
            .mapIndexed { idx, entry ->
                DonutSlice(entry.key, entry.value, chartColors[idx % chartColors.size])
            }
    }

    val filteredTx = remember(transactions, typeFilter, searchQuery) {
        transactions.filter { tx ->
            (typeFilter == "ALL" || tx.type == typeFilter) &&
                (searchQuery.isBlank() || tx.category.contains(searchQuery, true) || tx.description.contains(searchQuery, true) || tx.paymentMethod.contains(searchQuery, true))
        }
    }

    // Budget warnings
    val budgetAlerts = currentMonthBudgets.mapNotNull { b ->
        val spent = thisMonthTx.filter { it.type == "EXPENSE" && it.category == b.category }.sumOf { it.amountIdr }
        val ratio = if (b.limitAmountIdr > 0) spent.toFloat() / b.limitAmountIdr else 0f
        if (ratio >= 0.8f) Triple(b, spent, ratio) else null
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Action Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { editingTx = null; showTxDialog = true },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("add_transaction_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Catat Transaksi")
                    }
                    OutlinedButton(
                        onClick = { showBudgetDialog = true },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Atur Anggaran")
                    }
                }
                if (onLockFinance != null) {
                    OutlinedButton(onClick = onLockFinance) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Kunci")
                    }
                }
            }
        }

        // Summary KPI Cards
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NexusCard(modifier = Modifier.weight(1f)) {
                    Text("Saldo Otomatis Total", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(Formatters.formatCurrency(balance, currencyCode), style = MaterialTheme.typography.titleLarge, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold)
                    Text("Bulan ini: ${Formatters.formatCompactCurrency(monthIncome - monthExpense, currencyCode)}", style = MaterialTheme.typography.labelSmall, color = nexusColors.softBlueAccent)
                }
                NexusCard(modifier = Modifier.weight(1f), containerColor = nexusColors.successContainer) {
                    Text("Pemasukan Bulan Ini", style = MaterialTheme.typography.labelSmall, color = nexusColors.success)
                    Text(Formatters.formatCurrency(monthIncome, currencyCode), style = MaterialTheme.typography.titleLarge, fontFamily = JetBrainsMono, color = nexusColors.success)
                    Text("Total akumulasi: ${Formatters.formatCompactCurrency(totalIncome, currencyCode)}", style = MaterialTheme.typography.labelSmall)
                }
                NexusCard(modifier = Modifier.weight(1f), containerColor = nexusColors.dangerContainer) {
                    Text("Pengeluaran Bulan Ini", style = MaterialTheme.typography.labelSmall, color = nexusColors.danger)
                    Text(Formatters.formatCurrency(monthExpense, currencyCode), style = MaterialTheme.typography.titleLarge, fontFamily = JetBrainsMono, color = nexusColors.danger)
                    val deltaText = when {
                        prevMonthExpense == 0L -> "Belum ada pembanding bulan lalu"
                        monthExpense > prevMonthExpense -> "+${((monthExpense - prevMonthExpense) * 100 / prevMonthExpense)}% vs bln lalu"
                        else -> "-${((prevMonthExpense - monthExpense) * 100 / prevMonthExpense)}% vs bln lalu"
                    }
                    Text(deltaText, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        // Budget near-limit alerts
        if (budgetAlerts.isNotEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(14.dp), color = nexusColors.warningContainer, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = nexusColors.warning)
                            Text("Peringatan Anggaran Bulanan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        budgetAlerts.forEach { (b, spent, ratio) ->
                            val pct = (ratio * 100).toInt()
                            Text(
                                "• ${b.category}: terpakai $pct% (${Formatters.formatCurrency(spent, currencyCode)} dari ${Formatters.formatCurrency(b.limitAmountIdr, currencyCode)})",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        // Charts Row (Side by side on tablet!)
        item {
            if (isExpandedTablet) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    NexusCard(modifier = Modifier.weight(1.1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Grafik Pemasukan vs Pengeluaran", style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(selected = chartMode == "MONTHLY", onClick = { chartMode = "MONTHLY" }, label = { Text("Bulanan") })
                                FilterChip(selected = chartMode == "WEEKLY", onClick = { chartMode = "WEEKLY" }, label = { Text("Mingguan") })
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        FinanceBarChart(data = barData, currencyCode = currencyCode)
                    }
                    NexusCard(modifier = Modifier.weight(0.9f)) {
                        Text("Distribusi Kategori Pengeluaran (${Formatters.monthLabel(currentMonthKey)})", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(10.dp))
                        ExpenseDonutChart(slices = expenseSlices, currencyCode = currencyCode)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    NexusCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Pemasukan vs Pengeluaran", style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(selected = chartMode == "MONTHLY", onClick = { chartMode = "MONTHLY" }, label = { Text("Bulanan") })
                                FilterChip(selected = chartMode == "WEEKLY", onClick = { chartMode = "WEEKLY" }, label = { Text("Mingguan") })
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        FinanceBarChart(data = barData, currencyCode = currencyCode)
                    }
                    NexusCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Kategori Pengeluaran Bulan Ini", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(10.dp))
                        ExpenseDonutChart(slices = expenseSlices, currencyCode = currencyCode)
                    }
                }
            }
        }

        // Smart Budget Assistant & Monthly Budget Progress
        item {
            NexusCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.AutoGraph, contentDescription = null, tint = nexusColors.softBlueAccent)
                    Text("Smart Budget Assistant", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
                val savingsRatio = if (monthIncome > 0) (((monthIncome - monthExpense).toDouble() / monthIncome) * 100).toInt() else 0
                val topCat = expenseSlices.firstOrNull()
                val assistantTip = when {
                    monthIncome == 0L && monthExpense == 0L -> "Mulai catat pemasukan dan pengeluaran bulan ini agar Smart Budget Assistant dapat menghitung rasio kas dan memberi rekomendasi alokasi."
                    monthExpense > monthIncome -> "Pengeluaran bulan ini melebihi pemasukan sebesar ${Formatters.formatCurrency(monthExpense - monthIncome, currencyCode)}. Evaluasi pos terbesar (${topCat?.label ?: "-"}) dan tahan belanja tambahan."
                    savingsRatio >= 20 -> "Kesehatan kas sangat baik! Surplus bulan ini $savingsRatio% dari pemasukan. Pertimbangkan mengalokasikan sebagian ke Target Tabungan."
                    else -> "Surplus bulan ini $savingsRatio%. Target ideal tabungan keluarga adalah minimal 20% dari pemasukan bulanan."
                }
                Text(assistantTip, style = MaterialTheme.typography.bodyMedium)

                if (currentMonthBudgets.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = nexusColors.cardBorder)
                    Spacer(Modifier.height(10.dp))
                    Text("Progress Anggaran ${Formatters.monthLabel(currentMonthKey)}", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(8.dp))
                    currentMonthBudgets.forEach { b ->
                        val spent = thisMonthTx.filter { it.type == "EXPENSE" && it.category == b.category }.sumOf { it.amountIdr }
                        val ratio = if (b.limitAmountIdr > 0) (spent.toFloat() / b.limitAmountIdr).coerceIn(0f, 1f) else 0f
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(b.category, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                    Text("${Formatters.formatCompactCurrency(spent, currencyCode)} / ${Formatters.formatCompactCurrency(b.limitAmountIdr, currencyCode)}", style = MaterialTheme.typography.labelSmall, fontFamily = JetBrainsMono)
                                }
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    color = if (ratio >= 0.85f) nexusColors.danger else nexusColors.softBlueAccent,
                                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape)
                                )
                            }
                            IconButton(onClick = { onDeleteBudget(b) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Hapus anggaran", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Transactions Filter + List
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                NexusSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Cari kategori, catatan, metode bayar...",
                    modifier = Modifier.weight(1f)
                )
                listOf("ALL" to "Semua", "INCOME" to "Pemasukan", "EXPENSE" to "Pengeluaran").forEach { (k, lbl) ->
                    FilterChip(selected = typeFilter == k, onClick = { typeFilter = k }, label = { Text(lbl) })
                }
            }
        }

        if (filteredTx.isEmpty()) {
            item {
                NexusEmptyState(
                    icon = Icons.Default.ReceiptLong,
                    title = "Belum Ada Transaksi Keuangan",
                    description = "Catat pemasukan (gaji, bonus) dan pengeluaran rumah tangga (dapur, listrik, pendidikan, cicilan) secara rapi.",
                    actionLabel = "Catat Transaksi Pertama",
                    onAction = { editingTx = null; showTxDialog = true }
                )
            }
        } else {
            items(filteredTx, key = { it.id }) { tx ->
                val isInc = tx.type == "INCOME"
                NexusCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                NexusStatusChip(
                                    tx.category,
                                    if (isInc) nexusColors.successContainer else nexusColors.dangerContainer,
                                    if (isInc) nexusColors.success else nexusColors.danger
                                )
                                NexusStatusChip(tx.paymentMethod, nexusColors.subtleSurface, MaterialTheme.colorScheme.onSurface)
                            }
                            if (tx.description.isNotBlank()) {
                                Text(tx.description, style = MaterialTheme.typography.bodyMedium)
                            }
                            Text(Formatters.formatDate(tx.dateMillis), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = (if (isInc) "+ " else "- ") + Formatters.formatCurrency(tx.amountIdr, currencyCode),
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                color = if (isInc) nexusColors.success else nexusColors.danger
                            )
                            IconButton(onClick = { editingTx = tx; showTxDialog = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                            }
                            IconButton(onClick = { deletingTx = tx }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = nexusColors.danger)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTxDialog) {
        TransactionDialog(
            initial = editingTx,
            onDismiss = { showTxDialog = false },
            onSave = {
                onUpsertTransaction(it)
                showTxDialog = false
            }
        )
    }

    if (showBudgetDialog) {
        BudgetDialog(
            monthKey = currentMonthKey,
            onDismiss = { showBudgetDialog = false },
            onSave = {
                onUpsertBudget(it)
                showBudgetDialog = false
            }
        )
    }

    if (deletingTx != null) {
        ConfirmDeleteDialog(
            title = "Hapus Transaksi?",
            message = "Transaksi '${deletingTx!!.category}' sebesar ${Formatters.formatCurrency(deletingTx!!.amountIdr, currencyCode)} akan dihapus.",
            onConfirm = {
                onDeleteTransaction(deletingTx!!)
                deletingTx = null
            },
            onDismiss = { deletingTx = null }
        )
    }
}

@Composable
private fun TransactionDialog(
    initial: FinanceTransactionEntity?,
    onDismiss: () -> Unit,
    onSave: (FinanceTransactionEntity) -> Unit
) {
    var type by remember { mutableStateOf(initial?.type ?: "EXPENSE") }
    val cats = if (type == "INCOME") incomeCategories else expenseCategories
    var category by remember { mutableStateOf(initial?.category ?: cats.first()) }
    var amountStr by remember { mutableStateOf(initial?.amountIdr?.toString() ?: "") }
    var dateStr by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(initial?.dateMillis ?: System.currentTimeMillis())))
    }
    var method by remember { mutableStateOf(initial?.paymentMethod ?: paymentMethods.first()) }
    var desc by remember { mutableStateOf(initial?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Catat Transaksi" else "Edit Transaksi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == "EXPENSE",
                        onClick = { type = "EXPENSE"; category = expenseCategories.first() },
                        label = { Text("Pengeluaran") }
                    )
                    FilterChip(
                        selected = type == "INCOME",
                        onClick = { type = "INCOME"; category = incomeCategories.first() },
                        label = { Text("Pemasukan") }
                    )
                }
                Text("Kategori", style = MaterialTheme.typography.labelSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(cats) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it.filter(Char::isDigit) },
                    label = { Text("Nominal") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dateStr,
                    onValueChange = { dateStr = it },
                    label = { Text("Tanggal (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Metode Pembayaran", style = MaterialTheme.typography.labelSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(paymentMethods) { m ->
                        FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m) })
                    }
                }
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Keterangan (opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.toLongOrNull() ?: 0L
                    if (amt > 0) {
                        onSave(
                            FinanceTransactionEntity(
                                id = initial?.id ?: 0,
                                type = type,
                                category = category,
                                amountIdr = amt,
                                dateMillis = Formatters.parseDateInput(dateStr) ?: System.currentTimeMillis(),
                                paymentMethod = method,
                                description = desc.trim()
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
private fun BudgetDialog(
    monthKey: String,
    onDismiss: () -> Unit,
    onSave: (MonthlyBudgetEntity) -> Unit
) {
    var category by remember { mutableStateOf(expenseCategories.first()) }
    var limitStr by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Atur Anggaran Bulanan (${Formatters.monthLabel(monthKey)})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(expenseCategories) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                OutlinedTextField(
                    value = limitStr,
                    onValueChange = { limitStr = it.filter(Char::isDigit) },
                    label = { Text("Batas Anggaran Bulanan") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val limit = limitStr.toLongOrNull() ?: 0L
                    if (limit > 0) {
                        onSave(MonthlyBudgetEntity(category = category, monthKey = monthKey, limitAmountIdr = limit))
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
