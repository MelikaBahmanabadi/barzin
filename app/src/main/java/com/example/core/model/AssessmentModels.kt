package com.example.core.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AssessmentCategory {
    STATIC,
    DYNAMIC;

    companion object {
        fun fromRaw(raw: String?): AssessmentCategory =
            entries.firstOrNull { it.name == raw } ?: STATIC
    }
}

enum class AssessmentStatus {
    COMPLETED,
    SKIPPED,
    INCOMPLETE,
    UNSCORED;

    companion object {
        fun fromRaw(raw: String?): AssessmentStatus =
            entries.firstOrNull { it.name == raw } ?: COMPLETED
    }
}

data class AssessmentProtocol(
    val id: String,
    val category: AssessmentCategory,
    val titleEn: String,
    val titleFa: String,
    val titleAr: String,
    val titleDe: String,
    val instructionsEn: String,
    val instructionsFa: String,
    val equipment: String,
    val primaryMetricLabel: String,
    val primaryUnit: String,
    val secondaryMetricLabel: String? = null,
    val secondaryUnit: String? = null,
    val scoringCriteriaSummary: String,
    val stopAndSkipConditions: List<String>,
    val higherIsBetter: Boolean = true,
    val scoringRuleId: String,
    val adaptationRuleId: String? = null
) {
    fun localizedTitle(langCode: String): String = when (langCode) {
        "fa" -> titleFa
        "ar" -> titleAr
        "de" -> titleDe
        else -> titleEn
    }
}

@Keep
@IgnoreExtraProperties
data class AssessmentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val coachId: String? = null,
    val recordedBy: String = "",
    val protocolId: String = "",
    val category: String = AssessmentCategory.STATIC.name,
    val status: String = AssessmentStatus.COMPLETED.name,
    val primaryValue: Double? = null,
    val unit: String = "",
    val secondaryValue: Double? = null,
    val secondaryUnit: String? = null,
    val skipOrStopReason: String = "",
    val computedScoreLabel: String? = null,
    val appliedRuleId: String? = null,
    val notes: String = "",
    val schemaVersion: Long = 2L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedCategory: AssessmentCategory get() = AssessmentCategory.fromRaw(category)
    val parsedStatus: AssessmentStatus get() = AssessmentStatus.fromRaw(status)
}

