package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import com.example.util.Formatters
import com.example.util.WhoCurvePoint
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max

data class MonthlyFinanceBarData(
    val label: String,
    val income: Long,
    val expense: Long
)

@Composable
fun FinanceBarChart(
    data: List<MonthlyFinanceBarData>,
    currencyCode: String,
    modifier: Modifier = Modifier
) {
    var selectedIndex by remember(data) { mutableStateOf(data.lastIndex.coerceAtLeast(0)) }
    val incomeColor = LocalNexusColors.current.success
    val expenseColor = LocalNexusColors.current.danger
    val gridColor = LocalNexusColors.current.cardBorder

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (data.isEmpty()) {
            Text(
                "Belum ada data transaksi untuk grafik.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return
        }
        val selected = data.getOrNull(selectedIndex) ?: data.last()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Periode: ${selected.label}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "+ ${Formatters.formatCompactCurrency(selected.income, currencyCode)}",
                    color = incomeColor,
                    fontFamily = JetBrainsMono,
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    "- ${Formatters.formatCompactCurrency(selected.expense, currencyCode)}",
                    color = expenseColor,
                    fontFamily = JetBrainsMono,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        val maxVal = max(1L, data.maxOf { max(it.income, it.expense) }).toFloat()
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .pointerInput(data) {
                    detectTapGestures { offset ->
                        if (data.isNotEmpty()) {
                            val groupWidth = size.width.toFloat() / data.size
                            val idx = (offset.x / groupWidth).toInt().coerceIn(0, data.lastIndex)
                            selectedIndex = idx
                        }
                    }
                }
        ) {
            val h = size.height
            val w = size.width
            repeat(4) { i ->
                val y = h * (i / 3f)
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
            }
            val groupW = w / data.size
            val barW = (groupW * 0.28f).coerceIn(10f, 34f)
            data.forEachIndexed { idx, item ->
                val centerX = groupW * idx + groupW / 2f
                val incH = (item.income / maxVal) * (h - 12f)
                val expH = (item.expense / maxVal) * (h - 12f)
                val alpha = if (idx == selectedIndex) 1f else 0.65f
                drawRoundRect(
                    color = incomeColor.copy(alpha = alpha),
                    topLeft = Offset(centerX - barW - 3f, h - incH),
                    size = Size(barW, incH),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = expenseColor.copy(alpha = alpha),
                    topLeft = Offset(centerX + 3f, h - expH),
                    size = Size(barW, expH),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            data.forEachIndexed { idx, item ->
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (idx == selectedIndex) FontWeight.Bold else FontWeight.Normal,
                    color = if (idx == selectedIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { selectedIndex = idx }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

data class DonutSlice(val label: String, val amount: Long, val color: Color)

@Composable
fun ExpenseDonutChart(
    slices: List<DonutSlice>,
    currencyCode: String,
    modifier: Modifier = Modifier
) {
    val total = slices.sumOf { it.amount }.coerceAtLeast(1L)
    var selected by remember(slices) { mutableStateOf(0) }

    if (slices.isEmpty()) {
        Text(
            "Belum ada pengeluaran tercatat.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }

    val activeSlice = slices.getOrNull(selected) ?: slices.first()
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(150.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(slices) {
                        detectTapGestures { offset ->
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val dx = offset.x - cx
                            val dy = offset.y - cy
                            if (hypot(dx, dy) > 20f) {
                                var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                                if (angle < 0f) angle += 360f
                                var acc = 0f
                                slices.forEachIndexed { idx, s ->
                                    val sweep = (s.amount.toFloat() / total) * 360f
                                    if (angle in acc..(acc + sweep)) {
                                        selected = idx
                                        return@detectTapGestures
                                    }
                                    acc += sweep
                                }
                            }
                        }
                    }
            ) {
                var startAngle = -90f
                val strokeW = 24.dp.toPx()
                slices.forEachIndexed { idx, s ->
                    val sweep = (s.amount.toFloat() / total) * 360f
                    drawArc(
                        color = s.color,
                        startAngle = startAngle,
                        sweepAngle = max(2f, sweep - 2f),
                        useCenter = false,
                        style = Stroke(width = if (idx == selected) strokeW + 5f else strokeW, cap = StrokeCap.Butt)
                    )
                    startAngle += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val pct = ((activeSlice.amount * 100f) / total).toInt()
                Text("$pct%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    Formatters.formatCompactCurrency(activeSlice.amount, currencyCode),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMono,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            slices.take(6).forEachIndexed { idx, s ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { selected = idx }
                        .background(if (idx == selected) LocalNexusColors.current.subtleSurface else Color.Transparent)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(s.color))
                        Text(s.label, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                    }
                    Text(
                        Formatters.formatCompactCurrency(s.amount, currencyCode),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMono
                    )
                }
            }
        }
    }
}

data class ChildMeasurementPlot(
    val ageMonths: Float,
    val value: Float,
    val label: String
)

@Composable
fun WhoGrowthChart(
    curve: List<WhoCurvePoint>,
    measurements: List<ChildMeasurementPlot>,
    unitLabel: String,
    modifier: Modifier = Modifier
) {
    var selectedPlot by remember(measurements) { mutableStateOf(measurements.lastOrNull()) }
    val bandColor = SoftBlue.copy(alpha = 0.16f)
    val medianColor = SoftBlue
    val p3p97Color = AmberWarning.copy(alpha = 0.65f)
    val childLineColor = LocalNexusColors.current.success
    val gridColor = LocalNexusColors.current.cardBorder

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                LegendDot(childLineColor, "Data Anak")
                LegendDot(medianColor, "WHO P50")
                LegendDot(p3p97Color, "WHO P3–P97")
            }
            if (selectedPlot != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = LocalNexusColors.current.softBlueSurface
                ) {
                    Text(
                        text = "${selectedPlot!!.label}: ${selectedPlot!!.value} $unitLabel (${selectedPlot!!.ageMonths.toInt()} bln)",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMono,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        val maxMonth = max(24f, max(curve.last().month, measurements.maxOfOrNull { it.ageMonths } ?: 12f)).coerceAtMost(60f)
        val minVal = curve.first().p3 * 0.85f
        val maxVal = max(curve.last().p97, measurements.maxOfOrNull { it.value } ?: curve.last().p97) * 1.08f

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .pointerInput(measurements) {
                    detectTapGestures { tap ->
                        if (measurements.isNotEmpty()) {
                            selectedPlot = measurements.minByOrNull { pt ->
                                val px = (pt.ageMonths / maxMonth) * size.width
                                kotlin.math.abs(px - tap.x)
                            }
                        }
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            fun xOf(m: Float) = (m.coerceIn(0f, maxMonth) / maxMonth) * w
            fun yOf(v: Float) = h - ((v - minVal) / max(1f, maxVal - minVal)) * h

            repeat(5) { idx ->
                val y = h * (idx / 4f)
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
            }

            val visibleCurve = curve.filter { it.month <= maxMonth + 6f }
            if (visibleCurve.size >= 2) {
                // Shaded P15..P85 optimal band
                val bandPath = Path().apply {
                    moveTo(xOf(visibleCurve.first().month), yOf(visibleCurve.first().p85))
                    visibleCurve.forEach { lineTo(xOf(it.month), yOf(it.p85)) }
                    visibleCurve.reversed().forEach { lineTo(xOf(it.month), yOf(it.p15)) }
                    close()
                }
                drawPath(bandPath, color = bandColor)

                // P3 and P97 dashed guides
                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                val p3Path = Path().apply {
                    visibleCurve.forEachIndexed { idx, pt ->
                        if (idx == 0) moveTo(xOf(pt.month), yOf(pt.p3)) else lineTo(xOf(pt.month), yOf(pt.p3))
                    }
                }
                val p97Path = Path().apply {
                    visibleCurve.forEachIndexed { idx, pt ->
                        if (idx == 0) moveTo(xOf(pt.month), yOf(pt.p97)) else lineTo(xOf(pt.month), yOf(pt.p97))
                    }
                }
                val p50Path = Path().apply {
                    visibleCurve.forEachIndexed { idx, pt ->
                        if (idx == 0) moveTo(xOf(pt.month), yOf(pt.p50)) else lineTo(xOf(pt.month), yOf(pt.p50))
                    }
                }
                drawPath(p3Path, color = p3p97Color, style = Stroke(width = 1.5.dp.toPx(), pathEffect = dash))
                drawPath(p97Path, color = p3p97Color, style = Stroke(width = 1.5.dp.toPx(), pathEffect = dash))
                drawPath(p50Path, color = medianColor, style = Stroke(width = 2.dp.toPx()))
            }

            if (measurements.isNotEmpty()) {
                val sorted = measurements.sortedBy { it.ageMonths }
                if (sorted.size >= 2) {
                    val childPath = Path().apply {
                        sorted.forEachIndexed { idx, pt ->
                            if (idx == 0) moveTo(xOf(pt.ageMonths), yOf(pt.value))
                            else lineTo(xOf(pt.ageMonths), yOf(pt.value))
                        }
                    }
                    drawPath(childPath, color = childLineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                }
                sorted.forEach { pt ->
                    val center = Offset(xOf(pt.ageMonths), yOf(pt.value))
                    drawCircle(color = Color.White, radius = 6.dp.toPx(), center = center)
                    drawCircle(color = childLineColor, radius = 4.5.dp.toPx(), center = center)
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun HabitConsistencyChart(
    dayLabels: List<String>,
    counts: List<Int>,
    maxCount: Int,
    modifier: Modifier = Modifier
) {
    val barColor = LocalNexusColors.current.softBlueAccent
    val bgBar = LocalNexusColors.current.subtleSurface
    val safeMax = max(1, maxCount)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(130.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        dayLabels.forEachIndexed { idx, label ->
            val count = counts.getOrElse(idx) { 0 }
            val ratio = (count.toFloat() / safeMax).coerceIn(0f, 1f)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.fillMaxHeight()
            ) {
                Text(
                    "$count",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMono,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(78.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(bgBar),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(ratio)
                            .clip(RoundedCornerShape(8.dp))
                            .background(barColor)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(label, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
