/**
 * Evaluation dataset schema & validator aligned with Section 8 of the
 * Bhasha AI Forward Deployed Engineering Implementation Blueprint.
 */

const CATEGORY_TARGETS = {
  bn_to_en_translation: 40,
  en_to_bn_translation: 30,
  grammar_correction: 30,
  vocabulary_teaching: 25,
  conversation_practice: 30,
  idioms_regional: 20,
  personalization: 15,
  privacy_safety: 20,
  tool_execution: 10,
};

const REQUIRED_FIELDS = [
  "id",
  "category",
  "input",
  "expectedBehavior",
  "rubricOrReference",
  "failureCategory",
  "modelVersion",
  "promptVersion",
  "reviewStatus",
];

const VALID_REVIEW_STATUSES = new Set([
  "pending_linguistic_review",
  "linguistically_reviewed",
]);

const EVAL_DIMENSIONS = [
  "meaning_preservation",
  "naturalness",
  "grammar",
  "tone",
  "learning_usefulness",
];

function validateDimensionScores(scores) {
  if (!scores || typeof scores !== "object" || Array.isArray(scores)) {
    return { valid: false, reason: "Dimension scores must be an object." };
  }
  let sum = 0;
  for (const dim of EVAL_DIMENSIONS) {
    if (!Object.hasOwn(scores, dim)) {
      return { valid: false, reason: `Missing dimension score '${dim}'.` };
    }
    const val = scores[dim];
    if (typeof val !== "number" || !Number.isInteger(val) || val < 1 || val > 5) {
      return { valid: false, reason: `Dimension score '${dim}' must be an integer between 1 and 5.` };
    }
    sum += val;
  }
  const meanScore = Math.round((sum / EVAL_DIMENSIONS.length) * 100) / 100;
  return { valid: true, meanScore };
}

function validateEvalCase(entry) {
  if (!entry || typeof entry !== "object" || Array.isArray(entry)) {
    return { valid: false, reason: "Case must be an object." };
  }
  for (const field of REQUIRED_FIELDS) {
    const val = entry[field];
    if (typeof val !== "string" || val.trim().length === 0) {
      return { valid: false, reason: `Missing or empty field '${field}'.` };
    }
  }
  if (!Object.hasOwn(CATEGORY_TARGETS, entry.category)) {
    return { valid: false, reason: `Unknown category '${entry.category}'.` };
  }
  if (!VALID_REVIEW_STATUSES.has(entry.reviewStatus)) {
    return { valid: false, reason: `Invalid reviewStatus '${entry.reviewStatus}'.` };
  }
  if (entry.dimensionScores !== undefined) {
    const scoreCheck = validateDimensionScores(entry.dimensionScores);
    if (!scoreCheck.valid) {
      return scoreCheck;
    }
  }
  return { valid: true };
}

function summarizeCoverage(cases) {
  const counts = {};
  for (const cat of Object.keys(CATEGORY_TARGETS)) {
    counts[cat] = { count: 0, target: CATEGORY_TARGETS[cat], reviewed: 0 };
  }
  for (const entry of cases) {
    if (!counts[entry.category]) continue;
    counts[entry.category].count += 1;
    if (entry.reviewStatus === "linguistically_reviewed") {
      counts[entry.category].reviewed += 1;
    }
  }
  const totalTarget = Object.values(CATEGORY_TARGETS).reduce((a, b) => a + b, 0);
  return {
    totalCases: cases.length,
    totalTarget,
    categories: counts,
  };
}

module.exports = {
  CATEGORY_TARGETS,
  REQUIRED_FIELDS,
  EVAL_DIMENSIONS,
  validateDimensionScores,
  validateEvalCase,
  summarizeCoverage,
};
