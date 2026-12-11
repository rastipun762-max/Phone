package com.example.simulator.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Minimize
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.simulator.apps.CalendarAppBody
import com.example.simulator.apps.ClockAppBody
import com.example.simulator.apps.ContactsAppBody
import com.example.simulator.apps.DiagnosticsAppBody
import com.example.simulator.apps.DriveAppBody
import com.example.simulator.apps.FilesAppBody
import com.example.simulator.apps.GmailAppBody
import com.example.simulator.apps.MapsAppBody
import com.example.simulator.apps.MessagesAppBody
import com.example.simulator.apps.NotesAppBody
import com.example.simulator.apps.PhoneAppBody
import com.example.simulator.apps.PhotosAppBody
import com.example.simulator.apps.SearchAppBody
import com.example.simulator.apps.TranslateAppBody
import com.example.simulator.apps.VirtualAppsViewModel
import com.example.simulator.calculator.CalculatorScreen
import com.example.simulator.calculator.CalculatorViewModel
import com.example.simulator.camera.CameraPhotoEntry
import com.example.simulator.model.AppCatalog
import com.example.simulator.model.SmartphoneUiState
import com.example.simulator.model.VirtualAppDescriptor
import com.example.simulator.model.VirtualAppId

@Composable
fun LaunchedAppViewport(
    activeAppId: VirtualAppId?,
    state: SmartphoneUiState,
    onMinimizeToHome: () -> Unit,
    onCloseApp: (VirtualAppId) -> Unit,
    onOpenDrawer: () -> Unit,
    onLaunchApp: (VirtualAppId) -> Unit = {},
    onOpenUrlInChrome: (String) -> Unit = {},
    cameraPhotos: List<CameraPhotoEntry> = emptyList(),
    virtualAppsViewModel: VirtualAppsViewModel? = null,
    browserContent: @Composable () -> Unit = {},
    youtubeContent: @Composable () -> Unit = {},
    settingsContent: @Composable () -> Unit = {},
    calculatorContent: (@Composable () -> Unit)? = null,
    cameraContent: (@Composable () -> Unit)? = null,
    galleryContent: (@Composable () -> Unit)? = null,
    robloxContent: (@Composable () -> Unit)? = null,
    playStoreContent: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = activeAppId,
        transitionSpec = {
            (fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                scaleIn(
                    initialScale = 0.88f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) +
                slideInVertically { it / 10 })
                .togetherWith(
                    fadeOut() + scaleOut(targetScale = 0.92f)
                )
        },
        label = "app_launch_transition",
        modifier = modifier
    ) { appId ->
        when (appId) {
            VirtualAppId.CHROME -> {
                browserContent()
            }
            VirtualAppId.YOUTUBE -> {
                youtubeContent()
            }
            VirtualAppId.SETTINGS -> {
                settingsContent()
            }
            VirtualAppId.CALCULATOR -> {
                if (calculatorContent != null) {
                    calculatorContent()
                } else {
                    val fallbackVm = androidx.compose.runtime.remember { CalculatorViewModel() }
                    CalculatorScreen(
                        viewModel = fallbackVm,
                        onExitToHome = onMinimizeToHome
                    )
                }
            }
            VirtualAppId.CAMERA -> {
                if (cameraContent != null) {
                    cameraContent()
                } else {
                    val descriptor = AppCatalog.byId(appId)
                    ActiveAppScreenContainer(
                        descriptor = descriptor,
                        state = state,
                        onMinimizeToHome = onMinimizeToHome,
                        onCloseApp = { onCloseApp(appId) },
                        onOpenDrawer = onOpenDrawer
                    )
                }
            }
            VirtualAppId.GALLERY -> {
                if (galleryContent != null) {
                    galleryContent()
                } else {
                    val descriptor = AppCatalog.byId(appId)
                    ActiveAppScreenContainer(
                        descriptor = descriptor,
                        state = state,
                        onMinimizeToHome = onMinimizeToHome,
                        onCloseApp = { onCloseApp(appId) },
                        onOpenDrawer = onOpenDrawer
                    )
                }
            }
            VirtualAppId.ROBLOX -> {
                if (robloxContent != null) {
                    robloxContent()
                } else {
                    val descriptor = AppCatalog.byId(appId)
                    ActiveAppScreenContainer(
                        descriptor = descriptor,
                        state = state,
                        onMinimizeToHome = onMinimizeToHome,
                        onCloseApp = { onCloseApp(appId) },
                        onOpenDrawer = onOpenDrawer
                    )
                }
            }
            VirtualAppId.PLAY_STORE -> {
                if (playStoreContent != null) {
                    playStoreContent()
                } else {
                    val descriptor = AppCatalog.byId(appId)
                    ActiveAppScreenContainer(
                        descriptor = descriptor,
                        state = state,
                        onMinimizeToHome = onMinimizeToHome,
                        onCloseApp = { onCloseApp(appId) },
                        onOpenDrawer = onOpenDrawer
                    )
                }
            }
            null -> Unit
            else -> {
                val descriptor = AppCatalog.byId(appId)
                val resolvedAppsVm = virtualAppsViewModel ?: viewModel()
                ActiveAppScreenContainer(
                    descriptor = descriptor,
                    state = state,
                    appsViewModel = resolvedAppsVm,
                    cameraPhotos = cameraPhotos,
                    onLaunchApp = onLaunchApp,
                    onOpenUrlInChrome = onOpenUrlInChrome,
                    onMinimizeToHome = onMinimizeToHome,
                    onCloseApp = { onCloseApp(appId) },
                    onOpenDrawer = onOpenDrawer
                )
            }
        }
    }
}

