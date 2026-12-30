package com.avxiid.harmonia

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

@OptIn(UnstableApi::class)
object HarmoniaEngineBridge {
    val processor = HarmoniaAudioProcessor()

    fun apply(state: HarmoniaEngineState) {
        processor.enabled = state.enabled
        processor.preampDb = state.preampDb
        processor.subBassDb = state.subBassDb
        processor.warmth = state.warmth
        processor.stereoWidth = state.stereoWidth
        processor.crossfeed = state.crossfeed
        processor.reverbMix = state.reverbMix
        processor.reverbPreset = state.reverbPreset
        processor.loudnessEnabled = state.loudnessEnabled
        processor.monoEnabled = state.monoEnabled
        processor.swapChannels = state.swapChannels
        processor.reverbHpfHz = state.reverbHpfHz
        processor.fadeInMs = state.fadeInMs
    }
}

class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val renderersFactory = object : DefaultRenderersFactory(this) {
            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean
            ): AudioSink {
                // Keep output sink PCM 16-bit for exact speed/pitch; HarmoniaAudioProcessor computes internally in 32-bit float
                return DefaultAudioSink.Builder(context)
                    .setEnableFloatOutput(false)
                    .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
                    .setAudioProcessors(arrayOf(HarmoniaEngineBridge.processor))
                    .build()
            }
        }

        val player = ExoPlayer.Builder(this, renderersFactory)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()

        HarmoniaAudioHub.updateSessionId(player.audioSessionId)

        player.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                HarmoniaAudioHub.updateSessionId(audioSessionId)
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) HarmoniaEngineBridge.processor.triggerFadeIn()
                HarmoniaWidgetState.isPlaying = isPlaying
                HarmoniaWidget.refreshAll(this@PlaybackService)
            }
        })

        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val sessionActivity = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(sessionActivity)
            .build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val player = mediaSession?.player
        if (player != null && intent?.action != null) {
            when (intent.action) {
                HarmoniaWidgetState.ACTION_PREV -> {
                    if (player.mediaItemCount > 0) player.seekToPreviousMediaItem()
                }
                HarmoniaWidgetState.ACTION_PLAY -> {
                    if (player.isPlaying) player.pause() else player.play()
                }
                HarmoniaWidgetState.ACTION_NEXT -> {
                    if (player.mediaItemCount > 0) player.seekToNextMediaItem()
                }
            }
            HarmoniaWidgetState.isPlaying = player.isPlaying
            HarmoniaWidget.refreshAll(this)
        }
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        HarmoniaAudioHub.stopVisualizer()
        HarmoniaAudioHub.releaseDsp()
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }
}
