package com.abidarteam.reminder

enum class ReminderFrequency(val days: Int, val prefValue: String) {
    DAILY(days = 1, prefValue = "daily"),
    WEEKLY(days = 7, prefValue = "weekly"),
    MONTHLY(days = 30, prefValue = "monthly");

    companion object {
        fun fromPref(value: String?): ReminderFrequency {
            return entries.firstOrNull { it.prefValue == value } ?: WEEKLY
        }
    }
}
