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

test("Unauthenticated user: cannot read or write user transactions or arbitrary docs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertFails(unauthDb.collection("public").doc("any").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set({ hack: true }));
});

test("Authenticated user (Alice): cannot write directly to root user document or access Bob's data", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(BOB_UID).collection("transactions").doc("tx1").set({
      type: "IN",
      amount: 500,
      category: "খাবার বিক্রয়",
      paymentMethod: "CASH",
      dateString: "2026-11-03",
      timestamp: Date.now(),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).set({ role: "admin" }));
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("transactions").doc("tx1").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("transactions").doc("tx1").delete());
});

test("Authenticated user (Alice): can create, list, update, and delete own transaction with paymentMethod", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const txRef = aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx1");

  await assertSucceeds(
    txRef.set({
      type: "IN",
      amount: 350,
      category: "দুপুরের খাবার",
      paymentMethod: "BKASH",
      dateString: "2026-11-03",
      timestamp: Date.now(),
      note: "ক্যাশ বিক্রয়",
    })
  );
  await assertSucceeds(txRef.get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertSucceeds(txRef.update({ amount: 450, paymentMethod: "NAGAD" }));
  await assertSucceeds(txRef.delete());
});

test("Authenticated user (Alice): can create/read/delete profile, customer, staff, and supplier", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const userRoot = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(
    userRoot.collection("user_profile").doc("profile").set({
      email: "alice@example.com",
      hotelName: "রুচিবিলাস হোটেল & রেস্টুরেন্ট",
    })
  );

  await assertSucceeds(
    userRoot.collection("customers").doc("cust_1").set({
      name: "করিম ভাই",
      phone: "01712345678",
      address: "বাজার রোড",
      totalDue: 500,
    })
  );

  await assertSucceeds(
    userRoot.collection("staff").doc("staff_1").set({
      name: "রহিম",
      role: "বাবুর্চি",
      monthlySalary: 15000,
      totalAdvanceTaken: 2000,
      phone: "01812345678",
    })
  );

  await assertSucceeds(
    userRoot.collection("suppliers").doc("supp_1").set({
      name: "বিসমিল্লাহ স্টোর",
      category: "চাল ও ডাল",
      totalPayable: 3500,
      phone: "01912345678",
      address: "বড় বাজার",
    })
  );

  await assertSucceeds(userRoot.collection("customers").doc("cust_1").delete());
  await assertSucceeds(userRoot.collection("staff").doc("staff_1").delete());
  await assertSucceeds(userRoot.collection("suppliers").doc("supp_1").delete());
});

test("Validation rejects negative amounts, invalid paymentMethod, ghost fields, and invalid doc IDs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const txCol = aliceDb.collection("users").doc(ALICE_UID).collection("transactions");

  await assertFails(
    txCol.doc("tx_bad_amount").set({
      type: "IN",
      amount: -50,
      category: "ভুল লেনদেন",
      dateString: "2026-11-03",
      timestamp: Date.now(),
    })
  );

  await assertFails(
    txCol.doc("tx_bad_method").set({
      type: "IN",
      amount: 100,
      category: "নাস্তা",
      paymentMethod: "CRYPTO",
      dateString: "2026-11-03",
      timestamp: Date.now(),
    })
  );

  await assertFails(
    txCol.doc("tx_ghost_field").set({
      type: "IN",
      amount: 100,
      category: "নাস্তা",
      dateString: "2026-11-03",
      timestamp: Date.now(),
      isAdmin: true,
    })
  );

  await assertFails(
    txCol.doc("bad id with spaces!").set({
      type: "IN",
      amount: 100,
      category: "নাস্তা",
      dateString: "2026-11-03",
      timestamp: Date.now(),
    })
  );
});
