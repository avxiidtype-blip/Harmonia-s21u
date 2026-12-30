package com.avxiid.harmonia.skins

import androidx.compose.foundation.interaction.collectIsPressedAsState

import androidx.compose.foundation.interaction.MutableInteractionSource

import androidx.compose.animation.core.spring

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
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
import com.avxiid.harmonia.tr

val RetroBlueLight = Color(0xFF007AFF)
val RetroBlueDark = Color(0xFF0A84FF)

@Composable
private fun RetroThinSlider(
    fraction: Float,
    isDark: Boolean,
    whiteKnob: Boolean,
    onFractionChange: (Float) -> Unit,
    onChangeFinished: (Float) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var dragging by remember { mutableStateOf(false) }
    var dragFrac by remember { mutableFloatStateOf(fraction) }
    val shown = (if (dragging) dragFrac else fraction).coerceIn(0f, 1f)
    val trackBg = if (isDark) Color(0xFF3A3A3C) else Color(0xFFD1D1D6)
    val trackActive = if (isDark) Color(0xFF8E8E93) else Color(0xFF636366)
    val knobBorder = if (isDark) Color(0xFF636366) else Color(0xFFAEAEB2)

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
        Canvas(modifier = Modifier.fillMaxWidth().height(20.dp)) {
            val midY = size.height / 2f
            val x = (size.width * shown).coerceIn(0f, size.width)
            drawLine(
                color = trackBg,
                start = Offset(0f, midY),
                end = Offset(size.width, midY),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = trackActive,
                start = Offset(0f, midY),
                end = Offset(x, midY),
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round
            )
            val r = (if (whiteKnob) 8.dp else 5.dp).toPx()
            val cx = x.coerceIn(r, size.width - r)
            if (whiteKnob) {
                drawCircle(color = if (isDark) Color(0xFF1C1C1E) else Color.White, radius = r, center = Offset(cx, midY))
                drawCircle(color = knobBorder, radius = r, center = Offset(cx, midY), style = Stroke(1.dp.toPx()))
            } else {
                drawCircle(color = trackActive, radius = r, center = Offset(cx, midY))
            }
        }
    }
}

