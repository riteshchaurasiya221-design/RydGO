package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.web.WebAppUiState
import com.example.web.WebErrorKind

@Composable
fun PavlovaTopBar(
  uiState: WebAppUiState,
  onReload: () -> Unit,
  onToggleFullscreen: () -> Unit,
  onOpenOptions: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val animatedProgress by
    animateFloatAsState(
      targetValue = (uiState.progress / 100f).coerceIn(0f, 1f),
      animationSpec = spring(stiffness = 300f),
      label = "web_loading_progress",
    )

  Surface(
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.size(34.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector =
                if (uiState.isSecureHttps) Icons.Filled.Lock else Icons.Outlined.Shield,
              contentDescription = stringResource(R.string.cd_secure_connection),
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(18.dp),
            )
          }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = uiState.pageTitle.ifBlank { stringResource(R.string.app_name) },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = uiState.displayHost,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        IconButton(
          onClick = onReload,
          modifier = Modifier.testTag("top_reload_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = stringResource(R.string.cd_reload_page),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        IconButton(
          onClick = onToggleFullscreen,
          modifier = Modifier.testTag("top_fullscreen_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Fullscreen,
            contentDescription = stringResource(R.string.cd_enter_fullscreen),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        IconButton(
          onClick = onOpenOptions,
          modifier = Modifier.testTag("top_options_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.MoreVert,
            contentDescription = stringResource(R.string.cd_open_menu),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (uiState.isLoading) {
        LinearProgressIndicator(
          progress = { animatedProgress },
          modifier = Modifier.fillMaxWidth().height(3.dp),
          color = MaterialTheme.colorScheme.primary,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
      } else {
        HorizontalDivider(
          thickness = 1.dp,
          color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
        )
      }
    }
  }
}

@Composable
fun PavlovaBottomBar(
  canGoBack: Boolean,
  canGoForward: Boolean,
  onBack: () -> Unit,
  onForward: () -> Unit,
  onHome: () -> Unit,
  onReload: () -> Unit,
  onOpenOptions: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 4.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
      HorizontalDivider(
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.24f),
      )
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onBack,
          enabled = canGoBack,
          modifier = Modifier.testTag("nav_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.cd_go_back),
          )
        }
        IconButton(
          onClick = onForward,
          enabled = canGoForward,
          modifier = Modifier.testTag("nav_forward_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = stringResource(R.string.cd_go_forward),
          )
        }
        IconButton(
          onClick = onHome,
          modifier = Modifier.testTag("nav_home_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Home,
            contentDescription = stringResource(R.string.cd_go_home),
            tint = MaterialTheme.colorScheme.primary,
          )
        }
        IconButton(
          onClick = onReload,
          modifier = Modifier.testTag("nav_reload_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = stringResource(R.string.cd_reload_page),
          )
        }
        IconButton(
          onClick = onOpenOptions,
          modifier = Modifier.testTag("nav_options_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.MoreVert,
            contentDescription = stringResource(R.string.cd_open_menu),
          )
        }
      }
    }
  }
}

