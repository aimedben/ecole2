package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "horizon_settings")

@Serializable
data class AppSettings(
    // Établissement & Général
    val schoolName: String = "",
    val schoolSetupCompleted: Boolean = false,
    val autoMode: Boolean = true,
    val soundEnabled: Boolean = true,
    val voiceAssistantEnabled: Boolean = true,
    val voiceAssistantLanguage: String = "FR", // FR, AR
    val voiceSpeechRate: Float = 0.88f,
    val voiceReadNameOrder: String = "FIRST_LAST", // FIRST_ONLY, LAST_ONLY, FIRST_LAST, LAST_FIRST
    val voiceCustomGreeting: String = "",
    val voiceClosingEnabled: Boolean = false,
    val voiceCustomClosing: String = "",
    val themeMode: String = "CLAIR", // CLAIR, SOMBRE, SYSTEME
    val language: String = "FR", // FR, EN, AR
    // Caméra
    val useFrontCamera: Boolean = true,
    val showDetectionOverlay: Boolean = true,
    val autoReturnSeconds: Int = 3,
    val highResolution: Boolean = true,
    // Reconnaissance
    val confidenceThreshold: Float = 0.72f,
    val qrFallbackEnabled: Boolean = true,
    val biometricEncryptionEnabled: Boolean = true,
    val requireParentalConsent: Boolean = true,
    // Affichage TV
    val tvWelcomeTitle: String = "Bienvenue",
    val tvWelcomeSubtitle: String = "à notre cantine scolaire",
    val tvFooterMessage: String = "Ensemble pour une école meilleure",
    val tvShowClass: Boolean = true,
    val tvShowRemainingCount: Boolean = true
)

class SettingsStore(private val context: Context) {

    private val fastPrefs by lazy {
        context.applicationContext.getSharedPreferences(FAST_PREFS_NAME, Context.MODE_PRIVATE)
    }

    private object Keys {
        val SCHOOL_NAME = stringPreferencesKey("school_name")
        val SCHOOL_SETUP_COMPLETED = booleanPreferencesKey("school_setup_completed")
        val AUTO_MODE = booleanPreferencesKey("auto_mode")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VOICE_ASSISTANT_ENABLED = booleanPreferencesKey("voice_assistant_enabled")
        val VOICE_ASSISTANT_LANGUAGE = stringPreferencesKey("voice_assistant_language")
        val VOICE_SPEECH_RATE = floatPreferencesKey("voice_speech_rate")
        val VOICE_READ_NAME_ORDER = stringPreferencesKey("voice_read_name_order")
        val VOICE_CUSTOM_GREETING = stringPreferencesKey("voice_custom_greeting")
        val VOICE_CLOSING_ENABLED = booleanPreferencesKey("voice_closing_enabled")
        val VOICE_CUSTOM_CLOSING = stringPreferencesKey("voice_custom_closing")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val USE_FRONT_CAMERA = booleanPreferencesKey("use_front_camera")
        val SHOW_DETECTION_OVERLAY = booleanPreferencesKey("show_detection_overlay")
        val AUTO_RETURN_SECONDS = intPreferencesKey("auto_return_seconds")
        val HIGH_RESOLUTION = booleanPreferencesKey("high_resolution")
        val CONFIDENCE_THRESHOLD = floatPreferencesKey("confidence_threshold")
        val QR_FALLBACK_ENABLED = booleanPreferencesKey("qr_fallback_enabled")
        val BIOMETRIC_ENCRYPTION = booleanPreferencesKey("biometric_encryption")
        val REQUIRE_PARENTAL_CONSENT = booleanPreferencesKey("require_parental_consent")
        val TV_WELCOME_TITLE = stringPreferencesKey("tv_welcome_title")
        val TV_WELCOME_SUBTITLE = stringPreferencesKey("tv_welcome_subtitle")
        val TV_FOOTER_MESSAGE = stringPreferencesKey("tv_footer_message")
        val TV_SHOW_CLASS = booleanPreferencesKey("tv_show_class")
        val TV_SHOW_REMAINING = booleanPreferencesKey("tv_show_remaining")
    }

