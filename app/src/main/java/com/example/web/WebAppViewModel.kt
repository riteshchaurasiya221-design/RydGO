package com.example.web

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class WebErrorKind {
  OFFLINE,
  SSL_BLOCKED,
  CONNECTION,
}

sealed interface WebPageLoadState {
  data object Loading : WebPageLoadState

  data object Ready : WebPageLoadState

  data class Error(val kind: WebErrorKind) : WebPageLoadState
}

data class WebAppUiState(
  val currentUrl: String = WebAppConfig.HOME_URL,
  val displayHost: String = WebAppConfig.HOME_HOST,
  val pageTitle: String = "",
  val progress: Int = 0,
  val isLoading: Boolean = true,
  val hasCompletedInitialLoad: Boolean = false,
  val canGoBack: Boolean = false,
  val canGoForward: Boolean = false,
  val isSecureHttps: Boolean = true,
  val isFullscreen: Boolean = false,
  val isOptionsSheetVisible: Boolean = false,
  val loadState: WebPageLoadState = WebPageLoadState.Loading,
  @StringRes val snackbarMessageResId: Int? = null,
)

class WebAppViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(WebAppUiState())
  val uiState: StateFlow<WebAppUiState> = _uiState.asStateFlow()

  fun onPageStarted(url: String?, canGoBack: Boolean, canGoForward: Boolean) {
    val resolvedUrl = url?.takeIf { it.isNotBlank() } ?: _uiState.value.currentUrl
    _uiState.update { state ->
      state.copy(
        currentUrl = resolvedUrl,
        displayHost = WebAppConfig.extractDisplayHost(resolvedUrl),
        isSecureHttps = resolvedUrl.startsWith("https://", ignoreCase = true),
        isLoading = true,
        canGoBack = canGoBack,
        canGoForward = canGoForward,
        loadState = if (state.loadState is WebPageLoadState.Error) WebPageLoadState.Loading else state.loadState,
      )
    }
  }

  fun onProgressChanged(progress: Int) {
    val clamped = progress.coerceIn(0, 100)
    _uiState.update { state ->
      val reachedContent = clamped >= 30 || state.hasCompletedInitialLoad
      state.copy(
        progress = clamped,
        isLoading = clamped < 100,
        hasCompletedInitialLoad = reachedContent,
        loadState =
          if (state.loadState is WebPageLoadState.Loading && reachedContent) {
            WebPageLoadState.Ready
          } else {
            state.loadState
          },
      )
    }
  }

  fun onTitleReceived(title: String?) {
    val cleaned = title?.trim().orEmpty()
    if (cleaned.isNotEmpty() && !cleaned.startsWith("http", ignoreCase = true)) {
      _uiState.update { it.copy(pageTitle = cleaned) }
    }
  }

  fun onPageFinished(url: String?, canGoBack: Boolean, canGoForward: Boolean) {
    val resolvedUrl = url?.takeIf { it.isNotBlank() } ?: _uiState.value.currentUrl
    _uiState.update { state ->
      state.copy(
        currentUrl = resolvedUrl,
        displayHost = WebAppConfig.extractDisplayHost(resolvedUrl),
        isSecureHttps = resolvedUrl.startsWith("https://", ignoreCase = true),
        progress = 100,
        isLoading = false,
        hasCompletedInitialLoad = true,
        canGoBack = canGoBack,
        canGoForward = canGoForward,
        loadState =
          if (state.loadState is WebPageLoadState.Error) state.loadState else WebPageLoadState.Ready,
      )
    }
  }

  fun onHistoryUpdated(canGoBack: Boolean, canGoForward: Boolean) {
    _uiState.update { it.copy(canGoBack = canGoBack, canGoForward = canGoForward) }
  }

  fun onPageError(kind: WebErrorKind) {
    _uiState.update {
      it.copy(
        isLoading = false,
        progress = 100,
        hasCompletedInitialLoad = true,
        loadState = WebPageLoadState.Error(kind),
      )
    }
  }

  fun onRetryRequested() {
    _uiState.update {
      it.copy(
        isLoading = true,
        progress = 10,
        loadState = WebPageLoadState.Loading,
      )
    }
  }

  fun toggleFullscreen() {
    _uiState.update {
      it.copy(
        isFullscreen = !it.isFullscreen,
        isOptionsSheetVisible = false,
      )
    }
  }

  fun setOptionsSheetVisible(visible: Boolean) {
    _uiState.update { it.copy(isOptionsSheetVisible = visible) }
  }

  fun showSnackbar(@StringRes messageResId: Int) {
    _uiState.update { it.copy(snackbarMessageResId = messageResId) }
  }

  fun onSessionCleared() {
    _uiState.update {
      it.copy(
        isOptionsSheetVisible = false,
        isLoading = true,
        progress = 5,
        loadState = WebPageLoadState.Loading,
        snackbarMessageResId = R.string.snackbar_session_cleared,
      )
    }
  }

  fun clearSnackbar() {
    _uiState.update { it.copy(snackbarMessageResId = null) }
  }
}
