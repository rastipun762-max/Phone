package com.example.simulator.apps

import androidx.compose.runtime.Immutable
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

@Immutable
data class VirtualContact(
    val id: String,
    val name: String,
    val phone: String,
    val email: String,
    val role: String,
    val isFavorite: Boolean = false
)

enum class CallDirection(val label: String) {
    OUTGOING("Outgoing"),
    INCOMING("Incoming"),
    MISSED("Missed")
}

@Immutable
data class VirtualCallLogEntry(
    val id: String,
    val name: String,
    val phone: String,
    val timestampLabel: String,
    val durationLabel: String,
    val direction: CallDirection
)

@Immutable
data class SmsMessageItem(
    val id: String,
    val text: String,
    val isFromMe: Boolean,
    val timeLabel: String
)

@Immutable
data class SmsThread(
    val id: String,
    val contactName: String,
    val phone: String,
    val unreadCount: Int,
    val messages: List<SmsMessageItem>
) {
    val lastPreview: String
        get() = messages.lastOrNull()?.text.orEmpty()
    val lastTime: String
        get() = messages.lastOrNull()?.timeLabel.orEmpty()
}

@Immutable
data class VirtualEmail(
    val id: String,
    val senderName: String,
    val senderEmail: String,
    val subject: String,
    val body: String,
    val timeLabel: String,
    val isUnread: Boolean = false,
    val isStarred: Boolean = false,
    val isSent: Boolean = false
)

@Immutable
data class VirtualNote(
    val id: String,
    val title: String,
    val body: String,
    val updatedLabel: String,
    val isPinned: Boolean = false
)

@Immutable
data class VirtualCalendarEvent(
    val id: String,
    val dayOfMonth: Int,
    val title: String,
    val timeLabel: String,
    val location: String
)

enum class VirtualFileCategory(val label: String) {
    ALL("All"),
    DOCS("Docs"),
    MEDIA("Media"),
    AUDIO("Audio"),
    DOWNLOADS("Downloads")
}

@Immutable
data class VirtualFileEntry(
    val id: String,
    val name: String,
    val category: VirtualFileCategory,
    val sizeLabel: String,
    val modifiedLabel: String,
    val previewSummary: String,
    val isFolder: Boolean = false
)

@Immutable
data class VirtualDriveItem(
    val id: String,
    val title: String,
    val typeLabel: String,
    val sizeLabel: String,
    val owner: String,
    val modifiedLabel: String,
    val isStarred: Boolean = false,
    val isShared: Boolean = false,
    val contentPreview: String
)

@Immutable
data class VirtualPhotoAsset(
    val id: String,
    val title: String,
    val album: String,
    val dateLabel: String,
    val accentHex: Long,
    val isFavorite: Boolean = false,
    val filePath: String? = null
)

@Immutable
data class MapLandmark(
    val id: String,
    val name: String,
    val category: String,
    val xNorm: Float,
    val yNorm: Float,
    val address: String
)

enum class TranslateLanguage(val label: String, val code: String) {
    ENGLISH("English", "en"),
    SPANISH("Spanish", "es"),
    FRENCH("French", "fr"),
    GERMAN("German", "de"),
    JAPANESE("Japanese", "ja"),
    HINDI("Hindi", "hi")
}

data class TranslationResult(
    val translatedText: String,
    val pronunciationNote: String? = null,
    val isExactPhraseMatch: Boolean = true
)

object DialerFormatter {
    fun formatDigits(raw: String): String {
        val digits = raw.filter { it.isDigit() || it == '*' || it == '#' || it == '+' }
        if (digits.any { it == '*' || it == '#' || it == '+' } || digits.length <= 3) {
            return digits
        }
        return when {
            digits.length <= 7 -> "${digits.substring(0, 3)}-${digits.substring(3)}"
            digits.length == 10 -> "(${digits.substring(0, 3)}) ${digits.substring(3, 6)}-${digits.substring(6)}"
            else -> digits
        }
    }

    fun formatCallDuration(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return String.format("%02d:%02d", mins, secs)
    }
}

object ClockFormatters {
    fun formatStopwatchMillis(millis: Long): String {
        val safe = millis.coerceAtLeast(0L)
        val mins = (safe / 60_000L)
        val secs = (safe % 60_000L) / 1000L
        val centis = (safe % 1000L) / 10L
        return String.format("%02d:%02d.%02d", mins, secs, centis)
    }

