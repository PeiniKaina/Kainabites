package com.example.data.ai

import android.util.Log
import com.example.data.local.OrderHistoryEntity
import com.example.data.local.UserPreferencesEntity
import com.example.data.model.MealSearchResult
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.UnknownException
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import java.io.IOException
import java.util.Calendar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiAiRepo"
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
    "timed out",
    "timeout",
    "connection reset"
)

data class AiDiscoveryContext(
    val userPrompt: String,
    val zoneName: String,
    val preferences: UserPreferencesEntity?,
    val recentOrders: List<OrderHistoryEntity>,
    val availableMeals: List<MealSearchResult>
)

data class AiPick(
    val mealResult: MealSearchResult,
    val reasoning: String
)

data class AiRecommendationResult(
    val headline: String,
    val summary: String,
    val picks: List<AiPick>,
    val timeOfDayLabel: String
)

interface AiRepository {
    suspend fun getTellMeWhatToEat(context: AiDiscoveryContext): AiRecommendationResult
}

class GeminiAiRepository : AiRepository {

    private val recommendationSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "Catchy short headline tailored to time of day and Belizean cravings"),
            "summary" to Schema.string(description = "One-sentence explanation referencing user preferences, order history, and nearby availability"),
            "picks" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "mealId" to Schema.string(description = "Exact mealId from the provided availableMeals catalog"),
                        "reasoning" to Schema.string(description = "Concise personalized reason why this dish fits right now")
                    )
                ),
                description = "Top 3 recommended dishes selected strictly from availableMeals"
            )
        )
    )

    private val sharedSystemInstruction = content {
        text(
            "You are KainaBites AI, an expert Belizean culinary discovery concierge. " +
                "Recommend up to 3 dishes strictly from the provided availableMeals list using exact mealId values (for example m_hudut). " +
                "Respect dietary preferences (dislikesPork, veganOnly, glutenFreeOnly, prefersSeafood, lovesSpicy), " +
                "time of day, recent orders, distance, and active daily specials."
        )
    }

    private fun createConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = recommendationSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = createConfig(ThinkingLevel.LOW),
            systemInstruction = sharedSystemInstruction
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = createConfig(ThinkingLevel.MINIMAL),
            systemInstruction = sharedSystemInstruction
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException || e is IOException) {
            return true
        }
        if (e is ServerException || e is UnknownException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                Log.e(TAG, "Primary model non-transient failure [${e::class.java.simpleName}]: ${e.message}", e)
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back [${e::class.java.simpleName}]: ${e.message}", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    override suspend fun getTellMeWhatToEat(context: AiDiscoveryContext): AiRecommendationResult {
        val candidates = context.availableMeals
        if (candidates.isEmpty()) {
            throw IllegalStateException("No available meals found nearby. Try expanding your radius or updating vendor stock.")
        }

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeLabel = when {
            hour < 11 -> "Morning Breakfast Window"
            hour < 15 -> "Midday Lunch Rush"
            hour < 20 -> "Evening Dinner Window"
            else -> "Late-Night Cravings"
        }

        val prefsSummary = context.preferences?.let { p ->
            "prefersSeafood=${p.prefersSeafood}, dislikesPork=${p.dislikesPork}, veganOnly=${p.veganOnly}, glutenFreeOnly=${p.glutenFreeOnly}, lovesSpicy=${p.lovesSpicy}"
        } ?: "none"

        val historySummary = if (context.recentOrders.isEmpty()) {
            "No previous orders"
        } else {
            context.recentOrders.take(4).joinToString("; ") { "${it.mealTitle} from ${it.vendorName}" }
        }

        val catalogLines = candidates.joinToString("\n") { item ->
            "- mealId=${item.meal.id} | title=${item.meal.title} | vendor=${item.vendor.name} | " +
                "priceBZD=${item.meal.priceBzd} | distanceMiles=${"%.1f".format(item.distanceMiles)} | " +
                "etaMin=${item.estimatedMinutes} | dailySpecial=${item.isDailySpecial} | " +
                "tags=${item.meal.tags.joinToString(",") { it.label }}"
        }

        val prompt = """
            User request: "${context.userPrompt}"
            Belize Zone: ${context.zoneName}
            Time of Day: $timeLabel
            Dietary Preferences: $prefsSummary
            Recent Orders: $historySummary
            Available Meals Nearby:
            $catalogLines
        """.trimIndent()

        val rawJson = try {
            runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                val streamed = buffer.toString().trim()
                if (streamed.isNotBlank()) {
                    streamed
                } else {
                    model.generateContent(prompt).text.orEmpty().trim()
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IllegalStateException) {
            val msg = e.message.orEmpty()
            if ("FirebaseApp is not initialized" in msg) {
                Log.e(TAG, "FirebaseApp is not initialized in this build", e)
                throw IllegalStateException(
                    "Ask AI isn't connected in this APK build yet (missing Firebase google-services.json). " +
                        "Rebuild from AI Studio or push app/google-services.json to GitHub. " +
                        "Discover, Map, and Hub search still work offline."
                )
            }
            throw e
        } catch (e: Exception) {
            val msg = e.message.orEmpty()
            if ("app check" in msg.lowercase() || "403" in msg) {
                Log.e(TAG, "Firebase App Check rejected request", e)
                throw IllegalStateException(
                    "Ask AI was blocked by Firebase App Check on this test build. " +
                        "Register this phone's debug token in Firebase Console or install a signed release build."
                )
            }
            throw e
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("Gemini returned an empty response.")
        }

        val json = JSONObject(rawJson)
        val headline = json.optString("headline", "Curated Belizean Picks for $timeLabel")
            .ifBlank { "Curated Belizean Picks for $timeLabel" }
        val summary = json.optString("summary", "Matched to your location, dietary profile, and live kitchen stock.")
            .ifBlank { "Matched to your location, dietary profile, and live kitchen stock." }
        val picksArray = json.optJSONArray("picks")

        val byExactId = candidates.associateBy { it.meal.id }
        val byLowerId = candidates.associateBy { it.meal.id.lowercase() }
        val resolvedPicks = mutableListOf<AiPick>()
        if (picksArray != null) {
            for (i in 0 until picksArray.length()) {
                val obj = picksArray.optJSONObject(i) ?: continue
                val rawMealId = obj.optString("mealId").trim()
                val reasoning = obj.optString("reasoning", "Great match nearby").ifBlank { "Great match nearby" }
                val match = byExactId[rawMealId]
                    ?: byLowerId[rawMealId.lowercase()]
                    ?: candidates.firstOrNull {
                        it.meal.title.equals(rawMealId, ignoreCase = true) ||
                            it.meal.title.contains(rawMealId, ignoreCase = true)
                    }
                if (match != null && resolvedPicks.none { it.mealResult.meal.id == match.meal.id }) {
                    resolvedPicks.add(AiPick(mealResult = match, reasoning = reasoning))
                }
            }
        }

        if (resolvedPicks.isEmpty()) {
            throw IllegalStateException("Gemini response did not include valid nearby meal IDs.")
        }

        return AiRecommendationResult(
            headline = headline,
            summary = summary,
            picks = resolvedPicks,
            timeOfDayLabel = timeLabel
        )
    }
}
