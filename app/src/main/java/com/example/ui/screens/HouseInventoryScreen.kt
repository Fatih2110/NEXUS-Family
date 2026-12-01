package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import com.example.data.local.InventoryItemEntity
import com.example.ui.components.*
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalNexusColors
import com.example.util.Formatters
import com.example.util.MilestoneTemplates

@Composable
fun HouseInventoryScreen(
    items: List<InventoryItemEntity>,
    currencyCode: String,
    isExpandedTablet: Boolean,
    onUpsertItem: (InventoryItemEntity) -> Unit,
    onAdjustStock: (InventoryItemEntity, Double) -> Unit,
    onDeleteItem: (InventoryItemEntity) -> Unit
) {
    val nexusColors = LocalNexusColors.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var onlyLowStock by remember { mutableStateOf(false) }

    var editingItem by remember { mutableStateOf<InventoryItemEntity?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var deletingItem by remember { mutableStateOf<InventoryItemEntity?>(null) }

    val lowStockItems = items.filter { it.quantity <= it.minStock }
    val categories = remember(items) {
        listOf("Semua") + items.map { it.category }.distinct().sorted()
    }
    val filtered = remember(items, searchQuery, selectedCategory, onlyLowStock) {
        items.filter { item ->
            (searchQuery.isBlank() || item.name.contains(searchQuery, true) || item.category.contains(searchQuery, true)) &&
                (selectedCategory == "Semua" || item.category == selectedCategory) &&
                (!onlyLowStock || item.quantity <= item.minStock)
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                NexusStatusChip(
                    label = "Total ${items.size} Barang",
                    containerColor = nexusColors.softBlueSurface,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                if (lowStockItems.isNotEmpty()) {
                    FilterChip(
                        selected = onlyLowStock,
                        onClick = { onlyLowStock = !onlyLowStock },
                        label = { Text("${lowStockItems.size} Stok Menipis") },
                        leadingIcon = { Icon(Icons.Default.WarningAmber, contentDescription = null, tint = nexusColors.warning, modifier = Modifier.size(16.dp)) }
                    )
                }
            }
            Button(
                onClick = { editingItem = null; showDialog = true },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("add_inventory_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Tambah Stok")
            }
        }

        if (lowStockItems.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = nexusColors.warningContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.WarningAmber, contentDescription = null, tint = nexusColors.warning)
                    Text(
                        "Peringatan Stok Menipis: ${lowStockItems.joinToString { "${it.name} (${it.quantity} ${it.unit})" }}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        NexusSearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = "Cari beras, minyak, popok, susu, sabun..."
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) }
                )
            }
        }

        if (filtered.isEmpty()) {
            NexusEmptyState(
                icon = Icons.Default.Inventory2,
                title = "Inventaris Rumah Masih Kosong",
                description = "Catat stok kebutuhan dapur & rumah tangga seperti beras, minyak, gula, telur, susu, popok, sabun, sampo, dan deterjen.",
                actionLabel = "Tambah Item Pertama",
                onAction = { editingItem = null; showDialog = true }
            )
            // Quick template chips for convenience
            Text("Atau pilih cepat kebutuhan pokok:", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MilestoneTemplates.starterInventoryTemplates) { tpl ->
                    AssistChip(
                        onClick = {
                            onUpsertItem(
                                InventoryItemEntity(
                                    name = tpl.name,
                                    category = tpl.category,
                                    quantity = tpl.minStock,
                                    unit = tpl.unit,
                                    minStock = tpl.minStock,
                                    unitPriceIdr = tpl.defaultPrice
                                )
                            )
                        },
                        label = { Text("+ ${tpl.name}") }
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                val cols = if (isExpandedTablet) 2 else 1
                items(filtered.chunked(cols)) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            val isLow = item.quantity <= item.minStock
                            NexusCard(
                                modifier = Modifier.weight(1f),
                                borderColor = if (isLow) nexusColors.warning else nexusColors.cardBorder
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(item.name, style = MaterialTheme.typography.titleMedium)
                                            if (isLow) {
                                                NexusStatusChip("Menipis", nexusColors.warningContainer, nexusColors.warning)
                                            }
                                        }
                                        Text(
                                            "${item.category} • Min: ${item.minStock} ${item.unit} • Est. ${Formatters.formatCurrency(item.unitPriceIdr, currencyCode)}/${item.unit}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        FilledTonalIconButton(
                                            onClick = { onAdjustStock(item, -1.0) },
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Icon(Icons.Default.Remove, contentDescription = "Kurangi stok")
                                        }
                                        Text(
                                            text = "${if (item.quantity % 1.0 == 0.0) item.quantity.toInt() else item.quantity} ${item.unit}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp)
                                        )
                                        FilledTonalIconButton(
                                            onClick = { onAdjustStock(item, 1.0) },
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = "Tambah stok")
                                        }
                                        IconButton(onClick = { editingItem = item; showDialog = true }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                                        }
                                        IconButton(onClick = { deletingItem = item }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = nexusColors.danger)
                                        }
                                    }
                                }
                            }
                        }
                        if (rowItems.size < cols) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }

    if (showDialog) {
        InventoryDialog(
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
            title = "Hapus Barang Inventaris?",
            message = "Barang '${deletingItem!!.name}' akan dihapus dari pencatatan stok rumah.",
            onConfirm = {
                onDeleteItem(deletingItem!!)
                deletingItem = null
            },
            onDismiss = { deletingItem = null }
        )
    }
}

@Composable
private fun InventoryDialog(
    initial: InventoryItemEntity?,
    onDismiss: () -> Unit,
    onSave: (InventoryItemEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Bahan Pokok") }
    var qtyStr by remember { mutableStateOf(initial?.quantity?.toString() ?: "1") }
    var unit by remember { mutableStateOf(initial?.unit ?: "kg") }
    var minStr by remember { mutableStateOf(initial?.minStock?.toString() ?: "1") }
    var priceStr by remember { mutableStateOf(initial?.unitPriceIdr?.toString() ?: "0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Stok Rumah" else "Edit Stok Rumah") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Barang") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Bahan Pokok", "Protein", "Kebutuhan Anak", "Kebersihan", "Laundry", "Dapur Lainnya")) { c ->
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minStr,
                        onValueChange = { minStr = it },
                        label = { Text("Batas Minimum") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it.filter(Char::isDigit) },
                        label = { Text("Harga Satuan") },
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
                    if (name.isNotBlank()) {
                        onSave(
                            InventoryItemEntity(
                                id = initial?.id ?: 0,
                                name = name.trim(),
                                category = category,
                                quantity = qtyStr.toDoubleOrNull() ?: 0.0,
                                unit = unit.trim().ifBlank { "pcs" },
                                minStock = minStr.toDoubleOrNull() ?: 1.0,
                                unitPriceIdr = priceStr.toLongOrNull() ?: 0L
                            )
                        )
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
