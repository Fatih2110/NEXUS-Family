package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.ShoppingItemEntity
import com.example.ui.components.*
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalNexusColors
import com.example.util.Formatters

@Composable
fun ShoppingListScreen(
    items: List<ShoppingItemEntity>,
    currencyCode: String,
    isExpandedTablet: Boolean,
    onUpsertItem: (ShoppingItemEntity) -> Unit,
    onTogglePurchased: (ShoppingItemEntity) -> Unit,
    onDeleteItem: (ShoppingItemEntity) -> Unit
) {
    val nexusColors = LocalNexusColors.current
    var selectedTab by remember { mutableStateOf("ACTIVE") } // ACTIVE or HISTORY
    var priorityFilter by remember { mutableStateOf("SEMUA") } // SEMUA, POKOK, TAMBAHAN
    var searchQuery by remember { mutableStateOf("") }

    var editingItem by remember { mutableStateOf<ShoppingItemEntity?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var deletingItem by remember { mutableStateOf<ShoppingItemEntity?>(null) }

    val activeItems = items.filter { !it.isPurchased }
    val historyItems = items.filter { it.isPurchased }
    val totalActiveEstimate = activeItems.sumOf { (it.estimatedPriceIdr * it.quantity).toLong() }
    val totalPokokEstimate = activeItems.filter { it.priorityType == "POKOK" }.sumOf { (it.estimatedPriceIdr * it.quantity).toLong() }
    val totalTambahanEstimate = activeItems.filter { it.priorityType == "TAMBAHAN" }.sumOf { (it.estimatedPriceIdr * it.quantity).toLong() }

    val displayed = remember(items, selectedTab, priorityFilter, searchQuery) {
        val base = if (selectedTab == "ACTIVE") activeItems else historyItems
        base.filter {
            (priorityFilter == "SEMUA" || it.priorityType == priorityFilter) &&
                (searchQuery.isBlank() || it.name.contains(searchQuery, true) || it.category.contains(searchQuery, true))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Summary Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NexusCard(modifier = Modifier.weight(1f)) {
                Text("Estimasi Total Belanja", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(Formatters.formatCurrency(totalActiveEstimate, currencyCode), style = MaterialTheme.typography.titleLarge, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold)
            }
            NexusCard(modifier = Modifier.weight(1f)) {
                Text("Kebutuhan Pokok", style = MaterialTheme.typography.labelSmall, color = nexusColors.softBlueAccent)
                Text(Formatters.formatCurrency(totalPokokEstimate, currencyCode), style = MaterialTheme.typography.titleLarge, fontFamily = JetBrainsMono)
            }
            NexusCard(modifier = Modifier.weight(1f)) {
                Text("Kebutuhan Tambahan", style = MaterialTheme.typography.labelSmall, color = nexusColors.warning)
                Text(Formatters.formatCurrency(totalTambahanEstimate, currencyCode), style = MaterialTheme.typography.titleLarge, fontFamily = JetBrainsMono)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedTab == "ACTIVE",
                    onClick = { selectedTab = "ACTIVE" },
                    label = { Text("Perlu Dibeli (${activeItems.size})") }
                )
                FilterChip(
                    selected = selectedTab == "HISTORY",
                    onClick = { selectedTab = "HISTORY" },
                    label = { Text("Riwayat Belanja (${historyItems.size})") }
                )
            }
            Button(
                onClick = { editingItem = null; showDialog = true },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("add_shopping_btn")
            ) {
                Icon(Icons.Default.AddShoppingCart, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Tambah Barang")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            NexusSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Cari barang belanja...",
                modifier = Modifier.weight(1f)
            )
            listOf("SEMUA" to "Semua", "POKOK" to "Pokok", "TAMBAHAN" to "Tambahan").forEach { (key, label) ->
                FilterChip(
                    selected = priorityFilter == key,
                    onClick = { priorityFilter = key },
                    label = { Text(label) }
                )
            }
        }

        if (displayed.isEmpty()) {
            NexusEmptyState(
                icon = Icons.Default.ShoppingCart,
                title = if (selectedTab == "ACTIVE") "Daftar Belanja Kosong" else "Belum Ada Riwayat Belanja",
                description = "Tambahkan barang belanja, pisahkan kebutuhan pokok & tambahan, dan pantau total estimasi biayanya.",
                actionLabel = if (selectedTab == "ACTIVE") "Tambah Barang Belanja" else null,
                onAction = if (selectedTab == "ACTIVE") ({ editingItem = null; showDialog = true }) else null
            )
        } else if (isExpandedTablet && selectedTab == "ACTIVE" && priorityFilter == "SEMUA") {
            // Side-by-side Pokok vs Tambahan columns on Tablet Landscape!
            val pokok = displayed.filter { it.priorityType == "POKOK" }
            val tambahan = displayed.filter { it.priorityType != "POKOK" }
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ShoppingColumn(
                    title = "Kebutuhan Pokok (${pokok.size})",
                    items = pokok,
                    currencyCode = currencyCode,
                    onToggle = onTogglePurchased,
                    onEdit = { editingItem = it; showDialog = true },
                    onDelete = { deletingItem = it },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                ShoppingColumn(
                    title = "Kebutuhan Tambahan (${tambahan.size})",
                    items = tambahan,
                    currencyCode = currencyCode,
                    onToggle = onTogglePurchased,
                    onEdit = { editingItem = it; showDialog = true },
                    onDelete = { deletingItem = it },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(displayed, key = { it.id }) { item ->
                    ShoppingItemCard(
                        item = item,
                        currencyCode = currencyCode,
                        onToggle = { onTogglePurchased(item) },
                        onEdit = { editingItem = item; showDialog = true },
                        onDelete = { deletingItem = item }
                    )
                }
            }
        }
    }

    if (showDialog) {
        ShoppingDialog(
            initial = editingItem,
            onDismiss = { showDialog = false },
            onSave = {
                onUpsertItem(it)
                showDialog = false
            }
        )
    }

    if (deletingItem != null) {
        ConfirmDeleteDialog(
            title = "Hapus Barang Belanja?",
            message = "Barang '${deletingItem!!.name}' akan dihapus dari daftar belanja.",
            onConfirm = {
                onDeleteItem(deletingItem!!)
                deletingItem = null
            },
            onDismiss = { deletingItem = null }
        )
    }
}

@Composable
private fun ShoppingColumn(
    title: String,
    items: List<ShoppingItemEntity>,
    currencyCode: String,
    onToggle: (ShoppingItemEntity) -> Unit,
    onEdit: (ShoppingItemEntity) -> Unit,
    onDelete: (ShoppingItemEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(items, key = { it.id }) { item ->
                ShoppingItemCard(
                    item = item,
                    currencyCode = currencyCode,
                    onToggle = { onToggle(item) },
                    onEdit = { onEdit(item) },
                    onDelete = { onDelete(item) }
                )
            }
        }
    }
}

@Composable
private fun ShoppingItemCard(
    item: ShoppingItemEntity,
    currencyCode: String,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val nexusColors = LocalNexusColors.current
    val subtotal = (item.estimatedPriceIdr * item.quantity).toLong()
    NexusCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(checked = item.isPurchased, onCheckedChange = { onToggle() })
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (item.isPurchased) TextDecoration.LineThrough else TextDecoration.None
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NexusStatusChip(
                        if (item.priorityType == "POKOK") "Pokok" else "Tambahan",
                        if (item.priorityType == "POKOK") nexusColors.softBlueSurface else nexusColors.warningContainer,
                        if (item.priorityType == "POKOK") MaterialTheme.colorScheme.onPrimaryContainer else nexusColors.warning
                    )
                    NexusStatusChip(item.category, nexusColors.subtleSurface, MaterialTheme.colorScheme.onSurface)
                }
                Text(
                    "${item.quantity} ${item.unit} • Est: ${Formatters.formatCurrency(subtotal, currencyCode)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = JetBrainsMono,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit") }
            IconButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = nexusColors.danger) }
        }
    }
}

