package com.koreminds.djezzywallet.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.koreminds.djezzywallet.util.LanguageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class LanguageViewModel @Inject constructor(
    application: Application
) : AndroidViewModel(application) {

    private val _currentLanguage = MutableStateFlow(
        LanguageManager.getSavedLanguage(application)
    )
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    val supportedLanguages = LanguageManager.supportedLanguages

    fun setLanguage(languageCode: String) {
        LanguageManager.setLanguage(getApplication(), languageCode)
        _currentLanguage.value = languageCode
    }
}