    fun formatTimerSeconds(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return String.format("%02d:%02d", mins, secs)
    }
}

object MapsEngine {
    val landmarks: List<MapLandmark> = listOf(
        MapLandmark("campus", "Pro Edu Campus", "Education", 0.24f, 0.34f, "100 Innovation Way"),
        MapLandmark("park", "Central Park", "Park", 0.52f, 0.28f, "450 Meadow Ave"),
        MapLandmark("metro", "Metro Hub", "Transit", 0.44f, 0.62f, "88 Station Plaza"),
        MapLandmark("tech", "Skyline Tech Plaza", "Business", 0.74f, 0.44f, "900 Cloud Blvd"),
        MapLandmark("airport", "Metro Airport", "Travel", 0.82f, 0.80f, "Terminal 1 Express")
    )

    fun estimateRoute(from: MapLandmark, to: MapLandmark): Pair<Double, Int> {
        if (from.id == to.id) return 0.0 to 0
        val distKm = hypot((to.xNorm - from.xNorm).toDouble(), (to.yNorm - from.yNorm).toDouble()) * 14.5
        val roundedKm = (distKm * 10.0).roundToInt() / 10.0
        val driveMins = (roundedKm * 2.8).roundToInt().coerceAtLeast(3)
        return roundedKm to driveMins
    }
}

object TranslateEngine {
    private val phraseBook: Map<String, Map<TranslateLanguage, TranslationResult>> = mapOf(
        "hello" to mapOf(
            TranslateLanguage.ENGLISH to TranslationResult("Hello"),
            TranslateLanguage.SPANISH to TranslationResult("Hola", "OH-lah"),
            TranslateLanguage.FRENCH to TranslationResult("Bonjour", "bohn-ZHOOR"),
            TranslateLanguage.GERMAN to TranslationResult("Hallo", "HAH-loh"),
            TranslateLanguage.JAPANESE to TranslationResult("こんにちは (Konnichiwa)", "kohn-nee-chee-wah"),
            TranslateLanguage.HINDI to TranslationResult("नमस्ते (Namaste)", "nah-mah-stay")
        ),
        "thank you" to mapOf(
            TranslateLanguage.ENGLISH to TranslationResult("Thank you"),
            TranslateLanguage.SPANISH to TranslationResult("Gracias", "GRAH-syahs"),
            TranslateLanguage.FRENCH to TranslationResult("Merci", "mehr-SEE"),
            TranslateLanguage.GERMAN to TranslationResult("Danke", "DAHN-kuh"),
            TranslateLanguage.JAPANESE to TranslationResult("ありがとう (Arigatou)", "ah-ree-gah-toh"),
            TranslateLanguage.HINDI to TranslationResult("धन्यवाद (Dhanyavaad)", "dhan-ya-vaad")
        ),
        "good morning" to mapOf(
            TranslateLanguage.ENGLISH to TranslationResult("Good morning"),
            TranslateLanguage.SPANISH to TranslationResult("Buenos días", "BWEH-nohs DEE-ahs"),
            TranslateLanguage.FRENCH to TranslationResult("Bonjour", "bohn-ZHOOR"),
            TranslateLanguage.GERMAN to TranslationResult("Guten Morgen", "GOO-ten MOR-gen"),
            TranslateLanguage.JAPANESE to TranslationResult("おはようございます (Ohayou)", "oh-hah-yoh go-zai-masu"),
            TranslateLanguage.HINDI to TranslationResult("सुप्रभात (Suprabhat)", "su-pra-bhaat")
        ),
        "where is the station?" to mapOf(
            TranslateLanguage.ENGLISH to TranslationResult("Where is the station?"),
            TranslateLanguage.SPANISH to TranslationResult("¿Dónde está la estación?", "DOHN-deh ehs-TAH lah ehs-tah-SYOHN"),
            TranslateLanguage.FRENCH to TranslationResult("Où est la gare ?", "oo eh lah gahr"),
            TranslateLanguage.GERMAN to TranslationResult("Wo ist der Bahnhof?", "voh ist dehr BAHN-hohf"),
            TranslateLanguage.JAPANESE to TranslationResult("駅はどこですか？", "eh-kee wah doh-ko deh-su ka"),
            TranslateLanguage.HINDI to TranslationResult("स्टेशन कहाँ है?", "station kahan hai")
        ),
        "how much does this cost?" to mapOf(
            TranslateLanguage.ENGLISH to TranslationResult("How much does this cost?"),
            TranslateLanguage.SPANISH to TranslationResult("¿Cuánto cuesta esto?", "KWAHN-toh KWEHS-tah EHS-toh"),
            TranslateLanguage.FRENCH to TranslationResult("Combien ça coûte ?", "kohm-byan sah koot"),
            TranslateLanguage.GERMAN to TranslationResult("Wie viel kostet das?", "vee feel KOS-tet das"),
            TranslateLanguage.JAPANESE to TranslationResult("これはいくらですか？", "ko-re wa ee-ku-ra de-su ka"),
            TranslateLanguage.HINDI to TranslationResult("इसकी कीमत क्या है?", "is-ki kee-mat kya hai")
        )
    )