@Composable
private fun ShoppingDialog(
    initial: ShoppingItemEntity?,
    onDismiss: () -> Unit,
    onSave: (ShoppingItemEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Dapur") }
    var qtyStr by remember { mutableStateOf(initial?.quantity?.toString() ?: "1") }
    var unit by remember { mutableStateOf(initial?.unit ?: "pcs") }
    var priceStr by remember { mutableStateOf(initial?.estimatedPriceIdr?.toString() ?: "0") }
    var priority by remember { mutableStateOf(initial?.priorityType ?: "POKOK") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Barang Belanja" else "Edit Barang Belanja") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Barang") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = priority == "POKOK", onClick = { priority = "POKOK" }, label = { Text("Kebutuhan Pokok") })
                    FilterChip(selected = priority == "TAMBAHAN", onClick = { priority = "TAMBAHAN" }, label = { Text("Tambahan") })
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Dapur", "Kebutuhan Anak", "Kebersihan", "Rumah Tangga", "Kesehatan")) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qtyStr,
                        onValueChange = { qtyStr = it },
                        label = { Text("Jumlah") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Satuan") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it.filter(Char::isDigit) },
                    label = { Text("Estimasi Harga per Satuan") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            ShoppingItemEntity(
                                id = initial?.id ?: 0,
                                name = name.trim(),
                                category = category,
                                quantity = qtyStr.toDoubleOrNull() ?: 1.0,
                                unit = unit.trim().ifBlank { "pcs" },
                                estimatedPriceIdr = priceStr.toLongOrNull() ?: 0L,
                                priorityType = priority,
                                isPurchased = initial?.isPurchased ?: false,
                                purchasedAt = initial?.purchasedAt
                            )
                        )
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
