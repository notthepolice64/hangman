package com.notthepolice64.hangman.settings

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class AppSettings(
    val wallpaperId: String,
    /** Built-in Classic first, then custom rulesets in creation order. */
    val rulesets: List<Ruleset>,
    val activeRulesetId: String,
) {
    val wallpaper: Wallpaper get() = Wallpapers.byId(wallpaperId)
    val activeRuleset: Ruleset get() = rulesets.firstOrNull { it.id == activeRulesetId } ?: Ruleset.CLASSIC
}

/** Local-only settings stored in SharedPreferences. Custom rulesets are a JSON array. */
class SettingsRepository(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(load())
    val state: StateFlow<AppSettings> = _state.asStateFlow()

    fun setWallpaper(id: String) = update { it.copy(wallpaperId = Wallpapers.byId(id).id) }

    fun setActiveRuleset(id: String) = update { s ->
        if (s.rulesets.any { it.id == id }) s.copy(activeRulesetId = id) else s
    }

    /** Adds a new ruleset or replaces the custom one with the same id. Returns its id. */
    fun saveRuleset(name: String, maxChars: Int, maxErrors: Int, id: String? = null): String {
        val newId = id ?: UUID.randomUUID().toString()
        if (newId == Ruleset.CLASSIC.id) return newId
        val r = Ruleset(
            id = newId,
            name = name.trim().ifEmpty { "Custom" }.take(NAME_LIMIT),
            maxChars = maxChars.coerceIn(Ruleset.MIN_CHARS, Ruleset.MAX_CHARS),
            maxErrors = maxErrors.coerceIn(Ruleset.MIN_ERRORS, Ruleset.MAX_ERRORS),
        )
        update { s ->
            val exists = s.rulesets.any { it.id == newId }
            val list = if (exists) s.rulesets.map { if (it.id == newId) r else it } else s.rulesets + r
            s.copy(rulesets = list)
        }
        return newId
    }

    fun deleteRuleset(id: String) = update { s ->
        if (id == Ruleset.CLASSIC.id) return@update s
        s.copy(
            rulesets = s.rulesets.filterNot { it.id == id },
            activeRulesetId = if (s.activeRulesetId == id) Ruleset.CLASSIC.id else s.activeRulesetId,
        )
    }

    private inline fun update(f: (AppSettings) -> AppSettings) {
        val next = f(_state.value)
        if (next != _state.value) {
            _state.value = next
            save(next)
        }
    }

    private fun load(): AppSettings {
        val custom = runCatching {
            val arr = JSONArray(prefs.getString(KEY_RULESETS, "[]"))
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Ruleset(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    maxChars = o.getInt("maxChars").coerceIn(Ruleset.MIN_CHARS, Ruleset.MAX_CHARS),
                    maxErrors = o.getInt("maxErrors").coerceIn(Ruleset.MIN_ERRORS, Ruleset.MAX_ERRORS),
                )
            }.filterNot { it.id == Ruleset.CLASSIC.id }
        }.getOrDefault(emptyList())
        val rulesets = listOf(Ruleset.CLASSIC) + custom
        val active = prefs.getString(KEY_ACTIVE, null)?.takeIf { id -> rulesets.any { it.id == id } }
        return AppSettings(
            wallpaperId = Wallpapers.byId(prefs.getString(KEY_WALLPAPER, null)).id,
            rulesets = rulesets,
            activeRulesetId = active ?: Ruleset.CLASSIC.id,
        )
    }

    private fun save(s: AppSettings) {
        val arr = JSONArray()
        s.rulesets.filterNot { it.builtIn }.forEach { r ->
            arr.put(
                JSONObject()
                    .put("id", r.id)
                    .put("name", r.name)
                    .put("maxChars", r.maxChars)
                    .put("maxErrors", r.maxErrors)
            )
        }
        prefs.edit()
            .putString(KEY_WALLPAPER, s.wallpaperId)
            .putString(KEY_ACTIVE, s.activeRulesetId)
            .putString(KEY_RULESETS, arr.toString())
            .apply()
    }

    companion object {
        const val NAME_LIMIT = 24
        private const val KEY_WALLPAPER = "wallpaper"
        private const val KEY_ACTIVE = "active_ruleset"
        private const val KEY_RULESETS = "rulesets"
    }
}
