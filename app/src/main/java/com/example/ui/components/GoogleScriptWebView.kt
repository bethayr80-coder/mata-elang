package com.example.ui.components

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun GoogleScriptWebView(
  url: String,
  reloadToken: Int,
  modifier: Modifier = Modifier,
  onProgressChanged: (Int) -> Unit,
  onPageFinished: () -> Unit,
  onPageError: (String?) -> Unit,
) {
  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var canGoBack by remember { mutableStateOf(false) }
  var lastLoadedUrl by remember { mutableStateOf("") }
  var lastReloadToken by remember { mutableIntStateOf(reloadToken) }
  var pendingFileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

  val filePickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
      val callback = pendingFileCallback
      pendingFileCallback = null
      if (callback != null) {
        if (uris.isNotEmpty()) {
          callback.onReceiveValue(uris.toTypedArray())
        } else {
          callback.onReceiveValue(null)
        }
      }
    }

  BackHandler(enabled = canGoBack) {
    val wv = webViewRef
    if (wv != null && wv.canGoBack()) {
      wv.goBack()
    }
  }

  AndroidView(
    modifier = modifier,
    factory = { ctx ->
      WebView(ctx).apply {
        layoutParams =
          ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
          )

        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(this, true)

        settings.apply {
          javaScriptEnabled = true
          domStorageEnabled = true
          databaseEnabled = true
          allowFileAccess = true
          allowContentAccess = true
          loadWithOverviewMode = true
          useWideViewPort = true
          setSupportZoom(true)
          builtInZoomControls = true
          displayZoomControls = false
          javaScriptCanOpenWindowsAutomatically = true
          setSupportMultipleWindows(false)
          mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
          cacheMode = WebSettings.LOAD_DEFAULT
        }

        webViewClient =
          object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
              view: WebView?,
              request: WebResourceRequest?,
            ): Boolean {
              val targetUri = request?.url ?: return false
              val scheme = targetUri.scheme?.lowercase().orEmpty()
              if (scheme == "http" || scheme == "https") {
                return false
              }
              return handleExternalUri(ctx, targetUri)
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
              super.onPageStarted(view, url, favicon)
              canGoBack = view?.canGoBack() == true
              onProgressChanged(15)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
              super.onPageFinished(view, url)
              CookieManager.getInstance().flush()
              canGoBack = view?.canGoBack() == true
              onPageFinished()
            }

            override fun doUpdateVisitedHistory(
              view: WebView?,
              url: String?,
              isReload: Boolean,
            ) {
              super.doUpdateVisitedHistory(view, url, isReload)
              canGoBack = view?.canGoBack() == true
            }

            override fun onReceivedError(
              view: WebView?,
              request: WebResourceRequest?,
              error: WebResourceError?,
            ) {
              super.onReceivedError(view, request, error)
              if (request?.isForMainFrame == true) {
                val msg = error?.description?.toString()
                onPageError(msg)
              }
            }
          }

        webChromeClient =
          object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
              super.onProgressChanged(view, newProgress)
              onProgressChanged(newProgress)
            }

            override fun onShowFileChooser(
              webView: WebView?,
              filePathCallback: ValueCallback<Array<Uri>>?,
              fileChooserParams: FileChooserParams?,
            ): Boolean {
              pendingFileCallback?.onReceiveValue(null)
              pendingFileCallback = filePathCallback
              val mimeTypes =
                fileChooserParams?.acceptTypes
                  ?.filter { it.isNotBlank() }
                  ?.toTypedArray()
                  ?.takeIf { it.isNotEmpty() } ?: arrayOf("*/*")
              return try {
                filePickerLauncher.launch(mimeTypes)
                true
              } catch (_: Exception) {
                pendingFileCallback?.onReceiveValue(null)
                pendingFileCallback = null
                false
              }
            }
          }

        setDownloadListener { downloadUrl, userAgent, contentDisposition, mimeType, _ ->
          handleDownload(ctx, downloadUrl, userAgent, contentDisposition, mimeType)
        }

        webViewRef = this
        lastLoadedUrl = url
        lastReloadToken = reloadToken
        loadUrl(url)
      }
    },
    update = { webView ->
      webViewRef = webView
      if (url != lastLoadedUrl) {
        lastLoadedUrl = url
        lastReloadToken = reloadToken
        webView.loadUrl(url)
      } else if (reloadToken != lastReloadToken) {
        lastReloadToken = reloadToken
        webView.reload()
      }
    },
    onRelease = { webView ->
      pendingFileCallback?.onReceiveValue(null)
      pendingFileCallback = null
      webView.stopLoading()
      webView.destroy()
      if (webViewRef === webView) {
        webViewRef = null
      }
    },
  )
}

private fun handleExternalUri(context: Context, uri: Uri): Boolean {
  return try {
    val intent =
      if (uri.scheme.equals("intent", ignoreCase = true)) {
        Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME)
      } else {
        Intent(Intent.ACTION_VIEW, uri)
      }
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
    true
  } catch (_: Exception) {
    true
  }
}

private fun handleDownload(
  context: Context,
  downloadUrl: String,
  userAgent: String,
  contentDisposition: String,
  mimeType: String,
) {
  val uri = Uri.parse(downloadUrl)
  val scheme = uri.scheme?.lowercase()
  if ((scheme == "https" || scheme == "http") && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
    try {
      val fileName = URLUtil.guessFileName(downloadUrl, contentDisposition, mimeType)
      val request =
        DownloadManager.Request(uri).apply {
          setMimeType(mimeType)
          val cookies = CookieManager.getInstance().getCookie(downloadUrl)
          if (!cookies.isNullOrBlank()) {
            addRequestHeader("Cookie", cookies)
          }
          addRequestHeader("User-Agent", userAgent)
          setTitle(fileName)
          setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
          setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
        }
      val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
      dm?.enqueue(request)
      Toast.makeText(context, "Mengunduh $fileName...", Toast.LENGTH_SHORT).show()
      return
    } catch (_: Exception) {
      // Fall back to external browser intent below
    }
  }

  try {
    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
  } catch (_: Exception) {
    Toast.makeText(context, "Tidak dapat mengunduh file ini.", Toast.LENGTH_SHORT).show()
  }
}
