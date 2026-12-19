package com.example.banglatranslator.data

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.banglatranslator.model.TargetLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Client for neural Text-to-Speech via a secured server-side proxy.
 *
 * Security model:
 * - Zero ElevenLabs credentials exist anywhere in the Android APK or BuildConfig.
 * - All requests must pass through the HTTPS backend proxy (`functions/index.js`),
 *   which holds the ElevenLabs secret server-side and enforces caller verification,
 *   voice/model allowlists, input length bounds, and per-caller rate/character limits.
 * - Falls back gracefully to on-device Android TextToSpeech when the proxy URL is
 *   not yet deployed or offline.
 */
object ElevenLabsTtsService {

    private const val TAG = "ElevenLabsTtsService"
    private const val MAX_TEXT_LENGTH = 500

    // Set to your deployed HTTPS Cloud Function / proxy URL (never an API key).
    private const val TTS_PROXY_URL = ""

    // Strictly matched to the backend voice allowlist
    private const val DEFAULT_VOICE_ID = "EXAVITQu4vr4xnSDxMaL" // Sarah
    private const val ENGLISH_UK_VOICE_ID = "21m00Tcm4TlvDq8ikWAM" // Rachel

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(12, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var activePlayer: MediaPlayer? = null

    fun hasActiveProxy(): Boolean {
        val url = TTS_PROXY_URL.trim()
        return url.startsWith("https://") && url.length > "https://".length
    }

    private fun selectVoiceId(language: TargetLanguage): String = when (language) {
        TargetLanguage.ENGLISH_UK -> ENGLISH_UK_VOICE_ID
        else -> DEFAULT_VOICE_ID
    }

    fun stopPlayback() {
        val player = activePlayer
        activePlayer = null
        if (player != null) {
            try {
                if (player.isPlaying) {
                    player.stop()
                }
            } catch (_: Throwable) {
            }
            try {
                player.release()
            } catch (_: Throwable) {
            }
        }
    }

    suspend fun speak(
        context: Context,
        text: String,
        language: TargetLanguage,
        authBearerToken: String? = null,
        appCheckToken: String? = null,
        onStarted: () -> Unit,
        onCompleted: () -> Unit,
        onFallbackToLocal: () -> Unit
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            withContext(Dispatchers.Main) { onCompleted() }
            return
        }

        if (!hasActiveProxy()) {
            withContext(Dispatchers.Main) { onFallbackToLocal() }
            return
        }

        val boundedText = trimmed.take(MAX_TEXT_LENGTH)
        val proxyUrl = TTS_PROXY_URL.trim()

        val audioFile: File? = withContext(Dispatchers.IO) {
            try {
                val voiceId = selectVoiceId(language)
                val payload = JSONObject().apply {
                    put("text", boundedText)
                    put("voiceId", voiceId)
                }.toString()

                val requestBuilder = Request.Builder()
                    .url(proxyUrl)
                    .addHeader("Accept", "audio/mpeg")
                    .addHeader("Content-Type", "application/json")
                    .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))

                authBearerToken?.trim()?.takeIf { it.isNotEmpty() }?.let { token ->
                    requestBuilder.addHeader("Authorization", "Bearer $token")
                }
                appCheckToken?.trim()?.takeIf { it.isNotEmpty() }?.let { token ->
                    requestBuilder.addHeader("X-Firebase-AppCheck", token)
                }

                client.newCall(requestBuilder.build()).execute().use { response ->
                    if (!response.isSuccessful) {
                        Log.w(TAG, "TTS proxy returned HTTP ${response.code}; falling back to local TTS.")
                        return@withContext null
                    }
                    val bytes = response.body?.bytes()
                    if (bytes == null || bytes.isEmpty()) {
                        Log.w(TAG, "TTS proxy returned empty audio; falling back to local TTS.")
                        return@withContext null
                    }
                    val cacheFile = File(context.cacheDir, "bhasha_proxy_tts.mp3")
                    cacheFile.writeBytes(bytes)
                    cacheFile
                }
            } catch (e: Exception) {
                Log.w(TAG, "TTS proxy error (${e.message}); falling back to local TTS.")
                null
            }
        }

        if (audioFile == null || !audioFile.exists()) {
            withContext(Dispatchers.Main) { onFallbackToLocal() }
            return
        }

        withContext(Dispatchers.Main) {
            try {
                stopPlayback()
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    setDataSource(audioFile.absolutePath)
                    setOnPreparedListener { mp ->
                        onStarted()
                        mp.start()
                    }
                    setOnCompletionListener { mp ->
                        if (activePlayer === mp) {
                            activePlayer = null
                        }
                        try {
                            mp.release()
                        } catch (_: Throwable) {
                        }
                        onCompleted()
                    }
                    setOnErrorListener { mp, _, _ ->
                        if (activePlayer === mp) {
                            activePlayer = null
                        }
                        try {
                            mp.release()
                        } catch (_: Throwable) {
                        }
                        onFallbackToLocal()
                        true
                    }
                    prepareAsync()
                }
                activePlayer = player
            } catch (e: Exception) {
                Log.w(TAG, "MediaPlayer playback failed (${e.message}); falling back to local TTS.")
                onFallbackToLocal()
            }
        }
    }
}
