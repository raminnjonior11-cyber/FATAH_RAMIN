package com.example.data

import com.example.model.AttachmentSlot
import com.example.model.Mission
import com.example.model.PartCategory
import com.example.model.PartVisualShape
import com.example.model.SpacecraftDesign
import com.example.model.SpacecraftPart

object PartsCatalog {

    val allParts: List<SpacecraftPart> = listOf(
        // === STRUCTURAL (4 parts) ===
        SpacecraftPart(
            id = "core_alu_bus",
            nameFa = "بدنه آلومینیومی کاوشگر",
            category = PartCategory.STRUCTURAL,
            descriptionFa = "شاسی سبک و مقاوم شش‌ضلعی مناسب برای ماموریت‌های مداری اولیه و نصب ابزارهای علمی.",
            compatibleSlots = setOf(AttachmentSlot.CORE),
            massKg = 140,
            powerDelta = 15,
            commsScore = 10,
            scienceScore = 5,
            stabilityScore = 25,
            thermalProtection = 15,
            unlockCost = 0,
            visualShape = PartVisualShape.HEX_BUS,
            primaryColorHex = 0xFFD2DBE8,
            accentColorHex = 0xFF3FA9F5
        ),
        SpacecraftPart(
            id = "core_ti_chassis",
            nameFa = "شاسی تیتانیومی مداری",
            category = PartCategory.STRUCTURAL,
            descriptionFa = "ساختار پیشرفته تیتانیوم-کربن با استحکام بالا و عایق‌بندی چندلایه برای اعماق فضا.",
            compatibleSlots = setOf(AttachmentSlot.CORE),
            massKg = 190,
            powerDelta = 25,
            commsScore = 18,
            scienceScore = 12,
            stabilityScore = 45,
            thermalProtection = 35,
            unlockCost = 180,
            visualShape = PartVisualShape.OCTAGON_CHASSIS,
            primaryColorHex = 0xFF8FA3BF,
            accentColorHex = 0xFFFFB703
        ),
        SpacecraftPart(
            id = "struct_thermal_shield",
            nameFa = "سپر حرارتی سرامیکی",
            category = PartCategory.STRUCTURAL,
            descriptionFa = "محافظ چندلایه از کاشی‌های سرامیکی برای کنترل دما در برابر تابش خورشید و ورود به جو.",
            compatibleSlots = setOf(AttachmentSlot.NOSE, AttachmentSlot.BOTTOM_VENTRAL),
            massKg = 75,
            powerDelta = 0,
            commsScore = 0,
            scienceScore = 5,
            stabilityScore = 20,
            thermalProtection = 55,
            unlockCost = 0,
            visualShape = PartVisualShape.THERMAL_SHIELD,
            primaryColorHex = 0xFF3B4354,
            accentColorHex = 0xFFFF8C42
        ),
        SpacecraftPart(
            id = "struct_gyro_wheel",
            nameFa = "چرخ واکنش ژیروسکوپی",
            category = PartCategory.STRUCTURAL,
            descriptionFa = "سامانه کنترل وضعیت بدون سوخت که جهت‌گیری دقیق تلسکوپ‌ها و آنتن‌ها را پایدار می‌کند.",
            compatibleSlots = setOf(AttachmentSlot.TAIL, AttachmentSlot.BOTTOM_VENTRAL),
            massKg = 55,
            powerDelta = -10,
            commsScore = 5,
            scienceScore = 5,
            stabilityScore = 42,
            thermalProtection = 10,
            unlockCost = 0,
            visualShape = PartVisualShape.GYRO_RING,
            primaryColorHex = 0xFFB8C4D9,
            accentColorHex = 0xFF2EE6FF
        ),

        // === POWER & ORBITAL PROPULSION (4 parts) ===
        SpacecraftPart(
            id = "power_solar_std",
            nameFa = "پنل خورشیدی استاندارد",
            category = PartCategory.POWER_PROPULSION,
            descriptionFa = "آرایه فتوولتائیک سیلیکونی برای تامین انرژی الکتریکی پایدار در مدار سیارات درونی.",
            compatibleSlots = setOf(AttachmentSlot.LEFT_WING, AttachmentSlot.RIGHT_WING),
            massKg = 45,
            powerDelta = 45,
            commsScore = 0,
            scienceScore = 0,
            stabilityScore = 8,
            thermalProtection = 5,
            unlockCost = 0,
            visualShape = PartVisualShape.SOLAR_WING_STD,
            primaryColorHex = 0xFF1A4B8C,
            accentColorHex = 0xFF4CC9F0
        ),
        SpacecraftPart(
            id = "power_solar_adv",
            nameFa = "آرایه خورشیدی پیشرفته",
            category = PartCategory.POWER_PROPULSION,
            descriptionFa = "پنل‌های سه‌اتصالی طلایی با بازدهی بالا و سطح گسترده برای ماموریت‌های دوردست.",
            compatibleSlots = setOf(AttachmentSlot.LEFT_WING, AttachmentSlot.RIGHT_WING),
            massKg = 68,
            powerDelta = 82,
            commsScore = 5,
            scienceScore = 4,
            stabilityScore = 12,
            thermalProtection = 15,
            unlockCost = 160,
            visualShape = PartVisualShape.SOLAR_WING_ADV,
            primaryColorHex = 0xFF213C7A,
            accentColorHex = 0xFFFFB703
        ),
        SpacecraftPart(
            id = "power_ion_thruster",
            nameFa = "رانشگر یونی پژوهشی",
            category = PartCategory.POWER_PROPULSION,
            descriptionFa = "پیشران الکتریکی آرام و فوق‌پربازده با گاز زنون برای تصحیح دقیق مدارهای طولانی.",
            compatibleSlots = setOf(AttachmentSlot.TAIL),
            massKg = 80,
            powerDelta = -22,
            commsScore = 0,
            scienceScore = 12,
            stabilityScore = 38,
            thermalProtection = 15,
            unlockCost = 0,
            visualShape = PartVisualShape.ION_THRUSTER,
            primaryColorHex = 0xFF5A6B8C,
            accentColorHex = 0xFF2EE6FF
        ),
        SpacecraftPart(
            id = "power_lithium_pack",
            nameFa = "باتری لیتیوم-فضایی",
            category = PartCategory.POWER_PROPULSION,
            descriptionFa = "ذخیره‌ساز انرژی مقاوم در برابر سرما برای تامین برق در سایه سیارات و شب مداری.",
            compatibleSlots = setOf(AttachmentSlot.SIDE_PORT, AttachmentSlot.SIDE_STARBOARD),
            massKg = 42,
            powerDelta = 38,
            commsScore = 0,
            scienceScore = 0,
            stabilityScore = 10,
            thermalProtection = 15,
            unlockCost = 0,
            visualShape = PartVisualShape.BATTERY_PACK,
            primaryColorHex = 0xFF283E61,
            accentColorHex = 0xFF12E3A4
        ),

        // === SCIENTIFIC INSTRUMENTS (4 parts) ===
        SpacecraftPart(
            id = "sci_spectrometer",
            nameFa = "طیف‌سنج نوری",
            category = PartCategory.SCIENTIFIC,
            descriptionFa = "تجزیه نور بازتابی از اتمسفر و سطح سیارات برای شناسایی ترکیبات شیمیایی و آب.",
            compatibleSlots = setOf(AttachmentSlot.NOSE, AttachmentSlot.BOTTOM_VENTRAL),
            massKg = 50,
            powerDelta = -18,
            commsScore = 5,
            scienceScore = 44,
            stabilityScore = 5,
            thermalProtection = 5,
            unlockCost = 0,
            visualShape = PartVisualShape.SPECTROMETER,
            primaryColorHex = 0xFFC5D2E8,
            accentColorHex = 0xFF8B7BFF
        ),
        SpacecraftPart(
            id = "sci_uv_telescope",
            nameFa = "تلسکوپ فضایی فرابنفش",
            category = PartCategory.SCIENTIFIC,
            descriptionFa = "دوربین رصدی با آینه فوق‌دقیق برای ثبت تصاویر کیهانی و مطالعه سحابی‌ها و ستارگان.",
            compatibleSlots = setOf(AttachmentSlot.TOP_DORSAL, AttachmentSlot.NOSE),
            massKg = 78,
            powerDelta = -26,
            commsScore = 8,
            scienceScore = 68,
            stabilityScore = 4,
            thermalProtection = 10,
            unlockCost = 200,
            visualShape = PartVisualShape.UV_TELESCOPE,
            primaryColorHex = 0xFFE2E8F5,
            accentColorHex = 0xFF2EE6FF
        ),
        SpacecraftPart(
            id = "sci_dust_collector",
            nameFa = "نمونه‌بردار غبار کیهانی",
            category = PartCategory.SCIENTIFIC,
            descriptionFa = "صفحه ایروژل بسیار سبک که ذرات میکروسکوپی دنباله‌دارها و حلقه‌های سیاره‌ای را شکار می‌کند.",
            compatibleSlots = setOf(AttachmentSlot.BOTTOM_VENTRAL, AttachmentSlot.NOSE),
            massKg = 44,
            powerDelta = -14,
            commsScore = 0,
            scienceScore = 38,
            stabilityScore = 8,
            thermalProtection = 10,
            unlockCost = 0,
            visualShape = PartVisualShape.DUST_COLLECTOR,
            primaryColorHex = 0xFF9AB8D9,
            accentColorHex = 0xFF12E3A4
        ),
        SpacecraftPart(
            id = "core_bio_lab",
            nameFa = "آزمایشگاه میکروگرانش",
            category = PartCategory.SCIENTIFIC,
            descriptionFa = "بدنه پژوهشی مجهز به محفظه کشت گیاهان و بررسی رشد بلورها در بی‌وزنی فضا.",
            compatibleSlots = setOf(AttachmentSlot.CORE),
            massKg = 210,
            powerDelta = 10,
            commsScore = 15,
            scienceScore = 52,
            stabilityScore = 32,
            thermalProtection = 28,
            unlockCost = 260,
            visualShape = PartVisualShape.BIO_LAB_CYLINDER,
            primaryColorHex = 0xFFE6EEF8,
            accentColorHex = 0xFF12E3A4
        ),

        // === SENSORS & SATELLITE EQUIPMENT (4 parts) ===
        SpacecraftPart(
            id = "comms_high_gain_dish",
            nameFa = "آنتن بشقابی فرکانس بالا",
            category = PartCategory.SENSORS_COMMS,
            descriptionFa = "دیش سهموی دقیق برای ارسال تصاویر باکیفیت و تله‌متری از فواصل میلیون کیلومتری.",
            compatibleSlots = setOf(AttachmentSlot.TOP_DORSAL, AttachmentSlot.NOSE),
            massKg = 48,
            powerDelta = -16,
            commsScore = 52,
            scienceScore = 10,
            stabilityScore = 6,
            thermalProtection = 5,
            unlockCost = 0,
            visualShape = PartVisualShape.PARABOLIC_DISH,
            primaryColorHex = 0xFFEBF2FC,
            accentColorHex = 0xFFFFB703
        ),
        SpacecraftPart(
            id = "sensor_magnetometer",
            nameFa = "مغناطیس‌سنج سه‌محوره",
            category = PartCategory.SENSORS_COMMS,
            descriptionFa = "بازوی حسگر حساس برای اندازه‌گیری میدان مغناطیسی سیارات و توفان‌های خورشیدی.",
            compatibleSlots = setOf(AttachmentSlot.SIDE_PORT, AttachmentSlot.SIDE_STARBOARD),
            massKg = 28,
            powerDelta = -10,
            commsScore = 16,
            scienceScore = 30,
            stabilityScore = 6,
            thermalProtection = 5,
            unlockCost = 0,
            visualShape = PartVisualShape.MAGNETOMETER_BOOM,
            primaryColorHex = 0xFFA2B5D1,
            accentColorHex = 0xFF2EE6FF
        ),
        SpacecraftPart(
            id = "sensor_star_tracker",
            nameFa = "ردیاب ستاره‌ای ناوبری",
            category = PartCategory.SENSORS_COMMS,
            descriptionFa = "دوربین هوشمند تشخیص موقعیت ستارگان برای مسیریابی دقیق فضاپیما بدون نیاز به زمین.",
            compatibleSlots = setOf(AttachmentSlot.SIDE_PORT, AttachmentSlot.SIDE_STARBOARD),
            massKg = 24,
            powerDelta = -8,
            commsScore = 24,
            scienceScore = 16,
            stabilityScore = 28,
            thermalProtection = 8,
            unlockCost = 140,
            visualShape = PartVisualShape.STAR_TRACKER,
            primaryColorHex = 0xFF536A91,
            accentColorHex = 0xFF8B7BFF
        ),
        SpacecraftPart(
            id = "sensor_surface_radar",
            nameFa = "رادار نقشه‌برداری سطح",
            category = PartCategory.SENSORS_COMMS,
            descriptionFa = "فرستنده امواج رادیویی بی‌خطر برای تهیه نقشه سه‌بعدی از دهانه‌ها و اقیانوس‌های زیرسطحی.",
            compatibleSlots = setOf(AttachmentSlot.BOTTOM_VENTRAL),
            massKg = 62,
            powerDelta = -24,
            commsScore = 36,
            scienceScore = 48,
            stabilityScore = 10,
            thermalProtection = 14,
            unlockCost = 220,
            visualShape = PartVisualShape.SURFACE_RADAR,
            primaryColorHex = 0xFF425982,
            accentColorHex = 0xFFFFB703
        ),

        // === DECORATIVE & TELEMETRY (4 parts) ===
        SpacecraftPart(
            id = "deco_nav_beacon",
            nameFa = "چراغ ناوبری مداری",
            category = PartCategory.DECORATIVE,
            descriptionFa = "چراغ چشمک‌زن فیروزه‌ای با مصرف بسیار پایین جهت شناسایی بصری هنگام پهلوگیری مداری.",
            compatibleSlots = setOf(AttachmentSlot.TOP_DORSAL, AttachmentSlot.SIDE_PORT, AttachmentSlot.SIDE_STARBOARD),
            massKg = 10,
            powerDelta = -2,
            commsScore = 14,
            scienceScore = 4,
            stabilityScore = 8,
            thermalProtection = 4,
            unlockCost = 0,
            visualShape = PartVisualShape.NAV_BEACON,
            primaryColorHex = 0xFFD9E6F7,
            accentColorHex = 0xFF2EE6FF
        ),
        SpacecraftPart(
            id = "deco_gold_plaque",
            nameFa = "پلاک طلایی پیام صلح",
            category = PartCategory.DECORATIVE,
            descriptionFa = "لوح آلومینیومی با روکش طلا شامل نقشه منظومه شمسی و پیام دوستی پژوهشگران زمین.",
            compatibleSlots = setOf(AttachmentSlot.SIDE_PORT, AttachmentSlot.SIDE_STARBOARD),
            massKg = 8,
            powerDelta = 0,
            commsScore = 6,
            scienceScore = 10,
            stabilityScore = 6,
            thermalProtection = 12,
            unlockCost = 0,
            visualShape = PartVisualShape.GOLD_PLAQUE,
            primaryColorHex = 0xFFFFB703,
            accentColorHex = 0xFFFFE082
        ),
        SpacecraftPart(
            id = "deco_azure_fin",
            nameFa = "بالک پایدارکننده لاجوردی",
            category = PartCategory.DECORATIVE,
            descriptionFa = "رادیاتور حرارتی تزئینی به رنگ لاجوردی که گرمای اضافی تجهیزات علمی را دفع می‌کند.",
            compatibleSlots = setOf(AttachmentSlot.LEFT_WING, AttachmentSlot.RIGHT_WING),
            massKg = 26,
            powerDelta = 12,
            commsScore = 6,
            scienceScore = 6,
            stabilityScore = 22,
            thermalProtection = 28,
            unlockCost = 120,
            visualShape = PartVisualShape.AZURE_FIN,
            primaryColorHex = 0xFF1D6CE0,
            accentColorHex = 0xFF2EE6FF
        ),
        SpacecraftPart(
            id = "deco_glass_dome",
            nameFa = "گنبد رصد شیشه‌ای",
            category = PartCategory.DECORATIVE,
            descriptionFa = "محفظه شفاف کوارتزی برای ثبت تصاویر سراسرنما و مشاهده مستقیم آزمایش‌های نوری.",
            compatibleSlots = setOf(AttachmentSlot.NOSE, AttachmentSlot.TOP_DORSAL),
            massKg = 32,
            powerDelta = -4,
            commsScore = 8,
            scienceScore = 24,
            stabilityScore = 10,
            thermalProtection = 16,
            unlockCost = 150,
            visualShape = PartVisualShape.GLASS_DOME,
            primaryColorHex = 0xFF7BE8FF,
            accentColorHex = 0xFFEBF8FF
        )
    )

