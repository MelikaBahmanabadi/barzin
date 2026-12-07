package com.example.core.i18n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.core.model.PrimaryGoal
import com.example.core.model.SelectableEatingPattern

@Immutable
data class ExtendedStrings(
    val navNutrition: String,
    val goalsAndPersonalization: String,
    val editGoalsAndPlan: String,
    val primaryGoalLabel: String,
    val whyThisPlan: String,
    val reviewProposedChanges: String,
    val confirmAndApplyPlan: String,
    val trainingExperienceLabel: String,
    val weeklyAvailabilityLabel: String,
    val availableEquipmentLabel: String,
    val bodyInputsForBmrTitle: String,
    val dietaryAndAllergiesLabel: String,
    val movementLimitationsLabel: String,
    val weightHistoryPatternTitle: String,
    val yoyoWarningNote: String,
    val tabWeeklyPlan: String,
    val regeneratePlan: String,
    val swapExercise: String,
    val markDayCompleted: String,
    val dayCompletedLabel: String,
    val startPlanDayWorkout: String,
    val techniqueAndAlternatives: String,
    val tabBodyMetrics: String,
    val tabAssessments: String,
    val staticTestsLabel: String,
    val dynamicTestsLabel: String,
    val recordAssessment: String,
    val baselineVsLatest: String,
    val stopConditionsLabel: String,
    val statusCompleted: String,
    val statusSkipped: String,
    val statusIncomplete: String,
    val statusUnscored: String,
    val skipReasonLabel: String,
    val nutritionTabDaily: String,
    val nutritionTabFoodsRecipes: String,
    val nutritionTabTargetsPatterns: String,
    val maintenanceEstimateTitle: String,
    val calorieTargetTitle: String,
    val eatingPatternsTitle: String,
    val vitaminsLabel: String,
    val majorMineralsLabel: String,
    val traceMineralsLabel: String,
    val unknownNutrientText: String,
    val databaseBackedLabel: String,
    val userEstimateLabel: String,
    val devFixtureLabel: String,
    val addCustomFood: String,
    val servingsLabel: String,
    val totalRecipeLabel: String,
    val perServingLabel: String,
    val addToMealButton: String,
    val domainRulesGovernanceTitle: String,
    val devFixturePreviewSwitch: String,
    val yoyoNotSelectableHint: String,
    val continueOfflineButton: String,
    val offlineModeSubtitle: String,
    val localOfflineBadge: String,
    val connectGoogleHint: String,
    val offlineAccountCardTitle: String,
    val offlineUsernameLabel: String,
    val offlinePasswordLabel: String,
    val offlineSignInButton: String,
    val offlineCreateAccountButton: String
) {
    fun goalLabel(goal: PrimaryGoal, lang: AppLanguage): String = when (lang) {
        AppLanguage.PERSIAN -> when (goal) {
            PrimaryGoal.FAT_LOSS -> "چربی‌سوزی"
            PrimaryGoal.WEIGHT_GAIN -> "افزایش وزن"
            PrimaryGoal.MUSCLE_GAIN -> "عضله‌سازی"
            PrimaryGoal.WEIGHT_MAINTENANCE -> "تثبیت وزن"
            PrimaryGoal.STRENGTH -> "قدرت"
            PrimaryGoal.MOBILITY -> "تحرک و انعطاف"
            PrimaryGoal.GENERAL_FITNESS -> "تناسب اندام عمومی"
        }
        AppLanguage.ARABIC -> when (goal) {
            PrimaryGoal.FAT_LOSS -> "حرق الدهون"
            PrimaryGoal.WEIGHT_GAIN -> "زيادة الوزن"
            PrimaryGoal.MUSCLE_GAIN -> "بناء العضلات"
            PrimaryGoal.WEIGHT_MAINTENANCE -> "تثبيت الوزن"
            PrimaryGoal.STRENGTH -> "القوة"
            PrimaryGoal.MOBILITY -> "المرونة والحركة"
            PrimaryGoal.GENERAL_FITNESS -> "اللياقة العامة"
        }
        AppLanguage.GERMAN -> when (goal) {
            PrimaryGoal.FAT_LOSS -> "Fettabbau"
            PrimaryGoal.WEIGHT_GAIN -> "Gewichtszunahme"
            PrimaryGoal.MUSCLE_GAIN -> "Muskelaufbau"
            PrimaryGoal.WEIGHT_MAINTENANCE -> "Gewicht halten"
            PrimaryGoal.STRENGTH -> "Maximalkraft"
            PrimaryGoal.MOBILITY -> "Mobilität"
            PrimaryGoal.GENERAL_FITNESS -> "Allgemeine Fitness"
        }
        AppLanguage.ENGLISH -> when (goal) {
            PrimaryGoal.FAT_LOSS -> "Fat Loss"
            PrimaryGoal.WEIGHT_GAIN -> "Weight Gain"
            PrimaryGoal.MUSCLE_GAIN -> "Muscle Gain"
            PrimaryGoal.WEIGHT_MAINTENANCE -> "Maintenance"
            PrimaryGoal.STRENGTH -> "Strength"
            PrimaryGoal.MOBILITY -> "Mobility"
            PrimaryGoal.GENERAL_FITNESS -> "General Fitness"
        }
    }

    fun patternLabel(pattern: SelectableEatingPattern, lang: AppLanguage): String = when (lang) {
        AppLanguage.PERSIAN -> when (pattern) {
            SelectableEatingPattern.NONE -> "انعطاف‌پذیر (بدون الگو)"
            SelectableEatingPattern.MEDITERRANEAN -> "مدیترانه‌ای"
            SelectableEatingPattern.INTERMITTENT_FASTING -> "روزه‌داری متناوب (IF)"
            SelectableEatingPattern.KETOGENIC -> "کتوژنیک"
            SelectableEatingPattern.ATKINS_STYLE -> "سبک اتکینز"
            SelectableEatingPattern.CARB_CYCLING -> "چرخه‌ کربوهیدرات"
        }
        AppLanguage.ARABIC -> when (pattern) {
            SelectableEatingPattern.NONE -> "مرن (بدون نمط)"
            SelectableEatingPattern.MEDITERRANEAN -> "حمية البحر المتوسط"
            SelectableEatingPattern.INTERMITTENT_FASTING -> "الصيام المتقطع"
            SelectableEatingPattern.KETOGENIC -> "كيتو"
            SelectableEatingPattern.ATKINS_STYLE -> "نمط أتكنز"
            SelectableEatingPattern.CARB_CYCLING -> "تدوير الكربوهيدرات"
        }
        AppLanguage.GERMAN -> when (pattern) {
            SelectableEatingPattern.NONE -> "Flexibel (Kein Muster)"
            SelectableEatingPattern.MEDITERRANEAN -> "Mediterran"
            SelectableEatingPattern.INTERMITTENT_FASTING -> "Intervallfasten (IF)"
            SelectableEatingPattern.KETOGENIC -> "Ketogen"
            SelectableEatingPattern.ATKINS_STYLE -> "Atkins-Stil"
            SelectableEatingPattern.CARB_CYCLING -> "Carb Cycling"
        }
        AppLanguage.ENGLISH -> when (pattern) {
            SelectableEatingPattern.NONE -> "Flexible (No Pattern)"
            SelectableEatingPattern.MEDITERRANEAN -> "Mediterranean"
            SelectableEatingPattern.INTERMITTENT_FASTING -> "Intermittent Fasting"
            SelectableEatingPattern.KETOGENIC -> "Ketogenic"
            SelectableEatingPattern.ATKINS_STYLE -> "Atkins-Style"
            SelectableEatingPattern.CARB_CYCLING -> "Carb Cycling"
        }
    }
}

