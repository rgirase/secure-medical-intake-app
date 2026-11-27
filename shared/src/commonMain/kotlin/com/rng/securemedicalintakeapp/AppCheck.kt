package com.rng.securemedicalintakeapp

/**
 * Initializes Firebase App Check to secure cloud fallbacks and Firestore access.
 * Android actual installs PlayIntegrityAppCheckProviderFactory.
 * iOS actual installs AppAttestProviderFactory.
 */
expect fun setupAppCheck()
