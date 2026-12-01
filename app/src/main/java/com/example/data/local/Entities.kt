package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "family_profile")
data class FamilyProfileEntity(
    @PrimaryKey val id: Int = 1,
    val familyName: String = "",
    val city: String = "Jakarta",
    val currencyCode: String = "IDR",
    val darkMode: Boolean = false,
    val pinHash: String = "",
    val lockFinancePage: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "family_members")
data class FamilyMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val role: String, // Ayah, Ibu, Anak, Lainnya
    val birthDateMillis: Long? = null,
    val photoUri: String? = null,
    val notes: String = ""
)

@Entity(tableName = "house_tasks")
data class HouseTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // Menyapu & Mengepel, Mencuci, Memasak, Membersihkan Kamar, Membersihkan Kamar Mandi, Membersihkan Dapur, Membuang Sampah, Perawatan Kendaraan, Lainnya
    val frequency: String, // Harian, Mingguan, Bulanan
    val assignee: String,
    val scheduledTime: String = "08:00",
    val isCompleted: Boolean = false,
    val lastCompletedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "task_history")
data class TaskHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long,
    val taskTitle: String,
    val category: String,
    val completedBy: String,
    val completedAt: Long = System.currentTimeMillis(),
    val notes: String = ""
)

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val quantity: Double,
    val unit: String,
    val minStock: Double,
    val unitPriceIdr: Long = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val quantity: Double,
    val unit: String,
    val estimatedPriceIdr: Long,
    val priorityType: String, // POKOK or TAMBAHAN
    val isPurchased: Boolean = false,
    val purchasedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "child_profiles")
data class ChildProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val photoUri: String? = null,
    val birthDateMillis: Long,
    val gender: String, // "L" (Laki-laki) or "P" (Perempuan)
    val importantNotes: String = ""
)

@Entity(tableName = "child_growth")
data class ChildGrowthEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: Long,
    val measuredAtMillis: Long,
    val weightKg: Double,
    val heightCm: Double,
    val headCircumferenceCm: Double = 0.0,
    val notes: String = ""
)

@Entity(tableName = "child_milestones")
data class ChildMilestoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: Long,
    val domain: String, // Motorik Kasar, Motorik Halus, Bahasa & Komunikasi, Sosial & Emosional, Kognitif
    val ageBandMonths: String,
    val title: String,
    val isAchieved: Boolean = false,
    val achievedAtMillis: Long? = null,
    val notes: String = ""
)

@Entity(tableName = "child_activities")
data class ChildActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: Long,
    val activityType: String, // Tidur, Makan, ASI/Susu, MPASI, Bermain, Momen Penting
    val title: String,
    val detail: String,
    val photoUri: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "child_health")
data class ChildHealthEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: Long,
    val recordType: String, // Imunisasi, Pemeriksaan, Vitamin & Obat, Catatan Kesehatan
    val title: String,
    val scheduledDateMillis: Long,
    val isCompleted: Boolean = false,
    val completedDateMillis: Long? = null,
    val providerOrDose: String = "",
    val notes: String = ""
)

@Entity(tableName = "finance_transactions")
data class FinanceTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // INCOME or EXPENSE
    val category: String,
    val amountIdr: Long,
    val dateMillis: Long,
    val paymentMethod: String, // Tunai, Transfer Bank, QRIS, Kartu Debit, E-Wallet
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "monthly_budgets")
data class MonthlyBudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val monthKey: String, // yyyy-MM
    val limitAmountIdr: Long
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String, // Dana Darurat, Pendidikan Anak, Liburan, Kendaraan, Pembelian Barang, Lainnya
    val targetAmountIdr: Long,
    val currentAmountIdr: Long = 0,
    val targetDateMillis: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "savings_deposits")
data class SavingsDepositEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,
    val amountIdr: Long,
    val dateMillis: Long = System.currentTimeMillis(),
    val note: String = ""
)

@Entity(tableName = "installments")
data class InstallmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val totalLiabilityIdr: Long,
    val monthlyAmountIdr: Long,
    val dueDayOfMonth: Int,
    val remainingLiabilityIdr: Long,
    val totalMonths: Int = 12,
    val paidMonths: Int = 0,
    val lastPaidMonthKey: String = "",
    val notes: String = ""
)

@Entity(tableName = "installment_payments")
data class InstallmentPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val installmentId: Long,
    val amountIdr: Long,
    val paidAtMillis: Long = System.currentTimeMillis(),
    val note: String = ""
)

@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // Agenda Keluarga, Jadwal Anak, Imunisasi, Belanja, Pembayaran, Pekerjaan Rumah, Acara Keluarga, Ulang Tahun
    val dateMillis: Long,
    val timeLabel: String = "09:00",
    val location: String = "",
    val notes: String = ""
)

@Entity(tableName = "smart_reminders")
data class SmartReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // Tagihan, Cicilan, Pekerjaan Rumah, Jadwal Anak, Imunisasi, Belanja, Agenda Keluarga
    val triggerAtMillis: Long,
    val repeatRule: String = "Sekali", // Sekali, Harian, Mingguan, Bulanan
    val isEnabled: Boolean = true,
    val isCompleted: Boolean = false,
    val notes: String = ""
)

@Entity(tableName = "family_notes")
data class FamilyNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String, // Catatan Keluarga, Perkembangan Anak, Ide Kegiatan, Rencana Keluarga
    val photoUri: String? = null,
    val isPinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "timeline_events")
data class TimelineEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // Foto Anak, Momen Pertama, Perkembangan Anak, Acara Keluarga, Perjalanan, Pencapaian Penting
    val eventDateMillis: Long,
    val description: String = "",
    val memberName: String = "",
    val photoUri: String? = null
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String, // Minum Air, Olahraga, Membaca, Membersihkan Rumah, Aktivitas Bersama Anak, Kebiasaan Positif
    val targetPerWeek: Int = 7,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0
)

@Entity(tableName = "habit_logs")
data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val dateKey: String, // yyyy-MM-dd
    val completed: Boolean = true
)

@Entity(tableName = "family_goals")
data class FamilyGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val progressPercent: Int = 0,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "family_achievements")
data class AchievementEntity(
    @PrimaryKey val code: String,
    val title: String,
    val description: String,
    val unlockedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_checklist")
data class DailyChecklistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dateKey: String,
    val isChecked: Boolean = false
)

@Entity(tableName = "monthly_reviews")
data class MonthlyReviewEntity(
    @PrimaryKey val monthKey: String,
    val highlights: String,
    val lessonsLearned: String,
    val nextMonthFocus: String,
    val rating: Int = 5,
    val updatedAt: Long = System.currentTimeMillis()
)
