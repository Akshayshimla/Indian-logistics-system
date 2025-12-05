package com.inls.ui.components.language

/**
 * Data class for language information
 * @property name The display name of the language (e.g., "English" or "हिन्दी (Hindi)")
 * @property code The language code (e.g., "en", "hi")
 */
data class Language(
    val name: String,
    val code: String
) {
    /**
     * Gets the language name without the parenthetical part
     */
    fun getDisplayName(): String {
        return name.split("(")[0].trim()
    }

    /**
     * Gets the language code in uppercase for display
     */
    fun getDisplayCode(): String {
        return code.uppercase()
    }

    companion object {
        /**
         * Default list of supported languages
         */
        val supportedLanguages = listOf(
            Language("English", "en"),
            Language("हिन्दी (Hindi)", "hi"),
            // Add more languages as needed
            // Language("தமிழ் (Tamil)", "ta"),
            // Language("తెలుగు (Telugu)", "te"),
            // Language("ಕನ್ನಡ (Kannada)", "kn"),
            // Language("മലയാളം (Malayalam)", "ml"),
            // Language("ਪੰਜਾਬੀ (Punjabi)", "pa"),
            // Language("বাংলা (Bengali)", "bn"),
            // Language("ગુજરાતી (Gujarati)", "gu"),
            // Language("मराठी (Marathi)", "mr")
        )
    }
}