object OpenGymAssessmentCatalog {
    val protocols: List<AssessmentProtocol> = listOf(
        // STATIC TESTS
        AssessmentProtocol(
            id = "wall_posture_screen",
            category = AssessmentCategory.STATIC,
            titleEn = "Wall Posture & Thoracic Alignment",
            titleFa = "ارزیابی وضعیت ایستاده کنار دیوار",
            titleAr = "فحص استقامة القوام على الحائط",
            titleDe = "Wand-Haltungs- & BWS-Check",
            instructionsEn = "Stand with heels 5 cm from a wall, glutes and upper back touching. Measure occiput-to-wall distance without straining the neck.",
            instructionsFa = "پاشنه‌ها را ۵ سانتی‌متر از دیوار فاصله دهید، باسن و بالای کمر را به دیوار تکیه دهید و فاصله پشت سر تا دیوار را بدون فشار گردن اندازه بگیرید.",
            equipment = "Flat wall, metric ruler or tape",
            primaryMetricLabel = "Occiput-to-Wall Distance",
            primaryUnit = "cm",
            scoringCriteriaSummary = "Configurable thoracic alignment thresholds (requires reviewed rule to auto-score).",
            stopAndSkipConditions = listOf(
                "Skip if acute cervical or lumbar pain is present",
                "Stop if dizziness occurs while standing upright"
            ),
            higherIsBetter = false,
            scoringRuleId = "rule_assess_wall_posture_score",
            adaptationRuleId = "rule_adapt_overhead_mobility"
        ),
        AssessmentProtocol(
            id = "ankle_dorsiflexion_wall",
            category = AssessmentCategory.STATIC,
            titleEn = "Knee-to-Wall Ankle Dorsiflexion",
            titleFa = "تست انعطاف مچ پا کنار دیوار",
            titleAr = "اختبار مرونة الكاحل أمام الحائط",
            titleDe = "Knie-zur-Wand Sprunggelenk-Test",
            instructionsEn = "Kneel facing a wall barefoot. Touch the front knee to the wall while keeping the entire heel flat on the floor; record the maximum toe-to-wall distance.",
            instructionsFa = "رو به دیوار زانو بزنید. با کف پای صاف روی زمین، زانوی جلو را به دیوار برسانید و بیشترین فاصله نوک پا تا دیوار را ثبت کنید.",
            equipment = "Wall, tape measure",
            primaryMetricLabel = "Max Toe-to-Wall Distance",
            primaryUnit = "cm",
            secondaryMetricLabel = "Left/Right Difference",
            secondaryUnit = "cm",
            scoringCriteriaSummary = "Configurable dorsiflexion clearance threshold (pending domain review).",
            stopAndSkipConditions = listOf(
                "Skip if recent ankle sprain (< 6 weeks)",
                "Stop immediately on sharp anterior ankle pinching"
            ),
            higherIsBetter = true,
            scoringRuleId = "rule_assess_ankle_dorsiflexion_score",
            adaptationRuleId = "rule_adapt_squat_ankle"
        ),
        AssessmentProtocol(
            id = "resting_hr_check",
            category = AssessmentCategory.STATIC,
            titleEn = "Resting Heart Rate Baseline",
            titleFa = "سنجش ضربان قلب استراحت",
            titleAr = "قياس نبض الراحة الأساسي",
            titleDe = "Ruhepuls-Basiswert",
            instructionsEn = "Sit quietly for 5 minutes after waking or before training. Count pulse beats for 60 seconds.",
            instructionsFa = "پس از ۵ دقیقه استراحت نشسته و آرام، تعداد ضربان قلب را در ۶۰ ثانیه اندازه‌گیری کنید.",
            equipment = "Timer or wearable HR sensor",
            primaryMetricLabel = "Resting Heart Rate",
            primaryUnit = "bpm",
            scoringCriteriaSummary = "Tracked longitudinally; clinical interpretation requires reviewed cardiopulmonary thresholds.",
            stopAndSkipConditions = listOf(
                "Skip within 2 hours of caffeine or high-intensity exercise",
                "Mark incomplete if interrupted during 5-minute rest"
            ),
            higherIsBetter = false,
            scoringRuleId = "rule_assess_resting_hr_score",
            adaptationRuleId = null
        ),
        AssessmentProtocol(
            id = "waist_height_static",
            category = AssessmentCategory.STATIC,
            titleEn = "Waist Circumference at Navel",
            titleFa = "اندازه‌گیری دور کمر استاندارد",
            titleAr = "قياس محيط الخصر القياسي",
            titleDe = "Taillenumfang-Messung",
            instructionsEn = "Stand relaxed, exhale normally, and measure horizontal waist circumference at iliac crest / navel level.",
            instructionsFa = "در حالت ایستاده و پس از بازدم عادی، دور کمر را در سطح ناف بدون فشردن متر اندازه بگیرید.",
            equipment = "Flexible anthropometric tape",
            primaryMetricLabel = "Waist Circumference",
            primaryUnit = "cm",
            scoringCriteriaSummary = "Used for longitudinal body-composition trend comparison.",
            stopAndSkipConditions = listOf("Skip if abdominal bloating or post-surgical restriction makes measurement uncomfortable"),
            higherIsBetter = false,
            scoringRuleId = "rule_assess_waist_score",
            adaptationRuleId = null
        ),

        // DYNAMIC TESTS
        AssessmentProtocol(
            id = "overhead_squat_screen",
            category = AssessmentCategory.DYNAMIC,
            titleEn = "Overhead Squat Movement Screen",
            titleFa = "آزمون حرکتی اسکات بالای سر",
            titleAr = "فحص حركة القرفصاء العلوي",
            titleDe = "Überkopf-Kniebeuge-Bewegungstest",
            instructionsEn = "Hold a light dowel overhead with arms locked. Perform 5 controlled bodyweight squats to comfortable depth while observing heel lift, knee valgus, or torso lean.",
            instructionsFa = "یک چوب سبک را بالای سر نگه دارید و ۵ اسکات کنترل‌شده با وزن بدن اجرا کنید. بلند شدن پاشنه، انحراف زانو یا خم شدن بیش از حد تنه را بررسی کنید.",
            equipment = "Light PVC dowel or bodyweight",
            primaryMetricLabel = "Clean Reps Achieved",
            primaryUnit = "reps",
            secondaryMetricLabel = "Self-Rated Control (1-5)",
            secondaryUnit = "pts",
            scoringCriteriaSummary = "Requires reviewed movement-quality scoring rule before modifying exercise selection.",
            stopAndSkipConditions = listOf(
                "Stop if sharp knee, hip, or lower-back pain occurs",
                "Skip if acute shoulder pain prevents overhead hold"
            ),
            higherIsBetter = true,
            scoringRuleId = "rule_assess_overhead_squat_score",
            adaptationRuleId = "rule_adapt_overhead_mobility"
        ),
        AssessmentProtocol(
            id = "pushup_endurance_test",
            category = AssessmentCategory.DYNAMIC,
            titleEn = "Controlled Push-Up Capacity",
            titleFa = "آزمون استقامت شنا سوئدی کنترل‌شده",
            titleAr = "اختبار تحمل تمرين الضغط",
            titleDe = "Kontrollierter Liegestütz-Test",
            instructionsEn = "Perform full-range push-ups at a 2-1-1 tempo without hip sag. Stop when form breaks on two consecutive reps.",
            instructionsFa = "شنا سوئدی را با دامنه کامل و ریتم کنترل‌شده بدون افتادگی کمر اجرا کنید. در صورت به‌هم‌خوردن فرم در ۲ تکرار پیاپی تست را متوقف کنید.",
            equipment = "Exercise mat",
            primaryMetricLabel = "Strict Repetitions",
            primaryUnit = "reps",
            scoringCriteriaSummary = "Tracks upper-body push endurance over time; threshold bands configurable via reviewed rule.",
            stopAndSkipConditions = listOf(
                "Skip if wrist or anterior shoulder injury is active",
                "Stop if lower back arches or elbows flare painfully"
            ),
            higherIsBetter = true,
            scoringRuleId = "rule_assess_pushup_score",
            adaptationRuleId = "rule_adapt_push_regression"
        ),
        AssessmentProtocol(
            id = "plank_hold_test",
            category = AssessmentCategory.DYNAMIC,
            titleEn = "Forearm Plank Trunk Endurance",
            titleFa = "آزمون استقامت پلانک ساعد",
            titleAr = "اختبار ثبات وتحمل البلانك",
            titleDe = "Unterarmstütz-Ausdauertest",
            instructionsEn = "Hold a neutral-spine forearm plank with glutes braced. Record seconds until hip drop or lumbar compensation.",
            instructionsFa = "در وضعیت پلانک ساعد با ستون فقرات خنثی و انقباض باسن بمانید. زمان را تا لحظه افتادگی لگن یا قوس کمر ثبت کنید.",
            equipment = "Mat, stopwatch",
            primaryMetricLabel = "Hold Duration",
            primaryUnit = "sec",
            scoringCriteriaSummary = "Measures anterior core endurance baseline and repeat progress.",
            stopAndSkipConditions = listOf(
                "Stop immediately if lumbar pain develops",
                "Skip if uncontrolled hypertension or dizziness is present"
            ),
            higherIsBetter = true,
            scoringRuleId = "rule_assess_plank_score",
            adaptationRuleId = null
        ),
        AssessmentProtocol(
            id = "single_leg_balance_dynamic",
            category = AssessmentCategory.DYNAMIC,
            titleEn = "Single-Leg Stability Hold",
            titleFa = "آزمون تعادل و ثبات تک‌پا",
            titleAr = "اختبار التوازن على ساق واحدة",
            titleDe = "Einbein-Stabilitätstest",
            instructionsEn = "Stand barefoot on one leg with hands on hips, eyes open. Record seconds up to 60s before foot touch-down.",
            instructionsFa = "پابرهنه روی یک پا بایستید، دست‌ها روی کمر و چشم‌ها باز باشد. مدت حفظ تعادل (حداکثر ۶۰ ثانیه) را ثبت کنید.",
            equipment = "Stopwatch, flat non-slip floor",
            primaryMetricLabel = "Balance Duration",
            primaryUnit = "sec",
            scoringCriteriaSummary = "Evaluates unilateral ankle/hip stability over repeat checks.",
            stopAndSkipConditions = listOf(
                "Skip if vestibular dizziness is present",
                "Keep a stable wall nearby for safety"
            ),
            higherIsBetter = true,
            scoringRuleId = "rule_assess_balance_score",
            adaptationRuleId = null
        )
    )
}
