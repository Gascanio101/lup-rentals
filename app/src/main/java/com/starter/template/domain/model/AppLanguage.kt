package com.starter.template.domain.model

enum class AppLanguage(val tag: String) {
    ENGLISH("en"),
    SPANISH("es"),
    CATALAN("ca"),
    ;

    companion object {
        fun fromTag(tag: String?): AppLanguage? =
            entries.firstOrNull { it.tag.equals(tag, ignoreCase = true) }

        fun fromDeviceTag(tag: String?): AppLanguage = when {
            tag?.startsWith("ca", ignoreCase = true) == true -> CATALAN
            tag?.startsWith("es", ignoreCase = true) == true -> SPANISH
            else -> ENGLISH
        }
    }
}
