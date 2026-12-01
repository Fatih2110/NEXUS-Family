package com.example.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.data.local.ChildGrowthEntity
import com.example.data.local.ChildMilestoneEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.FinanceTransactionEntity
import com.example.data.local.HouseTaskEntity
import com.example.data.local.InstallmentEntity
import com.example.data.local.SavingsGoalEntity

data class FamilyReportSummary(
    val familyName: String,
    val currencyCode: String,
    val totalIncome: Long,
    val totalExpense: Long,
    val balance: Long,
    val topExpenseCategory: String,
    val topExpenseAmount: Long,
    val savingsGoals: List<SavingsGoalEntity>,
    val installments: List<InstallmentEntity>,
    val completedHouseTasks: Int,
    val totalHouseTasks: Int,
    val children: List<ChildProfileEntity>,
    val growthRecords: List<ChildGrowthEntity>,
    val milestones: List<ChildMilestoneEntity>,
    val transactions: List<FinanceTransactionEntity>,
    val houseTasks: List<HouseTaskEntity>
)

object ReportExporter {

    fun exportPdf(context: Context, uri: Uri, report: FamilyReportSummary): Boolean {
        return try {
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            var page = document.startPage(pageInfo)
            var canvas = page.canvas
            var y = 48f

            val headerPaint = Paint().apply {
                color = Color.rgb(16, 33, 58)
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subHeaderPaint = Paint().apply {
                color = Color.rgb(90, 141, 238)
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val sectionPaint = Paint().apply {
                color = Color.rgb(16, 33, 58)
                textSize = 14f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(40, 50, 65)
                textSize = 11f
            }
            val linePaint = Paint().apply {
                color = Color.rgb(220, 215, 200)
                strokeWidth = 1f
            }

            fun checkNewPage() {
                if (y > 780f) {
                    document.finishPage(page)
                    page = document.startPage(pageInfo)
                    canvas = page.canvas
                    y = 48f
                }
            }

            canvas.drawText("HOME NEXUS — LAPORAN KELUARGA", 40f, y, headerPaint)
            y += 18f
            val famLabel = report.familyName.ifBlank { "Keluarga" }
            canvas.drawText("$famLabel  |  Dicetak: ${Formatters.formatDateTime(System.currentTimeMillis())}", 40f, y, subHeaderPaint)
            y += 14f
            canvas.drawLine(40f, y, 555f, y, linePaint)
            y += 24f

            // Finance Section
            canvas.drawText("1. Ringkasan Keuangan Keluarga", 40f, y, sectionPaint)
            y += 18f
            canvas.drawText("Total Pemasukan : ${Formatters.formatCurrency(report.totalIncome, report.currencyCode)}", 48f, y, bodyPaint); y += 16f
            canvas.drawText("Total Pengeluaran: ${Formatters.formatCurrency(report.totalExpense, report.currencyCode)}", 48f, y, bodyPaint); y += 16f
            canvas.drawText("Saldo Bersih    : ${Formatters.formatCurrency(report.balance, report.currencyCode)}", 48f, y, bodyPaint); y += 16f
            canvas.drawText("Pengeluaran Terbesar: ${report.topExpenseCategory} (${Formatters.formatCurrency(report.topExpenseAmount, report.currencyCode)})", 48f, y, bodyPaint)
            y += 24f

            // Savings Section
            checkNewPage()
            canvas.drawText("2. Target Tabungan (${report.savingsGoals.size})", 40f, y, sectionPaint)
            y += 18f
            if (report.savingsGoals.isEmpty()) {
                canvas.drawText("Belum ada target tabungan tercatat.", 48f, y, bodyPaint); y += 16f
            } else {
                report.savingsGoals.forEach { g ->
                    checkNewPage()
                    val pct = if (g.targetAmountIdr > 0) ((g.currentAmountIdr * 100) / g.targetAmountIdr).toInt() else 0
                    canvas.drawText("- ${g.name} (${g.category}): ${Formatters.formatCurrency(g.currentAmountIdr, report.currencyCode)} / ${Formatters.formatCurrency(g.targetAmountIdr, report.currencyCode)} ($pct%)", 48f, y, bodyPaint)
                    y += 16f
                }
            }
            y += 12f

            // Installments Section
            checkNewPage()
            canvas.drawText("3. Progress Cicilan (${report.installments.size})", 40f, y, sectionPaint)
            y += 18f
            if (report.installments.isEmpty()) {
                canvas.drawText("Tidak ada cicilan aktif.", 48f, y, bodyPaint); y += 16f
            } else {
                report.installments.forEach { inst ->
                    checkNewPage()
                    canvas.drawText("- ${inst.name}: Sisa ${Formatters.formatCurrency(inst.remainingLiabilityIdr, report.currencyCode)} (Cicilan ${inst.paidMonths}/${inst.totalMonths} bln)", 48f, y, bodyPaint)
                    y += 16f
                }
            }
            y += 12f

            // House Tasks
            checkNewPage()
            canvas.drawText("4. Manajemen Rumah Tangga", 40f, y, sectionPaint)
            y += 18f
            canvas.drawText("Pekerjaan Rumah Selesai: ${report.completedHouseTasks} dari ${report.totalHouseTasks} tugas", 48f, y, bodyPaint)
            y += 24f

            // Child Development
            checkNewPage()
            canvas.drawText("5. Perkembangan Anak (${report.children.size})", 40f, y, sectionPaint)
            y += 18f
            if (report.children.isEmpty()) {
                canvas.drawText("Belum ada profil anak terdaftar.", 48f, y, bodyPaint); y += 16f
            } else {
                report.children.forEach { child ->
                    checkNewPage()
                    val latestGrowth = report.growthRecords.filter { it.childId == child.id }.maxByOrNull { it.measuredAtMillis }
                    val achievedCount = report.milestones.count { it.childId == child.id && it.isAchieved }
                    val totalMilestones = report.milestones.count { it.childId == child.id }
                    val growthText = if (latestGrowth != null) {
                        "BB ${latestGrowth.weightKg} kg, TB ${latestGrowth.heightCm} cm"
                    } else "Belum ada pengukuran"
                    canvas.drawText("- ${child.name} (${Formatters.calculateAgeLabel(child.birthDateMillis)}): $growthText | Milestone: $achievedCount/$totalMilestones", 48f, y, bodyPaint)
                    y += 16f
                }
            }

            document.finishPage(page)
            context.contentResolver.openOutputStream(uri)?.use { out ->
                document.writeTo(out)
            }
            document.close()
            true
        } catch (_: Exception) {
            false
        }
    }

    fun exportCsv(context: Context, uri: Uri, report: FamilyReportSummary): Boolean {
        return try {
            val sb = StringBuilder()
            sb.append('\uFEFF') // UTF-8 BOM for Excel compatibility
            sb.appendLine("HOME NEXUS - LAPORAN KELUARGA,${escapeCsv(report.familyName)}")
            sb.appendLine("Tanggal Ekspor,${Formatters.formatDateTime(System.currentTimeMillis())}")
            sb.appendLine()
            sb.appendLine("RINGKASAN KEUANGAN")
            sb.appendLine("Total Pemasukan,${report.totalIncome}")
            sb.appendLine("Total Pengeluaran,${report.totalExpense}")
            sb.appendLine("Saldo,${report.balance}")
            sb.appendLine("Pengeluaran Terbesar,${escapeCsv(report.topExpenseCategory)},${report.topExpenseAmount}")
            sb.appendLine()
            sb.appendLine("DAFTAR TRANSAKSI")
            sb.appendLine("Tanggal,Tipe,Kategori,Nominal,Metode,Keterangan")
            report.transactions.forEach { tx ->
                sb.appendLine("${Formatters.formatDate(tx.dateMillis)},${tx.type},${escapeCsv(tx.category)},${tx.amountIdr},${escapeCsv(tx.paymentMethod)},${escapeCsv(tx.description)}")
            }
            sb.appendLine()
            sb.appendLine("TARGET TABUNGAN")
            sb.appendLine("Nama Target,Kategori,Terkumpul,Target")
            report.savingsGoals.forEach { g ->
                sb.appendLine("${escapeCsv(g.name)},${escapeCsv(g.category)},${g.currentAmountIdr},${g.targetAmountIdr}")
            }
            sb.appendLine()
            sb.appendLine("CICILAN")
            sb.appendLine("Nama Cicilan,Total Kewajiban,Cicilan/Bulan,Sisa Kewajiban,Jatuh Tempo Tgl")
            report.installments.forEach { i ->
                sb.appendLine("${escapeCsv(i.name)},${i.totalLiabilityIdr},${i.monthlyAmountIdr},${i.remainingLiabilityIdr},${i.dueDayOfMonth}")
            }
            sb.appendLine()
            sb.appendLine("PEKERJAAN RUMAH")
            sb.appendLine("Tugas,Kategori,Frekuensi,Penanggung Jawab,Selesai")
            report.houseTasks.forEach { t ->
                sb.appendLine("${escapeCsv(t.title)},${escapeCsv(t.category)},${escapeCsv(t.frequency)},${escapeCsv(t.assignee)},${t.isCompleted}")
            }

            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(sb.toString().toByteArray(Charsets.UTF_8))
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun escapeCsv(value: String): String {
        val clean = value.replace("\"", "\"\"")
        return "\"$clean\""
    }
}
