package com.avxiid.harmonia.skins

import android.graphics.Bitmap
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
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
fun SkinImmersedPlayer(state: PlayerSkinState) {
    val context = LocalContext.current
    val coverScale by animateFloatAsState(
        targetValue = if (state.isPlaying) 1f else 0.94f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "immersed_cover_scale"
    )
    var vol by remember { mutableFloatStateOf(getMediaVolumeFraction(context)) }
    val safeDur = state.durationMs.coerceAtLeast(1L)
    val posMs = state.positionProvider().coerceIn(0L, safeDur)
    var isDragging by remember { mutableStateOf(false) }
    var dragFrac by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101318))
            .pointerInput(Unit) {
                var pullDown = 0f
                detectVerticalDragGestures(
                    onDragStart = { pullDown = 0f },
                    onVerticalDrag = { _, d -> if (d > 0) pullDown += d },
                    onDragEnd = { if (pullDown > 110f) state.onCollapse(); pullDown = 0f }
                )
            }
    ) {
        // Full-bleed dissolving cover backdrop
        if (state.bitmap != null) {
            Image(
                bitmap = state.bitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.15f
                        scaleY = 1.15f
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            renderEffect = RenderEffect.createBlurEffect(68f, 68f, Shader.TileMode.CLAMP).asComposeRenderEffect()
                        }
                    }
            )
            // Crisp upper cover art fading smoothly into the blurred lower deck
            Image(
                bitmap = state.bitmap.asImageBitmap(),
                contentDescription = state.track.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(470.dp)
                    .scale(coverScale)
                    .align(Alignment.TopCenter)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Black.copy(alpha = 0.25f),
                            0.38f to Color.Transparent,
                            0.55f to Color(0xCC12161D),
                            0.74f to Color(0xEE101318),
                            1.0f to Color(0xFF0C0F14)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.45f))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { state.onCollapse() }
                )
            }

            Spacer(Modifier.weight(1f))

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(state.track.title, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(state.track.artist, color = Color.White.copy(0.76f), fontSize = 17.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(0.16f))
                            .clickable { state.onToggleFavorite() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (state.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Thin clean Apple-style progress bar
                Slider(
                    value = if (isDragging) dragFrac else (posMs.toFloat() / safeDur).coerceIn(0f, 1f),
                    onValueChange = { isDragging = true; dragFrac = it },
                    onValueChangeFinished = { state.onSeekTo((dragFrac * safeDur).toLong()); isDragging = false },
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color.White,
                        inactiveTrackColor = Color.White.copy(0.28f)
                    )
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    val cur = if (isDragging) (dragFrac * safeDur).toLong() else posMs
                    Text(formatSkinTime(cur), color = Color.White.copy(0.66f), fontSize = 12.sp)
                    Text("-${formatSkinTime((safeDur - cur).coerceAtLeast(0L))}", color = Color.White.copy(0.66f), fontSize = 12.sp)
                }

                Spacer(Modifier.height(10.dp))

                // Bold frameless transport icons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.FastRewind,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(46.dp).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { state.onPrev() }
                    )
                    Icon(
                        if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(58.dp).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { state.onTogglePlay() }
                    )
                    Icon(
                        Icons.Rounded.FastForward,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(46.dp).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { state.onNext() }
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Real hardware volume bar
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.VolumeDown, null, tint = Color.White.copy(0.65f), modifier = Modifier.size(20.dp))
                    Slider(
                        value = vol,
                        onValueChange = { vol = it; setMediaVolumeFraction(context, it) },
                        modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
                        colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color.White.copy(0.92f), inactiveTrackColor = Color.White.copy(0.24f))
                    )
                    Icon(Icons.Rounded.VolumeUp, null, tint = Color.White.copy(0.65f), modifier = Modifier.size(20.dp))
                }

                // Bottom clean mode row
                Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceAround) {
                    Icon(Icons.Rounded.Shuffle, null, tint = if (state.shuffleEnabled) ImmersedAccent else Color.White.copy(0.55f), modifier = Modifier.size(24.dp).clickable { state.onToggleShuffle() })
                    Icon(Icons.Rounded.Repeat, null, tint = if (state.repeatEnabled) ImmersedAccent else Color.White.copy(0.55f), modifier = Modifier.size(24.dp).clickable { state.onToggleRepeat() })
                }
            }
        }
    }
}

/**
 * Clean Apple-inspired track list for the Immersed skin (no Material You, crisp hairline dividers).
 */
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
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = if (isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7),
                unfocusedContainerColor = if (isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)
            ),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
        )
        LazyColumn(state = listState, contentPadding = PaddingValues(bottom = 168.dp), modifier = Modifier.fillMaxSize()) {
            items(tracks, key = { it.id }) { track ->
                val active = currentTrack?.id == track.id
                val fav = favoriteIds.contains(track.id)
                var bmp by remember(track.id) { mutableStateOf<Bitmap?>(HarmoniaMediaScanner.getCachedArt(track.id)) }
                LaunchedEffect(track.id) { if (bmp == null) bmp = HarmoniaMediaScanner.loadAlbumArt(context, track) }

                Column(modifier = Modifier.fillMaxWidth().clickable { onTrackClick(track) }) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(if (isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (bmp != null) Image(bmp!!.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            else Icon(Icons.Rounded.MusicNote, null, tint = ImmersedAccent, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.title, color = if (active) ImmersedAccent else fg, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(track.artist, color = muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(
                            if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            null,
                            tint = if (fav) ImmersedAccent else muted.copy(0.6f),
                            modifier = Modifier.size(20.dp).clickable { onToggleFavorite(track) }
                        )
                    }
                    HorizontalDivider(color = divider, thickness = 0.5.dp, modifier = Modifier.padding(start = 76.dp))
                }
            }
        }
    }
}
