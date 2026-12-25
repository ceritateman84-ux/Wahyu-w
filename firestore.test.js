const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_wahyu_123";
const BOB_UID = "bob_other_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const pastTime = (offsetMs = 5000) => new Date(Date.now() - offsetMs);
const futureTime = (offsetMs = 60000) => new Date(Date.now() + offsetMs);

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

test("Unauthenticated users cannot read or write any user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("reports").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("reports").doc("rpt_1").set({
      userId: ALICE_UID,
      syncId: "rpt_1",
      reportTypeId: "legal_opinion",
      judul: "Unauthorized",
      praktisi: "advokat",
      konten: "Bad",
      sitasi: "",
      createdAtLocal: "2026-12-25 10:00",
      status: "FINAL",
      favorite: false,
      currentVersion: 1,
      createdAt: pastTime(),
      updatedAt: pastTime(),
    })
  );
});

test("User profile: owner create, partial update, immutable fields, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastTime(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Wahyu Pratama",
      email: "resexwahyu@gmail.com",
      firmName: "Firma Hukum Wahyu & Rekan",
      defaultPraktisi: "advokat",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Listing /users is forbidden
  await assertFails(aliceDb.collection("users").get());

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      firmName: "Wahyu Legal Atelier",
      updatedAt: pastTime(1000),
    })
  );

  // Cannot mutate userId or createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastTime(500),
      updatedAt: pastTime(500),
    })
  );

  // Cannot spoof extra ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastTime(500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      email: "bob@example.com",
      firmName: "Bob Law",
      defaultPraktisi: "notaris",
      createdAt: futureTime(),
      updatedAt: futureTime(),
    })
  );

  // Bob cannot read or modify Alice's PII profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      firmName: "Hijacked",
      updatedAt: pastTime(500),
    })
  );
});

test("Reports: Kotlin payload create, list, update, extra id rejection, and isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastTime(10000);
  const reportId = "rpt-uuid-001";

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reports").doc(reportId).set({
      userId: ALICE_UID,
      syncId: reportId,
      reportTypeId: "legal_opinion",
      judul: "Legal Opinion — PT Maju Jaya",
      praktisi: "advokat",
      konten: "Analisis hukum lengkap terkait wanprestasi kontrak.",
      sitasi: "Pasal 1243 KUHPerdata|Pasal 1320 KUHPerdata",
      klien: "PT Maju Jaya",
      nomorPerkara: "123/Pdt.G/2026/PN.Jkt.Pst",
      createdAtLocal: "2026-12-25 10:00",
      status: "FINAL",
      favorite: false,
      currentVersion: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Subcollection list succeeds for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reports").get()
  );

  // Partial favorite toggle succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reports").doc(reportId).update({
      favorite: true,
      updatedAt: pastTime(1000),
    })
  );

  // Reject @DocumentId `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("reports").doc("rpt_bad").set({
      id: "rpt_bad",
      userId: ALICE_UID,
      syncId: "rpt_bad",
      reportTypeId: "legal_opinion",
      judul: "Extra ID",
      praktisi: "advokat",
      konten: "Body",
      sitasi: "",
      createdAtLocal: "2026-12-25 10:00",
      status: "FINAL",
      favorite: false,
      currentVersion: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject oversized title
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("reports").doc("rpt_long").set({
      userId: ALICE_UID,
      syncId: "rpt_long",
      reportTypeId: "legal_opinion",
      judul: "A".repeat(301),
      praktisi: "advokat",
      konten: "Body",
      sitasi: "",
      createdAtLocal: "2026-12-25 10:00",
      status: "FINAL",
      favorite: false,
      currentVersion: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid praktisi enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("reports").doc("rpt_enum").set({
      userId: ALICE_UID,
      syncId: "rpt_enum",
      reportTypeId: "legal_opinion",
      judul: "Invalid Role",
      praktisi: "ADVOKAT",
      konten: "Body",
      sitasi: "",
      createdAtLocal: "2026-12-25 10:00",
      status: "FINAL",
      favorite: false,
      currentVersion: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob cannot read, list, update, or delete Alice's reports
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("reports").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("reports").doc(reportId).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("reports").doc(reportId).delete());

  // Owner can delete
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reports").doc(reportId).delete()
  );
});

test("Versions, prompts, reminders, and favorite templates enforce schema and owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastTime(10000);

  // Version
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("versions").doc("ver_1").set({
      userId: ALICE_UID,
      syncId: "ver_1",
      reportSyncId: "rpt-uuid-001",
      versi: 1,
      konten: "Konten versi 1",
      sitasi: "Pasal 1365 KUHPerdata",
      catatanRevisi: "Versi awal",
      createdAtLocal: "2026-12-25 10:00",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Prompt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("prompts").doc("prm_1").set({
      userId: ALICE_UID,
      syncId: "prm_1",
      reportTypeId: "legal_opinion",
      nama: "Standar Firma Wahyu",
      firma: "Firma Hukum Wahyu",
      promptTeks: "Gunakan struktur IRAC dan sertakan yurisprudensi MA.",
      defaultPrompt: true,
      createdAtLocal: "2026-12-25 10:00",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reminder
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reminders").doc("rem_1").set({
      userId: ALICE_UID,
      syncId: "rem_1",
      judul: "Sidang Mediasi Perdata",
      deskripsi: "Ruang Kusuma Atmadja",
      tanggal: "2026-12-30",
      waktu: "09:30",
      triggerAtMillis: Date.now() + 86400000,
      notificationId: 101,
      aktif: true,
      createdAtLocal: "2026-12-25 10:00",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Favorite template (templateId must match doc ID)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorite_templates").doc("tpl_somasi").set({
      userId: ALICE_UID,
      templateId: "tpl_somasi",
      addedAtLocal: "2026-12-25 10:00",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorite_templates").doc("tpl_other").set({
      userId: ALICE_UID,
      templateId: "tpl_mismatch",
      addedAtLocal: "2026-12-25 10:00",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Empty subcollection list works for owner (no resource.data reference)
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("reports").get()
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("versions").get()
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("prompts").get()
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("reminders").get()
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("favorite_templates").get()
  );

  // Cross-user read denied on all subcollections
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("versions").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("prompts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("reminders").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("favorite_templates").get());
});
