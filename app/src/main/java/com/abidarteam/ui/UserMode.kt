package com.abidarteam.ui

enum class UserMode(val prefValue: String) {
    PREGNANT("pregnant"),
    BABY("baby");

    companion object {
        const val KEY_USER_MODE = "user_mode"
        const val KEY_BABY_G_YEAR = "baby_g_year"
        const val KEY_BABY_G_MONTH = "baby_g_month"
        const val KEY_BABY_G_DAY = "baby_g_day"
        const val KEY_BABY_MY_YEAR = "baby_myYear"
        const val KEY_BABY_MY_MONTH = "baby_myMonth"
        const val KEY_BABY_MY_DAY = "baby_myDay"

        fun fromPref(value: String?): UserMode? {
            return entries.firstOrNull { it.prefValue == value }
        }
    }
}
