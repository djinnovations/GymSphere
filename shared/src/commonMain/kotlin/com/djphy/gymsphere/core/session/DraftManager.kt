package com.djphy.gymsphere.core.session

import com.djphy.gymsphere.features.onboarding.OnboardingUiState
import com.russhwolf.settings.Settings
import kotlinx.serialization.json.Json

class DraftManager {
    private val settings: Settings = Settings()
    private val draftKey = "gym_registration_draft"
    
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun saveDraft(state: OnboardingUiState) {
        try {
            val stringData = json.encodeToString(OnboardingUiState.serializer(), state)
            settings.putString(draftKey, stringData)
        } catch (e: Exception) {
            // Silently fail or log if platform allows
        }
    }

    fun getDraft(): OnboardingUiState? {
        val stringData = settings.getStringOrNull(draftKey) ?: return null
        return try {
            json.decodeFromString(OnboardingUiState.serializer(), stringData)
        } catch (e: Exception) {
            null
        }
    }

    fun clearDraft() {
        settings.remove(draftKey)
    }
}
