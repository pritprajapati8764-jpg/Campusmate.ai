package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.BreakdownStep
import com.example.data.ChatMessage
import com.example.data.FlashcardItem
import com.example.data.FormulaItem
import com.example.data.NoteBreakdownData
import com.example.data.PracticeQuestion
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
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
import org.json.JSONObject

private const val TAG = "CampusMateAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class CampusMateAiService {

    private val tutorSystemInstruction = content {
        text(
            "You are CampusMate AI, a warm, encouraging, zero-jargon tutor for first-year Indian B.Tech engineering students (Sem 1: Engineering Maths I, Basic Electrical Engineering, C Programming, Engineering Physics). " +
                "Always explain concepts in plain English with everyday analogies, clear step-by-step numericals, and crisp formulas. Keep answers well-structured and easy to scan on a phone screen."
        )
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = tutorSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy {
        createChatModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val breakdownSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Concise topic title"),
            "subtitle" to Schema.string(description = "Short beginner summary subtitle"),
            "steps" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Step heading"),
                        "explanation" to Schema.string(description = "Beginner-friendly plain-English explanation")
                    )
                ),
                description = "2 to 4 sequential beginner-friendly explanation steps"
            ),
            "formulas" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "tag" to Schema.string(description = "Short uppercase category tag"),
                        "expression" to Schema.string(description = "Formula in clean readable ASCII/Unicode math"),
                        "description" to Schema.string(description = "One-line usage tip")
                    )
                ),
                description = "2 key formulas for this topic"
            ),
            "revisionPoints" to Schema.array(
                items = Schema.string(),
                description = "3 short bullet points for a 2-minute exam cheat sheet"
            ),
            "practice" to Schema.obj(
                properties = mapOf(
                    "question" to Schema.string(description = "Beginner multiple-choice exam question"),
                    "options" to Schema.array(
                        items = Schema.string(),
                        description = "Exactly 4 concise answer options"
                    ),
                    "correctIndex" to Schema.integer(description = "0-based index of the correct option (0..3)"),
                    "correctFeedback" to Schema.string(description = "Short explanation shown when answered correctly"),
                    "wrongFeedback" to Schema.string(description = "Helpful hint shown when answered incorrectly")
                )
            )
        )
    )

    private fun breakdownConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = breakdownSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryBreakdownModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            systemInstruction = tutorSystemInstruction,
            generationConfig = breakdownConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackBreakdownModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            systemInstruction = tutorSystemInstruction,
            generationConfig = breakdownConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val flashcardSchema = Schema.obj(
        properties = mapOf(
            "question" to Schema.string(description = "Concise Sem 1 engineering flashcard question"),
            "answer" to Schema.string(description = "Clear 1-2 sentence beginner-friendly answer with formula if helpful")
        )
    )

    private val flashcardModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            systemInstruction = tutorSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = flashcardSchema
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamTutorReply(
        subject: String,
        historyMessages: List<ChatMessage>,
        userQuestion: String,
        beginnerMode: Boolean,
        onPartialText: (String) -> Unit
    ): String {
        val history: List<Content> = historyMessages.takeLast(8).mapNotNull { msg ->
            val combined = buildString {
                if (!msg.analogy.isNullOrBlank()) append("Analogy: ${msg.analogy}\n")
                if (msg.text.isNotBlank()) append(msg.text)
                if (msg.steps.isNotEmpty()) append("\nSteps: " + msg.steps.joinToString("; "))
                if (!msg.formula.isNullOrBlank()) append("\nFormula: ${msg.formula}")
            }.trim()
            if (combined.isBlank()) null
            else content(if (msg.isUser) "user" else "model") { text(combined) }
        }

        val prompt = buildString {
            append("Subject: $subject. ")
            if (beginnerMode) {
                append("Use Beginner Analogy Mode (plain English, simple analogy, step-by-step, and core formula). ")
            }
            append("Student question: $userQuestion")
        }

        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = history)
            val accumulated = StringBuilder()
            chat.sendMessageStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onPartialText(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun analyzeNoteBreakdown(
        subject: String,
        fileOrTopicName: String,
        bitmap: Bitmap?,
        beginnerMode: Boolean
    ): NoteBreakdownData {
        val promptContent = content {
            if (bitmap != null) {
                image(bitmap)
            }
            text(
                buildString {
                    append("Analyze this B.Tech Sem 1 engineering study material for subject '$subject' (title/file: '$fileOrTopicName'). ")
                    if (beginnerMode) {
                        append("Explain everything for a complete beginner with everyday analogies. ")
                    }
                    append("Return structured steps, key formulas, 2-minute revision bullet points, and one 4-option beginner practice MCQ.")
                }
            )
        }

        val jsonString = runWithFallback(primaryBreakdownModel, fallbackBreakdownModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty breakdown response.")
        }

        val root = JSONObject(jsonString)
        val title = root.optString("title", fileOrTopicName).ifBlank { fileOrTopicName }
        val subtitle = root.optString("subtitle", "Analyzed for complete beginners")

        val stepsArray = root.optJSONArray("steps")
        val steps = mutableListOf<BreakdownStep>()
        if (stepsArray != null) {
            for (i in 0 until stepsArray.length()) {
                val obj = stepsArray.getJSONObject(i)
                steps.add(
                    BreakdownStep(
                        stepNumber = i + 1,
                        title = obj.optString("title", "Step ${i + 1}"),
                        explanation = obj.optString("explanation", ""),
                        usesSecondaryBadge = i % 2 == 0
                    )
                )
            }
        }

        val formulasArray = root.optJSONArray("formulas")
        val formulas = mutableListOf<FormulaItem>()
        if (formulasArray != null) {
            for (i in 0 until formulasArray.length()) {
                val obj = formulasArray.getJSONObject(i)
                formulas.add(
                    FormulaItem(
                        tag = obj.optString("tag", "KEY FORMULA").uppercase(),
                        expression = obj.optString("expression", ""),
                        description = obj.optString("description", ""),
                        usesSecondaryTag = i % 2 == 1
                    )
                )
            }
        }

        val revArray = root.optJSONArray("revisionPoints")
        val revisionPoints = mutableListOf<String>()
        if (revArray != null) {
            for (i in 0 until revArray.length()) {
                val pt = revArray.optString(i)
                if (pt.isNotBlank()) revisionPoints.add(pt)
            }
        }

        val pObj = root.optJSONObject("practice")
        val optsArray = pObj?.optJSONArray("options")
        val options = mutableListOf<String>()
        if (optsArray != null) {
            for (i in 0 until optsArray.length()) {
                options.add(optsArray.optString(i))
            }
        }
        val safeOptions = if (options.size == 4) options else listOf("Option A", "Option B", "Option C", "Option D")
        val correctIdx = (pObj?.optInt("correctIndex", 0) ?: 0).coerceIn(0, 3)

        val practice = PracticeQuestion(
            label = "BEGINNER PRACTICE · Q1",
            question = pObj?.optString("question", "Quick check on $title") ?: "Quick check on $title",
            options = safeOptions,
            correctIndex = correctIdx,
            correctFeedback = pObj?.optString("correctFeedback", "Correct! Great job applying the formula.") ?: "Correct!",
            wrongFeedback = pObj?.optString("wrongFeedback", "Not quite—recheck the formula and try again.") ?: "Try again!"
        )

        return NoteBreakdownData(
            subjectTag = "$subject · AI Breakdown",
            title = title,
            subtitle = subtitle,
            isBookmarked = false,
            steps = steps.ifEmpty {
                listOf(BreakdownStep(1, title, subtitle, true))
            },
            formulas = formulas,
            revisionPoints = revisionPoints,
            practice = practice
        )
    }

    suspend fun generateFlashcard(subject: String): FlashcardItem {
        val jsonString = withTimeout(FALLBACK_TIMEOUT_MS) {
            val buffer = StringBuilder()
            flashcardModel.generateContentStream(
                "Generate one fresh, high-yield B.Tech Sem 1 exam flashcard for '$subject' with a concise question and beginner-friendly 1-sentence answer."
            ).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty flashcard.")
        }
        val obj = JSONObject(jsonString)
        return FlashcardItem(
            question = obj.optString("question", "State a key law in $subject."),
            answer = obj.optString("answer", ""),
            subject = subject
        )
    }
}
