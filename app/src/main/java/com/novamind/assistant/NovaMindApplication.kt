package com.novamind.assistant

import android.app.Application
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.initialize
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NovaMindApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // App Check must be initialized before any other Firebase service.
        // It automatically protects all Firebase.ai() (Gemini) calls with no further changes needed.
        Firebase.initialize(context = this)
        Firebase.appCheck.installAppCheckProviderFactory(
            if (BuildConfig.DEBUG) {
                // Debug provider: prints a UUID token to Logcat on first run.
                // Register that token in Firebase Console → App Check → Manage debug tokens.
                DebugAppCheckProviderFactory.getInstance()
            } else {
                PlayIntegrityAppCheckProviderFactory.getInstance()
            }
        )
    }
}
