const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_player_1";
const BOB_UID = "bob_player_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

function validProfilePayload(uid, ts) {
  return {
    userId: uid,
    displayName: "Slide Master",
    preferredLanguage: "ar",
    totalStars: 0,
    completedLevelsCount: 0,
    highestUnlockedLevel: 1,
    totalMovesPlayed: 0,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validLevelPayload(uid, levelNumber, ts) {
  return {
    userId: uid,
    levelNumber,
    bestMoves: 6,
    stars: 3,
    solveCount: 1,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users cannot read or write profiles or level progress", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, now))
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levelProgress")
      .get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levelProgress")
      .doc("level_1")
      .set(validLevelPayload(ALICE_UID, 1, now))
  );
});

test("Owner can create, read, and partially update their own UserProfile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Listing all users is forbidden even for authenticated users
  await assertFails(aliceDb.collection("users").get());

  // Partial update: language preference
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "en",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Partial update: aggregate stats sync
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalStars: 3,
      completedLevelsCount: 1,
      highestUnlockedLevel: 2,
      totalMovesPlayed: 6,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid language code
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "fr",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "ar",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Owner can create, list, and update their own LevelProgress subcollection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Empty subcollection list must succeed for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("levelProgress").get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levelProgress")
      .doc("level_1")
      .set(validLevelPayload(ALICE_UID, 1, created))
  );

  // Partial update on improved run
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levelProgress")
      .doc("level_1")
      .update({
        bestMoves: 4,
        stars: 3,
        solveCount: 2,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject redundant @DocumentId `id` field inside payload
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levelProgress")
      .doc("level_2")
      .set({
        id: "level_2",
        ...validLevelPayload(ALICE_UID, 2, created),
      })
  );

  // Reject out-of-bounds stars or levelNumber
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levelProgress")
      .doc("level_3")
      .set({
        ...validLevelPayload(ALICE_UID, 3, created),
        stars: 5,
      })
  );

  // Reject mutating immutable levelNumber
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levelProgress")
      .doc("level_1")
      .update({
        levelNumber: 2,
        updatedAt: new Date(Date.now() - 500),
      })
  );
});

test("Cross-user isolation prevents reading or writing another player's progress", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID, created));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("levelProgress")
      .doc("level_1")
      .set(validLevelPayload(BOB_UID, 1, created));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      totalStars: 72,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("levelProgress").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("levelProgress")
      .doc("level_1")
      .get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("levelProgress")
      .doc("level_2")
      .set(validLevelPayload(BOB_UID, 2, created))
  );
});
