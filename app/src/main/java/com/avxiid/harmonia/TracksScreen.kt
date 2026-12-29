package com.avxiid.harmonia

import android.graphics.Bitmap
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.ui.graphics.TransformOrigin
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
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun Modifier.matteGrainOverlay(intensity: Float, tintColor: Color): Modifier {
    val points = remember { val rng = Random(42); FloatArray(360) { rng.nextFloat() } }
    val strength = intensity.coerceIn(0f, 1f)
    return this.drawWithContent {
        drawContent()
        if (strength > 0.02f) {
            drawRect(color = tintColor.copy(alpha = strength * 0.08f))
            val dotColor = Color.White.copy(alpha = (strength * 0.07f).coerceAtMost(0.08f))
            var i = 0
            while (i + 1 < points.size) {
                drawCircle(dotColor, 1.1f, Offset(points[i] * size.width, points[i + 1] * size.height))
                i += 2
            }
        }
    }
}

@Composable
fun IconButtonCircle(icon: ImageVector, containerColor: Color = MaterialTheme.colorScheme.surfaceVariant, tint: Color = MaterialTheme.colorScheme.onSurface, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = CircleShape, color = containerColor, modifier = Modifier.size(42.dp)) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp)) }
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
    if (bitmap != null) Image(bitmap.asImageBitmap(), track.title, contentScale = ContentScale.Crop, modifier = Modifier.size(sizeDp.dp).clip(shape))
    else Box(modifier = Modifier.size(sizeDp.dp).clip(shape).background(Brush.linearGradient(listOf(Color(track.gradientColors.first), Color(track.gradientColors.second)))), contentAlignment = Alignment.Center) {
        Text(track.initials, color = Color.White, fontWeight = FontWeight.Black, fontSize = (sizeDp * 0.36f).sp)
    }
}

