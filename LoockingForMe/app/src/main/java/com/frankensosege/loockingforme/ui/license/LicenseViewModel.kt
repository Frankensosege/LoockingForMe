package com.frankensosege.loockingforme.ui.license

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.frankensosege.loockingforme.data.model.SupportedLanguage
import com.frankensosege.loockingforme.data.strings.AppStrings
import com.frankensosege.loockingforme.data.strings.StringsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

/** 오픈소스 라이선스 화면 UI 상태 */
data class LicenseUiState(
    val strings: AppStrings = AppStrings.defaultStrings,
)

class LicenseViewModel(
    private val stringsRepository: StringsRepository,
    private val appContext: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LicenseUiState())
    val uiState: StateFlow<LicenseUiState> = _uiState.asStateFlow()

    init {
        loadStrings()
    }

    private fun loadStrings() {
        val prefs = appContext.getSharedPreferences("lfmf_settings", Context.MODE_PRIVATE)
        val langCode = prefs.getString("language_code", SupportedLanguage.KOREAN.code)
            ?: SupportedLanguage.KOREAN.code
        stringsRepository.getStrings(langCode)
            .onEach { strings -> _uiState.value = LicenseUiState(strings = strings) }
            .launchIn(viewModelScope)
    }

    class Factory(
        private val stringsRepository: StringsRepository,
        private val appContext: Context,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LicenseViewModel(stringsRepository, appContext) as T
    }
}
