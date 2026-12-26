const { onRequest } = require("firebase-functions/v2/https");
const { defineSecret } = require("firebase-functions/params");
const admin = require("firebase-admin");

if (!admin.apps.length) {
  admin.initializeApp();
}

const {
  validateTutorRequest,
  assemblePromptLayers,
  validateAndNormalizeModelOutput,
  validateChatRequest,
  normalizeChatResponse,
  checkDurableQuota,
  callGeminiTutor,
  callGeminiChat,
  apiError,
} = require("./tutor");
const {
  validateTranslationRequest,
  assembleTranslationPrompt,
  validateAndNormalizeTranslationOutput,
  callGeminiTranslation,
} = require("./translation");
const {
  verifyCallerWithAppCheck,
  requireSignedInOwner,
  deleteOwnerSubcollections,
} = require("./auth");

const ELEVENLABS_API_KEY = defineSecret("ELEVENLABS_API_KEY");
const GEMINI_API_KEY = defineSecret("GEMINI_API_KEY");

// Strict server-side allowlists (never trust client-supplied URLs, models, or arbitrary voice IDs)
const ELEVENLABS_ORIGIN = "https://api.elevenlabs.io";
const FIXED_MODEL_ID = "eleven_multilingual_v2";
const ALLOWED_VOICE_IDS = new Set([
  "EXAVITQu4vr4xnSDxMaL", // Sarah
  "21m00Tcm4TlvDq8ikWAM", // Rachel
]);
const DEFAULT_VOICE_ID = "EXAVITQu4vr4xnSDxMaL";

const MAX_TEXT_LENGTH = 500;
const MAX_AUDIO_BYTES = 2 * 1024 * 1024; // 2 MB cap
const UPSTREAM_TIMEOUT_MS = 15000;

// Rate & character quota caps (per verified caller)
const RATE_WINDOW_MS = 60 * 1000;
const MAX_REQUESTS_PER_MINUTE = 15;
const DAILY_WINDOW_MS = 24 * 60 * 60 * 1000;
const MAX_CHARS_PER_CALLER_PER_DAY = 10000;
const MAX_GLOBAL_CHARS_PER_DAY = 100000;

const callerMinuteBuckets = new Map();
const callerDailyChars = new Map();
let globalDailyWindowStart = Date.now();
let globalDailyCharCount = 0;

function pruneExpiredBuckets(now) {
  if (now - globalDailyWindowStart > DAILY_WINDOW_MS) {
    globalDailyWindowStart = now;
    globalDailyCharCount = 0;
    callerDailyChars.clear();
  }
  for (const [key, bucket] of callerMinuteBuckets.entries()) {
    if (now - bucket.windowStart > RATE_WINDOW_MS) {
      callerMinuteBuckets.delete(key);
    }
  }
}

function checkAndConsumeQuota(callerId, charCount) {
  const now = Date.now();
  pruneExpiredBuckets(now);

  if (globalDailyCharCount + charCount > MAX_GLOBAL_CHARS_PER_DAY) {
    return { allowed: false, reason: "Service daily synthesis budget reached." };
  }

  const minuteBucket = callerMinuteBuckets.get(callerId) || {
    windowStart: now,
    count: 0,
  };
  if (now - minuteBucket.windowStart > RATE_WINDOW_MS) {
    minuteBucket.windowStart = now;
    minuteBucket.count = 0;
  }
  if (minuteBucket.count >= MAX_REQUESTS_PER_MINUTE) {
    return { allowed: false, reason: "Too many requests. Please wait a minute." };
  }

  const dailyBucket = callerDailyChars.get(callerId) || {
    windowStart: now,
    chars: 0,
  };
  if (now - dailyBucket.windowStart > DAILY_WINDOW_MS) {
    dailyBucket.windowStart = now;
    dailyBucket.chars = 0;
  }
  if (dailyBucket.chars + charCount > MAX_CHARS_PER_CALLER_PER_DAY) {
    return { allowed: false, reason: "Daily character quota exceeded." };
  }

  minuteBucket.count += 1;
  callerMinuteBuckets.set(callerId, minuteBucket);

  dailyBucket.chars += charCount;
  callerDailyChars.set(callerId, dailyBucket);

  globalDailyCharCount += charCount;
  return { allowed: true };
}

