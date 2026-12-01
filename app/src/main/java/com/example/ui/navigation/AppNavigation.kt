package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.CreditScore
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChildCare
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.CreditScore
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

enum class MenuGroup(val title: String) {
    OVERVIEW("UTAMA"),
    HOME("RUMAH TANGGA"),
    FAMILY("KELUARGA & ANAK"),
    FINANCE("KEUANGAN"),
    PLANNING("JADWAL & MEMORI"),
    SYSTEM("SISTEM")
}

enum class NexusMenu(
    val routeId: String,
    val label: String,
    val shortLabel: String,
    val subtitle: String,
    val group: MenuGroup,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DASHBOARD(
        routeId = "dashboard",
        label = "Home Dashboard",
        shortLabel = "Beranda",
        subtitle = "Pusat kendali & ringkasan hari ini",
        group = MenuGroup.OVERVIEW,
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard
    ),
    HOUSE_MANAGEMENT(
        routeId = "house_management",
        label = "House Management",
        shortLabel = "Rumah",
        subtitle = "Jadwal tugas, penanggung jawab & riwayat",
        group = MenuGroup.HOME,
        selectedIcon = Icons.Filled.CleaningServices,
        unselectedIcon = Icons.Outlined.CleaningServices
    ),
    HOUSE_INVENTORY(
        routeId = "house_inventory",
        label = "House Inventory",
        shortLabel = "Stok",
        subtitle = "Stok kebutuhan rumah & peringatan menipis",
        group = MenuGroup.HOME,
        selectedIcon = Icons.Filled.Inventory2,
        unselectedIcon = Icons.Outlined.Inventory2
    ),
    SHOPPING_LIST(
        routeId = "shopping_list",
        label = "Shopping List",
        shortLabel = "Belanja",
        subtitle = "Kebutuhan pokok, tambahan & riwayat belanja",
        group = MenuGroup.HOME,
        selectedIcon = Icons.Filled.ShoppingCart,
        unselectedIcon = Icons.Outlined.ShoppingCart
    ),
    CHILD_DEVELOPMENT(
        routeId = "child_development",
        label = "Child Development",
        shortLabel = "Anak",
        subtitle = "Pertumbuhan WHO, milestone, aktivitas & kesehatan",
        group = MenuGroup.FAMILY,
        selectedIcon = Icons.Filled.ChildCare,
        unselectedIcon = Icons.Outlined.ChildCare
    ),
    FAMILY_FINANCE(
        routeId = "family_finance",
        label = "Family Finance",
        shortLabel = "Keuangan",
        subtitle = "Pemasukan, pengeluaran, anggaran & asisten pintar",
        group = MenuGroup.FINANCE,
        selectedIcon = Icons.Filled.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet
    ),
    SAVINGS(
        routeId = "savings",
        label = "Savings",
        shortLabel = "Tabungan",
        subtitle = "Target dana darurat, pendidikan & impian",
        group = MenuGroup.FINANCE,
        selectedIcon = Icons.Filled.Savings,
        unselectedIcon = Icons.Outlined.Savings
    ),
    INSTALLMENTS(
        routeId = "installments",
        label = "Installments",
        shortLabel = "Cicilan",
        subtitle = "Kewajiban bulanan, jatuh tempo & pelunasan",
        group = MenuGroup.FINANCE,
        selectedIcon = Icons.Filled.CreditScore,
        unselectedIcon = Icons.Outlined.CreditScore
    ),
    FAMILY_CALENDAR(
        routeId = "family_calendar",
        label = "Family Calendar",
        shortLabel = "Kalender",
        subtitle = "Agenda harian, mingguan & bulanan keluarga",
        group = MenuGroup.PLANNING,
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth
    ),
    SMART_REMINDER(
        routeId = "smart_reminder",
        label = "Smart Reminder",
        shortLabel = "Pengingat",
        subtitle = "Notifikasi lokal tagihan, imunisasi & agenda",
        group = MenuGroup.PLANNING,
        selectedIcon = Icons.Filled.NotificationsActive,
        unselectedIcon = Icons.Outlined.NotificationsActive
    ),
    FAMILY_NOTES(
        routeId = "family_notes",
        label = "Family Notes",
        shortLabel = "Catatan",
        subtitle = "Catatan keluarga, ide kegiatan & dokumentasi",
        group = MenuGroup.PLANNING,
        selectedIcon = Icons.Filled.Description,
        unselectedIcon = Icons.Outlined.Description
    ),
    FAMILY_TIMELINE(
        routeId = "family_timeline",
        label = "Family Timeline",
        shortLabel = "Timeline",
        subtitle = "Perjalanan momen & pencapaian keluarga",
        group = MenuGroup.PLANNING,
        selectedIcon = Icons.Filled.HistoryEdu,
        unselectedIcon = Icons.Outlined.HistoryEdu
    ),
    HABIT_TRACKER(
        routeId = "habit_tracker",
        label = "Family Habit Tracker",
        shortLabel = "Kebiasaan",
        subtitle = "Kebiasaan, Family Goals, Achievement & Review",
        group = MenuGroup.FAMILY,
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder
    ),
    FAMILY_REPORT(
        routeId = "family_report",
        label = "Family Report",
        shortLabel = "Laporan",
        subtitle = "Laporan visual & ekspor PDF / CSV Excel",
        group = MenuGroup.SYSTEM,
        selectedIcon = Icons.Filled.Assessment,
        unselectedIcon = Icons.Outlined.Assessment
    ),
    SETTINGS(
        routeId = "settings",
        label = "Settings",
        shortLabel = "Pengaturan",
        subtitle = "Profil, PIN keamanan, tema & backup SQLite",
        group = MenuGroup.SYSTEM,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
}
