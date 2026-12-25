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

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function makeUserPayload(uid, name = "Aarav", handle = "aarav_poet") {
  const ts = pastDate(10000);
  return {
    userId: uid,
    visibility: "PUBLIC",
    displayName: name,
    handle,
    bio: "शायरी और সুরের সফর",
    postsCount: 0,
    followersCount: 0,
    followingCount: 0,
    createdAt: ts,
    updatedAt: ts,
  };
}

function makePostPayload(authorId, overrides = {}) {
  const ts = pastDate(10000);
  return {
    authorId,
    visibility: "PUBLIC",
    authorName: "Aarav",
    authorHandle: "aarav_poet",
    mediaType: "BACKDROP",
    backdropId: "monsoon",
    videoDurationMs: 0,
    poemText: "तेरी यादों की बारिश में\nआज भी भीग जाता हूँ",
    poemCredit: "Original",
    caption: "Monsoon nights",
    language: "HI",
    contentKind: "SHAYARI",
    fontKey: "KALAM",
    animationKey: "FADE_LINES",
    textColorKey: "GOLD",
    overlayStyleKey: "GLASS",
    textAlignKey: "CENTER",
    textPositionKey: "CENTER",
    moodTag: "BARISH",
    likesCount: 0,
    commentsCount: 0,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write profiles or posts", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("posts").where("visibility", "==", "PUBLIC").get()
  );
  await assertFails(
    unauthDb.collection("users").where("visibility", "==", "PUBLIC").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(makeUserPayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("posts").doc("post_1").set(makePostPayload(ALICE_UID))
  );
});

test("User profile create, update, shadow field denial, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(makeUserPayload(ALICE_UID))
  );

  // Reject ghost/extra field like email or isAdmin
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      ...makeUserPayload(BOB_UID, "Bob", "bob_verse"),
      email: "bob@example.com",
    })
  );

  // Reject @DocumentId `id` field
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      id: BOB_UID,
      ...makeUserPayload(BOB_UID, "Bob", "bob_verse"),
    })
  );

  // Owner bio update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "নতুন কবিতা ও গান",
      updatedAt: pastDate(1000),
    })
  );

  // Bob cannot edit Alice's bio
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      bio: "Hijacked bio",
      updatedAt: pastDate(1000),
    })
  );

  // Unfiltered user list fails
  await assertFails(aliceDb.collection("users").get());
  // Filtered Kotlin query succeeds
  await assertSucceeds(
    aliceDb.collection("users").where("visibility", "==", "PUBLIC").get()
  );
});

test("Posts CRUD, validation, visibility filter, and cross-user protection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("posts").doc("post_1").set(makePostPayload(ALICE_UID))
  );

  // Reject invalid font or future timestamp
  await assertFails(
    aliceDb
      .collection("posts")
      .doc("post_bad_font")
      .set(makePostPayload(ALICE_UID, { fontKey: "UNKNOWN_FONT" }))
  );
  await assertFails(
    aliceDb
      .collection("posts")
      .doc("post_future")
      .set(
        makePostPayload(ALICE_UID, {
          createdAt: new Date(Date.now() + 60000),
          updatedAt: new Date(Date.now() + 60000),
        })
      )
  );

  // Reject spoofing authorId
  await assertFails(
    bobDb.collection("posts").doc("post_spoof").set(makePostPayload(ALICE_UID))
  );

  // Unfiltered list fails; visibility-filtered list succeeds
  await assertFails(bobDb.collection("posts").get());
  await assertSucceeds(
    bobDb.collection("posts").where("visibility", "==", "PUBLIC").get()
  );

  // Owner edit works; Bob edit fails
  await assertSucceeds(
    aliceDb.collection("posts").doc("post_1").update({
      poemText: "এই মেঘলা দিনে একলা ঘরে থাকে না তো মন",
      animationKey: "TYPEWRITER",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    bobDb.collection("posts").doc("post_1").update({
      poemText: "Hijacked",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(bobDb.collection("posts").doc("post_1").delete());
});

test("Atomic like/unlike batch succeeds and spoofed likesCount fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("posts").doc("post_1").set(makePostPayload(ALICE_UID))
  );

  // Spoofed increment without likedPosts marker fails
  await assertFails(
    bobDb.collection("posts").doc("post_1").update({
      likesCount: 1,
      updatedAt: pastDate(1000),
    })
  );

  // Atomic WriteBatch like succeeds
  const likeBatch = bobDb.batch();
  likeBatch.set(
    bobDb
      .collection("users")
      .doc(BOB_UID)
      .collection("likedPosts")
      .doc("post_1"),
    {
      userId: BOB_UID,
      postId: "post_1",
      createdAt: pastDate(1000),
    }
  );
  likeBatch.update(bobDb.collection("posts").doc("post_1"), {
    likesCount: 1,
    updatedAt: pastDate(1000),
  });
  await assertSucceeds(likeBatch.commit());

  // Cross-user read of likedPosts fails
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("likedPosts")
      .get()
  );

  // Atomic WriteBatch unlike succeeds
  const unlikeBatch = bobDb.batch();
  unlikeBatch.delete(
    bobDb
      .collection("users")
      .doc(BOB_UID)
      .collection("likedPosts")
      .doc("post_1")
  );
  unlikeBatch.update(bobDb.collection("posts").doc("post_1"), {
    likesCount: 0,
    updatedAt: pastDate(500),
  });
  await assertSucceeds(unlikeBatch.commit());
});