async function verifyCaller(req) {
  // Require valid Firebase App Check token or Firebase Auth ID token
  const appCheckToken = req.header("X-Firebase-AppCheck");
  const authHeader = req.header("Authorization");

  let verifiedCallerId = null;

  if (appCheckToken && appCheckToken.trim().length > 0) {
    try {
      const decodedAppCheck = await admin.appCheck().verifyToken(appCheckToken.trim());
      verifiedCallerId = `app:${decodedAppCheck.appId}`;
    } catch {
      return null;
    }
  }

  if (authHeader && authHeader.startsWith("Bearer ")) {
    const idToken = authHeader.slice("Bearer ".length).trim();
    if (!idToken) {
      return null;
    }
    try {
      const decodedUser = await admin.auth().verifyIdToken(idToken, true);
      verifiedCallerId = `uid:${decodedUser.uid}`;
    } catch {
      return null;
    }
  }

  return verifiedCallerId;
}

exports.synthesizeSpeech = onRequest(
  {
    region: "us-central1",
    cors: false, // Native Android app only; disallow arbitrary browser cross-origin calls
    maxInstances: 5,
    timeoutSeconds: 20,
    secrets: [ELEVENLABS_API_KEY],
  },
  async (req, res) => {
    res.set("Cache-Control", "no-store");

    if (req.method !== "POST") {
      res.status(405).json({ error: "Method not allowed." });
      return;
    }

    const contentType = req.header("Content-Type") || "";
    if (!contentType.toLowerCase().includes("application/json")) {
      res.status(415).json({ error: "Content-Type must be application/json." });
      return;
    }

    const verified = await verifyCallerWithAppCheck(req, admin);
    if (!verified) {
      res.status(401).json({ error: "Valid Firebase App Check token required." });
      return;
    }
    const callerId = verified.callerId;

    const body = req.body;
    if (!body || typeof body !== "object" || Array.isArray(body)) {
      res.status(400).json({ error: "Invalid JSON payload." });
      return;
    }

    const rawText = body.text;
    if (typeof rawText !== "string") {
      res.status(400).json({ error: "Field 'text' must be a string." });
      return;
    }

    const text = rawText.trim();
    if (text.length === 0 || text.length > MAX_TEXT_LENGTH) {
      res.status(400).json({
        error: `Field 'text' must be between 1 and ${MAX_TEXT_LENGTH} characters.`,
      });
      return;
    }

    const requestedVoiceId =
      typeof body.voiceId === "string" && body.voiceId.trim().length > 0
        ? body.voiceId.trim()
        : DEFAULT_VOICE_ID;

    if (!ALLOWED_VOICE_IDS.has(requestedVoiceId)) {
      res.status(400).json({ error: "Unsupported voiceId." });
      return;
    }

    const quota = checkAndConsumeQuota(callerId, text.length);
    if (!quota.allowed) {
      res.status(429).json({ error: quota.reason });
      return;
    }

    try {
      const db = admin.firestore();
      const durableQuota = await checkDurableQuota(db, callerId, 200, "tts");
      if (!durableQuota.allowed) {
        res.status(429).json({ error: "Daily speech synthesis limit reached. Try again tomorrow." });
        return;
      }
    } catch {
      res.status(503).json({ error: "TTS quota check is temporarily unavailable." });
      return;
    }

    const apiKey = ELEVENLABS_API_KEY.value();
    if (!apiKey || apiKey.trim().length === 0) {
      res.status(503).json({ error: "TTS service is not configured." });
      return;
    }

    try {
      const upstreamUrl = `${ELEVENLABS_ORIGIN}/v1/text-to-speech/${encodeURIComponent(requestedVoiceId)}`;
      const upstreamResponse = await fetch(upstreamUrl, {
        method: "POST",
        headers: {
          "xi-api-key": apiKey.trim(),
          Accept: "audio/mpeg",
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          text,
          model_id: FIXED_MODEL_ID,
          voice_settings: {
            stability: 0.45,
            similarity_boost: 0.78,
          },
        }),
        signal: AbortSignal.timeout(UPSTREAM_TIMEOUT_MS),
      });

      if (!upstreamResponse.ok) {
        res.status(502).json({ error: "Upstream speech synthesis failed." });
        return;
      }

      const audioBuffer = Buffer.from(await upstreamResponse.arrayBuffer());
      if (audioBuffer.length === 0 || audioBuffer.length > MAX_AUDIO_BYTES) {
        res.status(502).json({ error: "Invalid audio response size." });
        return;
      }

      res.status(200).set("Content-Type", "audio/mpeg").send(audioBuffer);
    } catch {
      res.status(502).json({ error: "Speech synthesis request failed." });
    }
  }
);

