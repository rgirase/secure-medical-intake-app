package com.rng.securemedicalintakeapp.data

import kotlinx.serialization.Serializable

@Serializable
data class TriageResult(
    val urgencyLevel: String = "MODERATE", // "HIGH", "MODERATE", or "LOW"
    val esiLevel: String = "ESI 3 (Urgent)", // "ESI 1", "ESI 2", "ESI 3", "ESI 4", "ESI 5"
    val recommendedAction: String = "Urgent Multi-Resource Evaluation",
    val chiefComplaint: String = "General Medical Intake",
    val duration: String = "Not specified",
    val painLevel: Int? = null, // 1 to 10
    val symptoms: List<String> = emptyList(),
    val medications: List<String> = emptyList(),
    val allergies: List<String> = emptyList(),
    val redactedPiiCount: Int = 0,
    val redactedCategories: List<String> = emptyList(), // e.g., ["Name", "DOB", "Phone"]
    val missingDetails: List<String> = emptyList() // e.g., ["Symptom onset time", "Pain intensity score (1-10)"]
)

enum class ProcessingMode {
    LOCAL_DEVICE,
    CLOUD_FALLBACK
}

data class IntakeResult(
    val structuredData: TriageResult,
    val rawJson: String,
    val mode: ProcessingMode,
    val documentId: String,
    val latencyMs: Long = 0L,
    val redactedPiiCount: Int = 0,
    val syncStatus: String = "SYNCED" // "SYNCED" vs "QUEUED_OFFLINE"
)

data class RemoteConfigSettings(
    val contextThresholdChars: Int = 1200,
    val targetModelName: String = "gemini-1.5-flash",
    val strictRedaction: Boolean = true
)
