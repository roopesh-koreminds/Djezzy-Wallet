package com.koreminds.djezzywallet

import android.app.Application
import com.koreminds.djezzywallet.util.LanguageManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class DjezzyWalletApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Restore the user's chosen language on every app launch
        LanguageManager.applyOnStartup(this)
    }
}
