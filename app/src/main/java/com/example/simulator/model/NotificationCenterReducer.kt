package com.example.simulator.model

object NotificationCenterReducer {
    const val MAX_HISTORY_ENTRIES = 50
    const val MAX_ACTIVE_NOTIFICATIONS = 25

    fun initialActiveNotifications(): List<StatusNotification> = listOf(
        StatusNotification(
            id = "msg_alex_1",
            title = "Alex Rivera",
            body = "Are we still on for the Android study session at 4:30 PM? I brought the tablet prototype.",
            timestampLabel = "2m ago",
            category = NotificationCategory.MESSAGES,
            isUnread = true,
            appName = "Messages",
            targetAppId = VirtualAppId.MESSAGES,
            isPriority = true,
            supportsQuickReply = true,
            quickReplies = listOf("Yes, see you then!", "Running 5 mins late", "Sounds great!"),
            receivedAtMillis = 1_700_000_200_000L
        ),
        StatusNotification(
            id = "cal_design_sync",
            title = "UI Polish & Demo Review",
            body = "Starts in 20 minutes • Studio Room B. Tap to review agenda in Calendar.",
            timestampLabel = "8m ago",
            category = NotificationCategory.CALENDAR,
            isUnread = true,
            appName = "Calendar",
            targetAppId = VirtualAppId.CALENDAR,
            isPriority = false,
            receivedAtMillis = 1_700_000_150_000L
        ),
        StatusNotification(
            id = "play_updates_ready",
            title = "3 App Updates Available",
            body = "Chrome, YouTube, and Calculator have performance & stability updates ready.",
            timestampLabel = "24m ago",
            category = NotificationCategory.UPDATE,
            isUnread = true,
            appName = "Play Store",
            targetAppId = VirtualAppId.PLAY_STORE,
            receivedAtMillis = 1_700_000_100_000L
        ),
        StatusNotification(
            id = "pro_edu_shell",
            title = "Pro Edu Shell Active",
            body = "Virtual smartphone telemetry, status bar, and interactive notification shade running.",
            timestampLabel = "Now",
            category = NotificationCategory.SYSTEM,
            isUnread = false,
            appName = "System UI",
            targetAppId = VirtualAppId.SETTINGS,
            receivedAtMillis = 1_700_000_050_000L
        )
    )

    fun initialNotificationHistory(): List<NotificationHistoryEntry> = listOf(
        NotificationHistoryEntry(
            id = "hist_wifi_connected",
            notification = StatusNotification(
                id = "wifi_connected_past",
                title = "Wi-Fi Connected",
                body = "Connected to high-speed network with validated internet access.",
                timestampLabel = "1h ago",
                category = NotificationCategory.NETWORK,
                isUnread = false,
                appName = "Network",
                targetAppId = VirtualAppId.SETTINGS
            ),
            archivedReason = NotificationArchiveReason.DISMISSED,
            archivedAtLabel = "1h ago",
            archivedAtMillis = 1_699_999_000_000L
        ),
        NotificationHistoryEntry(
            id = "hist_security_scan",
            notification = StatusNotification(
                id = "security_scan_past",
                title = "Device Protection Check Passed",
                body = "No issues found across 22 installed virtual apps. Region: United States (en-US).",
                timestampLabel = "2h ago",
                category = NotificationCategory.SECURITY,
                isUnread = false,
                appName = "Security",
                targetAppId = VirtualAppId.SETTINGS
            ),
            archivedReason = NotificationArchiveReason.OPENED,
            archivedAtLabel = "2h ago",
            archivedAtMillis = 1_699_995_000_000L
        ),
        NotificationHistoryEntry(
            id = "hist_gmail_welcome",
            notification = StatusNotification(
                id = "gmail_welcome_past",
                title = "Pro Edu Labs",
                body = "Weekly workspace digest is ready to view in Gmail.",
                timestampLabel = "Yesterday",
                category = NotificationCategory.MESSAGES,
                isUnread = false,
                appName = "Gmail",
                targetAppId = VirtualAppId.GMAIL,
                repliedText = "Thanks, got it!"
            ),
            archivedReason = NotificationArchiveReason.REPLIED,
            archivedAtLabel = "Yesterday",
            archivedAtMillis = 1_699_950_000_000L
        )
    )

