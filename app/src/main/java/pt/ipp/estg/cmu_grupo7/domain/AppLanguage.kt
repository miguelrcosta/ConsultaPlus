package pt.ipp.estg.cmu_grupo7.domain

import pt.ipp.estg.cmu_grupo7.R

enum class AppLanguage(val tag: String, val labelRes: Int) {
    PORTUGUESE("pt-PT", R.string.lang_portuguese),
    ENGLISH("en-GB", R.string.lang_english),
    SPANISH("es-ES", R.string.lang_spanish),
    GERMAN("de-DE", R.string.lang_german),
    ITALIAN("it-IT", R.string.lang_italian),
    RUSSIAN("ru-RU", R.string.lang_russian);

    companion object {
        fun fromTagOrNull(tag: String): AppLanguage? {
            val normalized = tag.lowercase()
            return values().firstOrNull { lang ->
                normalized.startsWith(lang.tag.substring(0, 2).lowercase())
            }
        }
    }
}
