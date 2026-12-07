package com.example.domain

import com.example.R
import com.example.data.local.CustomDailyMealEntity
import com.example.data.model.AvailabilityStatus
import com.example.data.model.MealItem
import com.example.data.model.MealTag
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DailyMenuParser {

    private val PRICE_REGEX = Regex("""(?:BZ\$|\$)?\s*(\d+(?:\.\d{1,2})?)""")
    private val HTML_TAG_REGEX = Regex("<[^>]+>")

    fun parseTextMenu(
        rawText: String,
        vendorId: String,
        sourceChannel: String = "Text / WhatsApp Paste"
    ): List<CustomDailyMealEntity> {
        val now = System.currentTimeMillis()
        val lines = rawText
            .split("\n", ";")
            .map { it.trim().trimStart('-', '*', '•', ' ') }
            .filter { it.length >= 3 }

        return lines.mapIndexedNotNull { idx, line ->
            val isSoldOut = line.contains("sold out", ignoreCase = true) ||
                line.contains("[out]", ignoreCase = true)
            val isSpecial = line.contains("special", ignoreCase = true) ||
                line.contains("[special]", ignoreCase = true)

            val priceMatch = PRICE_REGEX.findAll(line).lastOrNull()
            val parsedPrice = priceMatch?.groupValues?.getOrNull(1)?.toDoubleOrNull() ?: 15.0

            val cleanedTitle = line
                .replace(Regex("""\[(?:special|sold out|out)\]""", RegexOption.IGNORE_CASE), "")
                .replace(Regex("""(?:sold out|today's special)""", RegexOption.IGNORE_CASE), "")
                .let { text ->
                    if (priceMatch != null) {
                        text.replaceRange(
                            priceMatch.range.first.coerceIn(0, text.length),
                            (priceMatch.range.last + 1).coerceIn(0, text.length),
                            ""
                        )
                    } else {
                        text
                    }
                }
                .trim(' ', '-', ':', '|', ',', '.')

            if (cleanedTitle.length < 2) return@mapIndexedNotNull null

            val stableKey = "custom_${vendorId}_${cleanedTitle.lowercase().replace(Regex("[^a-z0-9]+"), "_").take(28)}"
            CustomDailyMealEntity(
                id = stableKey,
                vendorId = vendorId,
                title = cleanedTitle,
                description = "Uploaded via $sourceChannel • Fresh today from kitchen.",
                priceBzd = parsedPrice.coerceIn(2.0, 250.0),
                availability = if (isSoldOut) AvailabilityStatus.SOLD_OUT.name else AvailabilityStatus.AVAILABLE_TODAY.name,
                isDailySpecial = isSpecial,
                sourceChannel = sourceChannel,
                createdAtMillis = now + idx
            )
        }
    }

    suspend fun fetchMenuTextFromUrl(rawUrl: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val trimmed = rawUrl.trim()
            require(trimmed.startsWith("https://", ignoreCase = true) || trimmed.startsWith("http://", ignoreCase = true)) {
                "Enter a valid http:// or https:// menu URL."
            }
            val conn = (URL(trimmed).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 8_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "KainaBitesMenuSync/1.0")
            }
            try {
                val code = conn.responseCode
                if (code !in 200..299) {
                    error("Web link returned HTTP $code — paste your menu text directly instead.")
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val plain = body
                    .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
                    .replace(Regex("</p>|</li>|</tr>|</div>", RegexOption.IGNORE_CASE), "\n")
                    .replace(HTML_TAG_REGEX, " ")
                    .lines()
                    .map { it.trim().replace(Regex("\\s+"), " ") }
                    .filter { line -> line.length in 4..90 && PRICE_REGEX.containsMatchIn(line) }
                    .take(10)
                    .joinToString("\n")
                if (plain.isBlank()) {
                    error("No priced menu lines detected on that page. Copy & paste your text menu above.")
                }
                plain
            } finally {
                conn.disconnect()
            }
        }
    }

    fun toMealItem(entity: CustomDailyMealEntity): MealItem {
        val lower = entity.title.lowercase()
        val inferredTags = buildList {
            add(MealTag.BELIZEAN_LOCAL)
            if ("hudut" in lower || "garifuna" in lower || "sere" in lower || "bundiga" in lower) add(MealTag.GARIFUNA)
            if ("fish" in lower || "snapper" in lower || "conch" in lower || "shrimp" in lower || "lobster" in lower) {
                add(MealTag.SEAFOOD)
                add(MealTag.PESCATARIAN)
            }
            if ("vegan" in lower || "ital" in lower) add(MealTag.VEGAN)
            if ("spicy" in lower || "habanero" in lower || "chili" in lower) add(MealTag.SPICY)
            if ("fried" in lower || "crispy" in lower || "crunchy" in lower) add(MealTag.CRISPY)
            if (entity.priceBzd <= 16.0) add(MealTag.BUDGET)
            add(MealTag.LUNCH)
        }.distinct()

        val imageRes = when {
            "hudut" in lower || "sere" in lower || "bundiga" in lower || "fish" in lower -> R.drawable.img_dish_hudut_1796681654022
            "conch" in lower || "fritter" in lower || "taco" in lower || "garnache" in lower || "ceviche" in lower -> R.drawable.img_dish_conch_fritters_1796681656505
            else -> R.drawable.img_hero_belize_feast_1796681655421
        }

        val avail = enumValues<AvailabilityStatus>()
            .firstOrNull { it.name == entity.availability }
            ?: AvailabilityStatus.AVAILABLE_TODAY

        return MealItem(
            id = entity.id,
            vendorId = entity.vendorId,
            title = entity.title,
            description = entity.description,
            priceBzd = entity.priceBzd,
            prepMinutes = 18,
            tags = inferredTags,
            localAliases = lower.split(Regex("\\W+")).filter { it.length >= 3 } + listOf("daily upload", "live menu"),
            containsPork = "pork" in lower || "cerdo" in lower,
            isSeafood = MealTag.SEAFOOD in inferredTags,
            defaultAvailability = avail,
            defaultDailySpecial = entity.isDailySpecial,
            isGraceKennedySponsored = false,
            imageRes = imageRes,
            popularityScore = 94
        )
    }
}
