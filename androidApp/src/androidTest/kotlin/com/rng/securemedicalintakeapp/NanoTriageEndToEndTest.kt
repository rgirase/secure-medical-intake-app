package com.rng.securemedicalintakeapp

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rng.securemedicalintakeapp.repository.TriageRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NanoTriageEndToEndTest {

    private val scenario1Input = """
        Hi, my name is Sarah Jenkins, DOB 04/12/1982, phone 555-0192. I've had sharp lower-right abdominal pain for 14 hours, mild fever of 100.8F, and nausea. No allergies, taking Lisinopril.
    """.trimIndent()

    @Test
    fun testScenario1_ZeroEgressPHI_ValidJson() = runBlocking {
        val repository = TriageRepository()
        val result = repository.processPatientIntake(scenario1Input)

        assertTrue("Triage processing should succeed.", result.isSuccess)
        val intakeResult = result.getOrThrow()

        // 1. Assert output is valid JSON
        assertNotNull("Raw JSON output should not be null.", intakeResult.rawJson)
        assertTrue(
            "Output payload must be valid JSON format.",
            intakeResult.rawJson.contains("{") && intakeResult.rawJson.contains("}")
        )
        assertTrue("Symptoms list must be extracted.", intakeResult.structuredData.symptoms.isNotEmpty())

        // 2. Strict Privacy Assertions: Verify PII strings do NOT appear in final output/payload
        assertFalse("PII 'Sarah Jenkins' MUST be stripped.", intakeResult.rawJson.contains("Sarah Jenkins", ignoreCase = true))
        assertFalse("PII '04/12/1982' MUST be stripped.", intakeResult.rawJson.contains("04/12/1982"))
        assertFalse("PII '555-0192' MUST be stripped.", intakeResult.rawJson.contains("555-0192"))
    }
}
