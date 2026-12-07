package com.example.core.data

import com.example.core.model.FoodItem
import com.example.core.model.HouseholdMeasure
import com.example.core.model.NutrientProfile
import com.example.core.model.NutritionDataSource
import com.example.core.model.RecipeIngredient
import com.example.core.model.RecipeItem

/**
 * Curated development nutrition fixtures combining Iranian & international staple foods and recipes.
 * Notice: Some micronutrients are intentionally `null` ("Unknown") when verified source data is absent.
 */
object FoodAndRecipeCatalog {

    val foods: List<FoodItem> = listOf(
        FoodItem(
            id = "cooked_iranian_rice",
            nameEn = "Steamed Saffron Basmati Rice (Kateh/Chelow)",
            nameFa = "برنج پخته ایرانی (چلو زعفرانی)",
            aliases = listOf("chelow", "polo", "rice", "berenj", "چلو", "پلو", "برنج"),
            category = "Iranian Staples",
            sourceType = NutritionDataSource.DATABASE_IRANIAN_FCT,
            sourceCitation = "Iranian Food Composition Table (Fixture)",
            nutrientsPer100g = NutrientProfile(
                energyKcal = 130.0,
                proteinG = 2.7,
                fatG = 0.4,
                carbsG = 28.2,
                fiberG = 0.4,
                vitaminCMg = 0.0,
                vitaminDUg = null, // Unknown in fixture
                vitaminB12Ug = 0.0,
                folateUg = 8.0,
                vitaminAUg = null,
                calciumMg = 10.0,
                potassiumMg = 35.0,
                magnesiumMg = 12.0,
                sodiumMg = 140.0,
                ironMg = 0.2,
                zincMg = 0.5,
                seleniumUg = 7.5
            ),
            householdMeasures = listOf(
                HouseholdMeasure("spoon_rice", "1 tbsp (~20g)", "۱ قاشق غذاخوری (~۲۰ گرم)", 20.0),
                HouseholdMeasure("kafgir_rice", "1 serving spoon / Kafgir (~90g)", "۱ کفگیر (~۹۰ گرم)", 90.0),
                HouseholdMeasure("plate_rice", "1 small plate (~220g)", "۱ بشقاب کوچک (~۲۲۰ گرم)", 220.0)
            )
        ),
        FoodItem(
            id = "sangak_bread",
            nameEn = "Whole-Wheat Sangak Bread",
            nameFa = "نان سنگک سبوس‌دار",
            aliases = listOf("sangak", "bread", "noon", "سنگک", "نان"),
            category = "Iranian Staples",
            sourceType = NutritionDataSource.DATABASE_IRANIAN_FCT,
            sourceCitation = "Iranian Food Composition Table (Fixture)",
            nutrientsPer100g = NutrientProfile(
                energyKcal = 252.0,
                proteinG = 9.0,
                fatG = 1.3,
                carbsG = 51.0,
                fiberG = 6.2,
                vitaminCMg = 0.0,
                vitaminDUg = 0.0,
                vitaminB12Ug = 0.0,
                folateUg = 44.0,
                vitaminAUg = 0.0,
                calciumMg = 36.0,
                potassiumMg = 240.0,
                magnesiumMg = 68.0,
                sodiumMg = 420.0,
                ironMg = 2.8,
                zincMg = 1.7,
                seleniumUg = null
            ),
            householdMeasures = listOf(
                HouseholdMeasure("kaf_sangak", "1 palm-sized piece (~35g)", "۱ کف دست (~۳۵ گرم)", 35.0),
                HouseholdMeasure("quarter_sangak", "1/4 loaf (~110g)", "یک‌چهارم نان (~۱۱۰ گرم)", 110.0)
            )
        ),
        FoodItem(
            id = "grilled_chicken_breast",
            nameEn = "Grilled Chicken Breast (Joojeh Style / Lean)",
            nameFa = "سینه مرغ کبابی (بدون پوست)",
            aliases = listOf("chicken", "joojeh", "morgh", "مرغ", "جوجه"),
            category = "Poultry & Meat",
            sourceType = NutritionDataSource.DATABASE_USDA,
            sourceCitation = "USDA FoodData Central (Fixture)",
            nutrientsPer100g = NutrientProfile(
                energyKcal = 165.0,
                proteinG = 31.0,
                fatG = 3.6,
                carbsG = 0.0,
                fiberG = 0.0,
                vitaminCMg = 0.0,
                vitaminDUg = 0.1,
                vitaminB12Ug = 0.3,
                folateUg = 4.0,
                vitaminAUg = 6.0,
                calciumMg = 15.0,
                potassiumMg = 256.0,
                magnesiumMg = 29.0,
                sodiumMg = 74.0,
                ironMg = 1.0,
                zincMg = 1.0,
                seleniumUg = 27.6
            ),
            householdMeasures = listOf(
                HouseholdMeasure("skewer_joojeh", "1 skewer (~180g)", "۱ سیخ (~۱۸۰ گرم)", 180.0),
                HouseholdMeasure("palm_chicken", "1 medium fillet (~120g)", "۱ فیله متوسط (~۱۲۰ گرم)", 120.0)
            )
        ),
        FoodItem(
            id = "beef_stew_lean",
            nameEn = "Lean Braised Beef Chuck / Lamb",
            nameFa = "گوشت گوساله کم‌چرب پخته",
            aliases = listOf("beef", "lamb", "goosht", "گوشت", "گوسفند"),
            category = "Poultry & Meat",
            sourceType = NutritionDataSource.DATABASE_USDA,
            sourceCitation = "USDA FoodData Central (Fixture)",
            nutrientsPer100g = NutrientProfile(
                energyKcal = 215.0,
                proteinG = 28.0,
                fatG = 10.5,
                carbsG = 0.0,
                fiberG = 0.0,
                vitaminCMg = 0.0,
                vitaminDUg = 0.2,
                vitaminB12Ug = 2.6,
                folateUg = 8.0,
                vitaminAUg = 0.0,
                calciumMg = 18.0,
                potassiumMg = 318.0,
                magnesiumMg = 22.0,
                sodiumMg = 68.0,
                ironMg = 2.9,
                zincMg = 6.2,
                seleniumUg = 26.0
            ),
            householdMeasures = listOf(
                HouseholdMeasure("cube_meat", "3 stew pieces (~90g)", "۳ تکه خورشتی (~۹۰ گرم)", 90.0)
            )
        ),
        FoodItem(
            id = "salmon_fillet",
            nameEn = "Baked Atlantic Salmon",
            nameFa = "ماهی سالمون کبابی",
            aliases = listOf("salmon", "fish", "mahi", "سالمون", "ماهی"),
            category = "Seafood",
            sourceType = NutritionDataSource.DATABASE_USDA,
            sourceCitation = "USDA FoodData Central (Fixture)",
            nutrientsPer100g = NutrientProfile(
                energyKcal = 206.0,
                proteinG = 22.1,
                fatG = 12.4,
                carbsG = 0.0,
                fiberG = 0.0,
                vitaminCMg = 3.7,
                vitaminDUg = 11.1,
                vitaminB12Ug = 2.8,
                folateUg = 29.0,
                vitaminAUg = 69.0,
                calciumMg = 15.0,
                potassiumMg = 384.0,
                magnesiumMg = 27.0,
                sodiumMg = 61.0,
                ironMg = 0.3,
                zincMg = 0.4,
                seleniumUg = 41.4
            ),
            householdMeasures = listOf(
                HouseholdMeasure("fillet_salmon", "1 fillet (~150g)", "۱ فیله (~۱۵۰ گرم)", 150.0)
            )
        ),
        FoodItem(
            id = "red_kidney_beans",
            nameEn = "Cooked Red Kidney Beans",
            nameFa = "لوبیا قرمز پخته",
            aliases = listOf("beans", "loobia", "لوبیا"),
            category = "Legumes",
            sourceType = NutritionDataSource.DATABASE_USDA,
            sourceCitation = "USDA FoodData Central (Fixture)",
            nutrientsPer100g = NutrientProfile(
                energyKcal = 127.0,
                proteinG = 8.7,
                fatG = 0.5,
                carbsG = 22.8,
                fiberG = 6.4,
                vitaminCMg = 1.2,
                vitaminDUg = 0.0,
                vitaminB12Ug = 0.0,
                folateUg = 130.0,
                vitaminAUg = 0.0,
                calciumMg = 35.0,
                potassiumMg = 405.0,
                magnesiumMg = 42.0,
                sodiumMg = 2.0,
                ironMg = 2.2,
                zincMg = 1.0,
                seleniumUg = 1.2
            ),
            householdMeasures = listOf(
                HouseholdMeasure("half_cup_beans", "1/2 cup (~90g)", "نصف پیمانه (~۹۰ گرم)", 90.0)
            )
        ),
        FoodItem(
            id = "green_lentils_cooked",
            nameEn = "Cooked Brown/Green Lentils",
            nameFa = "عدس پخته",
            aliases = listOf("lentils", "adas", "عدس"),
            category = "Legumes",
            sourceType = NutritionDataSource.DATABASE_USDA,
            sourceCitation = "USDA FoodData Central (Fixture)",
            nutrientsPer100g = NutrientProfile(
                energyKcal = 116.0,
                proteinG = 9.0,
                fatG = 0.4,
                carbsG = 20.1,
                fiberG = 7.9,
                vitaminCMg = 1.5,
                vitaminDUg = 0.0,
                vitaminB12Ug = 0.0,
                folateUg = 181.0,
                vitaminAUg = 0.4,
                calciumMg = 19.0,
                potassiumMg = 369.0,
                magnesiumMg = 36.0,
                sodiumMg = 2.0,
                ironMg = 3.3,
                zincMg = 1.3,
                seleniumUg = 2.8
            ),
            householdMeasures = listOf(
                HouseholdMeasure("bowl_lentils", "1 bowl (~220g)", "۱ کاسه (~۲۲۰ گرم)", 220.0)
            )
        ),
        FoodItem(
            id = "sabzi_herbs_fresh",
            nameEn = "Fresh Persian Sabzi Herbs (Parsley/Coriander/Leek)",
            nameFa = "سبزیجات معطر تازه (جعفری، گشنیز، تره)",
            aliases = listOf("sabzi", "herbs", "parsley", "سبزی", "جعفری"),
            category = "Vegetables",
            sourceType = NutritionDataSource.DATABASE_IRANIAN_FCT,
            sourceCitation = "Iranian Food Composition Table (Fixture)",
            nutrientsPer100g = NutrientProfile(
                energyKcal = 34.0,
                proteinG = 2.8,
                fatG = 0.5,
                carbsG = 5.4,
                fiberG = 3.2,
                vitaminCMg = 85.0,
                vitaminDUg = 0.0,
                vitaminB12Ug = 0.0,
                folateUg = 112.0,
                vitaminAUg = 380.0,
                calciumMg = 110.0,
                potassiumMg = 480.0,
                magnesiumMg = 42.0,
                sodiumMg = 38.0,
                ironMg = 4.2,
                zincMg = 0.7,
                seleniumUg = null
            )
        ),
        FoodItem(
            id = "eggplant_roasted",
            nameEn = "Roasted Eggplant (Aubergine)",
            nameFa = "بادمجان کبابی",
            aliases = listOf("eggplant", "bademjan", "بادمجان"),
            category = "Vegetables",
            sourceType = NutritionDataSource.DATABASE_USDA,
            sourceCitation = "USDA FoodData Central (Fixture)",
            nutrientsPer100g = NutrientProfile(
                energyKcal = 35.0,
                proteinG = 0.8,
                fatG = 0.2,
                carbsG = 8.6,
                fiberG = 2.5,
                vitaminCMg = 1.3,
                vitaminDUg = 0.0,
                vitaminB12Ug = 0.0,
                folateUg = 14.0,
                vitaminAUg = 1.8,
                calciumMg = 6.0,
                potassiumMg = 123.0,
                magnesiumMg = 11.0,
                sodiumMg = 1.0,
                ironMg = 0.25,
                zincMg = 0.12,
                seleniumUg = null
            )
        ),
        FoodItem(
            id = "whole_egg",
            nameEn = "Whole Chicken Egg (Cooked)",
            nameFa = "تخم‌مرغ کامل پخته",
            aliases = listOf("egg", "tokhme morgh", "تخم مرغ"),
            category = "Dairy & Eggs",
            sourceType = NutritionDataSource.DATABASE_USDA,
            sourceCitation = "USDA FoodData Central (Fixture)",
            nutrientsPer100g = NutrientProfile(
                energyKcal = 155.0,
                proteinG = 12.6,
                fatG = 10.6,
                carbsG = 1.1,
                fiberG = 0.0,
                vitaminCMg = 0.0,
                vitaminDUg = 2.2,
                vitaminB12Ug = 1.1,
                folateUg = 44.0,
                vitaminAUg = 149.0,
                calciumMg = 50.0,
                potassiumMg = 126.0,
                magnesiumMg = 10.0,
                sodiumMg = 124.0,
                ironMg = 1.2,
                zincMg = 1.05,
                seleniumUg = 30.8
            ),
            householdMeasures = listOf(
                HouseholdMeasure("one_egg", "1 large egg (~50g)", "۱ عدد بزرگ (~۵۰ گرم)", 50.0),
                HouseholdMeasure("two_eggs", "2 large eggs (~100g)", "۲ عدد بزرگ (~۱۰۰ گرم)", 100.0)
            )
        ),
        FoodItem(
            id = "greek_yogurt",
            nameEn = "Strained Plain Yogurt (Mast-e Chekideh / Greek)",
            nameFa = "ماست چکیده یا یونانی کم‌چرب",
            aliases = listOf("yogurt", "mast", "ماست", "چکیده"),
            category = "Dairy & Eggs",
            sourceType = NutritionDataSource.DATABASE_USDA,
            sourceCitation = "USDA FoodData Central (Fixture)",
            nutrientsPer100g = NutrientProfile(
                energyKcal = 73.0,
                proteinG = 9.9,
                fatG = 1.9,
                carbsG = 3.9,
                fiberG = 0.0,
                vitaminCMg = 0.8,
                vitaminDUg = 0.0,
                vitaminB12Ug = 0.5,
                folateUg = 12.0,
                vitaminAUg = 26.0,
                calciumMg = 115.0,
                potassiumMg = 141.0,
                magnesiumMg = 11.0,
                sodiumMg = 47.0,
                ironMg = 0.05,
                zincMg = 0.6,
                seleniumUg = 12.4
            ),
            householdMeasures = listOf(
                HouseholdMeasure("cup_yogurt", "1 cup (~170g)", "۱ پیاله (~۱۷۰ گرم)", 170.0)
            )
        ),
        FoodItem(
            id = "kashk_liquid",
            nameEn = "Pasteurized Liquid Kashk (Fermented Whey)",
            nameFa = "کشک پاستوریزه",
            aliases = listOf("kashk", "کشک"),
            category = "Iranian Staples",
            sourceType = NutritionDataSource.DATABASE_IRANIAN_FCT,
            sourceCitation = "Iranian Food Composition Table (Fixture)",
            nutrientsPer100g = NutrientProfile(
                energyKcal = 108.0,
                proteinG = 12.4,
                fatG = 3.2,
                carbsG = 6.5,
                fiberG = 0.0,
                vitaminCMg = 0.0,
                vitaminDUg = null,
                vitaminB12Ug = null,
                folateUg = null,
                vitaminAUg = null,
                calciumMg = 320.0,
                potassiumMg = 210.0,
                magnesiumMg = 24.0,
                sodiumMg = 680.0,
                ironMg = 0.4,
                zincMg = 1.1,
                seleniumUg = null
            ),
            householdMeasures = listOf(
                HouseholdMeasure("tbsp_kashk", "1 tbsp (~18g)", "۱ قاشق غذاخوری (~۱۸ گرم)", 18.0)
            )
        ),
        FoodItem(
            id = "extra_virgin_olive_oil",
            nameEn = "Extra Virgin Olive Oil",
            nameFa = "روغن زیتون فرابکر",
            aliases = listOf("olive oil", "roghan zeytoon", "روغن زیتون"),
            category = "Fats & Oils",
            sourceType = NutritionDataSource.DATABASE_USDA,
            sourceCitation = "USDA FoodData Central (Fixture)",
            nutrientsPer100g = NutrientProfile(
                energyKcal = 884.0,
                proteinG = 0.0,
                fatG = 100.0,
                carbsG = 0.0,
                fiberG = 0.0,
                vitaminCMg = 0.0,
                vitaminDUg = 0.0,
                vitaminB12Ug = 0.0,
                folateUg = 0.0,
                vitaminAUg = 0.0,
                calciumMg = 1.0,
                potassiumMg = 1.0,
                magnesiumMg = 0.0,
                sodiumMg = 2.0,
                ironMg = 0.56,
                zincMg = 0.0,
                seleniumUg = 0.0
            ),
            householdMeasures = listOf(
                HouseholdMeasure("tsp_oil", "1 tsp (~5g)", "۱ قاشق چایخوری (~۵ گرم)", 5.0),
                HouseholdMeasure("tbsp_oil", "1 tbsp (~14g)", "۱ قاشق غذاخوری (~۱۴ گرم)", 14.0)
            )
        ),
        FoodItem(
            id = "walnuts_raw",
            nameEn = "Raw Persian Walnuts",
            nameFa = "مغز گردوی ایرانی",
            aliases = listOf("walnut", "gerdoo", "گردو"),
            category = "Nuts & Seeds",
            sourceType = NutritionDataSource.DATABASE_USDA,
            sourceCitation = "USDA FoodData Central (Fixture)",
            nutrientsPer100g = NutrientProfile(
                energyKcal = 654.0,
                proteinG = 15.2,
                fatG = 65.2,
                carbsG = 13.7,
                fiberG = 6.7,
                vitaminCMg = 1.3,
                vitaminDUg = 0.0,
                vitaminB12Ug = 0.0,
                folateUg = 98.0,
                vitaminAUg = 1.0,
                calciumMg = 98.0,
                potassiumMg = 441.0,
                magnesiumMg = 158.0,
                sodiumMg = 2.0,
                ironMg = 2.9,
                zincMg = 3.1,
                seleniumUg = 4.9
            ),
            householdMeasures = listOf(
                HouseholdMeasure("half_walnut", "2 halves (~10g)", "۲ عدد مغز (~۱۰ گرم)", 10.0)
            )
        ),
        FoodItem(
            id = "rolled_oats",
            nameEn = "Rolled Oats (Dry)",
            nameFa = "جو دوسر پرک",
            aliases = listOf("oats", "oatmeal", "jow do sar", "جو دوسر"),
            category = "Grains",
            sourceType = NutritionDataSource.DATABASE_USDA,
            sourceCitation = "USDA FoodData Central (Fixture)",
            nutrientsPer100g = NutrientProfile(
                energyKcal = 379.0,
                proteinG = 13.2,
                fatG = 6.5,
                carbsG = 67.7,
                fiberG = 10.1,
                vitaminCMg = 0.0,
                vitaminDUg = 0.0,
                vitaminB12Ug = 0.0,
                folateUg = 32.0,
                vitaminAUg = 0.0,
                calciumMg = 52.0,
                potassiumMg = 362.0,
                magnesiumMg = 138.0,
                sodiumMg = 6.0,
                ironMg = 4.3,
                zincMg = 3.6,
                seleniumUg = 28.9
            ),
            householdMeasures = listOf(
                HouseholdMeasure("half_cup_oats", "1/2 cup (~45g)", "نصف پیمانه (~۴۵ گرم)", 45.0)
            )
        ),
        FoodItem(
            id = "dates_mazafati",
            nameEn = "Mazafati Bam Dates",
            nameFa = "خرمای مضافتی بم",
            aliases = listOf("dates", "khorma", "خرما"),
            category = "Fruits",
            sourceType = NutritionDataSource.DATABASE_IRANIAN_FCT,
            sourceCitation = "Iranian Food Composition Table (Fixture)",
            nutrientsPer100g = NutrientProfile(
                energyKcal = 277.0,
                proteinG = 1.8,
                fatG = 0.2,
                carbsG = 75.0,
                fiberG = 6.7,
                vitaminCMg = 0.0,
                vitaminDUg = 0.0,
                vitaminB12Ug = 0.0,
                folateUg = 15.0,
                vitaminAUg = 7.0,
                calciumMg = 64.0,
                potassiumMg = 696.0,
                magnesiumMg = 54.0,
                sodiumMg = 1.0,
                ironMg = 0.9,
                zincMg = 0.4,
                seleniumUg = null
            ),
            householdMeasures = listOf(
                HouseholdMeasure("two_dates", "2 dates (~18g)", "۲ عدد خرما (~۱۸ گرم)", 18.0)
            )
        ),
        FoodItem(
            id = "quinoa_cooked",
            nameEn = "Cooked Quinoa",
            nameFa = "کینوا پخته",
            aliases = listOf("quinoa", "کینوا"),
            category = "Grains",
            sourceType = NutritionDataSource.DATABASE_USDA,
            sourceCitation = "USDA FoodData Central (Fixture)",
            nutrientsPer100g = NutrientProfile(
                energyKcal = 120.0,
                proteinG = 4.4,
                fatG = 1.9,
                carbsG = 21.3,
                fiberG = 2.8,
                vitaminCMg = 0.0,
                vitaminDUg = 0.0,
                vitaminB12Ug = 0.0,
                folateUg = 42.0,
                vitaminAUg = 0.5,
                calciumMg = 17.0,
                potassiumMg = 172.0,
                magnesiumMg = 64.0,
                sodiumMg = 7.0,
                ironMg = 1.5,
                zincMg = 1.1,
                seleniumUg = 2.8
            ),
            householdMeasures = listOf(
                HouseholdMeasure("cup_quinoa", "1 cup (~185g)", "۱ پیمانه (~۱۸۵ گرم)", 185.0)
            )
        ),
        FoodItem(
            id = "whey_protein_isolate",
            nameEn = "Whey Protein Isolate Powder",
            nameFa = "پودر پروتئین وی ایزوله",
            aliases = listOf("whey", "protein", "پروتئین", "وی"),
            category = "Supplements",
            sourceType = NutritionDataSource.DEV_FIXTURE,
            sourceCitation = "Label Nutrition Benchmark (Dev Fixture — Micronutrients Unknown)",
            nutrientsPer100g = NutrientProfile(
                energyKcal = 370.0,
                proteinG = 85.0,
                fatG = 1.0,
                carbsG = 3.0,
                fiberG = 0.0,
                // Label only provides macros + calcium + sodium; other micronutrients are explicitly UNKNOWN (null)
                vitaminCMg = null,
                vitaminDUg = null,
                vitaminB12Ug = null,
                folateUg = null,
                vitaminAUg = null,
                calciumMg = 380.0,
                potassiumMg = null,
                magnesiumMg = null,
                sodiumMg = 240.0,
                ironMg = null,
                zincMg = null,
                seleniumUg = null
            ),
            householdMeasures = listOf(
                HouseholdMeasure("one_scoop", "1 scoop (~30g)", "۱ اسکوپ (~۳۰ گرم)", 30.0)
            )
        )
    )

