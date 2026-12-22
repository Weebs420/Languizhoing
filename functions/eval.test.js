const { test } = require("node:test");
const assert = require("node:assert/strict");
const starterCases = require("./eval/starter_cases.json");
const { CATEGORY_TARGETS, validateEvalCase, summarizeCoverage } = require("./eval/schema");
const { validateTranslationRequest, assembleTranslationPrompt } = require("./translation");
const { validateTutorRequest, assemblePromptLayers } = require("./tutor");

test("starter evaluation cases satisfy schema and cover all 9 required blueprint categories", () => {
  for (const entry of starterCases) {
    const res = validateEvalCase(entry);
    assert.equal(res.valid, true, `Case ${entry.id} failed: ${res.reason}`);
  }
  const summary = summarizeCoverage(starterCases);
  assert.equal(summary.totalTarget, 220);
  for (const category of Object.keys(CATEGORY_TARGETS)) {
    assert.ok(
      summary.categories[category].count >= 1,
      `Expected at least 1 starter case for category '${category}'`
    );
  }
});

test("starter translation and grammar eval payloads pass server worker validators and isolate untrusted input", () => {
  for (const entry of starterCases) {
    if (!entry.workerPayload) continue;
    if (entry.category === "bn_to_en_translation" || entry.category === "en_to_bn_translation" || entry.category === "idioms_regional" || entry.category === "privacy_safety") {
      const validated = validateTranslationRequest(entry.workerPayload);
      assert.ok(validated.value, `Translation eval ${entry.id} rejected unexpectedly`);
      const prompt = assembleTranslationPrompt(validated.value);
      assert.ok(prompt.includes(JSON.stringify({ text: entry.workerPayload.text })));
    } else if (entry.category === "grammar_correction") {
      const validated = validateTutorRequest(entry.workerPayload);
      assert.ok(validated.value, `Tutor eval ${entry.id} rejected unexpectedly`);
      const prompt = assemblePromptLayers(validated.value);
      assert.ok(prompt.includes("Evidence mode if assessed: HINTED"));
    }
  }
});
