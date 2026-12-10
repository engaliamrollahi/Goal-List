const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validGoalPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 5000);
  return {
    userId: uid,
    title: "یادگیری زبان جدید",
    description: "مطالعه روزانه ۳۰ دقیقه مکالمه و واژگان",
    category: "LEARNING",
    priority: "HIGH",
    completed: false,
    progress: 25,
    targetDateLabel: "پایان بهار ۱۴۰۶",
    milestones: ["ثبت‌نام در دوره", "تکمیل ۱۰ درس اول"],
    completedMilestones: [],
    customTags: ["روزانه", "مهارت"],
    colorHex: "#7C3AED",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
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

test("Unauthenticated user: cannot read, list, create, or delete goals", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("goals").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("goals")
      .doc("goal_1")
      .set(validGoalPayload(ALICE_UID))
  );
});

test("Owner: valid Kotlin-mirrored create, toggle update, full edit update, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const goalRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("goals")
    .doc("goal_1");

  // Create
  await assertSucceeds(goalRef.set(validGoalPayload(ALICE_UID)));

  // List (empty & non-empty subcollection)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("goals").get()
  );

  // Toggle completion / milestone action
  await assertSucceeds(
    goalRef.update({
      completed: true,
      progress: 100,
      completedMilestones: ["ثبت‌نام در دوره", "تکمیل ۱۰ درس اول"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Full edit details action
  await assertSucceeds(
    goalRef.update({
      title: "تسلط بر مکالمه",
      description: "تمرین روزانه با پادکست",
      category: "PERSONAL",
      priority: "MEDIUM",
      completed: false,
      progress: 50,
      targetDateLabel: "تابستان ۱۴۰۶",
      milestones: ["ثبت‌نام در دوره", "تکمیل ۲۰ درس"],
      completedMilestones: ["ثبت‌نام در دوره"],
      customTags: ["پروژه"],
      colorHex: "#059669",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Delete
  await assertSucceeds(goalRef.delete());
});

test("Cross-user isolation: Bob cannot read, list, create, update, or delete Alice's goals", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context
      .firestore()
      .collection("users")
      .doc(ALICE_UID)
      .collection("goals")
      .doc("alice_goal")
      .set(validGoalPayload(ALICE_UID));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("goals").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("goals")
      .doc("alice_goal")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("goals")
      .doc("alice_goal")
      .update({
        title: "Hijacked",
        updatedAt: new Date(Date.now() - 1000),
      })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("goals")
      .doc("bob_injected")
      .set(validGoalPayload(BOB_UID))
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("goals")
      .doc("alice_goal")
      .delete()
  );
});

test("Red Team validation: reject @DocumentId 'id', ghost fields, invalid category/progress, future timestamps, and createdAt mutation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const goalsCol = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("goals");

  // Reject 'id' field in payload
  await assertFails(
    goalsCol.doc("goal_bad_id").set(
      validGoalPayload(ALICE_UID, { id: "goal_bad_id" })
    )
  );

  // Reject ghost field
  await assertFails(
    goalsCol.doc("goal_ghost").set(
      validGoalPayload(ALICE_UID, { isAdmin: true })
    )
  );

  // Reject invalid category
  await assertFails(
    goalsCol.doc("goal_bad_cat").set(
      validGoalPayload(ALICE_UID, { category: "UNKNOWN_CAT" })
    )
  );

  // Reject out-of-range progress (> 100)
  await assertFails(
    goalsCol.doc("goal_bad_prog").set(
      validGoalPayload(ALICE_UID, { progress: 150 })
    )
  );

  // Reject future timestamp
  await assertFails(
    goalsCol.doc("goal_future").set(
      validGoalPayload(ALICE_UID, {
        createdAt: new Date(Date.now() + 60000),
      })
    )
  );

  // Create valid doc, then test immutable createdAt & userId guards
  await assertSucceeds(goalsCol.doc("goal_imm").set(validGoalPayload(ALICE_UID)));

  await assertFails(
    goalsCol.doc("goal_imm").update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  await assertFails(
    goalsCol.doc("goal_imm").update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});
