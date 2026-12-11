package com.example.simulator.apps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simulator.model.SmartphoneUiState
import com.example.ui.theme.AppIconAmber
import com.example.ui.theme.AppIconBlue
import com.example.ui.theme.AppIconOrange
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun NotesAppBody(
    state: VirtualAppsUiState,
    viewModel: VirtualAppsViewModel,
    modifier: Modifier = Modifier
) {
    var search by rememberSaveable { mutableStateOf("") }
    var editingNote by remember { mutableStateOf<VirtualNote?>(null) }
    var showCreate by remember { mutableStateOf(false) }

    val sortedNotes = state.notes
        .filter { note ->
            val q = search.trim().lowercase()
            q.isEmpty() || note.title.lowercase().contains(q) || note.body.lowercase().contains(q)
        }
        .sortedByDescending { it.isPinned }

    if (showCreate || editingNote != null) {
        var title by remember(editingNote?.id, showCreate) { mutableStateOf(editingNote?.title.orEmpty()) }
        var body by remember(editingNote?.id, showCreate) { mutableStateOf(editingNote?.body.orEmpty()) }
        AlertDialog(
            onDismissRequest = {
                showCreate = false
                editingNote = null
            },
            title = { Text(if (editingNote == null) "New Note" else "Edit Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Content") }, minLines = 4)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val existing = editingNote
                        if (existing != null) {
                            viewModel.updateNote(existing.id, title, body)
                        } else {
                            viewModel.addNote(title, body)
                        }
                        showCreate = false
                        editingNote = null
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCreate = false
                    editingNote = null
                }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search notes...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { showCreate = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("notes_add_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create new note")
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sortedNotes, key = { it.id }) { note ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    border = if (note.isPinned) BorderStroke(1.dp, AppIconAmber.copy(alpha = 0.55f)) else null,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { editingNote = note }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = note.title,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(
                                onClick = { viewModel.togglePinNote(note.id) },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = "Pin note",
                                    tint = if (note.isPinned) AppIconAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { viewModel.deleteNote(note.id) },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete note",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = note.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Updated ${note.updatedLabel}",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarAppBody(
    state: VirtualAppsUiState,
    viewModel: VirtualAppsViewModel,
    modifier: Modifier = Modifier
) {
    var showAddEvent by remember { mutableStateOf(false) }

    if (showAddEvent) {
        var title by remember { mutableStateOf("") }
        var time by remember { mutableStateOf("2:00 PM") }
        var location by remember { mutableStateOf("Pro Edu Campus") }
        AlertDialog(
            onDismissRequest = { showAddEvent = false },
            title = { Text("Add Event • Dec ${state.selectedCalendarDay}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Event Title") }, singleLine = true)
                    OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time") }, singleLine = true)
                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addCalendarEvent(state.selectedCalendarDay, title, time, location)
                        showAddEvent = false
                    },
                    enabled = title.isNotBlank()
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddEvent = false }) { Text("Cancel") }
            }
        )
    }

    val dayEvents = state.calendarEvents.filter { it.dayOfMonth == state.selectedCalendarDay }
    val eventDays = state.calendarEvents.map { it.dayOfMonth }.toSet()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("December 2026", style = MaterialTheme.typography.titleMedium)
                Button(
                    onClick = { showAddEvent = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("calendar_add_event_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Event", fontSize = 12.sp)
                }
            }
        }

        // Weekday headers + 31-day grid
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                            Text(
                                text = d,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Dec 2026 starts on Tuesday (offset 2)
                    val cells = listOf<Int?>(null, null) + (1..31).toList() + listOf(null, null)
                    cells.chunked(7).forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            week.forEach { day ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                day == null -> Color.Transparent
                                                day == state.selectedCalendarDay -> AppIconBlue
                                                else -> Color.Transparent
                                            }
                                        )
                                        .clickable(enabled = day != null) {
                                            if (day != null) viewModel.selectCalendarDay(day)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (day != null) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "$day",
                                                fontSize = 12.sp,
                                                fontWeight = if (day == state.selectedCalendarDay) FontWeight.Bold else FontWeight.Normal,
                                                color = if (day == state.selectedCalendarDay) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                            if (day in eventDays) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(4.dp)
                                                        .clip(CircleShape)
                                                        .background(if (day == state.selectedCalendarDay) Color.White else AppIconAmber)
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
        }

        item {
            Text(
                text = "Schedule • Dec ${state.selectedCalendarDay}",
                style = MaterialTheme.typography.titleSmall
            )
        }

        if (dayEvents.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No events scheduled for Dec ${state.selectedCalendarDay}. Tap + Event to create one.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(dayEvents, key = { it.id }) { ev ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Event, contentDescription = null, tint = AppIconBlue)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ev.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${ev.timeLabel} • ${ev.location}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClockAppBody(
    state: SmartphoneUiState,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0=World, 1=Stopwatch, 2=Timer

    // Stopwatch state
    var swRunning by rememberSaveable { mutableStateOf(false) }
    var swElapsedMs by rememberSaveable { mutableLongStateOf(0L) }
    val swLaps = remember { mutableStateListOf<String>() }

    // Timer state
    var timerTotalSec by rememberSaveable { mutableIntStateOf(180) }
    var timerRemainingSec by rememberSaveable { mutableIntStateOf(180) }
    var timerRunning by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(swRunning) {
        var lastTick = System.currentTimeMillis()
        while (swRunning && isActive) {
            delay(40L)
            val now = System.currentTimeMillis()
            swElapsedMs += (now - lastTick).coerceAtLeast(0L)
            lastTick = now
        }
    }

    LaunchedEffect(timerRunning) {
        while (timerRunning && isActive) {
            delay(1000L)
            if (timerRemainingSec > 0) {
                timerRemainingSec -= 1
            } else {
                timerRunning = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("World Clock", "Stopwatch", "Timer").forEachIndexed { idx, label ->
                FilterChip(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    label = { Text(label, fontSize = 12.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 40.dp)
                        .testTag("clock_tab_${label.lowercase().replace(" ", "_")}")
                )
            }
        }

        when (selectedTab) {
            0 -> {
                val now = Date()
                val cities = listOf(
                    "Local (${state.region.countryCode})" to state.region.timeZoneId,
                    "New York" to "America/New_York",
                    "London" to "Europe/London",
                    "Tokyo" to "Asia/Tokyo",
                    "Sydney" to "Australia/Sydney"
                )
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(cities) { (city, tzId) ->
                        val tz = TimeZone.getTimeZone(tzId)
                        val fmt = SimpleDateFormat(if (state.region.use24HourFormat) "HH:mm:ss" else "h:mm:ss a", Locale.US).apply {
                            timeZone = tz
                        }
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(city, style = MaterialTheme.typography.titleSmall)
                                    Text(tzId, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = fmt.format(now),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = ClockFormatters.formatStopwatchMillis(swElapsedMs),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 36.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { swRunning = !swRunning },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("clock_stopwatch_toggle")
                    ) {
                        Icon(if (swRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(if (swRunning) "Pause" else "Start")
                    }
                    FilledTonalButton(
                        onClick = { swLaps.add(0, "Lap ${swLaps.size + 1}: ${ClockFormatters.formatStopwatchMillis(swElapsedMs)}") },
                        enabled = swElapsedMs > 0L,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Flag, contentDescription = null)
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Lap")
                    }
                    OutlinedButton(
                        onClick = {
                            swRunning = false
                            swElapsedMs = 0L
                            swLaps.clear()
                        },
                        modifier = Modifier
                            .weight(0.8f)
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset stopwatch")
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(swLaps) { lap ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = lap,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            else -> {
                val fraction = if (timerTotalSec > 0) timerRemainingSec.toFloat() / timerTotalSec else 0f
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (timerRemainingSec == 0) "Time's Up!" else ClockFormatters.formatTimerSeconds(timerRemainingSec),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 36.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LinearProgressIndicator(
                            progress = { fraction.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(60 to "1m", 180 to "3m", 300 to "5m").forEach { (secs, label) ->
                        OutlinedButton(
                            onClick = {
                                timerRunning = false
                                timerTotalSec = secs
                                timerRemainingSec = secs
                            },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                        ) { Text(label) }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (timerRemainingSec == 0) timerRemainingSec = timerTotalSec
                            timerRunning = !timerRunning
                        },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(if (timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(if (timerRunning) "Pause" else "Start")
                    }
                    OutlinedButton(
                        onClick = {
                            timerRunning = false
                            timerRemainingSec = timerTotalSec
                        },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Reset")
                    }
                }
            }
        }
    }
}

@Composable
fun FilesAppBody(
    state: VirtualAppsUiState,
    viewModel: VirtualAppsViewModel,
    modifier: Modifier = Modifier
) {
    var selectedCategory by rememberSaveable { mutableStateOf(VirtualFileCategory.ALL) }
    var previewFile by remember { mutableStateOf<VirtualFileEntry?>(null) }
    var showNewFolder by remember { mutableStateOf(false) }

    if (showNewFolder) {
        var folderName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewFolder = false },
            title = { Text("New Folder") },
            text = {
                OutlinedTextField(value = folderName, onValueChange = { folderName = it }, label = { Text("Folder Name") }, singleLine = true)
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addVirtualFolder(folderName)
                        showNewFolder = false
                    },
                    enabled = folderName.isNotBlank()
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolder = false }) { Text("Cancel") }
            }
        )
    }

    previewFile?.let { file ->
        AlertDialog(
            onDismissRequest = { previewFile = null },
            title = { Text(file.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${file.category.label} • ${file.sizeLabel}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    Text(file.previewSummary, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = { previewFile = null }) { Text("Close") }
            }
        )
    }

    val filtered = state.files.filter {
        selectedCategory == VirtualFileCategory.ALL || it.category == selectedCategory
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Internal Storage", style = MaterialTheme.typography.titleSmall)
                    Text("28.4 GB / 128 GB", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
                }
                LinearProgressIndicator(
                    progress = { 0.22f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(VirtualFileCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label, fontSize = 11.sp) },
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                    )
                }
            }
            IconButton(
                onClick = { showNewFolder = true },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Rounded.CreateNewFolder, contentDescription = "Create new folder", tint = AppIconOrange)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.id }) { file ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { previewFile = file }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (file.isFolder) Icons.Rounded.Folder else Icons.Rounded.Description,
                            contentDescription = null,
                            tint = if (file.isFolder) AppIconOrange else AppIconBlue
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(file.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${file.sizeLabel} • ${file.modifiedLabel}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(
                            onClick = { viewModel.deleteVirtualFile(file.id) },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete ${file.name}")
                        }
                    }
                }
            }
        }
    }
}
