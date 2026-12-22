# Secured ElevenLabs TTS Proxy

This Firebase Cloud Function keeps the ElevenLabs API key strictly on the server so it can never be extracted from the Android APK.

## Secured Translation Worker

The `translateText` Cloud Function validates language, tone and text bounds, requires Firebase App Check, and owns Gemini translation inference. Authenticated users receive per-user quotas; signed-out App Check callers share an app-wide quota (separate from tutor quotas via the `"translation"` scope). Android callers do not receive a translation Gemini key.

Configure and deploy it with:

```bash
firebase functions:secrets:set GEMINI_API_KEY
firebase deploy --only functions:translateText
```

Register the Android app in Firebase App Check. Use the debug provider for debug builds and register its debug token in Firebase Console. Configure Play Integrity for release builds, including the Play Console/Firebase project link and signing certificate. Then set the deployed HTTPS function URL (ending in `/translateText`) as `TRANSLATION_ENDPOINT_URL` in `.env`.

The Android app falls back to its deterministic local linguistic engine when the endpoint is unavailable, App Check cannot issue a token, or the endpoint is unconfigured.

## Security Controls Enforced
1. **No client secret**: `ELEVENLABS_API_KEY` is stored exclusively in Google Cloud Secret Manager via `defineSecret("ELEVENLABS_API_KEY")`.
2. **Caller verification**: Requests without a valid Firebase App Check token (`X-Firebase-AppCheck`) or verified Firebase Auth token (`Authorization: Bearer <idToken>`) are rejected with `401`.
3. **Strict allowlists & bounds**: Only `POST` JSON requests (`text` 1–500 chars) and approved premade `voiceId` values are accepted; the upstream host (`api.elevenlabs.io`) and `model_id` are hardcoded server-side.
4. **Rate & quota caps**: Limits requests per minute, daily characters per caller, global daily characters, and concurrent instances (`maxInstances: 5`).

## Setup & Deployment
1. **Revoke the exposed key** in the ElevenLabs dashboard and create a **new key** scoped strictly to `Text-to-Speech (tts_write)` with a monthly character/spending cap.
2. Store the new key in Firebase Secret Manager (never in `.env.example` or Android source):
   ```bash
   firebase functions:secrets:set ELEVENLABS_API_KEY
   ```
3. Deploy the function:
   ```bash
   cd functions && npm install
   firebase deploy --only functions:synthesizeSpeech
   ```
4. Paste the deployed `https://...` URL (not the key) into `TTS_PROXY_URL` inside `ElevenLabsTtsService.kt`.
