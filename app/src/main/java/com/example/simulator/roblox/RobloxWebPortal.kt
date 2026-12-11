package com.example.simulator.roblox

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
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
import com.example.simulator.browser.configureSafeRendererPriority
import com.example.simulator.browser.renderProcessCrashMessage
import com.example.simulator.browser.safelyDestroyWebView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.simulator.browser.WebViewRecoveryPolicy
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusOnlineGreen
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun RobloxWebPortal(
    state: RobloxUiState,
    commands: SharedFlow<RobloxWebCommand>,
    onSearchInputChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onNavigateUrl: (String, String?) -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReload: () -> Unit,
    onToggleBookmark: () -> Unit,
    onWebProgress: (Int) -> Unit,
    onWebPageStarted: (String, Boolean, Boolean) -> Unit,
    onWebPageFinished: (String, String, Boolean, Boolean) -> Unit,
    onWebError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    Column(modifier = modifier.fillMaxSize()) {
        // Search & Navigation Controls
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = state.portalSearchInput,
                        onValueChange = onSearchInputChange,
                        placeholder = {
                            Text(
                                text = "Search Roblox.com games...",
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                focusManager.clearFocus()
                                onSubmitSearch()
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("roblox_portal_search_input")
                    )

                    IconButton(
                        onClick = {
                            focusManager.clearFocus()
                            onSubmitSearch()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("roblox_portal_search_go")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search Roblox.com"
                        )
                    }
                }

                // Quick Official Roblox Links
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(OfficialRobloxShortcuts.items, key = { it.id }) { shortcut ->
                        val selected = state.portalUrl.startsWith(shortcut.url, ignoreCase = true)
                        FilterChip(
                            selected = selected,
                            onClick = { onNavigateUrl(shortcut.url, shortcut.title) },
                            label = { Text(shortcut.title, fontSize = 12.sp) },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .testTag("roblox_shortcut_${shortcut.id}")
                        )
                    }
                }

                // Browser Navigation Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            enabled = state.portalCanGoBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("roblox_web_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back in Roblox.com"
                            )
                        }
                        IconButton(
                            onClick = onForward,
                            enabled = state.portalCanGoForward,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("roblox_web_forward")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Forward in Roblox.com"
                            )
                        }
                        IconButton(
                            onClick = onReload,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("roblox_web_reload")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Reload Roblox.com"
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "HTTPS Active",
                            tint = StatusOnlineGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = RobloxUrlHelper.extractHost(state.portalUrl),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("roblox_web_bookmark")
                        ) {
                            Icon(
                                imageVector = if (state.isCurrentPortalBookmarked) {
                                    Icons.Rounded.Bookmark
                                } else {
                                    Icons.Rounded.BookmarkBorder
                                },
                                contentDescription = "Bookmark Roblox page",
                                tint = if (state.isCurrentPortalBookmarked) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }

                        IconButton(
                            onClick = { openUrlExternally(context, state.portalUrl) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("roblox_web_open_external")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Open in External Browser / Roblox App"
                            )
                        }
                    }
                }

                if (state.portalLoading) {
                    LinearProgressIndicator(
                        progress = { (state.portalProgress / 100f).coerceIn(0.05f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(CircleShape)
                    )
                }
            }
        }

        // Embedded Hardened Roblox.com WebView + Error Card Overlay
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("roblox_webview_container")
        ) {
            RobloxHardenedWebView(
                initialUrl = state.portalUrl,
                commands = commands,
                onProgress = onWebProgress,
                onPageStarted = onWebPageStarted,
                onPageFinished = onWebPageFinished,
                onPageError = onWebError,
                modifier = Modifier.fillMaxSize()
            )

            if (state.portalError != null) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Could not load Roblox.com",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = state.portalError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = onReload,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("Retry")
                            }
                            Button(
                                onClick = { openUrlExternally(context, state.portalUrl) },
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("Open External")
                            }
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun RobloxHardenedWebView(
    initialUrl: String,
    commands: SharedFlow<RobloxWebCommand>,
    onProgress: (Int) -> Unit,
    onPageStarted: (String, Boolean, Boolean) -> Unit,
    onPageFinished: (String, String, Boolean, Boolean) -> Unit,
    onPageError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val latestUrl = androidx.compose.runtime.rememberUpdatedState(initialUrl)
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

    fun createAndAttachWebView(
        container: FrameLayout,
        urlToLoad: String,
        useSoftware: Boolean = forceSoftwareLayer
    ): WebView {
        val ctx = container.context
        val wv = WebView(ctx).apply {
            configureSafeRendererPriority(
                waivedWhenNotVisible = false,
                forceSoftwareLayer = useSoftware
            )
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                loadsImagesAutomatically = true
                builtInZoomControls = true
                displayZoomControls = false
                useWideViewPort = true
                loadWithOverviewMode = true
                allowFileAccess = false
                allowContentAccess = false
                setGeolocationEnabled(false)
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            }
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)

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
                    if (scheme == "http" || scheme == "https") {
                        return false
                    }
                    if (scheme == "roblox" || scheme == "intent") {
                        openUrlExternally(ctx, uri.toString())
                    } else {
                        onPageError("Blocked unsafe link scheme: $scheme")
                    }
                    return true
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    val currentUrl = url ?: return
                    onPageStarted(
                        currentUrl,
                        view?.canGoBack() == true,
                        view?.canGoForward() == true
                    )
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    val currentUrl = url ?: return
                    recoveryAttempts = 0
                    onPageFinished(
                        currentUrl,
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
                        onPageError(error?.description?.toString() ?: "Network unavailable")
                    }
                }

                override fun onReceivedSslError(
                    view: WebView?,
                    handler: SslErrorHandler?,
                    error: SslError?
                ) {
                    handler?.cancel()
                    onPageError("Blocked insecure TLS connection (${error?.primaryError ?: "SSL error"}).")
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
                        onPageError(renderProcessCrashMessage(detail))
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
                is RobloxWebCommand.LoadUrl -> {
                    val current = webViewRef
                    val container = containerRef
                    if (current != null) {
                        current.loadUrl(cmd.url)
                    } else if (container != null) {
                        createAndAttachWebView(container, cmd.url)
                    }
                }
                is RobloxWebCommand.GoBack -> webViewRef?.let { if (it.canGoBack()) it.goBack() }
                is RobloxWebCommand.GoForward -> webViewRef?.let { if (it.canGoForward()) it.goForward() }
                is RobloxWebCommand.Reload -> {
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

fun openUrlExternally(context: Context, rawUrl: String) {
    val parsed = runCatching { android.net.Uri.parse(rawUrl) }.getOrNull() ?: return
    val scheme = parsed.scheme?.lowercase().orEmpty()
    if (scheme != "http" && scheme != "https" && scheme != "roblox") return
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, parsed).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
