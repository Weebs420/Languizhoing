# Secured ElevenLabs TTS Proxy

This Firebase Cloud Function keeps the ElevenLabs API key strictly on the server so it can never be extracted from the Android APK.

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