    val partsById: Map<String, SpacecraftPart> = allParts.associateBy { it.id }

    val initialUnlockedPartIds: Set<String> = allParts
        .filter { it.unlockCost == 0 }
        .map { it.id }
        .toSet()

    fun starterBlueprint(): SpacecraftDesign = SpacecraftDesign(
        id = 1,
        name = "کاوشگر فتح-۱",
        slots = mapOf(
            AttachmentSlot.CORE to "core_alu_bus",
            AttachmentSlot.LEFT_WING to "power_solar_std",
            AttachmentSlot.RIGHT_WING to "power_solar_std",
            AttachmentSlot.TOP_DORSAL to "comms_high_gain_dish",
            AttachmentSlot.NOSE to "sci_spectrometer",
            AttachmentSlot.TAIL to "power_ion_thruster",
            AttachmentSlot.SIDE_PORT to "deco_gold_plaque"
        )
    )

    fun partsForSlot(slot: AttachmentSlot): List<SpacecraftPart> =
        allParts.filter { slot in it.compatibleSlots }

    /**
     * Suggests a valid, optimized spacecraft configuration using currently unlocked parts
     * so players can learn effective engineering layouts for any mission.
     */
    fun suggestDesignForMission(
        mission: Mission,
        unlockedPartIds: Set<String>,
        currentName: String
    ): SpacecraftDesign {
        val unlocked = allParts.filter { it.id in unlockedPartIds }
        val chosen = mutableMapOf<AttachmentSlot, String>()

        // Pick best core fitting budget
        val cores = unlocked.filter { AttachmentSlot.CORE in it.compatibleSlots }
        val chosenCore = when {
            mission.minScience >= 90 && cores.any { it.id == "core_bio_lab" } -> "core_bio_lab"
            mission.minThermal >= 45 && cores.any { it.id == "core_ti_chassis" } -> "core_ti_chassis"
            mission.minStability >= 85 && cores.any { it.id == "core_ti_chassis" } -> "core_ti_chassis"
            else -> cores.firstOrNull()?.id ?: "core_alu_bus"
        }
        chosen[AttachmentSlot.CORE] = chosenCore

        // Pick symmetric wings for power or thermal balance
        val wingId = when {
            unlocked.any { it.id == "power_solar_adv" } && mission.minNetPower >= 55 -> "power_solar_adv"
            else -> "power_solar_std"
        }
        chosen[AttachmentSlot.LEFT_WING] = wingId
        chosen[AttachmentSlot.RIGHT_WING] = wingId

        // Dorsal slot: High-gain dish or UV telescope
        chosen[AttachmentSlot.TOP_DORSAL] =
            if (mission.minComms >= 45 || !unlocked.any { it.id == "sci_uv_telescope" }) {
                "comms_high_gain_dish"
            } else {
                "sci_uv_telescope"
            }

        // Nose slot: Thermal shield if thermal requirement is high, else spectrometer or telescope
        chosen[AttachmentSlot.NOSE] = when {
            mission.minThermal >= 50 -> "struct_thermal_shield"
            unlocked.any { it.id == "sci_uv_telescope" } && chosen[AttachmentSlot.TOP_DORSAL] != "sci_uv_telescope" && mission.minScience >= 80 ->
                "sci_uv_telescope"
            else -> "sci_spectrometer"
        }

        // Tail slot: Gyro or Ion Thruster
        chosen[AttachmentSlot.TAIL] = if (mission.minStability >= 75) {
            "struct_gyro_wheel"
        } else {
            "power_ion_thruster"
        }

        // Ventral slot: Surface radar, dust collector, or thermal shield
        chosen[AttachmentSlot.BOTTOM_VENTRAL] = when {
            mission.minThermal >= 65 && chosen[AttachmentSlot.NOSE] != "struct_thermal_shield" -> "struct_thermal_shield"
            unlocked.any { it.id == "sensor_surface_radar" } && (mission.minScience >= 70 || mission.minComms >= 65) -> "sensor_surface_radar"
            else -> "sci_dust_collector"
        }

        // Side ports: Balance power / comms / science / decorative
        chosen[AttachmentSlot.SIDE_PORT] = when {
            mission.requiredCategory == PartCategory.DECORATIVE -> "deco_gold_plaque"
            unlocked.any { it.id == "sensor_star_tracker" } && mission.minStability >= 80 -> "sensor_star_tracker"
            else -> "sensor_magnetometer"
        }
        chosen[AttachmentSlot.SIDE_STARBOARD] = when {
            mission.minNetPower >= 40 -> "power_lithium_pack"
            mission.requiredCategory == PartCategory.DECORATIVE -> "deco_nav_beacon"
            else -> "power_lithium_pack"
        }

        return SpacecraftDesign(
            id = 1,
            name = currentName,
            slots = chosen
        )
    }
}
