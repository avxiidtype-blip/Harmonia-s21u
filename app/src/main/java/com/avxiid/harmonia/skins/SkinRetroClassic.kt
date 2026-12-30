package com.avxiid.harmonia.skins

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avxiid.harmonia.AppLang
import com.avxiid.harmonia.AudioTrack
import com.avxiid.harmonia.tr

val RetroBlueLight = Color(0xFF007AFF)
val RetroBlueDark = Color(0xFF0A84FF)

/**
 * Retro Minimal player skin (151651.jpg) — zero Material You, zero grain, sharp classic geometry.
 */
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.KeyboardArrowDown, null, tint = fg, modifier = Modifier.size(30.dp).clickable { state.onCollapse() })
            Text(state.track.extension, color = muted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Icon(Icons.Rounded.MoreHoriz, null, tint = fg, modifier = Modifier.size(26.dp))
        }

        // Clean classic square album art / iconic blue note square
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(if (state.bitmap != null) Color.Transparent else blue),
            contentAlignment = Alignment.Center
        ) {
            if (state.bitmap != null) {
                Image(state.bitmap.asImageBitmap(), state.track.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Icon(Icons.Rounded.MusicNote, null, tint = Color.White, modifier = Modifier.size(110.dp))
            }
        }

        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                val cur = if (isDragging) (dragFrac * safeDur).toLong() else posMs
                Text(formatSkinTime(cur), color = muted, fontSize = 12.sp)
                Slider(
                    value = if (isDragging) dragFrac else (posMs.toFloat() / safeDur).coerceIn(0f, 1f),
                    onValueChange = { isDragging = true; dragFrac = it },
                    onValueChangeFinished = { state.onSeekTo((dragFrac * safeDur).toLong()); isDragging = false },
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    colors = SliderDefaults.colors(thumbColor = fg, activeTrackColor = muted, inactiveTrackColor = muted.copy(0.32f))
                )
                Text(formatSkinTime(safeDur), color = muted, fontSize = 12.sp)
            }

            Text(
                text = "${state.track.artist} — ${state.track.title}",
                color = fg,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Repeat, null, tint = if (state.repeatEnabled) blue else muted, modifier = Modifier.size(26.dp).clickable { state.onToggleRepeat() })
                Icon(Icons.Rounded.FastRewind, null, tint = fg, modifier = Modifier.size(40.dp).clickable { state.onPrev() })
                Icon(if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = fg, modifier = Modifier.size(50.dp).clickable { state.onTogglePlay() })
                Icon(Icons.Rounded.FastForward, null, tint = fg, modifier = Modifier.size(40.dp).clickable { state.onNext() })
                Icon(Icons.Rounded.Shuffle, null, tint = if (state.shuffleEnabled) blue else muted, modifier = Modifier.size(26.dp).clickable { state.onToggleShuffle() })
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.VolumeDown, null, tint = muted, modifier = Modifier.size(18.dp))
                Slider(
                    value = vol,
                    onValueChange = { vol = it; setMediaVolumeFraction(context, it) },
                    modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
                    colors = SliderDefaults.colors(thumbColor = fg, activeTrackColor = muted, inactiveTrackColor = muted.copy(0.32f))
                )
                Icon(Icons.Rounded.VolumeUp, null, tint = muted, modifier = Modifier.size(18.dp))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${if (state.speed % 1f == 0f) state.speed.toInt() else "%.1f".format(state.speed)}×",
                    color = fg,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { state.onCycleSpeed() }.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

/**
 * Classic flat file-manager style track list with bright blue music notes & hairline dividers (153177.jpg).
 * Material You is strictly disabled inside this skin.
 */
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
            placeholder = { Text(tr(lang, "Поиск в папке", "Пошук у папці", "Search in current folder"), color = muted) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = muted) },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = if (isDark) Color(0xFF1C1C1E) else Color(0xFFEFEFF4),
                unfocusedContainerColor = if (isDark) Color(0xFF1C1C1E) else Color(0xFFEFEFF4)
            ),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
        )
        LazyColumn(state = listState, contentPadding = PaddingValues(bottom = 168.dp), modifier = Modifier.fillMaxSize()) {
            items(tracks, key = { it.id }) { track ->
                val active = currentTrack?.id == track.id
                Column(modifier = Modifier.fillMaxWidth().clickable { onTrackClick(track) }) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MusicNote, null, tint = blue, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${track.artist} — ${track.title}",
                                color = if (active) blue else fg,
                                fontSize = 15.5.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${track.extension} · ${formatSkinTime(track.durationMs)}",
                                color = if (active) blue.copy(0.85f) else muted,
                                fontSize = 12.5.sp,
                                maxLines = 1
                            )
                        }
                        Icon(
                            Icons.Rounded.MoreHoriz,
                            null,
                            tint = blue,
                            modifier = Modifier.size(22.dp).clickable { onToggleFavorite(track) }
                        )
                    }
                    HorizontalDivider(color = divider, thickness = 0.5.dp, modifier = Modifier.padding(start = 54.dp))
                }
            }
        }
    }
}