@Composable
private fun ActiveAppScreenContainer(
    descriptor: VirtualAppDescriptor,
    state: SmartphoneUiState,
    onMinimizeToHome: () -> Unit,
    onCloseApp: () -> Unit,
    onOpenDrawer: () -> Unit,
    appsViewModel: VirtualAppsViewModel = viewModel(),
    cameraPhotos: List<CameraPhotoEntry> = emptyList(),
    onLaunchApp: (VirtualAppId) -> Unit = {},
    onOpenUrlInChrome: (String) -> Unit = {}
) {
    val appsState by appsViewModel.uiState.collectAsStateWithLifecycle()
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxSize()
            .testTag("launched_app_${descriptor.id.name.lowercase()}")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // App Window Header
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(descriptor.accentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = descriptor.icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column {
                            Text(
                                text = descriptor.name,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = descriptor.category.label,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onMinimizeToHome,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("minimize_app_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Minimize,
                                contentDescription = "Minimize to Home"
                            )
                        }
                        IconButton(
                            onClick = onCloseApp,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("close_app_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close ${descriptor.name}"
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            // Functional Interactive App Body (unbounded height avoided via Box.weight(1f))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (descriptor.id) {
                    VirtualAppId.SEARCH -> SearchAppBody(
                        state = appsState,
                        phoneState = state,
                        viewModel = appsViewModel,
                        onOpenUrlInChrome = onOpenUrlInChrome
                    )
                    VirtualAppId.GMAIL -> GmailAppBody(
                        state = appsState,
                        viewModel = appsViewModel
                    )
                    VirtualAppId.MAPS -> MapsAppBody(
                        onOpenUrlInChrome = onOpenUrlInChrome
                    )
                    VirtualAppId.DRIVE -> DriveAppBody(
                        state = appsState,
                        viewModel = appsViewModel
                    )
                    VirtualAppId.CALENDAR -> CalendarAppBody(
                        state = appsState,
                        viewModel = appsViewModel
                    )
                    VirtualAppId.PHOTOS -> PhotosAppBody(
                        state = appsState,
                        cameraPhotos = cameraPhotos,
                        viewModel = appsViewModel
                    )
                    VirtualAppId.TRANSLATE -> TranslateAppBody(
                        state = appsState,
                        viewModel = appsViewModel,
                        onOpenUrlInChrome = onOpenUrlInChrome
                    )
                    VirtualAppId.PHONE -> PhoneAppBody(
                        state = appsState,
                        viewModel = appsViewModel
                    )
                    VirtualAppId.MESSAGES -> MessagesAppBody(
                        state = appsState,
                        viewModel = appsViewModel
                    )
                    VirtualAppId.CONTACTS -> ContactsAppBody(
                        state = appsState,
                        viewModel = appsViewModel,
                        onLaunchApp = onLaunchApp
                    )
                    VirtualAppId.FILES -> FilesAppBody(
                        state = appsState,
                        viewModel = appsViewModel
                    )
                    VirtualAppId.CLOCK -> ClockAppBody(state = state)
                    VirtualAppId.NOTES -> NotesAppBody(
                        state = appsState,
                        viewModel = appsViewModel
                    )
                    VirtualAppId.DIAGNOSTICS -> DiagnosticsAppBody(state = state)
                    else -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(descriptor.summary, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("launched_app_open_drawer")
                ) {
                    Text("All Apps")
                }
                Button(
                    onClick = onMinimizeToHome,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("launched_app_home")
                ) {
                    Text("Home")
                }
            }
        }
    }
}
