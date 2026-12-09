package com.example.data

import android.util.Log
import com.example.model.Goal
import com.example.model.GoalCategory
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

data class SuggestedGoalPlan(
    val refinedDescription: String,
    val suggestedTargetTimeframe: String,
    val milestones: List<String>
)

data class CoachTurn(
    val isUser: Boolean,
    val text: String
)

class AiGoalRepository {

    private val planSchema = Schema.obj(
        properties = mapOf(
            "refinedDescription" to Schema.string(
                description = "A concise, motivating Persian description for the goal (max 300 chars)."
            ),
            "suggestedTargetTimeframe" to Schema.string(
                description = "A short realistic Persian timeframe label (max 35 chars, e.g. تا پایان این فصل)."
            ),
            "milestones" to Schema.array(
                items = Schema.string(description = "A concrete actionable Persian step (max 70 chars)."),
                description = "4 to 6 ordered actionable milestone steps in Persian."
            )
        )
    )

    private val coachSystemInstruction: Content = content {
        text(
            "تو یک مربی حرفه‌ای برنامه‌ریزی و دستیابی به اهداف در برنامه فارسی «لیست اهداف» هستی. " +
                "همیشه به زبان فارسی روان، محترمانه، کاربردی و انگیزشی پاسخ بده. " +
                "پاسخ‌ها را کوتاه، ساختاریافته (با بولت یا شماره‌گذاری) و متمرکز بر اقدام‌های عملی ارائه کن."
        )
    }

    private fun createPlanModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = planSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun createCoachModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = coachSystemInstruction,
            generationConfig = generationConfig {
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryPlanModel by lazy {
        createPlanModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackPlanModel by lazy {
        createPlanModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val primaryCoachModel by lazy {
        createCoachModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackCoachModel by lazy {
        createCoachModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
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

    suspend fun generateGoalPlan(
        title: String,
        description: String,
        category: GoalCategory
    ): SuggestedGoalPlan {
        val prompt = buildString {
            appendLine("برای هدف زیر یک برنامه عملی دقیق به زبان فارسی تولید کن:")
            appendLine("عنوان هدف: ${title.trim()}")
            appendLine("دسته‌بندی: ${category.persianLabel}")
            if (description.isNotBlank()) {
                appendLine("توضیحات کاربر: ${description.trim()}")
            }
            appendLine("قواعد:")
            appendLine("- بین ۴ تا ۶ زیرمرحله دقیق و اجرایی بنویس که هر کدام کمتر از ۷۰ کاراکتر باشد.")
            appendLine("- بازه زمانی پیشنهادی کوتاه و واقعی باشد (کمتر از ۳۵ کاراکتر).")
            appendLine("- توضیح انگیزشی و کاربردی کوتاه باشد (کمتر از ۳۰۰ کاراکتر).")
        }

        val jsonString = runWithFallback(
            primary = primaryPlanModel,
            fallback = fallbackPlanModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("پاسخی از هوش مصنوعی دریافت نشد.")
        }

        val json = JSONObject(jsonString)
        val refinedDesc = json.optString("refinedDescription", "").trim().take(500)
        val targetTimeframe = json.optString("suggestedTargetTimeframe", "").trim().take(40)
        val milestonesArray = json.optJSONArray("milestones")
        val parsedMilestones = buildList {
            if (milestonesArray != null) {
                for (i in 0 until milestonesArray.length()) {
                    val item = milestonesArray.optString(i, "").trim().take(80)
                    if (item.isNotEmpty() && item !in this) {
                        add(item)
                    }
                    if (size >= 12) break
                }
            }
        }

        if (parsedMilestones.isEmpty()) {
            throw IllegalStateException("زیرمرحله‌ای از مدل دریافت نشد. لطفاً دوباره تلاش کنید.")
        }

        return SuggestedGoalPlan(
            refinedDescription = refinedDesc,
            suggestedTargetTimeframe = targetTimeframe,
            milestones = parsedMilestones
        )
    }

    suspend fun streamCoachReply(
        history: List<CoachTurn>,
        userPrompt: String,
        goalsContext: List<Goal>,
        onStreamingText: (String) -> Unit
    ): String {
        val sdkHistory = history.map { turn ->
            content(if (turn.isUser) "user" else "model") {
                text(turn.text)
            }
        }

        val enrichedPrompt = if (history.isEmpty() && goalsContext.isNotEmpty()) {
            val summary = goalsContext.take(15).joinToString(separator = "\n") { goal ->
                "- ${goal.title} | دسته: ${goal.categoryEnum().persianLabel} | اولویت: ${goal.priorityEnum().persianLabel} | پیشرفت: ${goal.progress}% | تکمیل: ${if (goal.completed) "بله" else "خیر"}"
            }
            "لیست اهداف فعلی من:\n$summary\n\nدرخواست من: $userPrompt"
        } else {
            userPrompt
        }

        val replyText = runWithFallback(
            primary = primaryCoachModel,
            fallback = fallbackCoachModel
        ) { model ->
            val chat = model.startChat(history = sdkHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(enrichedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onStreamingText(accumulated.toString())
                }
            }
            accumulated.toString()
        }

        if (replyText.isBlank()) {
            throw IllegalStateException("پاسخ خالی از مربی هوشمند دریافت شد.")
        }
        return replyText
    }

    private companion object {
        const val TAG = "AiGoalRepository"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L

        val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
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
    }
}
