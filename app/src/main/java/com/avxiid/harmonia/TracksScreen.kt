package com.avxiid.harmonia

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp as lerpDp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun Modifier.matteGrainOverlay(intensity: Float, tintColor: Color): Modifier {
    val points = remember {
        val rng = Random(42)
        FloatArray(360) { rng.nextFloat() }
    }
    val strength = intensity.coerceIn(0f, 1f)
    return this.drawWithContent {
        drawContent()
        if (strength > 0.02f) {
            drawRect(color = tintColor.copy(alpha = strength * 0.08f))
            val dotColor = Color.White.copy(alpha = (strength * 0.07f).coerceAtMost(0.08f))
            var i = 0
            while (i + 1 < points.size) {
                drawCircle(color = dotColor, radius = 1.1f, center = Offset(points[i] * size.width, points[i + 1] * size.height))
                i += 2
            }
        }
    }
}

@Composable
fun IconButtonCircle(icon: ImageVector, containerColor: Color = MaterialTheme.colorScheme.surfaceVariant, tint: Color = MaterialTheme.colorScheme.onSurface, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = CircleShape, color = containerColor, modifier = Modifier.size(42.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun FilterPill(label: String, active: Boolean, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = CircleShape, color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp))
    }
}

@Composable
fun TrackCoverArt(track: AudioTrack, bitmap: Bitmap?, sizeDp: Int, cornerDp: Int = 16) {
    val shape = RoundedCornerShape(cornerDp.dp)
    if (bitmap != null) {
        Image(bitmap.asImageBitmap(), track.title, contentScale = ContentScale.Crop, modifier = Modifier.size(sizeDp.dp).clip(shape))
    } else {
        Box(
            modifier = Modifier.size(sizeDp.dp).clip(shape).background(Brush.linearGradient(listOf(Color(track.gradientColors.first), Color(track.gradientColors.second)))),
            contentAlignment = Alignment.Center
        ) {
            Text(track.initials, color = Color.White, fontWeight = FontWeight.Black, fontSize = (sizeDp * 0.36f).sp)
        }
    }
}

