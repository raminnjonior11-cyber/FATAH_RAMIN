package com.example.model

enum class GraphicsQuality(
    val titleFa: String,
    val descriptionFa: String,
    val starCount: Int,
    val enableGlowEffects: Boolean,
    val enableOrbitalTrails: Boolean,
    val gridDensity: Int
) {
    LOW(
        titleFa = "پایین",
        descriptionFa = "بهینه برای مصرف کم باتری و حافظه",
        starCount = 28,
        enableGlowEffects = false,
        enableOrbitalTrails = false,
        gridDensity = 5
    ),
    MEDIUM(
        titleFa = "متوسط",
        descriptionFa = "تعادل ایده‌آل برای گوشی‌های میان‌رده",
        starCount = 65,
        enableGlowEffects = true,
        enableOrbitalTrails = true,
        gridDensity = 8
    ),
    HIGH(
        titleFa = "بالا",
        descriptionFa = "نورپردازی کامل، سحابی و جزئیات حداکثری",
        starCount = 120,
        enableGlowEffects = true,
        enableOrbitalTrails = true,
        gridDensity = 12
    )
}

data class GameSettings(
    val graphicsQuality: GraphicsQuality = GraphicsQuality.MEDIUM,
    val soundEnabled: Boolean = true,
    val soundVolume: Float = 0.75f
)
