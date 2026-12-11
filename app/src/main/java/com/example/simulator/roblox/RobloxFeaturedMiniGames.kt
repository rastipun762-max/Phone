package com.example.simulator.roblox

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppIconAmber
import com.example.ui.theme.AppIconBlue
import com.example.ui.theme.AppIconEmerald
import com.example.ui.theme.AppIconRed
import com.example.ui.theme.AppIconViolet
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProEduCyan
import com.example.ui.theme.StatusOnlineGreen
import kotlin.math.abs
import kotlin.random.Random

private data class TowerPlatform(
    val id: Int,
    var xCenterNorm: Float, // 0f..1f
    val widthNorm: Float,
    val worldY: Float, // higher is greater positive value
    val isBouncePad: Boolean = false,
    val isMoving: Boolean = false,
    var moveDir: Float = 1f,
    val hasStar: Boolean = false,
    var starTaken: Boolean = false
)

@Composable
fun NeonTowerClimberGame(
    bestHeightMeters: Int,
    onExit: () -> Unit,
    onReportBestHeight: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var playerX by remember { mutableFloatStateOf(0.5f) }
    var playerY by remember { mutableFloatStateOf(0.08f) } // world units, 1.0f = ~12m
    var playerVy by remember { mutableFloatStateOf(1.15f) }
    var moveInput by remember { mutableIntStateOf(0) } // -1 left, 0 idle, 1 right
    var cameraBaseY by remember { mutableFloatStateOf(0f) }
    var currentHeightMeters by remember { mutableIntStateOf(0) }
    var starsCollected by remember { mutableIntStateOf(0) }
    var localBest by remember { mutableIntStateOf(bestHeightMeters) }
    var isPaused by remember { mutableStateOf(false) }
    var isGameOver by remember { mutableStateOf(false) }
    var runSeed by remember { mutableIntStateOf(1) }

    val platforms = remember(runSeed) {
        val list = mutableListOf<TowerPlatform>()
        // Wide safe base floor
        list += TowerPlatform(
            id = 0,
            xCenterNorm = 0.5f,
            widthNorm = 0.78f,
            worldY = 0.04f,
            isBouncePad = false
        )
        var y = 0.22f
        for (i in 1..120) {
            val width = (0.34f - (i * 0.0012f)).coerceIn(0.20f, 0.34f)
            val x = Random.nextFloat() * (0.86f - width) + width * 0.5f + 0.07f
            list += TowerPlatform(
                id = i,
                xCenterNorm = x.coerceIn(0.16f, 0.84f),
                widthNorm = width,
                worldY = y,
                isBouncePad = (i % 7 == 0),
                isMoving = (i > 4 && i % 4 == 0),
                moveDir = if (i % 2 == 0) 1f else -1f,
                hasStar = (i % 3 == 0)
            )
            y += 0.165f + Random.nextFloat() * 0.045f
        }
        list
    }

    fun resetTower() {
        playerX = 0.5f
        playerY = 0.08f
        playerVy = 1.18f
        moveInput = 0
        cameraBaseY = 0f
        currentHeightMeters = 0
        starsCollected = 0
        isPaused = false
        isGameOver = false
        runSeed++
    }

    LaunchedEffect(runSeed, isPaused, isGameOver) {
        var lastNanos = 0L
        while (!isPaused && !isGameOver) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.045f)

                    // Move dynamic platforms
                    for (plat in platforms) {
                        if (plat.isMoving) {
                            plat.xCenterNorm += plat.moveDir * 0.26f * dt
                            val minC = plat.widthNorm * 0.5f + 0.05f
                            val maxC = 0.95f - plat.widthNorm * 0.5f
                            if (plat.xCenterNorm < minC) {
                                plat.xCenterNorm = minC
                                plat.moveDir = 1f
                            } else if (plat.xCenterNorm > maxC) {
                                plat.xCenterNorm = maxC
                                plat.moveDir = -1f
                            }
                        }
                    }

                    // Horizontal wrap steering
                    if (moveInput != 0) {
                        playerX += moveInput * 0.78f * dt
                        if (playerX < 0.04f) playerX = 0.96f
                        if (playerX > 0.96f) playerX = 0.04f
                    }

                    val prevY = playerY
                    playerVy -= 2.35f * dt
                    playerY += playerVy * dt

                    // Platform landing check while falling
                    if (playerVy < 0f) {
                        for (plat in platforms) {
                            val withinX = abs(playerX - plat.xCenterNorm) <= (plat.widthNorm * 0.5f + 0.045f)
                            val crossedTop = prevY >= plat.worldY && playerY <= plat.worldY + 0.025f
                            if (withinX && crossedTop) {
                                playerY = plat.worldY
                                playerVy = if (plat.isBouncePad) 1.72f else 1.18f
                                break
                            }
                        }
                    }

                    // Star collection
                    for (plat in platforms) {
                        if (plat.hasStar && !plat.starTaken) {
                            val dx = abs(playerX - plat.xCenterNorm)
                            val dy = abs(playerY - (plat.worldY + 0.07f))
                            if (dx < 0.09f && dy < 0.09f) {
                                plat.starTaken = true
                                starsCollected++
                            }
                        }
                    }

                    // Camera climbs smoothly with peak player height
                    val targetCam = (playerY - 0.36f).coerceAtLeast(cameraBaseY)
                    cameraBaseY = targetCam

                    val heightMeters = (cameraBaseY * 18f + starsCollected * 3).toInt().coerceAtLeast(0)
                    if (heightMeters > currentHeightMeters) {
                        currentHeightMeters = heightMeters
                        if (heightMeters > localBest) {
                            localBest = heightMeters
                            onReportBestHeight(heightMeters)
                        }
                    }

                    // Fell below tower camera floor
                    if (playerY < cameraBaseY - 0.14f) {
                        isGameOver = true
                        onReportBestHeight(currentHeightMeters)
                    }
                }
                lastNanos = nanos
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
            .testTag("neon_tower_game"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top HUD
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onExit,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("arcade_game_back_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Roblox Catalog")
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Tower of Neon Climber", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "Height: ${currentHeightMeters}m  •  Best: ${localBest}m  •  ★ $starsCollected",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = ProEduCyan
                )
            }

            IconButton(
                onClick = { isPaused = !isPaused },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("tower_pause_button")
            ) {
                Icon(
                    imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    contentDescription = if (isPaused) "Resume climb" else "Pause climb"
                )
            }
        }

        // Playable Tower Canvas
        Card(
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, AppIconViolet.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF0A0D26), Color(0xFF1A1446), Color(0xFF2E1065))
                        )
                    )
                    .pointerInput(runSeed) {
                        detectTapGestures { offset ->
                            if (!isPaused && !isGameOver) {
                                moveInput = if (offset.x < size.width * 0.5f) -1 else 1
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Neon grid backdrop
                    val gridStep = h / 6f
                    val scrollOffset = ((cameraBaseY * h) % gridStep)
                    var gy = scrollOffset
                    while (gy < h) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.06f),
                            start = Offset(0f, gy),
                            end = Offset(w, gy),
                            strokeWidth = 1.5f
                        )
                        gy += gridStep
                    }

                    // Render visible platforms
                    for (plat in platforms) {
                        val relY = plat.worldY - cameraBaseY
                        if (relY < -0.15f || relY > 1.15f) continue
                        val screenY = h * (1f - relY)
                        val platW = plat.widthNorm * w
                        val platLeft = (plat.xCenterNorm * w) - platW * 0.5f
                        val platColor = when {
                            plat.id == 0 -> AppIconBlue
                            plat.isBouncePad -> ProEduCyan
                            plat.isMoving -> AppIconEmerald
                            else -> AppIconViolet
                        }

                        drawRoundRect(
                            color = platColor,
                            topLeft = Offset(platLeft, screenY),
                            size = Size(platW, 18f),
                            cornerRadius = CornerRadius(9f, 9f)
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.45f),
                            topLeft = Offset(platLeft + 4f, screenY + 2f),
                            size = Size((platW - 8f).coerceAtLeast(4f), 4f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )

                        if (plat.hasStar && !plat.starTaken) {
                            drawCircle(
                                color = AppIconAmber,
                                radius = 10f,
                                center = Offset(plat.xCenterNorm * w, screenY - 18f)
                            )
                        }
                    }

                    // Blocky Avatar
                    val px = playerX * w
                    val pRelY = playerY - cameraBaseY
                    val py = h * (1f - pRelY)
                    // Legs
                    drawRoundRect(
                        color = Color(0xFF0F172A),
                        topLeft = Offset(px - 11f, py - 18f),
                        size = Size(22f, 18f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // Torso
                    drawRoundRect(
                        color = AppIconViolet,
                        topLeft = Offset(px - 14f, py - 38f),
                        size = Size(28f, 22f),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                    // Head
                    drawRoundRect(
                        color = Color(0xFFFDE047),
                        topLeft = Offset(px - 10f, py - 54f),
                        size = Size(20f, 16f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }

                // Height Checkpoint Pill
                Surface(
                    color = Color.Black.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "${currentHeightMeters}m",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = StatusOnlineGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                if (isPaused && !isGameOver) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Button(
                            onClick = { isPaused = false },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Resume Climb")
                        }
                    }
                }

                if (isGameOver) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.72f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Tower Run Complete!", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Climbed ${currentHeightMeters}m • Best ${localBest}m",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    color = ProEduCyan
                                )
                                Button(
                                    onClick = ::resetTower,
                                    colors = ButtonDefaults.buttonColors(containerColor = AppIconViolet),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("tower_restart_button")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("Climb Again")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tactile Left / Boost / Right Controls (>= 48dp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilledTonalButton(
                onClick = { moveInput = -1 },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("tower_left_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Move Left")
                Text("Left")
            }

            OutlinedButton(
                onClick = { moveInput = 0 },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(0.8f)
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("tower_center_button")
            ) {
                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Hold Center")
                Text("Hold")
            }

            FilledTonalButton(
                onClick = { moveInput = 1 },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("tower_right_button")
            ) {
                Text("Right")
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Move Right")
            }
        }
    }
}
