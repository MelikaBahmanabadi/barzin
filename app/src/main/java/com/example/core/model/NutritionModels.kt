package com.example.core.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class CalorieAdjustmentMode {
    MAINTENANCE,
    DEFICIT_ABSOLUTE_KCAL,
    DEFICIT_PERCENT,
    SURPLUS_ABSOLUTE_KCAL,
    SURPLUS_PERCENT;

    companion object {
        fun fromRaw(raw: String?): CalorieAdjustmentMode =
            entries.firstOrNull { it.name == raw } ?: MAINTENANCE
    }
}

enum class SelectableEatingPattern {
    NONE,
    MEDITERRANEAN,
    INTERMITTENT_FASTING,
    KETOGENIC,
    ATKINS_STYLE,
    CARB_CYCLING;

    companion object {
        // Yo-Yo dieting is intentionally excluded from selectable eating patterns.
        fun fromRaw(raw: String?): SelectableEatingPattern =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class NutritionDataSource {
    DATABASE_USDA,
    DATABASE_IRANIAN_FCT,
    USER_ESTIMATE,
    DEV_FIXTURE;

    companion object {
        fun fromRaw(raw: String?): NutritionDataSource =
            entries.firstOrNull { it.name == raw } ?: USER_ESTIMATE
    }
}

enum class MealSlot {
    BREAKFAST,
    LUNCH,
    DINNER,
    SNACK;

    companion object {
        fun fromRaw(raw: String?): MealSlot =
            entries.firstOrNull { it.name == raw } ?: LUNCH
    }
}

/**
 * Null explicitly denotes an UNKNOWN nutrient value — never coerced to 0.0.
 */
@Keep
@IgnoreExtraProperties
data class NutrientProfile(
    val energyKcal: Double? = null,
    val proteinG: Double? = null,
    val fatG: Double? = null,
    val carbsG: Double? = null,
    val fiberG: Double? = null,
    // Vitamins
    val vitaminCMg: Double? = null,
    val vitaminDUg: Double? = null,
    val vitaminB12Ug: Double? = null,
    val folateUg: Double? = null,
    val vitaminAUg: Double? = null,
    // Major minerals
    val calciumMg: Double? = null,
    val potassiumMg: Double? = null,
    val magnesiumMg: Double? = null,
    val sodiumMg: Double? = null,
    // Trace minerals
    val ironMg: Double? = null,
    val zincMg: Double? = null,
    val seleniumUg: Double? = null
) {
    fun scale(factor: Double): NutrientProfile {
        fun Double?.s(): Double? = this?.let { (it * factor) }
        return NutrientProfile(
            energyKcal = energyKcal.s(),
            proteinG = proteinG.s(),
            fatG = fatG.s(),
            carbsG = carbsG.s(),
            fiberG = fiberG.s(),
            vitaminCMg = vitaminCMg.s(),
            vitaminDUg = vitaminDUg.s(),
            vitaminB12Ug = vitaminB12Ug.s(),
            folateUg = folateUg.s(),
            vitaminAUg = vitaminAUg.s(),
            calciumMg = calciumMg.s(),
            potassiumMg = potassiumMg.s(),
            magnesiumMg = magnesiumMg.s(),
            sodiumMg = sodiumMg.s(),
            ironMg = ironMg.s(),
            zincMg = zincMg.s(),
            seleniumUg = seleniumUg.s()
        )
    }

    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "energyKcal" to energyKcal,
        "proteinG" to proteinG,
        "fatG" to fatG,
        "carbsG" to carbsG,
        "fiberG" to fiberG,
        "vitaminCMg" to vitaminCMg,
        "vitaminDUg" to vitaminDUg,
        "vitaminB12Ug" to vitaminB12Ug,
        "folateUg" to folateUg,
        "vitaminAUg" to vitaminAUg,
        "calciumMg" to calciumMg,
        "potassiumMg" to potassiumMg,
        "magnesiumMg" to magnesiumMg,
        "sodiumMg" to sodiumMg,
        "ironMg" to ironMg,
        "zincMg" to zincMg,
        "seleniumUg" to seleniumUg
    ).filterValues { it != null } as Map<String, Any>

    companion object {
        fun fromMap(map: Map<String, Any>?): NutrientProfile {
            if (map == null) return NutrientProfile()
            fun num(k: String): Double? = (map[k] as? Number)?.toDouble()
            return NutrientProfile(
                energyKcal = num("energyKcal"),
                proteinG = num("proteinG"),
                fatG = num("fatG"),
                carbsG = num("carbsG"),
                fiberG = num("fiberG"),
                vitaminCMg = num("vitaminCMg"),
                vitaminDUg = num("vitaminDUg"),
                vitaminB12Ug = num("vitaminB12Ug"),
                folateUg = num("folateUg"),
                vitaminAUg = num("vitaminAUg"),
                calciumMg = num("calciumMg"),
                potassiumMg = num("potassiumMg"),
                magnesiumMg = num("magnesiumMg"),
                sodiumMg = num("sodiumMg"),
                ironMg = num("ironMg"),
                zincMg = num("zincMg"),
                seleniumUg = num("seleniumUg")
            )
        }
    }
}

data class HouseholdMeasure(
    val id: String,
    val labelEn: String,
    val labelFa: String,
    val grams: Double
) {
    fun localizedLabel(langCode: String): String = if (langCode == "fa" || langCode == "ar") labelFa else labelEn
}

data class FoodItem(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val aliases: List<String> = emptyList(),
    val category: String,
    val sourceType: NutritionDataSource,
    val sourceCitation: String,
    val nutrientsPer100g: NutrientProfile,
    val householdMeasures: List<HouseholdMeasure> = emptyList()
) {
    fun localizedName(langCode: String): String = when (langCode) {
        "fa" -> nameFa
        "ar" -> "$nameFa ($nameEn)"
        else -> nameEn
    }

    fun matchesQuery(query: String): Boolean {
        if (query.isBlank()) return true
        val q = query.trim().lowercase()
        return nameEn.lowercase().contains(q) ||
            nameFa.lowercase().contains(q) ||
            aliases.any { it.lowercase().contains(q) }
    }
}

data class RecipeIngredient(
    val foodId: String,
    val grams: Double,
    val householdNoteEn: String,
    val householdNoteFa: String
)

data class RecipeItem(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val aliases: List<String> = emptyList(),
    val baseServings: Int,
    val ingredients: List<RecipeIngredient>,
    val prepStepsEn: List<String>,
    val prepStepsFa: List<String>,
    val sourceType: NutritionDataSource,
    val sourceCitation: String,
    val tags: List<String> = emptyList()
) {
    fun localizedName(langCode: String): String = when (langCode) {
        "fa" -> nameFa
        "ar" -> "$nameFa ($nameEn)"
        else -> nameEn
    }

    fun matchesQuery(query: String): Boolean {
        if (query.isBlank()) return true
        val q = query.trim().lowercase()
        return nameEn.lowercase().contains(q) ||
            nameFa.lowercase().contains(q) ||
            aliases.any { it.lowercase().contains(q) }
    }
}

@Keep
@IgnoreExtraProperties
data class UserNutritionConfig(
    @DocumentId val id: String = "",
    val userId: String = "",
    val coachId: String? = null,
    val adjustmentMode: String = CalorieAdjustmentMode.MAINTENANCE.name,
    val adjustmentValue: Double = 0.0,
    val manualMaintenanceKcalOverride: Double? = null,
    val eatingPattern: String = SelectableEatingPattern.NONE.name,
    // IF window
    val fastingWindowStartHour: Long = 12L,
    val fastingWindowEndHour: Long = 20L,
    // Macro / keto / Atkins constraints
    val ketoMaxCarbsG: Long = 35L,
    val atkinsPhaseNetCarbCapG: Long = 25L,
    // Carb cycling targets
    val carbCycleHighCarbsG: Long = 260L,
    val carbCycleLowCarbsG: Long = 100L,
    val alignCarbCycleWithTrainingDays: Boolean = true,
    val proteinPerKgTarget: Double = 1.8,
    val schemaVersion: Long = 2L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedAdjustmentMode: CalorieAdjustmentMode get() = CalorieAdjustmentMode.fromRaw(adjustmentMode)
    val parsedEatingPattern: SelectableEatingPattern get() = SelectableEatingPattern.fromRaw(eatingPattern)
}

@Keep
@IgnoreExtraProperties
data class MealLogEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val coachId: String? = null,
    val dateKey: String = "",
    val mealSlot: String = MealSlot.LUNCH.name,
    val itemType: String = "FOOD",
    val refId: String = "",
    val itemNameEn: String = "",
    val itemNameFa: String = "",
    val quantityGrams: Double = 100.0,
    val servingsCount: Double = 1.0,
    val measureLabel: String = "g",
    val sourceType: String = NutritionDataSource.USER_ESTIMATE.name,
    val sourceCitation: String = "",
    val nutrients: Map<String, Any> = emptyMap(),
    val unknownFieldCount: Long = 0L,
    val schemaVersion: Long = 2L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedMealSlot: MealSlot get() = MealSlot.fromRaw(mealSlot)
    val parsedSource: NutritionDataSource get() = NutritionDataSource.fromRaw(sourceType)
    val parsedNutrients: NutrientProfile get() = NutrientProfile.fromMap(nutrients)
}

@Keep
@IgnoreExtraProperties
data class CustomFoodRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val coachId: String? = null,
    val nameEn: String = "",
    val nameFa: String = "",
    val category: String = "Custom",
    val sourceType: String = NutritionDataSource.USER_ESTIMATE.name,
    val sourceCitation: String = "User Entered Estimate",
    val servingGrams: Double = 100.0,
    val nutrientsPer100g: Map<String, Any> = emptyMap(),
    val schemaVersion: Long = 2L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toFoodItem(): FoodItem = FoodItem(
        id = "custom_$id",
        nameEn = nameEn,
        nameFa = nameFa.ifBlank { nameEn },
        aliases = listOfNotNull(nameEn, nameFa.takeIf { it.isNotBlank() }),
        category = category,
        sourceType = NutritionDataSource.fromRaw(sourceType),
        sourceCitation = sourceCitation,
        nutrientsPer100g = NutrientProfile.fromMap(nutrientsPer100g),
        householdMeasures = listOf(
            HouseholdMeasure("custom_srv", "1 serving (${servingGrams.toInt()}g)", "۱ وعده (${servingGrams.toInt()} گرم)", servingGrams)
        )
    )
}
