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

test("Unauthenticated user: denied across users, chapter_progress, and leaderboard", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("chapter_progress").get());
  await assertFails(unauthDb.collection("leaderboard").where("publicEntry", "==", true).get());
  await assertFails(
    unauthDb.collection("leaderboard").doc(`${ALICE_UID}_INVESTIGATOR`).set({
      userId: ALICE_UID,
      playerName: "Ghost",
      difficulty: "INVESTIGATOR",
      totalTimeSeconds: 120,
      chaptersCompleted: 1,
      hintsUsed: 0,
      publicEntry: true,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("UserProfile: owner create and partial update succeed; cross-user and ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Lady Lenore",
      selectedDifficulty: "INVESTIGATOR",
      totalStars: 3,
      completedChaptersCount: 1,
      totalBestTimeSeconds: 95,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedDifficulty: "NIGHTMARE",
      totalStars: 6,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / immutable createdAt mutation / cross-user access
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hijacked", updatedAt: new Date(Date.now() - 500) }));
});

test("ChapterProgress: owner create, partial update, and list succeed; cross-user and invalid bounds fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapter_progress").doc("ch1_INVESTIGATOR").set({
      userId: ALICE_UID,
      chapterId: 1,
      difficulty: "INVESTIGATOR",
      unlocked: true,
      completed: true,
      bestTimeSeconds: 84,
      hintsUsed: 1,
      stars: 2,
      createdAt: created,
      updatedAt: created,
    })
  );

  // List own subcollection succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapter_progress").get()
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapter_progress").doc("ch1_INVESTIGATOR").update({
      bestTimeSeconds: 62,
      hintsUsed: 0,
      stars: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject @DocumentId "id" injection or invalid chapterId or cross-user read
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapter_progress").doc("ch2_INVESTIGATOR").set({
      id: "ch2_INVESTIGATOR",
      userId: ALICE_UID,
      chapterId: 2,
      difficulty: "INVESTIGATOR",
      unlocked: true,
      completed: false,
      bestTimeSeconds: 0,
      hintsUsed: 0,
      stars: 0,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapter_progress").doc("ch9_INVESTIGATOR").set({
      userId: ALICE_UID,
      chapterId: 9,
      difficulty: "INVESTIGATOR",
      unlocked: true,
      completed: false,
      bestTimeSeconds: 0,
      hintsUsed: 0,
      stars: 0,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("chapter_progress").get());
});

test("Leaderboard: owner writes own entry, signed-in filtered query succeeds, unfiltered query and cross-user tamper fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(`${ALICE_UID}_INVESTIGATOR`).set({
      userId: ALICE_UID,
      playerName: "Edgar Poe",
      difficulty: "INVESTIGATOR",
      totalTimeSeconds: 185,
      chaptersCompleted: 2,
      hintsUsed: 1,
      publicEntry: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner partial update succeeds
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(`${ALICE_UID}_INVESTIGATOR`).update({
      totalTimeSeconds: 165,
      chaptersCompleted: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob can query public leaderboard entries with whereEqualTo("publicEntry", true)
  await assertSucceeds(
    bobDb.collection("leaderboard").where("publicEntry", "==", true).get()
  );

  // Unfiltered leaderboard query MUST fail
  await assertFails(bobDb.collection("leaderboard").get());

  // Bob cannot overwrite Alice's leaderboard entry or forge Alice's entryId
  await assertFails(
    bobDb.collection("leaderboard").doc(`${ALICE_UID}_INVESTIGATOR`).update({
      totalTimeSeconds: 10,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("leaderboard").doc("custom_spoof_id").set({
      userId: BOB_UID,
      playerName: "Spoofer",
      difficulty: "INVESTIGATOR",
      totalTimeSeconds: 10,
      chaptersCompleted: 5,
      hintsUsed: 0,
      publicEntry: true,
      createdAt: created,
      updatedAt: created,
    })
  );
});
