const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_rohit";
const ADMIN_EMAIL = "rohitprajspati4@gmail.com";
const ALICE_UID = "alice_student_1";
const ALICE_EMAIL = "alice@example.com";
const BOB_UID = "bob_student_2";
const BOB_EMAIL = "bob@example.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowPast() {
  return new Date(Date.now() - 2000);
}

function nowFuture() {
  return new Date(Date.now() + 60_000);
}

function adminDb() {
  return testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
}

function spoofedAdminDb() {
  return testEnv
    .authenticatedContext("spoof_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();
}

function studentDb(uid, email) {
  return testEnv
    .authenticatedContext(uid, {
      email,
      email_verified: true,
    })
    .firestore();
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are denied across all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("config").doc("library").get());
  await assertFails(db.collection("seats").get());
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("payments").get());
  await assertFails(db.collection("notices").get());
  await assertFails(db.collection("attendance_logs").get());
});

test("Email spoofing attack against bootstrapped admin is strictly denied", async () => {
  const db = spoofedAdminDb();
  const ts = nowPast();
  await assertFails(
    db.collection("config").doc("library").set({
      libraryName: "Shree Bake Bihari Library",
      openTime: "6:00 AM",
      closeTime: "10:00 PM",
      upiId: "9926229607@ybl",
      monthlyFee: 500,
      studentSequence: 0,
      updatedAt: ts,
    })
  );
  await assertFails(db.collection("users").get());

  // Previous admin email no longer holds bootstrapped admin access
  const oldAdminDb = studentDb("old_admin_uid", "krishnarajawat215@gmail.com");
  await assertFails(
    oldAdminDb.collection("config").doc("library").set({
      libraryName: "Shree Bake Bihari Library",
      openTime: "6:00 AM",
      closeTime: "10:00 PM",
      upiId: "9926229607@ybl",
      monthlyFee: 500,
      studentSequence: 0,
      updatedAt: ts,
    })
  );
  await assertFails(oldAdminDb.collection("users").get());
});

