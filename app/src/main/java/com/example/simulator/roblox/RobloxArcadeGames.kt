package com.example.simulator.roblox

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppIconAmber
import com.example.ui.theme.AppIconBlue
import com.example.ui.theme.AppIconEmerald
import com.example.ui.theme.AppIconIndigo
import com.example.ui.theme.AppIconRed
import com.example.ui.theme.AppIconViolet
import com.example.ui.theme.BezelInnerObsidian
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProEduCyan
import com.example.ui.theme.ProEduSky
import com.example.ui.theme.StatusOnlineGreen
import com.example.ui.theme.StatusWarningAmber
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

private val ObbySkyTop = Color(0xFF0A1228)
private val ObbySkyBottom = Color(0xFF172554)
private val ObbyStudTint = Color(0xFF38BDF8)
private val ObbyPlatformTop = Color(0xFF22D3EE)
private val ObbyPlatformBody = Color(0xFF1E3A5F)
private val ObbySpikeRed = Color(0xFFEF4444)
private val ObbyCoinGold = Color(0xFFFACC15)
private val ObbyAvatarHead = Color(0xFFFDE047)
private val ObbyAvatarTorso = Color(0xFF3B82F6)
private val ObbyAvatarLegs = Color(0xFF10B981)

private data class ObbyPlatform(
    var x: Float,
    val width: Float,
    val surfaceY: Float,
    val hasSpike: Boolean,
    val spikeOffsetRatio: Float = 0.55f,
    var coinOffsetX: Float? = null,
    var coinTaken: Boolean = false
)

