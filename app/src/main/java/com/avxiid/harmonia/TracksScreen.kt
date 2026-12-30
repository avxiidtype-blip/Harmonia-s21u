package com.avxiid.harmonia

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.hazeChild
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun IconButtonCircle(
    icon: ImageVector,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Surface(onClick = onClick, shape = CircleShape, color = containerColor, modifier = Modifier.size(42.dp)) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp)) }
    }
}

@Composable
fun FilterPill(label: String, active: Boolean, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = CircleShape, color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
    }
}

/**
 * Clean tonal accent placeholder with minimalist waveform glyph (replaces random rainbow squares).
 */
@Composable
fun TrackCoverArt(
    track: AudioTrack,
    bitmap: Bitmap?,
    sizeDp: Int,
    cornerDp: Int = 16,
    accent: Color = MaterialTheme.colorScheme.primary
) {
    val shape = RoundedCornerShape(cornerDp.dp)
    if (bitmap != null) {
        Image(
            bitmap.asImageBitmap(),
            track.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(sizeDp.dp).clip(shape)
        )
    } else {
        val bgTop = accent.copy(alpha = 0.24f)
        val bgBot = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f)
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(shape)
                .background(Brush.linearGradient(listOf(bgTop, bgBot)))
                .border(1.dp, accent.copy(alpha = 0.20f), shape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size((sizeDp * 0.46f).dp)) {
                val barCount = 4
                val gap = size.width * 0.14f
                val bw = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(2f)
                val heights = floatArrayOf(0.45f, 0.96f, 0.68f, 0.38f)
                for (i in 0 until barCount) {
                    val h = size.height * heights[i]
                    drawRoundRect(
                        color = accent.copy(alpha = 0.85f),
                        topLeft = Offset(i * (bw + gap), (size.height - h) / 2f),
                        size = Size(bw, h),
                        cornerRadius = CornerRadius(bw / 2f, bw / 2f)
                    )
                }
            }
        }
    }
}

