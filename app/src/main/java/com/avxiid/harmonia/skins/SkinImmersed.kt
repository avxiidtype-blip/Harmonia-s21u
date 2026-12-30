package com.avxiid.harmonia.skins

import android.graphics.Bitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avxiid.harmonia.AppLang
import com.avxiid.harmonia.AudioTrack
import com.avxiid.harmonia.HarmoniaMediaScanner
import com.avxiid.harmonia.tr

val ImmersedAccent = Color(0xFFFA2D48)

@Composable
private fun ImmersedCapsuleBar(
    fraction: Float,
    onFractionChange: (Float) -> Unit,
    onChangeFinished: (Float) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var dragging by remember { mutableStateOf(false) }
    var dragFrac by remember { mutableFloatStateOf(fraction) }
    val shown = (if (dragging) dragFrac else fraction).coerceIn(0f, 1f)
    val trackHeight by animateDpAsState(
        targetValue = if (dragging) 10.dp else 6.dp,
        animationSpec = tween(160, easing = FastOutSlowInEasing),
        label = "immersed_bar_h"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(26.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val f = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onFractionChange(f)
                    onChangeFinished(f)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        dragging = true
                        dragFrac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        onFractionChange(dragFrac)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        dragFrac = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        onFractionChange(dragFrac)
                    },
                    onDragEnd = {
                        dragging = false
                        onChangeFinished(dragFrac)
                    },
                    onDragCancel = { dragging = false }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
        ) {
            val radius = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(
                color = Color.White.copy(alpha = 0.24f),
                size = size,
                cornerRadius = radius
            )
            val fillW = (size.width * shown).coerceAtLeast(if (shown > 0f) size.height else 0f)
            if (fillW > 0f) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.90f),
                    topLeft = Offset.Zero,
                    size = Size(fillW, size.height),
                    cornerRadius = radius
                )
            }
        }
    }
}

@Composable
private fun ImmersedIconBtn(
    icon: ImageVector,
    tint: Color = Color.White,
    sizeDp: Int = 34,
    onClick: () -> Unit
) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.84f else 1f,
        animationSpec = tween(140, easing = FastOutSlowInEasing),
        label = "imm_btn_scale"
    )
    Box(
        modifier = Modifier
            .size(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(interactionSource = src, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(sizeDp.dp))
    }
}


private fun fastBoxBlur(src: Bitmap, radius: Int = 6): Bitmap {
    val w = (src.width / 8).coerceIn(24, 96)
    val h = (src.height / 8).coerceIn(24, 96)
    val small = Bitmap.createScaledBitmap(src, w, h, true)
    val pixels = IntArray(w * h)
    val out = IntArray(w * h)
    small.getPixels(pixels, 0, w, 0, 0, w, h)
    // Two horizontal + vertical passes give smooth silky bokeh with near-zero CPU cost
    repeat(2) {
        for (y in 0 until h) {
            val row = y * w
            for (x in 0 until w) {
                var r = 0; var g = 0; var b = 0; var c = 0
                val x0 = (x - radius).coerceAtLeast(0)
                val x1 = (x + radius).coerceAtMost(w - 1)
                for (ix in x0..x1) {
                    val p = pixels[row + ix]
                    r += (p shr 16) and 0xFF
                    g += (p shr 8) and 0xFF
                    b += p and 0xFF
                    c++
                }
                out[row + x] = (0xFF shl 24) or ((r / c) shl 16) or ((g / c) shl 8) or (b / c)
            }
        }
        for (x in 0 until w) {
            for (y in 0 until h) {
                var r = 0; var g = 0; var b = 0; var c = 0
                val y0 = (y - radius).coerceAtLeast(0)
                val y1 = (y + radius).coerceAtMost(h - 1)
                for (iy in y0..y1) {
                    val p = out[iy * w + x]
                    r += (p shr 16) and 0xFF
                    g += (p shr 8) and 0xFF
                    b += p and 0xFF
                    c++
                }
                pixels[y * w + x] = (0xFF shl 24) or ((r / c) shl 16) or ((g / c) shl 8) or (b / c)
            }
        }
    }
    small.setPixels(pixels, 0, w, 0, 0, w, h)
    return small
}