@Composable
fun ObbyRunnerGame(
    bestScore: Int,
    onExit: () -> Unit,
    onReportScore: (score: Int, coins: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var score by remember { mutableIntStateOf(0) }
    var coinsRun by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    var isGameOver by remember { mutableStateOf(false) }
    var runSeed by remember { mutableIntStateOf(1) }

    // Normalized coordinate space: width = 1.0f, height = 1.0f
    var playerY by remember { mutableFloatStateOf(0.55f) }
    var playerVy by remember { mutableFloatStateOf(0f) }
    var jumpsUsed by remember { mutableIntStateOf(0) }
    var distanceFloat by remember { mutableFloatStateOf(0f) }
    var reportedCurrentGameOver by remember { mutableStateOf(false) }

    val platforms = remember(runSeed) {
        mutableListOf(
            ObbyPlatform(x = -0.05f, width = 0.62f, surfaceY = 0.72f, hasSpike = false, coinOffsetX = 0.35f),
            ObbyPlatform(x = 0.68f, width = 0.42f, surfaceY = 0.66f, hasSpike = false, coinOffsetX = 0.21f),
            ObbyPlatform(x = 1.22f, width = 0.48f, surfaceY = 0.74f, hasSpike = true, spikeOffsetRatio = 0.58f, coinOffsetX = 0.22f)
        )
    }

    fun restartGame() {
        playerY = 0.50f
        playerVy = 0f
        jumpsUsed = 0
        distanceFloat = 0f
        score = 0
        coinsRun = 0
        isGameOver = false
        isPaused = false
        reportedCurrentGameOver = false
        runSeed++
    }

    fun triggerJump() {
        if (isGameOver) {
            restartGame()
            return
        }
        if (isPaused) return
        if (jumpsUsed < 2) {
            playerVy = if (jumpsUsed == 0) -1.32f else -1.16f
            jumpsUsed++
        }
    }

    LaunchedEffect(isGameOver, isPaused, runSeed) {
        if (isGameOver || isPaused) return@LaunchedEffect
        var lastNanos = 0L
        val rng = Random(runSeed * 97 + 13)
        while (!isGameOver && !isPaused) {
            withFrameNanos { frameNanos ->
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.045f)
                lastNanos = frameNanos

                val speed = (0.44f + (score / 220f)).coerceAtMost(0.92f)
                distanceFloat += speed * dt * 18f
                val distancePoints = distanceFloat.toInt()
                score = distancePoints + coinsRun * 15

                // Update platforms
                platforms.forEach { p ->
                    p.x -= speed * dt
                }
                platforms.removeAll { it.x + it.width < -0.2f }

                // Spawn new platforms cleanly
                while (platforms.isNotEmpty() && (platforms.last().x + platforms.last().width) < 1.55f) {
                    val tail = platforms.last()
                    val gap = 0.12f + rng.nextFloat() * 0.12f
                    val width = 0.34f + rng.nextFloat() * 0.28f
                    val surfaceY = (tail.surfaceY + (rng.nextFloat() - 0.5f) * 0.18f).coerceIn(0.50f, 0.80f)
                    val allowSpike = score > 25 && width > 0.42f && rng.nextFloat() > 0.42f
                    platforms.add(
                        ObbyPlatform(
                            x = tail.x + tail.width + gap,
                            width = width,
                            surfaceY = surfaceY,
                            hasSpike = allowSpike,
                            spikeOffsetRatio = 0.52f + rng.nextFloat() * 0.16f,
                            coinOffsetX = if (rng.nextFloat() > 0.25f) width * (0.28f + rng.nextFloat() * 0.42f) else null
                        )
                    )
                }

                // Player physics (player centered at x = 0.22f, height = 0.11f)
                val playerX = 0.22f
                val playerHalfW = 0.032f
                val playerH = 0.11f
                val prevBottom = playerY + playerH

                playerVy += 3.35f * dt
                playerY += playerVy * dt
                val newBottom = playerY + playerH

                // Platform landing collision
                for (p in platforms) {
                    val horizontallyOver = (playerX + playerHalfW) > p.x && (playerX - playerHalfW) < (p.x + p.width)
                    if (horizontallyOver && playerVy >= 0f && prevBottom <= p.surfaceY + 0.03f && newBottom >= p.surfaceY) {
                        playerY = p.surfaceY - playerH
                        playerVy = 0f
                        jumpsUsed = 0
                    }

                    // Coin collection
                    val coinXOff = p.coinOffsetX
                    if (coinXOff != null && !p.coinTaken) {
                        val cx = p.x + coinXOff
                        val cy = p.surfaceY - 0.10f
                        val dx = abs(playerX - cx)
                        val dy = abs((playerY + playerH * 0.5f) - cy)
                        if (dx < 0.065f && dy < 0.085f) {
                            p.coinTaken = true
                            coinsRun++
                        }
                    }

                    // Spike collision
                    if (p.hasSpike) {
                        val spikeX = p.x + p.width * p.spikeOffsetRatio
                        val spikeLeft = spikeX - 0.025f
                        val spikeRight = spikeX + 0.025f
                        val spikeTop = p.surfaceY - 0.06f
                        if ((playerX + playerHalfW * 0.75f) > spikeLeft &&
                            (playerX - playerHalfW * 0.75f) < spikeRight &&
                            newBottom > spikeTop + 0.01f &&
                            playerY < p.surfaceY
                        ) {
                            isGameOver = true
                        }
                    }
                }

                // Fall off stage
                if (playerY > 1.04f) {
                    isGameOver = true
                }
            }
        }
    }

    LaunchedEffect(isGameOver) {
        if (isGameOver && !reportedCurrentGameOver) {
            reportedCurrentGameOver = true
            onReportScore(score, coinsRun)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        GameHeaderBar(
            title = ArcadeGameId.OBBY_RUNNER.title,
            statLabel = "Score $score  •  Best ${maxOf(bestScore, score)}",
            onBack = onExit,
            trailingAction = {
                IconButton(
                    onClick = { isPaused = !isPaused },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("obby_pause_button")
                ) {
                    Icon(
                        imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (isPaused) "Resume Obby" else "Pause Obby"
                    )
                }
            }
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .pointerInput(isGameOver, isPaused) {
                    detectTapGestures { triggerJump() }
                }
                .testTag("obby_canvas")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Sky gradient backdrop
                drawRect(
                    brush = Brush.verticalGradient(colors = listOf(ObbySkyTop, ObbySkyBottom)),
                    size = size
                )

                // Parallax stud grid lines
                val gridStep = w / 8f
                val gridShift = (distanceFloat * 14f) % gridStep
                for (i in 0..9) {
                    val gx = i * gridStep - gridShift
                    drawLine(
                        color = ObbyStudTint.copy(alpha = 0.08f),
                        start = Offset(gx, 0f),
                        end = Offset(gx, h),
                        strokeWidth = 2f
                    )
                }
                for (r in 1..6) {
                    val gy = h * (r / 7f)
                    drawLine(
                        color = ObbyStudTint.copy(alpha = 0.07f),
                        start = Offset(0f, gy),
                        end = Offset(w, gy),
                        strokeWidth = 2f
                    )
                }

                // Draw platforms, coins, and spikes
                platforms.forEach { p ->
                    val px = p.x * w
                    val pw = p.width * w
                    val py = p.surfaceY * h

                    // Block body
                    drawRoundRect(
                        color = ObbyPlatformBody,
                        topLeft = Offset(px, py),
                        size = Size(pw, h - py + 12f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    // Neon stud top cap
                    drawRoundRect(
                        color = ObbyPlatformTop,
                        topLeft = Offset(px, py),
                        size = Size(pw, 10f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )

                    // Stud nubs across platform top
                    val studWidth = 14f
                    val studCount = (pw / 28f).toInt().coerceAtLeast(1)
                    for (s in 0 until studCount) {
                        val sx = px + 8f + s * 28f
                        if (sx + studWidth < px + pw - 4f) {
                            drawRect(
                                color = ObbyPlatformTop.copy(alpha = 0.85f),
                                topLeft = Offset(sx, py - 4f),
                                size = Size(studWidth, 4f)
                            )
                        }
                    }

                    // Gold Stud Coin
                    val coinXOff = p.coinOffsetX
                    if (coinXOff != null && !p.coinTaken) {
                        val cx = (p.x + coinXOff) * w
                        val cy = (p.surfaceY - 0.10f) * h
                        val r = (w * 0.025f).coerceIn(10f, 18f)
                        drawCircle(
                            color = ObbyCoinGold.copy(alpha = 0.25f),
                            radius = r * 1.45f,
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = ObbyCoinGold,
                            radius = r,
                            center = Offset(cx, cy)
                        )
                    }

                    // Laser Spike Hazard
                    if (p.hasSpike) {
                        val sx = (p.x + p.width * p.spikeOffsetRatio) * w
                        val sw = w * 0.042f
                        val sh = h * 0.065f
                        val spikePath = Path().apply {
                            moveTo(sx - sw / 2f, py)
                            lineTo(sx, py - sh)
                            lineTo(sx + sw / 2f, py)
                            close()
                        }
                        drawPath(path = spikePath, color = ObbySpikeRed)
                    }
                }

                // Draw Blocky Roblox-inspired Character
                val charCenterX = 0.22f * w
                val charTopY = playerY * h
                val charH = 0.11f * h
                val charW = (charH * 0.62f).coerceAtLeast(24f)
                val left = charCenterX - charW / 2f

                // Head
                drawRoundRect(
                    color = ObbyAvatarHead,
                    topLeft = Offset(left + charW * 0.16f, charTopY),
                    size = Size(charW * 0.68f, charH * 0.32f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Torso
                drawRoundRect(
                    color = ObbyAvatarTorso,
                    topLeft = Offset(left, charTopY + charH * 0.34f),
                    size = Size(charW, charH * 0.38f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
                // Legs
                val legW = charW * 0.42f
                drawRoundRect(
                    color = ObbyAvatarLegs,
                    topLeft = Offset(left + charW * 0.04f, charTopY + charH * 0.74f),
                    size = Size(legW, charH * 0.26f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = ObbyAvatarLegs,
                    topLeft = Offset(left + charW * 0.54f, charTopY + charH * 0.74f),
                    size = Size(legW, charH * 0.26f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }

            // HUD Overlay (Coins + Double Jump Indicator)
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = BezelInnerObsidian.copy(alpha = 0.76f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Studs: $coinsRun",
                        color = ObbyCoinGold,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                Surface(
                    color = BezelInnerObsidian.copy(alpha = 0.76f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Tap to Jump (2x)",
                        color = Color.White,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (isGameOver || isPaused) {
                Surface(
                    color = BezelInnerObsidian.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, ProEduSky.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isGameOver) "Wipeout!" else "Paused",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Score: $score  •  Studs: $coinsRun",
                            fontFamily = JetBrainsMonoFontFamily,
                            color = ProEduCyan,
                            fontSize = 13.sp
                        )
                        Button(
                            onClick = { if (isGameOver) restartGame() else isPaused = false },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("obby_restart_button")
                        ) {
                            Icon(
                                imageVector = if (isGameOver) Icons.Rounded.Refresh else Icons.Rounded.PlayArrow,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(if (isGameOver) "Play Again" else "Resume")
                        }
                    }
                }
            }
        }

        Button(
            onClick = { triggerJump() },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .testTag("obby_jump_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Rounded.Bolt, contentDescription = null)
            Spacer(modifier = Modifier.size(8.dp))
            Text(if (isGameOver) "Restart Obby" else "JUMP / DOUBLE JUMP")
        }
    }
}

@Composable
fun BrickTycoonGame(
    tycoon: TycoonState,
    onExit: () -> Unit,
    onTapMine: () -> Unit,
    onUpgradeTap: () -> Unit,
    onBuyDropper: () -> Unit,
    onBuyConveyor: () -> Unit,
    onBuyReactor: () -> Unit,
    onRebirth: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1.0f,
        animationSpec = spring(),
        label = "tycoon_tap_scale"
    )

    LaunchedEffect(pressed) {
        if (pressed) {
            delay(90L)
            pressed = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        GameHeaderBar(
            title = ArcadeGameId.BRICK_TYCOON.title,
            statLabel = "Rebirths ${tycoon.rebirths} (${tycoon.rebirthMultiplier()}x)",
            onBack = onExit
        )

        // Vault Balance Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${RobloxFormatters.formatCompact(tycoon.bricks)} Bricks",
                        style = MaterialTheme.typography.headlineSmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("tycoon_bricks_text")
                    )
                    Text(
                        text = "+${RobloxFormatters.formatCompact(tycoon.bricksPerSecond())}/sec passive  •  +${RobloxFormatters.formatCompact(tycoon.bricksPerTap())}/tap",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "${tycoon.rebirthMultiplier()}x",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Tactile Brick Forge Button
        Button(
            onClick = {
                pressed = true
                onTapMine()
            },
            shape = RoundedCornerShape(22.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AppIconIndigo),
            modifier = Modifier
                .fillMaxWidth()
                .scale(scale)
                .defaultMinSize(minHeight = 72.dp)
                .testTag("tycoon_mine_button")
        ) {
            Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.size(26.dp))
            Spacer(modifier = Modifier.size(10.dp))
            Column {
                Text(
                    text = "FORGE BRICKS (+${RobloxFormatters.formatCompact(tycoon.bricksPerTap())})",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
                )
                Text(
                    text = "Tap repeatedly to fund factory automation",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.82f)
                )
            }
        }

        // Factory Upgrades
        TycoonUpgradeRow(
            icon = Icons.Rounded.Construction,
            accent = AppIconBlue,
            title = "Tap Pickaxe Lv.${tycoon.tapLevel}",
            subtitle = "Boosts manual forge gain per tap",
            cost = tycoon.tapUpgradeCost(),
            affordable = tycoon.bricks >= tycoon.tapUpgradeCost(),
            onBuy = onUpgradeTap,
            testTagName = "tycoon_buy_tap"
        )

        TycoonUpgradeRow(
            icon = Icons.Rounded.Factory,
            accent = AppIconEmerald,
            title = "Auto Dropper (${tycoon.dropperCount})",
            subtitle = "+${2L * tycoon.rebirthMultiplier()} bricks/sec each",
            cost = tycoon.dropperCost(),
            affordable = tycoon.bricks >= tycoon.dropperCost(),
            onBuy = onBuyDropper,
            testTagName = "tycoon_buy_dropper"
        )

        TycoonUpgradeRow(
            icon = Icons.Rounded.PrecisionManufacturing,
            accent = AppIconAmber,
            title = "Turbo Conveyor (${tycoon.conveyorCount})",
            subtitle = "+${12L * tycoon.rebirthMultiplier()} bricks/sec each",
            cost = tycoon.conveyorCost(),
            affordable = tycoon.bricks >= tycoon.conveyorCost(),
            onBuy = onBuyConveyor,
            testTagName = "tycoon_buy_conveyor"
        )

        TycoonUpgradeRow(
            icon = Icons.Rounded.TrendingUp,
            accent = AppIconViolet,
            title = "Quantum Reactor (${tycoon.reactorCount})",
            subtitle = "+${60L * tycoon.rebirthMultiplier()} bricks/sec each",
            cost = tycoon.reactorCost(),
            affordable = tycoon.bricks >= tycoon.reactorCost(),
            onBuy = onBuyReactor,
            testTagName = "tycoon_buy_reactor"
        )

        // Rebirth Prestige Card
        val threshold = tycoon.rebirthThreshold()
        val progress = (tycoon.bricks.toFloat() / threshold.toFloat()).coerceIn(0f, 1f)
        Card(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, StatusWarningAmber.copy(alpha = 0.45f)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = StatusWarningAmber)
                        Text("Rebirth Prestige", style = MaterialTheme.typography.titleSmall)
                    }
                    Text(
                        text = "${RobloxFormatters.formatCompact(tycoon.bricks)} / ${RobloxFormatters.formatCompact(threshold)}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                )
                FilledTonalButton(
                    onClick = onRebirth,
                    enabled = tycoon.canRebirth(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("tycoon_rebirth_button")
                ) {
                    Text(
                        if (tycoon.canRebirth()) {
                            "Rebirth Now -> Unlock ${tycoon.rebirths + 2}x Multiplier"
                        } else {
                            "Reach ${RobloxFormatters.formatCompact(threshold)} Bricks to Rebirth"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TycoonUpgradeRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    cost: Long,
    affordable: Boolean,
    onBuy: () -> Unit,
    testTagName: String
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (affordable) accent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(
                onClick = onBuy,
                enabled = affordable,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag(testTagName)
            ) {
                Text(
                    text = RobloxFormatters.formatCompact(cost),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp
                )
            }
        }
    }
}

private enum class ArenaTileColor(val label: String, val swatch: Color) {
    CYAN("Cyan", ProEduCyan),
    CRIMSON("Crimson", AppIconRed),
    EMERALD("Emerald", StatusOnlineGreen),
    GOLD("Gold", StatusWarningAmber)
}

@Composable
fun ColorBlockSurvivorGame(
    bestRound: Int,
    onExit: () -> Unit,
    onReportBestRound: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var round by remember { mutableIntStateOf(1) }
    var playerTileIndex by remember { mutableIntStateOf(5) }
    var targetColor by remember { mutableStateOf(ArenaTileColor.CYAN) }
    var tileColors by remember { mutableStateOf(generateArenaBoard(round = 1, safeColor = ArenaTileColor.CYAN)) }
    var floorDropped by remember { mutableStateOf(false) }
    var isEliminated by remember { mutableStateOf(false) }
    var countdownFraction by remember { mutableFloatStateOf(1f) }
    var restartSeed by remember { mutableIntStateOf(1) }

    fun restart() {
        round = 1
        playerTileIndex = 5
        val initialTarget = ArenaTileColor.entries.random()
        targetColor = initialTarget
        tileColors = generateArenaBoard(round = 1, safeColor = initialTarget)
        floorDropped = false
        isEliminated = false
        countdownFraction = 1f
        restartSeed++
    }

    LaunchedEffect(round, isEliminated, restartSeed) {
        if (isEliminated) return@LaunchedEffect
        val roundDurationMs = (3600L - (round - 1) * 190L).coerceAtLeast(1400L)
        val stepMs = 40L
        var elapsed = 0L
        floorDropped = false

        while (elapsed < roundDurationMs && !isEliminated) {
            delay(stepMs)
            elapsed += stepMs
            countdownFraction = (1f - elapsed.toFloat() / roundDurationMs.toFloat()).coerceIn(0f, 1f)
        }

        if (!isEliminated) {
            floorDropped = true
            delay(650L)
            val landedColor = tileColors.getOrNull(playerTileIndex)
            if (landedColor == targetColor) {
                val nextRound = round + 1
                onReportBestRound(round)
                val nextTarget = ArenaTileColor.entries.random()
                round = nextRound
                targetColor = nextTarget
                tileColors = generateArenaBoard(round = nextRound, safeColor = nextTarget)
                floorDropped = false
                countdownFraction = 1f
            } else {
                onReportBestRound((round - 1).coerceAtLeast(0))
                isEliminated = true
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        GameHeaderBar(
            title = ArcadeGameId.TILE_SURVIVOR.title,
            statLabel = "Round $round  •  Best ${maxOf(bestRound, round - 1)}",
            onBack = onExit
        )

        // Target Prompt & Countdown Bar
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(targetColor.swatch)
                        )
                        Text(
                            text = if (floorDropped) "Floor Dropping!" else "Stand on ${targetColor.label}",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = if (isEliminated) "OUT" else "R$round",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                LinearProgressIndicator(
                    progress = { countdownFraction },
                    color = targetColor.swatch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                )
            }
        }

        // 4x4 Interactive Tile Arena
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) {
                for (row in 0 until 4) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        for (col in 0 until 4) {
                            val idx = row * 4 + col
                            val tileColor = tileColors[idx]
                            val isSafe = tileColor == targetColor
                            val isVisibleTile = !floorDropped || isSafe
                            val isPlayerHere = playerTileIndex == idx

                            Surface(
                                color = if (isVisibleTile) {
                                    tileColor.swatch.copy(alpha = if (isPlayerHere) 1f else 0.78f)
                                } else {
                                    BezelInnerObsidian.copy(alpha = 0.35f)
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = if (isPlayerHere) {
                                    BorderStroke(3.dp, Color.White)
                                } else {
                                    BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clickable(enabled = !floorDropped && !isEliminated) {
                                        playerTileIndex = idx
                                    }
                                    .testTag("survivor_tile_$idx")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isPlayerHere && isVisibleTile) {
                                        Surface(
                                            color = BezelInnerObsidian.copy(alpha = 0.75f),
                                            shape = CircleShape
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.GridView,
                                                contentDescription = "Your Avatar Tile",
                                                tint = Color.White,
                                                modifier = Modifier
                                                    .padding(8.dp)
                                                    .size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isEliminated) {
                Surface(
                    color = BezelInnerObsidian.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, AppIconRed.copy(alpha = 0.6f)),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Eliminated on Round $round", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(
                            text = "Best Streak: ${maxOf(bestRound, round - 1)} rounds",
                            fontFamily = JetBrainsMonoFontFamily,
                            color = ProEduCyan,
                            fontSize = 13.sp
                        )
                        Button(
                            onClick = { restart() },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("survivor_restart_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Play Again")
                        }
                    }
                }
            }
        }

        if (!isEliminated) {
            OutlinedButton(
                onClick = { restart() },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Reset Arena")
            }
        }
    }
}

private fun generateArenaBoard(round: Int, safeColor: ArenaTileColor): List<ArenaTileColor> {
    val all = ArenaTileColor.entries
    val board = MutableList(16) { all.random() }
    val safeTargetCount = (6 - (round / 3)).coerceIn(2, 6)
    val guaranteedIndices = (0 until 16).shuffled().take(safeTargetCount)
    guaranteedIndices.forEach { idx ->
        board[idx] = safeColor
    }
    return board
}

@Composable
private fun GameHeaderBar(
    title: String,
    statLabel: String,
    onBack: () -> Unit,
    trailingAction: @Composable (() -> Unit)? = null
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("arcade_game_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Roblox Arcade"
                    )
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = statLabel,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailingAction != null) {
                trailingAction()
            }
        }
    }
}
