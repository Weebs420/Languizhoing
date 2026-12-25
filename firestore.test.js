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

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

test("Unauthenticated users cannot read or write any tutor collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tutor_profile").doc("default").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tutor_personas").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tutor_messages").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tutor_errors").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("tutor_profile").doc("default").set({
      userId: ALICE_UID,
      goal: "IELTS",
      currentLevel: "B1",
      learningPreferences: "Short prompts",
      avoid: "",
      supportLanguage: "Bangla",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Owner can create, read, update, and delete tutor_profile with strict validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("tutor_profile").doc("default");
  const created = pastDate(10000);

  await assertSucceeds(
    ref.set({
      userId: ALICE_UID,
      goal: "Prepare for job interviews in Germany",
      currentLevel: "A2",
      learningPreferences: "Roleplay with gentle Bangla hints",
      avoid: "Too much jargon",
      supportLanguage: "Bangla",
      individualExperience: "Short private turns help me stay calm during speaking drills.",
      selfBelief: "I read well but freeze during fast speaking.",
      speakingBehavior: "Pause to translate from Bangla.",
      motivation: "Study abroad confidence.",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(ref.get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("tutor_profile").get());

  await assertSucceeds(
    ref.update({
      goal: "Reach B1 German for study abroad",
      individualExperience: "Roleplays with one example first worked best in my last class.",
      motivation: "Build confidence for Munich university interviews.",
      updatedAt: pastDate(1000),
    })
  );

  // Reject oversized individualExperience (> 800 chars) and selfBelief (> 400 chars)
  await assertFails(
    ref.update({
      individualExperience: "x".repeat(801),
      updatedAt: pastDate(600),
    })
  );
  await assertFails(
    ref.update({
      selfBelief: "y".repeat(401),
      updatedAt: pastDate(550),
    })
  );

  // Reject immutable field mutation
  await assertFails(
    ref.update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tutor_profile").doc("shadow").set({
      userId: ALICE_UID,
      goal: "Test",
      currentLevel: "A1",
      learningPreferences: "",
      avoid: "",
      supportLanguage: "Bangla",
      isVerified: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    ref.update({
      goal: "Future test",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(ref.delete());
});

test("Owner can CRUD custom tutor_personas including 30 Big Five facet scores", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("tutor_personas").doc("custom_1");
  const created = pastDate(10000);
  const thirtyFacets = Array.from({ length: 30 }, (_, i) => (i * 3) % 100);

  await assertSucceeds(
    ref.set({
      userId: ALICE_UID,
      name: "Dhaka Debate Mentor",
      roleDescription: "Sharp debate partner for speaking fluency",
      teachingStyle: "Push for clear reasons and natural transitions",
      behavioralSpecification: "Wait for a full argument before suggesting one stronger counter-example.",
      openness: 85,
      conscientiousness: 78,
      extraversion: 72,
      agreeableness: 65,
      neuroticism: 18,
      facetValues: thirtyFacets,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(ref.update({
    openness: 90,
    behavioralSpecification: "Give one structural tip and one phrasing upgrade per turn.",
    updatedAt: pastDate(1000),
  }));

  // Reject oversized behavioralSpecification (> 800 chars)
  await assertFails(
    ref.update({
      behavioralSpecification: "b".repeat(801),
      updatedAt: pastDate(600),
    })
  );

  // Reject trait > 100
  await assertFails(ref.update({ openness: 120, updatedAt: pastDate(500) }));

  // Reject > 30 facets
  await assertFails(
    ref.update({
      facetValues: Array.from({ length: 31 }, () => 50),
      updatedAt: pastDate(500),
    })
  );

  // Reject @DocumentId id key in create payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tutor_personas").doc("custom_2").set({
      id: "custom_2",
      userId: ALICE_UID,
      name: "Bad Persona",
      roleDescription: "Has forbidden id field",
      teachingStyle: "Standard",
      openness: 50,
      conscientiousness: 50,
      extraversion: 50,
      agreeableness: 50,
      neuroticism: 50,
      facetValues: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("tutor_personas").get());
  await assertSucceeds(ref.delete());
});

test("Owner can CRUD tutor_messages and tutor_errors; cross-user access is denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(8000);

  const msgRef = aliceDb.collection("users").doc(ALICE_UID).collection("tutor_messages").doc("msg_1");
  await assertSucceeds(
    msgRef.set({
      userId: ALICE_UID,
      role: "USER",
      text: "Hello, I want to practice ordering coffee in Tokyo.",
      clientTimestamp: Date.now() - 5000,
      personaId: "conversation",
      language: "JAPANESE",
      skill: "SPEAKING",
      context: "TRAVEL",
      topicFamiliarity: "UNFAMILIAR",
      timePressure: "RELAXED",
      instructionDetail: "DETAILED",
      learnerChoice: "GUIDED",
      responseFormat: "FOCUSED",
      sessionDuration: "BRIEF",
      learnerMomentState: "NERVOUS",
      stressPreference: "LOWER_PRESSURE",
      copingStrategy: "PROBLEM_FOCUSED",
      observableAvoidance: "REPEATED",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Query mirror
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tutor_messages").get()
  );

  const errRef = aliceDb.collection("users").doc(ALICE_UID).collection("tutor_errors").doc("err_1");
  await assertSucceeds(
    errRef.set({
      userId: ALICE_UID,
      pattern: "Particle wa vs ga",
      occurrences: 2,
      latestExample: "Kore ga kohii desu",
      explanation: "Use wa for known topic and ga for new focus.",
      language: "JAPANESE",
      skill: "GRAMMAR",
      context: "TRAVEL",
      topicFamiliarity: "UNFAMILIAR",
      timePressure: "LIMITED",
      instructionDetail: "CONCISE",
      learnerChoice: "OPEN",
      responseFormat: "FREE",
      sessionDuration: "EXTENDED",
      learnerMomentState: "TIRED",
      stressPreference: "PAUSE_OR_CHANGE",
      copingStrategy: "EMOTION_FOCUSED",
      observableAvoidance: "OCCASIONAL",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    errRef.update({
      occurrences: 3,
      latestExample: "Watashi ga gakusei desu",
      instructionDetail: "DETAILED",
      learnerMomentState: "CONFIDENT",
      stressPreference: "LOWER_PRESSURE",
      copingStrategy: "PROBLEM_FOCUSED",
      observableAvoidance: "REPEATED",
      updatedAt: pastDate(1000),
    })
  );

  // Reject invalid new enum values
  await assertFails(
    errRef.update({
      sessionDuration: "FOREVER",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    errRef.update({
      learnerMomentState: "SLEEPY",
      updatedAt: pastDate(400),
    })
  );
  await assertFails(
    errRef.update({
      stressPreference: "PANIC",
      updatedAt: pastDate(350),
    })
  );
  await assertFails(
    errRef.update({
      copingStrategy: "IGNORE_EVERYTHING",
      updatedAt: pastDate(300),
    })
  );
  await assertFails(
    errRef.update({
      observableAvoidance: "ALWAYS",
      updatedAt: pastDate(250),
    })
  );

  // Reject Bob reading or modifying Alice's data
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tutor_messages").doc("msg_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tutor_messages").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tutor_errors").doc("err_1").update({ occurrences: 99, updatedAt: pastDate(500) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tutor_errors").doc("err_1").delete());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tutor_personas").get());

  // Reject invalid enum value
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tutor_messages").doc("msg_bad").set({
      userId: ALICE_UID,
      role: "USER",
      text: "Invalid language test",
      clientTimestamp: Date.now() - 5000,
      personaId: "conversation",
      language: "KLINGON",
      skill: "SPEAKING",
      context: "CASUAL",
      topicFamiliarity: "UNSPECIFIED",
      timePressure: "UNSPECIFIED",
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Invalid document IDs are rejected by isValidId guard", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const badId = "bad id with spaces!";
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tutor_errors").doc(badId).set({
      userId: ALICE_UID,
      pattern: "Bad ID",
      occurrences: 1,
      latestExample: "test",
      explanation: "test",
      language: "ENGLISH",
      skill: "GRAMMAR",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Owner can CRUD tutor_teaching_experience with strict bounds; cross-user access denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const created = pastDate(9000);
  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("tutor_teaching_experience").doc("conversation");

  await assertSucceeds(
    ref.set({
      userId: ALICE_UID,
      personaId: "conversation",
      sessions: 3,
      usefulFeedback: 5,
      lessUsefulFeedback: 1,
      recentLanguage: "Japanese",
      recentSkill: "Speaking",
      clientLastUpdated: Date.now() - 2000,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(ref.get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("tutor_teaching_experience").get());

  await assertSucceeds(
    ref.update({
      usefulFeedback: 6,
      sessions: 4,
      updatedAt: pastDate(1000),
    })
  );

  // Reject negative feedback count
  await assertFails(
    ref.update({
      usefulFeedback: -1,
      updatedAt: pastDate(500),
    })
  );

  // Reject personaId mismatch
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tutor_teaching_experience").doc("exam_coach").set({
      userId: ALICE_UID,
      personaId: "conversation",
      sessions: 1,
      usefulFeedback: 0,
      lessUsefulFeedback: 0,
      recentLanguage: "English",
      recentSkill: "Grammar",
      clientLastUpdated: Date.now() - 1000,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject ghost field
  await assertFails(
    ref.update({
      extraField: "nope",
      updatedAt: pastDate(400),
    })
  );

  // Reject unauthenticated and cross-user access
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tutor_teaching_experience").doc("conversation").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tutor_teaching_experience").doc("conversation").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tutor_teaching_experience").doc("conversation").update({ usefulFeedback: 99, updatedAt: pastDate(300) }));

  await assertSucceeds(ref.delete());
});

test("Trait-free tutor_personas are allowed while legacy trait bounds stay enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(6000);
  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("tutor_personas").doc("style_only_1");

  await assertSucceeds(
    ref.set({
      userId: ALICE_UID,
      name: "Clear Interview Guide",
      roleDescription: "Structured interview communication partner",
      teachingStyle: "Ask one follow-up question after each answer",
      behavioralSpecification: "Keep feedback concise and actionable.",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(ref.delete());
});

test("entitlements collection is owner-get-only and denies list and client writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("entitlements").doc(ALICE_UID).set({
      tier: "FREE",
      coachCredits: 0,
    });
  });

  await assertSucceeds(aliceDb.collection("entitlements").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("entitlements").get());
  await assertFails(bobDb.collection("entitlements").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("entitlements").doc(ALICE_UID).get());
  await assertFails(
    aliceDb.collection("entitlements").doc(ALICE_UID).set({ tier: "PRO" })
  );
});

test("communication_summary stores only owner metadata counts and rejects raw transcript fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(8000);
  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("communication_summary").doc("work_manager_delay");

  await assertSucceeds(
    ref.set({
      userId: ALICE_UID,
      scenarioId: "work_manager_delay",
      state: "PRACTISING",
      completedSessions: 1,
      independentTurns: 1,
      guidedTurns: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    ref.update({
      state: "PROVISIONALLY_DEMONSTRATED",
      completedSessions: 2,
      independentTurns: 3,
      updatedAt: pastDate(1000),
    })
  );

  // Reject raw learner transcript or extra field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("communication_summary").doc("bad_raw").set({
      userId: ALICE_UID,
      scenarioId: "bad_raw",
      state: "PRACTISING",
      completedSessions: 1,
      independentTurns: 0,
      guidedTurns: 1,
      transcript: "I will finish by Friday",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid state enum and cross-user read
  await assertFails(ref.update({ state: "FLUENT", updatedAt: pastDate(500) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("communication_summary").doc("work_manager_delay").get());
  await assertSucceeds(ref.delete());
});