    /**
     * Synchronous snapshot for zero-lag first-frame rendering (language, direction, theme, school name).
     */
    fun getFastInitialSettings(): AppSettings {
        val prefs = fastPrefs
        return AppSettings(
            schoolName = prefs.getString("school_name", "") ?: "",
            schoolSetupCompleted = prefs.getBoolean("school_setup_completed", false),
            autoMode = prefs.getBoolean("auto_mode", true),
            soundEnabled = prefs.getBoolean("sound_enabled", true),
            voiceAssistantEnabled = prefs.getBoolean("voice_assistant_enabled", true),
            voiceAssistantLanguage = prefs.getString("voice_assistant_language", "FR") ?: "FR",
            voiceSpeechRate = prefs.getFloat("voice_speech_rate", 0.88f),
            voiceReadNameOrder = prefs.getString("voice_read_name_order", "FIRST_LAST") ?: "FIRST_LAST",
            voiceCustomGreeting = prefs.getString("voice_custom_greeting", "") ?: "",
            voiceClosingEnabled = prefs.getBoolean("voice_closing_enabled", false),
            voiceCustomClosing = prefs.getString("voice_custom_closing", "") ?: "",
            themeMode = prefs.getString("theme_mode", "CLAIR") ?: "CLAIR",
            language = prefs.getString("language", "FR") ?: "FR",
            useFrontCamera = prefs.getBoolean("use_front_camera", true),
            showDetectionOverlay = prefs.getBoolean("show_detection_overlay", true),
            autoReturnSeconds = prefs.getInt("auto_return_seconds", 3),
            highResolution = prefs.getBoolean("high_resolution", true),
            confidenceThreshold = prefs.getFloat("confidence_threshold", 0.72f),
            qrFallbackEnabled = prefs.getBoolean("qr_fallback_enabled", true),
            biometricEncryptionEnabled = prefs.getBoolean("biometric_encryption", true),
            requireParentalConsent = prefs.getBoolean("require_parental_consent", true),
            tvWelcomeTitle = prefs.getString("tv_welcome_title", "Bienvenue") ?: "Bienvenue",
            tvWelcomeSubtitle = prefs.getString("tv_welcome_subtitle", "à notre cantine scolaire") ?: "à notre cantine scolaire",
            tvFooterMessage = prefs.getString("tv_footer_message", "Ensemble pour une école meilleure") ?: "Ensemble pour une école meilleure",
            tvShowClass = prefs.getBoolean("tv_show_class", true),
            tvShowRemainingCount = prefs.getBoolean("tv_show_remaining", true)
        )
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        val resolved = AppSettings(
            schoolName = prefs[Keys.SCHOOL_NAME] ?: "",
            schoolSetupCompleted = prefs[Keys.SCHOOL_SETUP_COMPLETED] ?: false,
            autoMode = prefs[Keys.AUTO_MODE] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            voiceAssistantEnabled = prefs[Keys.VOICE_ASSISTANT_ENABLED] ?: true,
            voiceAssistantLanguage = prefs[Keys.VOICE_ASSISTANT_LANGUAGE] ?: "FR",
            voiceSpeechRate = prefs[Keys.VOICE_SPEECH_RATE] ?: 0.88f,
            voiceReadNameOrder = prefs[Keys.VOICE_READ_NAME_ORDER] ?: "FIRST_LAST",
            voiceCustomGreeting = prefs[Keys.VOICE_CUSTOM_GREETING] ?: "",
            voiceClosingEnabled = prefs[Keys.VOICE_CLOSING_ENABLED] ?: false,
            voiceCustomClosing = prefs[Keys.VOICE_CUSTOM_CLOSING] ?: "",
            themeMode = prefs[Keys.THEME_MODE] ?: "CLAIR",
            language = prefs[Keys.LANGUAGE] ?: "FR",
            useFrontCamera = prefs[Keys.USE_FRONT_CAMERA] ?: true,
            showDetectionOverlay = prefs[Keys.SHOW_DETECTION_OVERLAY] ?: true,
            autoReturnSeconds = prefs[Keys.AUTO_RETURN_SECONDS] ?: 3,
            highResolution = prefs[Keys.HIGH_RESOLUTION] ?: true,
            confidenceThreshold = prefs[Keys.CONFIDENCE_THRESHOLD] ?: 0.72f,
            qrFallbackEnabled = prefs[Keys.QR_FALLBACK_ENABLED] ?: true,
            biometricEncryptionEnabled = prefs[Keys.BIOMETRIC_ENCRYPTION] ?: true,
            requireParentalConsent = prefs[Keys.REQUIRE_PARENTAL_CONSENT] ?: true,
            tvWelcomeTitle = prefs[Keys.TV_WELCOME_TITLE] ?: "Bienvenue",
            tvWelcomeSubtitle = prefs[Keys.TV_WELCOME_SUBTITLE] ?: "à notre cantine scolaire",
            tvFooterMessage = prefs[Keys.TV_FOOTER_MESSAGE] ?: "Ensemble pour une école meilleure",
            tvShowClass = prefs[Keys.TV_SHOW_CLASS] ?: true,
            tvShowRemainingCount = prefs[Keys.TV_SHOW_REMAINING] ?: true
        )
        mirrorToFastPrefs(resolved)
        resolved
    }

