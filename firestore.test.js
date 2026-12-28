import { test, before, after, beforeEach } from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import crypto from "node:crypto";
import {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} from "@firebase/rules-unit-testing";

const PROJECT_ID = "gen-lang-client-0609155493";
const DATABASE_ID = "ai-studio-android-bf133f82-6dc3-421f-9426-0e7c1ca28691";

const hostAndPort = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const EMULATOR_HOST = hostAndPort[0];
const EMULATOR_PORT = Number(hostAndPort[1]);

const VALID_HASH = crypto.createHash("sha256").update("motorista1:senha123").digest("hex");
const OTHER_HASH = crypto.createHash("sha256").update("motorista2:outrasenha").digest("hex");

let testEnv;

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      host: EMULATOR_HOST,
      port: EMULATOR_PORT,
      database: DATABASE_ID,
      rules: fs.readFileSync("./firestore.rules", "utf8"),
    },
  });
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

after(async () => {
  await testEnv.cleanup();
});

function dbFor(uid) {
  return uid
    ? testEnv.authenticatedContext(uid).firestore(DATABASE_ID)
    : testEnv.unauthenticatedContext().firestore(DATABASE_ID);
}

test("unauthenticated users cannot read or write snapshots or shared vehicles", async () => {
  const unauth = dbFor(null);
  await assertFails(unauth.collection("users/u1/fleetSnapshots").doc("snap1").get());
  await assertFails(unauth.collection("users/u1/fleetSnapshots").doc("snap1").set({
    ownerUid: "u1",
    accountMode: "company",
    payloadJson: "{}",
    createdAt: new Date(),
    updatedAt: new Date(),
  }));
  await assertFails(unauth.collection("sharedVehicles").doc(VALID_HASH).get());
});

test("owner can create, read, list, update, and delete own fleetSnapshot", async () => {
  const u1 = dbFor("u1");
  const ref = u1.collection("users/u1/fleetSnapshots").doc("latest");
  const now = new Date();
  await assertSucceeds(ref.set({
    ownerUid: "u1",
    accountMode: "company",
    appLogin: "frota_admin",
    payloadJson: '{"trucks":[]}',
    summaryText: "1 caminhao",
    createdAt: now,
    updatedAt: now,
  }));
  await assertSucceeds(ref.get());
  await assertSucceeds(u1.collection("users/u1/fleetSnapshots").get());
  await assertSucceeds(ref.update({
    summaryText: "2 caminhoes",
    updatedAt: new Date(),
  }));
  await assertSucceeds(ref.delete());
});

test("another user cannot access or forge fleetSnapshot under someone else's uid", async () => {
  const u1 = dbFor("u1");
  const u2 = dbFor("u2");
  const now = new Date();
  await assertSucceeds(u1.collection("users/u1/fleetSnapshots").doc("latest").set({
    ownerUid: "u1",
    accountMode: "trucker",
    payloadJson: "{}",
    createdAt: now,
    updatedAt: now,
  }));
  await assertFails(u2.collection("users/u1/fleetSnapshots").doc("latest").get());
  await assertFails(u2.collection("users/u1/fleetSnapshots").get());
  await assertFails(u2.collection("users/u1/fleetSnapshots").doc("evil").set({
    ownerUid: "u2",
    accountMode: "trucker",
    payloadJson: "{}",
    createdAt: now,
    updatedAt: now,
  }));
  // Mismatched ownerUid inside own path fails
  await assertFails(u2.collection("users/u2/fleetSnapshots").doc("spoof").set({
    ownerUid: "u1",
    accountMode: "trucker",
    payloadJson: "{}",
    createdAt: now,
    updatedAt: now,
  }));
});

test("fleetSnapshot rejects invalid accountMode or missing required fields", async () => {
  const u1 = dbFor("u1");
  const now = new Date();
  await assertFails(u1.collection("users/u1/fleetSnapshots").doc("bad1").set({
    ownerUid: "u1",
    accountMode: "admin",
    payloadJson: "{}",
    createdAt: now,
    updatedAt: now,
  }));
  await assertFails(u1.collection("users/u1/fleetSnapshots").doc("bad2").set({
    ownerUid: "u1",
    accountMode: "company",
    extraField: "nope",
    payloadJson: "{}",
    createdAt: now,
    updatedAt: now,
  }));
});

