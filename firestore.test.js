const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const DEV_A = "dz_device_alpha_123";
const DEV_B = "dz_device_bravo_456";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Player profile create, partial update, and invalid ghost-field rejection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    db.collection("players").doc(DEV_A).set({
      deviceId: DEV_A,
      pseudo: "Lion_Douala",
      friendCode: "DZ-4829-XY",
      coins: 500,
      diamonds: 20,
      level: 1,
      xp: 0,
      kills: 0,
      wins: 0,
      matchesPlayed: 0,
      lives: 10,
      lastLifeEpochMs: Date.now(),
      gender: "MALE",
      skinToneIndex: 2,
      faceStyleIndex: 0,
      hairStyleIndex: 1,
      equippedOutfitId: "outfit_starter",
      equippedBagId: "bag_starter",
      equippedEmoteId: "emote_victory",
      ownedSkinIds: ["outfit_starter", "bag_starter", "emote_victory"],
      ownedWeaponIds: ["pistol", "ak47"],
      weaponLevels: { pistol: 1, ak47: 1 },
      battlePassXp: 0,
      claimedPassTiers: [],
      claimedMailIds: [],
      clanName: "",
      consentAccepted: true,
      personalizedAdsConsent: true,
      online: true,
      country: "Cameroun",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    db.collection("players").doc(DEV_A).update({
      coins: 650,
      kills: 3,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field rejected
  await assertFails(
    db.collection("players").doc(DEV_A).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable friendCode mutation rejected
  await assertFails(
    db.collection("players").doc(DEV_A).update({
      friendCode: "DZ-9999-ZZ",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Friend code lookup and mutual friend link", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    db.collection("friend_codes").doc("DZ-4829-XY").set({
      code: "DZ-4829-XY",
      deviceId: DEV_A,
      pseudo: "Lion_Douala",
      createdAt: now,
    })
  );

  // Listing all friend codes is blocked
  await assertFails(db.collection("friend_codes").get());

  await assertSucceeds(
    db.collection("players").doc(DEV_B).collection("friends").doc(DEV_A).set({
      friendDeviceId: DEV_A,
      pseudo: "Lion_Douala",
      friendCode: "DZ-4829-XY",
      online: true,
      createdAt: now,
    })
  );
});

test("Support reports are write-only", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    db.collection("support_reports").doc("rep_001").set({
      reporterDeviceId: DEV_A,
      reportedPseudo: "Cheater237",
      reason: "Triche / Hack",
      description: "Vitesse anormale à Akwa",
      createdAt: now,
    })
  );

  await assertFails(db.collection("support_reports").doc("rep_001").get());
});