test("Bootstrapped Admin can configure library, post notices, and manage students", async () => {
  const db = adminDb();
  const ts = nowPast();

  await assertSucceeds(
    db.collection("config").doc("library").set({
      libraryName: "Shree Bake Bihari Library",
      openTime: "6:00 AM",
      closeTime: "10:00 PM",
      upiId: "9926229607@ybl",
      monthlyFee: 500,
      studentSequence: 1,
      updatedAt: ts,
    })
  );

  // Notice create + pin toggle
  await assertSucceeds(
    db.collection("notices").doc("ntc_1").set({
      title: "Welcome Students",
      message: "Maintain silence inside study zones.",
      category: "General",
      pinned: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    db.collection("notices").doc("ntc_1").update({
      pinned: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Student cannot post or modify notices
  const alice = studentDb(ALICE_UID, ALICE_EMAIL);
  await assertSucceeds(alice.collection("notices").get());
  await assertFails(
    alice.collection("notices").doc("ntc_bad").set({
      title: "Fake Notice",
      message: "Should fail",
      category: "General",
      pinned: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Student profile isolation, self-registration, and anti-escalation rules", async () => {
  const alice = studentDb(ALICE_UID, ALICE_EMAIL);
  const bob = studentDb(BOB_UID, BOB_EMAIL);
  const ts = nowPast();

  // Valid self-registration (no @DocumentId `id`, role=student, active=true, discount=0)
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      email: ALICE_EMAIL,
      studentId: "SBLALIC",
      name: "Alice Sharma",
      phone: "9876543210",
      exam: "SSC CGL",
      discount: 0,
      active: true,
      role: "student",
      locationStatus: "Inactive",
      locationError: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice can read own profile and update allowed fields (location + exam)
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      locationStatus: "Active",
      lastDistanceMeters: 24,
      locationError: "",
      lastLocationAtMillis: Date.now() - 1000,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice CANNOT escalate role, discount, or active flag
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      discount: 500,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow update with ghost field rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob CANNOT read Alice's PII or list all students
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").get());

  // Admin CAN list all students and edit discount
  const admin = adminDb();
  await assertSucceeds(admin.collection("users").get());
  await assertSucceeds(
    admin.collection("users").doc(ALICE_UID).update({
      discount: 100,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Future timestamp rejected
  await assertFails(
    bob.collection("users").doc(BOB_UID).set({
      uid: BOB_UID,
      email: BOB_EMAIL,
      studentId: "SBLBOB1",
      name: "Bob Verma",
      phone: "9999999999",
      discount: 0,
      active: true,
      role: "student",
      locationStatus: "Inactive",
      createdAt: nowFuture(),
      updatedAt: nowFuture(),
    })
  );
});

test("80-seat non-PII floor plan prevents double booking and seat hijacking", async () => {
  const alice = studentDb(ALICE_UID, ALICE_EMAIL);
  const bob = studentDb(BOB_UID, BOB_EMAIL);
  const ts = nowPast();

  // Alice claims free Seat #12 (create)
  await assertSucceeds(
    alice.collection("seats").doc("12").set({
      seatNumber: 12,
      occupied: true,
      ownerUid: ALICE_UID,
      inside: false,
      updatedAt: ts,
    })
  );

  // Bob can read seats (no PII) but CANNOT hijack Alice's Seat #12
  await assertSucceeds(bob.collection("seats").get());
  await assertFails(
    bob.collection("seats").doc("12").update({
      occupied: true,
      ownerUid: BOB_UID,
      inside: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice can toggle her own inside indicator on Seat #12
  await assertSucceeds(
    alice.collection("seats").doc("12").update({
      inside: true,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Alice releases Seat #12
  await assertSucceeds(
    alice.collection("seats").doc("12").update({
      occupied: false,
      ownerUid: "",
      inside: false,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Now Bob can claim free Seat #12
  await assertSucceeds(
    bob.collection("seats").doc("12").update({
      occupied: true,
      ownerUid: BOB_UID,
      inside: false,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Payments: student can submit Pending only; only Admin can Approve; queries stay isolated", async () => {
  const alice = studentDb(ALICE_UID, ALICE_EMAIL);
  const bob = studentDb(BOB_UID, BOB_EMAIL);
  const admin = adminDb();
  const ts = nowPast();

  // Student submits Pending payment
  await assertSucceeds(
    alice.collection("payments").doc("pay_1").set({
      userId: ALICE_UID,
      studentId: "SBLALIC",
      studentName: "Alice Sharma",
      amount: 500,
      reference: "UTR123456789",
      note: "Paid via PhonePe",
      status: "Pending",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student CANNOT self-approve payment
  await assertFails(
    alice.collection("payments").doc("pay_bad").set({
      userId: ALICE_UID,
      studentId: "SBLALIC",
      studentName: "Alice Sharma",
      amount: 500,
      reference: "UTR999999999",
      status: "Approved",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    alice.collection("payments").doc("pay_1").update({
      status: "Approved",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Scoped query works for owner; unfiltered query fails for student
  await assertSucceeds(
    alice.collection("payments").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(alice.collection("payments").get());
  await assertFails(bob.collection("payments").doc("pay_1").get());

  // Admin can list all and approve
  await assertSucceeds(admin.collection("payments").get());
  await assertSucceeds(
    admin.collection("payments").doc("pay_1").update({
      status: "Approved",
      reviewedAt: new Date(Date.now() - 400),
      updatedAt: new Date(Date.now() - 400),
    })
  );
});

test("Attendance logs are append-only and isolated by userId", async () => {
  const alice = studentDb(ALICE_UID, ALICE_EMAIL);
  const bob = studentDb(BOB_UID, BOB_EMAIL);
  const admin = adminDb();
  const ts = nowPast();

  await assertSucceeds(
    alice.collection("attendance_logs").doc("att_1").set({
      userId: ALICE_UID,
      studentId: "SBLALIC",
      studentName: "Alice Sharma",
      status: "Active",
      distanceMeters: 15,
      source: "GPS",
      createdAt: ts,
    })
  );

  // Logs are immutable
  await assertFails(
    alice.collection("attendance_logs").doc("att_1").update({
      status: "Inactive",
    })
  );

  // Scoped query succeeds; Bob cannot read Alice's log
  await assertSucceeds(
    alice.collection("attendance_logs").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(bob.collection("attendance_logs").doc("att_1").get());
  await assertSucceeds(admin.collection("attendance_logs").get());
});

test("Global GPS distances (e.g. 12,500 km from emulator/travel) are accepted; negative distances rejected", async () => {
  const alice = studentDb(ALICE_UID, ALICE_EMAIL);
  const ts = nowPast();

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      email: ALICE_EMAIL,
      studentId: "SBLALIC",
      name: "Alice Sharma",
      phone: "9876543210",
      discount: 0,
      active: true,
      role: "student",
      locationStatus: "Inactive",
      locationError: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid intercontinental distance (e.g., Mountain View emulator -> Bhind, India ~12,500,000m)
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      locationStatus: "Inactive",
      lastDistanceMeters: 12500000,
      locationError: "",
      lastLocationAtMillis: Date.now() - 500,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(
    alice.collection("attendance_logs").doc("att_far").set({
      userId: ALICE_UID,
      studentId: "SBLALIC",
      studentName: "Alice Sharma",
      status: "Inactive",
      distanceMeters: 12500000,
      source: "GPS",
      createdAt: ts,
    })
  );

  // Negative distance rejected
  await assertFails(
    alice.collection("attendance_logs").doc("att_neg").set({
      userId: ALICE_UID,
      studentId: "SBLALIC",
      studentName: "Alice Sharma",
      status: "Inactive",
      distanceMeters: -50,
      source: "GPS",
      createdAt: ts,
    })
  );
});

test("Location-only update succeeds on legacy/incomplete student doc while blocking escalation and invalid values", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      email: ALICE_EMAIL,
      role: "student",
      active: true,
      name: "A", // legacy short name
      locationStatus: "Inactive",
      lastDistanceMeters: 500,
    });
  });

  const alice = studentDb(ALICE_UID, ALICE_EMAIL);
  const bob = studentDb(BOB_UID, BOB_EMAIL);

  // Narrow location-only update succeeds even when unrelated legacy fields are missing/short
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      locationStatus: "Active",
      lastDistanceMeters: 12,
      locationError: "",
      lastLocationAtMillis: Date.now() - 500,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Location update with deleteField also succeeds
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      locationStatus: "Inactive",
      lastDistanceMeters: null,
      locationError: "GPS timed out. Move near an open window and tap Refresh.",
      lastLocationAtMillis: Date.now() - 300,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Student CANNOT touch privileged fields alongside location update
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      locationStatus: "Active",
      role: "admin",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      locationStatus: "Active",
      discount: 1000,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Invalid locationStatus or negative distance rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      locationStatus: "Unknown",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      locationStatus: "Inactive",
      lastDistanceMeters: -10,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Other students cannot update Alice's location
  await assertFails(
    bob.collection("users").doc(ALICE_UID).update({
      locationStatus: "Active",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});


