package com.avxiid.harmonia.skins

import android.graphics.Bitmap
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlin.math.PI
import kotlin.math.sin

/**
 * Full Material 3 Expressive player skin combining the light pastel (153174.jpg) & dark tonal (153175.jpg) aesthetics.
 * Morphing Play/Pause squircle <-> circle + live wavy M3 seekbar (flattens on pause!).
 */
@Composable
fun SkinMaterialExpressivePlayer(state: PlayerSkinState) {
    val bg = MaterialTheme.colorScheme.background
    val container = MaterialTheme.colorScheme.primaryContainer
    val primary = MaterialTheme.colorScheme.primary
    val onBg = MaterialTheme.colorScheme.onBackground
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    val safeDur = state.durationMs.coerceAtLeast(1L)
    val posMs = state.positionProvider().coerceIn(0L, safeDur)
    var dragging by remember { mutableStateOf(false) }
    var dragFrac by remember { mutableFloatStateOf(0f) }
    val prog = if (dragging) dragFrac else (posMs.toFloat() / safeDur).coerceIn(0f, 1f)

    // M3 signature Play/Pause shape morph: squircle when playing, circle when paused!
    val playCorner by animateDpAsState(
        targetValue = if (state.isPlaying) 24.dp else 44.dp,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 360f),
        label = "m3_play_corner"
    )
    val wavePhase = if (state.isPlaying) {
        rememberInfiniteTransition(label = "m3_exp_wave").animateFloat(
            0f, (2f * PI).toFloat(),
            infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
            label = "m3_exp_ph"
        ).value
    } else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .pointerInput(Unit) {
                var pullDown = 0f
                detectVerticalDragGestures(
                    onDragStart = { pullDown = 0f },
                    onVerticalDrag = { _, d -> if (d > 0) pullDown += d },
                    onDragEnd = { if (pullDown > 110f) state.onCollapse(); pullDown = 0f }
                )
            },
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
            Icon(Icons.Rounded.ArrowBack, null, tint = onBg, modifier = Modifier.size(28.dp).clickable { state.onCollapse() })
        }

        // Large rounded Expressive artwork
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(36.dp))
                .background(container),
            contentAlignment = Alignment.Center
        ) {
            if (state.bitmap != null) {
                Image(state.bitmap.asImageBitmap(), state.track.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Icon(Icons.Rounded.MusicNote, null, tint = primary, modifier = Modifier.size(72.dp))
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(state.track.title, color = onBg, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(state.track.artist, color = muted, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(
                    if (state.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    null,
                    tint = if (state.isFavorite) primary else muted,
                    modifier = Modifier.size(26.dp).clickable { state.onToggleFavorite() }
                )
            }

            // Live wavy M3 seekbar (flattens calmly when paused!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .pointerInput(safeDur) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragging = true; dragFrac = (posMs.toFloat() / safeDur).coerceIn(0f, 1f) },
                            onHorizontalDrag = { _, d -> dragFrac = (dragFrac + d / size.width.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            onDragEnd = { state.onSeekTo((dragFrac * safeDur).toLong()); dragging = false },
                            onDragCancel = { dragging = false }
                        )
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val midY = size.height / 2f
                    val splitX = size.width * prog
                    val amp = if (state.isPlaying) 7.dp.toPx() else 0f
                    val path = Path()
                    for (i in 0..72) {
                        val x = splitX * (i / 72f)
                        val y = midY + sin(x * 0.05f + wavePhase) * amp
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(path, primary, style = Stroke(5.dp.toPx(), cap = StrokeCap.Round))
                    drawLine(primary.copy(0.24f), Offset(splitX, midY), Offset(size.width, midY), 5.dp.toPx(), StrokeCap.Round)
                    drawCircle(primary, 9.dp.toPx(), Offset(splitX, midY))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatSkinTime(if (dragging) (dragFrac * safeDur).toLong() else posMs), color = muted, fontSize = 12.sp)
                Text(formatSkinTime(safeDur), color = muted, fontSize = 12.sp)
            }

            // Bold M3 Expressive controls
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(62.dp).clip(CircleShape).background(container).clickable { state.onPrev() },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.SkipPrevious, null, tint = onBg, modifier = Modifier.size(28.dp)) }

                Box(
                    modifier = Modifier
                        .size(width = 104.dp, height = 78.dp)
                        .clip(RoundedCornerShape(playCorner))
                        .background(primary)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { state.onTogglePlay() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Box(
                    modifier = Modifier.size(62.dp).clip(CircleShape).background(container).clickable { state.onNext() },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.SkipNext, null, tint = onBg, modifier = Modifier.size(28.dp)) }
            }

            // Expressive bottom action pill
            Surface(shape = CircleShape, color = container.copy(0.65f), modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                Row(modifier = Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Icon(Icons.Rounded.Shuffle, null, tint = if (state.shuffleEnabled) primary else muted, modifier = Modifier.size(22.dp).clickable { state.onToggleShuffle() })
                    Icon(Icons.Rounded.Repeat, null, tint = if (state.repeatEnabled) primary else muted, modifier = Modifier.size(22.dp).clickable { state.onToggleRepeat() })
                    Icon(if (state.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, null, tint = if (state.isFavorite) primary else muted, modifier = Modifier.size(22.dp).clickable { state.onToggleFavorite() })
                }
            }
        }
    }
}

/**
 * Bold tonal card track list matching Material Expressive (153174.jpg).
 */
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
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(top = 74.dp, start = 14.dp, end = 14.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text(tr(lang, "Поиск треков…", "Пошук треків…", "Search songs…")) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.primary) },
            singleLine = true,
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
        )
        LazyColumn(state = listState, contentPadding = PaddingValues(bottom = 168.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(tracks, key = { it.id }) { track ->
                val active = currentTrack?.id == track.id
                val fav = favoriteIds.contains(track.id)
                var bmp by remember(track.id) { mutableStateOf<Bitmap?>(HarmoniaMediaScanner.getCachedArt(track.id)) }
                LaunchedEffect(track.id) { if (bmp == null) bmp = HarmoniaMediaScanner.loadAlbumArt(context, track) }

                Surface(
                    onClick = { onTrackClick(track) },
                    shape = RoundedCornerShape(28.dp),
                    color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(0.62f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(58.dp).clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            if (bmp != null) Image(bmp!!.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            else Icon(Icons.Rounded.MusicNote, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.title, style = MaterialTheme.typography.titleMedium, color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(track.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(
                            if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            null,
                            tint = if (fav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp).clickable { onToggleFavorite(track) }
                        )
                    }
                }
            }
        }
    }
}