    fun dismissNotification(
        state: SmartphoneUiState,
        notificationId: String,
        archivedAtLabel: String,
        nowMillis: Long = System.currentTimeMillis()
    ): SmartphoneUiState {
        val target = state.notifications.firstOrNull { it.id == notificationId } ?: return state
        val remaining = state.notifications.filterNot { it.id == notificationId }
        val nextHistory = if (state.isNotificationHistoryEnabled) {
            prependHistory(
                existing = state.notificationHistory,
                entry = NotificationHistoryEntry(
                    id = "hist_${target.id}_$nowMillis",
                    notification = target.copy(isUnread = false),
                    archivedReason = NotificationArchiveReason.DISMISSED,
                    archivedAtLabel = archivedAtLabel,
                    archivedAtMillis = nowMillis
                )
            )
        } else {
            state.notificationHistory
        }
        return state.copy(
            notifications = remaining,
            notificationHistory = nextHistory
        )
    }

    fun clearAllNotifications(
        state: SmartphoneUiState,
        archivedAtLabel: String,
        nowMillis: Long = System.currentTimeMillis()
    ): SmartphoneUiState {
        if (state.notifications.isEmpty()) return state
        val nextHistory = if (state.isNotificationHistoryEnabled) {
            val newEntries = state.notifications.mapIndexed { idx, notif ->
                NotificationHistoryEntry(
                    id = "hist_clear_${notif.id}_${nowMillis}_$idx",
                    notification = notif.copy(isUnread = false),
                    archivedReason = NotificationArchiveReason.CLEARED,
                    archivedAtLabel = archivedAtLabel,
                    archivedAtMillis = nowMillis - idx
                )
            }
            (newEntries + state.notificationHistory).take(MAX_HISTORY_ENTRIES)
        } else {
            state.notificationHistory
        }
        return state.copy(
            notifications = emptyList(),
            notificationHistory = nextHistory,
            lastHardwareEvent = "Cleared Notifications"
        )
    }

    fun markNotificationRead(state: SmartphoneUiState, notificationId: String): SmartphoneUiState {
        return state.copy(
            notifications = state.notifications.map { notif ->
                if (notif.id == notificationId) notif.copy(isUnread = false) else notif
            }
        )
    }

    fun markAllRead(state: SmartphoneUiState): SmartphoneUiState {
        return state.copy(
            notifications = state.notifications.map { it.copy(isUnread = false) },
            lastHardwareEvent = "All notifications marked read"
        )
    }

    fun replyToNotification(
        state: SmartphoneUiState,
        notificationId: String,
        replyText: String,
        archivedAtLabel: String,
        nowMillis: Long = System.currentTimeMillis()
    ): SmartphoneUiState {
        val cleaned = replyText.trim()
        if (cleaned.isEmpty()) return state
        val target = state.notifications.firstOrNull { it.id == notificationId } ?: return state
        val updatedNotif = target.copy(
            isUnread = false,
            repliedText = cleaned
        )
        val nextActive = state.notifications.map { if (it.id == notificationId) updatedNotif else it }
        val nextHistory = if (state.isNotificationHistoryEnabled) {
            prependHistory(
                existing = state.notificationHistory,
                entry = NotificationHistoryEntry(
                    id = "hist_reply_${target.id}_$nowMillis",
                    notification = updatedNotif,
                    archivedReason = NotificationArchiveReason.REPLIED,
                    archivedAtLabel = archivedAtLabel,
                    archivedAtMillis = nowMillis
                )
            )
        } else {
            state.notificationHistory
        }
        return state.copy(
            notifications = nextActive,
            notificationHistory = nextHistory,
            lastHardwareEvent = "Replied to ${target.title}"
        )
    }

    fun archiveOnOpen(
        state: SmartphoneUiState,
        notificationId: String,
        archivedAtLabel: String,
        nowMillis: Long = System.currentTimeMillis()
    ): SmartphoneUiState {
        val target = state.notifications.firstOrNull { it.id == notificationId } ?: return state
        val remaining = state.notifications.filterNot { it.id == notificationId }
        val nextHistory = if (state.isNotificationHistoryEnabled) {
            prependHistory(
                existing = state.notificationHistory,
                entry = NotificationHistoryEntry(
                    id = "hist_open_${target.id}_$nowMillis",
                    notification = target.copy(isUnread = false),
                    archivedReason = NotificationArchiveReason.OPENED,
                    archivedAtLabel = archivedAtLabel,
                    archivedAtMillis = nowMillis
                )
            )
        } else {
            state.notificationHistory
        }
        return state.copy(
            notifications = remaining,
            notificationHistory = nextHistory
        )
    }

