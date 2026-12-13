package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.ScriptUiState
import com.example.ui.components.GoogleScriptWebView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebAppScreen(
  state: ScriptUiState.WebApp,
  onProgressChanged: (Int) -> Unit,
  onPageFinished: () -> Unit,
  onPageError: (String?) -> Unit,
  onRefresh: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  val context = LocalContext.current

  val openInExternalBrowser = {
    try {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(state.url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
    } catch (_: Exception) {
      Toast.makeText(context, "Tidak ada browser yang tersedia.", Toast.LENGTH_SHORT).show()
    }
  }

  if (state.isFullscreen) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
      GoogleScriptWebView(
        url = state.url,
        reloadToken = state.reloadToken,
        modifier = Modifier.fillMaxSize().testTag("google_script_webview"),
        onProgressChanged = onProgressChanged,
        onPageFinished = onPageFinished,
        onPageError = onPageError,
      )

      AnimatedVisibility(
        visible = state.isPageLoading,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier.align(Alignment.TopCenter),
      ) {
        LinearProgressIndicator(
          progress = { (state.loadProgress.coerceIn(5, 100)) / 100f },
          modifier = Modifier.fillMaxWidth().height(3.dp),
        )
      }

      // Discreet floating pill for quick refresh or changing the URL
      Surface(
        modifier =
          Modifier.align(Alignment.BottomEnd)
            .padding(end = 14.dp, bottom = 14.dp)
            .navigationBarsPadding(),
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
        shadowElevation = 4.dp,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onRefresh,
            modifier = Modifier.testTag("fullscreen_refresh_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Refresh,
              contentDescription = stringResource(R.string.action_refresh),
            )
          }
          IconButton(
            onClick = onOpenSettings,
            modifier = Modifier.testTag("fullscreen_settings_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Settings,
              contentDescription = stringResource(R.string.action_settings),
            )
          }
        }
      }

      if (state.errorMessage != null) {
        ErrorOverlay(
          errorDetail = state.errorMessage,
          onRetry = onRefresh,
          onChangeLink = onOpenSettings,
        )
      }
    }
  } else {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      contentWindowInsets = WindowInsets.safeDrawing,
      topBar = {
        Column {
          TopAppBar(
            title = {
              Column {
                Text(
                  text = state.title,
                  style = MaterialTheme.typography.titleMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = Uri.parse(state.url).host ?: state.url,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            },
            colors =
              TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
              ),
            actions = {
              IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("toolbar_refresh_button"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Refresh,
                  contentDescription = stringResource(R.string.action_refresh),
                )
              }
              IconButton(
                onClick = openInExternalBrowser,
                modifier = Modifier.testTag("toolbar_external_browser_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                  contentDescription = stringResource(R.string.action_open_external),
                )
              }
              IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("toolbar_settings_button"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Settings,
                  contentDescription = stringResource(R.string.action_settings),
                )
              }
            },
          )
          AnimatedVisibility(visible = state.isPageLoading) {
            LinearProgressIndicator(
              progress = { (state.loadProgress.coerceIn(5, 100)) / 100f },
              modifier = Modifier.fillMaxWidth().height(3.dp),
            )
          }
        }
      },
    ) { innerPadding ->
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        GoogleScriptWebView(
          url = state.url,
          reloadToken = state.reloadToken,
          modifier = Modifier.fillMaxSize().testTag("google_script_webview"),
          onProgressChanged = onProgressChanged,
          onPageFinished = onPageFinished,
          onPageError = onPageError,
        )

        if (state.errorMessage != null) {
          ErrorOverlay(
            errorDetail = state.errorMessage,
            onRetry = onRefresh,
            onChangeLink = onOpenSettings,
          )
        }
      }
    }
  }
}

@Composable
private fun ErrorOverlay(
  errorDetail: String,
  onRetry: () -> Unit,
  onChangeLink: () -> Unit,
) {
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
        .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Card(
      modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.CloudOff,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
          modifier = Modifier.size(48.dp),
        )
        Text(
          text = stringResource(R.string.error_load_title),
          style = MaterialTheme.typography.titleLarge,
          textAlign = TextAlign.Center,
        )
        Text(
          text = stringResource(R.string.error_load_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        Text(
          text = errorDetail,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.error,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedButton(
            onClick = onChangeLink,
            modifier = Modifier.weight(1f).height(48.dp).testTag("error_change_link_button"),
          ) {
            Text(stringResource(R.string.btn_change_link))
          }
          Button(
            onClick = onRetry,
            modifier = Modifier.weight(1f).height(48.dp).testTag("error_retry_button"),
          ) {
            Text(stringResource(R.string.btn_retry))
          }
        }
      }
    }
  }
}
