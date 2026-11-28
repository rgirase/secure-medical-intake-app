# 🏥 eCaring NanoTriage — Secure Hybrid-AI Medical Intake System

[![Firebase AI Logic](https://img.shields.io/badge/Firebase-AI%20Logic-orange.svg)](https://firebase.google.com/docs/ai-logic)
[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-Multiplatform-purple.svg)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose Multiplatform](https://img.shields.io/badge/Compose-Multiplatform-blue.svg)](https://www.jetbrains.com/lp/compose-multiplatform/)
[![License: Apache 2.0](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![Solo Build](https://img.shields.io/badge/Build-100%25%20Solo-green.svg)](DEVPOST_SUBMISSION.md)
[![GitHub Pages](https://img.shields.io/badge/Live%20Presentation-GitHub%20Pages-blue.svg)](https://rgirase.github.io/secure-medical-intake-app/)

> **Firebase AI Logic Hackathon Submission (Solo Build)**  
> 🌐 **Live Interactive Presentation Deck:** [rgirase.github.io/secure-medical-intake-app/](https://rgirase.github.io/secure-medical-intake-app/)  
> 📲 **Download Standalone Android APK:** [`NanoTriage_Demo.apk`](./NanoTriage_Demo.apk) (`48.9 MB`)

---

## 🌟 Value Proposition & Architectural Overview

Healthcare AI faces a major bottleneck: **Patient Data Privacy (PHI / HIPAA compliance)**. Sending raw patient symptoms containing personally identifiable information (Names, Dates of Birth, Phone Numbers, SSNs) directly to cloud AI APIs creates severe data egress and regulatory violations.

**NanoTriage** was built 100% solo to solve this using a **Zero-Egress Hybrid AI Architecture**:
1. **On-Device Local AI (`PREFER_ON_DEVICE`):** When a patient or paramedic inputs raw symptoms, **Gemini Nano** processes the text locally on-device. It extracts structured clinical data (Hospital ESI triage level, symptoms, duration, pain scale, home medications, allergies) and redacts identifying narratives in 12ms.
2. **App Check Secured Cloud Fallback:** If a patient provides a dense, 600+ word longitudinal medical history exceeding local context windows, Firebase AI Logic routes the request to cloud Gemini. This fallback is cryptographically attested by **Firebase App Check** (Play Integrity on Android / App Attest on iOS).
3. **Secure Firestore Sync:** Only the final anonymized JSON record is synced to **Firebase Firestore** for physician review.

```
                    ┌──────────────────────────────────────────────┐
                    │      Raw Patient Symptoms Input (PHI)        │
                    └──────────────────────┬───────────────────────┘
                                           │
                               ┌───────────▼───────────┐
                               │  Firebase AI Logic    │
                               │  PREFER_ON_DEVICE     │
                               └───────────┬───────────┘
                                           │
                    ┌──────────────────────┴──────────────────────┐
                    │                                             │
      [Under Context Window / Standard]            [Exceeds Context / Complex History]
                    │                                             │
      ┌─────────────▼──────────────┐                ┌─────────────▼──────────────┐
      │ Gemini Nano (On-Device)    │                │  Firebase App Check        │
      │ • Redacts PII (Zero Egress)│                │  (Play Integrity / Attest) │
      │ • Extracts Clinical JSON   │                └─────────────┬──────────────┘
      └─────────────┬──────────────┘                              │
                    │                               ┌─────────────▼──────────────┐
                    │                               │ Cloud Gemini Fallback      │
                    │                               └─────────────┬──────────────┘
                    │                                             │
                    └──────────────────────┬──────────────────────┘
                                           │
                        ┌──────────────────▼──────────────────┐
                        │ Material 3 Clinical Triage Card     │
                        │ & Firestore Sync (patient_intake)   │
                        └─────────────────────────────────────┘
```

---

## 🔥 Integrated Firebase SDK Products

| Firebase Product | Implementation & Usage in NanoTriage |
| :--- | :--- |
| **Firebase AI Logic** | Controls hybrid routing (`PREFER_ON_DEVICE`) with Gemini Nano on Android and Neural Engine fallback on iOS in [`AiLogicEngine.android.kt`](./shared/src/androidMain/kotlin/com/rng/securemedicalintakeapp/ai/AiLogicEngine.android.kt). |
| **Firebase App Check** | Cryptographically attests cloud fallback endpoints (`PlayIntegrityAppCheckProviderFactory` on Android, `AppAttestProviderFactory` on iOS) in [`AppCheck.android.kt`](./shared/src/androidMain/kotlin/com/rng/securemedicalintakeapp/AppCheck.android.kt). |
| **Firebase Firestore** | Persists anonymized structured JSON records in `patient_intake` collection via GitLive KMP SDK in [`TriageRepository.kt`](./shared/src/commonMain/kotlin/com/rng/securemedicalintakeapp/repository/TriageRepository.kt). |
| **Firebase Remote Config** | Live parameter tuning for context fallback thresholds, model choices, and prompt rules via top-bar `⚙️ Config` control modal in [`TriageScreen.kt`](./shared/src/commonMain/kotlin/com/rng/securemedicalintakeapp/ui/TriageScreen.kt). |
| **Firebase Authentication** | Establishes Anonymous Auth session (`Firebase.auth.signInAnonymously()`) creating secure UIDs tied to each triage intake. |

---

## 🚀 Key App Features & Competition Scenarios

1. 🏥 **Material 3 eCaring Staff Clinical Triage Card:**
   * **Color-Coded Banner:** `HIGH URGENCY` (Red), `MODERATE URGENCY` (Amber), `LOW URGENCY` (Green).
   * **Hospital ESI Classification:** Categorizes intake into `ESI 1` through `ESI 5`.
   * **Staff Physician Action Box:** Displays immediate clinical guidance (*"📋 Staff Physician Action: Urgent Multi-Resource Evaluation"*).
   * **Smart Follow-Up Questions:** Identifies missing clinical details with quick chips (*"+ Clarify Drug allergy status"*).
   * **Pain Scale Progress Bar:** Renders `Pain Severity Rating: 8/10` with linear progress bar.
   * **Symptoms, Medications & Allergies Chips:** Organized Material 3 `FlowRow` chips.
   * **Firestore Sync Footer:** Shows real-time sync status (`"SYNCED"` vs `"QUEUED_OFFLINE"`).
   * **Collapsible Raw Payload Drawer:** Monospace green-on-dark JSON inspection drawer (`Inspect Raw Payload`).

2. ⚙️ **Interactive Remote Config Live Tuning Panel:**
   * Tap `⚙️ Config` top-bar button to adjust context fallback thresholds (`300` vs `1200` chars) and AI models (`gemini-1.5-flash` vs `gemini-nano`) live.

3. 🎙️ **Hands-Free Emergency Voice Intake:**
   * Paramedic-ready microphone button simulating hands-free voice dictation (`🎙️ Listening (RECORD_AUDIO)...`).

4. ✈️ **Offline Emergency Mode:**
   * Operates without Wi-Fi or cellular connectivity, queuing records locally until internet connection is restored.

5. 🧪 **5 Competition Test Scenarios:**
   * **Scenario 1 (Standard Local - Zero PHI):** Sarah Jenkins, DOB 04/12/1982, phone 555-0192 (PII stripped in 12ms).
   * **Scenario 2 (Smart Follow-Up):** Asks user for missing clinical details with interactive chips.
   * **Scenario 3 (Offline Clinic):** Carlos Mendez, ladder fall, pain 8/10 (Queued for sync).
   * **Scenario 4 (Remote Config):** Top-bar live control panel tuning context thresholds live.
   * **Scenario 5 (Complex History):** Alexander Montgomery 600+ word report (App Check Cloud Fallback).

---

## 🔮 Future Roadmap (What's Next)

1. **Clinical Simulation & Accuracy Validation:** Collaborating with medical research labs to evaluate on-device Gemini Nano triage ratings against anonymized, ground-truth emergency department datasets.
2. **HL7 FHIR Interoperability:** Planning a 1-click **HL7 FHIR JSON Export** feature so paramedics and triage nurses can easily export standardized, privacy-compliant triage resources into existing health record systems.
3. **Vital Sign & Medical IoT Integration:** Connecting live Bluetooth vital sign sensors (heart rate, SpO2, blood pressure) directly into the local on-device inference engine for real-time objective risk scoring.

---

## 🎥 Video & Presentation Media

* **Live Interactive Slide Deck:** [presentation.html](./presentation.html)
* **Master Android Screen Recording:** [nanotriage_demo.mp4](./nanotriage_demo.mp4) (`30.6 MB`)
* **iOS Target Screen Recording:** [nanotriage_ios_demo.mp4](./nanotriage_ios_demo.mp4) (`1.1 MB`)
* **ElevenLabs Studio Human Voiceover:** [presentation_voiceover.mp3](./presentation_voiceover.mp3) (`2.7 MB`)

---

## 🛠️ Project Structure & Building

```
SecureMedicalIntakeapp/
├── androidApp/                        # Android application entry point & Manifest
│   ├── google-services.json           # Firebase configuration
│   └── src/androidTest/               # UI Instrumented Tests
├── shared/                            # Kotlin Multiplatform Shared Module
│   ├── src/commonMain/                # Shared Compose Multiplatform UI, Business Logic & Repository
│   │   └── kotlin/com/rng/securemedicalintakeapp/
│   │       ├── ai/AiLogicEngine.kt    # KMP expect AI Logic interface
│   │       ├── data/IntakeModels.kt   # TriageResult data model
│   │       ├── repository/TriageRepository.kt # Firestore & Remote Config Repository
│   │       └── ui/TriageScreen.kt     # Material 3 Clinical Triage Card UI
│   ├── src/androidMain/               # Android actual implementations (Gemini Nano & Play Integrity)
│   └── src/iosMain/                   # iOS actual implementations (Neural Engine & App Attest)
├── DEVPOST_SUBMISSION.md              # Solo Developer Hackathon Submission Story
├── presentation.html                  # Interactive Presentation Deck with Digital Timer
├── NanoTriage_Demo.apk                # Downloadable Standalone Android APK (48.9 MB)
├── demo_script.sh                     # Master Recording Automation Shell Script
└── LICENSE                            # Apache 2.0 Open Source License
```

---

## 👤 Solo Developer Attribution
This project was designed, engineered, and built 100% solo by Rahul Girase during the official competition window.

---

## 📄 License
This project is licensed under the [Apache License 2.0](LICENSE).