    fun snoozeNotification(
        state: SmartphoneUiState,
        notificationId: String,
        archivedAtLabel: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Pair<SmartphoneUiState, StatusNotification?> {
        val target = state.notifications.firstOrNull { it.id == notificationId } ?: return state to null
        val remaining = state.notifications.filterNot { it.id == notificationId }
        val nextHistory = if (state.isNotificationHistoryEnabled) {
            prependHistory(
                existing = state.notificationHistory,
                entry = NotificationHistoryEntry(
                    id = "hist_snooze_${target.id}_$nowMillis",
                    notification = target,
                    archivedReason = NotificationArchiveReason.SNOOZED,
                    archivedAtLabel = archivedAtLabel,
                    archivedAtMillis = nowMillis
                )
            )
        } else {
            state.notificationHistory
        }
        return state.copy(
            notifications = remaining,
            notificationHistory = nextHistory,
            lastHardwareEvent = "Snoozed for 15s"
        ) to target
    }

    fun pushNotification(
        state: SmartphoneUiState,
        notification: StatusNotification
    ): SmartphoneUiState {
        val deduped = state.notifications.filterNot { it.id == notification.id }
        val sorted = (listOf(notification) + deduped)
            .sortedByDescending { it.isPriority }
            .take(MAX_ACTIVE_NOTIFICATIONS)
        return state.copy(
            notifications = sorted,
            lastHardwareEvent = "New alert: ${notification.appName}"
        )
    }

    fun restoreFromHistory(
        state: SmartphoneUiState,
        historyId: String,
        restoredTimeLabel: String
    ): SmartphoneUiState {
        val entry = state.notificationHistory.firstOrNull { it.id == historyId } ?: return state
        val restored = entry.notification.copy(
            id = "${entry.notification.id}_restored",
            isUnread = true,
            timestampLabel = restoredTimeLabel
        )
        val remainingHistory = state.notificationHistory.filterNot { it.id == historyId }
        val nextActive = (listOf(restored) + state.notifications.filterNot { it.id == restored.id })
            .take(MAX_ACTIVE_NOTIFICATIONS)
        return state.copy(
            notifications = nextActive,
            notificationHistory = remainingHistory,
            activeShadeTab = NotificationShadeTab.ACTIVE,
            lastHardwareEvent = "Restored notification"
        )
    }

    fun deleteHistoryEntry(state: SmartphoneUiState, historyId: String): SmartphoneUiState {
        return state.copy(
            notificationHistory = state.notificationHistory.filterNot { it.id == historyId }
        )
    }

    fun clearHistory(state: SmartphoneUiState): SmartphoneUiState {
        return state.copy(
            notificationHistory = emptyList(),
            lastHardwareEvent = "Cleared Notification History"
        )
    }

    fun filterActive(
        notifications: List<StatusNotification>,
        category: NotificationCategory?
    ): List<StatusNotification> {
        return if (category == null) notifications else notifications.filter { it.category == category }
    }

    fun filterHistory(
        history: List<NotificationHistoryEntry>,
        query: String,
        category: NotificationCategory? = null
    ): List<NotificationHistoryEntry> {
        val q = query.trim().lowercase()
        return history.filter { entry ->
            val categoryMatch = category == null || entry.notification.category == category
            val queryMatch = q.isEmpty() ||
                entry.notification.title.lowercase().contains(q) ||
                entry.notification.body.lowercase().contains(q) ||
                entry.notification.appName.lowercase().contains(q) ||
                entry.archivedReason.label.lowercase().contains(q)
            categoryMatch && queryMatch
        }
    }

    private fun prependHistory(
        existing: List<NotificationHistoryEntry>,
        entry: NotificationHistoryEntry
    ): List<NotificationHistoryEntry> {
        return (listOf(entry) + existing).take(MAX_HISTORY_ENTRIES)
    }
}
