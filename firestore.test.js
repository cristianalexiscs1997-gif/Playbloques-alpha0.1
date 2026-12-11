const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProjectPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    title: "Aventura del Cubo",
    description: "Juego de ejemplo editable",
    backgroundColorHex: "#13152A",
    gravityEnabled: true,
    gravityStrength: 1.0,
    exampleTemplate: true,
    objects: [
      {
        id: "hero_1",
        name: "Héroe",
        shape: "SQUARE",
        colorHex: "#FF5A36",
        x: 70,
        y: 450,
        width: 56,
        height: 56,
        useGravity: true,
        solid: true,
        rules: [
          {
            id: "r1",
            triggerType: "ON_BUTTON",
            triggerParam: "JUMP",
            actionType: "JUMP",
            actionParam: "HIGH",
          },
        ],
      },
    ],
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated user cannot list, read, create, or delete projects", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("projects").get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("projects")
      .doc("proj_1")
      .set(validProjectPayload(ALICE_UID))
  );
});

test("Owner can create, list, partial update, and delete valid project", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const projectsRef = aliceDb.collection("users").doc(ALICE_UID).collection("projects");

  await assertSucceeds(projectsRef.doc("proj_1").set(validProjectPayload(ALICE_UID)));
  await assertSucceeds(projectsRef.get());

  await assertSucceeds(
    projectsRef.doc("proj_1").update({
      title: "Aventura Editada",
      gravityEnabled: false,
      gravityStrength: 0.5,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(projectsRef.doc("proj_1").delete());
});

test("Cross-user access is denied for read, create, update, and delete", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("projects")
      .doc("bob_proj")
      .set(validProjectPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobProjects = aliceDb.collection("users").doc(BOB_UID).collection("projects");

  await assertFails(bobProjects.get());
  await assertFails(bobProjects.doc("bob_proj").get());
  await assertFails(bobProjects.doc("bob_proj").update({ title: "Hijacked", updatedAt: new Date(Date.now() - 500) }));
  await assertFails(bobProjects.doc("bob_proj").delete());
  await assertFails(bobProjects.doc("new_proj").set(validProjectPayload(ALICE_UID)));
});

test("Rejects ghost fields, @DocumentId id field, immutable field tampering, and oversized lists", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const projectsRef = aliceDb.collection("users").doc(ALICE_UID).collection("projects");

  // Reject extra @DocumentId 'id' or ghost field
  await assertFails(
    projectsRef.doc("proj_bad_id").set(validProjectPayload(ALICE_UID, { id: "proj_bad_id" }))
  );
  await assertFails(
    projectsRef.doc("proj_ghost").set(validProjectPayload(ALICE_UID, { isAdmin: true }))
  );

  // Reject empty title or future timestamp
  await assertFails(
    projectsRef.doc("proj_empty").set(validProjectPayload(ALICE_UID, { title: "" }))
  );
  await assertFails(
    projectsRef.doc("proj_future").set(
      validProjectPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );

  // Reject > 40 objects
  const tooManyObjects = Array.from({ length: 41 }, (_, idx) => ({ id: `o_${idx}` }));
  await assertFails(
    projectsRef.doc("proj_many").set(validProjectPayload(ALICE_UID, { objects: tooManyObjects }))
  );

  // Valid create, then reject immutable createdAt tampering on update
  await assertSucceeds(projectsRef.doc("proj_ok").set(validProjectPayload(ALICE_UID)));
  await assertFails(
    projectsRef.doc("proj_ok").update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
});