    val recipes: List<RecipeItem> = listOf(
        RecipeItem(
            id = "recipe_ghormeh_sabzi",
            nameEn = "Ghormeh Sabzi (Persian Herb & Kidney Bean Stew)",
            nameFa = "قورمه‌سبزی با برنج",
            aliases = listOf("ghormeh sabzi", "قورمه سبزی", "خورشت"),
            baseServings = 4,
            ingredients = listOf(
                RecipeIngredient("sabzi_herbs_fresh", 450.0, "4 cups finely chopped", "۴ پیمانه سبزی خردشده"),
                RecipeIngredient("beef_stew_lean", 360.0, "360g cubed", "۳۶۰ گرم گوشت خورشتی"),
                RecipeIngredient("red_kidney_beans", 260.0, "1.5 cups cooked", "۱.۵ پیمانه لوبیا قرمز پخته"),
                RecipeIngredient("extra_virgin_olive_oil", 28.0, "2 tbsp", "۲ قاشق غذاخوری روغن زیتون"),
                RecipeIngredient("cooked_iranian_rice", 600.0, "4 side servings", "۴ وعده چلو")
            ),
            prepStepsEn = listOf(
                "Sauté chopped herbs gently in 1 tbsp olive oil for 10 minutes until aromatic.",
                "Brown cubed beef in remaining oil, add turmeric and water, and simmer 45 minutes.",
                "Stir in cooked kidney beans, sautéed herbs, and dried limes; simmer 30 minutes.",
                "Serve alongside steamed saffron rice."
            ),
            prepStepsFa = listOf(
                "سبزی قورمه خردشده را با ۱ قاشق روغن زیتون به آرامی تفت دهید.",
                "گوشت را با زردچوبه تفت داده و با آب ۴۵ دقیقه بپزید.",
                "لوبیا قرمز پخته، سبزی تفت‌داده و لیمو عمانی را اضافه کرده و ۳۰ دقیقه جا بیاندازید.",
                "با برنج دم‌کشیده سرو کنید."
            ),
            sourceType = NutritionDataSource.DATABASE_IRANIAN_FCT,
            sourceCitation = "Calculated from ingredient database entries",
            tags = listOf("Iranian", "High-Protein", "Balanced")
        ),
        RecipeItem(
            id = "recipe_chelow_joojeh",
            nameEn = "Chelow Joojeh Kabab (Saffron Grilled Chicken & Rice)",
            nameFa = "چلو جوجه‌کباب زعفرانی",
            aliases = listOf("joojeh kabab", "chelow", "جوجه‌کباب", "جوجه کباب"),
            baseServings = 2,
            ingredients = listOf(
                RecipeIngredient("grilled_chicken_breast", 360.0, "2 skewers (180g each)", "۲ سیخ ۱۸۰ گرمی سینه مرغ"),
                RecipeIngredient("cooked_iranian_rice", 400.0, "2 plates cooked rice", "۲ پرس برنج پخته"),
                RecipeIngredient("extra_virgin_olive_oil", 14.0, "1 tbsp marinade", "۱ قاشق غذاخوری روغن زیتون")
            ),
            prepStepsEn = listOf(
                "Marinate diced chicken breast in saffron, onion, lemon juice, and olive oil for 2 hours.",
                "Grill skewers over high heat until golden and juicy.",
                "Serve with steamed Iranian rice and grilled tomato."
            ),
            prepStepsFa = listOf(
                "سینه مرغ را ۲ ساعت در زعفران، پیاز، آبلیمو و روغن زیتون مزه دار کنید.",
                "روی حرارت بالا کبابی کنید تا طلایی و آبدار شود.",
                "به همراه برنج و گوجه کبابی سرو کنید."
            ),
            sourceType = NutritionDataSource.DATABASE_USDA,
            sourceCitation = "Calculated from ingredient database entries",
            tags = listOf("Iranian", "High-Protein", "Training Day")
        ),
        RecipeItem(
            id = "recipe_adasi_bowl",
            nameEn = "Adasi (Persian Spiced Lentil Breakfast Stew)",
            nameFa = "عدسی مقوی ایرانی",
            aliases = listOf("adasi", "lentil stew", "عدسی"),
            baseServings = 2,
            ingredients = listOf(
                RecipeIngredient("green_lentils_cooked", 440.0, "2 bowls cooked lentils", "۲ کاسه عدس پخته"),
                RecipeIngredient("extra_virgin_olive_oil", 14.0, "1 tbsp", "۱ قاشق غذاخوری روغن زیتون"),
                RecipeIngredient("sangak_bread", 110.0, "2 palm-sized slices", "۲ کف دست نان سنگک")
            ),
            prepStepsEn = listOf(
                "Simmer lentils with sautéed onion, cumin, turmeric, and black pepper until thick.",
                "Finish with a drizzle of extra virgin olive oil and fresh lemon.",
                "Pair with whole-wheat Sangak bread."
            ),
            prepStepsFa = listOf(
                "عدس را با پیاز داغ، زیره و زردچوبه بپزید تا لعاب بیندازد.",
                "با روغن زیتون فرابکر و آبلیمو تازه سرو کنید.",
                "همراه نان سنگک میل نمایید."
            ),
            sourceType = NutritionDataSource.DATABASE_IRANIAN_FCT,
            sourceCitation = "Calculated from ingredient database entries",
            tags = listOf("Iranian", "Vegetarian", "Mediterranean", "High-Fiber")
        ),
        RecipeItem(
            id = "recipe_kashke_bademjan",
            nameEn = "Light Kashke Bademjan (Roasted Eggplant & Kashk)",
            nameFa = "کشک بادمجان رژیمی",
            aliases = listOf("kashke bademjan", "کشک بادمجان"),
            baseServings = 2,
            ingredients = listOf(
                RecipeIngredient("eggplant_roasted", 400.0, "2 medium roasted eggplants", "۲ بادمجان کبابی متوسط"),
                RecipeIngredient("kashk_liquid", 72.0, "4 tbsp kashk", "۴ قاشق کشک پاستوریزه"),
                RecipeIngredient("walnuts_raw", 30.0, "6 walnut halves crushed", "۶ مغز گردوی خردشده"),
                RecipeIngredient("extra_virgin_olive_oil", 14.0, "1 tbsp", "۱ قاشق غذاخوری روغن زیتون"),
                RecipeIngredient("sangak_bread", 70.0, "2 small pieces", "۲ تکه نان سنگک")
            ),
            prepStepsEn = listOf(
                "Roast whole eggplants until tender, peel, and mash.",
                "Warm sautéed garlic, mint, and olive oil; fold into mashed eggplant with kashk.",
                "Top with crushed walnuts and serve with Sangak bread."
            ),
            prepStepsFa = listOf(
                "بادمجان‌ها را کبابی، پوست‌کنده و له کنید.",
                "با سیر، نعنا داغ سبک، روغن زیتون و کشک مخلوط کنید.",
                "با گردوی خردشده تزیین و با سنگک سرو کنید."
            ),
            sourceType = NutritionDataSource.DATABASE_IRANIAN_FCT,
            sourceCitation = "Calculated from ingredient database entries",
            tags = listOf("Iranian", "Vegetarian", "High-Calcium")
        ),
        RecipeItem(
            id = "recipe_kookoo_sabzi",
            nameEn = "Kookoo Sabzi (Persian Herb Frittata)",
            nameFa = "کوکوسبزی با گردو",
            aliases = listOf("kookoo sabzi", "herb frittata", "کوکو سبزی", "کوکوسبزی"),
            baseServings = 2,
            ingredients = listOf(
                RecipeIngredient("sabzi_herbs_fresh", 200.0, "2 cups chopped herbs", "۲ پیمانه سبزی کوکو"),
                RecipeIngredient("whole_egg", 200.0, "4 large eggs", "۴ عدد تخم‌مرغ"),
                RecipeIngredient("walnuts_raw", 20.0, "4 walnut halves", "۴ مغز گردو"),
                RecipeIngredient("extra_virgin_olive_oil", 14.0, "1 tbsp", "۱ قاشق روغن زیتون")
            ),
            prepStepsEn = listOf(
                "Whisk eggs with fresh finely chopped herbs, turmeric, pepper, and chopped walnuts.",
                "Cook gently in a covered non-stick pan over olive oil for 10 minutes per side."
            ),
            prepStepsFa = listOf(
                "تخم‌مرغ‌ها را با سبزی تازه خردشده، گردو و ادویه هم بزنید.",
                "در تابه با روغن زیتون و حرارت ملایم هر طرف را ۱۰ دقیقه بپزید."
            ),
            sourceType = NutritionDataSource.DATABASE_IRANIAN_FCT,
            sourceCitation = "Calculated from ingredient database entries",
            tags = listOf("Iranian", "Low-Carb", "Keto-Friendly", "Atkins-Friendly")
        ),
        RecipeItem(
            id = "recipe_med_salmon_quinoa",
            nameEn = "Mediterranean Salmon, Quinoa & Greens Bowl",
            nameFa = "کاسه سالمون مدیترانه‌ای و کینوا",
            aliases = listOf("salmon bowl", "mediterranean", "سالمون", "مدیترانه‌ای"),
            baseServings = 1,
            ingredients = listOf(
                RecipeIngredient("salmon_fillet", 150.0, "1 fillet (150g)", "۱ فیله سالمون ۱۵۰ گرمی"),
                RecipeIngredient("quinoa_cooked", 185.0, "1 cup cooked quinoa", "۱ پیمانه کینوا پخته"),
                RecipeIngredient("sabzi_herbs_fresh", 60.0, "1 cup greens & parsley", "۱ پیمانه سبزیجات تازه"),
                RecipeIngredient("extra_virgin_olive_oil", 10.0, "2 tsp", "۲ قاشق چایخوری روغن زیتون")
            ),
            prepStepsEn = listOf(
                "Bake salmon at 200°C for 12 minutes with lemon and herbs.",
                "Assemble over warm quinoa and fresh greens; finish with olive oil."
            ),
            prepStepsFa = listOf(
                "فیله سالمون را ۱۲ دقیقه در فر ۲۰۰ درجه با لیمو بپزید.",
                "روی کینوا و سبزیجات تازه قرار دهید و روغن زیتون اضافه کنید."
            ),
            sourceType = NutritionDataSource.DATABASE_USDA,
            sourceCitation = "Calculated from ingredient database entries",
            tags = listOf("International", "Mediterranean", "High-Omega3")
        ),
        RecipeItem(
            id = "recipe_pro_oats",
            nameEn = "Protein Oats with Dates, Yogurt & Walnuts",
            nameFa = "اوتمیل پروتئینی با خرما و ماست یونانی",
            aliases = listOf("oats", "protein oatmeal", "اوتمیل", "صبحانه"),
            baseServings = 1,
            ingredients = listOf(
                RecipeIngredient("rolled_oats", 45.0, "1/2 cup dry oats", "نصف پیمانه جو دوسر"),
                RecipeIngredient("greek_yogurt", 150.0, "1 bowl yogurt", "۱ پیاله ماست چکیده"),
                RecipeIngredient("whey_protein_isolate", 30.0, "1 scoop whey isolate", "۱ اسکوپ پروتئین وی"),
                RecipeIngredient("dates_mazafati", 18.0, "2 chopped dates", "۲ عدد خرمای خردشده"),
                RecipeIngredient("walnuts_raw", 15.0, "3 walnut halves", "۳ مغز گردو")
            ),
            prepStepsEn = listOf(
                "Simmer oats in water or milk for 4 minutes, let cool slightly, then stir in yogurt and whey.",
                "Top with chopped Mazafati dates and crushed walnuts."
            ),
            prepStepsFa = listOf(
                "جو دوسر را ۴ دقیقه بپزید و کمی خنک کنید، سپس ماست و پودر وی را اضافه نمایید.",
                "با خرمای مضافتی و گردو تزیین کنید."
            ),
            sourceType = NutritionDataSource.DEV_FIXTURE,
            sourceCitation = "Combined USDA/IFCT + whey label fixture (partial micronutrients unknown)",
            tags = listOf("International", "High-Protein", "Pre-Workout")
        )
    )

    fun findFood(id: String, customFoods: List<FoodItem> = emptyList()): FoodItem? {
        return foods.firstOrNull { it.id == id } ?: customFoods.firstOrNull { it.id == id }
    }

    fun findRecipe(id: String): RecipeItem? = recipes.firstOrNull { it.id == id }
}
