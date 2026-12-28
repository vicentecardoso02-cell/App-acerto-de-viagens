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

test("Unauthenticated user cannot read or write profiles or records", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      accountMode: "driver",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("records").get()
  );
});

test("Owner can create, read, and partially update profile; invalid modes/extra fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      company: "Trans Alice",
      defaultPlate: "ABC-1D23",
      accountMode: "company",
      language: "pt",
      telemetryEnabled: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      language: "en",
      accountMode: "driver",
      updatedAt: updated,
    })
  );

  // Reject list on users collection
  await assertFails(aliceDb.collection("users").get());

  // Reject invalid accountMode
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      accountMode: "admin",
      updatedAt: updated,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      company: "Future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: updated,
      updatedAt: updated,
    })
  );

  // Reject shadow/ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: updated,
    })
  );
});

test("Cross-user access to profile and records is strictly denied", async () => {
  const past = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      email: "bob@example.com",
      accountMode: "driver",
      createdAt: past,
      updatedAt: past,
    });
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("records")
      .doc("truck_1")
      .set({
        userId: BOB_UID,
        entityType: "truck",
        localId: 1,
        payload: { name: "FH 540", plate: "BOB-1234" },
        createdAt: past,
        updatedAt: past,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("records").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("records")
      .doc("truck_1")
      .get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("records")
      .doc("truck_1")
      .update({ payload: { name: "Hijacked" }, updatedAt: past })
  );
});

test("Owner can CRUD synced records matching Kotlin payload and list empty subcollection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  // Empty list query succeeds (wildcard ownership)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("records").get()
  );

  // Create truck record (NO `id` field inside document)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("records")
      .doc("truck_1")
      .set({
        userId: ALICE_UID,
        entityType: "truck",
        localId: 1,
        payload: {
          name: "FH 540",
          plate: "ABC-1D23",
          brand: "Volvo",
          year: 2024,
          currentOdometerKm: 120000,
        },
        createdAt: created,
        updatedAt: created,
      })
  );

  // Partial update only touches payload & updatedAt
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("records")
      .doc("truck_1")
      .update({
        payload: {
          name: "FH 540 Globetrotter",
          plate: "ABC-1D23",
          brand: "Volvo",
          year: 2024,
          currentOdometerKm: 121500,
        },
        updatedAt: updated,
      })
  );

  // Reject invalid entityType
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("records")
      .doc("bad_1")
      .set({
        userId: ALICE_UID,
        entityType: "unknown_type",
        localId: 1,
        payload: {},
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject immutable entityType change
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("records")
      .doc("truck_1")
      .update({
        entityType: "expense",
        updatedAt: updated,
      })
  );

  // Reject extra `id` field on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("records")
      .doc("expense_2")
      .set({
        id: "expense_2",
        userId: ALICE_UID,
        entityType: "expense",
        localId: 2,
        payload: { amount: 100 },
        createdAt: created,
        updatedAt: created,
      })
  );

  // Delete succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("records")
      .doc("truck_1")
      .delete()
  );
});
