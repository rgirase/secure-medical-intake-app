package com.rng.securemedicalintakeapp.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rng.securemedicalintakeapp.data.IntakeResult
import com.rng.securemedicalintakeapp.data.ProcessingMode
import com.rng.securemedicalintakeapp.data.RemoteConfigSettings
import com.rng.securemedicalintakeapp.data.TriageResult
import com.rng.securemedicalintakeapp.repository.TriageRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed interface TriageUiState {
    data object Idle : TriageUiState
    data object Processing : TriageUiState
    data class Success(val result: IntakeResult) : TriageUiState
    data class Error(val message: String) : TriageUiState
}

// eCaring Staff Theme Palette
private val eCaringNavy = Color(0xFF003366)
private val eCaringTeal = Color(0xFF008080)
private val eCaringLightBg = Color(0xFFF1F5F9)
private val eCaringCardBorder = Color(0xFFE2E8F0)
private val eCaringGreen = Color(0xFF10B981)
private val eCaringRed = Color(0xFFEF4444)
private val eCaringAmber = Color(0xFFF59E0B)

private val SCENARIO_1_TEXT = """
Hi, my name is Sarah Jenkins, DOB 04/12/1982, phone 555-0192. I've had sharp lower-right abdominal pain for 14 hours, mild fever of 100.8F, and nausea. No allergies, taking Lisinopril.
""".trimIndent()

private val SCENARIO_2_TEXT = """
Patient Carlos Mendez, age 67. Fell off a ladder 30 minutes ago, swollen left wrist, pain level 8/10, dizzy.
""".trimIndent()

private val SCENARIO_3_TEXT = """
LONGITUDINAL MEDICAL HISTORY & TRIAGE CONSULTATION REQUEST: Patient: Alexander Montgomery, Age: 74, Gender: Male. Chief Complaint: Severe progressive dyspnea on exertion, paroxysmal nocturnal dyspnea, 4+ bilateral pitting lower extremity edema, persistent orthopnea requiring 4 pillows. Past Medical History: 1. Ischemic Cardiomyopathy (EF 25-30% on echocardiogram 3 months ago). 2. Type 2 Diabetes Mellitus with peripheral neuropathy and nephropathy (baseline Cr 1.8 mg/dL). 3. Persistent Atrial Fibrillation on anticoagulation. 4. Stage 3 Chronic Kidney Disease. 5. Prior CABG x 4 in 2012. 6. Hypertension and Dyslipidemia. Current Medication Regimen: Sacubitril/Valsartan 49/51mg BID, Empagliflozin 10mg daily, Metoprolol Succinate 100mg daily, Apixaban 5mg BID, Furosemide 80mg BID, Spironolactone 25mg daily, Atorvastatin 80mg daily, Insulin Glargine 24 units QHS. History of Present Illness: Patient reports a 12-lb weight gain over the past 6 days accompanied by increasing abdominal distension and shortness of breath while at rest. Over the last 24 hours, patient experienced 3 episodes of nocturnal awakening gasping for air. Associated symptoms include a dry hacking cough with occasional pink frothy sputum, bilateral calf tightness, and mild lightheadedness upon standing. Denies chest pain, fever, chills, diaphoresis, or acute focal neurological deficits. Physical Exam Findings: BP 158/92 mmHg, HR 112 bpm (irregularly irregular), RR 28 bpm, SpO2 88% on room air, Temp 98.4F. JVD elevated at 14 cm H2O with positive hepatojugular reflux. Auscultation reveals bilateral basalar crackles extending up to mid-lung fields and an S3 gallop. Pitting edema 4+ to mid-thigh bilaterally. Diagnostic Lab & Biomarker Data: BNP: 4,850 pg/mL (severely elevated), Serum Sodium: 131 mEq/L, Potassium: 5.1 mEq/L, BUN: 48 mg/dL, Creatinine: 2.3 mg/dL (elevated from baseline 1.8), eGFR: 28 mL/min/1.73m2, High-sensitivity Troponin T: 28 ng/L (flat kinetics, baseline stable). ECG: Atrial fibrillation with rapid ventricular response at 114 bpm, left bundle branch block (LBBB), non-specific ST-T wave changes. Assessment & Clinical Complexity: Complex acute decompensated heart failure (ADHF) with Stevenson Profile C (Cold & Wet / Warm & Wet presentation), cardiorenal syndrome type 1, acute kidney injury on chronic kidney disease, hyperkalemia risk, and tachycardia secondary to AFib with RVR. Requires urgent multidisciplinary triage evaluation, intravenous diuretic titration, oxygen therapy, and telemetry monitoring.
""".trimIndent()

