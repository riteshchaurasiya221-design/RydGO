package com.example.web

import android.net.Uri

object WebAppConfig {
  const val HOME_URL = "https://rydgoapp.edgeone.dev/"
  const val HOME_HOST = "rydgoapp.edgeone.dev"

  private val EXTERNAL_ACTION_SCHEMES = setOf("mailto", "tel")

  fun isSafeHttpsUrl(uri: Uri?): Boolean {
    if (uri == null) return false
    val scheme = uri.scheme?.lowercase() ?: return false
    val host = uri.host
    return scheme == "https" && !host.isNullOrBlank()
  }

  fun isTrustedGeolocationOrigin(origin: String?): Boolean {
    if (origin.isNullOrBlank()) return false
    val uri = runCatching { Uri.parse(origin) }.getOrNull() ?: return false
    return uri.scheme.equals("https", ignoreCase = true) &&
      uri.host.equals(HOME_HOST, ignoreCase = true)
  }

  fun isSafeExternalAction(uri: Uri?): Boolean {
    if (uri == null) return false
    val scheme = uri.scheme?.lowercase() ?: return false
    return scheme in EXTERNAL_ACTION_SCHEMES
  }

  fun extractDisplayHost(url: String): String {
    val parsed = runCatching { Uri.parse(url) }.getOrNull()
    return parsed?.host?.takeIf { it.isNotBlank() } ?: HOME_HOST
  }
}
