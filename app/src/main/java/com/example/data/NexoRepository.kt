package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CommunicationCard
import com.example.model.DefaultNexoData
import com.example.model.HapticPattern
import com.example.model.NexoPersistedState
import com.example.model.NoiseType
import com.example.model.RoutineItem
import com.example.model.RoutineStep
import com.example.model.SensoryAutoprofile
import com.example.model.SensoryLoadLevel
import com.example.model.SensoryMapPlace
import com.example.model.SensoryProfile
import com.example.model.VisualPalette
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.nexoDataStore: DataStore<Preferences> by preferencesDataStore(name = "nexo_sensorial_prefs")

class NexoRepository(private val context: Context) {

    private val stateJsonKey = stringPreferencesKey("nexo_state_json_v1")

    val persistedState: Flow<NexoPersistedState> = context.nexoDataStore.data.map { prefs ->
        val raw = prefs[stateJsonKey]
        if (raw.isNullOrBlank()) {
            NexoPersistedState()
        } else {
            runCatching { decodeJson(raw) }.getOrElse { NexoPersistedState() }
        }
    }

    suspend fun saveState(state: NexoPersistedState) {
        val json = encodeJson(state)
        context.nexoDataStore.edit { prefs ->
            prefs[stateJsonKey] = json
        }
    }

    fun exportToJson(state: NexoPersistedState): String = encodeJson(state, pretty = true)

    fun importFromJson(rawJson: String): Result<NexoPersistedState> = runCatching {
        decodeJson(rawJson)
    }

