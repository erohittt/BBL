package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "LibraryAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class AiReply(
    val text: String,
    val modelName: String
)

class LibraryAiService {

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionText: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content {
            text(systemInstructionText)
        }
    )

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun runStreamingWithFailover(
        systemInstruction: String,
        onChunk: (partialText: String, activeModel: String) -> Unit,
        executeStream: suspend (model: GenerativeModel, onDelta: (String) -> Unit) -> Unit
    ): AiReply {
        val primary = createModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemInstruction)
        try {
            val buffer = StringBuilder()
            withTimeout(PRIMARY_TIMEOUT_MS) {
                executeStream(primary) { delta ->
                    buffer.append(delta)
                    onChunk(buffer.toString(), PRIMARY_MODEL)
                }
            }
            return AiReply(buffer.toString().trim(), PRIMARY_MODEL)
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over to $FALLBACK_MODEL", e)
        }

        val fallback = createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemInstruction)
        val fallbackBuffer = StringBuilder()
        withTimeout(FALLBACK_TIMEOUT_MS) {
            executeStream(fallback) { delta ->
                fallbackBuffer.append(delta)
                onChunk(fallbackBuffer.toString(), FALLBACK_MODEL)
            }
        }
        return AiReply(fallbackBuffer.toString().trim(), FALLBACK_MODEL)
    }

    suspend fun streamMentorChat(
        studentName: String,
        examLabel: String,
        history: List<Content>,
        promptText: String,
        attachedImage: Bitmap?,
        onChunk: (partialText: String, activeModel: String) -> Unit
    ): AiReply {
        val systemPrompt = "You are the Gemini AI Study Mentor inside Shree Bake Bihari Library. " +
            "Student: $studentName. Target exam: $examLabel. " +
            "Give clear, encouraging, accurate explanations suited for a quiet study library mobile screen. " +
            "Keep answers well-structured and concise."

        val userContent = content("user") {
            if (attachedImage != null) {
                image(attachedImage)
            }
            text(promptText)
        }

        return runStreamingWithFailover(
            systemInstruction = systemPrompt,
            onChunk = onChunk
        ) { model, onDelta ->
            val chat = model.startChat(history = history)
            chat.sendMessageStream(userContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    onDelta(delta)
                }
            }
        }
    }

    suspend fun streamAdminDraft(
        prompt: String,
        onChunk: (partialText: String, activeModel: String) -> Unit
    ): AiReply {
        val systemPrompt = "You are the helpful operations assistant for Shree Bake Bihari Library. " +
            "Keep drafts clear, warm, practical, and ready to paste into WhatsApp."

        return runStreamingWithFailover(
            systemInstruction = systemPrompt,
            onChunk = onChunk
        ) { model, onDelta ->
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    onDelta(delta)
                }
            }
        }
    }
}
