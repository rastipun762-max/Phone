package com.example.simulator.apps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class VirtualAppsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(VirtualAppsUiState())
    val uiState: StateFlow<VirtualAppsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                if (_uiState.value.activeCallNumber != null) {
                    _uiState.update { it.copy(activeCallSeconds = it.activeCallSeconds + 1) }
                }
            }
        }
    }

    // --- Phone ---
    fun appendDialDigit(symbol: String) {
        _uiState.update {
            if (it.dialPadDigits.length >= 15) it
            else it.copy(dialPadDigits = it.dialPadDigits + symbol)
        }
    }

    fun backspaceDialDigit() {
        _uiState.update {
            if (it.dialPadDigits.isEmpty()) it
            else it.copy(dialPadDigits = it.dialPadDigits.dropLast(1))
        }
    }

    fun startPhoneCall(number: String, contactName: String? = null) {
        val clean = number.trim()
        if (clean.isEmpty()) return
        val formatted = DialerFormatter.formatDigits(clean)
        val matchedName = contactName ?: _uiState.value.contacts.firstOrNull {
            it.phone.filter(Char::isDigit) == clean.filter(Char::isDigit)
        }?.name ?: formatted
        _uiState.update {
            it.copy(
                activeCallContactName = matchedName,
                activeCallNumber = formatted,
                activeCallSeconds = 0,
                isCallMuted = false,
                isCallSpeaker = false
            )
        }
    }

    fun toggleCallMute() {
        _uiState.update { it.copy(isCallMuted = !it.isCallMuted) }
    }

    fun toggleCallSpeaker() {
        _uiState.update { it.copy(isCallSpeaker = !it.isCallSpeaker) }
    }

    fun endPhoneCall() {
        val current = _uiState.value
        val number = current.activeCallNumber ?: return
        val name = current.activeCallContactName ?: number
        val entry = VirtualCallLogEntry(
            id = "cl_${System.currentTimeMillis()}",
            name = name,
            phone = number,
            timestampLabel = "Just now",
            durationLabel = DialerFormatter.formatCallDuration(current.activeCallSeconds),
            direction = CallDirection.OUTGOING
        )
        _uiState.update {
            it.copy(
                activeCallContactName = null,
                activeCallNumber = null,
                activeCallSeconds = 0,
                callLogs = listOf(entry) + it.callLogs
            )
        }
    }

    // --- Messages ---
    fun openSmsThread(threadId: String?) {
        _uiState.update { state ->
            val updated = state.smsThreads.map { thread ->
                if (thread.id == threadId) thread.copy(unreadCount = 0) else thread
            }
            state.copy(smsThreads = updated, selectedSmsThreadId = threadId)
        }
    }

    fun startOrOpenSmsWithContact(contact: VirtualContact) {
        val existing = _uiState.value.smsThreads.firstOrNull {
            it.contactName.equals(contact.name, ignoreCase = true)
        }
        if (existing != null) {
            openSmsThread(existing.id)
        } else {
            val newThread = SmsThread(
                id = "t_${System.currentTimeMillis()}",
                contactName = contact.name,
                phone = DialerFormatter.formatDigits(contact.phone),
                unreadCount = 0,
                messages = emptyList()
            )
            _uiState.update {
                it.copy(
                    smsThreads = listOf(newThread) + it.smsThreads,
                    selectedSmsThreadId = newThread.id
                )
            }
        }
    }

    fun sendSmsMessage(threadId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val msg = SmsMessageItem(
            id = "m_${System.currentTimeMillis()}",
            text = trimmed,
            isFromMe = true,
            timeLabel = "Now"
        )
        _uiState.update { state ->
            val updated = state.smsThreads.map { thread ->
                if (thread.id == threadId) {
                    thread.copy(messages = thread.messages + msg, unreadCount = 0)
                } else {
                    thread
                }
            }
            state.copy(smsThreads = updated)
        }
    }

    // --- Contacts ---
    fun addContact(name: String, phone: String, email: String, role: String) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val contact = VirtualContact(
            id = "c_${System.currentTimeMillis()}",
            name = cleanName,
            phone = phone.trim().ifEmpty { "5550190000" },
            email = email.trim().ifEmpty { "${cleanName.lowercase().replace(" ", ".")}@proedu.dev" },
            role = role.trim().ifEmpty { "Personal" }
        )
        _uiState.update { it.copy(contacts = listOf(contact) + it.contacts) }
    }

    fun toggleFavoriteContact(contactId: String) {
        _uiState.update { state ->
            state.copy(
                contacts = state.contacts.map {
                    if (it.id == contactId) it.copy(isFavorite = !it.isFavorite) else it
                }
            )
        }
    }

    // --- Gmail ---
    fun selectEmail(emailId: String?) {
        _uiState.update { state ->
            state.copy(
                selectedEmailId = emailId,
                emails = state.emails.map {
                    if (it.id == emailId) it.copy(isUnread = false) else it
                }
            )
        }
    }

    fun toggleStarEmail(emailId: String) {
        _uiState.update { state ->
            state.copy(
                emails = state.emails.map {
                    if (it.id == emailId) it.copy(isStarred = !it.isStarred) else it
                }
            )
        }
    }

    fun sendEmail(to: String, subject: String, body: String) {
        val cleanTo = to.trim().ifEmpty { "recipient@proedu.dev" }
        val cleanSubject = subject.trim().ifEmpty { "(No subject)" }
        val cleanBody = body.trim().ifEmpty { "Sent from Pro Edu Mail" }
        val sent = VirtualEmail(
            id = "e_${System.currentTimeMillis()}",
            senderName = "To: $cleanTo",
            senderEmail = cleanTo,
            subject = cleanSubject,
            body = cleanBody,
            timeLabel = "Just now",
            isUnread = false,
            isSent = true
        )
        _uiState.update { it.copy(emails = listOf(sent) + it.emails) }
    }

    // --- Notes ---
    fun addNote(title: String, body: String) {
        val cleanTitle = title.trim().ifEmpty { "Untitled Note" }
        val note = VirtualNote(
            id = "n_${System.currentTimeMillis()}",
            title = cleanTitle,
            body = body.trim(),
            updatedLabel = "Just now"
        )
        _uiState.update { it.copy(notes = listOf(note) + it.notes) }
    }

    fun updateNote(id: String, title: String, body: String) {
        _uiState.update { state ->
            state.copy(
                notes = state.notes.map {
                    if (it.id == id) it.copy(title = title.trim().ifEmpty { "Untitled" }, body = body, updatedLabel = "Edited")
                    else it
                }
            )
        }
    }

    fun togglePinNote(id: String) {
        _uiState.update { state ->
            state.copy(
                notes = state.notes.map {
                    if (it.id == id) it.copy(isPinned = !it.isPinned) else it
                }
            )
        }
    }

    fun deleteNote(id: String) {
        _uiState.update { state ->
            state.copy(notes = state.notes.filterNot { it.id == id })
        }
    }

    // --- Calendar ---
    fun selectCalendarDay(day: Int) {
        _uiState.update { it.copy(selectedCalendarDay = day.coerceIn(1, 31)) }
    }

    fun addCalendarEvent(day: Int, title: String, timeLabel: String, location: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val event = VirtualCalendarEvent(
            id = "ev_${System.currentTimeMillis()}",
            dayOfMonth = day.coerceIn(1, 31),
            title = cleanTitle,
            timeLabel = timeLabel.trim().ifEmpty { "3:00 PM" },
            location = location.trim().ifEmpty { "Pro Edu Virtual" }
        )
        _uiState.update { it.copy(calendarEvents = it.calendarEvents + event) }
    }

    // --- Files & Drive ---
    fun addVirtualFolder(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val entry = VirtualFileEntry(
            id = "f_${System.currentTimeMillis()}",
            name = clean,
            category = VirtualFileCategory.DOCS,
            sizeLabel = "0 items",
            modifiedLabel = "Just now",
            previewSummary = "User-created folder in Pro Edu internal storage.",
            isFolder = true
        )
        _uiState.update { it.copy(files = listOf(entry) + it.files) }
    }

    fun deleteVirtualFile(id: String) {
        _uiState.update { state -> state.copy(files = state.files.filterNot { it.id == id }) }
    }

    fun addDriveDoc(title: String, content: String) {
        val cleanTitle = title.trim().ifEmpty { "New Study Doc" }
        val item = VirtualDriveItem(
            id = "d_${System.currentTimeMillis()}",
            title = cleanTitle,
            typeLabel = "Doc",
            sizeLabel = "14 KB",
            owner = "You",
            modifiedLabel = "Just now",
            isStarred = false,
            isShared = false,
            contentPreview = content.trim().ifEmpty { "Created in Pro Edu Drive." }
        )
        _uiState.update { it.copy(driveItems = listOf(item) + it.driveItems) }
    }

    fun toggleDriveStar(id: String) {
        _uiState.update { state ->
            state.copy(
                driveItems = state.driveItems.map {
                    if (it.id == id) it.copy(isStarred = !it.isStarred) else it
                }
            )
        }
    }

    // --- Photos ---
    fun toggleSamplePhotoFavorite(id: String) {
        _uiState.update { state ->
            state.copy(
                samplePhotos = state.samplePhotos.map {
                    if (it.id == id) it.copy(isFavorite = !it.isFavorite) else it
                }
            )
        }
    }

    // --- Search & Translate ---
    fun recordSearchQuery(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            val deduped = listOf(clean) + state.searchHistory.filterNot { it.equals(clean, ignoreCase = true) }
            state.copy(searchHistory = deduped.take(6))
        }
    }

    fun updateTranslateInput(text: String) {
        _uiState.update { it.copy(translateInput = text) }
    }

    fun setTranslateSource(lang: TranslateLanguage) {
        _uiState.update { it.copy(translateSource = lang) }
    }

    fun setTranslateTarget(lang: TranslateLanguage) {
        _uiState.update { it.copy(translateTarget = lang) }
    }

    fun swapTranslateLanguages() {
        _uiState.update {
            it.copy(
                translateSource = it.translateTarget,
                translateTarget = it.translateSource
            )
        }
    }
}
