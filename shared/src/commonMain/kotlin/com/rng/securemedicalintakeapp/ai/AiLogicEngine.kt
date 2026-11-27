package com.rng.securemedicalintakeapp.ai

import com.rng.securemedicalintakeapp.data.ProcessingMode
import com.rng.securemedicalintakeapp.data.RemoteConfigSettings

/**
 * Shared AI Logic engine interface.
 * Configured with PREFER_ON_DEVICE routing strategy to process PHI locally on-device
 * (Gemini Nano on Android / Neural Engine on iOS) with App Check verified Cloud fallback.
 */
expect class AiLogicEngine() {
    suspend fun generateStructuredIntake(
        rawText: String,
        configSettings: RemoteConfigSettings = RemoteConfigSettings()
    ): Pair<String, ProcessingMode>
}
