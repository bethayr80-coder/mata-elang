package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ScriptConfig
import com.example.data.ScriptPreferencesRepository
import com.example.data.ScriptShortcut
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface ScriptUiState {
  data object Loading : ScriptUiState

  data class Setup(
    val urlInput: String = "",
    val titleInput: String = "",
    val isFullscreen: Boolean = false,
    val shortcuts: List<ScriptShortcut> = emptyList(),
    val urlError: String? = null,
    val canCancel: Boolean = false,
  ) : ScriptUiState

  data class WebApp(
    val url: String,
    val title: String,
    val isFullscreen: Boolean,
    val shortcuts: List<ScriptShortcut>,
    val isPageLoading: Boolean = true,
    val loadProgress: Int = 10,
    val errorMessage: String? = null,
    val reloadToken: Int = 0,
  ) : ScriptUiState
}

enum class UrlValidationError {
  EMPTY,
  INVALID,
}

class ScriptAppViewModel(private val repository: ScriptPreferencesRepository) : ViewModel() {

  private val _uiState = MutableStateFlow<ScriptUiState>(ScriptUiState.Loading)
  val uiState: StateFlow<ScriptUiState> = _uiState.asStateFlow()

  private var latestConfig = ScriptConfig()

  init {
    viewModelScope.launch {
      val initial = repository.configFlow.first()
      latestConfig = initial
      _uiState.value =
        if (initial.activeUrl.isNotBlank()) {
          ScriptUiState.WebApp(
            url = initial.activeUrl,
            title = initial.activeTitle,
            isFullscreen = initial.isFullscreen,
            shortcuts = initial.shortcuts,
          )
        } else {
          ScriptUiState.Setup(
            urlInput = "",
            titleInput = "",
            isFullscreen = initial.isFullscreen,
            shortcuts = initial.shortcuts,
            canCancel = false,
          )
        }

      repository.configFlow.collect { updated -> latestConfig = updated }
    }
  }

  fun onUrlChanged(value: String) {
    val current = _uiState.value as? ScriptUiState.Setup ?: return
    _uiState.value = current.copy(urlInput = value, urlError = null)
  }

  fun onTitleChanged(value: String) {
    val current = _uiState.value as? ScriptUiState.Setup ?: return
    _uiState.value = current.copy(titleInput = value)
  }

  fun onFullscreenToggled(enabled: Boolean) {
    val current = _uiState.value as? ScriptUiState.Setup ?: return
    _uiState.value = current.copy(isFullscreen = enabled)
  }

  fun saveAndLaunch(emptyErrorText: String, invalidErrorText: String) {
    val current = _uiState.value as? ScriptUiState.Setup ?: return
    val raw = current.urlInput.trim()

    if (raw.isEmpty()) {
      _uiState.value = current.copy(urlError = emptyErrorText)
      return
    }
    if (!ScriptPreferencesRepository.isValidWebUrl(raw)) {
      _uiState.value = current.copy(urlError = invalidErrorText)
      return
    }

    val normalizedUrl = ScriptPreferencesRepository.normalizeUrl(raw)
    val resolvedTitle =
      current.titleInput.trim().ifBlank {
        ScriptPreferencesRepository.deriveDefaultTitle(normalizedUrl)
      }
    val fullscreen = current.isFullscreen

    viewModelScope.launch {
      repository.saveActiveConfig(normalizedUrl, resolvedTitle, fullscreen)
      val refreshed = repository.configFlow.first()
      latestConfig = refreshed
      _uiState.value =
        ScriptUiState.WebApp(
          url = refreshed.activeUrl,
          title = refreshed.activeTitle,
          isFullscreen = refreshed.isFullscreen,
          shortcuts = refreshed.shortcuts,
          isPageLoading = true,
          loadProgress = 15,
          errorMessage = null,
          reloadToken = 0,
        )
    }
  }

  fun openShortcut(shortcut: ScriptShortcut) {
    val currentSetup = _uiState.value as? ScriptUiState.Setup
    val fullscreen = currentSetup?.isFullscreen ?: latestConfig.isFullscreen
    viewModelScope.launch {
      repository.saveActiveConfig(shortcut.url, shortcut.title, fullscreen)
      val refreshed = repository.configFlow.first()
      latestConfig = refreshed
      _uiState.value =
        ScriptUiState.WebApp(
          url = refreshed.activeUrl,
          title = refreshed.activeTitle,
          isFullscreen = refreshed.isFullscreen,
          shortcuts = refreshed.shortcuts,
          isPageLoading = true,
          loadProgress = 15,
          errorMessage = null,
        )
    }
  }

  fun deleteShortcut(shortcut: ScriptShortcut) {
    viewModelScope.launch {
      repository.removeShortcut(shortcut.url)
      val refreshed = repository.configFlow.first()
      latestConfig = refreshed
      val current = _uiState.value
      if (current is ScriptUiState.Setup) {
        _uiState.value = current.copy(shortcuts = refreshed.shortcuts)
      } else if (current is ScriptUiState.WebApp) {
        _uiState.value = current.copy(shortcuts = refreshed.shortcuts)
      }
    }
  }

  fun openSetupFromWebApp() {
    val current = _uiState.value as? ScriptUiState.WebApp ?: return
    _uiState.value =
      ScriptUiState.Setup(
        urlInput = current.url,
        titleInput = current.title,
        isFullscreen = current.isFullscreen,
        shortcuts = latestConfig.shortcuts,
        urlError = null,
        canCancel = true,
      )
  }

  fun cancelSetup() {
    val current = _uiState.value as? ScriptUiState.Setup ?: return
    if (!current.canCancel || latestConfig.activeUrl.isBlank()) return
    _uiState.value =
      ScriptUiState.WebApp(
        url = latestConfig.activeUrl,
        title = latestConfig.activeTitle,
        isFullscreen = latestConfig.isFullscreen,
        shortcuts = latestConfig.shortcuts,
        isPageLoading = false,
        loadProgress = 100,
      )
  }

  fun refreshWebApp() {
    val current = _uiState.value as? ScriptUiState.WebApp ?: return
    _uiState.value =
      current.copy(
        isPageLoading = true,
        loadProgress = 15,
        errorMessage = null,
        reloadToken = current.reloadToken + 1,
      )
  }

  fun updateLoadProgress(progress: Int) {
    val current = _uiState.value as? ScriptUiState.WebApp ?: return
    _uiState.value =
      current.copy(
        loadProgress = progress,
        isPageLoading = progress < 100,
      )
  }

  fun onPageFinished() {
    val current = _uiState.value as? ScriptUiState.WebApp ?: return
    _uiState.value = current.copy(isPageLoading = false, loadProgress = 100)
  }

  fun onPageError(description: String?) {
    val current = _uiState.value as? ScriptUiState.WebApp ?: return
    _uiState.value =
      current.copy(
        isPageLoading = false,
        loadProgress = 100,
        errorMessage = description ?: "Terjadi kesalahan saat memuat halaman.",
      )
  }

  companion object {
    fun factory(repository: ScriptPreferencesRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return ScriptAppViewModel(repository) as T
        }
      }
  }
}