    private fun encodeJson(state: NexoPersistedState, pretty: Boolean = false): String {
        val root = JSONObject().apply {
            put("activeProfileId", state.activeProfileId)
            put("pauseProfileId", state.pauseProfileId)
            put("isDarkTheme", state.isDarkTheme)
            put("reducedMotion", state.reducedMotion)
            put("showSimulator", state.showSimulator)
            put("hasCompletedOnboarding", state.hasCompletedOnboarding)
            put("visualPalette", state.visualPalette.name)

            put("autoprofile", JSONObject().apply {
                put("displayName", state.autoprofile.displayName)
                put("schoolOrGroup", state.autoprofile.schoolOrGroup)
                put("referenceContact", state.autoprofile.referenceContact)
                put("preferredCommunication", state.autoprofile.preferredCommunication)
                put("auditorySensitivity", state.autoprofile.auditorySensitivity)
                put("visualSensitivity", state.autoprofile.visualSensitivity)
                put("tactileSensitivity", state.autoprofile.tactileSensitivity)
                put("movementPreference", state.autoprofile.movementPreference)
                put("preferredNotes", state.autoprofile.preferredNotes)
            })

            put("profiles", JSONArray().apply {
                state.profiles.forEach { p ->
                    put(JSONObject().apply {
                        put("id", p.id)
                        put("name", p.name)
                        put("subtitle", p.subtitle)
                        put("accentColorHex", p.accentColorHex)
                        put("isCustom", p.isCustom)
                        put("audioAttenuationDb", p.audioAttenuationDb)
                        put("voiceFocus", p.voiceFocus)
                        put("noiseType", p.noiseType.name)
                        put("noiseLevel", p.noiseLevel)
                        put("lightKelvin", p.lightKelvin)
                        put("lightBrightness", p.lightBrightness)
                        put("lensTintPercent", p.lensTintPercent)
                        put("hapticIntensity", p.hapticIntensity)
                        put("hapticPattern", p.hapticPattern.name)
                    })
                }
            })

            put("routines", JSONArray().apply {
                state.routines.forEach { r ->
                    put(JSONObject().apply {
                        put("id", r.id)
                        put("title", r.title)
                        put("schedule", r.schedule)
                        put("linkedProfileId", r.linkedProfileId)
                        put("steps", JSONArray().apply {
                            r.steps.forEach { s ->
                                put(JSONObject().apply {
                                    put("id", s.id)
                                    put("text", s.text)
                                    put("done", s.done)
                                })
                            }
                        })
                    })
                }
            })

            put("places", JSONArray().apply {
                state.places.forEach { pl ->
                    put(JSONObject().apply {
                        put("id", pl.id)
                        put("name", pl.name)
                        put("category", pl.category)
                        put("loadLevel", pl.loadLevel.name)
                        put("lightNote", pl.lightNote)
                        put("soundNote", pl.soundNote)
                        put("linkedProfileId", pl.linkedProfileId)
                    })
                }
            })

            put("communicationCards", JSONArray().apply {
                state.communicationCards.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("text", c.text)
                        put("category", c.category)
                        put("isCustom", c.isCustom)
                    })
                }
            })
        }
        return if (pretty) root.toString(2) else root.toString()
    }

    private fun decodeJson(raw: String): NexoPersistedState {
        val root = JSONObject(raw)
        val profilesArr = root.optJSONArray("profiles")
        val profiles = if (profilesArr != null && profilesArr.length() > 0) {
            (0 until profilesArr.length()).map { idx ->
                val o = profilesArr.getJSONObject(idx)
                SensoryProfile(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    subtitle = o.optString("subtitle", "Combinación guardada"),
                    accentColorHex = o.optLong("accentColorHex", 0xFF5C8D76),
                    isCustom = o.optBoolean("isCustom", false),
                    audioAttenuationDb = o.optInt("audioAttenuationDb", -20),
                    voiceFocus = o.optBoolean("voiceFocus", true),
                    noiseType = enumValueOrDefault(o.optString("noiseType"), NoiseType.PINK),
                    noiseLevel = o.optInt("noiseLevel", 25),
                    lightKelvin = o.optInt("lightKelvin", 2700),
                    lightBrightness = o.optInt("lightBrightness", 55),
                    lensTintPercent = o.optInt("lensTintPercent", 35),
                    hapticIntensity = o.optInt("hapticIntensity", 40),
                    hapticPattern = enumValueOrDefault(o.optString("hapticPattern"), HapticPattern.SOFT)
                )
            }
        } else {
            DefaultNexoData.defaultProfiles
        }

        val routinesArr = root.optJSONArray("routines")
        val routines = if (routinesArr != null) {
            (0 until routinesArr.length()).map { idx ->
                val o = routinesArr.getJSONObject(idx)
                val stepsArr = o.optJSONArray("steps")
                val steps = if (stepsArr != null) {
                    (0 until stepsArr.length()).map { sIdx ->
                        val so = stepsArr.getJSONObject(sIdx)
                        RoutineStep(
                            id = so.getString("id"),
                            text = so.getString("text"),
                            done = so.optBoolean("done", false)
                        )
                    }
                } else emptyList()
                RoutineItem(
                    id = o.getString("id"),
                    title = o.getString("title"),
                    schedule = o.optString("schedule", ""),
                    linkedProfileId = o.optString("linkedProfileId", "enfoque"),
                    steps = steps
                )
            }
        } else {
            DefaultNexoData.defaultRoutines
        }

        val placesArr = root.optJSONArray("places")
        val places = if (placesArr != null) {
            (0 until placesArr.length()).map { idx ->
                val o = placesArr.getJSONObject(idx)
                SensoryMapPlace(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    category = o.optString("category", "Lugar"),
                    loadLevel = enumValueOrDefault(o.optString("loadLevel"), SensoryLoadLevel.MEDIUM),
                    lightNote = o.optString("lightNote", ""),
                    soundNote = o.optString("soundNote", ""),
                    linkedProfileId = o.optString("linkedProfileId", "enfoque")
                )
            }
        } else {
            DefaultNexoData.defaultPlaces
        }

        val cardsArr = root.optJSONArray("communicationCards")
        val cards = if (cardsArr != null && cardsArr.length() > 0) {
            (0 until cardsArr.length()).map { idx ->
                val o = cardsArr.getJSONObject(idx)
                CommunicationCard(
                    id = o.getString("id"),
                    text = o.getString("text"),
                    category = o.optString("category", "General"),
                    isCustom = o.optBoolean("isCustom", false)
                )
            }
        } else {
            DefaultNexoData.defaultCommunicationCards
        }

        val autoObj = root.optJSONObject("autoprofile")
        val autoprofile = if (autoObj != null) {
            SensoryAutoprofile(
                displayName = autoObj.optString("displayName", ""),
                schoolOrGroup = autoObj.optString("schoolOrGroup", ""),
                referenceContact = autoObj.optString("referenceContact", ""),
                preferredCommunication = autoObj.optString("preferredCommunication", "Mixto"),
                auditorySensitivity = autoObj.optInt("auditorySensitivity", 3).coerceIn(1, 5),
                visualSensitivity = autoObj.optInt("visualSensitivity", 3).coerceIn(1, 5),
                tactileSensitivity = autoObj.optInt("tactileSensitivity", 3).coerceIn(1, 5),
                movementPreference = autoObj.optInt("movementPreference", 3).coerceIn(1, 5),
                preferredNotes = autoObj.optString("preferredNotes", "")
            )
        } else {
            SensoryAutoprofile()
        }

        val activeId = root.optString("activeProfileId", "enfoque")
        val validActiveId = if (profiles.any { it.id == activeId }) activeId else profiles.first().id
        val pauseId = root.optString("pauseProfileId", "descompresion")
        val validPauseId = if (profiles.any { it.id == pauseId }) pauseId else profiles.last().id

        return NexoPersistedState(
            activeProfileId = validActiveId,
            pauseProfileId = validPauseId,
            profiles = profiles,
            routines = routines,
            places = places,
            communicationCards = cards,
            autoprofile = autoprofile,
            isDarkTheme = root.optBoolean("isDarkTheme", true),
            reducedMotion = root.optBoolean("reducedMotion", false),
            showSimulator = root.optBoolean("showSimulator", true),
            hasCompletedOnboarding = root.optBoolean("hasCompletedOnboarding", false),
            visualPalette = enumValueOrDefault(root.optString("visualPalette"), VisualPalette.DEFAULT)
        )
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(name: String, default: T): T {
        return runCatching { enumValueOf<T>(name) }.getOrDefault(default)
    }
}
