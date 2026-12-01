package com.example.util

/**
 * WHO Child Growth Standards reference percentiles (0 - 60 months)
 * Values represent [month, P3, P15, P50, P85, P97]
 */
data class WhoCurvePoint(
    val month: Float,
    val p3: Float,
    val p15: Float,
    val p50: Float,
    val p85: Float,
    val p97: Float
)

object WhoGrowthStandards {

    // Boys Weight-for-Age (kg) 0..60 months
    private val boysWeight = listOf(
        WhoCurvePoint(0f, 2.5f, 2.9f, 3.3f, 3.9f, 4.3f),
        WhoCurvePoint(3f, 5.1f, 5.7f, 6.4f, 7.2f, 7.9f),
        WhoCurvePoint(6f, 6.4f, 7.1f, 7.9f, 8.8f, 9.7f),
        WhoCurvePoint(9f, 7.2f, 8.0f, 8.9f, 9.9f, 10.9f),
        WhoCurvePoint(12f, 7.8f, 8.6f, 9.6f, 10.8f, 11.8f),
        WhoCurvePoint(18f, 8.9f, 9.8f, 10.9f, 12.2f, 13.5f),
        WhoCurvePoint(24f, 9.8f, 10.8f, 12.2f, 13.6f, 15.1f),
        WhoCurvePoint(36f, 11.4f, 12.7f, 14.3f, 16.2f, 18.0f),
        WhoCurvePoint(48f, 12.9f, 14.4f, 16.3f, 18.6f, 20.9f),
        WhoCurvePoint(60f, 14.3f, 16.0f, 18.3f, 21.0f, 23.8f)
    )

    // Girls Weight-for-Age (kg) 0..60 months
    private val girlsWeight = listOf(
        WhoCurvePoint(0f, 2.4f, 2.8f, 3.2f, 3.7f, 4.2f),
        WhoCurvePoint(3f, 4.6f, 5.2f, 5.8f, 6.6f, 7.4f),
        WhoCurvePoint(6f, 5.8f, 6.5f, 7.3f, 8.2f, 9.2f),
        WhoCurvePoint(9f, 6.6f, 7.3f, 8.2f, 9.3f, 10.4f),
        WhoCurvePoint(12f, 7.1f, 7.9f, 8.9f, 10.1f, 11.3f),
        WhoCurvePoint(18f, 8.2f, 9.1f, 10.2f, 11.6f, 13.0f),
        WhoCurvePoint(24f, 9.2f, 10.2f, 11.5f, 13.0f, 14.6f),
        WhoCurvePoint(36f, 10.9f, 12.2f, 13.9f, 15.8f, 17.8f),
        WhoCurvePoint(48f, 12.4f, 14.0f, 16.1f, 18.5f, 21.1f),
        WhoCurvePoint(60f, 13.8f, 15.8f, 18.2f, 21.2f, 24.4f)
    )

    // Boys Length/Height-for-Age (cm) 0..60 months
    private val boysHeight = listOf(
        WhoCurvePoint(0f, 46.3f, 48.0f, 49.9f, 51.8f, 53.4f),
        WhoCurvePoint(3f, 57.6f, 59.4f, 61.4f, 63.5f, 65.3f),
        WhoCurvePoint(6f, 63.6f, 65.5f, 67.6f, 69.8f, 71.6f),
        WhoCurvePoint(9f, 68.0f, 69.9f, 72.0f, 74.2f, 76.2f),
        WhoCurvePoint(12f, 71.3f, 73.4f, 75.7f, 78.1f, 80.2f),
        WhoCurvePoint(18f, 77.2f, 79.6f, 82.3f, 85.0f, 87.3f),
        WhoCurvePoint(24f, 81.7f, 84.4f, 87.8f, 90.9f, 93.6f),
        WhoCurvePoint(36f, 89.0f, 92.4f, 96.1f, 99.8f, 103.1f),
        WhoCurvePoint(48f, 95.4f, 99.1f, 103.3f, 107.5f, 111.2f),
        WhoCurvePoint(60f, 101.2f, 105.3f, 110.0f, 114.6f, 118.7f)
    )

