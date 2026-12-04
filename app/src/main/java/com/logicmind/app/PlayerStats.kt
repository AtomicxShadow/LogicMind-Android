package com.logicmind.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

internal data class RecentGameResult(
    val gameName: String,
    val category: String,
    val result: String,
    val ratingChange: Int,
    val playedAt: Long
)

internal data class LogicMindStats(
    val rating: Int = 1000,
    val gamesPlayed: Int = 0,
    val wins: Int = 0,
    val draws: Int = 0,
    val losses: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val categoryRatings: Map<String, Int> = emptyMap(),
    val recentGames: List<RecentGameResult> = emptyList()
) {
    val iqIndex: Int get() = (100 + (rating - 1000) / 20).coerceIn(65, 160)
    val winRate: Int get() = if (gamesPlayed == 0) 0 else (wins * 100.0 / gamesPlayed).roundToInt()
}

internal object PlayerStatsStore {
    private const val PREFS = "logicmind_player_stats"
    private const val KEY_RATING = "rating"
    private const val KEY_GAMES = "games"
    private const val KEY_WINS = "wins"
    private const val KEY_DRAWS = "draws"
    private const val KEY_LOSSES = "losses"
    private const val KEY_STREAK = "streak"
    private const val KEY_BEST = "best"
    private const val KEY_CATEGORIES = "category_ratings"
    private const val KEY_HISTORY = "history"

    fun load(context: Context): LogicMindStats {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val categoriesJson = runCatching { JSONObject(prefs.getString(KEY_CATEGORIES, "{}") ?: "{}") }.getOrDefault(JSONObject())
        val categories = mutableMapOf<String, Int>()
        categoriesJson.keys().forEach { key -> categories[key] = categoriesJson.optInt(key, 1000) }

        val historyJson = runCatching { JSONArray(prefs.getString(KEY_HISTORY, "[]") ?: "[]") }.getOrDefault(JSONArray())
        val history = buildList {
            for (index in 0 until historyJson.length()) {
                val item = historyJson.optJSONObject(index) ?: continue
                add(
                    RecentGameResult(
                        gameName = item.optString("name", "Oyun"),
                        category = item.optString("category", "Genel"),
                        result = item.optString("result", "draw"),
                        ratingChange = item.optInt("change", 0),
                        playedAt = item.optLong("time", 0L)
                    )
                )
            }
        }
        return LogicMindStats(
            rating = prefs.getInt(KEY_RATING, 1000),
            gamesPlayed = prefs.getInt(KEY_GAMES, 0),
            wins = prefs.getInt(KEY_WINS, 0),
            draws = prefs.getInt(KEY_DRAWS, 0),
            losses = prefs.getInt(KEY_LOSSES, 0),
            currentStreak = prefs.getInt(KEY_STREAK, 0),
            bestStreak = prefs.getInt(KEY_BEST, 0),
            categoryRatings = categories,
            recentGames = history
        )
    }

    fun record(
        context: Context,
        gameName: String,
        category: String,
        difficulty: String,
        result: String
    ): LogicMindStats {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val old = load(context)
        val score = when (result) { "win" -> 1.0; "draw" -> 0.5; else -> 0.0 }
        val opponentRating = when (difficulty) {
            "Çok Kolay" -> 800
            "Kolay" -> 925
            "Normal" -> 1000
            "Zor" -> 1125
            else -> 1275
        }
        val kFactor = when {
            old.gamesPlayed < 10 -> 40.0
            old.gamesPlayed < 40 -> 28.0
            else -> 20.0
        }
        val expected = 1.0 / (1.0 + Math.pow(10.0, (opponentRating - old.rating) / 400.0))
        val nextRating = (old.rating + kFactor * (score - expected)).roundToInt().coerceIn(400, 3000)
        val delta = nextRating - old.rating

        val bucket = when {
            category.contains("hafıza", true) -> "Hafıza"
            category.contains("kelime", true) -> "Sözel"
            category.contains("satranç", true) || category.contains("strateji", true) || category.contains("tahta", true) -> "Strateji"
            category.contains("sayı", true) || category.contains("matematik", true) -> "Sayısal"
            category.contains("geometri", true) || category.contains("uzamsal", true) -> "Uzamsal"
            else -> "Mantık"
        }
        val oldCategoryRating = old.categoryRatings[bucket] ?: 1000
        val expectedCategory = 1.0 / (1.0 + Math.pow(10.0, (opponentRating - oldCategoryRating) / 400.0))
        val nextCategoryRating = (oldCategoryRating + kFactor * (score - expectedCategory)).roundToInt().coerceIn(400, 3000)
        val categoryRatings = old.categoryRatings.toMutableMap().apply { put(bucket, nextCategoryRating) }

        val nextWins = old.wins + if (result == "win") 1 else 0
        val nextDraws = old.draws + if (result == "draw") 1 else 0
        val nextLosses = old.losses + if (result == "loss") 1 else 0
        val nextStreak = if (result == "win") old.currentStreak + 1 else 0
        val entry = RecentGameResult(gameName, bucket, result, delta, System.currentTimeMillis())
        val history = (listOf(entry) + old.recentGames).take(12)

        val categoriesJson = JSONObject()
        categoryRatings.forEach { (key, value) -> categoriesJson.put(key, value) }
        val historyJson = JSONArray()
        history.forEach { item ->
            historyJson.put(
                JSONObject()
                    .put("name", item.gameName)
                    .put("category", item.category)
                    .put("result", item.result)
                    .put("change", item.ratingChange)
                    .put("time", item.playedAt)
            )
        }
        prefs.edit()
            .putInt(KEY_RATING, nextRating)
            .putInt(KEY_GAMES, old.gamesPlayed + 1)
            .putInt(KEY_WINS, nextWins)
            .putInt(KEY_DRAWS, nextDraws)
            .putInt(KEY_LOSSES, nextLosses)
            .putInt(KEY_STREAK, nextStreak)
            .putInt(KEY_BEST, maxOf(old.bestStreak, nextStreak))
            .putString(KEY_CATEGORIES, categoriesJson.toString())
            .putString(KEY_HISTORY, historyJson.toString())
            .apply()
        return load(context)
    }

    fun reset(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