exports.tutorTurns = onRequest(
  {
    region: "us-central1",
    cors: false,
    maxInstances: 5,
    timeoutSeconds: 25,
    secrets: [GEMINI_API_KEY],
  },
  async (req, res) => {
    res.set("Cache-Control", "no-store");

    if (req.method !== "POST") {
      const err = apiError(405, "METHOD_NOT_ALLOWED", "Only POST is supported.");
      res.status(err.status).json(err.body);
      return;
    }

    const contentType = req.header("Content-Type") || "";
    if (!contentType.toLowerCase().includes("application/json")) {
      const err = apiError(415, "UNSUPPORTED_MEDIA_TYPE", "Content-Type must be application/json.");
      res.status(err.status).json(err.body);
      return;
    }

    const verified = await verifyCallerWithAppCheck(req, admin);
    if (!verified) {
      const err = apiError(401, "UNAUTHORIZED", "Valid Firebase App Check token required.");
      res.status(err.status).json(err.body);
      return;
    }
    const callerId = verified.callerId;

    const validated = validateTutorRequest(req.body);
    if (validated.error) {
      res.status(validated.error.status).json(validated.error.body);
      return;
    }

    let quotaOk = true;
    try {
      const db = admin.firestore();
      const quota = await checkDurableQuota(db, callerId);
      quotaOk = quota.allowed;
    } catch {
      // Do not crash on quota backend failure; surface 503 explicitly
      const err = apiError(503, "QUOTA_UNAVAILABLE", "Quota check is temporarily unavailable.");
      res.status(err.status).json(err.body);
      return;
    }

    if (!quotaOk) {
      const err = apiError(429, "QUOTA_EXCEEDED", "Daily tutor turn limit reached. Try again tomorrow.");
      res.status(err.status).json(err.body);
      return;
    }

    const apiKey = GEMINI_API_KEY.value();
    if (!apiKey || apiKey.trim().length === 0) {
      const err = apiError(503, "SERVICE_UNCONFIGURED", "Tutor service is not configured.");
      res.status(err.status).json(err.body);
      return;
    }

    const prompt = assemblePromptLayers(validated.value);
    try {
      const modelRes = await callGeminiTutor(prompt, apiKey.trim());
      if (modelRes.error) {
        res.status(modelRes.error.status).json(modelRes.error.body);
        return;
      }

      const normalized = validateAndNormalizeModelOutput(modelRes.value, validated.value);
      if (normalized.error) {
        res.status(normalized.error.status).json(normalized.error.body);
        return;
      }

      // Never log raw learner text, tokens, or full AI responses
      res.status(200).json(normalized.value);
    } catch {
      const err = apiError(502, "UPSTREAM_FAILURE", "Tutor request failed.");
      res.status(err.status).json(err.body);
    }
  }
);

exports.tutorChat = onRequest(
  {
    region: "us-central1",
    cors: false,
    maxInstances: 5,
    timeoutSeconds: 30,
    secrets: [GEMINI_API_KEY],
  },
  async (req, res) => {
    res.set("Cache-Control", "no-store");

    if (req.method !== "POST") {
      const err = apiError(405, "METHOD_NOT_ALLOWED", "Only POST is supported.");
      res.status(err.status).json(err.body);
      return;
    }

    const contentType = req.header("Content-Type") || "";
    if (!contentType.toLowerCase().includes("application/json")) {
      const err = apiError(415, "UNSUPPORTED_MEDIA_TYPE", "Content-Type must be application/json.");
      res.status(err.status).json(err.body);
      return;
    }

    const verified = await verifyCallerWithAppCheck(req, admin);
    if (!verified) {
      const err = apiError(401, "UNAUTHORIZED", "Valid Firebase App Check token required.");
      res.status(err.status).json(err.body);
      return;
    }
    const callerId = verified.callerId;

    const validated = validateChatRequest(req.body);
    if (validated.error) {
      res.status(validated.error.status).json(validated.error.body);
      return;
    }

    try {
      const db = admin.firestore();
      const quota = await checkDurableQuota(db, callerId);
      if (!quota.allowed) {
        const err = apiError(429, "QUOTA_EXCEEDED", "Daily tutor turn limit reached. Try again tomorrow.");
        res.status(err.status).json(err.body);
        return;
      }
    } catch {
      const err = apiError(503, "QUOTA_UNAVAILABLE", "Quota check is temporarily unavailable.");
      res.status(err.status).json(err.body);
      return;
    }

    const apiKey = GEMINI_API_KEY.value();
    if (!apiKey || apiKey.trim().length === 0) {
      const err = apiError(503, "SERVICE_UNCONFIGURED", "Tutor chat service is not configured.");
      res.status(err.status).json(err.body);
      return;
    }

    try {
      const modelRes = await callGeminiChat(validated.value, apiKey.trim());
      if (modelRes.error) {
        res.status(modelRes.error.status).json(modelRes.error.body);
        return;
      }
      const normalized = normalizeChatResponse(modelRes.value);
      if (normalized.error) {
        res.status(normalized.error.status).json(normalized.error.body);
        return;
      }
      // Never log raw learner text, tokens, or full AI responses
      res.status(200).json(normalized.value);
    } catch {
      const err = apiError(502, "UPSTREAM_FAILURE", "Tutor chat request failed.");
      res.status(err.status).json(err.body);
    }
  }
);

