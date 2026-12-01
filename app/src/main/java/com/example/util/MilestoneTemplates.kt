package com.example.util

data class MilestoneTemplate(
    val domain: String,
    val ageBandMonths: String,
    val title: String
)

data class InventoryTemplate(
    val name: String,
    val category: String,
    val unit: String,
    val minStock: Double,
    val defaultPrice: Long
)

object MilestoneTemplates {
    val domains = listOf(
        "Motorik Kasar",
        "Motorik Halus",
        "Bahasa & Komunikasi",
        "Sosial & Emosional",
        "Kognitif"
    )

    val ageBands = listOf(
        "0-3 Bulan",
        "4-6 Bulan",
        "7-9 Bulan",
        "10-12 Bulan",
        "1-2 Tahun",
        "2-3 Tahun",
        "3-5 Tahun"
    )

    val milestoneCatalog = listOf(
        MilestoneTemplate("Motorik Kasar", "0-3 Bulan", "Mengangkat kepala saat tengkurap"),
        MilestoneTemplate("Sosial & Emosional", "0-3 Bulan", "Tersenyum sosial saat diajak bicara"),
        MilestoneTemplate("Bahasa & Komunikasi", "0-3 Bulan", "Mengeluarkan suara vokal (cooing)"),
        MilestoneTemplate("Motorik Kasar", "4-6 Bulan", "Berguling dari tengkurap ke telentang"),
        MilestoneTemplate("Motorik Halus", "4-6 Bulan", "Meraih dan menggenggam mainan"),
        MilestoneTemplate("Motorik Kasar", "7-9 Bulan", "Duduk tanpa penopang dengan stabil"),
        MilestoneTemplate("Bahasa & Komunikasi", "7-9 Bulan", "Mengoceh suku kata (babbling mama/papa)"),
        MilestoneTemplate("Motorik Halus", "10-12 Bulan", "Menjimpit benda kecil dengan ibu jari dan telunjuk"),
        MilestoneTemplate("Motorik Kasar", "10-12 Bulan", "Berdiri berpegangan dan mulai melangkah"),
        MilestoneTemplate("Motorik Kasar", "1-2 Tahun", "Berjalan mandiri dengan seimbang"),
        MilestoneTemplate("Bahasa & Komunikasi", "1-2 Tahun", "Mengucapkan 10-20 kata bermakna"),
        MilestoneTemplate("Kognitif", "1-2 Tahun", "Menunjuk benda atau anggota tubuh yang ditanya"),
        MilestoneTemplate("Motorik Kasar", "2-3 Tahun", "Berlari dan melompat dengan dua kaki"),
        MilestoneTemplate("Bahasa & Komunikasi", "2-3 Tahun", "Menyusun kalimat sederhana 2-3 kata"),
        MilestoneTemplate("Sosial & Emosional", "2-3 Tahun", "Bermain bersama teman sebaya"),
        MilestoneTemplate("Motorik Halus", "3-5 Tahun", "Menggambar lingkaran dan memegang krayon dengan baik"),
        MilestoneTemplate("Kognitif", "3-5 Tahun", "Mengenal warna dasar dan berhitung sederhana")
    )

    val immunizationReference = listOf(
        "Hepatitis B (HB-0)" to "Saat lahir (< 24 jam)",
        "BCG & Polio Tetes 1" to "Usia 1 bulan",
        "DPT-HB-Hib 1, Polio 2, PCV 1, Rotavirus 1" to "Usia 2 bulan",
        "DPT-HB-Hib 2, Polio 3, PCV 2, Rotavirus 2" to "Usia 3 bulan",
        "DPT-HB-Hib 3, Polio 4, IPV 1, Rotavirus 3" to "Usia 4 bulan",
        "Campak-Rubella (MR) & IPV 2" to "Usia 9 bulan",
        "PCV 3" to "Usia 12 bulan",
        "DPT-HB-Hib Lanjutan & MR Lanjutan" to "Usia 18 bulan"
    )

    val starterInventoryTemplates = listOf(
        InventoryTemplate("Beras", "Bahan Pokok", "kg", 3.0, 15000),
        InventoryTemplate("Minyak Goreng", "Bahan Pokok", "liter", 1.0, 18000),
        InventoryTemplate("Gula Pasir", "Bahan Pokok", "kg", 0.5, 17500),
        InventoryTemplate("Telur Ayam", "Protein", "butir", 6.0, 2200),
        InventoryTemplate("Susu UHT / Formula", "Kebutuhan Anak", "kotak", 2.0, 22000),
        InventoryTemplate("Popok Bayi", "Kebutuhan Anak", "pcs", 10.0, 2500),
        InventoryTemplate("Sabun Mandi", "Kebersihan", "botol", 1.0, 28000),
        InventoryTemplate("Sampo", "Kebersihan", "botol", 1.0, 32000),
        InventoryTemplate("Deterjen", "Laundry", "pack", 1.0, 24000)
    )
}
