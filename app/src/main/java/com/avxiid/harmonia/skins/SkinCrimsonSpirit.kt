package com.avxiid.harmonia.skins

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avxiid.harmonia.AppLang
import com.avxiid.harmonia.AudioTrack
import com.avxiid.harmonia.HarmoniaMediaScanner
import com.avxiid.harmonia.R
import com.avxiid.harmonia.tr
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val CrimsonBg = Color(0xFF12090D)
val CrimsonSurface = Color(0xFF1E0F16)
val CrimsonSurfaceVar = Color(0xFF2B1620)
val CrimsonAccent = Color(0xFFD63344)
val CrimsonGold = Color(0xFFE8B86D)
val CrimsonText = Color(0xFFF6E9DA)
val CrimsonMuted = Color(0xFFB59A93)

/**
 * Minimalist custom tombstone icon replacing likes in Crimson Spirit skin.
 */
@Composable
private fun TombstoneIcon(
    filled: Boolean,
    color: Color,
    size: Dp = 22.dp
) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.18f, h * 0.88f)
            lineTo(w * 0.18f, h * 0.42f)
            cubicTo(w * 0.18f, h * 0.12f, w * 0.82f, h * 0.12f, w * 0.82f, h * 0.42f)
            lineTo(w * 0.82f, h * 0.88f)
            close()
        }
        if (filled) {
            drawPath(path, color = color)
            drawLine(CrimsonBg.copy(alpha = 0.72f), Offset(w * 0.50f, h * 0.34f), Offset(w * 0.50f, h * 0.64f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
            drawLine(CrimsonBg.copy(alpha = 0.72f), Offset(w * 0.36f, h * 0.45f), Offset(w * 0.64f, h * 0.45f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
        } else {
            drawPath(path, color = color, style = Stroke(width = w * 0.085f, cap = StrokeCap.Round))
            drawLine(color, Offset(w * 0.50f, h * 0.35f), Offset(w * 0.50f, h * 0.62f), strokeWidth = w * 0.075f, cap = StrokeCap.Round)
            drawLine(color, Offset(w * 0.37f, h * 0.46f), Offset(w * 0.63f, h * 0.46f), strokeWidth = w * 0.075f, cap = StrokeCap.Round)
        }
        drawLine(color, Offset(w * 0.10f, h * 0.90f), Offset(w * 0.90f, h * 0.90f), strokeWidth = w * 0.085f, cap = StrokeCap.Round)
    }
}

/**
 * Ambient rising golden fireflies and drifting crimson butterflies.
 */
@Composable
private fun CrimsonAmbientLayer(burstTrigger: Int) {
    val inf = rememberInfiniteTransition(label = "cs_ambient")
    val tick by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "cs_tick"
    )
    val burstAnim = remember { Animatable(1f) }
    LaunchedEffect(burstTrigger) {
        if (burstTrigger > 0) {
            burstAnim.snapTo(0f)
            burstAnim.animateTo(1f, tween(760, easing = FastOutSlowInEasing))
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // 14 soft rising golden fireflies
        for (i in 0 until 14) {
            val seed = i * 1.618f
            val baseX = ((seed * 193f) % 100f) / 100f * w
            val prog = (tick + (i * 0.071f)) % 1f
            val y = h * (1.05f - prog * 1.15f)
            val sway = sin((prog * 2f * PI + seed).toDouble()).toFloat() * 18f
            val alpha = (sin(prog * PI).toFloat() * 0.52f).coerceIn(0f, 0.52f)
            val r = (2.2f + (i % 3) * 1.4f).dp.toPx()
            drawCircle(
                color = CrimsonGold.copy(alpha = alpha * 0.35f),
                radius = r * 2.4f,
                center = Offset(baseX + sway, y)
            )
            drawCircle(
                color = CrimsonGold.copy(alpha = alpha),
                radius = r,
                center = Offset(baseX + sway, y)
            )
        }

        // 3 gentle drifting butterflies
        for (b in 0 until 3) {
            val p = (tick + b * 0.33f) % 1f
            val bx = w * (0.14f + b * 0.34f) + sin((p * 2f * PI + b).toDouble()).toFloat() * 32f
            val by = h * (0.90f - p * 0.85f)
            val flap = 0.45f + 0.55f * kotlin.math.abs(sin((tick * 28f + b * 1.9f).toDouble()).toFloat())
            val bAlpha = sin(p * PI).toFloat() * 0.50f
            val bw = 9.dp.toPx() * flap
            val bh = 6.dp.toPx()
            val col = if (b % 2 == 0) CrimsonAccent.copy(alpha = bAlpha) else CrimsonGold.copy(alpha = bAlpha)
            drawOval(col, topLeft = Offset(bx - bw, by - bh / 2f), size = Size(bw, bh))
            drawOval(col, topLeft = Offset(bx, by - bh / 2f), size = Size(bw, bh))
        }

        // Burst of crimson/gold butterflies on Play/Pause or Tombstone tap
        val bp = burstAnim.value
        if (bp < 0.99f) {
            val cx = w / 2f
            val cy = h * 0.78f
            val fade = (1f - bp).coerceIn(0f, 1f)
            for (k in 0 until 8) {
                val angle = (k * (2f * PI / 8f)).toFloat() - 0.4f
                val dist = (26f + 150f * bp).dp.toPx()
                val px = cx + cos(angle.toDouble()).toFloat() * dist
                val py = cy + sin(angle.toDouble()).toFloat() * dist * 0.65f - (36f * bp).dp.toPx()
                val wingW = (7.dp.toPx() * (0.4f + 0.6f * kotlin.math.abs(sin((bp * 16f + k).toDouble()).toFloat())))
                val wingH = 5.dp.toPx()
                val c = if (k % 2 == 0) CrimsonAccent.copy(alpha = fade * 0.88f) else CrimsonGold.copy(alpha = fade * 0.88f)
                drawOval(c, topLeft = Offset(px - wingW, py - wingH / 2f), size = Size(wingW, wingH))
                drawOval(c, topLeft = Offset(px, py - wingH / 2f), size = Size(wingW, wingH))
            }
        }
    }
}

/**
 * Thin crimson-gold seek track with a tiny floating minimalist ghost thumb.
 */
@Composable
private fun GhostProgressBar(
    progress: Float,
    isPlaying: Boolean,
    onSeek: (Float) -> Unit
) {
    val inf = rememberInfiniteTransition(label = "ghost_bob")
    val bob by inf.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(tween(if (isPlaying) 1200 else 2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ghost_bob_y"
    )
    var dragging by remember { mutableStateOf(false) }
    var dragFrac by remember { mutableFloatStateOf(progress) }
    val shown = (if (dragging) dragFrac else progress).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset -> onSeek((offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)) }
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
        Canvas(modifier = Modifier.fillMaxWidth().height(26.dp)) {
            val midY = size.height / 2f
            val x = (size.width * shown).coerceIn(8.dp.toPx(), size.width - 8.dp.toPx())
            // Inactive dim line
            drawLine(CrimsonText.copy(alpha = 0.20f), Offset(0f, midY), Offset(size.width, midY), 3.dp.toPx(), StrokeCap.Round)
            // Active crimson-gold line
            drawLine(
                brush = Brush.horizontalGradient(listOf(CrimsonAccent, CrimsonGold)),
                start = Offset(0f, midY),
                end = Offset(x, midY),
                strokeWidth = 3.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Tiny minimalist floating ghost thumb
            val gy = midY + bob
            val gr = (if (dragging) 9.5.dp else 7.5.dp).toPx()
            val ghost = Path().apply {
                moveTo(x - gr, gy + gr * 0.85f)
                lineTo(x - gr, gy - gr * 0.1f)
                cubicTo(x - gr, gy - gr * 1.15f, x + gr, gy - gr * 1.15f, x + gr, gy - gr * 0.1f)
                lineTo(x + gr, gy + gr * 0.85f)
                lineTo(x + gr * 0.45f, gy + gr * 0.55f)
                lineTo(x, gy + gr * 0.85f)
                lineTo(x - gr * 0.45f, gy + gr * 0.55f)
                close()
            }
            drawPath(ghost, color = if (isPlaying) CrimsonText else CrimsonText.copy(alpha = 0.65f))
            // Tiny dark expressive eyes
            drawCircle(CrimsonBg, radius = gr * 0.16f, center = Offset(x - gr * 0.30f, gy - gr * 0.12f))
            drawCircle(CrimsonBg, radius = gr * 0.16f, center = Offset(x + gr * 0.30f, gy - gr * 0.12f))
        }
    }
}

@Composable
fun SkinCrimsonSpiritPlayer(state: PlayerSkinState) {
    val scope = rememberCoroutineScope()
    val dismissPx = with(LocalDensity.current) { LocalConfiguration.current.screenHeightDp.dp.toPx() }
    val dragY = remember { Animatable(0f) }
    var burstCount by remember { mutableIntStateOf(0) }

    val safeDur = state.durationMs.coerceAtLeast(1L)
    val posMs = state.positionProvider().coerceIn(0L, safeDur)
    val artScale by animateFloatAsState(
        targetValue = if (state.isPlaying) 1f else 0.94f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 280f),
        label = "cs_art_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { translationY = dragY.value.coerceAtLeast(0f) }
            .background(CrimsonBg)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dy ->
                        scope.launch { dragY.snapTo((dragY.value + dy).coerceAtLeast(0f)) }
                    },
                    onDragEnd = {
                        scope.launch {
                            if (dragY.value > 160f) {
                                dragY.animateTo(dismissPx, tween(220, easing = FastOutSlowInEasing))
                                state.onCollapse()
                            } else {
                                dragY.animateTo(0f, tween(200, easing = FastOutSlowInEasing))
                            }
                        }
                    },
                    onDragCancel = { scope.launch { dragY.animateTo(0f, tween(200)) } }
                )
            }
    ) {
        // Subtle 2D flat melancholic mascot background
        Image(
            painter = painterResource(id = R.drawable.crimson_spirit_art),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.28f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to CrimsonBg.copy(alpha = 0.62f),
                        0.45f to CrimsonBg.copy(alpha = 0.56f),
                        0.78f to CrimsonBg.copy(alpha = 0.88f),
                        1.0f to CrimsonBg
                    )
                )
        )

        // Ambient rising fireflies + drifting butterflies + burst particles
        CrimsonAmbientLayer(burstTrigger = burstCount)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(top = 6.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = state.onCollapse) {
                    Icon(Icons.Rounded.KeyboardArrowDown, null, tint = CrimsonText, modifier = Modifier.size(30.dp))
                }
                Text(
                    text = "CRIMSON SPIRIT",
                    color = CrimsonGold.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                IconButton(onClick = state.onCollapse) {
                    Icon(Icons.Rounded.FormatListBulleted, null, tint = CrimsonText, modifier = Modifier.size(24.dp))
                }
            }

            Spacer(Modifier.weight(0.5f))

            // Cover art framed with subtle thin gold lacquer border
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.90f)
                    .aspectRatio(1f)
                    .graphicsLayer { scaleX = artScale; scaleY = artScale }
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.5.dp, CrimsonGold.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                    .background(CrimsonSurface),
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
                    Image(
                        painter = painterResource(id = R.drawable.crimson_spirit_art),
                        contentDescription = state.track.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(Modifier.weight(0.65f))

            // Title, Artist & Tombstone favorite icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.track.title,
                        color = CrimsonText,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = state.track.artist,
                        color = CrimsonMuted,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(12.dp))
                IconButton(onClick = {
                    burstCount++
                    state.onToggleFavorite()
                }) {
                    TombstoneIcon(
                        filled = state.isFavorite,
                        color = if (state.isFavorite) CrimsonAccent else CrimsonGold.copy(alpha = 0.72f),
                        size = 26.dp
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Floating Ghost Progress Track
            GhostProgressBar(
                progress = (posMs.toFloat() / safeDur).coerceIn(0f, 1f),
                isPlaying = state.isPlaying,
                onSeek = { f -> state.onSeekTo((f * safeDur).toLong()) }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatSkinTime(posMs), color = CrimsonMuted, fontSize = 12.sp)
                Text(formatSkinTime(safeDur), color = CrimsonMuted, fontSize = 12.sp)
            }

            Spacer(Modifier.height(18.dp))

            // Transport controls with crimson-gold lacquer seal Play button + butterfly burst
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = state.onToggleShuffle) {
                    Icon(Icons.Rounded.Shuffle, null, tint = if (state.shuffleEnabled) CrimsonGold else CrimsonMuted, modifier = Modifier.size(22.dp))
                }
                val prevSrc = remember { MutableInteractionSource() }
                val prevP by prevSrc.collectIsPressedAsState()
                val prevS by animateFloatAsState(if (prevP) 0.80f else 1f, spring(0.55f, 420f), label = "cs_prev")
                Box(
                    modifier = Modifier.size(50.dp).graphicsLayer { scaleX = prevS; scaleY = prevS }
                        .clickable(interactionSource = prevSrc, indication = null, onClick = state.onPrev),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.FastRewind, null, tint = CrimsonText, modifier = Modifier.size(34.dp)) }

                val playSrc = remember { MutableInteractionSource() }
                val playP by playSrc.collectIsPressedAsState()
                val playS by animateFloatAsState(if (playP) 0.86f else 1f, spring(0.50f, 380f), label = "cs_play")
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .graphicsLayer { scaleX = playS; scaleY = playS }
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(CrimsonAccent, Color(0xFF9C1D2D))))
                        .border(1.5.dp, CrimsonGold.copy(alpha = 0.72f), CircleShape)
                        .clickable(interactionSource = playSrc, indication = null) {
                            burstCount++
                            state.onTogglePlay()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = CrimsonText,
                        modifier = Modifier.size(38.dp)
                    )
                }

                val nextSrc = remember { MutableInteractionSource() }
                val nextP by nextSrc.collectIsPressedAsState()
                val nextS by animateFloatAsState(if (nextP) 0.80f else 1f, spring(0.55f, 420f), label = "cs_next")
                Box(
                    modifier = Modifier.size(50.dp).graphicsLayer { scaleX = nextS; scaleY = nextS }
                        .clickable(interactionSource = nextSrc, indication = null, onClick = state.onNext),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.FastForward, null, tint = CrimsonText, modifier = Modifier.size(34.dp)) }

                IconButton(onClick = state.onToggleRepeat) {
                    Icon(Icons.Rounded.Repeat, null, tint = if (state.repeatEnabled) CrimsonGold else CrimsonMuted, modifier = Modifier.size(22.dp))
                }
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
fun SkinCrimsonSpiritTracks(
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
    Box(modifier = Modifier.fillMaxSize().background(CrimsonBg)) {
        // Subtle ambient rising fireflies in track list too
        CrimsonAmbientLayer(burstTrigger = 0)

        Column(modifier = Modifier.fillMaxSize().padding(top = 74.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(tr(lang, "Поиск треков…", "Пошук треків…", "Search songs…"), color = CrimsonMuted) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = CrimsonGold) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CrimsonSurface.copy(alpha = 0.88f),
                    unfocusedContainerColor = CrimsonSurface.copy(alpha = 0.78f),
                    focusedBorderColor = CrimsonGold.copy(alpha = 0.45f),
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = CrimsonText,
                    unfocusedTextColor = CrimsonText
                ),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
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
                                .background(if (isCurrent) CrimsonSurfaceVar.copy(alpha = 0.62f) else Color.Transparent)
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(if (isCurrent) 1.dp else 0.dp, if (isCurrent) CrimsonGold.copy(0.6f) else Color.Transparent, RoundedCornerShape(12.dp))
                                    .background(CrimsonSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                if (bmp != null) {
                                    Image(bitmap = bmp!!.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                } else {
                                    Icon(Icons.Rounded.MusicNote, null, tint = CrimsonGold, modifier = Modifier.size(22.dp))
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    color = if (isCurrent) CrimsonGold else CrimsonText,
                                    fontSize = 15.sp,
                                    fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = track.artist,
                                    color = CrimsonMuted,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onToggleFavorite(track) }) {
                                TombstoneIcon(
                                    filled = isFav,
                                    color = if (isFav) CrimsonAccent else CrimsonMuted.copy(alpha = 0.65f),
                                    size = 22.dp
                                )
                            }
                        }
                        HorizontalDivider(color = CrimsonGold.copy(alpha = 0.14f), thickness = 0.5.dp, modifier = Modifier.padding(start = 74.dp))
                    }
                }
            }
        }
    }
}
