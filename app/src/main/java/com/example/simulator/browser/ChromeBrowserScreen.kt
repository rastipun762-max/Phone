package com.example.simulator.browser

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusOfflineRed
import com.example.ui.theme.StatusOnlineGreen
import com.example.ui.theme.StatusWarningAmber

@Composable
fun ChromeBrowserScreen(
    viewModel: BrowserViewModel,
    onExitToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activeTab = state.activeTab
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    var menuExpanded by remember { mutableStateOf(false) }

    val isBookmarked = state.bookmarks.any { it.url.equals(activeTab.url, ignoreCase = true) }

    fun openExternal(url: String) {
        if (BrowserUrlHelper.isSafeExternalScheme(url)) {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("chrome_browser_screen")
    ) {
        // Chrome Top Address Bar & Controls
        Surface(
            color = if (activeTab.isPrivate) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Address Bar Pill
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(
                            1.dp,
                            if (activeTab.isPrivate) StatusWarningAmber.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(
                                onClick = { viewModel.setPanel(BrowserPanel.SECURITY_INFO) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("chrome_security_icon")
                            ) {
                                Icon(
                                    imageVector = when {
                                        activeTab.isPrivate -> Icons.Rounded.Shield
                                        activeTab.isSecureHttps -> Icons.Rounded.Lock
                                        else -> Icons.Rounded.WarningAmber
                                    },
                                    contentDescription = "Site security info",
                                    tint = when {
                                        activeTab.isPrivate -> StatusWarningAmber
                                        activeTab.isSecureHttps -> StatusOnlineGreen
                                        else -> StatusWarningAmber
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            BasicTextField(
                                value = state.addressInput,
                                onValueChange = viewModel::updateAddressInput,
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Uri,
                                    imeAction = ImeAction.Go
                                ),
                                keyboardActions = KeyboardActions(
                                    onGo = {
                                        focusManager.clearFocus()
                                        viewModel.submitAddress()
                                    }
                                ),
                                decorationBox = { innerTextField ->
                                    Box(contentAlignment = Alignment.CenterStart) {
                                        if (state.addressInput.isEmpty()) {
                                            Text(
                                                text = "Search or enter URL",
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 12.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        innerTextField()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 8.dp)
                                    .testTag("chrome_address_bar")
                            )

                            IconButton(
                                onClick = viewModel::toggleBookmarkCurrentPage,
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("chrome_bookmark_button")
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = if (isBookmarked) "Remove Bookmark" else "Bookmark Page",
                                    tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Tab Switcher Counter Badge
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                val nextPanel = if (state.activePanel == BrowserPanel.TABS) BrowserPanel.WEBVIEW else BrowserPanel.TABS
                                viewModel.setPanel(nextPanel)
                            }
                            .testTag("chrome_tabs_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.8.dp, MaterialTheme.colorScheme.onSurface),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.size(22.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = state.tabs.size.toString(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // Overflow Menu
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("chrome_menu_button")
                        ) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = "Browser Menu")
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("New Tab") },
                                onClick = {
                                    menuExpanded = false
                                    viewModel.openNewTab(isPrivate = false)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("New Private Tab") },
                                leadingIcon = { Icon(Icons.Rounded.PrivacyTip, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    viewModel.openNewTab(isPrivate = true)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Bookmarks") },
                                leadingIcon = { Icon(Icons.Rounded.Bookmark, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    viewModel.setPanel(BrowserPanel.BOOKMARKS)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("History") },
                                leadingIcon = { Icon(Icons.Rounded.History, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    viewModel.setPanel(BrowserPanel.HISTORY)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Open in External Browser") },
                                leadingIcon = { Icon(Icons.Rounded.OpenInNew, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    openExternal(activeTab.url)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Minimize to Home") },
                                onClick = {
                                    menuExpanded = false
                                    onExitToHome()
                                }
                            )
                        }
                    }
                }

                if (activeTab.isLoading) {
                    LinearProgressIndicator(
                        progress = { (activeTab.progress / 100f).coerceIn(0.05f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                    )
                }
            }
        }

        // Status / Security Banner
        state.statusBanner?.let { banner ->
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = banner,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = viewModel::dismissBanner) {
                        Text("OK", fontSize = 11.sp)
                    }
                }
            }
        }

        // Main Browser Viewport or Overlay Panel
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            ChromeWebViewHost(
                activeTab = activeTab,
                commands = viewModel.commands,
                onPageProgress = viewModel::onWebPageProgress,
                onPageTitle = viewModel::onWebPageTitle,
                onPageStarted = viewModel::onWebPageStarted,
                onPageFinished = viewModel::onWebPageFinished,
                onPageError = viewModel::onWebPageError,
                onExternalNavigationNotice = { notice ->
                    viewModel.updateAddressInput(activeTab.url)
                },
                modifier = Modifier.fillMaxSize()
            )

            // Error Card Overlay if main frame load or SSL failed
            activeTab.errorMessage?.let { errorMsg ->
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = StatusOfflineRed,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = "Page could not load",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Text(
                            text = errorMsg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = viewModel::reloadOrStopActiveTab,
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("Retry")
                            }
                            OutlinedButton(
                                onClick = { openExternal(activeTab.url) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("External")
                            }
                        }
                    }
                }
            }

            when (state.activePanel) {
                BrowserPanel.TABS -> BrowserTabsPanel(
                    tabs = state.tabs,
                    activeTabId = state.activeTabId,
                    onSelectTab = viewModel::selectTab,
                    onCloseTab = viewModel::closeTab,
                    onNewStandardTab = { viewModel.openNewTab(isPrivate = false) },
                    onNewPrivateTab = { viewModel.openNewTab(isPrivate = true) },
                    onCloseAllPrivateTabs = viewModel::closeAllPrivateTabs,
                    onDone = { viewModel.setPanel(BrowserPanel.WEBVIEW) }
                )
                BrowserPanel.BOOKMARKS -> BrowserBookmarksPanel(
                    bookmarks = state.bookmarks,
                    onOpenBookmark = { url -> viewModel.navigateActiveTab(url) },
                    onOpenInNewTab = { url -> viewModel.openNewTab(url = url, isPrivate = false) },
                    onDeleteBookmark = viewModel::deleteBookmark,
                    onBack = { viewModel.setPanel(BrowserPanel.WEBVIEW) }
                )
                BrowserPanel.HISTORY -> BrowserHistoryPanel(
                    history = state.history,
                    onOpenUrl = { url -> viewModel.navigateActiveTab(url) },
                    onClearHistory = viewModel::clearHistory,
                    onBack = { viewModel.setPanel(BrowserPanel.WEBVIEW) }
                )
                BrowserPanel.SECURITY_INFO -> BrowserSecurityPanel(
                    tab = activeTab,
                    onOpenExternal = ::openExternal,
                    onBack = { viewModel.setPanel(BrowserPanel.WEBVIEW) }
                )
                BrowserPanel.WEBVIEW -> Unit
            }
        }

        HorizontalDivider()

        // Bottom Chrome Navigation Strip
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = viewModel::goBackInActiveTab,
                    enabled = activeTab.canGoBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("chrome_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Page Back"
                    )
                }

                IconButton(
                    onClick = viewModel::goForwardInActiveTab,
                    enabled = activeTab.canGoForward,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("chrome_forward_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Page Forward"
                    )
                }

                IconButton(
                    onClick = viewModel::reloadOrStopActiveTab,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("chrome_refresh_button")
                ) {
                    Icon(
                        imageVector = if (activeTab.isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                        contentDescription = if (activeTab.isLoading) "Stop Loading" else "Refresh Page"
                    )
                }

                IconButton(
                    onClick = { viewModel.navigateActiveTab("https://www.google.com") },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("chrome_home_page_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = "Browser Home"
                    )
                }

                IconButton(
                    onClick = {
                        val next = if (state.activePanel == BrowserPanel.BOOKMARKS) BrowserPanel.WEBVIEW else BrowserPanel.BOOKMARKS
                        viewModel.setPanel(next)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("chrome_bookmarks_shortcut")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bookmark,
                        contentDescription = "Bookmarks"
                    )
                }
            }
        }
    }
}
