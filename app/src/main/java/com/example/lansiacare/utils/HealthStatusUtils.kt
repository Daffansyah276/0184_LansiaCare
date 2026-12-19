package com.example.lansiacare.utils

enum class VitalLevel {
    UNCHECKED,
    NORMAL,
    WARNING,
    HIGH
}

data class VitalIndicator(
    val label: String,
    val level: VitalLevel
)

object HealthStatusUtils {

    fun classifyBloodPressure(sistolik: Int?, diastolik: Int?): VitalIndicator {
        if (sistolik == null || diastolik == null) {
            return VitalIndicator("Belum diperiksa", VitalLevel.UNCHECKED)
        }
        return when {
            sistolik >= 140 || diastolik >= 90 -> VitalIndicator("Tinggi", VitalLevel.HIGH)
            sistolik >= 120 || diastolik >= 80 -> VitalIndicator("Perlu Pantau", VitalLevel.WARNING)
            sistolik < 90 || diastolik < 60 -> VitalIndicator("Rendah", VitalLevel.WARNING)
            else -> VitalIndicator("Normal", VitalLevel.NORMAL)
        }
    }

    fun classifyBloodSugar(gulaDarah: Int?): VitalIndicator {
        if (gulaDarah == null) {
            return VitalIndicator("Belum diperiksa", VitalLevel.UNCHECKED)
        }
        return when {
            gulaDarah >= 200 -> VitalIndicator("Tinggi", VitalLevel.HIGH)
            gulaDarah >= 140 -> VitalIndicator("Perlu Pantau", VitalLevel.WARNING)
            gulaDarah < 70 -> VitalIndicator("Rendah", VitalLevel.WARNING)
            else -> VitalIndicator("Normal", VitalLevel.NORMAL)
        }
    }
}
