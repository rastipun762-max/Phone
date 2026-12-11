package com.example.simulator.browser

import android.annotation.SuppressLint
import android.content.Context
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun ChromeWebViewHost(
    activeTab: BrowserTab,
    commands: SharedFlow<BrowserCommand>,
    onPageProgress: (String, Int) -> Unit,
    onPageTitle: (String, String) -> Unit,
    onPageStarted: (String, String, Boolean, Boolean) -> Unit,
    onPageFinished: (String, String, String, Boolean, Boolean) -> Unit,
    onPageError: (String, String) -> Unit,
    onExternalNavigationNotice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val webViews = remember { mutableMapOf<String, WebView>() }
    val recoveryAttempts = remember { mutableStateMapOf<String, Int>() }
    var forceSoftwareLayer by remember { mutableStateOf(WebViewRecoveryPolicy.isEmulatorEnvironment()) }
    var recreateTick by remember { mutableIntStateOf(0) }
    val latestTab = androidx.compose.runtime.rememberUpdatedState(activeTab)

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> webViews[latestTab.value.id]?.onResume()
                Lifecycle.Event.ON_PAUSE -> webViews.values.forEach { it.onPause() }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(commands) {
        commands.collect { cmd ->
            when (cmd) {
                is BrowserCommand.LoadUrl -> {
                    val wv = webViews[cmd.tabId]
                    if (wv != null) {
                        wv.loadUrl(cmd.url)
                    } else if (cmd.tabId == latestTab.value.id) {
                        recreateTick++
                    }
                }
                is BrowserCommand.GoBack -> {
                    webViews[cmd.tabId]?.let { if (it.canGoBack()) it.goBack() }
                }
                is BrowserCommand.GoForward -> {
                    webViews[cmd.tabId]?.let { if (it.canGoForward()) it.goForward() }
                }
                is BrowserCommand.Reload -> {
                    val wv = webViews[cmd.tabId]
                    if (wv != null) {
                        wv.reload()
                    } else if (cmd.tabId == latestTab.value.id) {
                        recreateTick++
                    }
                }
                is BrowserCommand.StopLoading -> {
                    webViews[cmd.tabId]?.stopLoading()
                }
                is BrowserCommand.DestroyTabWebView -> {
                    recoveryAttempts.remove(cmd.tabId)
                    webViews.remove(cmd.tabId)?.let { wv ->
                        if (cmd.wasPrivate) {
                            runCatching {
                                wv.clearHistory()
                                wv.clearCache(true)
                                wv.clearFormData()
                                CookieManager.getInstance().flush()
                            }
                        }
                        safelyDestroyWebView(wv)
                    }
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViews.values.forEach { wv ->
                safelyDestroyWebView(wv)
            }
            webViews.clear()
        }
    }

    AndroidView(
        factory = { ctx ->
            FrameLayout(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        update = { container ->
            // Reference recreateTick so Compose triggers update when recreating a crashed tab WebView
            @Suppress("UNUSED_VARIABLE")
            val tick = recreateTick
            val currentWebView = webViews.getOrPut(activeTab.id) {
                createSecureWebView(
                    context = context,
                    tab = activeTab,
                    forceSoftwareLayer = forceSoftwareLayer,
                    onPageProgress = onPageProgress,
                    onPageTitle = onPageTitle,
                    onPageStarted = onPageStarted,
                    onPageFinished = { tabId, resolvedUrl, title, canBack, canForward ->
                        recoveryAttempts[tabId] = 0
                        onPageFinished(tabId, resolvedUrl, title, canBack, canForward)
                    },
                    onPageError = onPageError,
                    onExternalNavigationNotice = onExternalNavigationNotice,
                    onRendererGone = { crashedView, detail ->
                        val crashedTabId = webViews.entries.firstOrNull { it.value === crashedView }?.key
                            ?: activeTab.id
                        if (webViews[crashedTabId] === crashedView) {
                            webViews.remove(crashedTabId)
                        } else {
                            webViews.entries.removeAll { it.value === crashedView }
                        }
                        safelyDestroyWebView(crashedView)

                        val attempts = recoveryAttempts[crashedTabId] ?: 0
                        if (WebViewRecoveryPolicy.shouldAutoRecover(attempts)) {
                            recoveryAttempts[crashedTabId] = attempts + 1
                            forceSoftwareLayer = true
                            recreateTick++
                        } else {
                            onPageError(crashedTabId, renderProcessCrashMessage(detail))
                        }
                    }
                ).apply {
                    loadUrl(activeTab.url)
                }
            }

            webViews.forEach { (tabId, wv) ->
                if (tabId == activeTab.id) {
                    wv.onResume()
                } else {
                    wv.onPause()
                }
            }

            if (container.childCount != 1 || container.getChildAt(0) !== currentWebView) {
                container.removeAllViews()
                (currentWebView.parent as? ViewGroup)?.removeView(currentWebView)
                container.addView(
                    currentWebView,
                    FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                )
            }
        },
        modifier = modifier
    )
}

@SuppressLint("SetJavaScriptEnabled")
private fun createSecureWebView(
    context: Context,
    tab: BrowserTab,
    forceSoftwareLayer: Boolean,
    onPageProgress: (String, Int) -> Unit,
    onPageTitle: (String, String) -> Unit,
    onPageStarted: (String, String, Boolean, Boolean) -> Unit,
    onPageFinished: (String, String, String, Boolean, Boolean) -> Unit,
    onPageError: (String, String) -> Unit,
    onExternalNavigationNotice: (String) -> Unit,
    onRendererGone: (WebView?, RenderProcessGoneDetail?) -> Unit
): WebView {
    return WebView(context).apply {
        configureSafeRendererPriority(
            waivedWhenNotVisible = false,
            forceSoftwareLayer = forceSoftwareLayer
        )
        settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = !tab.isPrivate
            databaseEnabled = !tab.isPrivate
            loadsImagesAutomatically = true
            builtInZoomControls = true
            displayZoomControls = false
            useWideViewPort = true
            loadWithOverviewMode = true
            // Security hardening
            allowFileAccess = false
            allowContentAccess = false
            setGeolocationEnabled(false)
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            cacheMode = if (tab.isPrivate) WebSettings.LOAD_NO_CACHE else WebSettings.LOAD_DEFAULT
        }

        CookieManager.getInstance().setAcceptCookie(!tab.isPrivate)
        CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)

        webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                onPageProgress(tab.id, newProgress)
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                if (!title.isNullOrBlank()) {
                    onPageTitle(tab.id, title)
                }
            }
        }

        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val uri = request?.url ?: return false
                val urlStr = uri.toString()
                val scheme = uri.scheme?.lowercase().orEmpty()

                if (scheme != "http" && scheme != "https") {
                    if (BrowserUrlHelper.isSafeExternalScheme(urlStr)) {
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }
                        onExternalNavigationNotice("Opened external link in system handler")
                    } else {
                        onPageError(tab.id, "Blocked unsupported URL scheme: $scheme")
                    }
                    return true
                }

                if (BrowserUrlHelper.requiresExternalAuthBrowser(urlStr)) {
                    runCatching {
                        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    }
                    onExternalNavigationNotice("Opened Google sign-in in system external browser for security.")
                    return true
                }

                return false
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                val resolvedUrl = url ?: return
                onPageStarted(
                    tab.id,
                    resolvedUrl,
                    view?.canGoBack() == true,
                    view?.canGoForward() == true
                )
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                val resolvedUrl = url ?: return
                onPageFinished(
                    tab.id,
                    resolvedUrl,
                    view?.title.orEmpty(),
                    view?.canGoBack() == true,
                    view?.canGoForward() == true
                )
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    val reason = error?.description?.toString() ?: "Unable to reach website"
                    onPageError(tab.id, reason)
                }
            }

            override fun onReceivedSslError(
                view: WebView?,
                handler: SslErrorHandler?,
                error: SslError?
            ) {
                handler?.cancel()
                onPageError(
                    tab.id,
                    "SSL certificate verification failed (${error?.primaryError ?: "TLS error"}). Connection blocked."
                )
            }

            override fun onRenderProcessGone(
                view: WebView?,
                detail: RenderProcessGoneDetail?
            ): Boolean {
                onRendererGone(view, detail)
                return true
            }
        }
    }
}
