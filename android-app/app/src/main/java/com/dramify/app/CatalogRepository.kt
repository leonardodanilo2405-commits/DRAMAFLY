package com.dramify.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

/**
 * Loads real Asian drama posters and additional titles from the public TVmaze API.
 * The app keeps its curated starter catalog available if the network is unavailable.
 */
suspend fun loadExpandedCatalog(base: List<Drama>): List<Drama> = withContext(Dispatchers.IO) {
    val queries = listOf(
        "Lovely Runner", "Queen of Tears", "Hidden Love", "The Untamed",
        "Bad Buddy", "A Tale of Thousand Stars", "Semantic Error", "The Glory",
        "Twinkling Watermelon", "My School President", "Moving", "Cherry Magic",
        "Crash Landing on You", "Business Proposal", "True Beauty", "Goblin",
        "Extraordinary Attorney Woo", "Twenty Five Twenty One", "All of Us Are Dead",
        "Weak Hero Class", "When I Fly Towards You", "Love Between Fairy and Devil",
        "Go Ahead", "KinnPorsche", "Not Me", "I Told Sunset About You",
        "2gether", "F4 Thailand", "Alice in Borderland", "First Love"
    )

    val imagesByTitle = mutableMapOf<String, String>()
    val extras = mutableListOf<Drama>()
    val existing = base.map { normalize(it.title) }.toMutableSet()

    for ((index, query) in queries.withIndex()) {
        var connection: HttpURLConnection? = null
        try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            connection = (URL("https://api.tvmaze.com/search/shows?q=$encoded").openConnection() as HttpURLConnection).apply {
                connectTimeout = 7000
                readTimeout = 7000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "DRAMIFY-Android/1.1")
            }
            if (connection.responseCode == 200) {
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val results = JSONArray(body)
                var selected: org.json.JSONObject? = null
                var selectedScore = -1.0
                for (i in 0 until results.length()) {
                    val show = results.optJSONObject(i)?.optJSONObject("show") ?: continue
                    val name = show.optString("name", "")
                    val score = titleSimilarity(query, name)
                    if (score > selectedScore) {
                        selected = show
                        selectedScore = score
                    }
                }
                val show = selected
                if (show != null && selectedScore >= 0.35) {
                    val name = show.optString("name", query)
                    val image = show.optJSONObject("image")
                    val poster = image?.optString("original")?.takeIf { it.isNotBlank() && it != "null" }
                        ?: image?.optString("medium")?.takeIf { it.isNotBlank() && it != "null" }
                    if (poster != null) imagesByTitle[normalize(query)] = poster

                    val key = normalize(name)
                    if (poster != null && key !in existing && extras.size < 40) {
                        val network = show.optJSONObject("network")?.optJSONObject("country")
                            ?: show.optJSONObject("webChannel")?.optJSONObject("country")
                        val rawCountry = network?.optString("name", "") ?: ""
                        val country = translateCountry(rawCountry)
                        val genres = show.optJSONArray("genres") ?: JSONArray()
                        val genreList = (0 until genres.length()).mapNotNull { genres.optString(it).takeIf(String::isNotBlank) }
                        val premiered = show.optString("premiered", "")
                        val year = premiered.take(4).takeIf { it.length == 4 } ?: "—"
                        val ratingValue = show.optJSONObject("rating")?.optDouble("average", 0.0) ?: 0.0
                        val summary = show.optString("summary", "")
                            .replace(Regex("<[^>]*>"), " ")
                            .replace(Regex("\\s+"), " ")
                            .trim()
                            .take(420)
                        val tags = (genreList + listOf(country)).filter(String::isNotBlank).distinct().take(5)
                        val colorSet = listOf(
                            listOf(androidx.compose.ui.graphics.Color(0xFF435C78), androidx.compose.ui.graphics.Color(0xFFB0C4D8)),
                            listOf(androidx.compose.ui.graphics.Color(0xFF66527D), androidx.compose.ui.graphics.Color(0xFFD9BCEB)),
                            listOf(androidx.compose.ui.graphics.Color(0xFF4D786F), androidx.compose.ui.graphics.Color(0xFFB8D7C7))
                        )[index % 3]
                        extras.add(
                            Drama(
                                id = 10000 + show.optInt("id", index + 1),
                                title = name,
                                originalTitle = name,
                                country = country.ifBlank { "Asia" },
                                year = year,
                                genre = genreList.take(2).joinToString(" · ").ifBlank { "Drama" },
                                rating = if (ratingValue > 0) String.format(Locale.US, "%.1f", ratingValue) else "—",
                                episodes = "Serie",
                                synopsis = summary.ifBlank { "Descubre esta historia asiática en DRAMIFY." },
                                tags = tags.ifEmpty { listOf("Drama", "Asia") },
                                colors = colorSet,
                                posterUrl = poster
                            )
                        )
                        existing.add(key)
                    }
                }
            }
        } catch (_: Exception) {
            // Keep the app usable when the public catalog service is unavailable.
        } finally {
            connection?.disconnect()
        }
        if (index < queries.lastIndex) delay(520)
    }

    val enrichedBase = base.map { drama ->
        val poster = imagesByTitle[normalize(drama.title)]
            ?: imagesByTitle[normalize(drama.originalTitle)]
        if (poster == null) drama else drama.copy(posterUrl = poster)
    }
    enrichedBase + extras
}


