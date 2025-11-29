package com.yourcompany.webviewapp

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.google.accompanist.web.AccompanistWebChromeClient
import com.google.accompanist.web.AccompanistWebViewClient
import com.google.accompanist.web.WebView
import com.google.accompanist.web.rememberWebViewState
import com.yourcompany.webviewapp.ui.theme.WebViewAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WebViewAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WebViewScreen()
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebViewScreen() {
    val context = LocalContext.current
    val websiteUrl = context.getString(R.string.website_url)
    val allowExternalLinks = context.resources.getBoolean(R.bool.allow_external_links)
    val enableDownloads = context.resources.getBoolean(R.bool.enable_downloads)

    val state = rememberWebViewState(url = websiteUrl)

    // Store WebView reference
    var webViewInstance: WebView? = null

    val webViewClient = remember {
        object : AccompanistWebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val url = request?.url.toString()
                val host = Uri.parse(websiteUrl).host

                // If external links are not allowed, only load URLs from the same domain
                return if (!allowExternalLinks && !url.contains(host ?: "")) {
                    true // Block external links
                } else {
                    super.shouldOverrideUrlLoading(view, request)
                }
            }
        }
    }

    val webChromeClient = remember {
        AccompanistWebChromeClient()
    }

    // Handle back button press
    BackHandler(enabled = webViewInstance?.canGoBack() == true) {
        webViewInstance?.goBack()
    }

    WebView(
        state = state,
        modifier = Modifier.fillMaxSize(),
        onCreated = { webView ->
            webViewInstance = webView

            webView.settings.apply {
                // JavaScript settings
                javaScriptEnabled = true
                javaScriptCanOpenWindowsAutomatically = true

                // Storage settings
                domStorageEnabled = true
                databaseEnabled = true

                // Display settings
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false
                loadWithOverviewMode = true
                useWideViewPort = true

                // Enable responsive design for all screen sizes
                @Suppress("DEPRECATION")
                layoutAlgorithm = android.webkit.WebSettings.LayoutAlgorithm.NORMAL

                // SECURITY: Mixed content - only allow if your website needs it
                // For production, consider MIXED_CONTENT_NEVER_ALLOW if your site is fully HTTPS
                mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

                // Cache settings for better performance
                cacheMode = android.webkit.WebSettings.LOAD_DEFAULT

                // Media settings
                mediaPlaybackRequiresUserGesture = false

                // SECURITY: Disable file access from file URLs (XSS protection)
                allowFileAccess = false
                allowFileAccessFromFileURLs = false
                allowUniversalAccessFromFileURLs = false

                // SECURITY: Disable content URL access (prevents data leaks)
                allowContentAccess = false

                // User agent - make it appear as a modern browser
                userAgentString = userAgentString?.replace("; wv", "")

                // SECURITY: Enable safe browsing
                safeBrowsingEnabled = true
            }

            // Enable cookies for WordPress login sessions
            CookieManager.getInstance().apply {
                setAcceptCookie(true)
                setAcceptThirdPartyCookies(webView, true)
            }

            // Handle file downloads
            if (enableDownloads) {
                webView.setDownloadListener { url, userAgent, contentDisposition, mimetype, _ ->
                    try {
                        val request = DownloadManager.Request(Uri.parse(url))
                        request.setMimeType(mimetype)
                        request.addRequestHeader("User-Agent", userAgent)
                        request.setDescription("Downloading file...")
                        request.setTitle(URLUtil.guessFileName(url, contentDisposition, mimetype))
                        request.allowScanningByMediaScanner()
                        request.setNotificationVisibility(
                            DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                        )
                        request.setDestinationInExternalPublicDir(
                            Environment.DIRECTORY_DOWNLOADS,
                            URLUtil.guessFileName(url, contentDisposition, mimetype)
                        )

                        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                        dm.enqueue(request)
                        Toast.makeText(context, "Downloading File...", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(context, "Download Failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        },
        client = webViewClient,
        chromeClient = webChromeClient
    )
}