@Composable
fun PavlovaNavRail(
  canGoBack: Boolean,
  canGoForward: Boolean,
  onBack: () -> Unit,
  onForward: () -> Unit,
  onHome: () -> Unit,
  onReload: () -> Unit,
  onOpenOptions: () -> Unit,
  modifier: Modifier = Modifier,
) {
  NavigationRail(
    modifier = modifier.statusBarsPadding().navigationBarsPadding(),
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Spacer(modifier = Modifier.height(8.dp))
    NavigationRailItem(
      selected = false,
      onClick = onBack,
      enabled = canGoBack,
      icon = {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = stringResource(R.string.cd_go_back),
        )
      },
      label = { Text(stringResource(R.string.nav_back)) },
      modifier = Modifier.testTag("rail_back_button"),
    )
    NavigationRailItem(
      selected = false,
      onClick = onForward,
      enabled = canGoForward,
      icon = {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = stringResource(R.string.cd_go_forward),
        )
      },
      label = { Text(stringResource(R.string.nav_forward)) },
      modifier = Modifier.testTag("rail_forward_button"),
    )
    NavigationRailItem(
      selected = true,
      onClick = onHome,
      icon = {
        Icon(
          imageVector = Icons.Outlined.Home,
          contentDescription = stringResource(R.string.cd_go_home),
        )
      },
      label = { Text(stringResource(R.string.nav_home)) },
      modifier = Modifier.testTag("rail_home_button"),
    )
    NavigationRailItem(
      selected = false,
      onClick = onReload,
      icon = {
        Icon(
          imageVector = Icons.Filled.Refresh,
          contentDescription = stringResource(R.string.cd_reload_page),
        )
      },
      label = { Text(stringResource(R.string.nav_reload)) },
      modifier = Modifier.testTag("rail_reload_button"),
    )
    NavigationRailItem(
      selected = false,
      onClick = onOpenOptions,
      icon = {
        Icon(
          imageVector = Icons.Filled.MoreVert,
          contentDescription = stringResource(R.string.cd_open_menu),
        )
      },
      label = { Text(stringResource(R.string.nav_options)) },
      modifier = Modifier.testTag("rail_options_button"),
    )
  }
}

@Composable
fun FullscreenRestorePill(
  onExitFullscreen: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.statusBarsPadding().padding(12.dp),
    shape = CircleShape,
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
    tonalElevation = 6.dp,
    shadowElevation = 6.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
  ) {
    IconButton(
      onClick = onExitFullscreen,
      modifier = Modifier.testTag("exit_fullscreen_button"),
    ) {
      Icon(
        imageVector = Icons.Filled.CloseFullscreen,
        contentDescription = stringResource(R.string.cd_exit_fullscreen),
        tint = MaterialTheme.colorScheme.primary,
      )
    }
  }
}

@Composable
fun InitialLoadingOverlay(
  visible: Boolean,
  progress: Int,
  modifier: Modifier = Modifier,
) {
  val previewLogo =
    if (LocalInspectionMode.current) {
      painterResource(R.drawable.img_launcher_rydgo_1798389860163)
    } else {
      null
    }

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(),
    exit = fadeOut(),
    modifier = modifier,
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  MaterialTheme.colorScheme.primary,
                  MaterialTheme.colorScheme.primaryContainer,
                )
            )
          ),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(32.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(26.dp),
          color = MaterialTheme.colorScheme.primary,
          tonalElevation = 8.dp,
          shadowElevation = 12.dp,
          border = BorderStroke(2.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f)),
          modifier = Modifier.size(96.dp),
        ) {
          AsyncImage(
            model = R.drawable.img_launcher_rydgo_1798389860163,
            contentDescription = stringResource(R.string.cd_app_logo),
            placeholder = previewLogo,
            error = previewLogo,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onPrimary,
        )

        Text(
          text = stringResource(R.string.app_tagline),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f),
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text =
            if (progress > 0) {
              stringResource(R.string.app_subtitle_loading)
            } else {
              stringResource(R.string.app_subtitle_connecting)
            },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
        )

        CircularProgressIndicator(
          color = MaterialTheme.colorScheme.onPrimary,
          strokeWidth = 3.dp,
          modifier = Modifier.size(28.dp),
        )
      }
    }
  }
}

