(function () {
  'use strict';

  const STORAGE_KEY = 'barzin_pwa_state_v1';

  const STRINGS = {
    en: {
      appName: 'BARZIN',
      offlineBadge: 'Offline Ready',
      onlineBadge: 'Device Saved',
      installPwa: 'Install App',
      navHome: 'Home',
      navWorkouts: 'Workouts',
      navNutrition: 'Nutrition',
      navAssessments: 'Assess',
      navProgress: 'Progress',
      setupTitle: 'Welcome to Barzin (Offline Mode)',
      setupSubtitle: 'All workouts, assessments, plans, and meals stay saved locally on your device without internet.',
      displayName: 'Your Name',
      role: 'Role',
      student: 'Student / Athlete',
      coach: 'Coach',
      primaryGoal: 'Primary Goal',
      age: 'Age',
      sex: 'Biological Sex (for BMR)',
      male: 'Male',
      female: 'Female',
      heightCm: 'Height (cm)',
      weightKg: 'Weight (kg)',
      activityLevel: 'Activity Level',
      experience: 'Experience',
      weeklyDays: 'Training Days / Week',
      equipment: 'Available Equipment',
      saveStart: 'Save & Enter Barzin',
      updatePlan: 'Update Profile & Regenerate Plan',
      weeklyPlan: 'Personalized Weekly Plan',
      markDone: 'Mark Complete',
      completed: 'Completed',
      swapExercise: 'Swap (Equipment Fit)',
      logWorkout: 'Quick Log Workout',
      nutritionTargets: 'Energy & Macro Targets',
      maintenanceEst: 'Est. Maintenance (Mifflin-St Jeor)',
      calorieTarget: 'Daily Calorie Target',
      eatingPattern: 'Eating Pattern',
      carbCyclingDay: 'Carb Cycling Day Type',
      trainingDay: 'Training Day',
      restDay: 'Rest Day',
      foodsTitle: 'Iranian & International Foods / Recipes',
      addMeal: 'Log Serving',
      todayMeals: 'Today’s Meals',
      assessTitle: 'Static & Dynamic Assessments',
      recordAssessment: 'Record Assessment',
      progressTitle: 'Body Metrics & Backup',
      logMetric: 'Log Body Metric',
      exportJson: 'Export Backup JSON',
      importJson: 'Import Backup JSON',
      unknown: 'Unknown',
      yoyoNote: 'Note: Weight cycling (yo-yo dieting) is tracked only in history/education and is not a selectable eating plan.',
      rulesBanner: 'Clinical rule review: Unreviewed automatic clinical limits are disabled; targets adjust transparently from your saved inputs.'
    },
    fa: {
      appName: 'برزین',
      offlineBadge: 'آماده آفلاین',
      onlineBadge: 'ذخیره روی دستگاه',
      installPwa: 'نصب وب‌اپ',
      navHome: 'خانه',
      navWorkouts: 'تمرین',
      navNutrition: 'تغذیه',
      navAssessments: 'ارزیابی',
      navProgress: 'پیشرفت',
      setupTitle: 'خوش آمدید به برزین (نسخه آفلاین)',
      setupSubtitle: 'تمام تمرین‌ها، ارزیابی‌ها، برنامه‌ها و وعده‌ها بدون نیاز به اینترنت روی دستگاه شما ذخیره می‌شوند.',
      displayName: 'نام شما',
      role: 'نقش',
      student: 'ورزشکار / شاگرد',
      coach: 'مربی',
      primaryGoal: 'هدف اصلی',
      age: 'سن',
      sex: 'جنسیت (برای محاسبه BMR)',
      male: 'مرد',
      female: 'زن',
      heightCm: 'قد (سانتی‌متر)',
      weightKg: 'وزن (کیلوگرم)',
      activityLevel: 'سطح فعالیت',
      experience: 'سابقه تمرین',
      weeklyDays: 'روزهای تمرین در هفته',
      equipment: 'تجهیزات در دسترس',
      saveStart: 'ذخیره و ورود به برزین',
      updatePlan: 'به‌روزرسانی پروفایل و بازساخت برنامه',
      weeklyPlan: 'برنامه هفتگی شخصی‌سازی‌شده',
      markDone: 'ثبت انجام',
      completed: 'انجام شد',
      swapExercise: 'جایگزینی (مطابق تجهیزات)',
      logWorkout: 'ثبت سریع تمرین',
      nutritionTargets: 'اهداف انرژی و درشت‌مغذی‌ها',
      maintenanceEst: 'کالری نگهداری (Mifflin-St Jeor)',
      calorieTarget: 'هدف کالری روزانه',
      eatingPattern: 'الگوی غذایی',
      carbCyclingDay: 'نوع روز چرخه کربوهیدرات',
      trainingDay: 'روز تمرین',
      restDay: 'روز استراحت',
      foodsTitle: 'غذاها و دستورپخت‌های ایرانی و بین‌المللی',
      addMeal: 'ثبت وعده',
      todayMeals: 'وعده‌های امروز',
      assessTitle: 'ارزیابی‌های ایستا و پویا',
      recordAssessment: 'ثبت ارزیابی',
      progressTitle: 'شاخص‌های بدنی و پشتیبان‌گیری',
      logMetric: 'ثبت وزن و شاخص',
      exportJson: 'خروجی JSON',
      importJson: 'ورودی JSON',
      unknown: 'نامشخص',
      yoyoNote: 'نکته: نوسان وزن (رژیم یویو) فقط به‌عنوان سابقه آموزشی ثبت می‌شود و در گزینه‌های برنامه غذایی قرار ندارد.',
      rulesBanner: 'حاکمیت قواعد بالینی: قواعد تاییدنشده غیرفعال هستند؛ اهداف به‌صورت شفاف از داده‌های شما محاسبه می‌شوند.'
    },
    ar: {
      appName: 'برزين',
      offlineBadge: 'جاهز دون إنترنت',
      onlineBadge: 'محفوظ محلياً',
      installPwa: 'تثبيت التطبيق',
      navHome: 'الرئيسية',
      navWorkouts: 'التمرين',
      navNutrition: 'التغذية',
      navAssessments: 'التقييم',
      navProgress: 'التقدم',
      setupTitle: 'مرحباً بك في برزين (وضع عدم الاتصال)',
      setupSubtitle: 'تُحفظ جميع التمارين والتقييمات والوجبات محلياً على جهازك دون إنترنت.',
      displayName: 'الاسم',
      role: 'الدور',
      student: 'رياضي / متدرب',
      coach: 'مدرب',
      primaryGoal: 'الهدف الأساسي',
      age: 'العمر',
      sex: 'الجنس',
      male: 'ذكر',
      female: 'أنثى',
      heightCm: 'الطول (سم)',
      weightKg: 'الوزن (كجم)',
      activityLevel: 'مستوى النشاط',
      experience: 'الخبرة',
      weeklyDays: 'أيام التمرين بالأسبوع',
      equipment: 'المعدات المتاحة',
      saveStart: 'حفظ والدخول إلى برزين',
      updatePlan: 'تحديث الملف وإعادة بناء الخطة',
      weeklyPlan: 'الخطة الأسبوعية المخصصة',
      markDone: 'تحديد كمكتمل',
      completed: 'مكتمل',
      swapExercise: 'استبدال (حسب المعدات)',
      logWorkout: 'تسجيل تمرين سريع',
      nutritionTargets: 'أهداف السعرات والمغذيات',
      maintenanceEst: 'سعرات الثبات التقديرية',
      calorieTarget: 'الهدف اليومي للسعرات',
      eatingPattern: 'النمط الغذائي',
      carbCyclingDay: 'نوع يوم تدوير الكربوهیدرات',
      trainingDay: 'يوم تدريب',
      restDay: 'يوم راحة',
      foodsTitle: 'أطعمة ووصفات إيرانية وعالمية',
      addMeal: 'تسجيل حصة',
      todayMeals: 'وجبات اليوم',
      assessTitle: 'التقييمات الثابتة والديناميكية',
      recordAssessment: 'تسجيل تقييم',
      progressTitle: 'مقاييس الجسم والنسخ الاحتياطي',
      logMetric: 'تسجيل قياس',
      exportJson: 'تصدير JSON',
      importJson: 'استيراد JSON',
      unknown: 'غير معروف',
      yoyoNote: 'ملاحظة: تقلب الوزن (حمية اليويو) للتوعية فقط وليس ضمن أنماط التغذية القابلة للاختيار.',
      rulesBanner: 'مراجعة القواعد: القواعد غير المعتمدة معطلة، وتُحسب الأهداف بشفافية من بياناتك.'
    },
    de: {
      appName: 'BARZIN',
      offlineBadge: 'Offline-fähig',
      onlineBadge: 'Lokal gespeichert',
      installPwa: 'App installieren',
      navHome: 'Start',
      navWorkouts: 'Training',
      navNutrition: 'Ernährung',
      navAssessments: 'Tests',
      navProgress: 'Fortschritt',
      setupTitle: 'Willkommen bei Barzin (Offline-Modus)',
      setupSubtitle: 'Alle Trainingspläne, Tests und Mahlzeiten bleiben ohne Internet lokal auf deinem Gerät.',
      displayName: 'Dein Name',
      role: 'Rolle',
      student: 'Athlet / Schüler',
      coach: 'Trainer',
      primaryGoal: 'Hauptziel',
      age: 'Alter',
      sex: 'Geschlecht (für BMR)',
      male: 'Männlich',
      female: 'Weiblich',
      heightCm: 'Größe (cm)',
      weightKg: 'Gewicht (kg)',
      activityLevel: 'Aktivitätslevel',
      experience: 'Erfahrung',
      weeklyDays: 'Trainingstage / Woche',
      equipment: 'Verfügbare Geräte',
      saveStart: 'Speichern & Barzin öffnen',
      updatePlan: 'Profil aktualisieren & Plan neu bauen',
      weeklyPlan: 'Personalisierter Wochenplan',
      markDone: 'Abschließen',
      completed: 'Erledigt',
      swapExercise: 'Tauschen (Geräte-Check)',
      logWorkout: 'Training schnell loggen',
      nutritionTargets: 'Energie- & Makroziele',
      maintenanceEst: 'Geschätzter Erhaltungsbedarf',
      calorieTarget: 'Tageskalorienziel',
      eatingPattern: 'Ernährungsform',
      carbCyclingDay: 'Carb-Cycling-Tagestyp',
      trainingDay: 'Trainingstag',
      restDay: 'Ruhetag',
      foodsTitle: 'Iranische & internationale Gerichte',
      addMeal: 'Portion loggen',
      todayMeals: 'Heutige Mahlzeiten',
      assessTitle: 'Statische & dynamische Tests',
      recordAssessment: 'Test erfassen',
      progressTitle: 'Körperdaten & Backup',
      logMetric: 'Messwert speichern',
      exportJson: 'JSON exportieren',
      importJson: 'JSON importieren',
      unknown: 'Unbekannt',
      yoyoNote: 'Hinweis: Jo-Jo-Diäten werden nur als Verlauf/Info geführt und sind kein auswählbarer Ernährungsplan.',
      rulesBanner: 'Regelprüfung: Ungeprüfte klinische Regeln bleiben deaktiviert; Ziele basieren transparent auf deinen Eingaben.'
    }
  };

  const GOALS = [
    ['FAT_LOSS', 'Fat Loss / چربی‌سوزی'],
    ['MUSCLE_GAIN', 'Muscle Gain / عضله‌سازی'],
    ['WEIGHT_GAIN', 'Weight Gain / افزایش وزن'],
    ['MAINTENANCE', 'Maintenance / تثبیت'],
    ['STRENGTH', 'Strength / قدرت'],
    ['MOBILITY', 'Mobility / تحرک‌پذیری'],
    ['GENERAL_FITNESS', 'General Fitness / آمادگی عمومی']
  ];

  const EQUIPMENT_OPTIONS = [
    ['BODYWEIGHT', 'Bodyweight / وزن بدن'],
    ['DUMBBELLS', 'Dumbbells / دمبل'],
    ['BARBELL', 'Barbell / هالتر'],
    ['MACHINES', 'Machines / دستگاه'],
    ['BANDS', 'Resistance Bands / کش']
  ];

  const EATING_PATTERNS = [
    ['NONE', 'No Named Pattern (Flexible)'],
    ['MEDITERRANEAN', 'Mediterranean Style'],
    ['INTERMITTENT_FASTING', 'Intermittent Fasting (16:8)'],
    ['KETOGENIC', 'Ketogenic Style'],
    ['ATKINS_STYLE', 'Atkins Style'],
    ['CARB_CYCLING', 'Carb Cycling (Training / Rest)']
  ];

  const EXERCISE_BANK = [
    { id: 'pushup', name: 'Push-Up', equip: 'BODYWEIGHT', pattern: 'Push', alt: 'dumbbell_press', sets: '3', reps: '10-15' },
    { id: 'dumbbell_press', name: 'Dumbbell Floor/Bench Press', equip: 'DUMBBELLS', pattern: 'Push', alt: 'pushup', sets: '4', reps: '8-12' },
    { id: 'barbell_bench', name: 'Barbell Bench Press', equip: 'BARBELL', pattern: 'Push', alt: 'dumbbell_press', sets: '4', reps: '6-8' },
    { id: 'goblet_squat', name: 'Goblet Squat', equip: 'DUMBBELLS', pattern: 'Squat', alt: 'bw_squat', sets: '4', reps: '10-12' },
    { id: 'bw_squat', name: 'Bodyweight Tempo Squat', equip: 'BODYWEIGHT', pattern: 'Squat', alt: 'goblet_squat', sets: '3', reps: '15' },
    { id: 'back_squat', name: 'High-Bar Back Squat', equip: 'BARBELL', pattern: 'Squat', alt: 'goblet_squat', sets: '4', reps: '6-8' },
    { id: 'db_row', name: 'Single-Arm Dumbbell Row', equip: 'DUMBBELLS', pattern: 'Pull', alt: 'band_row', sets: '4', reps: '10-12' },
    { id: 'band_row', name: 'Seated Band Row', equip: 'BANDS', pattern: 'Pull', alt: 'inv_row', sets: '3', reps: '12-15' },
    { id: 'inv_row', name: 'Table / Bar Inverted Row', equip: 'BODYWEIGHT', pattern: 'Pull', alt: 'db_row', sets: '3', reps: '8-12' },
    { id: 'hip_hinge', name: 'Romanian Deadlift / Hip Hinge', equip: 'BARBELL', pattern: 'Hinge', alt: 'bw_bridge', sets: '3', reps: '8-10' },
    { id: 'bw_bridge', name: 'Single-Leg Glute Bridge', equip: 'BODYWEIGHT', pattern: 'Hinge', alt: 'hip_hinge', sets: '3', reps: '12/side' },
    { id: 'thoracic_open', name: 'Thoracic Open Book & Cat-Cow', equip: 'BODYWEIGHT', pattern: 'Mobility', alt: 'bw_bridge', sets: '2', reps: '8/side' }
  ];

  const FOOD_CATALOG = [
    {
      id: 'ghormeh_sabzi',
      nameEn: 'Ghormeh Sabzi + Steamed Rice (Serving)',
      nameFa: 'قورمه‌سبزی با برنج (یک پرس)',
      origin: 'Iranian',
      grams: 350,
      measure: '1 plate (~350g)',
      kcal: 540,
      p: 28,
      c: 58,
      f: 21,
      ironMg: 3.4,
      vitCmg: 18,
      zincMg: null,
      source: 'Verified Recipe Estimate'
    },
    {
      id: 'kabab_koobideh',
      nameEn: 'Chelo Kabab Koobideh (2 Skewers + Rice)',
      nameFa: 'چلوکباب کوبیده (دو سیخ + برنج)',
      origin: 'Iranian',
      grams: 420,
      measure: '1 full plate (~420g)',
      kcal: 790,
      p: 42,
      c: 74,
      f: 36,
      ironMg: 4.1,
      vitCmg: 8,
      zincMg: 5.2,
      source: 'Database Reference'
    },
    {
      id: 'mirza_ghasemi',
      nameEn: 'Mirza Ghasemi (Smoked Eggplant & Egg)',
      nameFa: 'میرزاقاسمی (بادمجان کبابی و تخم‌مرغ)',
      origin: 'Iranian',
      grams: 220,
      measure: '1 bowl (~220g)',
      kcal: 245,
      p: 11,
      c: 14,
      f: 16,
      ironMg: 1.6,
      vitCmg: 22,
      zincMg: null,
      source: 'Database Reference'
    },
    {
      id: 'chicken_rice',
      nameEn: 'Grilled Chicken Breast & Basmati Rice',
      nameFa: 'سینه مرغ گریل با برنج باسماتی',
      origin: 'International',
      grams: 320,
      measure: '1 bowl (~320g)',
      kcal: 465,
      p: 44,
      c: 52,
      f: 8,
      ironMg: 1.5,
      vitCmg: null,
      zincMg: 1.8,
      source: 'Database Reference'
    },
    {
      id: 'oats_yogurt',
      nameEn: 'Rolled Oats, Greek Yogurt & Walnuts',
      nameFa: 'جودوسر با ماست یونانی و گردو',
      origin: 'International',
      grams: 240,
      measure: '1 bowl (~240g)',
      kcal: 380,
      p: 20,
      c: 42,
      f: 14,
      ironMg: 2.1,
      vitCmg: 0,
      zincMg: 2.0,
      source: 'Database Reference'
    }
  ];

  const ASSESSMENT_TESTS = [
    { id: 'wall_sit', category: 'Static', name: 'Wall Sit Endurance', unit: 'sec', desc: 'Back flat against wall, knees at 90 degrees.' },
    { id: 'plank_hold', category: 'Static', name: 'Forearm Plank Hold', unit: 'sec', desc: 'Neutral spine, stop immediately if lower back sags.' },
    { id: 'single_leg_balance', category: 'Static', name: 'Single-Leg Balance', unit: 'sec', desc: 'Eyes open, hands on hips; compare left vs right.' },
    { id: 'overhead_squat', category: 'Dynamic', name: 'Bodyweight Overhead Squat', unit: 'reps', desc: 'Assess ankle, hip, and thoracic symmetry.' },
    { id: 'pushup_test', category: 'Dynamic', name: 'Controlled Push-Up Capacity', unit: 'reps', desc: 'Full chest-to-floor cadence until technical breakdown.' }
  ];

  function esc(val) {
    return String(val == null ? '' : val)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function todayKey() {
    const d = new Date();
    return d.toISOString().slice(0, 10);
  }

  function defaultState() {
    return {
      lang: 'en',
      tab: 'home',
      onboarded: false,
      profile: {
        name: 'Barzin Athlete',
        role: 'STUDENT',
        goal: 'MUSCLE_GAIN',
        age: 27,
        sex: 'MALE',
        heightCm: 175,
        weightKg: 74,
        activity: 1.55,
        experience: 'INTERMEDIATE',
        weeklyDays: 4,
        equipment: ['BODYWEIGHT', 'DUMBBELLS']
      },
      nutrition: {
        calorieDelta: 250,
        pattern: 'NONE',
        trainingDay: true
      },
      weeklyPlan: [],
      workoutLogs: [],
      mealLogs: [],
      assessments: [],
      metrics: []
    };
  }

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return defaultState();
      const parsed = JSON.parse(raw);
      return Object.assign(defaultState(), parsed);
    } catch (_) {
      return defaultState();
    }
  }

  let state = loadState();
  let deferredInstallPrompt = null;

  function saveState() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch (_) {}
  }

  function showToast(msg) {
    const el = document.getElementById('toast');
    if (!el) return;
    el.textContent = msg;
    el.classList.remove('hidden');
    clearTimeout(showToast._timer);
    showToast._timer = setTimeout(() => el.classList.add('hidden'), 2600);
  }

  function pickExercisesForEquip(equipList) {
    const allowed = new Set(equipList && equipList.length ? equipList : ['BODYWEIGHT']);
    allowed.add('BODYWEIGHT');
    const patterns = ['Push', 'Squat', 'Pull', 'Hinge'];
    return patterns.map((pat) => {
      const candidates = EXERCISE_BANK.filter((ex) => ex.pattern === pat);
      const match = candidates.find((ex) => allowed.has(ex.equip)) || candidates[0];
      return {
        id: match.id,
        name: match.name,
        equip: match.equip,
        sets: match.sets,
        reps: match.reps,
        reason: allowed.has(match.equip) ? 'Matches equipment' : 'Bodyweight fallback'
      };
    });
  }

  function regeneratePlan() {
    const days = Math.max(2, Math.min(6, Number(state.profile.weeklyDays) || 4));
    const names = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
    const plan = [];
    for (let i = 0; i < days; i++) {
      plan.push({
        dayIndex: i,
        dayLabel: names[i] + ' — ' + state.profile.goal.replace('_', ' '),
        completed: false,
        exercises: pickExercisesForEquip(state.profile.equipment)
      });
    }
    state.weeklyPlan = plan;
  }

  function calcNutrition() {
    const p = state.profile;
    const base = 10 * Number(p.weightKg) + 6.25 * Number(p.heightCm) - 5 * Number(p.age) + (p.sex === 'FEMALE' ? -161 : 5);
    const maintenance = Math.round(base * (Number(p.activity) || 1.55));
    const delta = Number(state.nutrition.calorieDelta) || 0;
    const clampedDelta = Math.max(-1000, Math.min(1000, delta));
    const target = Math.max(1200, maintenance + clampedDelta);

    let pRatio = 0.28, cRatio = 0.44, fRatio = 0.28;
    if (state.nutrition.pattern === 'KETOGENIC') {
      pRatio = 0.25; cRatio = 0.07; fRatio = 0.68;
    } else if (state.nutrition.pattern === 'ATKINS_STYLE') {
      pRatio = 0.32; cRatio = 0.12; fRatio = 0.56;
    } else if (state.nutrition.pattern === 'CARB_CYCLING') {
      if (state.nutrition.trainingDay) {
        pRatio = 0.28; cRatio = 0.50; fRatio = 0.22;
      } else {
        pRatio = 0.32; cRatio = 0.28; fRatio = 0.40;
      }
    }

    return {
      maintenance,
      delta: clampedDelta,
      target,
      proteinG: Math.round((target * pRatio) / 4),
      carbsG: Math.round((target * cRatio) / 4),
      fatG: Math.round((target * fRatio) / 9),
      needsClinicalCheck: Math.abs(clampedDelta) >= 750
    };
  }

  function t(key) {
    return (STRINGS[state.lang] && STRINGS[state.lang][key]) || STRINGS.en[key] || key;
  }

  function applyDirection() {
    const rtl = state.lang === 'fa' || state.lang === 'ar';
    document.documentElement.lang = state.lang;
    document.documentElement.dir = rtl ? 'rtl' : 'ltr';
  }

  function render() {
    applyDirection();
    const root = document.getElementById('app');
    if (!state.weeklyPlan.length && state.onboarded) {
      regeneratePlan();
      saveState();
    }

    const topBar = `
      <header class="topbar">
        <div class="brand-row">
          <img src="./icon.svg" alt="Barzin" class="brand-icon" />
          <div>
            <div class="brand-title">${esc(t('appName'))}</div>
            <span class="badge badge-offline">${navigator.onLine ? esc(t('onlineBadge')) : esc(t('offlineBadge'))}</span>
          </div>
        </div>
        <div class="topbar-actions">
          ${deferredInstallPrompt ? `<button class="btn btn-primary btn-sm" id="btn-install">${esc(t('installPwa'))}</button>` : ''}
          <select id="lang-select" aria-label="Language" style="min-height:38px;width:auto;padding:4px 10px;">
            <option value="en" ${state.lang === 'en' ? 'selected' : ''}>EN</option>
            <option value="fa" ${state.lang === 'fa' ? 'selected' : ''}>FA</option>
            <option value="ar" ${state.lang === 'ar' ? 'selected' : ''}>AR</option>
            <option value="de" ${state.lang === 'de' ? 'selected' : ''}>DE</option>
          </select>
        </div>
      </header>
    `;

    const body = state.onboarded ? renderActiveTab() : renderOnboarding();
    const nav = state.onboarded ? `
      <nav class="bottom-nav">
        ${[
          ['home', t('navHome'), '🏠'],
          ['workouts', t('navWorkouts'), '🏋️'],
          ['nutrition', t('navNutrition'), '🥗'],
          ['assess', t('navAssessments'), '📐'],
          ['progress', t('navProgress'), '📈']
        ].map(([id, label, icon]) => `
          <button class="nav-btn ${state.tab === id ? 'active' : ''}" data-tab="${id}">
            <span>${icon}</span>
            <span>${esc(label)}</span>
          </button>
        `).join('')}
      </nav>
    ` : '';

    root.innerHTML = `${topBar}<main class="main-container">${body}</main>${nav}`;
    bindEvents();
  }

  function renderOnboarding() {
    const p = state.profile;
    return `
      <section class="card">
        <h2>${esc(t('setupTitle'))}</h2>
        <p class="muted">${esc(t('setupSubtitle'))}</p>
        <div class="grid-2" style="margin-top:12px;">
          <div>
            <label>${esc(t('displayName'))}</label>
            <input id="ob-name" value="${esc(p.name)}" />
          </div>
          <div>
            <label>${esc(t('role'))}</label>
            <select id="ob-role">
              <option value="STUDENT" ${p.role === 'STUDENT' ? 'selected' : ''}>${esc(t('student'))}</option>
              <option value="COACH" ${p.role === 'COACH' ? 'selected' : ''}>${esc(t('coach'))}</option>
            </select>
          </div>
          <div>
            <label>${esc(t('primaryGoal'))}</label>
            <select id="ob-goal">
              ${GOALS.map(([v, l]) => `<option value="${v}" ${p.goal === v ? 'selected' : ''}>${esc(l)}</option>`).join('')}
            </select>
          </div>
          <div>
            <label>${esc(t('weeklyDays'))}</label>
            <input id="ob-days" type="number" min="2" max="6" value="${esc(p.weeklyDays)}" />
          </div>
          <div>
            <label>${esc(t('age'))}</label>
            <input id="ob-age" type="number" min="14" max="90" value="${esc(p.age)}" />
          </div>
          <div>
            <label>${esc(t('sex'))}</label>
            <select id="ob-sex">
              <option value="MALE" ${p.sex === 'MALE' ? 'selected' : ''}>${esc(t('male'))}</option>
              <option value="FEMALE" ${p.sex === 'FEMALE' ? 'selected' : ''}>${esc(t('female'))}</option>
            </select>
          </div>
          <div>
            <label>${esc(t('heightCm'))}</label>
            <input id="ob-height" type="number" min="110" max="230" value="${esc(p.heightCm)}" />
          </div>
          <div>
            <label>${esc(t('weightKg'))}</label>
            <input id="ob-weight" type="number" step="0.5" min="30" max="250" value="${esc(p.weightKg)}" />
          </div>
        </div>
        <div style="margin-top:12px;">
          <label>${esc(t('equipment'))}</label>
          <div class="chip-row">
            ${EQUIPMENT_OPTIONS.map(([val, label]) => `
              <button type="button" class="chip ${p.equipment.includes(val) ? 'active' : ''}" data-ob-equip="${val}">${esc(label)}</button>
            `).join('')}
          </div>
        </div>
        <div style="margin-top:16px;">
          <button id="btn-save-onboard" class="btn btn-primary" style="width:100%;">${esc(t('saveStart'))}</button>
        </div>
      </section>
    `;
  }

  function renderActiveTab() {
    if (state.tab === 'home') return renderHome();
    if (state.tab === 'workouts') return renderWorkouts();
    if (state.tab === 'nutrition') return renderNutrition();
    if (state.tab === 'assess') return renderAssessments();
    return renderProgress();
  }

  function renderHome() {
    const n = calcNutrition();
    const todayMeals = state.mealLogs.filter((m) => m.date === todayKey());
    const eatenKcal = todayMeals.reduce((acc, m) => acc + m.kcal, 0);
    const doneDays = state.weeklyPlan.filter((d) => d.completed).length;

    return `
      <section class="card">
        <div class="between">
          <div>
            <h2>${esc(state.profile.name)}</h2>
            <span class="badge badge-primary">${esc(state.profile.goal.replace('_', ' '))}</span>
            <span class="badge badge-secondary">${esc(state.profile.role)}</span>
          </div>
          <button class="btn btn-secondary btn-sm" id="btn-edit-profile">${esc(t('updatePlan'))}</button>
        </div>
        <div class="grid-3" style="margin-top:14px;">
          <div class="stat-box">
            <div class="stat-value">${doneDays} / ${state.weeklyPlan.length}</div>
            <div class="stat-label">${esc(t('weeklyPlan'))}</div>
          </div>
          <div class="stat-box">
            <div class="stat-value">${eatenKcal} / ${n.target}</div>
            <div class="stat-label">kcal</div>
          </div>
          <div class="stat-box">
            <div class="stat-value">${state.workoutLogs.length}</div>
            <div class="stat-label">${esc(t('navWorkouts'))}</div>
          </div>
        </div>
      </section>
      <section class="card">
        <h3>${esc(t('weeklyPlan'))}</h3>
        <p class="muted">Influenced by: Goal (${esc(state.profile.goal)}), ${esc(state.profile.weeklyDays)} days/wk, Equipment (${esc(state.profile.equipment.join(', '))}).</p>
        ${state.weeklyPlan.map((d, idx) => `
          <div class="list-item between">
            <div>
              <strong>${esc(d.dayLabel)}</strong>
              <div class="muted">${d.exercises.map((e) => esc(e.name)).join(' · ')}</div>
            </div>
            <button class="btn btn-sm ${d.completed ? 'btn-primary' : 'btn-secondary'}" data-toggle-day="${idx}">
              ${d.completed ? esc(t('completed')) : esc(t('markDone'))}
            </button>
          </div>
        `).join('')}
      </section>
    `;
  }

  function renderWorkouts() {
    return `
      <section class="card">
        <div class="between">
          <h2>${esc(t('weeklyPlan'))}</h2>
          <button id="btn-quick-workout" class="btn btn-primary btn-sm">${esc(t('logWorkout'))}</button>
        </div>
        ${state.weeklyPlan.map((d, dIdx) => `
          <div class="list-item">
            <div class="between">
              <strong>${esc(d.dayLabel)}</strong>
              <button class="btn btn-sm ${d.completed ? 'btn-primary' : 'btn-secondary'}" data-toggle-day="${dIdx}">
                ${d.completed ? esc(t('completed')) : esc(t('markDone'))}
              </button>
            </div>
            ${d.exercises.map((ex, eIdx) => `
              <div class="between" style="margin-top:8px;padding-top:8px;border-top:1px solid var(--border);">
                <div>
                  <div>${esc(ex.name)} (${esc(ex.sets)}x${esc(ex.reps)})</div>
                  <div class="muted">${esc(ex.equip)} · ${esc(ex.reason)}</div>
                </div>
                <button class="btn btn-secondary btn-sm" data-swap="${dIdx}:${eIdx}">${esc(t('swapExercise'))}</button>
              </div>
            `).join('')}
          </div>
        `).join('')}
      </section>
      <section class="card">
        <h3>Recent Offline Logs (${state.workoutLogs.length})</h3>
        ${state.workoutLogs.slice(0, 6).map((w) => `
          <div class="list-item between">
            <div><strong>${esc(w.title)}</strong><div class="muted">${esc(w.date)} · ${esc(w.sets)} sets · ${esc(w.volume)} kg</div></div>
          </div>
        `).join('') || '<p class="muted">No workouts logged yet.</p>'}
      </section>
    `;
  }

  function renderNutrition() {
    const n = calcNutrition();
    const meals = state.mealLogs.filter((m) => m.date === todayKey());
    const tot = meals.reduce((acc, m) => ({
      kcal: acc.kcal + m.kcal,
      p: acc.p + m.p,
      c: acc.c + m.c,
      f: acc.f + m.f
    }), { kcal: 0, p: 0, c: 0, f: 0 });

    return `
      <section class="card">
        <h2>${esc(t('nutritionTargets'))}</h2>
        <div class="banner-info" style="margin-bottom:10px;">${esc(t('rulesBanner'))}</div>
        ${n.needsClinicalCheck ? `<div class="banner-warn" style="margin-bottom:10px;">Large calorie adjustment (${n.delta} kcal) flagged for domain rule review.</div>` : ''}
        <div class="grid-3">
          <div class="stat-box">
            <div class="stat-value">${n.maintenance}</div>
            <div class="stat-label">${esc(t('maintenanceEst'))}</div>
          </div>
          <div class="stat-box">
            <div class="stat-value">${n.target}</div>
            <div class="stat-label">${esc(t('calorieTarget'))} (${n.delta >= 0 ? '+' : ''}${n.delta})</div>
          </div>
          <div class="stat-box">
            <div class="stat-value">${tot.kcal} kcal</div>
            <div class="stat-label">P ${tot.p}g · C ${tot.c}g · F ${tot.f}g</div>
          </div>
        </div>
        <div class="grid-2" style="margin-top:12px;">
          <div>
            <label>Calorie Adjustment (kcal, -1000 to +1000)</label>
            <input id="nut-delta" type="number" step="50" min="-1000" max="1000" value="${esc(state.nutrition.calorieDelta)}" />
          </div>
          <div>
            <label>${esc(t('eatingPattern'))}</label>
            <select id="nut-pattern">
              ${EATING_PATTERNS.map(([v, l]) => `<option value="${v}" ${state.nutrition.pattern === v ? 'selected' : ''}>${esc(l)}</option>`).join('')}
            </select>
          </div>
        </div>
        ${state.nutrition.pattern === 'CARB_CYCLING' ? `
          <div class="row" style="margin-top:10px;">
            <span class="muted">${esc(t('carbCyclingDay'))}:</span>
            <button id="btn-cc-train" class="chip ${state.nutrition.trainingDay ? 'active' : ''}">${esc(t('trainingDay'))}</button>
            <button id="btn-cc-rest" class="chip ${!state.nutrition.trainingDay ? 'active' : ''}">${esc(t('restDay'))}</button>
          </div>
        ` : ''}
        <p class="muted" style="margin-top:10px;">Target macros: P ${n.proteinG}g · C ${n.carbsG}g · F ${n.fatG}g</p>
        <p class="muted" style="font-size:0.8rem;">${esc(t('yoyoNote'))}</p>
      </section>

      <section class="card">
        <h3>${esc(t('foodsTitle'))}</h3>
        ${FOOD_CATALOG.map((food) => `
          <div class="list-item between">
            <div>
              <strong>${esc(state.lang === 'fa' ? food.nameFa : food.nameEn)}</strong>
              <div class="muted">${esc(food.origin)} · ${esc(food.measure)} · ${food.kcal} kcal (P ${food.p}g C ${food.c}g F ${food.f}g)</div>
              <div class="muted" style="font-size:0.78rem;">
                Fe: ${food.ironMg != null ? food.ironMg + ' mg' : t('unknown')} ·
                Vit C: ${food.vitCmg != null ? food.vitCmg + ' mg' : t('unknown')} ·
                Zn: ${food.zincMg != null ? food.zincMg + ' mg' : t('unknown')} ·
                [${esc(food.source)}]
              </div>
            </div>
            <button class="btn btn-primary btn-sm" data-add-food="${food.id}">${esc(t('addMeal'))}</button>
          </div>
        `).join('')}
      </section>

      <section class="card">
        <h3>${esc(t('todayMeals'))} (${meals.length})</h3>
        ${meals.map((m) => `
          <div class="list-item between">
            <div>
              <strong>${esc(m.name)}</strong>
              <div class="muted">${m.servings}x · ${m.kcal} kcal (P ${m.p}g C ${m.c}g F ${m.f}g)</div>
            </div>
            <button class="btn btn-danger btn-sm" data-del-meal="${esc(m.id)}">✕</button>
          </div>
        `).join('') || '<p class="muted">No meals logged today.</p>'}
      </section>
    `;
  }

  function renderAssessments() {
    return `
      <section class="card">
        <h2>${esc(t('assessTitle'))}</h2>
        <div class="grid-2" style="margin-top:10px;">
          <div>
            <label>Test</label>
            <select id="as-test">
              ${ASSESSMENT_TESTS.map((x) => `<option value="${x.id}">[${esc(x.category)}] ${esc(x.name)} (${esc(x.unit)})</option>`).join('')}
            </select>
          </div>
          <div>
            <label>Status</label>
            <select id="as-status">
              <option value="COMPLETED">Completed</option>
              <option value="SKIPPED">Skipped</option>
              <option value="INCOMPLETE">Incomplete / Unscored</option>
            </select>
          </div>
          <div>
            <label>Value</label>
            <input id="as-val" type="number" step="0.5" placeholder="e.g. 60" />
          </div>
          <div style="display:flex;align-items:flex-end;">
            <button id="btn-save-assess" class="btn btn-primary" style="width:100%;">${esc(t('recordAssessment'))}</button>
          </div>
        </div>
      </section>
      <section class="card">
        <h3>Assessment History (${state.assessments.length})</h3>
        ${state.assessments.map((a) => `
          <div class="list-item between">
            <div>
              <strong>${esc(a.testName)}</strong> (${esc(a.category)})
              <div class="muted">${esc(a.date)} · ${esc(a.status)} ${a.value != null ? '· ' + esc(a.value) + ' ' + esc(a.unit) : ''}</div>
            </div>
          </div>
        `).join('') || '<p class="muted">No assessment baseline recorded yet.</p>'}
      </section>
    `;
  }

  function renderProgress() {
    return `
      <section class="card">
        <h2>${esc(t('progressTitle'))}</h2>
        <div class="grid-2" style="margin-top:10px;">
          <div>
            <label>${esc(t('weightKg'))}</label>
            <input id="pm-weight" type="number" step="0.1" value="${esc(state.profile.weightKg)}" />
          </div>
          <div>
            <label>Note</label>
            <input id="pm-note" placeholder="Morning fasted check-in" />
          </div>
        </div>
        <div class="row" style="margin-top:12px;">
          <button id="btn-save-metric" class="btn btn-primary">${esc(t('logMetric'))}</button>
          <button id="btn-export-json" class="btn btn-secondary">${esc(t('exportJson'))}</button>
          <label class="btn btn-secondary" style="margin:0;cursor:pointer;">
            ${esc(t('importJson'))}
            <input id="input-import-json" type="file" accept="application/json" class="hidden" />
          </label>
        </div>
      </section>
      <section class="card">
        <h3>Metrics History (${state.metrics.length})</h3>
        ${state.metrics.map((m) => `
          <div class="list-item">
            <strong>${esc(m.weightKg)} kg</strong> <span class="muted">· ${esc(m.date)} · ${esc(m.note)}</span>
          </div>
        `).join('') || '<p class="muted">No progress metrics recorded yet.</p>'}
      </section>
    `;
  }

  function bindEvents() {
    const langSel = document.getElementById('lang-select');
    if (langSel) {
      langSel.onchange = (e) => {
        state.lang = e.target.value;
        saveState();
        render();
      };
    }

    const installBtn = document.getElementById('btn-install');
    if (installBtn && deferredInstallPrompt) {
      installBtn.onclick = async () => {
        deferredInstallPrompt.prompt();
        await deferredInstallPrompt.userChoice;
        deferredInstallPrompt = null;
        render();
      };
    }

    document.querySelectorAll('[data-tab]').forEach((btn) => {
      btn.onclick = () => {
        state.tab = btn.getAttribute('data-tab');
        saveState();
        render();
      };
    });

    document.querySelectorAll('[data-ob-equip]').forEach((chip) => {
      chip.onclick = () => {
        const val = chip.getAttribute('data-ob-equip');
        const set = new Set(state.profile.equipment);
        if (set.has(val) && set.size > 1) set.delete(val);
        else set.add(val);
        state.profile.equipment = Array.from(set);
        render();
      };
    });

    const saveOnboardBtn = document.getElementById('btn-save-onboard');
    if (saveOnboardBtn) {
      saveOnboardBtn.onclick = () => {
        state.profile.name = document.getElementById('ob-name').value.trim() || 'Barzin Athlete';
        state.profile.role = document.getElementById('ob-role').value;
        state.profile.goal = document.getElementById('ob-goal').value;
        state.profile.weeklyDays = Math.max(2, Math.min(6, Number(document.getElementById('ob-days').value) || 4));
        state.profile.age = Math.max(14, Math.min(90, Number(document.getElementById('ob-age').value) || 27));
        state.profile.sex = document.getElementById('ob-sex').value;
        state.profile.heightCm = Math.max(110, Math.min(230, Number(document.getElementById('ob-height').value) || 175));
        state.profile.weightKg = Math.max(30, Math.min(250, Number(document.getElementById('ob-weight').value) || 74));
        state.onboarded = true;
        regeneratePlan();
        saveState();
        showToast('Saved locally on device');
        render();
      };
    }

    const editProfileBtn = document.getElementById('btn-edit-profile');
    if (editProfileBtn) {
      editProfileBtn.onclick = () => {
        state.onboarded = false;
        render();
      };
    }

    document.querySelectorAll('[data-toggle-day]').forEach((btn) => {
      btn.onclick = () => {
        const idx = Number(btn.getAttribute('data-toggle-day'));
        if (state.weeklyPlan[idx]) {
          state.weeklyPlan[idx].completed = !state.weeklyPlan[idx].completed;
          saveState();
          render();
        }
      };
    });

    document.querySelectorAll('[data-swap]').forEach((btn) => {
      btn.onclick = () => {
        const [dIdx, eIdx] = btn.getAttribute('data-swap').split(':').map(Number);
        const day = state.weeklyPlan[dIdx];
        if (!day || !day.exercises[eIdx]) return;
        const cur = day.exercises[eIdx];
        const curMeta = EXERCISE_BANK.find((x) => x.id === cur.id);
        const altMeta = EXERCISE_BANK.find((x) => x.id === (curMeta && curMeta.alt)) || EXERCISE_BANK[0];
        day.exercises[eIdx] = {
          id: altMeta.id,
          name: altMeta.name,
          equip: altMeta.equip,
          sets: altMeta.sets,
          reps: altMeta.reps,
          reason: 'Swapped manually'
        };
        saveState();
        showToast('Swapped to ' + altMeta.name);
        render();
      };
    });

    const quickWorkoutBtn = document.getElementById('btn-quick-workout');
    if (quickWorkoutBtn) {
      quickWorkoutBtn.onclick = () => {
        state.workoutLogs.unshift({
          id: 'w_' + Date.now(),
          date: todayKey(),
          title: state.profile.goal.replace('_', ' ') + ' Session',
          sets: 12,
          volume: 3200
        });
        saveState();
        showToast('Workout saved offline');
        render();
      };
    }

    const nutDelta = document.getElementById('nut-delta');
    if (nutDelta) {
      nutDelta.onchange = () => {
        state.nutrition.calorieDelta = Number(nutDelta.value) || 0;
        saveState();
        render();
      };
    }

    const nutPat = document.getElementById('nut-pattern');
    if (nutPat) {
      nutPat.onchange = () => {
        state.nutrition.pattern = nutPat.value;
        saveState();
        render();
      };
    }

    const ccTrain = document.getElementById('btn-cc-train');
    const ccRest = document.getElementById('btn-cc-rest');
    if (ccTrain) ccTrain.onclick = () => { state.nutrition.trainingDay = true; saveState(); render(); };
    if (ccRest) ccRest.onclick = () => { state.nutrition.trainingDay = false; saveState(); render(); };

    document.querySelectorAll('[data-add-food]').forEach((btn) => {
      btn.onclick = () => {
        const id = btn.getAttribute('data-add-food');
        const food = FOOD_CATALOG.find((f) => f.id === id);
        if (!food) return;
        state.mealLogs.unshift({
          id: 'm_' + Date.now(),
          date: todayKey(),
          name: state.lang === 'fa' ? food.nameFa : food.nameEn,
          servings: 1,
          kcal: food.kcal,
          p: food.p,
          c: food.c,
          f: food.f
        });
        saveState();
        showToast('Meal logged');
        render();
      };
    });

    document.querySelectorAll('[data-del-meal]').forEach((btn) => {
      btn.onclick = () => {
        const id = btn.getAttribute('data-del-meal');
        state.mealLogs = state.mealLogs.filter((m) => m.id !== id);
        saveState();
        render();
      };
    });

    const saveAssessBtn = document.getElementById('btn-save-assess');
    if (saveAssessBtn) {
      saveAssessBtn.onclick = () => {
        const testId = document.getElementById('as-test').value;
        const status = document.getElementById('as-status').value;
        const valRaw = document.getElementById('as-val').value;
        const meta = ASSESSMENT_TESTS.find((x) => x.id === testId) || ASSESSMENT_TESTS[0];
        state.assessments.unshift({
          id: 'a_' + Date.now(),
          date: todayKey(),
          testId: meta.id,
          testName: meta.name,
          category: meta.category,
          unit: meta.unit,
          status,
          value: status === 'COMPLETED' && valRaw !== '' ? Number(valRaw) : null
        });
        saveState();
        showToast('Assessment saved');
        render();
      };
    }

    const saveMetricBtn = document.getElementById('btn-save-metric');
    if (saveMetricBtn) {
      saveMetricBtn.onclick = () => {
        const w = Number(document.getElementById('pm-weight').value);
        if (!w || w < 20) return;
        const note = document.getElementById('pm-note').value.trim();
        state.profile.weightKg = w;
        state.metrics.unshift({
          id: 'pm_' + Date.now(),
          date: todayKey(),
          weightKg: w,
          note: note || 'Check-in'
        });
        saveState();
        showToast('Metric saved');
        render();
      };
    }

    const exportBtn = document.getElementById('btn-export-json');
    if (exportBtn) {
      exportBtn.onclick = () => {
        const blob = new Blob([JSON.stringify(state, null, 2)], { type: 'application/json' });
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'barzin-offline-backup.json';
        a.click();
        URL.revokeObjectURL(url);
      };
    }

    const importInput = document.getElementById('input-import-json');
    if (importInput) {
      importInput.onchange = (e) => {
        const file = e.target.files && e.target.files[0];
        if (!file) return;
        const reader = new FileReader();
        reader.onload = () => {
          try {
            const parsed = JSON.parse(String(reader.result));
            state = Object.assign(defaultState(), parsed);
            saveState();
            showToast('Backup restored');
            render();
          } catch (_) {
            showToast('Invalid JSON backup');
          }
        };
        reader.readAsText(file);
      };
    }
  }

  window.addEventListener('beforeinstallprompt', (e) => {
    e.preventDefault();
    deferredInstallPrompt = e;
    render();
  });

  window.addEventListener('online', render);
  window.addEventListener('offline', render);

  if ('serviceWorker' in navigator) {
    window.addEventListener('load', () => {
      navigator.serviceWorker.register('./sw.js').catch(() => {});
    });
  }

  render();
})();
