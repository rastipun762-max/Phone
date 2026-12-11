package com.example.simulator.youtube

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.simulator.browser.BrowserUrlHelper
import com.example.simulator.browser.WebViewRecoveryPolicy
import com.example.simulator.browser.configureSafeRendererPriority
import com.example.simulator.browser.renderProcessCrashMessage
import com.example.simulator.browser.safelyDestroyWebView
import kotlinx.coroutines.flow.SharedFlow

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeEmbedPlayerView(
    videoId: String,
    useMobileWatchFallback: Boolean,
    onPlayerError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val targetUrl = if (useMobileWatchFallback) {
        YouTubeFormatter.buildWatchUrl(videoId)
    } else {
        YouTubeFormatter.buildEmbedUrl(videoId)
    }

    key(videoId, useMobileWatchFallback) {
        val lifecycleOwner = LocalLifecycleOwner.current
        var containerRef by remember { mutableStateOf<FrameLayout?>(null) }
        var webViewRef by remember { mutableStateOf<WebView?>(null) }
        var recoveryAttempts by remember { mutableIntStateOf(0) }
        var forceSoftwareLayer by remember { mutableStateOf(WebViewRecoveryPolicy.isEmulatorEnvironment()) }

        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> webViewRef?.onResume()
                    Lifecycle.Event.ON_PAUSE -> webViewRef?.onPause()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        fun createAndAttachEmbed(
            container: FrameLayout,
            useSoftware: Boolean = forceSoftwareLayer
        ): WebView {
            val webView = WebView(container.context).apply {
                configureSafeRendererPriority(
                    waivedWhenNotVisible = false,
                    forceSoftwareLayer = useSoftware
                )
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    loadsImagesAutomatically = true
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    allowFileAccess = false
                    allowContentAccess = false
                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                }
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val uri = request?.url ?: return false
                        val scheme = uri.scheme?.lowercase().orEmpty()
                        if (scheme != "http" && scheme != "https") return true
                        val urlStr = uri.toString()
                        if (BrowserUrlHelper.requiresExternalAuthBrowser(urlStr)) {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, uri).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                )
                            }
                            return true
                        }
                        return false
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        recoveryAttempts = 0
                    }

                    override fun onReceivedError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        error: WebResourceError?
                    ) {
                        if (request?.isForMainFrame == true) {
                            onPlayerError(error?.description?.toString() ?: "Playback unavailable")
                        }
                    }

                    override fun onReceivedSslError(
                        view: WebView?,
                        handler: SslErrorHandler?,
                        error: SslError?
                    ) {
                        handler?.cancel()
                        onPlayerError("SSL verification failed for playback stream.")
                    }

                    override fun onRenderProcessGone(
                        view: WebView?,
                        detail: RenderProcessGoneDetail?
                    ): Boolean {
                        if (webViewRef === view) {
                            webViewRef = null
                        }
                        safelyDestroyWebView(view)
                        val containerView = containerRef
                        if (containerView != null && WebViewRecoveryPolicy.shouldAutoRecover(recoveryAttempts)) {
                            recoveryAttempts += 1
                            forceSoftwareLayer = true
                            createAndAttachEmbed(containerView, useSoftware = true)
                        } else {
                            onPlayerError(renderProcessCrashMessage(detail))
                        }
                        return true
                    }
                }
            }
            container.removeAllViews()
            container.addView(
                webView,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
            webViewRef = webView
            webView.loadUrl(targetUrl, mapOf("Referer" to "https://proedu.app"))
            return webView
        }

        DisposableEffect(targetUrl) {
            onDispose {
                safelyDestroyWebView(webViewRef)
                webViewRef = null
                containerRef = null
            }
        }

        AndroidView(
            factory = { ctx ->
                FrameLayout(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    containerRef = this
                    createAndAttachEmbed(this)
                }
            },
            modifier = modifier
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeMobileWebView(
    initialUrl: String,
    commands: SharedFlow<YouTubeWebCommand>,
    onProgress: (Int) -> Unit,
    onPageUpdated: (String, String, Boolean) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestUrl = rememberUpdatedState(initialUrl)
    var containerRef by remember { mutableStateOf<FrameLayout?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var recoveryAttempts by remember { mutableIntStateOf(0) }
    var forceSoftwareLayer by remember { mutableStateOf(WebViewRecoveryPolicy.isEmulatorEnvironment()) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> webViewRef?.onResume()
                Lifecycle.Event.ON_PAUSE -> webViewRef?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    fun createAndAttachWebView(
        container: FrameLayout,
        urlToLoad: String,
        useSoftware: Boolean = forceSoftwareLayer
    ): WebView {
        val wv = WebView(container.context).apply {
            configureSafeRendererPriority(
                waivedWhenNotVisible = false,
                forceSoftwareLayer = useSoftware
            )
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                mediaPlaybackRequiresUserGesture = false
                loadsImagesAutomatically = true
                useWideViewPort = true
                loadWithOverviewMode = true
                allowFileAccess = false
                allowContentAccess = false
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            }
            CookieManager.getInstance().setAcceptCookie(true)
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    onProgress(newProgress)
                }
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val uri = request?.url ?: return false
                    val scheme = uri.scheme?.lowercase().orEmpty()
                    if (scheme != "http" && scheme != "https") {
                        if (BrowserUrlHelper.isSafeExternalScheme(uri.toString())) {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, uri).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                )
                            }
                        }
                        return true
                    }
                    if (BrowserUrlHelper.requiresExternalAuthBrowser(uri.toString())) {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, uri).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                            )
                        }
                        return true
                    }
                    return false
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    val resolved = url ?: return
                    onPageUpdated(resolved, view?.title.orEmpty(), view?.canGoBack() == true)
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    val resolved = url ?: return
                    recoveryAttempts = 0
                    onPageUpdated(resolved, view?.title.orEmpty(), view?.canGoBack() == true)
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        onError(error?.description?.toString() ?: "Unable to load YouTube")
                    }
                }

                override fun onReceivedSslError(
                    view: WebView?,
                    handler: SslErrorHandler?,
                    error: SslError?
                ) {
                    handler?.cancel()
                    onError("SSL verification failed.")
                }

                override fun onRenderProcessGone(
                    view: WebView?,
                    detail: RenderProcessGoneDetail?
                ): Boolean {
                    val resumeUrl = view?.url?.takeIf { it.startsWith("http") } ?: latestUrl.value
                    if (webViewRef === view) {
                        webViewRef = null
                    }
                    safelyDestroyWebView(view)
                    val containerView = containerRef
                    if (containerView != null && WebViewRecoveryPolicy.shouldAutoRecover(recoveryAttempts)) {
                        recoveryAttempts += 1
                        forceSoftwareLayer = true
                        createAndAttachWebView(containerView, resumeUrl, useSoftware = true)
                    } else {
                        onError(renderProcessCrashMessage(detail))
                    }
                    return true
                }
            }
        }
        container.removeAllViews()
        container.addView(
            wv,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        webViewRef = wv
        wv.loadUrl(urlToLoad)
        return wv
    }

    LaunchedEffect(commands) {
        commands.collect { cmd ->
            when (cmd) {
                is YouTubeWebCommand.LoadUrl -> {
                    val current = webViewRef
                    val container = containerRef
                    if (current != null) {
                        current.loadUrl(cmd.url)
                    } else if (container != null) {
                        createAndAttachWebView(container, cmd.url)
                    }
                }
                YouTubeWebCommand.GoBack -> webViewRef?.let { if (it.canGoBack()) it.goBack() }
                YouTubeWebCommand.Reload -> {
                    val current = webViewRef
                    val container = containerRef
                    if (current != null) {
                        current.reload()
                    } else if (container != null) {
                        createAndAttachWebView(container, latestUrl.value)
                    }
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            safelyDestroyWebView(webViewRef)
            webViewRef = null
            containerRef = null
        }
    }

    AndroidView(
        factory = { ctx ->
            FrameLayout(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                containerRef = this
                createAndAttachWebView(this, latestUrl.value)
            }
        },
        modifier = modifier
    )
}
