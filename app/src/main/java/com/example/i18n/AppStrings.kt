package com.example.i18n

enum class AppLanguage(val code: String, val nativeLabel: String, val isRtl: Boolean) {
    AR("ar", "العربية", true),
    EN("en", "English", false),
    FR("fr", "Français", false);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: AR
    }
}

object L10n {
    fun tr(lang: AppLanguage, ar: String, en: String, fr: String): String = when (lang) {
        AppLanguage.AR -> ar
        AppLanguage.EN -> en
        AppLanguage.FR -> fr
    }
}