@Composable
fun TracksScreen(
    tracks: List<AudioTrack>,
    currentTrack: AudioTrack?,
    favoriteIds: Set<Long>,
    showFavoritesOnly: Boolean,
    trackSort: TrackSort,
    showSearch: Boolean,
    searchQuery: String,
    listState: LazyListState,
    lang: AppLang,
    accent: Color,
    grainIntensity: Float,
    blurIntensity: Float = 20f,
    onSortChange: (TrackSort) -> Unit,
    onToggleSearch: () -> Unit,
    onSearchChange: (String) -> Unit,
    onRescan: () -> Unit,
    onTrackClick: (AudioTrack) -> Unit,
    onToggleFavorite: (AudioTrack) -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    var sortMenuOpen by remember { mutableStateOf(false) }

    // Measured root-relative pill geometry for true single-container morphing!
    var rootPos by remember { mutableStateOf(Offset.Zero) }
    var pillPos by remember { mutableStateOf(Offset.Zero) }
    var pillSize by remember { mutableStateOf(IntSize(240, 96)) }

    val sortExpand by animateFloatAsState(
        targetValue = if (sortMenuOpen) 1f else 0f,
        animationSpec = if (sortMenuOpen) spring(dampingRatio = 0.84f, stiffness = 340f) else tween(260, easing = FastOutSlowInEasing),
        label = "sort_morph"
    )

    val filtered = remember(tracks.size, showFavoritesOnly, searchQuery, favoriteIds, trackSort) {
        val base = tracks.filter { t ->
            val okFav = !showFavoritesOnly || favoriteIds.contains(t.id)
            val q = searchQuery.trim().lowercase()
            val okQ = q.isEmpty() || t.title.lowercase().contains(q) || t.artist.lowercase().contains(q)
            okFav && okQ
        }
        when (trackSort) {
            TrackSort.RECENT -> base.sortedByDescending { it.dateAddedSec }
            TrackSort.AZ -> base.sortedBy { it.title.lowercase() }
            TrackSort.ZA -> base.sortedByDescending { it.title.lowercase() }
            TrackSort.ARTIST -> base.sortedBy { it.artist.lowercase() }
            TrackSort.LONGEST -> base.sortedByDescending { it.durationMs }
            TrackSort.SHORTEST -> base.sortedBy { it.durationMs }
        }
    }

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && sortExpand > 0.01f) {
        Modifier.blur((sortExpand * (blurIntensity * 0.55f).coerceIn(6f, 20f)).dp)
    } else Modifier

    val sortLabel = if (trackSort == TrackSort.RECENT) tr(lang, "Новые", "Нові", "Recent") else tr(lang, trackSort.ru, trackSort.uk, trackSort.en)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { rootPos = it.positionInRoot() }
    ) {
        val maxW = maxWidth
        Column(modifier = Modifier.fillMaxSize().then(blurModifier)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(if (showFavoritesOnly) tr(lang, "Избранное", "Обране", "Favorites") else tr(lang, "Все треки", "Всі треки", "All tracks"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                    Text("${filtered.size}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                // Original pill stays in layout; hides cleanly as the morphing container takes over
                Box(
                    modifier = Modifier
                        .onGloballyPositioned {
                            pillPos = it.positionInRoot() - rootPos
                            pillSize = it.size
                        }
                        .alpha(if (sortExpand > 0.01f) 0f else 1f)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { sortMenuOpen = true }
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Sort, null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(sortLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                    }
                }
                Spacer(Modifier.width(8.dp))
                IconButtonCircle(
                    icon = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                    containerColor = if (showSearch) accent.copy(0.22f) else MaterialTheme.colorScheme.surfaceVariant,
                    tint = if (showSearch) accent else MaterialTheme.colorScheme.onSurface,
                    onClick = onToggleSearch
                )
                Spacer(Modifier.width(8.dp))
                IconButtonCircle(Icons.Rounded.Refresh, onClick = onRescan)
            }

            // Smooth search bar pulling straight out of the search loupe!
            AnimatedVisibility(
                visible = showSearch,
                enter = expandVertically(tween(220, easing = FastOutSlowInEasing)) +
                    expandHorizontally(expandFrom = Alignment.End, animationSpec = spring(0.84f, 380f)) +
                    fadeIn(tween(180)),
                exit = shrinkHorizontally(shrinkTowards = Alignment.End, animationSpec = tween(220, easing = FastOutSlowInEasing)) +
                    shrinkVertically(tween(220, easing = FastOutSlowInEasing)) +
                    fadeOut(tween(140))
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
                        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(0.92f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(0.86f)
                    ),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(if (showFavoritesOnly) Icons.Rounded.FavoriteBorder else Icons.Rounded.MusicNote, null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f), modifier = Modifier.size(44.dp))
                        Spacer(Modifier.height(10.dp))
                        Text(if (showFavoritesOnly) tr(lang, "Пока нет избранных", "Поки немає обраних", "No favorites yet") else tr(lang, "Треки не найдены", "Треків не знайдено", "No tracks found"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 148.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = filtered, key = { it.id }, contentType = { "track_row" }) { track ->
                        val isSelected = currentTrack?.id == track.id
                        val isFav = favoriteIds.contains(track.id)
                        var rowBmp by remember(track.id) { mutableStateOf<Bitmap?>(null) }
                        val heartPop = remember(track.id) { Animatable(1f) }
                        LaunchedEffect(track.id) { rowBmp = HarmoniaMediaScanner.loadAlbumArt(context, track) }

                        Surface(onClick = { onTrackClick(track) }, shape = RoundedCornerShape(24.dp), color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                TrackCoverArt(track, rowBmp, 52, 16)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(track.title, style = MaterialTheme.typography.bodyLarge, color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Spacer(Modifier.height(2.dp))
                                    Text(track.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Surface(shape = CircleShape, color = if (track.qualityLabel == "LOSSLESS") accent.copy(0.22f) else MaterialTheme.colorScheme.surfaceVariant) {
                                        Text("${track.extension} · ${track.qualityLabel}", style = MaterialTheme.typography.labelSmall, color = if (track.qualityLabel == "LOSSLESS") accent else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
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
                                        Icon(if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, null, tint = if (isFav) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.6f), modifier = Modifier.size(20.dp).scale(heartPop.value))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Single-container seamless morph: "Новые" pill <-> frosted blurred mini-list!
        if (sortExpand > 0.005f) {
            // Soft frosted scrim to tap outside & close
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(5f)
                    .background(Color.Black.copy(alpha = 0.24f * sortExpand))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { sortMenuOpen = false }
            )

            val startW = with(density) { pillSize.width.toDp() }.coerceAtLeast(88.dp)
            val startH = with(density) { pillSize.height.toDp() }.coerceAtLeast(36.dp)
            val endW = 240.dp
            val endH = 296.dp
            val endX = with(density) { (maxW - endW - 16.dp).toPx() }.coerceAtLeast(16f)
            val startX = pillPos.x
            val startY = pillPos.y
            val endY = (startY + 4f).coerceAtLeast(8f)

            val curX = startX + (endX - startX) * sortExpand
            val curY = startY + (endY - startY) * sortExpand
            val curW = lerpDp(startW, endW, sortExpand)
            val curH = lerpDp(startH, endH, sortExpand)
            val curCorner = lerpDp(22.dp, 28.dp, sortExpand)
            val curBg = lerp(
                MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                sortExpand
            )

            val pillContentAlpha = (1f - sortExpand * 3.2f).coerceIn(0f, 1f)
            val listContentAlpha = ((sortExpand - 0.22f) / 0.78f).coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .zIndex(10f)
                    .offset { IntOffset(curX.roundToInt(), curY.roundToInt()) }
                    .size(width = curW, height = curH)
                    .clip(RoundedCornerShape(curCorner))
                    .background(curBg)
                    .border(1.dp, Color.White.copy(alpha = 0.14f * sortExpand), RoundedCornerShape(curCorner))
                    .matteGrainOverlay(grainIntensity.coerceAtLeast(0.35f) * sortExpand, MaterialTheme.colorScheme.surfaceVariant)
            ) {
                // Pill label smoothly dissolves into the expanding list
                if (pillContentAlpha > 0.01f) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .alpha(pillContentAlpha)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Sort, null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(sortLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                    }
                }

                // List items smoothly materialize inside the exact same morphing box
                if (listContentAlpha > 0.01f) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(listContentAlpha)
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
                    ) {
                        TrackSort.entries.forEach { s ->
                            val active = s == trackSort
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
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
}

@Composable
fun MiniPlayerBar(
    track: AudioTrack,
    bitmap: Bitmap?,
    isPlaying: Boolean,
    progressProvider: () -> Float,
    accent: Color,
    grainIntensity: Float,
    onOpen: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit
) {
    var dragAccum by remember { mutableFloatStateOf(0f) }
    val playPop = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.86f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .border(1.dp, Color.White.copy(0.10f), RoundedCornerShape(28.dp))
            .matteGrainOverlay(grainIntensity, MaterialTheme.colorScheme.surface)
            .pointerInput(track.id) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onHorizontalDrag = { _, d -> dragAccum += d },
                    onDragEnd = { when { dragAccum < -90f -> onNext(); dragAccum > 90f -> onPrev() }; dragAccum = 0f }
                )
            }
    ) {
        Column {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                TrackCoverArt(track, bitmap, 46, 14)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(track.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(track.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier.size(40.dp).scale(playPop.value).clip(CircleShape).background(accent)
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
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface.copy(0.9f))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onNext() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.SkipNext, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                }
            }
            Canvas(modifier = Modifier.fillMaxWidth().height(3.dp)) {
                val p = progressProvider().coerceIn(0f, 1f)
                drawRect(color = accent.copy(0.2f), size = size)
                drawRect(color = accent, size = Size(size.width * p, size.height))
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
    onSelectIndex: (Int) -> Unit
) {
    var dragAccum by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.86f))
            .border(1.dp, Color.White.copy(0.10f), RoundedCornerShape(32.dp))
            .matteGrainOverlay(grainIntensity, MaterialTheme.colorScheme.surfaceVariant)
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
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            NavPill(Icons.Rounded.MusicNote, tr(lang, "Треки", "Треки", "Tracks"), currentNavIndex == 0) { onSelectIndex(0) }
            NavPill(Icons.Rounded.Favorite, if (favCount > 0) "$favCount" else tr(lang, "Любимые", "Обране", "Fav"), currentNavIndex == 1) { onSelectIndex(1) }
            NavPill(Icons.Rounded.Tune, tr(lang, "Опции", "Опції", "Options"), currentNavIndex == 2) { onSelectIndex(2) }
            NavPill(Icons.Rounded.Info, tr(lang, "Инфо", "Інфо", "Info"), currentNavIndex == 3) { onSelectIndex(3) }
        }
    }
}

@Composable
private fun NavPill(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent, tween(220), label = "nav_bg")
    val tint by animateColorAsState(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, tween(220), label = "nav_tint")
    val scale by animateFloatAsState(if (selected) 1.03f else 1f, spring(0.75f, 400f), label = "nav_scale")

    Box(
        modifier = Modifier
            .scale(scale)
            .clip(CircleShape)
            .background(bg)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClick() }
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
            AnimatedVisibility(visible = selected, enter = expandHorizontally(spring(0.8f, 380f)) + fadeIn(tween(180)), exit = shrinkHorizontally(tween(160)) + fadeOut(tween(120))) {
                Row {
                    Spacer(Modifier.width(6.dp))
                    Text(label, style = MaterialTheme.typography.labelLarge, color = tint, maxLines = 1)
                }
            }
        }
    }
}
