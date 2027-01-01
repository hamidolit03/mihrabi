const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("worship_logs").get());
  await assertFails(unauthDb.collection("khatm_groups").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Unauth",
      language: "ar",
      calcMethod: "UMM_AL_QURA",
      asrMethod: "SHAFI",
      hijriOffset: 0,
      totalTasbih: 0,
      qadaFastingRemaining: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("UserProfile: owner create, partial update, cross-user denial, and shadow-field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "أحمد",
      language: "ar",
      calcMethod: "UMM_AL_QURA",
      asrMethod: "SHAFI",
      hijriOffset: 0,
      totalTasbih: 99,
      qadaFastingRemaining: 2,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalTasbih: 132,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt cannot change
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot read or modify Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("WorshipLogs: owner CRUD and subcollection list succeed; cross-user fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("worship_logs").doc("2026-12-27").set({
      userId: ALICE_UID,
      dateKey: "2026-12-27",
      fajrStatus: "MOSQUE",
      dhuhrStatus: "ON_TIME",
      asrStatus: "ON_TIME",
      maghribStatus: "NONE",
      ishaStatus: "NONE",
      witrDone: false,
      duhaDone: true,
      qiyamDone: false,
      fastingDone: false,
      taraweehDone: false,
      tasbihCount: 33,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("worship_logs").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("worship_logs").doc("2026-12-27").update({
      maghribStatus: "MOSQUE",
      tasbihCount: 66,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("worship_logs").get()
  );
});

test("QuranBookmarks & CustomAdhkar: optional note omission and owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quran_bookmarks").doc("bm_1_1").set({
      userId: ALICE_UID,
      surahNumber: 1,
      surahName: "الفاتحة",
      ayahNumber: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_adhkar").doc("dhikr_1").set({
      userId: ALICE_UID,
      title: "دعاء خاص",
      arabicText: "اللهم بارك لنا في أوقاتنا",
      targetCount: 33,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_adhkar").doc("dhikr_2").set({
      userId: ALICE_UID,
      title: "مستقبل",
      arabicText: "سبحان الله",
      targetCount: 33,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("quran_bookmarks").get()
  );
});

test("KhatmGroups: filtered query, member join, progress update, and terminal state lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("khatm_groups").doc("khatm_ramadan").set({
      ownerId: ALICE_UID,
      title: "ختمة العائلة",
      description: "ختمة مباركة للقرآن الكريم",
      inviteCode: "RAMADAN1",
      memberUids: [ALICE_UID],
      completedJuz: [1],
      status: "ACTIVE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Filtered member query succeeds; unfiltered query fails
  await assertSucceeds(
    aliceDb.collection("khatm_groups").where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("khatm_groups").get());

  // Bob cannot read before joining
  await assertFails(bobDb.collection("khatm_groups").doc("khatm_ramadan").get());

  // Bob joins active group by ID
  await assertSucceeds(
    bobDb.collection("khatm_groups").doc("khatm_ramadan").update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Now Bob can read and update completedJuz
  await assertSucceeds(bobDb.collection("khatm_groups").doc("khatm_ramadan").get());
  await assertSucceeds(
    bobDb.collection("khatm_groups").doc("khatm_ramadan").update({
      completedJuz: [1, 2],
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state COMPLETED locks all subsequent updates
  await assertFails(
    aliceDb.collection("khatm_groups").doc("khatm_ramadan").update({
      completedJuz: [1, 2, 3],
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