val LocalExtendedStrings = staticCompositionLocalOf {
    extendedStringsFor(AppLanguage.ENGLISH)
}

fun extendedStringsFor(language: AppLanguage): ExtendedStrings = when (language) {
    AppLanguage.ENGLISH -> ExtendedStrings(
        navNutrition = "Nutrition",
        goalsAndPersonalization = "Goals & Personalization",
        editGoalsAndPlan = "Edit Goals & Plan",
        primaryGoalLabel = "Primary Fitness Goal",
        whyThisPlan = "Why This Plan?",
        reviewProposedChanges = "Review Proposed Plan Changes",
        confirmAndApplyPlan = "Apply & Update Plan",
        trainingExperienceLabel = "Training Experience",
        weeklyAvailabilityLabel = "Weekly Training Days",
        availableEquipmentLabel = "Available Equipment",
        bodyInputsForBmrTitle = "Body & Activity Inputs (for Calorie Estimates)",
        dietaryAndAllergiesLabel = "Dietary Preferences & Allergies",
        movementLimitationsLabel = "Movement Limitations / Injuries",
        weightHistoryPatternTitle = "Weight History Pattern (Context Only)",
        yoyoWarningNote = "Educational Note: Repeated rapid loss-and-regain ('Yo-Yo dieting') is tracked purely as historical context to support sustainable habits — it is never offered as a diet plan.",
        tabWeeklyPlan = "Weekly Plan",
        regeneratePlan = "Regenerate Plan",
        swapExercise = "Swap Exercise",
        markDayCompleted = "Complete Day",
        dayCompletedLabel = "Completed",
        startPlanDayWorkout = "Start Day Session",
        techniqueAndAlternatives = "Technique & Alternatives",
        tabBodyMetrics = "Body & 1RM",
        tabAssessments = "Assessments",
        staticTestsLabel = "Static Tests",
        dynamicTestsLabel = "Dynamic Tests",
        recordAssessment = "Record Test",
        baselineVsLatest = "Baseline vs Latest",
        stopConditionsLabel = "Stop / Skip Conditions",
        statusCompleted = "Completed",
        statusSkipped = "Skipped",
        statusIncomplete = "Incomplete",
        statusUnscored = "Unscored",
        skipReasonLabel = "Skip / Stop Reason",
        nutritionTabDaily = "Daily Log",
        nutritionTabFoodsRecipes = "Foods & Recipes",
        nutritionTabTargetsPatterns = "Targets & Rules",
        maintenanceEstimateTitle = "Maintenance Calorie Estimate",
        calorieTargetTitle = "Calorie Target & Delta",
        eatingPatternsTitle = "Selectable Eating Patterns",
        vitaminsLabel = "Vitamins",
        majorMineralsLabel = "Major Minerals",
        traceMineralsLabel = "Trace Minerals",
        unknownNutrientText = "Unknown",
        databaseBackedLabel = "Database",
        userEstimateLabel = "User Estimate",
        devFixtureLabel = "Dev Fixture",
        addCustomFood = "Custom Food",
        servingsLabel = "Servings",
        totalRecipeLabel = "Total Scaled Recipe",
        perServingLabel = "Per Single Serving",
        addToMealButton = "Add to Meal",
        domainRulesGovernanceTitle = "Domain Rules & Clinical Review Status",
        devFixturePreviewSwitch = "Dev Fixture Rule Preview (Testing Only)",
        yoyoNotSelectableHint = "Yo-Yo weight cycling is never selectable as an eating plan.",
        continueOfflineButton = "Use Offline (No Internet)",
        offlineModeSubtitle = "Save workouts, plans, assessments & nutrition on this device",
        localOfflineBadge = "LOCAL",
        connectGoogleHint = "Saved locally on this device — works without internet.",
        offlineAccountCardTitle = "Offline Device Account",
        offlineUsernameLabel = "Offline Username",
        offlinePasswordLabel = "Password (min 6 chars)",
        offlineSignInButton = "Sign In Offline",
        offlineCreateAccountButton = "Create Offline Account"
    )

    AppLanguage.PERSIAN -> ExtendedStrings(
        navNutrition = "تغذیه",
        goalsAndPersonalization = "اهداف و شخصی‌سازی",
        editGoalsAndPlan = "ویرایش اهداف و برنامه",
        primaryGoalLabel = "هدف اصلی ورزشی",
        whyThisPlan = "چرا این برنامه؟",
        reviewProposedChanges = "بازبینی تغییرات پیشنهادی برنامه",
        confirmAndApplyPlan = "اعمال و بروزرسانی برنامه",
        trainingExperienceLabel = "سابقه تمرین",
        weeklyAvailabilityLabel = "روزهای تمرین در هفته",
        availableEquipmentLabel = "تجهیزات در دسترس",
        bodyInputsForBmrTitle = "اطلاعات بدنی و فعالیت (برای محاسبه کالری)",
        dietaryAndAllergiesLabel = "ترجیحات غذایی و حساسیت‌ها",
        movementLimitationsLabel = "محدودیت‌های حرکتی / آسیب‌ها",
        weightHistoryPatternTitle = "سابقه نوسان وزن (فقط جهت آگاهی)",
        yoyoWarningNote = "نکته آموزشی: کاهش و بازگشت مکرر وزن (رژیم یویویی) فقط به عنوان سابقه برای حمایت از عادات پایدار ثبت می‌شود و هرگز به عنوان برنامه غذایی ارائه نمی‌شود.",
        tabWeeklyPlan = "برنامه هفتگی",
        regeneratePlan = "تولید مجدد برنامه",
        swapExercise = "جایگزینی حرکت",
        markDayCompleted = "تکمیل جلسه",
        dayCompletedLabel = "تکمیل شد",
        startPlanDayWorkout = "شروع تمرین روز",
        techniqueAndAlternatives = "تکنیک اجرا و جایگزین‌ها",
        tabBodyMetrics = "اندازه‌ها و 1RM",
        tabAssessments = "ارزیابی‌ها",
        staticTestsLabel = "تست‌های ایستا",
        dynamicTestsLabel = "تست‌های پویا",
        recordAssessment = "ثبت ارزیابی",
        baselineVsLatest = "مقایسه پایه و آخرین",
        stopConditionsLabel = "شرایط توقف یا رد کردن تست",
        statusCompleted = "تکمیل شده",
        statusSkipped = "رد شده",
        statusIncomplete = "ناتمام",
        statusUnscored = "بدون امتیاز",
        skipReasonLabel = "دلیل توقف / رد کردن",
        nutritionTabDaily = "ثبت روزانه",
        nutritionTabFoodsRecipes = "غذاها و دستورپخت",
        nutritionTabTargetsPatterns = "اهداف و قوانین",
        maintenanceEstimateTitle = "تخمین کالری تثبیت (نگهداری)",
        calorieTargetTitle = "هدف کالری و اختلاف",
        eatingPatternsTitle = "الگوهای غذایی قابل انتخاب",
        vitaminsLabel = "ویتامین‌ها",
        majorMineralsLabel = "مواد معدنی اصلی",
        traceMineralsLabel = "ریزمغذی‌های کمیاب",
        unknownNutrientText = "نامشخص",
        databaseBackedLabel = "پایگاه داده",
        userEstimateLabel = "تخمین کاربر",
        devFixtureLabel = "داده آزمایشی",
        addCustomFood = "غذای سفارشی",
        servingsLabel = "تعداد پرس",
        totalRecipeLabel = "مجموع دستورپخت",
        perServingLabel = "هر ۱ پرس",
        addToMealButton = "افزودن به وعده",
        domainRulesGovernanceTitle = "وضعیت بازبینی علمی و قوانین تخصصی",
        devFixturePreviewSwitch = "پیش‌نمایش قوانین آزمایشی (فقط تست)",
        yoyoNotSelectableHint = "الگوی یویویی هرگز به عنوان برنامه غذایی قابل انتخاب نیست.",
        continueOfflineButton = "استفاده آفلاین (بدون اینترنت)",
        offlineModeSubtitle = "ذخیره تمرین‌ها، برنامه، ارزیابی‌ها و تغذیه روی همین دستگاه",
        localOfflineBadge = "محلی",
        connectGoogleHint = "اطلاعات شما به‌صورت آفلاین روی همین دستگاه ذخیره می‌شود — بدون نیاز به اینترنت.",
        offlineAccountCardTitle = "حساب کاربری آفلاین دستگاه",
        offlineUsernameLabel = "نام کاربری آفلاین",
        offlinePasswordLabel = "رمز عبور (حداقل ۶ کاراکتر)",
        offlineSignInButton = "ورود آفلاین",
        offlineCreateAccountButton = "ساخت حساب آفلاین"
    )

    AppLanguage.ARABIC -> ExtendedStrings(
        navNutrition = "التغذية",
        goalsAndPersonalization = "الأهداف والتخصيص",
        editGoalsAndPlan = "تعديل الأهداف والخطة",
        primaryGoalLabel = "الهدف الرياضي الأساسي",
        whyThisPlan = "لماذا هذه الخطة؟",
        reviewProposedChanges = "مراجعة التغييرات المقترحة",
        confirmAndApplyPlan = "تطبيق وتحديث الخطة",
        trainingExperienceLabel = "الخبرة التدريبية",
        weeklyAvailabilityLabel = "أيام التمرين الأسبوعية",
        availableEquipmentLabel = "المعدات المتوفرة",
        bodyInputsForBmrTitle = "بيانات الجسم والنشاط (لحساب السعرات)",
        dietaryAndAllergiesLabel = "التفضيلات الغذائية والحساسية",
        movementLimitationsLabel = "قيود الحركة / الإصابات",
        weightHistoryPatternTitle = "نمط تاريخ الوزن (للسياق فقط)",
        yoyoWarningNote = "ملاحظة تعليمية: فقدان الوزن واستعادته المتكرر (حمية اليويو) يُسجّل كسياق تاريخي فقط لدعم العادات المستدامة ولا يُقدّم كخطة غذائية أبداً.",
        tabWeeklyPlan = "الخطة الأسبوعية",
        regeneratePlan = "إعادة إنشاء الخطة",
        swapExercise = "استبدال التمرين",
        markDayCompleted = "إكمال اليوم",
        dayCompletedLabel = "مكتمل",
        startPlanDayWorkout = "بدء تمرين اليوم",
        techniqueAndAlternatives = "التقنية والبدائل",
        tabBodyMetrics = "القياسات و 1RM",
        tabAssessments = "التقييمات",
        staticTestsLabel = "اختبارات ثابتة",
        dynamicTestsLabel = "اختبارات حركية",
        recordAssessment = "تسجيل التقييم",
        baselineVsLatest = "الأساس مقابل الأحدث",
        stopConditionsLabel = "شروط التوقف أو التخطي",
        statusCompleted = "مكتمل",
        statusSkipped = "متخطى",
        statusIncomplete = "غير مكتمل",
        statusUnscored = "بدون تقييم",
        skipReasonLabel = "سبب التخطي / التوقف",
        nutritionTabDaily = "السجل اليومي",
        nutritionTabFoodsRecipes = "الأطعمة والوصفات",
        nutritionTabTargetsPatterns = "الأهداف والقواعد",
        maintenanceEstimateTitle = "تقدير سعرات الثبات",
        calorieTargetTitle = "هدف السعرات والفرق",
        eatingPatternsTitle = "الأنماط الغذائية المتاحة",
        vitaminsLabel = "الفيتامينات",
        majorMineralsLabel = "المعادن الرئيسية",
        traceMineralsLabel = "المعادن النادرة",
        unknownNutrientText = "غير معروف",
        databaseBackedLabel = "قاعدة بيانات",
        userEstimateLabel = "تقدير المستخدم",
        devFixtureLabel = "بيانات اختبار",
        addCustomFood = "طعام مخصص",
        servingsLabel = "الحصص",
        totalRecipeLabel = "إجمالي الوصفة",
        perServingLabel = "لكل حصة",
        addToMealButton = "إضافة للوجبة",
        domainRulesGovernanceTitle = "حالة المراجعة السريرية والقواعد",
        devFixturePreviewSwitch = "معاينة القواعد الاختبارية (للاختبار فقط)",
        yoyoNotSelectableHint = "حمية اليويو غير متاحة للاختيار كخطة غذائية أبداً.",
        continueOfflineButton = "استخدام دون إنترنت (أوفلاين)",
        offlineModeSubtitle = "حفظ التمارين والخطط والتقييمات والتغذية على هذا الجهاز",
        localOfflineBadge = "محلي",
        connectGoogleHint = "محفوظ محلياً على هذا الجهاز — يعمل دون إنترنت.",
        offlineAccountCardTitle = "حساب محلي دون إنترنت",
        offlineUsernameLabel = "اسم المستخدم المحلي",
        offlinePasswordLabel = "كلمة المرور (6 أحرف على الأقل)",
        offlineSignInButton = "تسجيل الدخول دون إنترنت",
        offlineCreateAccountButton = "إنشاء حساب دون إنترنت"
    )

    AppLanguage.GERMAN -> ExtendedStrings(
        navNutrition = "Ernährung",
        goalsAndPersonalization = "Ziele & Personalisierung",
        editGoalsAndPlan = "Ziele & Plan bearbeiten",
        primaryGoalLabel = "Primäres Trainingsziel",
        whyThisPlan = "Warum dieser Plan?",
        reviewProposedChanges = "Geplante Änderungen prüfen",
        confirmAndApplyPlan = "Anwenden & Aktualisieren",
        trainingExperienceLabel = "Trainingserfahrung",
        weeklyAvailabilityLabel = "Trainingstage pro Woche",
        availableEquipmentLabel = "Verfügbare Ausrüstung",
        bodyInputsForBmrTitle = "Körper- & Aktivitätsdaten (Kalorien)",
        dietaryAndAllergiesLabel = "Ernährungspräferenzen & Allergien",
        movementLimitationsLabel = "Bewegungseinschränkungen",
        weightHistoryPatternTitle = "Gewichtsverlauf (Nur Kontext)",
        yoyoWarningNote = "Hinweis: Wiederholtes Ab- und Zunehmen (Jo-Jo-Effekt) wird nur als historischer Kontext erfasst — niemals als auswählbarer Ernährungsplan.",
        tabWeeklyPlan = "Wochenplan",
        regeneratePlan = "Plan neu erstellen",
        swapExercise = "Übung tauschen",
        markDayCompleted = "Tag abschließen",
        dayCompletedLabel = "Abgeschlossen",
        startPlanDayWorkout = "Tages-Training starten",
        techniqueAndAlternatives = "Technik & Alternativen",
        tabBodyMetrics = "Körper & 1RM",
        tabAssessments = "Assessments",
        staticTestsLabel = "Statische Tests",
        dynamicTestsLabel = "Dynamische Tests",
        recordAssessment = "Test erfassen",
        baselineVsLatest = "Basis vs. Aktuell",
        stopConditionsLabel = "Abbruch-/Überspring-Bedingungen",
        statusCompleted = "Abgeschlossen",
        statusSkipped = "Übersprungen",
        statusIncomplete = "Unvollständig",
        statusUnscored = "Unbewertet",
        skipReasonLabel = "Grund für Überspringen/Stopp",
        nutritionTabDaily = "Tagesprotokoll",
        nutritionTabFoodsRecipes = "Lebensmittel & Rezepte",
        nutritionTabTargetsPatterns = "Ziele & Regeln",
        maintenanceEstimateTitle = "Erhaltungskalorien-Schätzung",
        calorieTargetTitle = "Kalorienziel & Differenz",
        eatingPatternsTitle = "Wählbare Ernährungsmuster",
        vitaminsLabel = "Vitamine",
        majorMineralsLabel = "Mengenelemente",
        traceMineralsLabel = "Spurenelemente",
        unknownNutrientText = "Unbekannt",
        databaseBackedLabel = "Datenbank",
        userEstimateLabel = "Nutzerschätzung",
        devFixtureLabel = "Test-Fixture",
        addCustomFood = "Eigenes Lebensmittel",
        servingsLabel = "Portionen",
        totalRecipeLabel = "Gesamtrezept",
        perServingLabel = "Pro Portion",
        addToMealButton = "Zur Mahlzeit hinzufügen",
        domainRulesGovernanceTitle = "Regelwerk & Klinischer Prüfstatus",
        devFixturePreviewSwitch = "Test-Fixture-Regeln aktivieren (Nur Test)",
        yoyoNotSelectableHint = "Jo-Jo-Diäten sind niemals als Ernährungsplan wählbar.",
        continueOfflineButton = "Offline nutzen (Ohne Internet)",
        offlineModeSubtitle = "Workouts, Pläne, Tests & Ernährung lokal auf dem Gerät speichern",
        localOfflineBadge = "LOKAL",
        connectGoogleHint = "Lokal auf diesem Gerät gespeichert — funktioniert ohne Internet.",
        offlineAccountCardTitle = "Lokales Offline-Konto",
        offlineUsernameLabel = "Offline-Benutzername",
        offlinePasswordLabel = "Passwort (min. 6 Zeichen)",
        offlineSignInButton = "Offline anmelden",
        offlineCreateAccountButton = "Offline-Konto erstellen"
    )
}
