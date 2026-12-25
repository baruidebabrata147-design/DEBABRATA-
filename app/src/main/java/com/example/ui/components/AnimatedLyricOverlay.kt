package com.example.ui.components

import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.data.MediaProcessor
import com.example.model.ContentKind
import com.example.model.LyricAnimation
import com.example.model.MediaKind
import com.example.model.MehfilPresets
import com.example.model.OverlayStyle
import com.example.model.PoetFont
import com.example.model.TextAlignPreset
import com.example.model.TextColorPreset
import com.example.model.TextPositionPreset
import com.example.ui.theme.GlassDark
import com.example.ui.theme.GulabRose
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MonsoonTeal
import com.example.ui.theme.WarmIvory
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun AnimatedLyricCanvas(
    mediaType: String,
    mediaDataBase64: String,
    localVideoPath: String,
    backdropId: String,
    videoDurationMs: Long,
    poemText: String,
    poemCredit: String,
    contentKind: String,
    fontKey: String,
    animationKey: String,
    textColorKey: String,
    overlayStyleKey: String,
    textAlignKey: String,
    textPositionKey: String,
    replayTrigger: Int = 0,
    isPlaying: Boolean = true,
    onTogglePlay: (() -> Unit)? = null,
    onDoubleTapLike: (() -> Unit)? = null,
    compactMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val font = PoetFont.fromKey(fontKey)
    val animation = LyricAnimation.fromKey(animationKey)
    val textColor = TextColorPreset.fromKey(textColorKey).color
    val overlayStyle = OverlayStyle.fromKey(overlayStyleKey)
    val alignPreset = TextAlignPreset.fromKey(textAlignKey)
    val positionPreset = TextPositionPreset.fromKey(textPositionKey)
    val mediaKind = MediaKind.fromKey(mediaType)
    val kind = ContentKind.fromKey(contentKind)

    val decodedBitmap = remember(mediaDataBase64) {
        MediaProcessor.decodeBase64Image(mediaDataBase64)
    }

    val localVideoExists = remember(localVideoPath) {
        localVideoPath.isNotBlank() && File(localVideoPath).exists()
    }

    var showHeartBurst by remember { mutableStateOf(false) }
    val progressAnim = remember { Animatable(0f) }

    val cycleDurationMs = remember(poemText, animation) {
        val lenFactor = (poemText.length * 48).coerceIn(2800, 6200)
        when (animation) {
            LyricAnimation.TYPEWRITER -> lenFactor
            LyricAnimation.FADE_LINES -> (poemText.lines().size * 950).coerceIn(2600, 5400)
            LyricAnimation.WAVE_RISE -> 3400
            LyricAnimation.FLOAT_GLOW -> 3000
            LyricAnimation.CINEMATIC_ZOOM -> 4200
        }
    }

    LaunchedEffect(replayTrigger, poemText, animationKey, isPlaying) {
        progressAnim.snapTo(0f)
        if (isPlaying) {
            progressAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = cycleDurationMs, easing = LinearEasing)
            )
        } else {
            progressAnim.snapTo(1f)
        }
    }

    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(750L)
            showHeartBurst = false
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "poetic_ambient")
    val ambientPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_phase"
    )
    val kenBurnsScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (animation == LyricAnimation.CINEMATIC_ZOOM || mediaKind == MediaKind.VIDEO) 1.12f else 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ken_burns"
    )

    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (compactMode) 14.dp else 20.dp))
            .background(Color(0xFF140C1E))
            .pointerInput(onTogglePlay, onDoubleTapLike) {
                detectTapGestures(
                    onTap = { onTogglePlay?.invoke() },
                    onDoubleTap = {
                        showHeartBurst = true
                        onDoubleTapLike?.invoke()
                    }
                )
            }
    ) {
        // 1. Background Media Layer (Real VideoView, Uploaded Photo/Poster, or Curated Poetic Backdrop)
        if (mediaKind == MediaKind.VIDEO && localVideoExists && !compactMode) {
            LocalVideoPlayer(
                videoPath = localVideoPath,
                isPlaying = isPlaying,
                modifier = Modifier.fillMaxSize()
            )
        } else if (decodedBitmap != null) {
            Image(
                bitmap = decodedBitmap,
                contentDescription = "Post media",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (isPlaying) {
                            scaleX = kenBurnsScale
                            scaleY = kenBurnsScale
                        }
                    }
            )
        } else {
            val backdrop = MehfilPresets.backdropFor(backdropId)
            if (backdrop.drawableRes != null) {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(backdrop.drawableRes)
                } else {
                    null
                }
                AsyncImage(
                    model = backdrop.drawableRes,
                    contentDescription = backdrop.label,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (isPlaying) {
                                scaleX = kenBurnsScale
                                scaleY = kenBurnsScale
                            }
                        }
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = backdrop.gradientColors.ifEmpty {
                                    listOf(Color(0xFF1A0F2E), Color(0xFF421C4C))
                                }
                            )
                        )
                )
            }
        }

        // 2. Atmospheric Scrim for crisp Hindi & Bengali text contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to Color(0x400E0716),
                            0.45f to Color(0x5212091C),
                            1f to Color(0xA80B0612)
                        )
                    )
                )
        )

        // 3. Soft Drifting Golden Stardust Particles
        if (!compactMode) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val seeds = listOf(
                    0.12f to 0.22f, 0.28f to 0.68f, 0.45f to 0.16f,
                    0.67f to 0.78f, 0.82f to 0.28f, 0.89f to 0.56f,
                    0.20f to 0.44f, 0.74f to 0.14f, 0.53f to 0.84f
                )
                seeds.forEachIndexed { idx, (fx, fy) ->
                    val drift = sin(ambientPhase + idx * 0.9f)
                    val x = size.width * fx + drift * 10f
                    val y = size.height * fy - drift * 14f
                    val alpha = (0.20f + 0.32f * ((drift + 1f) / 2f)).coerceIn(0.08f, 0.55f)
                    val radius = (1.6f + (idx % 3) * 1.1f).dp.toPx()
                    drawCircle(
                        color = (if (idx % 2 == 0) MarigoldGold else WarmIvory).copy(alpha = alpha),
                        radius = radius,
                        center = Offset(x, y)
                    )
                }
            }
        }

        // 4. Media / Video Badge (Top Start)
        if (mediaKind == MediaKind.VIDEO && !compactMode) {
            Surface(
                color = GlassDark,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Videocam,
                        contentDescription = "Video",
                        tint = MonsoonTeal,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = formatDuration(videoDurationMs),
                        fontFamily = HindSiliguriFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WarmIvory
                    )
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = MarigoldGold,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        // 5. Lyric Content Positioned by Author Choice
        val verticalAlignment = when (positionPreset) {
            TextPositionPreset.TOP -> Alignment.TopCenter
            TextPositionPreset.CENTER -> Alignment.Center
            TextPositionPreset.BOTTOM -> Alignment.BottomCenter
        }
        val horizontalAlignment = when (alignPreset) {
            TextAlignPreset.START -> Alignment.Start
            TextAlignPreset.CENTER -> Alignment.CenterHorizontally
            TextAlignPreset.END -> Alignment.End
        }

        val floatOffsetY = if (animation == LyricAnimation.FLOAT_GLOW && isPlaying) {
            (sin(ambientPhase) * 7f).dp
        } else 0.dp

        val glowRadius = if (animation == LyricAnimation.FLOAT_GLOW) {
            12f + 8f * ((sin(ambientPhase) + 1f) / 2f)
        } else 10f

        val containerModifier = when (overlayStyle) {
            OverlayStyle.GLOW -> Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compactMode) 10.dp else 20.dp)
            OverlayStyle.GLASS -> Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compactMode) 10.dp else 18.dp)
                .clip(RoundedCornerShape(if (compactMode) 12.dp else 18.dp))
                .background(Color(0x9E140C1E))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(textColor.copy(alpha = 0.55f), Color.White.copy(alpha = 0.14f))
                    ),
                    shape = RoundedCornerShape(if (compactMode) 12.dp else 18.dp)
                )
                .padding(horizontal = if (compactMode) 10.dp else 18.dp, vertical = if (compactMode) 8.dp else 16.dp)
            OverlayStyle.BORDER -> Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compactMode) 10.dp else 22.dp)
                .border(
                    width = 1.2.dp,
                    color = textColor.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(6.dp)
                )
                .padding(horizontal = if (compactMode) 10.dp else 16.dp, vertical = if (compactMode) 8.dp else 14.dp)
            OverlayStyle.CINEMA -> Modifier
                .fillMaxWidth()
                .background(Color(0xCC0D0713))
                .padding(horizontal = if (compactMode) 10.dp else 20.dp, vertical = if (compactMode) 8.dp else 14.dp)
        }

        Box(
            modifier = Modifier
                .align(verticalAlignment)
                .fillMaxWidth()
                .padding(
                    top = if (positionPreset == TextPositionPreset.TOP && mediaKind == MediaKind.VIDEO && !compactMode) 48.dp else if (overlayStyle == OverlayStyle.CINEMA) 0.dp else if (compactMode) 10.dp else 22.dp,
                    bottom = if (overlayStyle == OverlayStyle.CINEMA) 0.dp else if (compactMode) 10.dp else 24.dp
                )
                .graphicsLayer {
                    translationY = floatOffsetY.toPx()
                    if (animation == LyricAnimation.CINEMATIC_ZOOM) {
                        val s = 0.90f + 0.10f * progressAnim.value
                        scaleX = s
                        scaleY = s
                    }
                }
        ) {
            Column(
                modifier = containerModifier,
                horizontalAlignment = horizontalAlignment
            ) {
                val baseFontSize = when {
                    compactMode -> 13.sp
                    poemText.length > 140 -> 17.sp
                    poemText.length > 90 -> 20.sp
                    font == PoetFont.ROZHA_ONE -> 25.sp
                    else -> 22.sp
                }
                val baseLineHeight = (baseFontSize.value * 1.48f).sp
                val lines = poemText.ifBlank { "तेरी यादों की बारिश में\nएक गीत बन जाता हूँ..." }.lines()
                val progress = progressAnim.value

                val textStyle = TextStyle(
                    fontFamily = font.fontFamily,
                    fontSize = baseFontSize,
                    lineHeight = baseLineHeight,
                    color = textColor,
                    textAlign = alignPreset.align,
                    shadow = Shadow(
                        color = if (animation == LyricAnimation.FLOAT_GLOW) {
                            textColor.copy(alpha = 0.55f)
                        } else {
                            Color(0xDD08040C)
                        },
                        offset = Offset(0f, 2f),
                        blurRadius = glowRadius
                    )
                )

                when (animation) {
                    LyricAnimation.TYPEWRITER -> {
                        val fullText = lines.joinToString("\n")
                        val visibleChars = if (compactMode) {
                            fullText.length
                        } else {
                            (fullText.length * progress).toInt().coerceIn(0, fullText.length)
                        }
                        val shown = fullText.take(visibleChars) +
                            if (!compactMode && visibleChars < fullText.length && cursorAlpha > 0.45f) "│" else ""
                        Text(
                            text = shown,
                            style = textStyle,
                            maxLines = if (compactMode) 4 else 12,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    LyricAnimation.FADE_LINES -> {
                        val count = lines.size.coerceAtLeast(1)
                        lines.take(if (compactMode) 4 else 12).forEachIndexed { idx, line ->
                            val start = idx.toFloat() / count.toFloat() * 0.72f
                            val localProgress = if (compactMode) 1f else {
                                ((progress - start) / 0.35f).coerceIn(0f, 1f)
                            }
                            Text(
                                text = line,
                                style = textStyle,
                                maxLines = if (compactMode) 2 else 4,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        alpha = localProgress
                                        translationY = (1f - localProgress) * 18f
                                    }
                            )
                        }
                    }

                    LyricAnimation.WAVE_RISE -> {
                        lines.take(if (compactMode) 4 else 12).forEachIndexed { idx, line ->
                            val wave = if (isPlaying && !compactMode) {
                                sin(ambientPhase + idx * 0.8f) * 6f
                            } else 0f
                            val reveal = if (compactMode) 1f else (progress * 1.4f - idx * 0.12f).coerceIn(0f, 1f)
                            Text(
                                text = line,
                                style = textStyle,
                                maxLines = if (compactMode) 2 else 4,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        alpha = reveal
                                        translationY = wave + (1f - reveal) * 14f
                                    }
                            )
                        }
                    }

                    LyricAnimation.FLOAT_GLOW,
                    LyricAnimation.CINEMATIC_ZOOM -> {
                        Text(
                            text = lines.joinToString("\n"),
                            style = textStyle,
                            maxLines = if (compactMode) 4 else 12,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (compactMode) 1f else (progress * 2.2f).coerceIn(0.25f, 1f))
                        )
                    }
                }

                if (poemCredit.isNotBlank() && !compactMode) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = textColor.copy(alpha = 0.85f),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (kind == ContentKind.LYRIC) poemCredit else "— $poemCredit",
                            fontFamily = HindSiliguriFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = WarmIvory.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 6. Subtle Animated Lyric Timeline Bar along bottom edge
        if (!compactMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(progressAnim.value.coerceIn(0.02f, 1f))
                    .height(2.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(MarigoldGold, GulabRose)
                        )
                    )
            )
        }

        // 7. Double-Tap Heart Burst Animation
        AnimatedVisibility(
            visible = showHeartBurst,
            enter = scaleIn(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ) + fadeIn(),
            exit = scaleOut(targetScale = 1.35f) + fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(CircleShape)
                    .background(Color(0x66140C1E)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = "Liked",
                    tint = GulabRose,
                    modifier = Modifier.size(50.dp)
                )
            }
        }
    }
}

@Composable
private fun LocalVideoPlayer(
    videoPath: String,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

    LaunchedEffect(isPlaying, videoViewRef) {
        val vv = videoViewRef ?: return@LaunchedEffect
        try {
            if (isPlaying && !vv.isPlaying) vv.start()
            else if (!isPlaying && vv.isPlaying) vv.pause()
        } catch (_: Exception) {
        }
    }

    DisposableEffect(videoPath) {
        onDispose {
            try {
                videoViewRef?.stopPlayback()
            } catch (_: Exception) {
            }
        }
    }

    AndroidView(
        factory = { context ->
            VideoView(context).apply {
                setVideoURI(Uri.fromFile(File(videoPath)))
                setOnPreparedListener { mp ->
                    mp.isLooping = true
                    mp.setVolume(0.75f, 0.75f)
                    if (isPlaying) start()
                }
                setOnErrorListener { _, _, _ -> true }
                videoViewRef = this
            }
        },
        modifier = modifier
    )
}
