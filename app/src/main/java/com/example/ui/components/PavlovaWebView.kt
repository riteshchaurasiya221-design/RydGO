package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.os.Message
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.GeolocationPermissions
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.web.WebAppConfig
import com.example.web.WebErrorKind

@Stable
class PavlovaWebController {
  internal var webView: WebView? = null

  fun goBack() {
    val view = webView ?: return
    if (view.canGoBack()) {
      view.goBack()
    }
  }

  fun goForward() {
    val view = webView ?: return
    if (view.canGoForward()) {
      view.goForward()
    }
  }

  fun reload() {
    val view = webView ?: return
    if (view.url.isNullOrBlank()) {
      view.loadUrl(WebAppConfig.HOME_URL)
    } else {
      view.reload()
    }
  }

  fun loadHome() {
    webView?.loadUrl(WebAppConfig.HOME_URL)
  }

  fun clearSessionAndReload() {
    val view = webView ?: return
    val cookieManager = CookieManager.getInstance()
    cookieManager.removeAllCookies {
      cookieManager.flush()
      view.post {
        view.clearCache(true)
        view.clearHistory()
        view.loadUrl(WebAppConfig.HOME_URL)
      }
    }
  }
}

@Composable
fun rememberPavlovaWebController(): PavlovaWebController = remember { PavlovaWebController() }

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PavlovaWebView(
  controller: PavlovaWebController,
  initialUrl: String,
  webViewKey: Int,
  useSoftwareLayer: Boolean,
  onPageStarted: (url: String?, canGoBack: Boolean, canGoForward: Boolean) -> Unit,
  onPageFinished: (url: String?, canGoBack: Boolean, canGoForward: Boolean) -> Unit,
  onProgressChanged: (Int) -> Unit,
  onTitleReceived: (String?) -> Unit,
  onHistoryUpdated: (canGoBack: Boolean, canGoForward: Boolean) -> Unit,
  onPageError: (WebErrorKind) -> Unit,
  onRenderProcessCrash: () -> Unit,
  onExternalActionUri: (Uri) -> Unit,
  onBlockedScheme: () -> Unit,
  onGeolocationPermissionRequest: (
    origin: String,
    callback: GeolocationPermissions.Callback,
  ) -> Unit,
  onGeolocationPermissionCancelled: () -> Unit,
  onShowFileChooser: (
    callback: ValueCallback<Array<Uri>>,
    mimeTypes: Array<String>,
    allowMultiple: Boolean,
  ) -> Unit,
  onShowCustomView: (View, WebChromeClient.CustomViewCallback) -> Unit,
  onHideCustomView: () -> Unit,
  modifier: Modifier = Modifier,
) {
  key(webViewKey) {
    DisposableEffect(controller, webViewKey) {
      onDispose {
        controller.webView?.apply {
          stopLoading()
          webChromeClient = null
          destroy()
        }
        controller.webView = null
      }
    }

    AndroidView(
      modifier = modifier.fillMaxSize(),
      factory = { context ->
        WebView(context).apply {
          layoutParams =
            ViewGroup.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
          isFocusable = true
          isFocusableInTouchMode = true

          if (useSoftwareLayer) {
            setLayerType(View.LAYER_TYPE_SOFTWARE, null)
          }

          settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            setGeolocationEnabled(true)
            useWideViewPort = true
            loadWithOverviewMode = true
            builtInZoomControls = false
            displayZoomControls = false
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(true)
            mediaPlaybackRequiresUserGesture = false
            allowFileAccess = false
            allowContentAccess = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
              safeBrowsingEnabled = true
            }
          }

          val cookieManager = CookieManager.getInstance()
          cookieManager.setAcceptCookie(true)
          cookieManager.setAcceptThirdPartyCookies(this, true)

          webViewClient =
            object : WebViewClient() {
              override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?,
              ): Boolean {
                val uri = request?.url ?: return true
                val rawUrl = uri.toString()
                if (rawUrl.equals("about:blank", ignoreCase = true)) {
                  return false
                }
                return when {
                  WebAppConfig.isSafeHttpsUrl(uri) -> false
                  WebAppConfig.isSafeExternalAction(uri) -> {
                    onExternalActionUri(uri)
                    true
                  }
                  else -> {
                    if (request.isForMainFrame) {
                      onBlockedScheme()
                    }
                    true
                  }
                }
              }

              override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                onPageStarted(url, view?.canGoBack() == true, view?.canGoForward() == true)
              }

              override fun onPageFinished(view: WebView?, url: String?) {
                CookieManager.getInstance().flush()
                onPageFinished(url, view?.canGoBack() == true, view?.canGoForward() == true)
              }

              override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                onHistoryUpdated(view?.canGoBack() == true, view?.canGoForward() == true)
              }

              override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?,
              ) {
                if (request?.isForMainFrame == true) {
                  val kind =
                    if (!isNetworkAvailable(context)) {
                      WebErrorKind.OFFLINE
                    } else {
                      WebErrorKind.CONNECTION
                    }
                  onPageError(kind)
                }
              }

              override fun onReceivedSslError(
                view: WebView?,
                handler: SslErrorHandler?,
                error: SslError?,
              ) {
                // Strictly reject invalid TLS certificates rather than bypassing verification
                handler?.cancel()
                onPageError(WebErrorKind.SSL_BLOCKED)
              }

              override fun onRenderProcessGone(
                view: WebView?,
                detail: RenderProcessGoneDetail?,
              ): Boolean {
                // Recover cleanly instead of letting a GPU/renderer crash terminate the app
                onRenderProcessCrash()
                return true
              }
            }

        webChromeClient =
          object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
              onProgressChanged(newProgress)
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
              onTitleReceived(title)
            }

            override fun onGeolocationPermissionsShowPrompt(
              origin: String?,
              callback: GeolocationPermissions.Callback?,
            ) {
              if (origin.isNullOrBlank() || callback == null) return
              if (WebAppConfig.isTrustedGeolocationOrigin(origin)) {
                onGeolocationPermissionRequest(origin, callback)
              } else {
                callback.invoke(origin, false, false)
              }
            }

            override fun onGeolocationPermissionsHidePrompt() {
              onGeolocationPermissionCancelled()
            }

            override fun onShowFileChooser(
              webView: WebView?,
              filePathCallback: ValueCallback<Array<Uri>>?,
              fileChooserParams: FileChooserParams?,
            ): Boolean {
              if (filePathCallback == null) return false
              val mimeTypes =
                fileChooserParams
                  ?.acceptTypes
                  ?.map { it.trim() }
                  ?.filter { it.contains("/") && !it.contains("*") || it.endsWith("/*") }
                  ?.toTypedArray()
                  ?.takeIf { it.isNotEmpty() } ?: arrayOf("*/*")
              val allowMultiple =
                fileChooserParams?.mode == FileChooserParams.MODE_OPEN_MULTIPLE
              onShowFileChooser(filePathCallback, mimeTypes, allowMultiple)
              return true
            }

            override fun onCreateWindow(
              view: WebView?,
              isDialog: Boolean,
              isUserGesture: Boolean,
              resultMsg: Message?,
            ): Boolean {
              val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
              val tempWebView =
                WebView(context).apply {
                  settings.allowFileAccess = false
                  settings.allowContentAccess = false
                  webViewClient =
                    object : WebViewClient() {
                      private fun routeAndDestroy(popupView: WebView?, targetUri: Uri?) {
                        if (WebAppConfig.isSafeHttpsUrl(targetUri)) {
                          view?.loadUrl(targetUri.toString())
                        } else if (
                          WebAppConfig.isSafeExternalAction(targetUri) && targetUri != null
                        ) {
                          onExternalActionUri(targetUri)
                        } else {
                          onBlockedScheme()
                        }
                        popupView?.stopLoading()
                        popupView?.destroy()
                      }

                      override fun shouldOverrideUrlLoading(
                        popupView: WebView?,
                        request: WebResourceRequest?,
                      ): Boolean {
                        routeAndDestroy(popupView, request?.url)
                        return true
                      }

                      override fun onPageStarted(
                        popupView: WebView?,
                        url: String?,
                        favicon: Bitmap?,
                      ) {
                        val targetUri = url?.let { runCatching { Uri.parse(it) }.getOrNull() }
                        routeAndDestroy(popupView, targetUri)
                      }
                    }
                }
              transport.webView = tempWebView
              resultMsg.sendToTarget()
              return true
            }

            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
              if (view != null && callback != null) {
                onShowCustomView(view, callback)
              }
            }

            override fun onHideCustomView() {
              onHideCustomView()
            }
          }

        controller.webView = this
        val startUri = runCatching { Uri.parse(initialUrl) }.getOrNull()
        val safeStartUrl =
          if (WebAppConfig.isSafeHttpsUrl(startUri)) initialUrl else WebAppConfig.HOME_URL
        loadUrl(safeStartUrl)
      }
    },
    update = { webView ->
      controller.webView = webView
    },
  )
  }
}

private fun isNetworkAvailable(context: Context): Boolean {
  val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
  val activeNetwork = cm.activeNetwork ?: return false
  val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
  return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}