@OptIn(ExperimentalFoundationApi::class)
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
    motionProfile: HarmoniaMotionProfile,
    onSortChange: (TrackSort) -> Unit,
    onToggleSearch: () -> Unit,
    onSearchChange: (String) -> Unit,
    onRescan: () -> Unit,
    onTrackClick: (AudioTrack) -> Unit,
    onToggleFavorite: (AudioTrack) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sortMenuOpen by remember { mutableStateOf(false) }

    // Back button closes Sort menu before leaving the screen/app
    BackHandler(enabled = sortMenuOpen) { sortMenuOpen = false }

    val sortExpandRaw by animateFloatAsState(
        targetValue = if (sortMenuOpen) 1f else 0f,
        animationSpec = if (sortMenuOpen) motionProfile.sortOpenSpec else motionProfile.sortCloseSpec,
        label = "sort_gpu_morph"
    )
    val safeExpand = sortExpandRaw.coerceIn(0f, 1f)

    // Snapshot tracks list so content replacements with the same count still update immediately!
    val tracksSnapshot = tracks.toList()
    val filtered = remember(tracksSnapshot, showFavoritesOnly, searchQuery, favoriteIds, trackSort) {
        val base = tracksSnapshot.filter { t ->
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

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && motionProfile.effectiveBlurDp > 0.1f && safeExpand > 0.01f) {
        Modifier.blur((safeExpand * motionProfile.effectiveBlurDp).dp)
    } else Modifier

    val sortLabel = if (trackSort == TrackSort.RECENT) tr(lang, "Новые", "Нові", "Recent") else tr(lang, trackSort.ru, trackSort.uk, trackSort.en)

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().then(blurModifier)) {
            Row(modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 74.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(if (showFavoritesOnly) tr(lang, "Избранное", "Обране", "Favorites") else tr(lang, "Все треки", "Всі треки", "All tracks"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                    Text("${filtered.size}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Box(
                    modifier = Modifier
                        .graphicsLayer { alpha = (1f - safeExpand * 2.2f).coerceIn(0f, 1f) }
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
                IconButtonCircle(if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search, if (showSearch) accent.copy(0.22f) else MaterialTheme.colorScheme.surfaceVariant, if (showSearch) accent else MaterialTheme.colorScheme.onSurface, onToggleSearch)
                Spacer(Modifier.width(8.dp))
                IconButtonCircle(Icons.Rounded.Refresh, onClick = onRescan)
            }

            AnimatedVisibility(
                visible = showSearch,
                enter = expandVertically(motionProfile.searchExpandSpec) + expandHorizontally(expandFrom = Alignment.End, animationSpec = motionProfile.searchExpandSpec) + fadeIn(motionProfile.fadeInSpec),
                exit = shrinkHorizontally(shrinkTowards = Alignment.End, animationSpec = motionProfile.searchCollapseSpec) + shrinkVertically(motionProfile.searchCollapseSpec) + fadeOut(motionProfile.fadeOutSpec)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(tr(lang, "Поиск треков...", "Пошук треків...", "Search tracks...")) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = accent) },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent, unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant, focusedContainerColor = MaterialTheme.colorScheme.surface.copy(0.92f), unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(0.86f)),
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
                LazyColumn(state = listState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 168.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items = filtered, key = { it.id }, contentType = { "track_row" }) { track ->
                        val isSelected = currentTrack?.id == track.id
                        val isFav = favoriteIds.contains(track.id)
                        var rowBmp by remember(track.id) { mutableStateOf<Bitmap?>(null) }
                        val heartPop = remember(track.id) { Animatable(1f) }
                        LaunchedEffect(track.id) { rowBmp = HarmoniaMediaScanner.loadAlbumArt(context, track) }

                        Surface(
                            onClick = { onTrackClick(track) },
                            shape = RoundedCornerShape(24.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItemPlacement(animationSpec = spring(dampingRatio = 0.84f, stiffness = 360f))
                        ) {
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
                                                scope.launch { heartPop.animateTo(if (!isFav) 1.32f else 0.72f, tween(130)); heartPop.animateTo(1f, spring(0.55f, 420f)) }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) { Icon(if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, null, tint = if (isFav) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.6f), modifier = Modifier.size(20.dp).scale(heartPop.value)) }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (safeExpand > 0.005f) {
            Box(
                modifier = Modifier.fillMaxSize().zIndex(5f)
                    .background(Color.Black.copy(alpha = (0.24f * safeExpand).coerceIn(0f, 1f)))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { sortMenuOpen = false }
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 74.dp, end = 16.dp)
                    .zIndex(10f)
                    .graphicsLayer {
                        scaleX = 0.58f + 0.42f * safeExpand
                        scaleY = 0.42f + 0.58f * safeExpand
                        alpha = (safeExpand * 1.35f).coerceIn(0f, 1f)
                        transformOrigin = TransformOrigin(0.76f, 0f)
                    }
                    .width(236.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = motionProfile.glassAlpha.coerceAtLeast(0.88f)))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(28.dp))
                    .matteGrainOverlay(grainIntensity.coerceAtLeast(0.32f), MaterialTheme.colorScheme.surfaceVariant)
                    .padding(8.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    TrackSort.entries.forEachIndexed { idx, s ->
                        val active = s == trackSort
                        // Subtle GPU-only staggered reveal per sort item
                        val itemProgress = ((safeExpand - idx * 0.055f) / 0.65f).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    alpha = itemProgress
                                    translationY = (1f - itemProgress) * 14f
                                }
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSortChange(s); sortMenuOpen = false }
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
    glassAlpha: Float = 0.95f,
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
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = glassAlpha),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .border(1.dp, Color.White.copy(0.14f), RoundedCornerShape(28.dp))
            .matteGrainOverlay(grainIntensity, MaterialTheme.colorScheme.surface)
            .pointerInput(track.id) {
                detectHorizontalDragGestures(onDragStart = { dragAccum = 0f }, onHorizontalDrag = { _, d -> dragAccum += d }, onDragEnd = { when { dragAccum < -90f -> onNext(); dragAccum > 90f -> onPrev() }; dragAccum = 0f })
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
                ) { Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(22.dp)) }
                Spacer(Modifier.width(4.dp))
                Box(
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface.copy(0.95f))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onNext() },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.SkipNext, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp)) }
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
    glassAlpha: Float = 0.95f,
    onSelectIndex: (Int) -> Unit
) {
    var dragAccum by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = glassAlpha))
            .border(1.dp, Color.White.copy(0.14f), RoundedCornerShape(32.dp))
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
        val innerPadding = 6.dp
        val slotW = ((maxWidth - innerPadding * 2) / 4f).coerceAtLeast(48.dp)
        // Smooth shared gliding pill capsule across all 4 tabs!
        val pillX by animateDpAsState(targetValue = innerPadding + slotW * currentNavIndex.coerceIn(0, 3), animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f), label = "nav_glide_x")

        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Box(
                modifier = Modifier
                    .offset(x = pillX)
                    .width(slotW)
                    .height(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            )
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = innerPadding), verticalAlignment = Alignment.CenterVertically) {
                NavSlot(Modifier.width(slotW), Icons.Rounded.MusicNote, tr(lang, "Треки", "Треки", "Tracks"), currentNavIndex == 0) { onSelectIndex(0) }
                NavSlot(Modifier.width(slotW), Icons.Rounded.Favorite, if (favCount > 0) "$favCount" else tr(lang, "Любимые", "Обране", "Fav"), currentNavIndex == 1) { onSelectIndex(1) }
                NavSlot(Modifier.width(slotW), Icons.Rounded.Tune, tr(lang, "Опции", "Опції", "Options"), currentNavIndex == 2) { onSelectIndex(2) }
                NavSlot(Modifier.width(slotW), Icons.Rounded.Info, tr(lang, "Инфо", "Інфо", "Info"), currentNavIndex == 3) { onSelectIndex(3) }
            }
        }
    }
}

@Composable
private fun NavSlot(modifier: Modifier, icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val tint by animateColorAsState(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, tween(220), label = "nav_tint")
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
                    Text(label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
