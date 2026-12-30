package com.avxiid.harmonia.skins

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.launch
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avxiid.harmonia.AppLang
import com.avxiid.harmonia.AudioTrack
import com.avxiid.harmonia.HarmoniaMediaScanner
import com.avxiid.harmonia.tr
import kotlin.math.PI
import kotlin.math.sin

@Composable
private fun M3WavyProgressBar(
    progress: Float,
    isPlaying: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    onSeek: (Float) -> Unit
) {
    val inf = rememberInfiniteTransition(label = "m3_wave")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "m3_wave_phase"
    )
    val amp by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 240f),
        label = "m3_wave_amp"
    )
    var dragging by remember { mutableStateOf(false) }
    var dragFrac by remember { mutableFloatStateOf(progress) }
    val shown = (if (dragging) dragFrac else progress).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onSeek((offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f))
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        dragging = true
                        dragFrac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        dragFrac = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        dragging = false
                        onSeek(dragFrac)
                    },
                    onDragCancel = { dragging = false }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(18.dp)) {
            val midY = size.height / 2f
            val splitX = size.width * shown
            // Inactive straight track
            drawLine(
                color = inactiveColor,
                start = Offset(splitX, midY),
                end = Offset(size.width, midY),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Active soft wavy track
            if (splitX > 2f) {
                val path = Path()
                val wavelength = 34.dp.toPx()
                val maxAmp = 4.2.dp.toPx() * amp
                var x = 0f
                val step = 3f
                path.moveTo(0f, midY + sin(phase) * maxAmp)
                while (x <= splitX) {
                    val y = midY + sin((x / wavelength) * 2f * PI.toFloat() + phase) * maxAmp
                    path.lineTo(x, y)
                    x += step
                }
                drawPath(
                    path = path,
                    color = activeColor,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            // Small pastel circular thumb
            drawCircle(
                color = activeColor,
                radius = (if (dragging) 9.dp else 7.dp).toPx(),
                center = Offset(splitX.coerceIn(7.dp.toPx(), size.width - 7.dp.toPx()), midY)
            )
        }
    }
}

@Composable
fun SkinMaterialExpressivePlayer(state: PlayerSkinState) {
    val bg = MaterialTheme.colorScheme.background
    val container = MaterialTheme.colorScheme.primaryContainer
    val onContainer = MaterialTheme.colorScheme.onPrimaryContainer
    val primary = MaterialTheme.colorScheme.primary
    val onBg = MaterialTheme.colorScheme.onBackground
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    val safeDur = state.durationMs.coerceAtLeast(1L)
    val posMs = state.positionProvider().coerceIn(0L, safeDur)
    val scope = rememberCoroutineScope()
    val dismissPx = with(LocalDensity.current) { LocalConfiguration.current.screenHeightDp.dp.toPx() }
    val dragY = remember { Animatable(0f) }
    // Bouncy M3 Expressive Play/Pause pill morph
    val playCorner by animateDpAsState(
        targetValue = if (state.isPlaying) 24.dp else 40.dp,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = 340f),
        label = "m3_play_corner"
    )
    val playWidth by animateDpAsState(
        targetValue = if (state.isPlaying) 128.dp else 108.dp,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 340f),
        label = "m3_play_w"
    )
    val artScale by animateFloatAsState(
        targetValue = if (state.isPlaying) 1.0f else 0.94f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 280f),
        label = "m3_art_scale"
    )
    val favColor by animateColorAsState(
        targetValue = if (state.isFavorite) primary else onBg,
        animationSpec = tween(220),
        label = "m3_fav_col"
    )
    val favScale by animateFloatAsState(
        targetValue = if (state.isFavorite) 1.12f else 1.0f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
        label = "m3_fav_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { translationY = dragY.value.coerceAtLeast(0f) }
            .background(bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dy ->
                        scope.launch { dragY.snapTo((dragY.value + dy).coerceAtLeast(0f)) }
                    },
                    onDragEnd = {
                        scope.launch {
                            if (dragY.value > 160f) {
                                dragY.animateTo(dismissPx, tween(210, easing = FastOutSlowInEasing))
                                state.onCollapse()
                            } else {
                                dragY.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 360f))
                            }
                        }
                    },
                    onDragCancel = { scope.launch { dragY.animateTo(0f, spring(0.72f, 360f)) } }
                )
            }
            .padding(horizontal = 24.dp)
            .padding(top = 6.dp, bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top bar: Back arrow left, More icon right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = state.onCollapse) {
                Icon(Icons.Rounded.ArrowBack, null, tint = onBg)
            }
            IconButton(onClick = state.onCollapse) {
                Icon(Icons.Rounded.MoreVert, null, tint = onBg)
            }
        }

        Spacer(Modifier.weight(0.6f))

        // Generous rounded square cover art
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .graphicsLayer {
                    scaleX = artScale
                    scaleY = artScale
                }
                .shadow(14.dp, RoundedCornerShape(36.dp), ambientColor = primary.copy(0.22f), spotColor = primary.copy(0.22f))
                .clip(RoundedCornerShape(36.dp))
                .background(container),
            contentAlignment = Alignment.Center
        ) {
            if (state.bitmap != null) {
                Image(
                    bitmap = state.bitmap.asImageBitmap(),
                    contentDescription = state.track.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(Icons.Rounded.MusicNote, null, tint = onContainer, modifier = Modifier.size(86.dp))
            }
        }

        Spacer(Modifier.weight(0.8f))

        // Title, Artist, single Heart icon right
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.track.title,
                    color = onBg,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = state.track.artist,
                    color = muted,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(10.dp))
            IconButton(
                onClick = state.onToggleFavorite,
                modifier = Modifier.graphicsLayer {
                    scaleX = favScale
                    scaleY = favScale
                }
            ) {
                Icon(
                    imageVector = if (state.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = null,
                    tint = favColor,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Pastel wavy progress slider
        M3WavyProgressBar(
            progress = (posMs.toFloat() / safeDur).coerceIn(0f, 1f),
            isPlaying = state.isPlaying,
            activeColor = primary,
            inactiveColor = container.copy(alpha = 0.65f),
            onSeek = { f -> state.onSeekTo((f * safeDur).toLong()) }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(formatSkinTime(posMs), color = onBg, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(formatSkinTime(safeDur), color = onBg, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }

        Spacer(Modifier.height(20.dp))

        // Wide morphing pastel pill Play/Pause flanked by compact circular Prev/Next
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val prevSrc = remember { MutableInteractionSource() }
            val prevPressed by prevSrc.collectIsPressedAsState()
            val prevScale by animateFloatAsState(if (prevPressed) 0.88f else 1f, spring(0.5f, 400f), label = "m3_prev")
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .graphicsLayer { scaleX = prevScale; scaleY = prevScale }
                    .clip(CircleShape)
                    .background(container)
                    .clickable(interactionSource = prevSrc, indication = null, onClick = state.onPrev),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.SkipPrevious, null, tint = onContainer, modifier = Modifier.size(28.dp))
            }

            Spacer(Modifier.width(18.dp))

            val playSrc = remember { MutableInteractionSource() }
            val playPressed by playSrc.collectIsPressedAsState()
            val playScale by animateFloatAsState(if (playPressed) 0.92f else 1f, spring(0.5f, 420f), label = "m3_play_s")
            Box(
                modifier = Modifier
                    .width(playWidth)
                    .height(78.dp)
                    .graphicsLayer { scaleX = playScale; scaleY = playScale }
                    .clip(RoundedCornerShape(playCorner))
                    .background(container)
                    .clickable(interactionSource = playSrc, indication = null, onClick = state.onTogglePlay),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = onContainer,
                    modifier = Modifier.size(34.dp)
                )
            }

            Spacer(Modifier.width(18.dp))

            val nextSrc = remember { MutableInteractionSource() }
            val nextPressed by nextSrc.collectIsPressedAsState()
            val nextScale by animateFloatAsState(if (nextPressed) 0.88f else 1f, spring(0.5f, 400f), label = "m3_next")
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .graphicsLayer { scaleX = nextScale; scaleY = nextScale }
                    .clip(CircleShape)
                    .background(container)
                    .clickable(interactionSource = nextSrc, indication = null, onClick = state.onNext),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.SkipNext, null, tint = onContainer, modifier = Modifier.size(28.dp))
            }
        }

        Spacer(Modifier.height(24.dp))

        // Clean 4-icon bottom row (Repeat, Shuffle, Queue/Collapse, Speed) — NO duplicate heart, NO gray pill box
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = state.onToggleRepeat) {
                Icon(
                    Icons.Rounded.Repeat,
                    null,
                    tint = if (state.repeatEnabled) primary else onBg.copy(alpha = 0.72f),
                    modifier = Modifier.size(24.dp)
                )
            }
            IconButton(onClick = state.onToggleShuffle) {
                Icon(
                    Icons.Rounded.Shuffle,
                    null,
                    tint = if (state.shuffleEnabled) primary else onBg.copy(alpha = 0.72f),
                    modifier = Modifier.size(24.dp)
                )
            }
            IconButton(onClick = state.onCollapse) {
                Icon(
                    Icons.Rounded.QueueMusic,
                    null,
                    tint = onBg.copy(alpha = 0.72f),
                    modifier = Modifier.size(24.dp)
                )
            }
            IconButton(onClick = state.onCycleSpeed) {
                val label = if (kotlin.math.abs(state.speed - state.speed.toInt()) < 0.05f) "${state.speed.toInt()}×" else "%.2f×".format(state.speed).replace("0×", "×")
                Text(label, color = onBg.copy(alpha = 0.8f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun SkinMaterialTracks(
    tracks: List<AudioTrack>,
    currentTrack: AudioTrack?,
    favoriteIds: Set<Long>,
    searchQuery: String,
    listState: LazyListState,
    lang: AppLang,
    onSearchChange: (String) -> Unit,
    onTrackClick: (AudioTrack) -> Unit,
    onToggleFavorite: (AudioTrack) -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 74.dp, start = 14.dp, end = 14.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text(tr(lang, "Поиск треков…", "Пошук треків…", "Search songs…")) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.primary) },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
        )
        LazyColumn(
            state = listState,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 170.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(tracks, key = { it.id }) { track ->
                val isCurrent = currentTrack?.id == track.id
                val isFav = favoriteIds.contains(track.id)
                var bmp by remember(track.id) { mutableStateOf<android.graphics.Bitmap?>(null) }
                LaunchedEffect(track.id) { bmp = HarmoniaMediaScanner.loadAlbumArt(context, track) }

                Surface(
                    onClick = { onTrackClick(track) },
                    shape = RoundedCornerShape(24.dp),
                    color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surface),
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
                                Icon(Icons.Rounded.MusicNote, null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isCurrent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = track.artist,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isCurrent) MaterialTheme.colorScheme.onPrimaryContainer.copy(0.76f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onToggleFavorite(track) }) {
                            Icon(
                                imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = null,
                                tint = if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
