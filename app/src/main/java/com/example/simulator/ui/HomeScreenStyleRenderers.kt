package com.example.simulator.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.simulator.model.HomeIconPack
import com.example.simulator.model.HomeIconSize
import com.example.simulator.model.VirtualAppDescriptor
import com.example.simulator.settings.WallpaperOption
import com.example.ui.theme.AppIconRed
import com.example.ui.theme.BezelInnerObsidian
import com.example.ui.theme.ObsidianWallpaperBottom
import com.example.ui.theme.ObsidianWallpaperMid
import com.example.ui.theme.ObsidianWallpaperTop

fun computeHomeGridIconSize(columns: Int, iconSize: HomeIconSize): Dp {
    val base = when (columns) {
        3 -> 54f
        5 -> 42f
        else -> 48f
    }
    return (base * iconSize.scaleFactor).coerceIn(36f, 60f).dp
}

fun iconShapeForPack(iconPack: HomeIconPack, size: Dp): Shape = when (iconPack) {
    HomeIconPack.CIRCLE_PIXEL,
    HomeIconPack.MATERIAL_MONET -> CircleShape
    HomeIconPack.NEON_DARK -> RoundedCornerShape(size * 0.24f)
    HomeIconPack.MINIMAL_OUTLINE -> RoundedCornerShape(size * 0.30f)
    HomeIconPack.CLASSIC_SQUIRCLE,
    HomeIconPack.GLASS_FROST -> RoundedCornerShape(size * 0.33f)
}

@Composable
fun WallpaperBackgroundLayer(
    option: WallpaperOption,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val drawable = option.drawableRes
    if (drawable != null) {
        Image(
            painter = painterResource(id = drawable),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        val stops = option.gradientColors.ifEmpty {
            listOf(ObsidianWallpaperTop, ObsidianWallpaperMid, ObsidianWallpaperBottom)
        }
        Box(
            modifier = modifier.background(
                Brush.linearGradient(colors = stops)
            )
        )
    }
}

@Composable
fun StyledAppIconSurface(
    app: VirtualAppDescriptor,
    iconPack: HomeIconPack,
    iconSize: Dp,
    isDarkDisplay: Boolean,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    isEditMode: Boolean = false,
    isDeleteHighlight: Boolean = false
) {
    val shape = iconShapeForPack(iconPack, iconSize)
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer

    val borderStroke = when {
        isDeleteHighlight -> BorderStroke(1.5.dp, AppIconRed)
        isSelected -> BorderStroke(2.dp, primaryColor)
        iconPack == HomeIconPack.NEON_DARK -> BorderStroke(1.5.dp, app.accentColor.copy(alpha = 0.9f))
        iconPack == HomeIconPack.GLASS_FROST -> BorderStroke(1.25.dp, app.accentColor.copy(alpha = 0.65f))
        iconPack == HomeIconPack.MINIMAL_OUTLINE -> BorderStroke(
            1.4.dp,
            if (isDarkDisplay) Color.White.copy(alpha = 0.72f) else BezelInnerObsidian.copy(alpha = 0.72f)
        )
        isEditMode -> BorderStroke(1.25.dp, Color.White.copy(alpha = 0.55f))
        else -> BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
    }

    val backgroundBrush: Brush = when (iconPack) {
        HomeIconPack.CLASSIC_SQUIRCLE,
        HomeIconPack.CIRCLE_PIXEL -> Brush.linearGradient(
            colors = listOf(app.accentColor, app.accentColor.copy(alpha = 0.76f))
        )
        HomeIconPack.MATERIAL_MONET -> Brush.linearGradient(
            colors = listOf(primaryContainer, primaryContainer.copy(alpha = 0.85f))
        )
        HomeIconPack.GLASS_FROST -> Brush.linearGradient(
            colors = if (isDarkDisplay) {
                listOf(Color.White.copy(alpha = 0.20f), app.accentColor.copy(alpha = 0.16f))
            } else {
                listOf(Color.White.copy(alpha = 0.78f), app.accentColor.copy(alpha = 0.18f))
            }
        )
        HomeIconPack.NEON_DARK -> Brush.linearGradient(
            colors = listOf(Color(0xFF090D16), Color(0xFF141B2D))
        )
        HomeIconPack.MINIMAL_OUTLINE -> Brush.linearGradient(
            colors = if (isDarkDisplay) {
                listOf(Color(0xFF111827).copy(alpha = 0.84f), Color(0xFF1F2937).copy(alpha = 0.78f))
            } else {
                listOf(Color.White.copy(alpha = 0.90f), Color(0xFFF1F5F9).copy(alpha = 0.88f))
            }
        )
    }

    val glyphTint: Color = when (iconPack) {
        HomeIconPack.CLASSIC_SQUIRCLE,
        HomeIconPack.CIRCLE_PIXEL -> Color.White
        HomeIconPack.MATERIAL_MONET -> onPrimaryContainer
        HomeIconPack.GLASS_FROST,
        HomeIconPack.NEON_DARK -> app.accentColor
        HomeIconPack.MINIMAL_OUTLINE -> if (isDarkDisplay) Color.White else BezelInnerObsidian
    }

    Surface(
        shape = shape,
        border = borderStroke,
        color = Color.Transparent,
        tonalElevation = if (iconPack == HomeIconPack.GLASS_FROST) 0.dp else 3.dp,
        modifier = modifier.size(iconSize)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = app.icon,
                contentDescription = app.name,
                tint = glyphTint,
                modifier = Modifier.size(iconSize * 0.52f)
            )
        }
    }
}