/** Search TVmaze on demand so users can discover titles beyond the featured starter list. */
suspend fun searchAsianDramas(query: String): List<Drama> = withContext(Dispatchers.IO) {
    if (query.trim().length < 2) return@withContext emptyList()
    var connection: HttpURLConnection? = null
    try {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        connection = (URL("https://api.tvmaze.com/search/shows?q=$encoded").openConnection() as HttpURLConnection).apply {
            connectTimeout = 7000
            readTimeout = 7000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "DRAMIFY-Android/1.1")
        }
        if (connection.responseCode != 200) return@withContext emptyList()
        val results = JSONArray(connection.inputStream.bufferedReader().use { it.readText() })
        val output = mutableListOf<Drama>()
        for (i in 0 until results.length()) {
            val show = results.optJSONObject(i)?.optJSONObject("show") ?: continue
            val image = show.optJSONObject("image")
            val poster = image?.optString("original")?.takeIf { it.isNotBlank() && it != "null" }
                ?: image?.optString("medium")?.takeIf { it.isNotBlank() && it != "null" }
                ?: continue
            val network = show.optJSONObject("network")?.optJSONObject("country")
                ?: show.optJSONObject("webChannel")?.optJSONObject("country")
            val rawCountry = network?.optString("name", "") ?: ""
            val country = translateCountry(rawCountry)
            val asianCountries = setOf("Corea del Sur", "China", "Tailandia", "Japón", "Taiwán", "Hong Kong", "Filipinas", "Singapur")
            if (country !in asianCountries) continue
            val genres = show.optJSONArray("genres") ?: JSONArray()
            val genreList = (0 until genres.length()).mapNotNull { genres.optString(it).takeIf(String::isNotBlank) }
            val ratingValue = show.optJSONObject("rating")?.optDouble("average", 0.0) ?: 0.0
            val synopsis = show.optString("summary", "").replace(Regex("<[^>]*>"), " ").replace(Regex("\\s+"), " ").trim().take(420)
            val premiered = show.optString("premiered", "")
            val year = premiered.take(4).takeIf { it.length == 4 } ?: "—"
            output.add(
                Drama(
                    id = 20000 + show.optInt("id", i + 1),
                    title = show.optString("name", query),
                    originalTitle = show.optString("name", query),
                    country = country,
                    year = year,
                    genre = genreList.take(2).joinToString(" · ").ifBlank { "Drama" },
                    rating = if (ratingValue > 0) String.format(Locale.US, "%.1f", ratingValue) else "—",
                    episodes = "Serie",
                    synopsis = synopsis.ifBlank { "Descubre esta historia asiática en DRAMIFY." },
                    tags = (genreList + country).distinct().take(5),
                    colors = listOf(androidx.compose.ui.graphics.Color(0xFF435C78), androidx.compose.ui.graphics.Color(0xFFB0C4D8)),
                    posterUrl = poster
                )
            )
        }
        output.distinctBy { normalize(it.title) }.take(20)
    } catch (_: Exception) {
        emptyList()
    } finally {
        connection?.disconnect()
    }
}

private fun normalize(value: String): String =
    value.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]"), "")

private fun titleSimilarity(a: String, b: String): Double {
    val x = normalize(a)
    val y = normalize(b)
    if (x.isBlank() || y.isBlank()) return 0.0
    if (x == y) return 1.0
    if (x.contains(y) || y.contains(x)) return 0.82
    val shorter = minOf(x.length, y.length).toDouble()
    val common = x.toSet().intersect(y.toSet()).size.toDouble()
    return (common / maxOf(x.toSet().union(y.toSet()).size, 1)).coerceAtMost(0.65) * (shorter / maxOf(x.length, y.length))
}

private fun translateCountry(value: String): String = when (value.lowercase(Locale.ROOT)) {
    "south korea", "korea" -> "Corea del Sur"
    "china" -> "China"
    "thailand" -> "Tailandia"
    "japan" -> "Japón"
    "taiwan" -> "Taiwán"
    "hong kong" -> "Hong Kong"
    "philippines" -> "Filipinas"
    "singapore" -> "Singapur"
    else -> value
}