exports.translateText = onRequest(
  {
    region: "us-central1",
    cors: false,
    maxInstances: 5,
    timeoutSeconds: 25,
    secrets: [GEMINI_API_KEY],
  },
  async (req, res) => {
    res.set("Cache-Control", "no-store");

    if (req.method !== "POST") {
      const err = apiError(405, "METHOD_NOT_ALLOWED", "Only POST is supported.");
      res.status(err.status).json(err.body);
      return;
    }

    const contentType = req.header("Content-Type") || "";
    if (!contentType.toLowerCase().includes("application/json")) {
      const err = apiError(415, "UNSUPPORTED_MEDIA_TYPE", "Content-Type must be application/json.");
      res.status(err.status).json(err.body);
      return;
    }

    const verified = await verifyCallerWithAppCheck(req, admin);
    if (!verified) {
      const err = apiError(401, "UNAUTHORIZED", "Valid Firebase App Check token required.");
      res.status(err.status).json(err.body);
      return;
    }
    const callerId = verified.callerId;

    const validated = validateTranslationRequest(req.body);
    if (validated.error) {
      res.status(validated.error.status).json(validated.error.body);
      return;
    }

    try {
      const db = admin.firestore();
      const quota = await checkDurableQuota(db, callerId, 120, "translation");
      if (!quota.allowed) {
        const err = apiError(429, "QUOTA_EXCEEDED", "Daily translation limit reached. Try again tomorrow.");
        res.status(err.status).json(err.body);
        return;
      }
    } catch {
      const err = apiError(503, "QUOTA_UNAVAILABLE", "Translation quota check is temporarily unavailable.");
      res.status(err.status).json(err.body);
      return;
    }

    const apiKey = GEMINI_API_KEY.value();
    if (!apiKey || apiKey.trim().length === 0) {
      const err = apiError(503, "SERVICE_UNCONFIGURED", "Translation service is not configured.");
      res.status(err.status).json(err.body);
      return;
    }

    const prompt = assembleTranslationPrompt(validated.value);
    try {
      const modelRes = await callGeminiTranslation(prompt, apiKey.trim());
      if (modelRes.error) {
        res.status(modelRes.error.status).json(modelRes.error.body);
        return;
      }
      const normalized = validateAndNormalizeTranslationOutput(modelRes.value);
      if (normalized.error) {
        res.status(normalized.error.status).json(normalized.error.body);
        return;
      }
      // Never log raw learner text, tokens, or full AI responses
      res.status(200).json(normalized.value);
    } catch {
      const err = apiError(502, "UPSTREAM_FAILURE", "Translation request failed.");
      res.status(err.status).json(err.body);
    }
  }
);

exports.deleteUserCloudData = onRequest(
  {
    region: "us-central1",
    cors: false,
    maxInstances: 3,
    timeoutSeconds: 30,
  },
  async (req, res) => {
    res.set("Cache-Control", "no-store");

    if (req.method !== "POST") {
      const err = apiError(405, "METHOD_NOT_ALLOWED", "Only POST is supported.");
      res.status(err.status).json(err.body);
      return;
    }

    const owner = await requireSignedInOwner(req, admin);
    if (!owner) {
      const err = apiError(
        401,
        "OWNER_AUTH_REQUIRED",
        "Valid App Check token and signed-in account token are required."
      );
      res.status(err.status).json(err.body);
      return;
    }

    try {
      const db = admin.firestore();
      const result = await deleteOwnerSubcollections(db, owner.uid);
      res.status(200).json({
        deleted: true,
        deletedCount: result.deletedCount,
        subcollections: result.subcollections,
      });
    } catch {
      const err = apiError(500, "DELETE_FAILED", "Could not delete cloud learning records right now.");
      res.status(err.status).json(err.body);
    }
  }
);
