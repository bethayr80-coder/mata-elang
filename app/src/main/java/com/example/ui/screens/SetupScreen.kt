package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ScriptShortcut
import com.example.ui.ScriptUiState
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealPrimaryDark

@Composable
fun SetupScreen(
  state: ScriptUiState.Setup,
  onUrlChanged: (String) -> Unit,
  onTitleChanged: (String) -> Unit,
  onFullscreenToggled: (Boolean) -> Unit,
  onSaveAndLaunch: () -> Unit,
  onSelectShortcut: (ScriptShortcut) -> Unit,
  onDeleteShortcut: (ScriptShortcut) -> Unit,
  onCancel: () -> Unit,
) {
  BackHandler(enabled = state.canCancel) { onCancel() }

  val clipboardManager = LocalClipboardManager.current
  val focusManager = LocalFocusManager.current
  val scrollState = rememberScrollState()

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .verticalScroll(scrollState)
        .imePadding()
        .navigationBarsPadding(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Hero Header with subtle geometric canvas motif
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            brush =
              Brush.linearGradient(
                colors = listOf(TealPrimaryDark, TealPrimary, Color(0xFF12687B))
              )
          )
          .drawBehind {
            drawCircle(
              color = Color.White.copy(alpha = 0.06f),
              radius = size.width * 0.38f,
              center = Offset(size.width * 0.92f, size.height * 0.15f),
            )
            drawCircle(
              color = EmeraldAccent.copy(alpha = 0.12f),
              radius = size.width * 0.22f,
              center = Offset(size.width * 0.12f, size.height * 0.85f),
            )
          }
          .windowInsetsPadding(WindowInsets.statusBars)
          .padding(horizontal = 24.dp)
          .padding(top = 24.dp, bottom = 48.dp)
    ) {
      Column(modifier = Modifier.widthIn(max = 600.dp).align(Alignment.Center)) {
        Surface(
          color = Color.White.copy(alpha = 0.14f),
          shape = RoundedCornerShape(50),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Code,
              contentDescription = null,
              tint = EmeraldAccent,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.setup_badge),
              style = MaterialTheme.typography.labelMedium,
              color = Color.White,
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = stringResource(R.string.setup_title),
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = stringResource(R.string.setup_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = 0.85f),
        )
      }
    }

    // Main Form Card overlapping the hero header
    Column(
      modifier =
        Modifier.widthIn(max = 600.dp)
          .fillMaxWidth()
          .offset(y = (-24).dp)
          .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Card(
        shape = MaterialTheme.shapes.large,
        colors =
          CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          OutlinedTextField(
            value = state.urlInput,
            onValueChange = onUrlChanged,
            modifier = Modifier.fillMaxWidth().testTag("script_url_input"),
            label = { Text(stringResource(R.string.label_script_url)) },
            placeholder = {
              Text(
                text = stringResource(R.string.hint_script_url),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
            leadingIcon = { Icon(imageVector = Icons.Outlined.Link, contentDescription = null) },
            trailingIcon = {
              if (state.urlInput.isNotEmpty()) {
                IconButton(
                  onClick = { onUrlChanged("") },
                  modifier = Modifier.testTag("clear_url_button"),
                ) {
                  Icon(imageVector = Icons.Outlined.Clear, contentDescription = "Hapus link")
                }
              } else {
                IconButton(
                  onClick = {
                    val clipText = clipboardManager.getText()?.text?.trim().orEmpty()
                    if (clipText.isNotEmpty()) {
                      onUrlChanged(clipText)
                    }
                  },
                  modifier = Modifier.testTag("paste_url_button"),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.ContentPaste,
                    contentDescription = "Tempel link",
                  )
                }
              }
            },
            isError = state.urlError != null,
            supportingText =
              state.urlError?.let { errorMsg ->
                { Text(text = errorMsg, color = MaterialTheme.colorScheme.error) }
              },
            singleLine = true,
            keyboardOptions =
              KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
          )

          OutlinedTextField(
            value = state.titleInput,
            onValueChange = onTitleChanged,
            modifier = Modifier.fillMaxWidth().testTag("script_title_input"),
            label = { Text(stringResource(R.string.label_app_title)) },
            placeholder = { Text(stringResource(R.string.hint_app_title)) },
            leadingIcon = { Icon(imageVector = Icons.Outlined.Title, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions =
              KeyboardActions(
                onDone = {
                  focusManager.clearFocus()
                  onSaveAndLaunch()
                }
              ),
          )

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(MaterialTheme.shapes.small)
                .clickable { onFullscreenToggled(!state.isFullscreen) }
                .padding(vertical = 8.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Outlined.Fullscreen,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.label_fullscreen),
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text = stringResource(R.string.desc_fullscreen),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
              checked = state.isFullscreen,
              onCheckedChange = onFullscreenToggled,
              modifier = Modifier.testTag("fullscreen_switch"),
            )
          }

          Button(
            onClick = {
              focusManager.clearFocus()
              onSaveAndLaunch()
            },
            modifier =
              Modifier.fillMaxWidth().height(52.dp).testTag("save_and_open_button"),
            shape = MaterialTheme.shapes.medium,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
          ) {
            Text(
              text = stringResource(R.string.btn_save_and_open),
              style = MaterialTheme.typography.labelLarge,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          }

          if (state.canCancel) {
            OutlinedButton(
              onClick = onCancel,
              modifier =
                Modifier.fillMaxWidth().height(48.dp).testTag("cancel_setup_button"),
              shape = MaterialTheme.shapes.medium,
            ) {
              Text(stringResource(R.string.btn_cancel))
            }
          }
        }
      }

      // Tip Card explaining /exec URL
      Card(
        shape = MaterialTheme.shapes.medium,
        colors =
          CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
          ),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 2.dp),
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = stringResource(R.string.tip_url_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = stringResource(R.string.tip_url_body),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Saved Shortcuts Section (if user has previously launched links)
      if (state.shortcuts.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = stringResource(R.string.saved_links_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 4.dp),
          )

          state.shortcuts.forEachIndexed { index, shortcut ->
            ShortcutCard(
              shortcut = shortcut,
              index = index,
              onClick = { onSelectShortcut(shortcut) },
              onDelete = { onDeleteShortcut(shortcut) },
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun ShortcutCard(
  shortcut: ScriptShortcut,
  index: Int,
  onClick: () -> Unit,
  onDelete: () -> Unit,
) {
  Card(
    modifier =
      Modifier.fillMaxWidth()
        .testTag("shortcut_card_$index")
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onClick),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.PlayArrow,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSecondaryContainer,
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = shortcut.title,
          style = MaterialTheme.typography.titleMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = shortcut.url,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      FilledTonalButton(
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 4.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp),
      ) {
        Text("Buka", style = MaterialTheme.typography.labelLarge)
      }
      IconButton(
        onClick = onDelete,
        modifier = Modifier.testTag("delete_shortcut_$index"),
      ) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = "Hapus pintasan",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