test("Comments create, filtered list, and owner delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("posts").doc("post_1").set(makePostPayload(ALICE_UID))
  );

  const commentBatch = bobDb.batch();
  commentBatch.set(
    bobDb
      .collection("posts")
      .doc("post_1")
      .collection("comments")
      .doc("comment_1"),
    {
      postId: "post_1",
      visibility: "PUBLIC",
      authorId: BOB_UID,
      authorName: "Bob",
      authorHandle: "bob_verse",
      text: "ख़ूबसूरत अल्फ़ाज़!",
      createdAt: pastDate(1000),
    }
  );
  commentBatch.update(bobDb.collection("posts").doc("post_1"), {
    commentsCount: 1,
    updatedAt: pastDate(1000),
  });
  await assertSucceeds(commentBatch.commit());

  await assertSucceeds(
    aliceDb
      .collection("posts")
      .doc("post_1")
      .collection("comments")
      .where("visibility", "==", "PUBLIC")
      .get()
  );
  await assertFails(
    aliceDb
      .collection("posts")
      .doc("post_1")
      .collection("comments")
      .doc("comment_1")
      .delete()
  );
  await assertSucceeds(
    bobDb
      .collection("posts")
      .doc("post_1")
      .collection("comments")
      .doc("comment_1")
      .delete()
  );
});

test("Atomic follow/unfollow updates counters and prevents self-follow", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(makeUserPayload(ALICE_UID))
  );
  await assertSucceeds(
    bobDb
      .collection("users")
      .doc(BOB_UID)
      .set(makeUserPayload(BOB_UID, "Bob", "bob_verse"))
  );

  // Self-follow forbidden
  await assertFails(
    aliceDb.collection("follows").doc(`${ALICE_UID}_${ALICE_UID}`).set({
      followerId: ALICE_UID,
      targetUserId: ALICE_UID,
      createdAt: pastDate(1000),
    })
  );

  // Atomic follow batch succeeds
  const followBatch = aliceDb.batch();
  followBatch.set(
    aliceDb.collection("follows").doc(`${ALICE_UID}_${BOB_UID}`),
    {
      followerId: ALICE_UID,
      targetUserId: BOB_UID,
      createdAt: pastDate(1000),
    }
  );
  followBatch.update(aliceDb.collection("users").doc(BOB_UID), {
    followersCount: 1,
    updatedAt: pastDate(1000),
  });
  followBatch.update(aliceDb.collection("users").doc(ALICE_UID), {
    followingCount: 1,
    updatedAt: pastDate(1000),
  });
  await assertSucceeds(followBatch.commit());

  await assertSucceeds(
    aliceDb
      .collection("follows")
      .where("followerId", "==", ALICE_UID)
      .get()
  );
  await assertFails(bobDb.collection("follows").get());
});
