package com.tzionx.voice.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Local-only UI preferences for TzionX Voice: onboarding state, voicemail
 * read/unread tracking, and playback speed persistence. Zero network/cloud state.
 */
object TzionPrefs {
    private const val PREFS_NAME = "tzionx_ui"
    private const val KEY_ONBOARDED = "onboarding_completed"
    private const val KEY_READ_NAMES = "read_recordings"
    private const val KEY_SPEED = "playback_speed"

    private val _readNames = MutableStateFlow<Set<String>>(emptySet())
    val readNames: StateFlow<Set<String>> = _readNames.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    @Volatile
    private var loaded = false

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun ensureLoaded(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val p = prefs(context)
            _readNames.value = p.getStringSet(KEY_READ_NAMES, emptySet())?.toSet() ?: emptySet()
            _playbackSpeed.value = p.getFloat(KEY_SPEED, 1.0f).coerceIn(0.75f, 2.0f)
            loaded = true
        }
    }

    fun isOnboardingCompleted(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ONBOARDED, false)

    fun setOnboardingCompleted(context: Context, completed: Boolean) {
        prefs(context).edit { putBoolean(KEY_ONBOARDED, completed) }
    }

    fun markRead(context: Context, recordingName: String) {
        ensureLoaded(context)
        val current = _readNames.value
        if (recordingName in current) return
        val next = current + recordingName
        _readNames.value = next
        prefs(context).edit { putStringSet(KEY_READ_NAMES, next) }
    }

    fun toggleRead(context: Context, recordingName: String) {
        ensureLoaded(context)
        val current = _readNames.value
        val next = if (recordingName in current) current - recordingName else current + recordingName
        _readNames.value = next
        prefs(context).edit { putStringSet(KEY_READ_NAMES, next) }
    }

    fun markAllRead(context: Context, names: Collection<String>) {
        ensureLoaded(context)
        if (names.isEmpty()) return
        val next = _readNames.value + names
        _readNames.value = next
        prefs(context).edit { putStringSet(KEY_READ_NAMES, next) }
    }

    fun savePlaybackSpeed(context: Context, speed: Float) {
        val clamped = speed.coerceIn(0.75f, 2.0f)
        _playbackSpeed.value = clamped
        prefs(context).edit { putFloat(KEY_SPEED, clamped) }
    }
}