@Composable
fun SkinImmersedPlayer(state: PlayerSkinState) {
    val context = LocalContext.current
    val coverScale by animateFloatAsState(
        targetValue = if (state.isPlaying) 1.0f else 0.93f,
        animationSpec = tween(480, easing = FastOutSlowInEasing),
        label = "immersed_cover_scale"
    )
    val coverAlpha by animateFloatAsState(
        targetValue = if (state.isPlaying) 1.0f else 0.86f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "immersed_cover_alpha"
    )
    val scope = rememberCoroutineScope()
    val dismissPx = with(LocalDensity.current) { LocalConfiguration.current.screenHeightDp.dp.toPx() }
    val dragY = remember { Animatable(0f) }
    val blurredBg by produceState<Bitmap?>(initialValue = null, key1 = state.bitmap) {
        value = state.bitmap?.let { bmp -> withContext(Dispatchers.Default) { fastBoxBlur(bmp, 6) } }
    }
    var vol by remember { mutableFloatStateOf(getMediaVolumeFraction(context)) }
    val safeDur = state.durationMs.coerceAtLeast(1L)
    val posMs = state.positionProvider().coerceIn(0L, safeDur)
    var isSeeking by remember { mutableStateOf(false) }
    var seekFrac by remember { mutableFloatStateOf(0f) }
    val shownProg = if (isSeeking) seekFrac else (posMs.toFloat() / safeDur).coerceIn(0f, 1f)
    val shownPosMs = if (isSeeking) (seekFrac * safeDur).toLong() else posMs
    val remainingMs = (safeDur - shownPosMs).coerceAtLeast(0L)
    val favTint by animateColorAsState(
        targetValue = if (state.isFavorite) Color.White else Color.White.copy(alpha = 0.82f),
        animationSpec = tween(220),
        label = "imm_fav_tint"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationY = dragY.value.coerceAtLeast(0f)
                val p = (dragY.value / dismissPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
                alpha = 1f - p * 0.25f
            }
            .background(Color(0xFF0E1116))
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dy ->
                        scope.launch { dragY.snapTo((dragY.value + dy).coerceAtLeast(0f)) }
                    },
                    onDragEnd = {
                        scope.launch {
                            if (dragY.value > 180f) {
                                dragY.animateTo(dismissPx, tween(220, easing = FastOutSlowInEasing))
                                state.onCollapse()
                            } else {
                                dragY.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
                            }
                        }
                    },
                    onDragCancel = { scope.launch { dragY.animateTo(0f, tween(200)) } }
                )
            }
    ) {
        // 1. Full-bleed deeply blurred cover backdrop filling the entire screen
        if (state.bitmap != null) {
            val img = remember(state.bitmap) { state.bitmap.asImageBitmap() }
            val bgImg = remember(blurredBg) { blurredBg?.asImageBitmap() }
            Image(
                bitmap = bgImg ?: img,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.12f
                        scaleY = 1.12f
                    }
            )
            // Soft dark readability wash over the full blurred backdrop
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.14f),
                            0.42f to Color.Black.copy(alpha = 0.22f),
                            0.70f to Color.Black.copy(alpha = 0.42f),
                            1.0f to Color.Black.copy(alpha = 0.60f)
                        )
                    )
            )
            // 2. Sharp cover art dissolving seamlessly downward into the blurred backdrop
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.64f)
                    .align(Alignment.TopCenter)
                    .graphicsLayer {
                        scaleX = coverScale
                        scaleY = coverScale
                        alpha = coverAlpha
                        compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen
                    }
            ) {
                Image(
                    bitmap = img,
                    contentDescription = state.track.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Multi-stop DstIn fade mask so the bottom edge melts away with ZERO hard seam
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            0.0f to Color.Black,
                            0.48f to Color.Black,
                            0.68f to Color.Black.copy(alpha = 0.72f),
                            0.86f to Color.Black.copy(alpha = 0.24f),
                            1.0f to Color.Transparent
                        ),
                        blendMode = androidx.compose.ui.graphics.BlendMode.DstIn
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF282E3A), Color(0xFF141820), Color(0xFF0A0C10))
                        )
                    )
            )
        }

        // Top drag handle
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 10.dp)
                .width(38.dp)
                .height(4.5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.White.copy(alpha = 0.42f))
                .clickable { state.onCollapse() }
        )

        // Bottom player controls layered seamlessly over the dissolved gradient
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 26.dp)
                .padding(bottom = 18.dp)
        ) {
            // Title, Artist, minimalist outline Star + More icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.track.title,
                        color = Color.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = state.track.artist,
                        color = Color.White.copy(alpha = 0.74f),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(12.dp))
                IconButton(onClick = state.onToggleFavorite) {
                    Icon(
                        imageVector = if (state.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = null,
                        tint = favTint,
                        modifier = Modifier.size(26.dp)
                    )
                }
                IconButton(onClick = state.onCollapse) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Capsule progress bar (no thumb knob!)
            ImmersedCapsuleBar(
                fraction = shownProg,
                onFractionChange = { f ->
                    isSeeking = true
                    seekFrac = f
                },
                onChangeFinished = { f ->
                    state.onSeekTo((f * safeDur).toLong())
                    isSeeking = false
                }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatSkinTime(shownPosMs),
                    color = Color.White.copy(alpha = 0.56f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "-${formatSkinTime(remainingMs)}",
                    color = Color.White.copy(alpha = 0.56f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(22.dp))

            // Transport controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ImmersedIconBtn(Icons.Rounded.FastRewind, Color.White, 42, state.onPrev)
                ImmersedIconBtn(
                    icon = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    tint = Color.White,
                    sizeDp = 56,
                    onClick = state.onTogglePlay
                )
                ImmersedIconBtn(Icons.Rounded.FastForward, Color.White, 42, state.onNext)
            }

            Spacer(Modifier.height(26.dp))

            // Volume capsule slider (no thumb knob!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.VolumeMute,
                    null,
                    tint = Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(10.dp))
                ImmersedCapsuleBar(
                    fraction = vol,
                    onFractionChange = { f ->
                        vol = f
                        setMediaVolumeFraction(context, f)
                    },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(10.dp))
                Icon(
                    Icons.Rounded.VolumeUp,
                    null,
                    tint = Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.height(22.dp))

            // Clean bottom action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = state.onToggleShuffle) {
                    Icon(
                        Icons.Rounded.Shuffle,
                        null,
                        tint = if (state.shuffleEnabled) Color.White else Color.White.copy(alpha = 0.45f),
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(onClick = state.onToggleRepeat) {
                    Icon(
                        Icons.Rounded.Repeat,
                        null,
                        tint = if (state.repeatEnabled) Color.White else Color.White.copy(alpha = 0.45f),
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(onClick = state.onCollapse) {
                    Icon(
                        Icons.Rounded.QueueMusic,
                        null,
                        tint = Color.White.copy(alpha = 0.65f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SkinImmersedTracks(
    tracks: List<AudioTrack>,
    currentTrack: AudioTrack?,
    favoriteIds: Set<Long>,
    searchQuery: String,
    listState: LazyListState,
    isDark: Boolean,
    lang: AppLang,
    onSearchChange: (String) -> Unit,
    onTrackClick: (AudioTrack) -> Unit,
    onToggleFavorite: (AudioTrack) -> Unit
) {
    val context = LocalContext.current
    val bg = if (isDark) Color.Black else Color.White
    val fg = if (isDark) Color.White else Color.Black
    val muted = if (isDark) Color(0xFF98989F) else Color(0xFF6E6E73)
    val divider = if (isDark) Color(0xFF2C2C2E) else Color(0xFFE5E5EA)

    Column(modifier = Modifier.fillMaxSize().background(bg).padding(top = 74.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text(tr(lang, "Поиск", "Пошук", "Search"), color = muted) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = muted) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = if (isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7),
                unfocusedContainerColor = if (isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7),
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = fg,
                unfocusedTextColor = fg
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 170.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(tracks, key = { it.id }) { track ->
                val isCurrent = currentTrack?.id == track.id
                val isFav = favoriteIds.contains(track.id)
                var bmp by remember(track.id) { mutableStateOf<android.graphics.Bitmap?>(null) }
                LaunchedEffect(track.id) { bmp = HarmoniaMediaScanner.loadAlbumArt(context, track) }

                Column(modifier = Modifier.fillMaxWidth().clickable { onTrackClick(track) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp!!.asImageBitmap(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(Icons.Rounded.MusicNote, null, tint = ImmersedAccent, modifier = Modifier.size(22.dp))
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                color = if (isCurrent) ImmersedAccent else fg,
                                fontSize = 16.sp,
                                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = track.artist,
                                color = muted,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onToggleFavorite(track) }) {
                            Icon(
                                imageVector = if (isFav) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = null,
                                tint = if (isFav) ImmersedAccent else muted.copy(alpha = 0.65f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    HorizontalDivider(
                        color = divider,
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(start = 80.dp)
                    )
                }
            }
        }
    }
}
