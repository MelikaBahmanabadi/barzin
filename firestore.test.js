const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const COACH_UID = "coach_alice_1";
const STUDENT_UID = "student_bob_2";
const OTHER_UID = "other_charlie_3";
const COACH_CODE = "COACH-8842";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 5000) {
  return new Date(Date.now() - msOffset);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write any OpenGym collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(STUDENT_UID).get());
  await assertFails(unauthDb.collection("routines").where("ownerId", "==", STUDENT_UID).get());
  await assertFails(unauthDb.collection("workout_logs").where("userId", "==", STUDENT_UID).get());
  await assertFails(unauthDb.collection("progress_metrics").where("userId", "==", STUDENT_UID).get());
  await assertFails(unauthDb.collection("gym_sessions").where("coachId", "==", COACH_UID).get());
});

test("User registration, immutable RBAC role guard, and coach directory RBAC", async () => {
  const coachDb = testEnv.authenticatedContext(COACH_UID).firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const ts = pastDate(10000);

  // Coach registers profile
  await assertSucceeds(
    coachDb.collection("users").doc(COACH_UID).set({
      userId: COACH_UID,
      displayName: "Coach Sara",
      role: "COACH",
      coachCode: COACH_CODE,
      specialty: "Strength & Hypertrophy",
      gymName: "IronForge OpenGym",
      preferredLanguage: "en",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Coach publishes non-PII directory code
  await assertSucceeds(
    coachDb.collection("coach_directory").doc(COACH_CODE).set({
      coachId: COACH_UID,
      coachName: "Coach Sara",
      specialty: "Strength & Hypertrophy",
      gymName: "IronForge OpenGym",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student registers profile
  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Darius",
      role: "STUDENT",
      preferredLanguage: "fa",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student cannot escalate their own role to COACH
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).update({
      role: "COACH",
      updatedAt: pastDate(1000),
    })
  );

  // Student cannot inject ghost field (Shadow Update test)
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).update({
      isVerified: true,
      updatedAt: pastDate(1000),
    })
  );

  // Student cannot publish a coach_directory entry (RBAC enforcement)
  await assertFails(
    studentDb.collection("coach_directory").doc("COACH-FAKE").set({
      coachId: STUDENT_UID,
      coachName: "Fake Coach",
      specialty: "None",
      gymName: "None",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student looks up coach by code and links themselves
  await assertSucceeds(studentDb.collection("coach_directory").doc(COACH_CODE).get());
  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).update({
      coachId: COACH_UID,
      coachName: "Coach Sara",
      preferredLanguage: "ar",
      updatedAt: pastDate(1000),
    })
  );

  // Coach can query their linked students; unrelated user cannot
  await assertSucceeds(coachDb.collection("users").where("coachId", "==", COACH_UID).get());
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  await assertFails(otherDb.collection("users").doc(STUDENT_UID).get());
  await assertFails(otherDb.collection("users").get());
});

test("Routines: personal & coach-assigned creation, query alignment, and cross-user isolation", async () => {
  const coachDb = testEnv.authenticatedContext(COACH_UID).firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const ts = pastDate(10000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(COACH_UID).set({
      userId: COACH_UID,
      displayName: "Coach Sara",
      role: "COACH",
      preferredLanguage: "en",
      createdAt: ts,
      updatedAt: ts,
    });
  });

  // Coach assigns routine to student
  await assertSucceeds(
    coachDb.collection("routines").doc("routine_1").set({
      ownerId: STUDENT_UID,
      coachId: COACH_UID,
      assignedByName: "Coach Sara",
      title: "Upper Body Power",
      description: "Bench, Rows, Overhead Press",
      targetMuscles: ["CHEST", "BACK", "SHOULDERS"],
      difficulty: "INTERMEDIATE",
      estimatedMinutes: 55,
      exercises: [
        { exerciseId: "bench_press", name: "Barbell Bench Press", muscleGroup: "CHEST", sets: 4, reps: "6-8", restSeconds: 120, supersetGroup: "" }
      ],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student cannot assign routine to another user
  await assertFails(
    studentDb.collection("routines").doc("routine_hack").set({
      ownerId: OTHER_UID,
      coachId: STUDENT_UID,
      title: "Hack",
      description: "",
      targetMuscles: [],
      difficulty: "BEGINNER",
      estimatedMinutes: 30,
      exercises: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Aligned queries succeed; unfiltered list fails
  await assertSucceeds(studentDb.collection("routines").where("ownerId", "==", STUDENT_UID).get());
  await assertSucceeds(coachDb.collection("routines").where("coachId", "==", COACH_UID).get());
  await assertFails(otherDb.collection("routines").get());
  await assertFails(otherDb.collection("routines").doc("routine_1").get());
});

test("Workout logs & Progress metrics: offline-ready create, coach visibility, and future timestamp rejection", async () => {
  const coachDb = testEnv.authenticatedContext(COACH_UID).firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const ts = pastDate(10000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(COACH_UID).set({
      userId: COACH_UID,
      displayName: "Coach Sara",
      role: "COACH",
      preferredLanguage: "de",
      createdAt: ts,
      updatedAt: ts,
    });
  });

  // Student logs workout
  await assertSucceeds(
    studentDb.collection("workout_logs").doc("log_1").set({
      userId: STUDENT_UID,
      coachId: COACH_UID,
      routineId: "routine_1",
      routineTitle: "Upper Body Power",
      durationMinutes: 50,
      totalVolumeKg: 4250.5,
      totalSets: 16,
      caloriesBurned: 380,
      musclesTrained: ["CHEST", "TRICEPS"],
      notes: "Felt strong on last set",
      sets: [{ exerciseName: "Bench Press", weightKg: 80.0, reps: 8, completed: true }],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject future timestamp spoofing
  await assertFails(
    studentDb.collection("workout_logs").doc("log_future").set({
      userId: STUDENT_UID,
      routineTitle: "Future",
      durationMinutes: 30,
      totalVolumeKg: 1000.0,
      totalSets: 10,
      caloriesBurned: 200,
      musclesTrained: ["LEGS"],
      notes: "",
      sets: [],
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Coach reads student's logs & records progress assessment
  await assertSucceeds(coachDb.collection("workout_logs").where("coachId", "==", COACH_UID).get());
  await assertSucceeds(
    coachDb.collection("progress_metrics").doc("metric_1").set({
      userId: STUDENT_UID,
      coachId: COACH_UID,
      recordedBy: COACH_UID,
      weightKg: 78.4,
      bodyFatPercent: 14.2,
      bench1RmKg: 105.0,
      note: "Monthly check-in",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(studentDb.collection("progress_metrics").where("userId", "==", STUDENT_UID).get());
  await assertFails(otherDb.collection("progress_metrics").doc("metric_1").get());
});

test("Gym sessions: coach RBAC create, student enroll, and terminal COMPLETED lock", async () => {
  const coachDb = testEnv.authenticatedContext(COACH_UID).firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const ts = pastDate(10000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(COACH_UID).set({
      userId: COACH_UID,
      displayName: "Coach Sara",
      role: "COACH",
      preferredLanguage: "en",
      createdAt: ts,
      updatedAt: ts,
    });
  });

  // Student cannot create a gym session
  await assertFails(
    studentDb.collection("gym_sessions").doc("sess_1").set({
      coachId: STUDENT_UID,
      coachName: "Student",
      title: "Rogue Class",
      zone: "Main Floor",
      scheduleLabel: "Mon 18:00",
      capacity: 10,
      memberUids: [STUDENT_UID],
      enrolledUids: [],
      status: "SCHEDULED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Coach creates gym session
  await assertSucceeds(
    coachDb.collection("gym_sessions").doc("sess_1").set({
      coachId: COACH_UID,
      coachName: "Coach Sara",
      title: "Olympic Lifting Clinic",
      zone: "Strength Zone A",
      scheduleLabel: "Tue 19:00",
      capacity: 12,
      memberUids: [COACH_UID, STUDENT_UID],
      enrolledUids: [],
      status: "SCHEDULED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student lists and enrolls
  await assertSucceeds(
    studentDb.collection("gym_sessions").where("memberUids", "array-contains", STUDENT_UID).get()
  );
  await assertSucceeds(
    studentDb.collection("gym_sessions").doc("sess_1").update({
      enrolledUids: [STUDENT_UID],
      updatedAt: pastDate(2000),
    })
  );

  // Uninvited user cannot read or enroll
  await assertFails(otherDb.collection("gym_sessions").doc("sess_1").get());

  // Coach marks COMPLETED -> terminal lock blocks non-admin updates
  await assertSucceeds(
    coachDb.collection("gym_sessions").doc("sess_1").update({
      status: "COMPLETED",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    coachDb.collection("gym_sessions").doc("sess_1").update({
      title: "Reopened",
      updatedAt: pastDate(500),
    })
  );
});

test("Personalization, assessments, weekly plans: owner & coach RBAC + status constraints", async () => {
  const coachDb = testEnv.authenticatedContext(COACH_UID).firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const ts = pastDate(10000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(COACH_UID).set({
      userId: COACH_UID,
      displayName: "Coach Sara",
      role: "COACH",
      preferredLanguage: "en",
      createdAt: ts,
      updatedAt: ts,
    });
  });

  // Student saves personalization
  await assertSucceeds(
    studentDb.collection("user_personalization").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      coachId: COACH_UID,
      primaryGoal: "FAT_LOSS",
      ageYears: 29,
      sexForBmr: "MALE",
      heightCm: 178.0,
      weightKg: 82.0,
      targetWeightKg: 76.0,
      activityLevel: "MODERATE",
      trainingExperience: "INTERMEDIATE",
      availableEquipment: ["BODYWEIGHT", "DUMBBELL"],
      preferredDays: ["MON", "WED", "FRI"],
      dietaryPreferences: ["HALAL_PERSIAN"],
      allergies: ["Peanuts"],
      movementLimitations: [],
      weightHistoryPattern: "YO_YO_CYCLING",
      weightHistoryNotes: "Prior crash diets caused rebound",
      schemaVersion: 2,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Unrelated user cannot read or overwrite student's personalization
  await assertFails(otherDb.collection("user_personalization").doc(STUDENT_UID).get());
  await assertFails(
    otherDb.collection("user_personalization").doc(STUDENT_UID).update({
      primaryGoal: "STRENGTH",
      updatedAt: pastDate(1000),
    })
  );

  // Student logs a skipped assessment (no primaryValue required)
  await assertSucceeds(
    studentDb.collection("assessments").doc("assess_skip_1").set({
      userId: STUDENT_UID,
      coachId: COACH_UID,
      recordedBy: STUDENT_UID,
      protocolId: "ankle_dorsiflexion_wall",
      category: "STATIC",
      status: "SKIPPED",
      unit: "cm",
      skipOrStopReason: "Recent ankle stiffness",
      notes: "Will test next week",
      schemaVersion: 2,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Coach records a completed dynamic assessment for linked student
  await assertSucceeds(
    coachDb.collection("assessments").doc("assess_dyn_1").set({
      userId: STUDENT_UID,
      coachId: COACH_UID,
      recordedBy: COACH_UID,
      protocolId: "plank_hold_test",
      category: "DYNAMIC",
      status: "COMPLETED",
      primaryValue: 62.0,
      unit: "sec",
      skipOrStopReason: "",
      notes: "Clean neutral spine",
      schemaVersion: 2,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student saves weekly plan and updates completion
  await assertSucceeds(
    studentDb.collection("weekly_plans").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      coachId: COACH_UID,
      title: "Fat loss • 3d/wk",
      goal: "FAT_LOSS",
      experience: "INTERMEDIATE",
      days: [{ weekday: "MON", focusTitle: "Full Body", sessionType: "TRAINING", status: "PLANNED", estimatedMinutes: 45, exercises: [], adaptationNotes: [] }],
      explanations: ["Swapped Barbell Bench -> Push-Up"],
      appliedRuleIds: [],
      schemaVersion: 2,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(studentDb.collection("weekly_plans").where("userId", "==", STUDENT_UID).get());
  await assertSucceeds(coachDb.collection("assessments").where("coachId", "==", COACH_UID).get());
  await assertFails(otherDb.collection("weekly_plans").doc(STUDENT_UID).get());
});

test("Nutrition configs, meal logs, custom foods: Yo-Yo blocked as eatingPattern & cross-user blocked", async () => {
  const coachDb = testEnv.authenticatedContext(COACH_UID).firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const ts = pastDate(10000);

  // Yo-Yo dieting MUST be rejected as an eatingPattern by Firestore rules
  await assertFails(
    studentDb.collection("nutrition_configs").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      adjustmentMode: "DEFICIT_ABSOLUTE_KCAL",
      adjustmentValue: 500,
      eatingPattern: "YO_YO_DIETING",
      fastingWindowStartHour: 12,
      fastingWindowEndHour: 20,
      ketoMaxCarbsG: 35,
      atkinsPhaseNetCarbCapG: 25,
      carbCycleHighCarbsG: 260,
      carbCycleLowCarbsG: 100,
      alignCarbCycleWithTrainingDays: true,
      proteinPerKgTarget: 1.8,
      schemaVersion: 2,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid Mediterranean nutrition config succeeds
  await assertSucceeds(
    studentDb.collection("nutrition_configs").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      coachId: COACH_UID,
      adjustmentMode: "DEFICIT_PERCENT",
      adjustmentValue: 15,
      eatingPattern: "MEDITERRANEAN",
      fastingWindowStartHour: 12,
      fastingWindowEndHour: 20,
      ketoMaxCarbsG: 35,
      atkinsPhaseNetCarbCapG: 25,
      carbCycleHighCarbsG: 260,
      carbCycleLowCarbsG: 100,
      alignCarbCycleWithTrainingDays: true,
      proteinPerKgTarget: 1.8,
      schemaVersion: 2,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Meal log create & portion update succeed for owner; blocked for other user
  await assertSucceeds(
    studentDb.collection("meal_logs").doc("meal_1").set({
      userId: STUDENT_UID,
      coachId: COACH_UID,
      dateKey: "2026-12-05",
      mealSlot: "LUNCH",
      itemType: "RECIPE",
      refId: "recipe_ghormeh_sabzi",
      itemNameEn: "Ghormeh Sabzi",
      itemNameFa: "قورمه‌سبزی",
      quantityGrams: 320.0,
      servingsCount: 1.0,
      measureLabel: "1 serving",
      sourceType: "DATABASE_IRANIAN_FCT",
      sourceCitation: "Iranian FCT",
      nutrients: { energyKcal: 340.0, proteinG: 24.0, fatG: 16.0, carbsG: 22.0 },
      unknownFieldCount: 2,
      schemaVersion: 2,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    studentDb.collection("meal_logs").doc("meal_1").update({
      servingsCount: 1.5,
      quantityGrams: 480.0,
      nutrients: { energyKcal: 510.0, proteinG: 36.0, fatG: 24.0, carbsG: 33.0 },
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(otherDb.collection("meal_logs").doc("meal_1").get());
  await assertSucceeds(coachDb.collection("meal_logs").where("coachId", "==", COACH_UID).get());

  // Custom food record
  await assertSucceeds(
    studentDb.collection("custom_foods").doc("cf_1").set({
      userId: STUDENT_UID,
      coachId: COACH_UID,
      nameEn: "Homemade Ash Reshteh",
      nameFa: "آش رشته خانگی",
      category: "Custom",
      sourceType: "USER_ESTIMATE",
      sourceCitation: "User Entered Estimate",
      servingGrams: 300.0,
      nutrientsPer100g: { energyKcal: 115.0, proteinG: 4.5 },
      schemaVersion: 2,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(otherDb.collection("custom_foods").doc("cf_1").get());
});