@Composable
fun SkinRetroClassicPlayer(state: PlayerSkinState) {
    val context = LocalContext.current
    val bg = if (state.isDark) Color.Black else Color.White
    val fg = if (state.isDark) Color.White else Color.Black
    val muted = if (state.isDark) Color(0xFF8E8E93) else Color(0xFF6E6E73)
    val blue = if (state.isDark) RetroBlueDark else RetroBlueLight

    val safeDur = state.durationMs.coerceAtLeast(1L)
    val posMs = state.positionProvider().coerceIn(0L, safeDur)
    var isDragging by remember { mutableStateOf(false) }
    var dragFrac by remember { mutableFloatStateOf(0f) }
    var vol by remember { mutableFloatStateOf(getMediaVolumeFraction(context)) }
    val scope = rememberCoroutineScope()
    val dismissPx = with(LocalDensity.current) { LocalConfiguration.current.screenHeightDp.dp.toPx() }
    val dragY = remember { Animatable(0f) }
    val shownProg = if (isDragging) dragFrac else (posMs.toFloat() / safeDur).coerceIn(0f, 1f)
    val shownPosMs = if (isDragging) (dragFrac * safeDur).toLong() else posMs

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
                            if (dragY.value > 150f) {
                                dragY.animateTo(dismissPx, tween(190, easing = LinearEasing))
                                state.onCollapse()
                            } else {
                                dragY.animateTo(0f, tween(180, easing = LinearEasing))
                            }
                        }
                    },
                    onDragCancel = { scope.launch { dragY.animateTo(0f, tween(180, easing = LinearEasing)) } }
                )
            }
            .padding(horizontal = 24.dp)
            .padding(top = 6.dp, bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top bar: collapse arrow left, FLAC/format center, QUICK LIBRARY LIST icon right
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = state.onCollapse) {
                Icon(Icons.Rounded.KeyboardArrowDown, null, tint = fg, modifier = Modifier.size(30.dp))
            }
            Text(
                text = state.track.extension.uppercase().ifBlank { "AUDIO" },
                color = fg,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            IconButton(onClick = state.onCollapse) {
                Icon(Icons.Rounded.FormatListBulleted, null, tint = fg, modifier = Modifier.size(24.dp))
            }
        }

        Spacer(Modifier.weight(0.55f))

        // Crisp flat square cover art
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(blue),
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
                Icon(Icons.Rounded.MusicNote, null, tint = Color.White, modifier = Modifier.size(110.dp))
            }
        }

        Spacer(Modifier.weight(0.65f))

        // Thin classic progress slider with small crisp dot
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(formatSkinTime(shownPosMs), color = muted, fontSize = 12.sp)
            Spacer(Modifier.width(8.dp))
            RetroThinSlider(
                fraction = shownProg,
                isDark = state.isDark,
                whiteKnob = false,
                onFractionChange = { f -> isDragging = true; dragFrac = f },
                onChangeFinished = { f -> state.onSeekTo((f * safeDur).toLong()); isDragging = false },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(formatSkinTime(safeDur), color = muted, fontSize = 12.sp)
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = "${state.track.artist} — ${state.track.title}",
            color = fg,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(22.dp))

        // Classic transport controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = state.onToggleRepeat) {
                Icon(Icons.Rounded.Repeat, null, tint = if (state.repeatEnabled) blue else muted, modifier = Modifier.size(24.dp))
            }
            val prevSrc = remember { MutableInteractionSource() }
            val prevP by prevSrc.collectIsPressedAsState()
            val prevS by animateFloatAsState(if (prevP) 0.80f else 1f, spring(0.55f, 420f), label = "r_prev")
            Box(
                modifier = Modifier.size(54.dp).graphicsLayer { scaleX = prevS; scaleY = prevS }
                    .clickable(interactionSource = prevSrc, indication = null, onClick = state.onPrev),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Rounded.FastRewind, null, tint = fg, modifier = Modifier.size(40.dp)) }

            val playSrc = remember { MutableInteractionSource() }
            val playP by playSrc.collectIsPressedAsState()
            val playS by animateFloatAsState(if (playP) 0.82f else 1f, spring(0.50f, 420f), label = "r_play")
            Box(
                modifier = Modifier.size(68.dp).graphicsLayer { scaleX = playS; scaleY = playS }
                    .clickable(interactionSource = playSrc, indication = null, onClick = state.onTogglePlay),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(50.dp)
                )
            }

            val nextSrc = remember { MutableInteractionSource() }
            val nextP by nextSrc.collectIsPressedAsState()
            val nextS by animateFloatAsState(if (nextP) 0.80f else 1f, spring(0.55f, 420f), label = "r_next")
            Box(
                modifier = Modifier.size(54.dp).graphicsLayer { scaleX = nextS; scaleY = nextS }
                    .clickable(interactionSource = nextSrc, indication = null, onClick = state.onNext),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Rounded.FastForward, null, tint = fg, modifier = Modifier.size(40.dp)) }
            IconButton(onClick = state.onToggleShuffle) {
                Icon(Icons.Rounded.Shuffle, null, tint = if (state.shuffleEnabled) blue else muted, modifier = Modifier.size(24.dp))
            }
        }

        Spacer(Modifier.height(16.dp))

        // Thin volume slider with delicate white bordered knob
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.VolumeMute, null, tint = muted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            RetroThinSlider(
                fraction = vol,
                isDark = state.isDark,
                whiteKnob = true,
                onFractionChange = { f -> vol = f; setMediaVolumeFraction(context, f) },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Rounded.VolumeUp, null, tint = muted, modifier = Modifier.size(18.dp))
        }

        Spacer(Modifier.height(14.dp))

        // Bottom 4-icon bar: Like (added per beta-tester!), 1x speed, Queue/Library, More
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = state.onToggleFavorite) {
                Icon(
                    imageVector = if (state.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = null,
                    tint = if (state.isFavorite) blue else muted,
                    modifier = Modifier.size(23.dp)
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { state.onCycleSpeed() }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                val speedLabel = if (kotlin.math.abs(state.speed - state.speed.toInt()) < 0.05f) "${state.speed.toInt()}×" else "%.2f×".format(state.speed).replace("0×", "×")
                Text(speedLabel, color = muted, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
            IconButton(onClick = state.onCollapse) {
                Icon(Icons.Rounded.Tune, null, tint = muted, modifier = Modifier.size(23.dp))
            }
            IconButton(onClick = state.onCollapse) {
                Icon(Icons.Rounded.MoreHoriz, null, tint = muted, modifier = Modifier.size(23.dp))
            }
        }
    }
}

@Composable
fun SkinRetroTracks(
    tracks: List<AudioTrack>,
    currentTrack: AudioTrack?,
    searchQuery: String,
    listState: LazyListState,
    isDark: Boolean,
    lang: AppLang,
    onSearchChange: (String) -> Unit,
    onTrackClick: (AudioTrack) -> Unit,
    onToggleFavorite: (AudioTrack) -> Unit
) {
    val bg = if (isDark) Color.Black else Color.White
    val fg = if (isDark) Color.White else Color.Black
    val muted = if (isDark) Color(0xFF8E8E93) else Color(0xFF7D7D84)
    val divider = if (isDark) Color(0xFF2C2C2E) else Color(0xFFE2E2E7)
    val blue = if (isDark) RetroBlueDark else RetroBlueLight

    Column(modifier = Modifier.fillMaxSize().background(bg).padding(top = 74.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text(tr(lang, "Поиск в папке", "Пошук у теці", "Search in current folder"), color = muted, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = muted, modifier = Modifier.size(20.dp)) },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = if (isDark) Color(0xFF1C1C1E) else Color(0xFFF0F0F5),
                unfocusedContainerColor = if (isDark) Color(0xFF1C1C1E) else Color(0xFFF0F0F5),
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = fg,
                unfocusedTextColor = fg
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
        )
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 170.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(tracks, key = { it.id }) { track ->
                val isCurrent = currentTrack?.id == track.id
                val sizeMb = if (track.durationMs > 0) "%.1f MB".format(track.durationMs / 60_000.0 * 4.8) else "—"
                Column(modifier = Modifier.fillMaxWidth().clickable { onTrackClick(track) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = blue,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${track.artist} — ${track.title}",
                                color = if (isCurrent) blue else fg,
                                fontSize = 15.sp,
                                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$sizeMb • ${formatSkinTime(track.durationMs)}",
                                color = if (isCurrent) blue.copy(alpha = 0.85f) else muted,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                        IconButton(onClick = { onToggleFavorite(track) }) {
                            Icon(Icons.Rounded.MoreHoriz, null, tint = blue, modifier = Modifier.size(22.dp))
                        }
                    }
                    HorizontalDivider(
                        color = divider,
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(start = 52.dp)
                    )
                }
            }
        }
    }
}
