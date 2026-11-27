package com.example.model

enum class PartCategory(val titleFa: String) {
    STRUCTURAL("سازه‌ای"),
    POWER_PROPULSION("انرژی و رانش"),
    SCIENTIFIC("ابزار علمی"),
    SENSORS_COMMS("حسگر و مخابرات"),
    DECORATIVE("تزئینی و هویتی")
}

enum class AttachmentSlot(
    val titleFa: String,
    val shortTitleFa: String,
    val anchorX: Float,
    val anchorY: Float,
    val anchorZ: Float
) {
    CORE("بدنه اصلی", "بدنه", 0f, 0f, 0f),
    NOSE("بخش جلویی", "دماغه", 0f, -1.25f, 0f),
    TAIL("بخش انتهایی", "انتها", 0f, 1.32f, 0f),
    LEFT_WING("بال چپ", "بال چپ", -1.45f, 0f, 0f),
    RIGHT_WING("بال راست", "بال راست", 1.45f, 0f, 0f),
    TOP_DORSAL("عرشه بالایی", "بالا", 0f, -0.1f, 1.05f),
    BOTTOM_VENTRAL("عرشه پایینی", "پایین", 0f, 0.1f, -1.05f),
    SIDE_PORT("پهلو چپ", "پهلو چپ", -0.92f, -0.45f, 0.52f),
    SIDE_STARBOARD("پهلو راست", "پهلو راست", 0.92f, -0.45f, 0.52f)
}

enum class PartVisualShape {
    HEX_BUS,
    OCTAGON_CHASSIS,
    BIO_LAB_CYLINDER,
    THERMAL_SHIELD,
    GYRO_RING,
    SOLAR_WING_STD,
    SOLAR_WING_ADV,
    ION_THRUSTER,
    BATTERY_PACK,
    SPECTROMETER,
    UV_TELESCOPE,
    DUST_COLLECTOR,
    PARABOLIC_DISH,
    MAGNETOMETER_BOOM,
    STAR_TRACKER,
    SURFACE_RADAR,
    NAV_BEACON,
    GOLD_PLAQUE,
    AZURE_FIN,
    GLASS_DOME
}

data class SpacecraftPart(
    val id: String,
    val nameFa: String,
    val category: PartCategory,
    val descriptionFa: String,
    val compatibleSlots: Set<AttachmentSlot>,
    val massKg: Int,
    val powerDelta: Int, // Positive generates energy, negative consumes energy
    val commsScore: Int,
    val scienceScore: Int,
    val stabilityScore: Int,
    val thermalProtection: Int,
    val unlockCost: Int,
    val visualShape: PartVisualShape,
    val primaryColorHex: Long,
    val accentColorHex: Long
)

data class SpacecraftStats(
    val totalMassKg: Int = 0,
    val powerGenerated: Int = 0,
    val powerConsumed: Int = 0,
    val netPower: Int = 0,
    val commsScore: Int = 0,
    val scienceScore: Int = 0,
    val stabilityScore: Int = 0,
    val thermalProtection: Int = 0,
    val partCount: Int = 0,
    val hasCore: Boolean = false
)

data class SpacecraftDesign(
    val id: Int = 1,
    val name: String = "کاوشگر فتح-۱",
    val slots: Map<AttachmentSlot, String> = emptyMap()
) {
    fun computeStats(catalogById: Map<String, SpacecraftPart>): SpacecraftStats {
        var mass = 0
        var generated = 0
        var consumed = 0
        var comms = 0
        var science = 0
        var stability = 0
        var thermal = 0

        slots.values.forEach { partId ->
            val part = catalogById[partId] ?: return@forEach
            mass += part.massKg
            if (part.powerDelta >= 0) {
                generated += part.powerDelta
            } else {
                consumed += -part.powerDelta
            }
            comms += part.commsScore
            science += part.scienceScore
            stability += part.stabilityScore
            thermal += part.thermalProtection
        }

        // Symmetry bonus for balanced left/right wings!
        val leftWing = slots[AttachmentSlot.LEFT_WING]
        val rightWing = slots[AttachmentSlot.RIGHT_WING]
        if (leftWing != null && leftWing == rightWing) {
            stability += 12
        }

        return SpacecraftStats(
            totalMassKg = mass,
            powerGenerated = generated,
            powerConsumed = consumed,
            netPower = generated - consumed,
            commsScore = comms,
            scienceScore = science,
            stabilityScore = stability,
            thermalProtection = thermal,
            partCount = slots.size,
            hasCore = slots.containsKey(AttachmentSlot.CORE)
        )
    }

    fun serializeSlots(): String =
        slots.entries.joinToString(";") { "${it.key.name}=${it.value}" }

    companion object {
        fun deserializeSlots(raw: String): Map<AttachmentSlot, String> {
            if (raw.isBlank()) return emptyMap()
            return raw.split(";")
                .mapNotNull { entry ->
                    val pair = entry.split("=")
                    if (pair.size != 2) return@mapNotNull null
                    val slot = runCatching { AttachmentSlot.valueOf(pair[0]) }.getOrNull() ?: return@mapNotNull null
                    slot to pair[1]
                }
                .toMap()
        }
    }
}
