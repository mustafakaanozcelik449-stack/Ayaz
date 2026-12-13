const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const assert = require("node:assert");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";
const EVE_UID = "eve_uid_003";
const ROOM_CODE = "KUS84A";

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

test("Unauthenticated user cannot read or write any co-op collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("coop_worlds").doc(ROOM_CODE).get());
  await assertFails(unauthDb.collection("coop_worlds").get());
  await assertFails(
    unauthDb.collection("coop_worlds").doc(ROOM_CODE).set({
      hostUid: ALICE_UID,
      hostName: "Alice",
      worldName: "Test World",
      cityId: "MERKEZ",
      memberUids: [ALICE_UID],
      roomOpen: true,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile: owner create, partial update, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      nickname: "KaptanKaan",
      shirtIndex: 2,
      wearingCap: true,
      wearingGlasses: false,
      lastRoomCode: ROOM_CODE,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      nickname: "KaptanMavi",
      shirtIndex: 4,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable createdAt cannot be overwritten
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Cross-user read/write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      nickname: "Hack",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp blocked
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      nickname: "BobPlayer",
      shirtIndex: 1,
      wearingCap: false,
      wearingGlasses: true,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Coop worlds: room code lookup, create, join, leave, and unfiltered list denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Non-existent room code check succeeds cleanly (returns exists == false, not PERMISSION_DENIED)
  await assertSucceeds(bobDb.collection("coop_worlds").doc(ROOM_CODE).get());

  // Invalid room code pattern rejected
  await assertFails(aliceDb.collection("coop_worlds").doc("bad").get());

  // Alice creates room with World Code KUS84A
  await assertSucceeds(
    aliceDb.collection("coop_worlds").doc(ROOM_CODE).set({
      hostUid: ALICE_UID,
      hostName: "Alice",
      worldName: "Alice Kus Dunyasi",
      cityId: "MERKEZ",
      memberUids: [ALICE_UID],
      roomOpen: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Unfiltered list on coop_worlds MUST fail
  await assertFails(bobDb.collection("coop_worlds").get());

  // Bob looks up the exact World Code and joins
  await assertSucceeds(bobDb.collection("coop_worlds").doc(ROOM_CODE).get());
  await assertSucceeds(
    bobDb.collection("coop_worlds").doc(ROOM_CODE).update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob's filtered query for joined rooms succeeds
  await assertSucceeds(
    bobDb.collection("coop_worlds").where("memberUids", "array-contains", BOB_UID).get()
  );

  // Non-host Bob cannot change roomOpen or worldName or kick Alice
  await assertFails(
    bobDb.collection("coop_worlds").doc(ROOM_CODE).update({
      worldName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("coop_worlds").doc(ROOM_CODE).update({
      memberUids: [BOB_UID],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Eve cannot add someone else or spoof memberUids
  await assertFails(
    eveDb.collection("coop_worlds").doc(ROOM_CODE).update({
      memberUids: [ALICE_UID, BOB_UID, "fake_uid_999"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob can leave room cleanly
  await assertSucceeds(
    bobDb.collection("coop_worlds").doc(ROOM_CODE).update({
      memberUids: [ALICE_UID],
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Room subcollections (players & messages): membership enforcement, queries, and ghost field denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("coop_worlds").doc(ROOM_CODE).set({
      hostUid: ALICE_UID,
      hostName: "Alice",
      worldName: "Sahil Kus Evi",
      cityId: "MERKEZ",
      memberUids: [ALICE_UID],
      roomOpen: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("coop_worlds").doc(ROOM_CODE).update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  const memberList = [ALICE_UID, BOB_UID];
  const playersRef = (db) => db.collection("coop_worlds").doc(ROOM_CODE).collection("players");
  const messagesRef = (db) => db.collection("coop_worlds").doc(ROOM_CODE).collection("messages");

  // Alice writes her 3D presence
  await assertSucceeds(
    playersRef(aliceDb).doc(ALICE_UID).set({
      userId: ALICE_UID,
      nickname: "Alice",
      cityId: "MERKEZ",
      zoneName: "SHOP",
      posX: 6.5,
      posY: 0.0,
      posZ: -3.5,
      yawDeg: 15.0,
      walkSpeed: 0.0,
      vehicleName: "NONE",
      shirtIndex: 0,
      wearingCap: true,
      wearingGlasses: false,
      memberUids: memberList,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice updates position + emote
  await assertSucceeds(
    playersRef(aliceDb).doc(ALICE_UID).update({
      posX: 9.25,
      posZ: -1.1,
      yawDeg: 90.0,
      walkSpeed: 1.0,
      emoteText: "Selam!",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Shadow update with ghost field rejected
  await assertFails(
    playersRef(aliceDb).doc(ALICE_UID).update({
      posX: 10.0,
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot overwrite Alice's presence
  await assertFails(
    playersRef(bobDb).doc(ALICE_UID).update({
      posX: 99.0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Eve (non-member) cannot write presence or query players/messages
  await assertFails(
    playersRef(eveDb).doc(EVE_UID).set({
      userId: EVE_UID,
      nickname: "Eve",
      cityId: "MERKEZ",
      zoneName: "SHOP",
      posX: 0,
      posY: 0,
      posZ: 0,
      yawDeg: 0,
      walkSpeed: 0,
      vehicleName: "NONE",
      shirtIndex: 1,
      wearingCap: false,
      wearingGlasses: false,
      memberUids: [ALICE_UID, BOB_UID, EVE_UID],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(playersRef(eveDb).where("memberUids", "array-contains", ALICE_UID).get());
  await assertFails(messagesRef(eveDb).where("memberUids", "array-contains", ALICE_UID).get());
  const eveFilteredSnap = await assertSucceeds(
    playersRef(eveDb).where("memberUids", "array-contains", EVE_UID).get()
  );
  assert.strictEqual(eveFilteredSnap.size, 0);

  // Filtered queries match Kotlin CoopRepository
  await assertSucceeds(playersRef(bobDb).where("memberUids", "array-contains", BOB_UID).get());
  await assertFails(playersRef(eveDb).get()); // Non-member unfiltered subcollection list fails

  // Messages & co-op gift
  await assertSucceeds(
    messagesRef(bobDb).doc("msg_1").set({
      senderUid: BOB_UID,
      senderName: "Bob",
      text: "Selam Alice, dukkanina geldim!",
      kind: "CHAT",
      giftGold: 0,
      memberUids: memberList,
      createdAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    messagesRef(aliceDb).doc("msg_2").set({
      senderUid: ALICE_UID,
      senderName: "Alice",
      text: "Hos geldin, +50 Altin hediye!",
      kind: "GIFT",
      targetUid: BOB_UID,
      giftGold: 50,
      memberUids: memberList,
      createdAt: new Date(Date.now() - 400),
    })
  );

  // Message immutability: update forbidden
  await assertFails(
    messagesRef(bobDb).doc("msg_1").update({
      text: "Edited",
    })
  );

  // Filtered messages query succeeds
  await assertSucceeds(messagesRef(aliceDb).where("memberUids", "array-contains", ALICE_UID).get());
});
