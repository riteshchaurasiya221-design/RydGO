package com.example.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.view.View
import android.webkit.GeolocationPermissions
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.InitialLoadingOverlay
import com.example.ui.components.PavlovaWebView
import com.example.ui.components.WebErrorOverlay
import com.example.ui.components.rememberPavlovaWebController
import com.example.web.WebAppConfig
import com.example.web.WebAppViewModel
import com.example.web.WebPageLoadState

@Composable
fun PavlovaAppScreen(
  viewModel: WebAppViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val webController = rememberPavlovaWebController()
  val snackbarHostState = remember { SnackbarHostState() }
  var webViewKey by remember { mutableIntStateOf(0) }
  var useSoftwareLayer by remember { mutableStateOf(false) }

  // Zero-permission SAF document pickers for web <input type="file">
  var pendingFileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

  val singleFilePickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      pendingFileCallback?.onReceiveValue(if (uri != null) arrayOf(uri) else null)
      pendingFileCallback = null
    }

  val multipleFilePickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
      pendingFileCallback?.onReceiveValue(uris.takeIf { it.isNotEmpty() }?.toTypedArray())
      pendingFileCallback = null
    }

  // Runtime location permission flow for RydGO map live GPS
  var pendingGeoOrigin by remember { mutableStateOf<String?>(null) }
  var pendingGeoCallback by remember { mutableStateOf<GeolocationPermissions.Callback?>(null) }

  val locationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
      val granted =
        results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
          results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
      val origin = pendingGeoOrigin
      val callback = pendingGeoCallback
      if (origin != null && callback != null) {
        callback.invoke(origin, granted, false)
      }
      pendingGeoOrigin = null
      pendingGeoCallback = null
      if (!granted) {
        viewModel.showSnackbar(R.string.snackbar_location_denied)
      }
    }

  // HTML5 fullscreen custom view support
  var customFullscreenView by remember { mutableStateOf<View?>(null) }
  var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

  // Handle Android system Back button gracefully
  BackHandler(enabled = customFullscreenView != null || uiState.canGoBack) {
    when {
      customFullscreenView != null -> {
        customViewCallback?.onCustomViewHidden()
        customFullscreenView = null
        customViewCallback = null
      }
      uiState.canGoBack -> webController.goBack()
    }
  }

  // Show snackbar feedback messages
  val snackbarResId = uiState.snackbarMessageResId
  LaunchedEffect(snackbarResId) {
    if (snackbarResId != null) {
      snackbarHostState.showSnackbar(context.getString(snackbarResId))
      viewModel.clearSnackbar()
    }
  }

  val animatedProgress by
    animateFloatAsState(
      targetValue = (uiState.progress / 100f).coerceIn(0f, 1f),
      animationSpec = spring(stiffness = 300f),
      label = "rydgo_loading_progress",
    )

  Scaffold(
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.navigationBarsPadding(),
      )
    },
  ) { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .padding(innerPadding)
          .statusBarsPadding()
          .navigationBarsPadding()
          .imePadding(),
    ) {
      PavlovaWebView(
        controller = webController,
        initialUrl = uiState.currentUrl,
        webViewKey = webViewKey,
        useSoftwareLayer = useSoftwareLayer,
        onPageStarted = viewModel::onPageStarted,
        onPageFinished = viewModel::onPageFinished,
        onProgressChanged = viewModel::onProgressChanged,
        onTitleReceived = viewModel::onTitleReceived,
        onHistoryUpdated = viewModel::onHistoryUpdated,
        onPageError = viewModel::onPageError,
        onRenderProcessCrash = {
          useSoftwareLayer = true
          webViewKey += 1
          viewModel.onRetryRequested()
        },
        onExternalActionUri = { uri ->
          if (!launchSafeExternalUri(context, uri)) {
            viewModel.showSnackbar(R.string.snackbar_no_browser)
          }
        },
        onBlockedScheme = { viewModel.showSnackbar(R.string.snackbar_blocked_scheme) },
        onGeolocationPermissionRequest = { origin, callback ->
          if (hasLocationPermission(context)) {
            callback.invoke(origin, true, false)
          } else {
            pendingGeoOrigin = origin
            pendingGeoCallback = callback
            locationPermissionLauncher.launch(
              arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
              )
            )
          }
        },
        onGeolocationPermissionCancelled = {
          pendingGeoOrigin = null
          pendingGeoCallback = null
        },
        onShowFileChooser = { callback, mimeTypes, allowMultiple ->
          pendingFileCallback?.onReceiveValue(null)
          pendingFileCallback = callback
          if (allowMultiple) {
            multipleFilePickerLauncher.launch(mimeTypes)
          } else {
            singleFilePickerLauncher.launch(mimeTypes)
          }
        },
        onShowCustomView = { view, callback ->
          customFullscreenView = view
          customViewCallback = callback
        },
        onHideCustomView = {
          customFullscreenView = null
          customViewCallback = null
        },
        modifier = Modifier.fillMaxSize(),
      )

      if (uiState.isLoading && uiState.hasCompletedInitialLoad) {
        LinearProgressIndicator(
          progress = { animatedProgress },
          modifier = Modifier.fillMaxWidth().height(3.dp).align(Alignment.TopCenter),
          color = MaterialTheme.colorScheme.primary,
          trackColor = Color.Transparent,
        )
      }

      val loadState = uiState.loadState
      if (loadState is WebPageLoadState.Error) {
        WebErrorOverlay(
          errorKind = loadState.kind,
          onRetry = {
            viewModel.onRetryRequested()
            webController.reload()
          },
          onOpenInBrowser = {
            val target = runCatching { Uri.parse(uiState.currentUrl) }.getOrNull()
            if (
              target == null ||
                !WebAppConfig.isSafeHttpsUrl(target) ||
                !launchSafeExternalUri(context, target)
            ) {
              viewModel.showSnackbar(R.string.snackbar_no_browser)
            }
          },
        )
      }

      InitialLoadingOverlay(
        visible = !uiState.hasCompletedInitialLoad && uiState.loadState is WebPageLoadState.Loading,
        progress = uiState.progress,
      )

      val activeCustomView = customFullscreenView
      if (activeCustomView != null) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
          AndroidView(
            factory = { activeCustomView },
            modifier = Modifier.fillMaxSize(),
          )
        }
      }
    }
  }
}

private fun hasLocationPermission(context: Context): Boolean {
  val fine =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
      PackageManager.PERMISSION_GRANTED
  val coarse =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
      PackageManager.PERMISSION_GRANTED
  return fine || coarse
}

private fun launchSafeExternalUri(context: Context, uri: Uri): Boolean {
  if (!WebAppConfig.isSafeHttpsUrl(uri) && !WebAppConfig.isSafeExternalAction(uri)) {
    return false
  }
  return try {
    val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
    true
  } catch (_: ActivityNotFoundException) {
    false
  }
}