    // Girls Length/Height-for-Age (cm) 0..60 months
    private val girlsHeight = listOf(
        WhoCurvePoint(0f, 45.6f, 47.2f, 49.1f, 51.0f, 52.7f),
        WhoCurvePoint(3f, 55.8f, 57.7f, 59.8f, 61.9f, 63.8f),
        WhoCurvePoint(6f, 61.5f, 63.5f, 65.7f, 68.0f, 70.0f),
        WhoCurvePoint(9f, 65.6f, 67.7f, 70.1f, 72.6f, 74.7f),
        WhoCurvePoint(12f, 69.2f, 71.5f, 74.0f, 76.6f, 78.9f),
        WhoCurvePoint(18f, 75.2f, 77.8f, 80.7f, 83.6f, 86.2f),
        WhoCurvePoint(24f, 80.3f, 83.2f, 86.4f, 89.6f, 92.5f),
        WhoCurvePoint(36f, 87.9f, 91.2f, 95.1f, 98.9f, 102.2f),
        WhoCurvePoint(48f, 94.6f, 98.3f, 102.7f, 107.0f, 110.8f),
        WhoCurvePoint(60f, 100.5f, 104.7f, 109.4f, 114.2f, 118.4f)
    )

    fun getWeightCurve(gender: String): List<WhoCurvePoint> =
        if (gender == "P") girlsWeight else boysWeight

    fun getHeightCurve(gender: String): List<WhoCurvePoint> =
        if (gender == "P") girlsHeight else boysHeight

    fun evaluateWeightStatus(gender: String, ageMonths: Double, weightKg: Double): String {
        val point = interpolate(getWeightCurve(gender), ageMonths.toFloat().coerceIn(0f, 60f))
        return when {
            weightKg < point.p3 -> "Di bawah persentil 3 WHO (konsultasikan dengan tenaga kesehatan)"
            weightKg < point.p15 -> "Persentil 3–15 WHO (rentang bawah normal)"
            weightKg <= point.p85 -> "Persentil 15–85 WHO (rentang optimal)"
            weightKg <= point.p97 -> "Persentil 85–97 WHO (rentang atas)"
            else -> "Di atas persentil 97 WHO (konsultasikan dengan tenaga kesehatan)"
        }
    }

    fun evaluateHeightStatus(gender: String, ageMonths: Double, heightCm: Double): String {
        val point = interpolate(getHeightCurve(gender), ageMonths.toFloat().coerceIn(0f, 60f))
        return when {
            heightCm < point.p3 -> "Di bawah persentil 3 WHO (pantau bersama dokter anak)"
            heightCm < point.p15 -> "Persentil 3–15 WHO (rentang bawah normal)"
            heightCm <= point.p85 -> "Persentil 15–85 WHO (pertumbuhan sesuai kurva)"
            heightCm <= point.p97 -> "Persentil 85–97 WHO (tinggi di atas rata-rata)"
            else -> "Di atas persentil 97 WHO"
        }
    }

    private fun interpolate(curve: List<WhoCurvePoint>, month: Float): WhoCurvePoint {
        for (i in 0 until curve.lastIndex) {
            val a = curve[i]
            val b = curve[i + 1]
            if (month <= b.month) {
                val t = if (b.month == a.month) 0f else (month - a.month) / (b.month - a.month)
                return WhoCurvePoint(
                    month = month,
                    p3 = a.p3 + (b.p3 - a.p3) * t,
                    p15 = a.p15 + (b.p15 - a.p15) * t,
                    p50 = a.p50 + (b.p50 - a.p50) * t,
                    p85 = a.p85 + (b.p85 - a.p85) * t,
                    p97 = a.p97 + (b.p97 - a.p97) * t
                )
            }
        }
        return curve.last()
    }
}
