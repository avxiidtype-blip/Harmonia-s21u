package com.avxiid.harmonia

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.ContextCompat

object HarmoniaWidgetState {
    var title: String = "Leave me Alone"
    var artist: String = "Avxiid"
    var isPlaying: Boolean = false
    var progress: Float = 0.35f
    var coverBitmap: Bitmap? = null
    var accentColorInt: Int = 0xFF7C3AED.toInt()
    var isDarkTheme: Boolean = true
    var gradStart: Int = 0xFF7C3AED.toInt()
    var gradEnd: Int = 0xFF2563EB.toInt()

    const val ACTION_PREV = "com.avxiid.harmonia.WIDGET_PREV"
    const val ACTION_PLAY = "com.avxiid.harmonia.WIDGET_PLAY"
    const val ACTION_NEXT = "com.avxiid.harmonia.WIDGET_NEXT"
}

class HarmoniaWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) renderWidget(context, manager, id)
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle) {
        renderWidget(context, manager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            HarmoniaWidgetState.ACTION_PREV -> sendMediaAction(context, HarmoniaWidgetState.ACTION_PREV)
            HarmoniaWidgetState.ACTION_PLAY -> sendMediaAction(context, HarmoniaWidgetState.ACTION_PLAY)
            HarmoniaWidgetState.ACTION_NEXT -> sendMediaAction(context, HarmoniaWidgetState.ACTION_NEXT)
        }
    }

    private fun sendMediaAction(context: Context, action: String) {
        val serviceIntent = Intent(context, PlaybackService::class.java).apply { this.action = action }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(context, serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        } catch (_: Throwable) {
            // Android 12+ fallback if background service start is restricted
            try { context.startService(serviceIntent) } catch (_: Throwable) {}
        }
    }

    companion object {
        fun persistLastTrack(context: Context, title: String, artist: String) {
            HarmoniaPrefs.prefs(context).edit()
                .putString("last_widget_title", title)
                .putString("last_widget_artist", artist)
                .apply()
        }

        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, HarmoniaWidget::class.java))
            for (id in ids) renderWidget(context, manager, id)
        }

        private fun renderWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val opts = manager.getAppWidgetOptions(widgetId)
            val widthDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 180).coerceAtLeast(120)
            val heightDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 140).coerceAtLeast(70)
            val density = context.resources.displayMetrics.density
            val pxW = (widthDp * density).toInt().coerceIn(280, 1080)
            val pxH = (heightDp * density).toInt().coerceIn(140, 720)

            val prefs = HarmoniaPrefs.prefs(context)
            val styleId = prefs.getString("widget_style", "music11") ?: "music11"
            val opacity = prefs.getFloat("widget_opacity", 0.92f).coerceIn(0.25f, 1f)
            val cornerDp = prefs.getFloat("widget_corner", 28f).coerceIn(10f, 44f)
            val showProgress = prefs.getBoolean("widget_show_prog", true)
            val showArtist = prefs.getBoolean("widget_show_artist", true)
            val useAccentBg = styleId == "accent"
            val useCoverBg = styleId == "cover"

            val titleText = if (HarmoniaWidgetState.title == "Leave me Alone") {
                prefs.getString("last_widget_title", HarmoniaWidgetState.title) ?: HarmoniaWidgetState.title
            } else HarmoniaWidgetState.title
            val artistText = if (HarmoniaWidgetState.artist == "Avxiid") {
                prefs.getString("last_widget_artist", HarmoniaWidgetState.artist) ?: HarmoniaWidgetState.artist
            } else HarmoniaWidgetState.artist

            val dark = HarmoniaWidgetState.isDarkTheme
            val sysAccent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                try { ContextCompat.getColor(context, if (dark) android.R.color.system_accent1_200 else android.R.color.system_accent1_600) }
                catch (_: Throwable) { HarmoniaWidgetState.accentColorInt }
            } else HarmoniaWidgetState.accentColorInt

            val sysBg = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                try { ContextCompat.getColor(context, if (dark) android.R.color.system_neutral1_900 else android.R.color.system_neutral1_50) }
                catch (_: Throwable) { if (dark) Color.rgb(18, 16, 26) else Color.rgb(250, 248, 255) }
            } else if (dark) Color.rgb(18, 16, 26) else Color.rgb(250, 248, 255)

            val bgBmp = drawRoundedBgBitmap(pxW, pxH, cornerDp * density, opacity, sysBg, useCoverBg, useAccentBg)

            val fgPrimary = if (dark || useCoverBg || useAccentBg) Color.WHITE else Color.rgb(20, 17, 30)
            val fgMuted = if (dark || useCoverBg || useAccentBg) Color.argb(190, 235, 230, 248) else Color.argb(170, 65, 60, 82)
            val btnFill = if (useAccentBg || useCoverBg) Color.WHITE else sysAccent
            val btnIcon = if (isLightColor(btnFill)) Color.BLACK else Color.WHITE

            val views = RemoteViews(context.packageName, R.layout.widget_harmonia)
            views.setImageViewBitmap(R.id.widget_bg, bgBmp)
            views.setTextViewText(R.id.widget_title, titleText)
            views.setTextColor(R.id.widget_title, fgPrimary)
            views.setTextViewText(R.id.widget_artist, artistText)
            views.setTextColor(R.id.widget_artist, fgMuted)
            views.setViewVisibility(R.id.widget_artist, if (showArtist) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_progress, if (showProgress) View.VISIBLE else View.GONE)
            views.setProgressBar(R.id.widget_progress, 100, (HarmoniaWidgetState.progress.coerceIn(0f, 1f) * 100).toInt(), false)

            views.setImageViewBitmap(R.id.btn_widget_prev, drawSkipButtonBitmap(96, fgPrimary, forward = false))
            views.setImageViewBitmap(R.id.btn_widget_play, drawPlayButtonBitmap(128, btnFill, btnIcon, HarmoniaWidgetState.isPlaying))
            views.setImageViewBitmap(R.id.btn_widget_next, drawSkipButtonBitmap(96, fgPrimary, forward = true))

            val openIntent = Intent(context, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP }
            val openPending = PendingIntent.getActivity(context, 10, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_bg, openPending)
            views.setOnClickPendingIntent(R.id.widget_title, openPending)
            views.setOnClickPendingIntent(R.id.btn_widget_prev, actionPending(context, 11, HarmoniaWidgetState.ACTION_PREV))
            views.setOnClickPendingIntent(R.id.btn_widget_play, actionPending(context, 12, HarmoniaWidgetState.ACTION_PLAY))
            views.setOnClickPendingIntent(R.id.btn_widget_next, actionPending(context, 13, HarmoniaWidgetState.ACTION_NEXT))

            manager.updateAppWidget(widgetId, views)
        }

        private fun actionPending(context: Context, reqCode: Int, action: String): PendingIntent {
            val intent = Intent(context, HarmoniaWidget::class.java).apply { this.action = action }
            return PendingIntent.getBroadcast(context, reqCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }

        private fun drawRoundedBgBitmap(w: Int, h: Int, radius: Float, opacity: Float, sysBg: Int, useCoverBg: Boolean, useAccentBg: Boolean): Bitmap {
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            val rect = RectF(0f, 0f, w.toFloat(), h.toFloat())
            canvas.clipPath(Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) })

            val alphaInt = (opacity * 255).toInt().coerceIn(55, 255)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            val cover = HarmoniaWidgetState.coverBitmap
            if (useCoverBg && cover != null) {
                val scale = maxOf(w.toFloat() / cover.width, h.toFloat() / cover.height)
                val sw = cover.width * scale; val sh = cover.height * scale
                canvas.drawBitmap(cover, null, RectF((w - sw) / 2f, (h - sh) / 2f, (w + sw) / 2f, (h + sh) / 2f), paint)
                paint.color = Color.argb((alphaInt * 0.62f).toInt(), 10, 10, 16)
                canvas.drawRect(rect, paint)
            } else if (useAccentBg) {
                paint.shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), HarmoniaWidgetState.gradStart, HarmoniaWidgetState.gradEnd, Shader.TileMode.CLAMP)
                paint.alpha = alphaInt
                canvas.drawRect(rect, paint)
            } else {
                paint.color = Color.argb(alphaInt, Color.red(sysBg), Color.green(sysBg), Color.blue(sysBg))
                canvas.drawRect(rect, paint)
            }
            return bmp
        }

        private fun drawPlayButtonBitmap(size: Int, bgColor: Int, iconColor: Int, isPlaying: Boolean): Bitmap {
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            val c = size / 2f
            canvas.drawCircle(c, c, c * 0.96f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor })
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = iconColor; style = Paint.Style.FILL }
            val s = size * 0.21f
            if (isPlaying) {
                val bw = s * 0.44f; val gap = s * 0.30f
                canvas.drawRoundRect(RectF(c - gap / 2f - bw, c - s, c - gap / 2f, c + s), 6f, 6f, p)
                canvas.drawRoundRect(RectF(c + gap / 2f, c - s, c + gap / 2f + bw, c + s), 6f, 6f, p)
            } else {
                canvas.drawPath(Path().apply { moveTo(c - s * 0.58f, c - s); lineTo(c + s * 0.96f, c); lineTo(c - s * 0.58f, c + s); close() }, p)
            }
            return bmp
        }

        private fun drawSkipButtonBitmap(size: Int, color: Int, forward: Boolean): Bitmap {
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            val c = size / 2f; val s = size * 0.28f; val dir = if (forward) 1f else -1f
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; style = Paint.Style.FILL }
            canvas.drawPath(Path().apply { moveTo(c - s * 0.72f * dir, c - s * 0.85f); lineTo(c + s * 0.42f * dir, c); lineTo(c - s * 0.72f * dir, c + s * 0.85f); close() }, p)
            val bx = c + s * 0.52f * dir
            canvas.drawRoundRect(RectF(bx - s * 0.16f, c - s * 0.85f, bx + s * 0.16f, c + s * 0.85f), 4f, 4f, p)
            return bmp
        }

        private fun isLightColor(c: Int): Boolean =
            (0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c)) > 186
    }
}