test("company creates sharedVehicle; driver joins with matching shareId; outsider cannot list or overwrite", async () => {
  const company = dbFor("company1");
  const driver = dbFor("driver1");
  const outsider = dbFor("outsider");
  const now = new Date();

  const sharedRefCompany = company.collection("sharedVehicles").doc(VALID_HASH);
  await assertSucceeds(sharedRefCompany.set({
    ownerUid: "company1",
    memberUids: ["company1"],
    plate: "ABC1D23",
    model: "Volvo FH 540",
    axleCount: 3,
    driverLogin: "motorista1",
    accessCodeHash: VALID_HASH,
    truckPayloadJson: '{"plate":"ABC1D23"}',
    companyName: "Transportes Silva",
    createdAt: now,
    updatedAt: now,
  }));

  // Company can query its own sharedVehicles
  await assertSucceeds(
    company.collection("sharedVehicles").where("ownerUid", "==", "company1").get()
  );

  // Outsider cannot list all sharedVehicles or read wrong id
  await assertFails(outsider.collection("sharedVehicles").get());
  await assertFails(outsider.collection("sharedVehicles").doc(OTHER_HASH).get());

  // Driver who knows the exact shareId (derived from credentials) can get it
  const sharedRefDriver = driver.collection("sharedVehicles").doc(VALID_HASH);
  await assertSucceeds(sharedRefDriver.get());

  // Driver cannot overwrite truck payload before joining
  await assertFails(sharedRefDriver.update({
    truckPayloadJson: '{"hacked":true}',
    updatedAt: new Date(),
  }));

  // Driver atomically joins memberUids only
  await assertSucceeds(sharedRefDriver.update({
    memberUids: ["company1", "driver1"],
    updatedAt: new Date(),
  }));

  // Once joined, driver can list their assigned vehicles and update truckPayloadJson
  await assertSucceeds(
    driver.collection("sharedVehicles").where("memberUids", "array-contains", "driver1").get()
  );
  await assertSucceeds(sharedRefDriver.update({
    truckPayloadJson: '{"plate":"ABC1D23","odometer":125400}',
    updatedAt: new Date(),
  }));

  // Driver still cannot change ownerUid, plate, or delete the company's vehicle
  await assertFails(sharedRefDriver.update({
    ownerUid: "driver1",
    updatedAt: new Date(),
  }));
  await assertFails(sharedRefDriver.update({
    plate: "ZZZ9Z99",
    updatedAt: new Date(),
  }));
  await assertFails(sharedRefDriver.delete());

  // Driver stores link privately under /users/driver1/vehicleLinks
  await assertSucceeds(driver.collection("users/driver1/vehicleLinks").doc("link1").set({
    ownerUid: "driver1",
    shareId: VALID_HASH,
    plate: "ABC1D23",
    driverLogin: "motorista1",
    createdAt: new Date(),
    updatedAt: new Date(),
  }));
  await assertFails(outsider.collection("users/driver1/vehicleLinks").doc("link1").get());

  // Company owner can delete the shared vehicle
  await assertSucceeds(sharedRefCompany.delete());
});

test("sharedVehicle with mismatched shareId cannot be read or joined by non-member", async () => {
  const company = dbFor("company1");
  const driver = dbFor("driver1");
  const now = new Date();
  const ref = company.collection("sharedVehicles").doc("manual-id-1");
  await assertSucceeds(ref.set({
    ownerUid: "company1",
    memberUids: ["company1"],
    plate: "DEF4G56",
    driverLogin: "mot2",
    accessCodeHash: OTHER_HASH,
    truckPayloadJson: "{}",
    createdAt: now,
    updatedAt: now,
  }));
  await assertFails(driver.collection("sharedVehicles").doc("manual-id-1").get());
});