    private val wordBank: Map<String, Map<TranslateLanguage, String>> = mapOf(
        "water" to mapOf(
            TranslateLanguage.SPANISH to "agua",
            TranslateLanguage.FRENCH to "eau",
            TranslateLanguage.GERMAN to "Wasser",
            TranslateLanguage.JAPANESE to "水 (mizu)",
            TranslateLanguage.HINDI to "पानी (paani)"
        ),
        "food" to mapOf(
            TranslateLanguage.SPANISH to "comida",
            TranslateLanguage.FRENCH to "nourriture",
            TranslateLanguage.GERMAN to "Essen",
            TranslateLanguage.JAPANESE to "食べ物 (tabemono)",
            TranslateLanguage.HINDI to "खाना (khaana)"
        ),
        "friend" to mapOf(
            TranslateLanguage.SPANISH to "amigo",
            TranslateLanguage.FRENCH to "ami",
            TranslateLanguage.GERMAN to "Freund",
            TranslateLanguage.JAPANESE to "友達 (tomodachi)",
            TranslateLanguage.HINDI to "दोस्त (dost)"
        ),
        "school" to mapOf(
            TranslateLanguage.SPANISH to "escuela",
            TranslateLanguage.FRENCH to "école",
            TranslateLanguage.GERMAN to "Schule",
            TranslateLanguage.JAPANESE to "学校 (gakkou)",
            TranslateLanguage.HINDI to "स्कूल (school)"
        ),
        "phone" to mapOf(
            TranslateLanguage.SPANISH to "teléfono",
            TranslateLanguage.FRENCH to "téléphone",
            TranslateLanguage.GERMAN to "Telefon",
            TranslateLanguage.JAPANESE to "電話 (denwa)",
            TranslateLanguage.HINDI to "फ़ोन (phone)"
        )
    )

    val quickPhrases: List<String> = listOf(
        "Hello",
        "Thank you",
        "Good morning",
        "Where is the station?",
        "How much does this cost?"
    )

    fun translate(
        input: String,
        source: TranslateLanguage,
        target: TranslateLanguage
    ): TranslationResult {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return TranslationResult("", isExactPhraseMatch = false)
        if (source == target) return TranslationResult(trimmed)

        val key = trimmed.lowercase()
        // Direct match if source is English or reverse lookup from phraseBook
        val englishKey = if (source == TranslateLanguage.ENGLISH) {
            key
        } else {
            phraseBook.entries.firstOrNull { (_, map) ->
                map[source]?.translatedText?.lowercase()?.contains(key) == true
            }?.key
        }

        if (englishKey != null) {
            phraseBook[englishKey]?.get(target)?.let { return it }
        }

        if (source == TranslateLanguage.ENGLISH) {
            val words = trimmed.split(Regex("\\s+"))
            var replacedAny = false
            val translatedWords = words.map { token ->
                val clean = token.lowercase().trim(',', '.', '!', '?')
                val mapped = wordBank[clean]?.get(target)
                if (mapped != null) {
                    replacedAny = true
                    mapped
                } else {
                    token
                }
            }
            if (replacedAny) {
                return TranslationResult(
                    translatedText = translatedWords.joinToString(" "),
                    pronunciationNote = "Phrasebook word-by-word match • Tap Web Translate for full grammar",
                    isExactPhraseMatch = false
                )
            }
        }

        return TranslationResult(
            translatedText = "[${target.code.uppercase()}] $trimmed",
            pronunciationNote = "Use quick phrases or tap 'Open Web Translate' for full cloud translation.",
            isExactPhraseMatch = false
        )
    }
}

