package com.example.data

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.scriptDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "script_app_prefs")

data class ScriptShortcut(val url: String, val title: String)

data class ScriptConfig(
  val activeUrl: String = ScriptPreferencesRepository.DEFAULT_SCRIPT_URL,
  val activeTitle: String = ScriptPreferencesRepository.DEFAULT_APP_TITLE,
  val isFullscreen: Boolean = true,
  val shortcuts: List<ScriptShortcut> = emptyList(),
)

class ScriptPreferencesRepository(private val context: Context) {

  private object Keys {
    val ACTIVE_URL = stringPreferencesKey("active_url")
    val ACTIVE_TITLE = stringPreferencesKey("active_title")
    val IS_FULLSCREEN = booleanPreferencesKey("is_fullscreen")
    val SHORTCUTS_JSON = stringPreferencesKey("shortcuts_json")
  }

  val configFlow: Flow<ScriptConfig> =
    context.scriptDataStore.data.map { prefs ->
      val savedUrl = prefs[Keys.ACTIVE_URL].orEmpty().ifBlank { DEFAULT_SCRIPT_URL }
      val savedTitle = prefs[Keys.ACTIVE_TITLE].orEmpty().ifBlank { DEFAULT_APP_TITLE }
      val fullscreen = prefs[Keys.IS_FULLSCREEN] ?: true
      val shortcuts = parseShortcuts(prefs[Keys.SHORTCUTS_JSON])
      ScriptConfig(
        activeUrl = savedUrl,
        activeTitle = savedTitle,
        isFullscreen = fullscreen,
        shortcuts = shortcuts,
      )
    }

  suspend fun saveActiveConfig(url: String, title: String, isFullscreen: Boolean) {
    val cleanUrl = normalizeUrl(url)
    val cleanTitle = title.trim().ifBlank { deriveDefaultTitle(cleanUrl) }

    context.scriptDataStore.edit { prefs ->
      prefs[Keys.ACTIVE_URL] = cleanUrl
      prefs[Keys.ACTIVE_TITLE] = cleanTitle
      prefs[Keys.IS_FULLSCREEN] = isFullscreen

      val existing = parseShortcuts(prefs[Keys.SHORTCUTS_JSON]).toMutableList()
      existing.removeAll { it.url.equals(cleanUrl, ignoreCase = true) }
      existing.add(0, ScriptShortcut(url = cleanUrl, title = cleanTitle))
      val trimmed = existing.take(MAX_SHORTCUTS)
      prefs[Keys.SHORTCUTS_JSON] = encodeShortcuts(trimmed)
    }
  }

  suspend fun selectShortcut(shortcut: ScriptShortcut) {
    context.scriptDataStore.edit { prefs ->
      prefs[Keys.ACTIVE_URL] = shortcut.url
      prefs[Keys.ACTIVE_TITLE] = shortcut.title
    }
  }

  suspend fun removeShortcut(url: String) {
    context.scriptDataStore.edit { prefs ->
      val existing = parseShortcuts(prefs[Keys.SHORTCUTS_JSON]).toMutableList()
      existing.removeAll { it.url.equals(url, ignoreCase = true) }
      prefs[Keys.SHORTCUTS_JSON] = encodeShortcuts(existing)
    }
  }

  private fun parseShortcuts(rawJson: String?): List<ScriptShortcut> {
    if (rawJson.isNullOrBlank()) return emptyList()
    return try {
      val array = JSONArray(rawJson)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.optJSONObject(i) ?: continue
          val url = obj.optString("url").trim()
          val title = obj.optString("title").trim()
          if (url.isNotEmpty()) {
            add(ScriptShortcut(url = url, title = title.ifBlank { deriveDefaultTitle(url) }))
          }
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  private fun encodeShortcuts(shortcuts: List<ScriptShortcut>): String {
    val array = JSONArray()
    shortcuts.forEach { item ->
      array.put(
        JSONObject().apply {
          put("url", item.url)
          put("title", item.title)
        }
      )
    }
    return array.toString()
  }

  companion object {
    const val DEFAULT_SCRIPT_URL =
      "https://script.google.com/macros/s/AKfycbyzHJ5Fnus3FY0XdACupovkCxdqNgUC3rmlmapuJ_JJV1mkL3AChe4hTMnUX2VgYpPdFQ/exec"
    const val DEFAULT_APP_TITLE = "Mata Elang"
    private const val MAX_SHORTCUTS = 8

    fun normalizeUrl(raw: String): String {
      val trimmed = raw.trim()
      if (trimmed.isEmpty()) return ""
      return if (
        trimmed.startsWith("https://", ignoreCase = true) ||
          trimmed.startsWith("http://", ignoreCase = true)
      ) {
        trimmed
      } else {
        "https://$trimmed"
      }
    }

    fun isValidWebUrl(raw: String): Boolean {
      val normalized = normalizeUrl(raw)
      if (normalized.isBlank()) return false
      return try {
        val uri = Uri.parse(normalized)
        val scheme = uri.scheme?.lowercase()
        (scheme == "https" || scheme == "http") && !uri.host.isNullOrBlank()
      } catch (_: Exception) {
        false
      }
    }

    fun deriveDefaultTitle(url: String): String {
      return if (url.contains("script.google.com", ignoreCase = true)) {
        "Google Script App"
      } else {
        try {
          Uri.parse(url).host?.removePrefix("www.") ?: DEFAULT_APP_TITLE
        } catch (_: Exception) {
          DEFAULT_APP_TITLE
        }
      }
    }
  }
}
