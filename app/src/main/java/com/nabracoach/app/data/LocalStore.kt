package com.nabracoach.app.data

import android.content.Context
import com.nabracoach.app.model.AppSettings
import com.nabracoach.app.model.SavedEntry
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocalStore(context: Context) {
    private val prefs = context.getSharedPreferences("nabra_coach_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): AppSettings {
        return AppSettings(
            accent = prefs.getString("accent", "US") ?: "US",
            speechRate = prefs.getFloat("speech_rate", 0.95f),
            aiApiKey = prefs.getString("ai_api_key", "") ?: "",
            aiBaseUrl = prefs.getString("ai_base_url", "https://api.openai.com/v1/chat/completions")
                ?: "https://api.openai.com/v1/chat/completions",
            aiModel = prefs.getString("ai_model", "gpt-4o-mini") ?: "gpt-4o-mini"
        )
    }

    fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putString("accent", settings.accent)
            .putFloat("speech_rate", settings.speechRate)
            .putString("ai_api_key", settings.aiApiKey)
            .putString("ai_base_url", settings.aiBaseUrl)
            .putString("ai_model", settings.aiModel)
            .apply()
    }

    fun loadSavedEntries(): List<SavedEntry> {
        val raw = prefs.getString("saved_entries", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<SavedEntry>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    SavedEntry(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        sourceText = obj.getString("sourceText"),
                        naturalEnglish = obj.getString("naturalEnglish"),
                        interviewPro = obj.getString("interviewPro"),
                        shortDirect = obj.getString("shortDirect"),
                        category = obj.getString("category"),
                        timestamp = obj.getLong("timestamp")
                    )
                )
            }
            list.sortedByDescending { it.timestamp }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveEntry(entry: SavedEntry): List<SavedEntry> {
        val current = loadSavedEntries().toMutableList()
        current.removeAll { it.id == entry.id || (it.sourceText == entry.sourceText && it.interviewPro == entry.interviewPro) }
        current.add(0, entry)
        persistEntries(current)
        return current
    }

    fun deleteEntry(id: String): List<SavedEntry> {
        val current = loadSavedEntries().filterNot { it.id == id }
        persistEntries(current)
        return current
    }

    private fun persistEntries(entries: List<SavedEntry>) {
        val arr = JSONArray()
        for (e in entries) {
            arr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("title", e.title)
                    put("sourceText", e.sourceText)
                    put("naturalEnglish", e.naturalEnglish)
                    put("interviewPro", e.interviewPro)
                    put("shortDirect", e.shortDirect)
                    put("category", e.category)
                    put("timestamp", e.timestamp)
                }
            )
        }
        prefs.edit().putString("saved_entries", arr.toString()).apply()
    }

    fun incrementPracticeCount(): Int {
        val count = prefs.getInt("practice_count", 0) + 1
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val lastDay = prefs.getString("last_practice_day", "")
        var streak = prefs.getInt("streak_days", 0)
        if (lastDay != today) {
            streak = if (lastDay.isNullOrBlank()) 1 else streak + 1
        }
        prefs.edit()
            .putInt("practice_count", count)
            .putString("last_practice_day", today)
            .putInt("streak_days", streak)
            .apply()
        return count
    }

    fun getPracticeCount(): Int = prefs.getInt("practice_count", 0)
    fun getStreakDays(): Int = prefs.getInt("streak_days", 0)
}