@Composable
private fun NowPlayingMiniBars(accent: Color, isPlaying: Boolean) {
    val phase = if (isPlaying) {
        rememberInfiniteTransition(label = "np_bars").animateFloat(
            0f, 6.28318f,
            infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "np_phase"
        ).value
    } else 0f

    Canvas(modifier = Modifier.size(width = 16.dp, height = 14.dp)) {
        val count = 3
        val gap = 2.5.dp.toPx()
        val bw = ((size.width - gap * (count - 1)) / count).coerceAtLeast(2f)
        for (i in 0 until count) {
            val hFrac = if (isPlaying) 0.32f + 0.68f * abs(sin(phase + i * 1.15f)) else 0.35f + (i % 2) * 0.22f
            val h = size.height * hFrac
            drawRoundRect(
                color = accent,
                topLeft = Offset(i * (bw + gap), size.height - h),
                size = Size(bw, h),
                cornerRadius = CornerRadius(bw / 2f, bw / 2f)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TracksScreen(
    filteredTracks: List<AudioTrack>,
    currentTrack: AudioTrack?,
    isPlaying: Boolean,
    favoriteIds: Set<Long>,
    showFavoritesOnly: Boolean,
    trackSort: TrackSort,
    showSearch: Boolean,
    searchQuery: String,
    listState: LazyListState,
    lang: AppLang,
    accent: Color,
    grainIntensity: Float,
    motionProfile: HarmoniaMotionProfile,
    hazeState: HazeState? = null,
    onSortChange: (TrackSort) -> Unit,
    onToggleSearch: () -> Unit,
    onSearchChange: (String) -> Unit,
    onRescan: () -> Unit,
    onTrackClick: (AudioTrack) -> Unit,
    onToggleFavorite: (AudioTrack) -> Unit,
    cardCornerDp: Float = 24f,
    artCornerDp: Float = 16f,
    showQualityBadge: Boolean = true,
    oledDimCovers: Boolean = false,
    listDensity: ListDensity = ListDensity.STANDARD,
    showAlbumInList: Boolean = false,
    onPlayRandom: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sortMenuOpen by remember { mutableStateOf(false) }
    BackHandler(enabled = sortMenuOpen) { sortMenuOpen = false }

    val sortExpandRaw by animateFloatAsState(
        targetValue = if (sortMenuOpen) 1f else 0f,
        animationSpec = if (sortMenuOpen) motionProfile.sortOpenSpec else motionProfile.sortCloseSpec,
        label = "sort_gpu_morph"
    )
    val safeExpand = sortExpandRaw.coerceIn(0f, 1f)
    val sortLabel = if (trackSort == TrackSort.RECENT) tr(lang, "Новые", "Нові", "Recent") else tr(lang, trackSort.ru, trackSort.uk, trackSort.en)

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 74.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (showFavoritesOnly) tr(lang, "Избранное", "Обране", "Favorites") else tr(lang, "Все треки", "Всі треки", "All tracks"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text("${filteredTracks.size}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box(
                    modifier = Modifier
                        .height(42.dp)
                        .graphicsLayer { alpha = (1f - safeExpand * 2.2f).coerceIn(0f, 1f) }
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { sortMenuOpen = true }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Sort, null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(sortLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                    }
                }
                Spacer(Modifier.width(8.dp))
                IconButtonCircle(
                    if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                    if (showSearch) accent.copy(0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
                    if (showSearch) accent else MaterialTheme.colorScheme.onSurface,
                    onToggleSearch
                )
                Spacer(Modifier.width(8.dp))
                IconButtonCircle(Icons.Rounded.Shuffle, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f), accent, onClick = onPlayRandom)
                Spacer(Modifier.width(8.dp))
                IconButtonCircle(Icons.Rounded.Refresh, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f), onClick = onRescan)
            }

            AnimatedVisibility(
                visible = showSearch,
                enter = expandVertically(motionProfile.searchExpandSpec, expandFrom = Alignment.Top) + fadeIn(tween(240, easing = FastOutSlowInEasing)),
                exit = shrinkVertically(motionProfile.searchCollapseSpec, shrinkTowards = Alignment.Top) + fadeOut(tween(160, easing = FastOutSlowInEasing))
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(tr(lang, "Поиск треков...", "Пошук треків...", "Search tracks...")) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = accent) },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(0.86f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(0.76f)
                    ),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            if (filteredTracks.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            if (showFavoritesOnly) Icons.Rounded.FavoriteBorder else Icons.Rounded.MusicNote,
                            null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f),
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            if (showFavoritesOnly) tr(lang, "Пока нет избранных", "Поки немає обраних", "No favorites yet") else tr(lang, "Треки не найдены", "Треків не знайдено", "No tracks found"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 168.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = filteredTracks, key = { it.id }, contentType = { "track_row" }) { track ->
                        val isSelected = currentTrack?.id == track.id
                        val isFav = favoriteIds.contains(track.id)
                        // Instant synchronous cache read -> zero 1-frame flashing on scroll or tab return
                        var rowBmp by remember(track.id) { mutableStateOf(HarmoniaMediaScanner.getCachedArt(track.id)) }
                        val heartPop = remember(track.id) { Animatable(1f) }
                        LaunchedEffect(track.id) {
                            if (rowBmp == null) rowBmp = HarmoniaMediaScanner.loadAlbumArt(context, track)
                        }

                        Surface(
                            onClick = { onTrackClick(track) },
                            shape = RoundedCornerShape(cardCornerDp.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.90f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (isSelected) Modifier.border(1.dp, accent.copy(0.35f), RoundedCornerShape(cardCornerDp.dp)) else Modifier)
                                .harmoniaPhysicalPress(motionProfile.isExtreme).animateItemPlacement(spring(dampingRatio = if (motionProfile.isExtreme) 0.56f else 0.84f, stiffness = 360f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = listDensity.vPadDp.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box { TrackCoverArt(track, rowBmp, listDensity.coverDp, artCornerDp.toInt(), accent = accent); if (oledDimCovers && rowBmp != null) Box(Modifier.matchParentSize().clip(RoundedCornerShape(artCornerDp.toInt().dp)).background(Color.Black.copy(alpha = 0.28f))) }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (isSelected) {
                                            NowPlayingMiniBars(accent = accent, isPlaying = isPlaying)
                                            Spacer(Modifier.width(7.dp))
                                        }
                                        Text(
                                            track.title,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        if (showAlbumInList && track.album.isNotBlank()) "${track.artist} · ${track.album}" else track.artist,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    if (showQualityBadge) {
                                        Surface(shape = CircleShape, color = if (track.qualityLabel == "LOSSLESS") accent.copy(0.22f) else MaterialTheme.colorScheme.surfaceVariant) {
                                            Text(
                                                "${track.extension} · ${track.qualityLabel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (track.qualityLabel == "LOSSLESS") accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Box(
                                        modifier = Modifier.size(30.dp).clip(CircleShape)
                                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                                                onToggleFavorite(track)
                                                scope.launch {
                                                    heartPop.animateTo(if (!isFav) 1.32f else 0.72f, tween(130))
                                                    heartPop.animateTo(1f, spring(0.55f, 420f))
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            null,
                                            tint = if (isFav) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.6f),
                                            modifier = Modifier.size(20.dp).scale(heartPop.value)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Frosted Haze Sort Menu (blurs content passing behind cleanly on GPU)
        if (safeExpand > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(5f)
                    .background(Color.Black.copy(alpha = (0.20f * safeExpand).coerceIn(0f, 1f)))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { sortMenuOpen = false }
            )
            val sortShape = RoundedCornerShape(28.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 74.dp, end = 16.dp)
                    .zIndex(10f)
                    .graphicsLayer {
                        scaleX = 0.72f + 0.28f * safeExpand
                        scaleY = 0.58f + 0.42f * safeExpand
                        alpha = (safeExpand * 1.4f).coerceIn(0f, 1f)
                        transformOrigin = TransformOrigin(0.78f, 0f)
                    }
                    .width(236.dp)
                    .clip(sortShape)
                    .border(1.dp, accent.copy(alpha = 0.24f), sortShape)
            ) {
                // Pure GPU frosted surface + photographic grain (avoids Haze 0.7.3 coordinate-offset bug under scaleX/scaleY!)
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.93f))
                        .matteGrainOverlay(grainIntensity.coerceAtLeast(0.55f), MaterialTheme.colorScheme.surfaceVariant)
                )
                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    TrackSort.entries.forEachIndexed { idx, s ->
                        val active = s == trackSort
                        val itemProgress = ((safeExpand - idx * 0.055f) / 0.65f).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer { alpha = itemProgress; translationY = (1f - itemProgress) * 14f }
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (active) MaterialTheme.colorScheme.primaryContainer.copy(0.86f) else Color.Transparent)
                                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                                    onSortChange(s)
                                    sortMenuOpen = false
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(tr(lang, s.ru, s.uk, s.en), style = MaterialTheme.typography.titleSmall, color = if (active) accent else MaterialTheme.colorScheme.onSurface, maxLines = 1)
                            if (active) Icon(Icons.Rounded.Check, null, tint = accent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MiniPlayerBar(
    track: AudioTrack,
    bitmap: Bitmap?,
    isPlaying: Boolean,
    progressProvider: () -> Float,
    accent: Color,
    grainIntensity: Float,
    glassAlpha: Float = 0.72f,
    hazeState: HazeState? = null,
    blurDp: Float = 18f,
    noiseFactor: Float = 0.16f,
    onOpen: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit
) {
    var dragAccum by remember { mutableFloatStateOf(0f) }
    val playPop = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(shape)
            .border(1.dp, accent.copy(0.22f), shape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onOpen() }
            .pointerInput(track.id) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onHorizontalDrag = { _, d -> dragAccum += d },
                    onDragEnd = { when { dragAccum < -90f -> onNext(); dragAccum > 90f -> onPrev() }; dragAccum = 0f }
                )
            }
            .pointerInput(Unit) {
                var pullUp = 0f
                detectVerticalDragGestures(
                    onDragStart = { pullUp = 0f },
                    onVerticalDrag = { _, d -> if (d < 0f) pullUp += -d },
                    onDragEnd = { if (pullUp > 55f) onOpen(); pullUp = 0f }
                )
            }
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(
                    if (hazeState != null && blurDp > 0.1f) {
                        Modifier.hazeChild(
                            state = hazeState,
                            shape = shape,
                            style = HazeStyle(
                                tint = MaterialTheme.colorScheme.surface.copy(alpha = glassAlpha.coerceIn(0.42f, 0.80f)),
                                blurRadius = blurDp.coerceAtLeast(18f).dp,
                                noiseFactor = noiseFactor
                            )
                        )
                    } else Modifier.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f))
                )
                .matteGrainOverlay(grainIntensity.coerceAtLeast(0.42f), MaterialTheme.colorScheme.surface)
        )
        Column {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                AnimatedContent(
                    targetState = Pair(track.id, bitmap),
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                    label = "mini_cover_swap"
                ) { (_, bmp) ->
                    TrackCoverArt(track, bmp, 46, 14, accent = accent)
                }
                Spacer(Modifier.width(12.dp))
                AnimatedContent(
                    targetState = track.id,
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(140)) },
                    label = "mini_title_swap",
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(track.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(track.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .scale(playPop.value)
                        .clip(CircleShape)
                        .background(accent)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                            onTogglePlay()
                            scope.launch { playPop.animateTo(0.86f, tween(90)); playPop.animateTo(1f, spring(0.6f, 460f)) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(0.88f))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onNext() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.SkipNext, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                }
            }
            Canvas(modifier = Modifier.fillMaxWidth().height(3.dp)) {
                val p = progressProvider().coerceIn(0f, 1f)
                drawRect(accent.copy(0.2f), size = size)
                drawRect(accent, size = Size(size.width * p, size.height))
            }
        }
    }
}

@Composable
fun HarmoniaBottomNav(
    currentNavIndex: Int,
    favCount: Int,
    lang: AppLang,
    grainIntensity: Float = 0.4f,
    glassAlpha: Float = 0.72f,
    hazeState: HazeState? = null,
    blurDp: Float = 18f,
    noiseFactor: Float = 0.16f,
    onSelectIndex: (Int) -> Unit
) {
    var dragAccum by remember { mutableFloatStateOf(0f) }
    val shape = RoundedCornerShape(32.dp)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(shape)
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f), shape)
            .pointerInput(currentNavIndex) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onHorizontalDrag = { _, d -> dragAccum += d },
                    onDragEnd = {
                        when {
                            dragAccum < -60f && currentNavIndex < 3 -> onSelectIndex(currentNavIndex + 1)
                            dragAccum > 60f && currentNavIndex > 0 -> onSelectIndex(currentNavIndex - 1)
                        }
                        dragAccum = 0f
                    }
                )
            }
    ) {
        val innerPadding = 6.dp
        val slotW = ((maxWidth - innerPadding * 2) / 4f).coerceAtLeast(48.dp)
        val pillX by animateDpAsState(targetValue = innerPadding + slotW * currentNavIndex.coerceIn(0, 3), animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f), label = "nav_glide_x")
        val favLabel = when { favCount > 99 -> "99+"; favCount > 0 -> "$favCount"; else -> tr(lang, "Любимые", "Обране", "Fav") }

        val pillBg = MaterialTheme.colorScheme.primaryContainer
        val activeTint = if (pillBg.luminance() > 0.45f) {
            if (MaterialTheme.colorScheme.primary.luminance() > 0.65f) Color(0xFF161618) else MaterialTheme.colorScheme.primary
        } else {
            if (MaterialTheme.colorScheme.primary.luminance() < 0.35f) Color(0xFFF6F6F8) else MaterialTheme.colorScheme.primary
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .then(
                        if (hazeState != null && blurDp > 0.1f) {
                            Modifier.hazeChild(
                                state = hazeState,
                                shape = shape,
                                style = HazeStyle(
                                    tint = MaterialTheme.colorScheme.surface.copy(alpha = glassAlpha.coerceIn(0.42f, 0.80f)),
                                    blurRadius = blurDp.coerceAtLeast(18f).dp,
                                    noiseFactor = noiseFactor
                                )
                            )
                        } else Modifier.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))
                    )
                    .matteGrainOverlay(grainIntensity.coerceAtLeast(0.42f), MaterialTheme.colorScheme.surfaceVariant)
            )
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Box(modifier = Modifier.offset(x = pillX).width(slotW).height(38.dp).clip(CircleShape).background(pillBg.copy(alpha = 0.96f)))
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = innerPadding), verticalAlignment = Alignment.CenterVertically) {
                    NavSlot(Modifier.width(slotW), Icons.Rounded.MusicNote, tr(lang, "Треки", "Треки", "Tracks"), currentNavIndex == 0, activeTint) { onSelectIndex(0) }
                    NavSlot(Modifier.width(slotW), Icons.Rounded.Favorite, favLabel, currentNavIndex == 1, activeTint) { onSelectIndex(1) }
                    NavSlot(Modifier.width(slotW), Icons.Rounded.Tune, tr(lang, "Опции", "Опції", "Options"), currentNavIndex == 2, activeTint) { onSelectIndex(2) }
                    NavSlot(Modifier.width(slotW), Icons.Rounded.Info, tr(lang, "Инфо", "Інфо", "Info"), currentNavIndex == 3, activeTint) { onSelectIndex(3) }
                }
            }
        }
    }
}

@Composable
private fun NavSlot(modifier: Modifier, icon: ImageVector, label: String, selected: Boolean, activeTint: Color, onClick: () -> Unit) {
    val tint by animateColorAsState(if (selected) activeTint else MaterialTheme.colorScheme.onSurfaceVariant, tween(220), label = "nav_tint")
    val scale by animateFloatAsState(if (selected) 1.08f else 0.96f, spring(0.68f, 400f), label = "nav_scale")

    Box(
        modifier = modifier
            .height(38.dp)
            .scale(scale)
            .clip(CircleShape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(19.dp))
            AnimatedVisibility(visible = selected, enter = fadeIn(tween(180)), exit = fadeOut(tween(120))) {
                Row {
                    Spacer(Modifier.width(4.dp))
                    Text(label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
