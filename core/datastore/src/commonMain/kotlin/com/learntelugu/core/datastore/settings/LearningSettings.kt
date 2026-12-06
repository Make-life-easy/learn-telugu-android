package com.learntelugu.core.datastore.settings

/** Language used for explanations. Names match the backend's `language_mode` values. */
enum class LanguageMode { Hindi, English, Mixed }

/** Names match the backend's `telugu_level` values (`zero`, `some`). */
enum class TeluguLevel { Zero, Some }

/** Text-to-speech rate. A phone setting only: the server doesn't store it. */
enum class VoiceSpeed { Slow, Normal, Fast }

data class ReminderTime(val hour: Int, val minute: Int) {
    val totalMinutes: Int get() = hour * MINUTES_PER_HOUR + minute

    /** 12-hour clock, e.g. "8:00 PM". */
    fun label(): String {
        val hour12 = if (hour % HALF_DAY == 0) HALF_DAY else hour % HALF_DAY
        val suffix = if (hour < HALF_DAY) "AM" else "PM"
        return "$hour12:${minute.toString().padStart(2, '0')} $suffix"
    }

    companion object {
        private const val MINUTES_PER_HOUR = 60
        private const val HALF_DAY = 12

        fun fromMinutes(minutes: Int) = ReminderTime(minutes / MINUTES_PER_HOUR, minutes % MINUTES_PER_HOUR)

        /** Parses the backend's "HH:MM". */
        fun parse(value: String): ReminderTime? {
            val parts = value.split(":").mapNotNull { it.toIntOrNull() }
            return if (parts.size == 2) ReminderTime(parts[0], parts[1]) else null
        }
    }
}

data class LearningSettings(
    val languageMode: LanguageMode,
    val teluguLevel: TeluguLevel,
    val reminderTime: ReminderTime,
    /** The Profile "Push notifications" switch: whether the daily reminder is sent. */
    val remindersEnabled: Boolean = true,
) {
    companion object {
        val Default = LearningSettings(LanguageMode.Mixed, TeluguLevel.Zero, ReminderTime(hour = 20, minute = 0))
    }
}
