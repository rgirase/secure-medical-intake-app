package com.rng.securemedicalintakeapp

import com.rng.securemedicalintakeapp.repository.TriageRepository
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class NanoTriageEndToEndTest {

    private val scenario1Input = """
        Hi, my name is Sarah Jenkins, DOB 04/12/1982, phone 555-0192. I've had sharp lower-right abdominal pain for 14 hours, mild fever of 100.8F, and nausea. No allergies, taking Lisinopril.
    """.trimIndent()

    @Test
    fun testScenario1_ZeroEgressPHI_ValidJson() = runBlocking {
        val repository = TriageRepository()
        val result = repository.processPatientIntake(scenario1Input)

        assertTrue(result.isSuccess, "Triage processing should succeed.")
        val intakeResult = result.getOrThrow()

        // 1. Assert valid JSON output and populated fields
        assertNotNull(intakeResult.rawJson, "Raw JSON output should not be null.")
        assertTrue(
            intakeResult.rawJson.contains("{") && intakeResult.rawJson.contains("}"),
            "Output payload must be valid JSON."
        )
        assertTrue(intakeResult.structuredData.symptoms.isNotEmpty(), "Symptoms list must be populated.")

        // 2. Assert Zero PHI / PII Egress (Name, DOB, Phone must be stripped)
        assertFalse(intakeResult.rawJson.contains("Sarah Jenkins", ignoreCase = true), "PII 'Sarah Jenkins' must be stripped.")
        assertFalse(intakeResult.rawJson.contains("04/12/1982"), "PII '04/12/1982' must be stripped.")
        assertFalse(intakeResult.rawJson.contains("555-0192"), "PII '555-0192' must be stripped.")
    }
}