@Composable
fun WebErrorOverlay(
  errorKind: WebErrorKind,
  onRetry: () -> Unit,
  onOpenInBrowser: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val previewBanner =
    if (LocalInspectionMode.current) {
      painterResource(R.drawable.img_offline_banner_1798388465808)
    } else {
      null
    }

  val titleRes =
    when (errorKind) {
      WebErrorKind.OFFLINE -> R.string.error_title_offline
      WebErrorKind.SSL_BLOCKED,
      WebErrorKind.CONNECTION -> R.string.error_title_connection
    }
  val bodyRes =
    when (errorKind) {
      WebErrorKind.OFFLINE -> R.string.error_body_offline
      WebErrorKind.SSL_BLOCKED -> R.string.error_body_ssl
      WebErrorKind.CONNECTION -> R.string.error_body_generic
    }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .verticalScroll(rememberScrollState())
        .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
      shape = MaterialTheme.shapes.large,
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 4.dp,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
      ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
          AsyncImage(
            model = R.drawable.img_offline_banner_1798388465808,
            contentDescription = stringResource(R.string.cd_offline_illustration),
            placeholder = previewBanner,
            error = previewBanner,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
            modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
          ) {
            Icon(
              imageVector =
                if (errorKind == WebErrorKind.SSL_BLOCKED) {
                  Icons.Outlined.Shield
                } else {
                  Icons.Outlined.CloudOff
                },
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.padding(10.dp).size(22.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
          text = stringResource(titleRes),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 24.dp),
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = stringResource(bodyRes),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 24.dp),
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        ) {
          Button(
            onClick = onRetry,
            modifier = Modifier.weight(1f).height(48.dp).testTag("error_retry_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Refresh,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.button_retry))
          }

          if (errorKind != WebErrorKind.SSL_BLOCKED) {
            FilledTonalButton(
              onClick = onOpenInBrowser,
              modifier = Modifier.weight(1f).height(48.dp).testTag("error_browser_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.button_open_browser),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageOptionsBottomSheet(
  uiState: WebAppUiState,
  onDismiss: () -> Unit,
  onShareLink: () -> Unit,
  onOpenInBrowser: () -> Unit,
  onToggleFullscreen: () -> Unit,
  onClearSession: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val previewBanner =
    if (LocalInspectionMode.current) {
      painterResource(R.drawable.img_offline_banner_1798388465808)
    } else {
      null
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .aspectRatio(16f / 7f)
            .clip(MaterialTheme.shapes.medium)
      ) {
        AsyncImage(
          model = R.drawable.img_offline_banner_1798388465808,
          contentDescription = null,
          placeholder = previewBanner,
          error = previewBanner,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                )
              )
        )
        Column(
          modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(14.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.status_https_verified),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
          Text(
            text = uiState.pageTitle.ifBlank { stringResource(R.string.app_name) },
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = uiState.currentUrl,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.82f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Text(
        text = stringResource(R.string.sheet_section_actions),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 4.dp),
      )

      SheetActionRow(
        icon = Icons.Filled.Share,
        title = stringResource(R.string.action_share_link),
        onClick = onShareLink,
        testTag = "sheet_share_button",
      )

      SheetActionRow(
        icon = Icons.AutoMirrored.Outlined.OpenInNew,
        title = stringResource(R.string.action_open_in_browser),
        onClick = onOpenInBrowser,
        testTag = "sheet_open_browser_button",
      )

      SheetActionRow(
        icon =
          if (uiState.isFullscreen) Icons.Filled.CloseFullscreen else Icons.Filled.Fullscreen,
        title =
          stringResource(
            if (uiState.isFullscreen) R.string.action_fullscreen_off else R.string.action_fullscreen_on
          ),
        onClick = onToggleFullscreen,
        testTag = "sheet_fullscreen_button",
      )

      SheetActionRow(
        icon = Icons.Filled.DeleteSweep,
        title = stringResource(R.string.action_clear_session),
        subtitle = stringResource(R.string.action_clear_session_subtitle),
        onClick = onClearSession,
        testTag = "sheet_clear_session_button",
      )
    }
  }
}

@Composable
private fun SheetActionRow(
  icon: ImageVector,
  title: String,
  onClick: () -> Unit,
  testTag: String,
  subtitle: String? = null,
) {
  Surface(
    onClick = onClick,
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    modifier = Modifier.fillMaxWidth().testTag(testTag),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(22.dp),
      )
      Spacer(modifier = Modifier.width(16.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (subtitle != null) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