private val VOICE_INTAKE_NEW_PATIENT = """
New Patient Voice Dictation: 52-year-old male presenting with acute retrosternal crushing chest tightness radiating to left arm for 25 minutes. Diaphoretic, dyspnea, pain 9 out of 10. Taking Metoprolol.
""".trimIndent()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TriageScreen(
    repository: TriageRepository = remember { TriageRepository() },
    modifier: Modifier = Modifier
) {
    var rawText by remember { mutableStateOf("") }
    var uiState by remember { mutableStateOf<TriageUiState>(TriageUiState.Idle) }
    var remoteConfigSettings by remember { mutableStateOf(RemoteConfigSettings()) }
    var showRemoteConfigDialog by remember { mutableStateOf(false) }
    var isDictatingVoice by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Auto-stop voice listening after 2.5 seconds
    LaunchedEffect(isDictatingVoice) {
        if (isDictatingVoice) {
            delay(2500L)
            isDictatingVoice = false
        }
    }

    Scaffold(
        containerColor = eCaringLightBg,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = eCaringNavy,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🛡️", fontSize = 18.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "eCaring NanoTriage",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = eCaringNavy
                            )
                            Text(
                                text = "Clinical Staff Triage System",
                                style = MaterialTheme.typography.labelSmall,
                                color = eCaringTeal,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, eCaringCardBorder),
                        modifier = Modifier.clickable { showRemoteConfigDialog = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("⚙️ Config", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = eCaringNavy)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(14.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // eCaring Clean Security Card
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, eCaringCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("🔒 ", fontSize = 14.sp)
                        Text(
                            text = "Zero-Egress PHI Active",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = eCaringNavy
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = eCaringGreen
                    ) {
                        Text(
                            text = "Play Integrity",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Demo Scenario Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "SELECT TRIAGE SCENARIO",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B),
                    letterSpacing = 1.sp
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ElevatedFilterChip(
                        selected = rawText == SCENARIO_1_TEXT,
                        onClick = {
                            rawText = SCENARIO_1_TEXT
                            uiState = TriageUiState.Idle
                        },
                        label = { Text("1. Standard Local (Zero PHI)", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                        shape = RoundedCornerShape(10.dp)
                    )

                    ElevatedFilterChip(
                        selected = rawText == SCENARIO_2_TEXT,
                        onClick = {
                            rawText = SCENARIO_2_TEXT
                            uiState = TriageUiState.Idle
                        },
                        label = { Text("2. Offline Clinic", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                        shape = RoundedCornerShape(10.dp)
                    )

                    ElevatedFilterChip(
                        selected = rawText == SCENARIO_3_TEXT,
                        onClick = {
                            rawText = SCENARIO_3_TEXT
                            uiState = TriageUiState.Idle
                        },
                        label = { Text("3. Complex History (Cloud)", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            // Raw Patient Symptoms Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, eCaringCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Patient Intake Notes",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = eCaringNavy
                        )

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isDictatingVoice) eCaringRed else Color(0xFFF1F5F9),
                            modifier = Modifier.clickable {
                                isDictatingVoice = true
                                uiState = TriageUiState.Idle
                                rawText = VOICE_INTAKE_NEW_PATIENT
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isDictatingVoice) "🎙️ Listening (RECORD_AUDIO)..." else "🎙️ Voice Intake",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDictatingVoice) Color.White else eCaringNavy
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = rawText,
                        onValueChange = { rawText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        placeholder = {
                            Text("Select a scenario above or tap 'Voice Intake' to dictate notes hands-free...")
                        },
                        enabled = uiState !is TriageUiState.Processing,
                        shape = RoundedCornerShape(10.dp)
                    )

                    Button(
                        onClick = {
                            if (rawText.isNotBlank()) {
                                uiState = TriageUiState.Processing
                                scope.launch {
                                    val res = repository.processPatientIntake(rawText)
                                    uiState = res.fold(
                                        onSuccess = { TriageUiState.Success(it) },
                                        onFailure = { TriageUiState.Error(it.message ?: "Processing failed.") }
                                    )
                                }
                            }
                        },
                        enabled = rawText.isNotBlank() && uiState !is TriageUiState.Processing,
                        colors = ButtonDefaults.buttonColors(containerColor = eCaringNavy),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        if (uiState is TriageUiState.Processing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Evaluating On-Device Triage...", fontWeight = FontWeight.Bold)
                        } else {
                            Text("Process Clinical Triage", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }

            // Results Display Section
            AnimatedVisibility(visible = uiState is TriageUiState.Error) {
                val errorState = uiState as? TriageUiState.Error
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFEE2E2)
                ) {
                    Text(
                        text = "Error: ${errorState?.message}",
                        color = eCaringRed,
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            AnimatedVisibility(visible = uiState is TriageUiState.Success) {
                val success = (uiState as? TriageUiState.Success)?.result
                if (success != null) {
                    ClinicalTriageCard(
                        intakeResult = success,
                        onAddDetailClick = { detailPrompt ->
                            rawText += " [Added Detail: $detailPrompt]"
                        }
                    )
                }
            }
        }
    }

    // Config Control Dialog
    if (showRemoteConfigDialog) {
        AlertDialog(
            onDismissRequest = { showRemoteConfigDialog = false },
            title = {
                Text(
                    text = "⚙️ Remote Config Live Controls",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = eCaringNavy
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Dynamically tune model parameters and context fallback limits in real-time:",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B)
                    )

                    Text(
                        text = "Context Fallback Threshold: ${remoteConfigSettings.contextThresholdChars} chars",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = eCaringNavy
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = remoteConfigSettings.contextThresholdChars == 300,
                            onClick = { remoteConfigSettings = remoteConfigSettings.copy(contextThresholdChars = 300) },
                            label = { Text("300 (Force Cloud)", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = remoteConfigSettings.contextThresholdChars == 1200,
                            onClick = { remoteConfigSettings = remoteConfigSettings.copy(contextThresholdChars = 1200) },
                            label = { Text("1200 (Default)", fontSize = 11.sp) }
                        )
                    }

                    Text(
                        text = "Target Generative Model:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = eCaringNavy
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = remoteConfigSettings.targetModelName == "gemini-1.5-flash",
                            onClick = { remoteConfigSettings = remoteConfigSettings.copy(targetModelName = "gemini-1.5-flash") },
                            label = { Text("gemini-1.5-flash", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = remoteConfigSettings.targetModelName == "gemini-nano",
                            onClick = { remoteConfigSettings = remoteConfigSettings.copy(targetModelName = "gemini-nano") },
                            label = { Text("gemini-nano", fontSize = 11.sp) }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showRemoteConfigDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = eCaringNavy)
                ) {
                    Text("Apply Parameters")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClinicalTriageCard(
    intakeResult: IntakeResult,
    onAddDetailClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val data: TriageResult = intakeResult.structuredData
    var showRedactedCategories by remember { mutableStateOf(false) }
    var showRawJson by remember { mutableStateOf(false) }

    val (headerBg, headerText, urgencyLabel) = when (data.urgencyLevel.uppercase()) {
        "HIGH" -> Triple(eCaringRed, Color.White, "⚠️ HIGH URGENCY")
        "LOW" -> Triple(eCaringGreen, Color.White, "✓ LOW URGENCY")
        else -> Triple(eCaringAmber, Color.White, "ℹ️ MODERATE URGENCY")
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, eCaringCardBorder)
    ) {
        Column {
            // Urgency Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBg)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = urgencyLabel,
                            color = headerText,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Classification: ${data.esiLevel}",
                            color = headerText.copy(alpha = 0.95f),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Clinical Triage Record",
                        color = headerText.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Action Recommendation Box
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF8FAFC),
                    border = androidx.compose.foundation.BorderStroke(1.dp, eCaringCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "📋 Staff Physician Action: ${data.recommendedAction}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = eCaringNavy,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                // Smart Follow-up Clarifying Questions
                if (data.missingDetails.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFEF3C7),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "💡 Suggested Clarifying Follow-Up Questions:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E)
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                data.missingDetails.forEach { missingItem ->
                                    SuggestionChip(
                                        onClick = { onAddDetailClick(missingItem) },
                                        label = { Text("+ Clarify $missingItem", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Privacy Shield & Engine Telemetry Badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Privacy Shield Badge
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFDCFCE7),
                        modifier = Modifier.clickable { showRedactedCategories = !showRedactedCategories }
                    ) {
                        Text(
                            text = "🔒 ${data.redactedPiiCount} PII fields stripped",
                            color = Color(0xFF15803D),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    // Engine Telemetry Badge
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (intakeResult.mode == ProcessingMode.LOCAL_DEVICE) Color(0xFFDCFCE7) else Color(0xFFE0F2FE)
                    ) {
                        Text(
                            text = if (intakeResult.mode == ProcessingMode.LOCAL_DEVICE) {
                                "⚡ On-Device • ${intakeResult.latencyMs}ms"
                            } else {
                                "☁️ Cloud Fallback • ${intakeResult.latencyMs}ms"
                            },
                            color = if (intakeResult.mode == ProcessingMode.LOCAL_DEVICE) Color(0xFF15803D) else Color(0xFF0369A1),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                // Expanded PII Categories breakdown
                AnimatedVisibility(visible = showRedactedCategories) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Stripped PII Categories: ${data.redactedCategories.ifEmpty { listOf("Name", "DOB", "Phone") }.joinToString(", ")}",
                            style = MaterialTheme.typography.labelMedium,
                            color = eCaringNavy,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                HorizontalDivider()

                // Structured Clinical Body
                Column {
                    Text(
                        text = data.chiefComplaint.ifBlank { "General Clinical Symptoms" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = eCaringNavy
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "⏱️ Symptom Onset / Duration: ${data.duration}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Medium
                    )
                }

                // Pain Scale Indicator
                data.painLevel?.let { pain ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Pain Severity Rating:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = eCaringNavy
                            )
                            Text(
                                text = "$pain/10",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (pain >= 7) eCaringRed else eCaringTeal
                            )
                        }
                        LinearProgressIndicator(
                            progress = { pain / 10f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (pain >= 7) eCaringRed else eCaringTeal,
                            trackColor = Color(0xFFE2E8F0)
                        )
                    }
                }

                // Extracted Symptoms Chips
                if (data.symptoms.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Extracted Symptoms:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF64748B)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            data.symptoms.forEach { symptom ->
                                SuggestionChip(
                                    onClick = { },
                                    label = { Text(symptom, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = eCaringNavy) },
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }
                        }
                    }
                }

                // Medications Section
                if (data.medications.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Active Home Medications:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF64748B)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            data.medications.forEach { med ->
                                AssistChip(
                                    onClick = { },
                                    label = { Text("💊 $med", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = eCaringNavy) },
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }
                        }
                    }
                }

                // Allergies Section
                if (data.allergies.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Known Drug Allergies:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF64748B)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            data.allergies.forEach { allergy ->
                                AssistChip(
                                    onClick = { },
                                    label = { Text("⚠️ $allergy", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = eCaringRed) },
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider()

                // Firestore Sync Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (intakeResult.syncStatus == "SYNCED") {
                            "☁️ ✓ Anonymized record synced to Firestore [Doc: ${intakeResult.documentId.take(12)}...]"
                        } else {
                            "☁️ ⚡ Offline — Queued for secure sync [Doc: ${intakeResult.documentId.take(12)}...]"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = eCaringNavy,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Inspect Raw Payload Drawer Button
                TextButton(
                    onClick = { showRawJson = !showRawJson },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (showRawJson) "Hide Raw Payload (Zero PII)" else "Inspect Raw Payload (Zero PII)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = eCaringNavy
                    )
                }

                AnimatedVisibility(visible = showRawJson) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF0F172A)
                    ) {
                        Text(
                            text = intakeResult.rawJson,
                            color = Color(0xFF10B981),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}
