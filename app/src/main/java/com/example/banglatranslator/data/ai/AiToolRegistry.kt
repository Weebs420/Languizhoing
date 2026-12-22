package com.example.banglatranslator.data.ai

enum class AiToolId(
    val id: String,
    val description: String,
    val mutatesLearnerRecord: Boolean,
    val allowedKeys: Set<String>,
    val requiredKeys: Set<String>
) {
    SAVE_VOCAB_WORD(
        id = "save_vocab_word",
        description = "Save a translated word or phrase into local Vocab & SRS review.",
        mutatesLearnerRecord = true,
        allowedKeys = setOf("word", "meaning", "example", "pos"),
        requiredKeys = setOf("word", "meaning")
    ),
    LOG_RECURRING_ERROR(
        id = "log_recurring_error",
        description = "Record an evidenced language error pattern after validation.",
        mutatesLearnerRecord = true,
        allowedKeys = setOf("pattern", "learnerExample", "explanation", "languageCode", "skill"),
        requiredKeys = setOf("pattern", "explanation", "languageCode")
    ),
    SPEAK_TEXT(
        id = "speak_text",
        description = "Read short target-language text aloud via TTS.",
        mutatesLearnerRecord = false,
        allowedKeys = setOf("text", "languageCode"),
        requiredKeys = setOf("text", "languageCode")
    ),
    SCHEDULE_FLASHCARD_REVIEW(
        id = "schedule_flashcard_review",
        description = "Update SM-2 due timing for an existing saved flashcard.",
        mutatesLearnerRecord = true,
        allowedKeys = setOf("wordId", "rating"),
        requiredKeys = setOf("wordId", "rating")
    );

    companion object {
        fun byId(rawId: String): AiToolId? =
            entries.firstOrNull { it.id.equals(rawId.trim(), ignoreCase = true) }
    }
}

sealed interface ToolValidationResult {
    data class Allowed(
        val tool: AiToolId,
        val sanitizedArgs: Map<String, String>,
        val requiresExplicitValidation: Boolean
    ) : ToolValidationResult

    data class Denied(
        val code: String,
        val reason: String
    ) : ToolValidationResult
}

/**
 * Least-privilege tool permission & schema validator.
 * Blocks unknown tools, unexpected arguments, oversized inputs, and invalid enum values
 * before any local repository or cloud write can execute.
 */
object AiToolRegistry {

    private const val MAX_ARG_VALUE_LENGTH = 500
    private val ALLOWED_RATINGS = setOf("AGAIN", "HARD", "GOOD", "EASY")
    private val ALLOWED_LANG_CODES = setOf(
        "bn", "en", "en-US", "en-GB", "es", "ar", "hi", "fr", "de", "ja", "ur", "zh", "ko", "pt", "it", "tr", "ru"
    )

    fun validateCall(
        rawToolId: String,
        rawArgs: Map<String, String>,
        allowLearnerRecordWrites: Boolean = true
    ): ToolValidationResult {
        val tool = AiToolId.byId(rawToolId)
            ?: return ToolValidationResult.Denied("UNKNOWN_TOOL", "Tool '$rawToolId' is not allowlisted.")

        if (tool.mutatesLearnerRecord && !allowLearnerRecordWrites) {
            return ToolValidationResult.Denied(
                "WRITE_NOT_PERMITTED",
                "Tool '${tool.id}' modifies learner records and is not permitted in this context."
            )
        }

        val unknownKeys = rawArgs.keys.filterNot { it in tool.allowedKeys }
        if (unknownKeys.isNotEmpty()) {
            return ToolValidationResult.Denied(
                "UNEXPECTED_ARGUMENTS",
                "Tool '${tool.id}' received disallowed arguments: ${unknownKeys.joinToString()}."
            )
        }

        val sanitized = mutableMapOf<String, String>()
        for ((key, rawValue) in rawArgs) {
            val cleaned = rawValue.trim()
            if (cleaned.length > MAX_ARG_VALUE_LENGTH) {
                return ToolValidationResult.Denied(
                    "ARGUMENT_TOO_LONG",
                    "Argument '$key' exceeds $MAX_ARG_VALUE_LENGTH characters."
                )
            }
            if (cleaned.isNotEmpty()) {
                sanitized[key] = cleaned
            }
        }

        val missing = tool.requiredKeys.filterNot { sanitized.containsKey(it) }
        if (missing.isNotEmpty()) {
            return ToolValidationResult.Denied(
                "MISSING_ARGUMENTS",
                "Tool '${tool.id}' is missing required arguments: ${missing.joinToString()}."
            )
        }

        sanitized["languageCode"]?.let { code ->
            if (code !in ALLOWED_LANG_CODES) {
                return ToolValidationResult.Denied(
                    "INVALID_LANGUAGE_CODE",
                    "Unsupported language code '$code'."
                )
            }
        }

        if (tool == AiToolId.SCHEDULE_FLASHCARD_REVIEW) {
            val wordId = sanitized["wordId"]?.toIntOrNull()
            val rating = sanitized["rating"]?.uppercase()
            if (wordId == null || wordId <= 0) {
                return ToolValidationResult.Denied("INVALID_WORD_ID", "wordId must be a positive integer.")
            }
            if (rating == null || rating !in ALLOWED_RATINGS) {
                return ToolValidationResult.Denied("INVALID_RATING", "Unsupported flashcard rating.")
            }
            sanitized["rating"] = rating
        }

        return ToolValidationResult.Allowed(
            tool = tool,
            sanitizedArgs = sanitized,
            requiresExplicitValidation = tool.mutatesLearnerRecord
        )
    }
}
