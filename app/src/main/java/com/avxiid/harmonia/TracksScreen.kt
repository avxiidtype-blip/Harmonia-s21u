package com.avxiid.harmonia

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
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
            val dotAlpha = (strength * 0.07f).coerceAtMost(0.08f)
            val dotColor = Color.White.copy(alpha = dotAlpha)
            var i = 0
            while (i + 1 < points.size) {
                val x = points[i] * size.width
                val y = points[i + 1] * size.height
                drawCircle(color = dotColor, radius = 1.1f, center = Offset(x, y))
                i += 2
            }
        }
    }
}

@Composable
fun IconButtonCircle(icon: ImageVector, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.size(42.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun FilterPill(label: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
    }
}

@Composable
fun TrackCoverArt(
    track: AudioTrack,
    bitmap: Bitmap?,
    sizeDp: Int,
    cornerDp: Int = 16
) {
    val shape = RoundedCornerShape(cornerDp.dp)
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = track.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(sizeDp.dp).clip(shape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(shape)
                .background(Brush.linearGradient(listOf(Color(track.gradientColors.first), Color(track.gradientColors.second)))),
            contentAlignment = Alignment.Center
        ) {
            Text(text = track.initials, color = Color.White, fontWeight = FontWeight.Black, fontSize = (sizeDp * 0.36f).sp)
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

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (showFavoritesOnly) tr(lang, "Избранное", "Обране", "Favorites") else tr(lang, "Все треки", "Всі треки", "All tracks"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(text = "${filtered.size}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Box {
                Surface(onClick = { sortMenuOpen = true }, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Sort, null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (trackSort == TrackSort.RECENT) tr(lang, "Новые", "Нові", "Recent") else tr(lang, trackSort.ru, trackSort.uk, trackSort.en),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                DropdownMenu(expanded = sortMenuOpen, onDismissRequest = { sortMenuOpen = false }) {
                    TrackSort.entries.forEach { s ->
                        DropdownMenuItem(
                            text = { Text(tr(lang, s.ru, s.uk, s.en), fontWeight = if (s == trackSort) FontWeight.ExtraBold else FontWeight.SemiBold) },
                            trailingIcon = { if (s == trackSort) Icon(Icons.Rounded.Check, null, tint = accent, modifier = Modifier.size(18.dp)) },
                            onClick = { onSortChange(s); sortMenuOpen = false }
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            IconButtonCircle(Icons.Rounded.Search, onToggleSearch)
            Spacer(Modifier.width(8.dp))
            IconButtonCircle(Icons.Rounded.Refresh, onRescan)
        }

        if (showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(tr(lang, "Поиск треков...", "Пошук треків...", "Search tracks...")) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent, unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(if (showFavoritesOnly) Icons.Rounded.FavoriteBorder else Icons.Rounded.MusicNote, null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f), modifier = Modifier.size(44.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (showFavoritesOnly) tr(lang, "Пока нет избранных", "Поки немає обраних", "No favorites yet") else tr(lang, "Треки не найдены", "Треків не знайдено", "No tracks found"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            TrackCoverArt(track = track, bitmap = rowBmp, sizeDp = 52, cornerDp = 16)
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
                                // Strictly circular click target — ZERO square ripple!
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            onToggleFavorite(track)
                                            scope.launch {
                                                heartPop.animateTo(if (!isFav) 1.32f else 0.72f, tween(130))
                                                heartPop.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 420f))
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = null,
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
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .matteGrainOverlay(grainIntensity, MaterialTheme.colorScheme.surface)
            .pointerInput(track.id) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onHorizontalDrag = { _, dragAmount -> dragAccum += dragAmount },
                    onDragEnd = {
                        when {
                            dragAccum < -90f -> onNext()
                            dragAccum > 90f -> onPrev()
                        }
                        dragAccum = 0f
                    }
                )
            }
    ) {
        Column {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                TrackCoverArt(track = track, bitmap = bitmap, sizeDp = 46, cornerDp = 14)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(track.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(track.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    onClick = {
                        onTogglePlay()
                        scope.launch {
                            playPop.animateTo(0.86f, tween(90))
                            playPop.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 460f))
                        }
                    },
                    shape = CircleShape,
                    color = accent,
                    modifier = Modifier.size(40.dp).scale(playPop.value)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(Modifier.width(4.dp))
                Surface(onClick = onNext, shape = CircleShape, color = MaterialTheme.colorScheme.surface.copy(0.9f), modifier = Modifier.size(38.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.SkipNext, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                    }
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

    Surface(
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .matteGrainOverlay(grainIntensity, MaterialTheme.colorScheme.surfaceVariant)
            .pointerInput(currentNavIndex) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onHorizontalDrag = { _, dragAmount -> dragAccum += dragAmount },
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
    val scale by animateFloatAsState(if (selected) 1.04f else 1f, spring(0.72f, 420f), label = "nav_scale")

    Surface(onClick = onClick, shape = CircleShape, color = bg, modifier = Modifier.scale(scale)) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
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
