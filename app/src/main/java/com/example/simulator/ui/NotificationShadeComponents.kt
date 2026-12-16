package com.example.simulator.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddAlert
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simulator.model.NotificationArchiveReason
import com.example.simulator.model.NotificationCategory
import com.example.simulator.model.NotificationCenterReducer
import com.example.simulator.model.NotificationHistoryEntry
import com.example.simulator.model.NotificationShadeTab
import com.example.simulator.model.SmartphoneUiState
import com.example.simulator.model.StatusNotification
import com.example.simulator.model.VirtualAppId
import com.example.ui.theme.AppIconBlue
import com.example.ui.theme.AppIconEmerald
import com.example.ui.theme.AppIconIndigo
import com.example.ui.theme.AppIconOrange
import com.example.ui.theme.AppIconRed
import com.example.ui.theme.AppIconSlate
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PhoneTileActiveDark
import com.example.ui.theme.PhoneTileActiveLight
import com.example.ui.theme.PhoneTileInactiveDark
import com.example.ui.theme.PhoneTileInactiveLight
import com.example.ui.theme.StatusChargingTeal
import com.example.ui.theme.StatusOnlineGreen
import com.example.ui.theme.StatusWarningAmber
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun NotificationShadeSection(
    state: SmartphoneUiState,
    isDark: Boolean,
    primaryText: Color,
    secondaryText: Color,
    onSelectTab: (NotificationShadeTab) -> Unit,
    onSelectFilter: (NotificationCategory?) -> Unit,
    onDismissNotification: (String) -> Unit,
    onClearAllNotifications: () -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onReplyToNotification: (String, String) -> Unit,
    onOpenNotificationTarget: (String) -> Unit,
    onSnoozeNotification: (String) -> Unit,
    onToggleHistoryEnabled: () -> Unit,
    onRestoreFromHistory: (String) -> Unit,
    onDeleteHistoryEntry: (String) -> Unit,
    onClearHistory: () -> Unit,
    onLaunchAppFromHistory: (VirtualAppId) -> Unit,
    onSendDemoNotification: () -> Unit
) {
    val cardBg = if (isDark) PhoneTileInactiveDark else PhoneTileInactiveLight
    val activePillBg = if (isDark) PhoneTileActiveDark else PhoneTileActiveLight

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("notification_shade_section")
    ) {
        // Segmented Header: Active Notifications | Notification History | + Test Alert
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(cardBg)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                NotificationShadeTab.entries.forEach { tab ->
                    val selected = state.activeShadeTab == tab
                    val count = if (tab == NotificationShadeTab.ACTIVE) {
                        state.notifications.size
                    } else {
                        state.notificationHistory.size
                    }
                    val tabBg by animateColorAsState(
                        targetValue = if (selected) activePillBg else Color.Transparent,
                        label = "shade_tab_bg"
                    )
                    val tabTextColor = if (selected) Color.White else primaryText

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 36.dp)
                            .clip(RoundedCornerShape(50))
                            .background(tabBg)
                            .clickable(role = Role.Tab) { onSelectTab(tab) }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("shade_tab_${tab.name.lowercase()}"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (tab == NotificationShadeTab.ACTIVE) {
                                Icons.Rounded.Notifications
                            } else {
                                Icons.Rounded.History
                            },
                            contentDescription = null,
                            tint = tabTextColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${tab.label} ($count)",
                            color = tabTextColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Surface(
                color = cardBg,
                shape = CircleShape,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onSendDemoNotification)
                    .semantics { contentDescription = "Send test notification" }
                    .testTag("send_demo_notification_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.AddAlert,
                        contentDescription = "Send test notification",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        AnimatedContent(
            targetState = state.activeShadeTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "shade_tab_content"
        ) { activeTab ->
            when (activeTab) {
                NotificationShadeTab.ACTIVE -> ActiveNotificationsPanel(
                    state = state,
                    isDark = isDark,
                    cardBg = cardBg,
                    primaryText = primaryText,
                    secondaryText = secondaryText,
                    onSelectFilter = onSelectFilter,
                    onDismissNotification = onDismissNotification,
                    onClearAllNotifications = onClearAllNotifications,
                    onMarkNotificationRead = onMarkNotificationRead,
                    onMarkAllRead = onMarkAllRead,
                    onReplyToNotification = onReplyToNotification,
                    onOpenNotificationTarget = onOpenNotificationTarget,
                    onSnoozeNotification = onSnoozeNotification,
                    onOpenHistoryTab = { onSelectTab(NotificationShadeTab.HISTORY) }
                )
                NotificationShadeTab.HISTORY -> NotificationHistoryPanel(
                    state = state,
                    isDark = isDark,
                    cardBg = cardBg,
                    primaryText = primaryText,
                    secondaryText = secondaryText,
                    onToggleHistoryEnabled = onToggleHistoryEnabled,
                    onRestoreFromHistory = onRestoreFromHistory,
                    onDeleteHistoryEntry = onDeleteHistoryEntry,
                    onClearHistory = onClearHistory,
                    onLaunchAppFromHistory = onLaunchAppFromHistory
                )
            }
        }
    }
}

@Composable
private fun ActiveNotificationsPanel(
    state: SmartphoneUiState,
    isDark: Boolean,
    cardBg: Color,
    primaryText: Color,
    secondaryText: Color,
    onSelectFilter: (NotificationCategory?) -> Unit,
    onDismissNotification: (String) -> Unit,
    onClearAllNotifications: () -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onReplyToNotification: (String, String) -> Unit,
    onOpenNotificationTarget: (String) -> Unit,
    onSnoozeNotification: (String) -> Unit,
    onOpenHistoryTab: () -> Unit
) {
    val filteredNotifications = remember(state.notifications, state.selectedNotificationFilter) {
        NotificationCenterReducer.filterActive(state.notifications, state.selectedNotificationFilter)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Category Filter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = state.selectedNotificationFilter == null,
                onClick = { onSelectFilter(null) },
                label = { Text("All (${state.notifications.size})", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.testTag("notif_filter_all")
            )
            NotificationCategory.entries.forEach { category ->
                val count = state.notifications.count { it.category == category }
                if (count > 0 || state.selectedNotificationFilter == category) {
                    FilterChip(
                        selected = state.selectedNotificationFilter == category,
                        onClick = {
                            onSelectFilter(if (state.selectedNotificationFilter == category) null else category)
                        },
                        label = { Text("${category.label} ($count)", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("notif_filter_${category.name.lowercase()}")
                    )
                }
            }
        }

        // Batch Actions Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (state.unreadNotificationCount > 0) {
                    "${state.unreadNotificationCount} unread • Swipe card to archive"
                } else {
                    "Swipe any notification to archive"
                },
                color = secondaryText,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (state.unreadNotificationCount > 0) {
                    TextButton(
                        onClick = onMarkAllRead,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .testTag("mark_all_read_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DoneAll,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Read all", fontSize = 11.sp)
                    }
                }
                if (state.notifications.isNotEmpty()) {
                    TextButton(
                        onClick = onClearAllNotifications,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .testTag("clear_notifications_button")
                    ) {
                        Text("Clear all", fontSize = 11.sp)
                    }
                }
            }
        }

        if (filteredNotifications.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(cardBg)
                    .padding(vertical = 20.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsNone,
                    contentDescription = null,
                    tint = secondaryText,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = if (state.selectedNotificationFilter == null) {
                        "No active notifications"
                    } else {
                        "No ${state.selectedNotificationFilter.label} notifications"
                    },
                    color = primaryText,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                )
                if (state.notificationHistory.isNotEmpty()) {
                    TextButton(
                        onClick = onOpenHistoryTab,
                        modifier = Modifier.testTag("empty_open_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("View ${state.notificationHistory.size} in History", fontSize = 12.sp)
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filteredNotifications.forEach { notif ->
                    SwipeableNotificationCard(
                        notif = notif,
                        isDark = isDark,
                        cardBg = cardBg,
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                        onDismiss = { onDismissNotification(notif.id) },
                        onMarkRead = { onMarkNotificationRead(notif.id) },
                        onReply = { reply -> onReplyToNotification(notif.id, reply) },
                        onOpenApp = { onOpenNotificationTarget(notif.id) },
                        onSnooze = { onSnoozeNotification(notif.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SwipeableNotificationCard(
    notif: StatusNotification,
    isDark: Boolean,
    cardBg: Color,
    primaryText: Color,
    secondaryText: Color,
    onDismiss: () -> Unit,
    onMarkRead: () -> Unit,
    onReply: (String) -> Unit,
    onOpenApp: () -> Unit,
    onSnooze: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val hostView = LocalView.current
    val feedback = LocalSimulatorFeedback.current
    val dismissThresholdPx = with(density) { 86.dp.toPx() }
    val dragOffsetX = remember(notif.id) { Animatable(0f) }

    var isExpanded by rememberSaveable(notif.id) { mutableStateOf(notif.isPriority) }
    var showReplyBox by rememberSaveable(notif.id) { mutableStateOf(false) }
    var replyDraft by rememberSaveable(notif.id) { mutableStateOf("") }

    val (categoryIcon, categoryTint) = notificationCategoryStyle(notif.category)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
    ) {
        // Revealed Archive background during horizontal swipe
        if (abs(dragOffsetX.value) > 4f) {
            Row(
                modifier = Modifier
                    .matchParentSize()
                    .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f))
                    .padding(horizontal = 16.dp),
                horizontalArrangement = if (dragOffsetX.value > 0f) Arrangement.Start else Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Archive,
                    contentDescription = "Archive to History",
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Archive to History",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Surface(
            color = cardBg,
            shape = RoundedCornerShape(18.dp),
            border = if (notif.isUnread) {
                BorderStroke(1.dp, categoryTint.copy(alpha = 0.35f))
            } else {
                null
            },
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(dragOffsetX.value.roundToInt(), 0) }
                .pointerInput(notif.id) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            scope.launch {
                                dragOffsetX.snapTo(dragOffsetX.value + dragAmount)
                            }
                        },
                        onDragEnd = {
                            scope.launch {
                                if (abs(dragOffsetX.value) >= dismissThresholdPx) {
                                    feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                                    val target = if (dragOffsetX.value > 0f) 420f else -420f
                                    dragOffsetX.animateTo(target, spring(stiffness = Spring.StiffnessMedium))
                                    onDismiss()
                                } else {
                                    dragOffsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                dragOffsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                            }
                        }
                    )
                }
                .clickable {
                    isExpanded = !isExpanded
                    if (notif.isUnread) onMarkRead()
                }
                .testTag("notification_card_${notif.id}")
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(categoryTint.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryIcon,
                            contentDescription = notif.appName,
                            tint = categoryTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = notif.appName,
                                color = categoryTint,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Text(
                                text = "• ${notif.timestampLabel}",
                                color = secondaryText,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                            if (notif.isPriority) {
                                Surface(
                                    color = categoryTint.copy(alpha = 0.20f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "Priority",
                                        color = categoryTint,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            if (notif.isUnread) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                        }

                        Text(
                            text = notif.title,
                            color = primaryText,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = notif.body,
                            color = secondaryText,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            maxLines = if (isExpanded) 5 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { isExpanded = !isExpanded },
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("expand_notif_${notif.id}")
                        ) {
                            Icon(
                                imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (isExpanded) "Collapse notification" else "Expand notification",
                                tint = secondaryText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("dismiss_notif_${notif.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Dismiss ${notif.title}",
                                tint = secondaryText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Confirmation badge if user already sent an inline reply
                if (!notif.repliedText.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(StatusOnlineGreen.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = StatusOnlineGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Replied: ${notif.repliedText}",
                            color = primaryText,
                            fontSize = 11.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Expanded Action Strip + Smart Replies + Inline Reply Box
                AnimatedVisibility(visible = isExpanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (notif.supportsQuickReply && notif.quickReplies.isNotEmpty() && notif.repliedText == null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                notif.quickReplies.forEach { suggestion ->
                                    Surface(
                                        color = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable { onReply(suggestion) }
                                    ) {
                                        Text(
                                            text = suggestion,
                                            color = primaryText,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (notif.targetAppId != null) {
                                CompactNotificationAction(
                                    label = "Open",
                                    icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                    tint = MaterialTheme.colorScheme.primary,
                                    onClick = onOpenApp,
                                    testTagName = "open_notif_${notif.id}"
                                )
                            }
                            if (notif.supportsQuickReply) {
                                CompactNotificationAction(
                                    label = "Reply",
                                    icon = Icons.AutoMirrored.Rounded.Reply,
                                    tint = categoryTint,
                                    onClick = { showReplyBox = !showReplyBox },
                                    testTagName = "reply_toggle_notif_${notif.id}"
                                )
                            }
                            CompactNotificationAction(
                                label = "Snooze",
                                icon = Icons.Rounded.Snooze,
                                tint = StatusWarningAmber,
                                onClick = onSnooze,
                                testTagName = "snooze_notif_${notif.id}"
                            )
                        }

                        AnimatedVisibility(visible = showReplyBox) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedTextField(
                                    value = replyDraft,
                                    onValueChange = { replyDraft = it },
                                    placeholder = { Text("Reply to ${notif.title}...", fontSize = 12.sp) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("reply_input_${notif.id}")
                                )
                                IconButton(
                                    onClick = {
                                        if (replyDraft.isNotBlank()) {
                                            onReply(replyDraft)
                                            replyDraft = ""
                                            showReplyBox = false
                                        }
                                    },
                                    enabled = replyDraft.isNotBlank(),
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("reply_send_${notif.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = "Send reply",
                                        tint = if (replyDraft.isNotBlank()) MaterialTheme.colorScheme.primary else secondaryText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactNotificationAction(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    testTagName: String
) {
    Surface(
        color = tint.copy(alpha = 0.14f),
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .defaultMinSize(minHeight = 36.dp)
            .clip(RoundedCornerShape(50))
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTagName)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                color = tint,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun NotificationHistoryPanel(
    state: SmartphoneUiState,
    isDark: Boolean,
    cardBg: Color,
    primaryText: Color,
    secondaryText: Color,
    onToggleHistoryEnabled: () -> Unit,
    onRestoreFromHistory: (String) -> Unit,
    onDeleteHistoryEntry: (String) -> Unit,
    onClearHistory: () -> Unit,
    onLaunchAppFromHistory: (VirtualAppId) -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val filteredHistory = remember(state.notificationHistory, searchQuery) {
        NotificationCenterReducer.filterHistory(state.notificationHistory, searchQuery)
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("notification_history_panel")
    ) {
        // History Recording Toggle Card (Android Settings -> Notification History style)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(cardBg)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = "Use notification history",
                    color = primaryText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                Text(
                    text = if (state.isNotificationHistoryEnabled) {
                        "Logging dismissed, snoozed & replied alerts"
                    } else {
                        "Paused — dismissed alerts won't be recorded"
                    },
                    color = secondaryText,
                    fontSize = 11.sp
                )
            }
            Switch(
                checked = state.isNotificationHistoryEnabled,
                onCheckedChange = { onToggleHistoryEnabled() },
                modifier = Modifier.testTag("toggle_notification_history_switch")
            )
        }

        // Search & Clear History Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search history...", fontSize = 12.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search notification history",
                        modifier = Modifier.size(16.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("notification_history_search")
            )
            if (state.notificationHistory.isNotEmpty()) {
                TextButton(
                    onClick = onClearHistory,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("clear_notification_history_button")
                ) {
                    Text("Clear", fontSize = 11.sp)
                }
            }
        }

        if (filteredHistory.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(cardBg)
                    .padding(vertical = 20.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = secondaryText,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = if (searchQuery.isNotBlank()) {
                        "No history matches \"$searchQuery\""
                    } else {
                        "No notification history yet"
                    },
                    color = primaryText,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                )
                Text(
                    text = "Dismissed, snoozed, and replied alerts appear here so you never miss them.",
                    color = secondaryText,
                    fontSize = 11.sp
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filteredHistory.forEach { entry ->
                    HistoryEntryCard(
                        entry = entry,
                        cardBg = cardBg,
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                        onRestore = { onRestoreFromHistory(entry.id) },
                        onDelete = { onDeleteHistoryEntry(entry.id) },
                        onOpenApp = entry.notification.targetAppId?.let { appId ->
                            { onLaunchAppFromHistory(appId) }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryEntryCard(
    entry: NotificationHistoryEntry,
    cardBg: Color,
    primaryText: Color,
    secondaryText: Color,
    onRestore: () -> Unit,
    onDelete: () -> Unit,
    onOpenApp: (() -> Unit)?
) {
    val notif = entry.notification
    val (categoryIcon, categoryTint) = notificationCategoryStyle(notif.category)
    val badgeColor = when (entry.archivedReason) {
        NotificationArchiveReason.REPLIED -> StatusOnlineGreen
        NotificationArchiveReason.OPENED -> AppIconBlue
        NotificationArchiveReason.SNOOZED -> StatusWarningAmber
        NotificationArchiveReason.DISMISSED, NotificationArchiveReason.CLEARED -> StatusChargingTeal
    }

    Surface(
        color = cardBg,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_entry_${entry.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(categoryTint.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon,
                        contentDescription = notif.appName,
                        tint = categoryTint,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = notif.appName,
                            color = categoryTint,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            color = badgeColor.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = entry.archivedReason.label,
                                color = badgeColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                        Text(
                            text = entry.archivedAtLabel,
                            color = secondaryText,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp
                        )
                    }
                    Text(
                        text = notif.title,
                        color = primaryText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = notif.body,
                        color = secondaryText,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!notif.repliedText.isNullOrBlank()) {
                        Text(
                            text = "You replied: \"${notif.repliedText}\"",
                            color = StatusOnlineGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onOpenApp != null) {
                    TextButton(
                        onClick = onOpenApp,
                        modifier = Modifier.defaultMinSize(minHeight = 36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Open", fontSize = 11.sp)
                    }
                }
                TextButton(
                    onClick = onRestore,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .testTag("restore_history_${entry.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Restore,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Restore", fontSize = 11.sp)
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("delete_history_${entry.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete history entry",
                        tint = secondaryText,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

private fun notificationCategoryStyle(category: NotificationCategory): Pair<ImageVector, Color> = when (category) {
    NotificationCategory.MESSAGES -> Icons.Rounded.ChatBubble to AppIconBlue
    NotificationCategory.CALENDAR -> Icons.Rounded.Event to AppIconIndigo
    NotificationCategory.SYSTEM -> Icons.Rounded.Notifications to AppIconSlate
    NotificationCategory.SECURITY -> Icons.Rounded.Security to AppIconEmerald
    NotificationCategory.NETWORK -> Icons.Rounded.Wifi to StatusChargingTeal
    NotificationCategory.UPDATE -> Icons.Rounded.SystemUpdate to AppIconOrange
}
