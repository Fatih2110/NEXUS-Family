package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.*
import com.example.ui.components.*
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalNexusColors
import com.example.util.Formatters
import com.example.util.MilestoneTemplates
import com.example.util.WhoGrowthStandards
import com.example.viewmodel.HomeNexusUiState
import java.io.File

@Composable
fun ChildDevelopmentScreen(
    state: HomeNexusUiState,
    isExpandedTablet: Boolean,
    onUpsertChild: (ChildProfileEntity) -> Unit,
    onDeleteChild: (ChildProfileEntity) -> Unit,
    onUpsertGrowth: (ChildGrowthEntity) -> Unit,
    onDeleteGrowth: (ChildGrowthEntity) -> Unit,
    onUpsertMilestone: (ChildMilestoneEntity) -> Unit,
    onToggleMilestone: (ChildMilestoneEntity) -> Unit,
    onDeleteMilestone: (ChildMilestoneEntity) -> Unit,
    onUpsertActivity: (ChildActivityLogEntity) -> Unit,
    onDeleteActivity: (ChildActivityLogEntity) -> Unit,
    onUpsertHealth: (ChildHealthEntity) -> Unit,
    onToggleHealth: (ChildHealthEntity) -> Unit,
    onDeleteHealth: (ChildHealthEntity) -> Unit
) {
    val nexusColors = LocalNexusColors.current
    var selectedChildId by remember(state.children) { mutableStateOf(state.children.firstOrNull()?.id) }
    val activeChild = state.children.find { it.id == selectedChildId } ?: state.children.firstOrNull()

    var activeTab by remember { mutableStateOf(0) } // 0: Pertumbuhan, 1: Perkembangan, 2: Aktivitas, 3: Kesehatan
    var showChildDialog by remember { mutableStateOf(false) }
    var editingChild by remember { mutableStateOf<ChildProfileEntity?>(null) }
    var deletingChild by remember { mutableStateOf<ChildProfileEntity?>(null) }

    var showGrowthDialog by remember { mutableStateOf(false) }
    var showMilestoneDialog by remember { mutableStateOf(false) }
    var showActivityDialog by remember { mutableStateOf(false) }
    var showHealthDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Child Selector Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(state.children, key = { it.id }) { child ->
                    FilterChip(
                        selected = activeChild?.id == child.id,
                        onClick = { selectedChildId = child.id },
                        label = { Text("${child.name} (${Formatters.calculateAgeLabel(child.birthDateMillis)})") },
                        leadingIcon = { Icon(Icons.Default.ChildCare, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }
            Button(
                onClick = { editingChild = null; showChildDialog = true },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("add_child_btn")
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Tambah Anak")
            }
        }

        if (activeChild == null) {
            NexusEmptyState(
                icon = Icons.Default.ChildCare,
                title = "Belum Ada Profil Anak",
                description = "Tambahkan profil buah hati untuk memantau kurva pertumbuhan WHO, milestone perkembangan, aktivitas harian, serta jadwal imunisasi.",
                actionLabel = "Tambah Profil Anak",
                onAction = { editingChild = null; showChildDialog = true }
            )
        } else {
            // Child Profile Summary Card
            NexusCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (!activeChild.photoUri.isNullOrBlank()) {
                            AsyncImage(
                                model = File(activeChild.photoUri),
                                contentDescription = "Foto ${activeChild.name}",
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, nexusColors.softBlueAccent, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(nexusColors.softBlueSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Face, contentDescription = null, tint = nexusColors.softBlueAccent, modifier = Modifier.size(34.dp))
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(activeChild.name, style = MaterialTheme.typography.titleLarge)
                                NexusStatusChip(
                                    if (activeChild.gender == "P") "Perempuan" else "Laki-laki",
                                    nexusColors.softBlueSurface,
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Text(
                                "Lahir: ${Formatters.formatDate(activeChild.birthDateMillis)} • Usia: ${Formatters.calculateAgeLabel(activeChild.birthDateMillis)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (activeChild.importantNotes.isNotBlank()) {
                                Text(
                                    "Catatan: ${activeChild.importantNotes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Row {
                        IconButton(onClick = { editingChild = activeChild; showChildDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Profil Anak")
                        }
                        IconButton(onClick = { deletingChild = activeChild }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus Profil Anak", tint = nexusColors.danger)
                        }
                    }
                }
            }

            // Module Sub-Tabs
            val tabs = listOf("Pertumbuhan & WHO", "Perkembangan", "Aktivitas & Momen", "Kesehatan & Imunisasi")
            TabRow(selectedTabIndex = activeTab, containerColor = MaterialTheme.colorScheme.surface) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        text = { Text(title, maxLines = 1) }
                    )
                }
            }

            val childGrowth = state.childGrowth.filter { it.childId == activeChild.id }
            val childMilestones = state.childMilestones.filter { it.childId == activeChild.id }
            val childActivities = state.childActivities.filter { it.childId == activeChild.id }
            val childHealth = state.childHealth.filter { it.childId == activeChild.id }

            when (activeTab) {
                0 -> GrowthTab(
                    child = activeChild,
                    records = childGrowth,
                    isExpandedTablet = isExpandedTablet,
                    onAdd = { showGrowthDialog = true },
                    onDelete = onDeleteGrowth,
                    modifier = Modifier.weight(1f)
                )
                1 -> MilestonesTab(
                    childId = activeChild.id,
                    milestones = childMilestones,
                    onLoadTemplate = {
                        MilestoneTemplates.milestoneCatalog.forEach { tpl ->
                            if (childMilestones.none { it.title == tpl.title }) {
                                onUpsertMilestone(
                                    ChildMilestoneEntity(
                                        childId = activeChild.id,
                                        domain = tpl.domain,
                                        ageBandMonths = tpl.ageBandMonths,
                                        title = tpl.title
                                    )
                                )
                            }
                        }
                    },
                    onAdd = { showMilestoneDialog = true },
                    onToggle = onToggleMilestone,
                    onDelete = onDeleteMilestone,
                    modifier = Modifier.weight(1f)
                )
                2 -> ActivitiesTab(
                    activities = childActivities,
                    isExpandedTablet = isExpandedTablet,
                    onAdd = { showActivityDialog = true },
                    onDelete = onDeleteActivity,
                    modifier = Modifier.weight(1f)
                )
                else -> HealthTab(
                    childId = activeChild.id,
                    records = childHealth,
                    onLoadImmunizationRef = {
                        MilestoneTemplates.immunizationReference.forEachIndexed { idx, (vaccine, desc) ->
                            if (childHealth.none { it.title == vaccine }) {
                                onUpsertHealth(
                                    ChildHealthEntity(
                                        childId = activeChild.id,
                                        recordType = "Imunisasi",
                                        title = vaccine,
                                        scheduledDateMillis = activeChild.birthDateMillis + (idx * 30L * 24 * 60 * 60 * 1000),
                                        notes = desc
                                    )
                                )
                            }
                        }
                    },
                    onAdd = { showHealthDialog = true },
                    onToggle = onToggleHealth,
                    onDelete = onDeleteHealth,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showChildDialog) {
        ChildProfileDialog(
            initial = editingChild,
            onDismiss = { showChildDialog = false },
            onSave = {
                onUpsertChild(it)
                showChildDialog = false
            }
        )
    }

    if (deletingChild != null) {
        ConfirmDeleteDialog(
            title = "Hapus Profil Anak?",
            message = "Profil '${deletingChild!!.name}' akan dihapus.",
            onConfirm = {
                onDeleteChild(deletingChild!!)
                deletingChild = null
            },
            onDismiss = { deletingChild = null }
        )
    }

    if (activeChild != null && showGrowthDialog) {
        GrowthInputDialog(
            childId = activeChild.id,
            onDismiss = { showGrowthDialog = false },
            onSave = {
                onUpsertGrowth(it)
                showGrowthDialog = false
            }
        )
    }

    if (activeChild != null && showMilestoneDialog) {
        MilestoneDialog(
            childId = activeChild.id,
            onDismiss = { showMilestoneDialog = false },
            onSave = {
                onUpsertMilestone(it)
                showMilestoneDialog = false
            }
        )
    }

    if (activeChild != null && showActivityDialog) {
        ChildActivityDialog(
            childId = activeChild.id,
            onDismiss = { showActivityDialog = false },
            onSave = {
                onUpsertActivity(it)
                showActivityDialog = false
            }
        )
    }

    if (activeChild != null && showHealthDialog) {
        ChildHealthDialog(
            childId = activeChild.id,
            onDismiss = { showHealthDialog = false },
            onSave = {
                onUpsertHealth(it)
                showHealthDialog = false
            }
        )
    }
}

@Composable
private fun GrowthTab(
    child: ChildProfileEntity,
    records: List<ChildGrowthEntity>,
    isExpandedTablet: Boolean,
    onAdd: () -> Unit,
    onDelete: (ChildGrowthEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val nexusColors = LocalNexusColors.current
    var showWeightChart by remember { mutableStateOf(true) }

    val plots = remember(records, showWeightChart, child.birthDateMillis) {
        records.map { rec ->
            val ageM = Formatters.ageInMonths(child.birthDateMillis, rec.measuredAtMillis).toFloat()
            ChildMeasurementPlot(
                ageMonths = ageM,
                value = if (showWeightChart) rec.weightKg.toFloat() else rec.heightCm.toFloat(),
                label = Formatters.formatDate(rec.measuredAtMillis)
            )
        }
    }

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = showWeightChart, onClick = { showWeightChart = true }, label = { Text("Kurva Berat Badan (kg)") })
                    FilterChip(selected = !showWeightChart, onClick = { showWeightChart = false }, label = { Text("Kurva Tinggi Badan (cm)") })
                }
                Button(onClick = onAdd) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Input Pengukuran")
                }
            }
        }

        item {
            NexusCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (showWeightChart) "Grafik Berat Badan vs Kurva Standar WHO (${if (child.gender == "P") "Perempuan" else "Laki-laki"})"
                    else "Grafik Tinggi/Panjang Badan vs Kurva Standar WHO (${if (child.gender == "P") "Perempuan" else "Laki-laki"})",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(10.dp))
                WhoGrowthChart(
                    curve = if (showWeightChart) WhoGrowthStandards.getWeightCurve(child.gender) else WhoGrowthStandards.getHeightCurve(child.gender),
                    measurements = plots,
                    unitLabel = if (showWeightChart) "kg" else "cm"
                )
                records.lastOrNull()?.let { latest ->
                    val ageM = Formatters.ageInMonths(child.birthDateMillis, latest.measuredAtMillis)
                    Spacer(Modifier.height(10.dp))
                    Surface(shape = RoundedCornerShape(10.dp), color = nexusColors.softBlueSurface, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "Referensi Posisi Kurva WHO (${Formatters.formatDate(latest.measuredAtMillis)}):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text("• Berat (${latest.weightKg} kg): ${WhoGrowthStandards.evaluateWeightStatus(child.gender, ageM, latest.weightKg)}", style = MaterialTheme.typography.bodySmall)
                            Text("• Tinggi (${latest.heightCm} cm): ${WhoGrowthStandards.evaluateHeightStatus(child.gender, ageM, latest.heightCm)}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        if (records.isEmpty()) {
            item {
                NexusEmptyState(
                    icon = Icons.Default.MonitorWeight,
                    title = "Belum Ada Riwayat Pengukuran",
                    description = "Catat berat badan, tinggi/panjang badan, dan lingkar kepala untuk melihat tren terhadap kurva standar WHO.",
                    actionLabel = "Catat Pengukuran Pertama",
                    onAction = onAdd
                )
            }
        } else {
            items(records.reversed(), key = { it.id }) { rec ->
                NexusCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(Formatters.formatDate(rec.measuredAtMillis), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Berat: ${rec.weightKg} kg • Tinggi: ${rec.heightCm} cm" +
                                    if (rec.headCircumferenceCm > 0) " • Lingkar Kepala: ${rec.headCircumferenceCm} cm" else "",
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = JetBrainsMono
                            )
                            if (rec.notes.isNotBlank()) Text(rec.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDelete(rec) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = nexusColors.danger)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MilestonesTab(
    childId: Long,
    milestones: List<ChildMilestoneEntity>,
    onLoadTemplate: () -> Unit,
    onAdd: () -> Unit,
    onToggle: (ChildMilestoneEntity) -> Unit,
    onDelete: (ChildMilestoneEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val nexusColors = LocalNexusColors.current
    var selectedDomain by remember { mutableStateOf("Semua") }
    val filtered = milestones.filter { selectedDomain == "Semua" || it.domain == selectedDomain }

    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onLoadTemplate) {
                        Text("Muat Checklist Standar Usia")
                    }
                    Button(onClick = onAdd) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Tambah Milestone")
                    }
                }
                val done = milestones.count { it.isAchieved }
                NexusStatusChip("$done / ${milestones.size} Tercapai", nexusColors.successContainer, nexusColors.success)
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(selected = selectedDomain == "Semua", onClick = { selectedDomain = "Semua" }, label = { Text("Semua") })
                }
                items(MilestoneTemplates.domains) { d ->
                    FilterChip(selected = selectedDomain == d, onClick = { selectedDomain = d }, label = { Text(d) })
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                NexusEmptyState(
                    icon = Icons.Default.AutoAwesome,
                    title = "Belum Ada Milestone Perkembangan",
                    description = "Pantau perkembangan motorik kasar, motorik halus, bahasa, sosial-emosional, dan kognitif anak.",
                    actionLabel = "Muat Checklist Standar Usia",
                    onAction = onLoadTemplate
                )
            }
        } else {
            items(filtered, key = { it.id }) { m ->
                NexusCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Checkbox(checked = m.isAchieved, onCheckedChange = { onToggle(m) })
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                m.title,
                                style = MaterialTheme.typography.titleSmall,
                                textDecoration = if (m.isAchieved) TextDecoration.LineThrough else TextDecoration.None
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                NexusStatusChip(m.domain, nexusColors.softBlueSurface, MaterialTheme.colorScheme.onPrimaryContainer)
                                NexusStatusChip(m.ageBandMonths, nexusColors.subtleSurface, MaterialTheme.colorScheme.onSurface)
                            }
                            if (m.achievedAtMillis != null && m.isAchieved) {
                                Text("Tercapai: ${Formatters.formatDate(m.achievedAtMillis)}", style = MaterialTheme.typography.labelSmall, color = nexusColors.success)
                            }
                        }
                        IconButton(onClick = { onDelete(m) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = nexusColors.danger)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivitiesTab(
    activities: List<ChildActivityLogEntity>,
    isExpandedTablet: Boolean,
    onAdd: () -> Unit,
    onDelete: (ChildActivityLogEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val nexusColors = LocalNexusColors.current
    var typeFilter by remember { mutableStateOf("Semua") }
    val types = listOf("Semua", "Tidur", "Makan", "ASI/Susu", "MPASI", "Bermain", "Momen Penting")
    val filtered = activities.filter { typeFilter == "Semua" || it.activityType == typeFilter }

    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    items(types) { t ->
                        FilterChip(selected = typeFilter == t, onClick = { typeFilter = t }, label = { Text(t) })
                    }
                }
                Spacer(Modifier.width(8.dp))
                Button(onClick = onAdd) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Catat Aktivitas")
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                NexusEmptyState(
                    icon = Icons.Default.Toys,
                    title = "Belum Ada Catatan Aktivitas",
                    description = "Catat jadwal tidur, makan, ASI/susu, menu MPASI, aktivitas bermain, dan dokumentasi foto momen penting.",
                    actionLabel = "Catat Aktivitas Sekarang",
                    onAction = onAdd
                )
            }
        } else {
            val cols = if (isExpandedTablet) 2 else 1
            items(filtered.chunked(cols)) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { act ->
                        NexusCard(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                                if (!act.photoUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = File(act.photoUri),
                                        contentDescription = act.title,
                                        modifier = Modifier.size(68.dp).clip(RoundedCornerShape(12.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        NexusStatusChip(act.activityType, nexusColors.softBlueSurface, MaterialTheme.colorScheme.onPrimaryContainer)
                                        Text(Formatters.formatDateTime(act.timestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(act.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (act.detail.isNotBlank()) Text(act.detail, style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { onDelete(act) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = nexusColors.danger)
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

@Composable
private fun HealthTab(
    childId: Long,
    records: List<ChildHealthEntity>,
    onLoadImmunizationRef: () -> Unit,
    onAdd: () -> Unit,
    onToggle: (ChildHealthEntity) -> Unit,
    onDelete: (ChildHealthEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val nexusColors = LocalNexusColors.current
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Surface(shape = RoundedCornerShape(14.dp), color = nexusColors.softBlueSurface, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.HealthAndSafety, contentDescription = null, tint = nexusColors.softBlueAccent)
                    Text(
                        "Catatan kesehatan ini bersifat dokumentasi pribadi keluarga, bukan alat diagnosis medis. Konsultasikan selalu dengan dokter anak atau tenaga kesehatan.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                OutlinedButton(onClick = onLoadImmunizationRef) {
                    Text("Tambah Referensi Jadwal Imunisasi")
                }
                Button(onClick = onAdd) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Tambah Catatan")
                }
            }
        }
        if (records.isEmpty()) {
            item {
                NexusEmptyState(
                    icon = Icons.Default.Vaccines,
                    title = "Belum Ada Catatan Kesehatan",
                    description = "Simpan jadwal imunisasi, riwayat pemeriksaan dokter, serta pengingat vitamin atau obat.",
                    actionLabel = "Tambah Jadwal Kesehatan",
                    onAction = onAdd
                )
            }
        } else {
            items(records, key = { it.id }) { rec ->
                NexusCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Checkbox(checked = rec.isCompleted, onCheckedChange = { onToggle(rec) })
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(rec.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                NexusStatusChip(rec.recordType, nexusColors.subtleSurface, MaterialTheme.colorScheme.onSurface)
                            }
                            Text(
                                "Jadwal: ${Formatters.formatDate(rec.scheduledDateMillis)}" +
                                    if (rec.providerOrDose.isNotBlank()) " • ${rec.providerOrDose}" else "",
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (rec.notes.isNotBlank()) Text(rec.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDelete(rec) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = nexusColors.danger)
                        }
                    }
                }
            }
        }
    }
}