    suspend fun saveSettings(settings: AppSettings) {
        mirrorToFastPrefs(settings)
        context.dataStore.edit { prefs ->
            prefs[Keys.SCHOOL_NAME] = settings.schoolName
            prefs[Keys.SCHOOL_SETUP_COMPLETED] = settings.schoolSetupCompleted
            prefs[Keys.AUTO_MODE] = settings.autoMode
            prefs[Keys.SOUND_ENABLED] = settings.soundEnabled
            prefs[Keys.VOICE_ASSISTANT_ENABLED] = settings.voiceAssistantEnabled
            prefs[Keys.VOICE_ASSISTANT_LANGUAGE] = settings.voiceAssistantLanguage
            prefs[Keys.VOICE_SPEECH_RATE] = settings.voiceSpeechRate
            prefs[Keys.VOICE_READ_NAME_ORDER] = settings.voiceReadNameOrder
            prefs[Keys.VOICE_CUSTOM_GREETING] = settings.voiceCustomGreeting
            prefs[Keys.VOICE_CLOSING_ENABLED] = settings.voiceClosingEnabled
            prefs[Keys.VOICE_CUSTOM_CLOSING] = settings.voiceCustomClosing
            prefs[Keys.THEME_MODE] = settings.themeMode
            prefs[Keys.LANGUAGE] = settings.language
            prefs[Keys.USE_FRONT_CAMERA] = settings.useFrontCamera
            prefs[Keys.SHOW_DETECTION_OVERLAY] = settings.showDetectionOverlay
            prefs[Keys.AUTO_RETURN_SECONDS] = settings.autoReturnSeconds
            prefs[Keys.HIGH_RESOLUTION] = settings.highResolution
            prefs[Keys.CONFIDENCE_THRESHOLD] = settings.confidenceThreshold
            prefs[Keys.QR_FALLBACK_ENABLED] = settings.qrFallbackEnabled
            prefs[Keys.BIOMETRIC_ENCRYPTION] = settings.biometricEncryptionEnabled
            prefs[Keys.REQUIRE_PARENTAL_CONSENT] = settings.requireParentalConsent
            prefs[Keys.TV_WELCOME_TITLE] = settings.tvWelcomeTitle
            prefs[Keys.TV_WELCOME_SUBTITLE] = settings.tvWelcomeSubtitle
            prefs[Keys.TV_FOOTER_MESSAGE] = settings.tvFooterMessage
            prefs[Keys.TV_SHOW_CLASS] = settings.tvShowClass
            prefs[Keys.TV_SHOW_REMAINING] = settings.tvShowRemainingCount
        }
    }

    private fun mirrorToFastPrefs(settings: AppSettings) {
        fastPrefs.edit()
            .putString("school_name", settings.schoolName)
            .putBoolean("school_setup_completed", settings.schoolSetupCompleted)
            .putBoolean("auto_mode", settings.autoMode)
            .putBoolean("sound_enabled", settings.soundEnabled)
            .putBoolean("voice_assistant_enabled", settings.voiceAssistantEnabled)
            .putString("voice_assistant_language", settings.voiceAssistantLanguage)
            .putFloat("voice_speech_rate", settings.voiceSpeechRate)
            .putString("voice_read_name_order", settings.voiceReadNameOrder)
            .putString("voice_custom_greeting", settings.voiceCustomGreeting)
            .putBoolean("voice_closing_enabled", settings.voiceClosingEnabled)
            .putString("voice_custom_closing", settings.voiceCustomClosing)
            .putString("theme_mode", settings.themeMode)
            .putString("language", settings.language)
            .putBoolean("use_front_camera", settings.useFrontCamera)
            .putBoolean("show_detection_overlay", settings.showDetectionOverlay)
            .putInt("auto_return_seconds", settings.autoReturnSeconds)
            .putBoolean("high_resolution", settings.highResolution)
            .putFloat("confidence_threshold", settings.confidenceThreshold)
            .putBoolean("qr_fallback_enabled", settings.qrFallbackEnabled)
            .putBoolean("biometric_encryption", settings.biometricEncryptionEnabled)
            .putBoolean("require_parental_consent", settings.requireParentalConsent)
            .putString("tv_welcome_title", settings.tvWelcomeTitle)
            .putString("tv_welcome_subtitle", settings.tvWelcomeSubtitle)
            .putString("tv_footer_message", settings.tvFooterMessage)
            .putBoolean("tv_show_class", settings.tvShowClass)
            .putBoolean("tv_show_remaining", settings.tvShowRemainingCount)
            .apply()
    }

    companion object {
        private const val FAST_PREFS_NAME = "horizon_fast_settings"
    }
}
