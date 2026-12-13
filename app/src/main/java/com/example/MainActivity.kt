package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ScriptPreferencesRepository
import com.example.ui.ScriptAppViewModel
import com.example.ui.ScriptUiState
import com.example.ui.screens.SetupScreen
import com.example.ui.screens.WebAppScreen
import com.example.ui.theme.ScriptAppTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val repository = ScriptPreferencesRepository(applicationContext)

    setContent {
      ScriptAppTheme {
        val viewModel: ScriptAppViewModel =
          viewModel(factory = ScriptAppViewModel.factory(repository))
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        val emptyUrlError = stringResource(R.string.error_empty_url)
        val invalidUrlError = stringResource(R.string.error_invalid_url)

        when (val state = uiState) {
          ScriptUiState.Loading -> {
            Box(
              modifier =
                Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
              contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator()
            }
          }

          is ScriptUiState.Setup -> {
            SetupScreen(
              state = state,
              onUrlChanged = viewModel::onUrlChanged,
              onTitleChanged = viewModel::onTitleChanged,
              onFullscreenToggled = viewModel::onFullscreenToggled,
              onSaveAndLaunch = { viewModel.saveAndLaunch(emptyUrlError, invalidUrlError) },
              onSelectShortcut = viewModel::openShortcut,
              onDeleteShortcut = viewModel::deleteShortcut,
              onCancel = viewModel::cancelSetup,
            )
          }

          is ScriptUiState.WebApp -> {
            WebAppScreen(
              state = state,
              onProgressChanged = viewModel::updateLoadProgress,
              onPageFinished = viewModel::onPageFinished,
              onPageError = viewModel::onPageError,
              onRefresh = viewModel::refreshWebApp,
              onOpenSettings = viewModel::openSetupFromWebApp,
            )
          }
        }
      }
    }
  }
}