data class VirtualAppsUiState(
    val contacts: List<VirtualContact> = defaultContacts(),
    val callLogs: List<VirtualCallLogEntry> = defaultCallLogs(),
    val dialPadDigits: String = "",
    val activeCallContactName: String? = null,
    val activeCallNumber: String? = null,
    val activeCallSeconds: Int = 0,
    val isCallMuted: Boolean = false,
    val isCallSpeaker: Boolean = false,
    val smsThreads: List<SmsThread> = defaultSmsThreads(),
    val selectedSmsThreadId: String? = null,
    val emails: List<VirtualEmail> = defaultEmails(),
    val selectedEmailId: String? = null,
    val notes: List<VirtualNote> = defaultNotes(),
    val calendarEvents: List<VirtualCalendarEvent> = defaultCalendarEvents(),
    val selectedCalendarDay: Int = 10,
    val files: List<VirtualFileEntry> = defaultFiles(),
    val driveItems: List<VirtualDriveItem> = defaultDriveItems(),
    val samplePhotos: List<VirtualPhotoAsset> = defaultSamplePhotos(),
    val searchHistory: List<String> = listOf("Android 16 features", "Jetpack Compose 3D", "Pro Edu lessons"),
    val translateSource: TranslateLanguage = TranslateLanguage.ENGLISH,
    val translateTarget: TranslateLanguage = TranslateLanguage.SPANISH,
    val translateInput: String = "Hello"
) {
    companion object {
        fun defaultContacts(): List<VirtualContact> = listOf(
            VirtualContact("c1", "Maya Lin", "5550148291", "maya.lin@proedu.dev", "Study Partner", isFavorite = true),
            VirtualContact("c2", "Alex Rivera", "5550193342", "alex.r@proedu.dev", "Lab Mentor", isFavorite = true),
            VirtualContact("c3", "Pro Edu Helpdesk", "5550101000", "support@proedu.dev", "Campus Support"),
            VirtualContact("c4", "Jordan Patel", "5550174410", "jordan.p@proedu.dev", "Robotics Club"),
            VirtualContact("c5", "Samira Chen", "5550129980", "samira@proedu.dev", "Design Lead")
        )

        fun defaultCallLogs(): List<VirtualCallLogEntry> = listOf(
            VirtualCallLogEntry("cl1", "Maya Lin", "(555) 014-8291", "Today, 9:40 AM", "04:18", CallDirection.INCOMING),
            VirtualCallLogEntry("cl2", "Alex Rivera", "(555) 019-3342", "Yesterday", "01:52", CallDirection.OUTGOING),
            VirtualCallLogEntry("cl3", "Jordan Patel", "(555) 017-4410", "Dec 8", "Missed", CallDirection.MISSED)
        )

        fun defaultSmsThreads(): List<SmsThread> = listOf(
            SmsThread(
                id = "t1",
                contactName = "Maya Lin",
                phone = "(555) 014-8291",
                unreadCount = 1,
                messages = listOf(
                    SmsMessageItem("m1", "Did you check the 3D Roblox tower update?", false, "10:12 AM"),
                    SmsMessageItem("m2", "Yes! Just reached 120m on the neon climb.", true, "10:14 AM"),
                    SmsMessageItem("m3", "Nice! Meet at Pro Edu lab at 2 PM?", false, "10:15 AM")
                )
            ),
            SmsThread(
                id = "t2",
                contactName = "Alex Rivera",
                phone = "(555) 019-3342",
                unreadCount = 0,
                messages = listOf(
                    SmsMessageItem("m4", "Uploaded the Compose notes PDF to Drive.", false, "Yesterday"),
                    SmsMessageItem("m5", "Got it, thanks Alex!", true, "Yesterday")
                )
            )
        )

        fun defaultEmails(): List<VirtualEmail> = listOf(
            VirtualEmail(
                id = "e1",
                senderName = "Pro Edu Academy",
                senderEmail = "updates@proedu.dev",
                subject = "Welcome to Pro Edu Simulator OS",
                body = "Your virtual smartphone apps are synced and ready. Try the 3D Roblox viewer, scientific Calculator, Camera filters, and Play Store updates.",
                timeLabel = "9:30 AM",
                isUnread = true,
                isStarred = true
            ),
            VirtualEmail(
                id = "e2",
                senderName = "Maya Lin",
                senderEmail = "maya.lin@proedu.dev",
                subject = "Sprint Review & Lab Notes",
                body = "Hey! I shared our Jetpack Compose architecture checklist in Drive. Let me know if we should test dark mode contrast before demoing.",
                timeLabel = "Yesterday",
                isUnread = true
            ),
            VirtualEmail(
                id = "e3",
                senderName = "Cloud Backup",
                senderEmail = "noreply@cloud.proedu.dev",
                subject = "Weekly Device Backup Complete",
                body = "All photos, notes, and contacts are backed up cleanly. 4.2 GB of 15 GB storage used.",
                timeLabel = "Dec 8",
                isUnread = false
            )
        )

        fun defaultNotes(): List<VirtualNote> = listOf(
            VirtualNote(
                id = "n1",
                title = "App Build Checklist",
                body = "1. Test Dark & Light Quick Settings toggle\n2. Verify Roblox 3D Orbit Viewer\n3. Capture sample photo in Camera",
                updatedLabel = "Today",
                isPinned = true
            ),
            VirtualNote(
                id = "n2",
                title = "Physics Formula Quick Ref",
                body = "v = u + at\nE = mc^2\nF = ma",
                updatedLabel = "Yesterday"
            )
        )

        fun defaultCalendarEvents(): List<VirtualCalendarEvent> = listOf(
            VirtualCalendarEvent("ev1", 10, "Android Compose Lab", "10:30 AM", "Pro Edu Campus"),
            VirtualCalendarEvent("ev2", 10, "Roblox Arcade Challenge", "4:00 PM", "Online Lobby"),
            VirtualCalendarEvent("ev3", 14, "Design Critique", "1:00 PM", "Room 302"),
            VirtualCalendarEvent("ev4", 21, "System Benchmark Review", "11:00 AM", "Skyline Tech Plaza")
        )

        fun defaultFiles(): List<VirtualFileEntry> = listOf(
            VirtualFileEntry("f1", "Documents", VirtualFileCategory.DOCS, "14 items", "Today", "Folder containing study guides and syllabi", isFolder = true),
            VirtualFileEntry("f2", "Compose_UI_Guide.pdf", VirtualFileCategory.DOCS, "2.4 MB", "Today", "Material Design 3 spacing, typography, and WindowInsets reference."),
            VirtualFileEntry("f3", "ProEdu_Wallpaper_Aurora.png", VirtualFileCategory.MEDIA, "1.8 MB", "Dec 9", "High-resolution 1080x2400 gradient artwork."),
            VirtualFileEntry("f4", "LoFi_Study_Mix.mp3", VirtualFileCategory.AUDIO, "5.2 MB", "Dec 8", "Ambient focus audio track (03:45)."),
            VirtualFileEntry("f5", "app-release-notes.txt", VirtualFileCategory.DOWNLOADS, "18 KB", "Dec 7", "Changelog: Added 3D Roblox Experience Viewer and Play Store progress rings.")
        )

        fun defaultDriveItems(): List<VirtualDriveItem> = listOf(
            VirtualDriveItem("d1", "Mobile Architecture Deck", "Slides", "4.8 MB", "You", "Modified today", isStarred = true, contentPreview = "18 slides covering MVVM, StateFlow, Navigation, and Compose Canvas 3D."),
            VirtualDriveItem("d2", "Semester Grade Tracker", "Sheet", "620 KB", "Maya Lin", "Shared yesterday", isShared = true, contentPreview = "GPA calculator, credit hours, and assignment completion percentages."),
            VirtualDriveItem("d3", "Pro Edu Project Brief", "Doc", "1.1 MB", "Alex Rivera", "Shared Dec 7", isShared = true, isStarred = true, contentPreview = "Requirements specification and QA test matrix for all 22 virtual apps.")
        )

        fun defaultSamplePhotos(): List<VirtualPhotoAsset> = listOf(
            VirtualPhotoAsset("p1", "Campus Aurora", "Travel", "Dec 9, 2026", 0xFF38BDF8, isFavorite = true),
            VirtualPhotoAsset("p2", "Sunset Horizon", "Nature", "Dec 8, 2026", 0xFFF97316),
            VirtualPhotoAsset("p3", "Emerald Skyline", "City", "Dec 7, 2026", 0xFF10B981, isFavorite = true),
            VirtualPhotoAsset("p4", "Neon Arcade", "Games", "Dec 6, 2026", 0xFF8B5CF6)
        )
    }
}
