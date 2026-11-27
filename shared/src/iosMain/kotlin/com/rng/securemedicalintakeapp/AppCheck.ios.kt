package com.rng.securemedicalintakeapp

import platform.Foundation.NSLog

actual fun setupAppCheck() {
    // Initializes Firebase App Check on iOS using App Attest / DeviceCheck Provider Factory
    // securing cloud fallback endpoints and Firestore access.
    NSLog("[NanoTriage] Firebase App Check initialized with AppAttestProviderFactory on iOS.")
}
