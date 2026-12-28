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
import android.graphics.Typeface
import android.os.Bundle
import android.widget.RemoteViews

object HarmoniaWidgetState {
    var title: String = "Harmonia for S21U"
    var artist: String = "Ready to play"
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
        for (id in appWidgetIds) {
            renderWidget(context, manager, id)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        manager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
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
        val svc = Intent(context, PlaybackService::class.java).apply { this.action = action }
        try { context.startService(svc) } catch (_: Throwable) {}
    }

    companion object {
        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, HarmoniaWidget::class.java))
            for (id in ids) renderWidget(context, manager, id)
        }

        private fun renderWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val opts = manager.getAppWidgetOptions(widgetId)
            val widthDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 180).coerceAtLeast(120)
            val heightDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 160).coerceAtLeast(60)
            val density = context.resources.displayMetrics.density
            val pxW = (widthDp * density).toInt().coerceIn(300, 1200)
            val pxH = (heightDp * density).toInt().coerceIn(140, 800)

            val prefs = HarmoniaPrefs.prefs(context)
            val styleId = prefs.getString("widget_style", "music11") ?: "music11"
            val opacity = prefs.getFloat("widget_opacity", 0.92f).coerceIn(0.2f, 1f)
            val cornerDp = prefs.getFloat("widget_corner", 28f).coerceIn(10f, 44f)
            val showProgress = prefs.getBoolean("widget_show_prog", true)
            val showArtist = prefs.getBoolean("widget_show_artist", true)
            val useAccentBg = styleId == "accent"
            val useCoverBg = styleId == "cover"

            val bmp = drawAdaptiveWidgetBitmap(
                pxW, pxH, cornerDp * density, opacity,
                useCoverBg, useAccentBg, showProgress, showArtist,
                isWideStrip = widthDp > heightDp * 2.0f,
                isLargeCard = widthDp >= 260 && heightDp >= 120
            )

            val views = RemoteViews(context.packageName, R.layout.widget_harmonia)
            views.setImageViewBitmap(R.id.widget_canvas, bmp)

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(context, 10, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_canvas, openPending)

            views.setOnClickPendingIntent(R.id.btn_widget_prev, actionPending(context, 11, HarmoniaWidgetState.ACTION_PREV))
            views.setOnClickPendingIntent(R.id.btn_widget_play, actionPending(context, 12, HarmoniaWidgetState.ACTION_PLAY))
            views.setOnClickPendingIntent(R.id.btn_widget_next, actionPending(context, 13, HarmoniaWidgetState.ACTION_NEXT))

            manager.updateAppWidget(widgetId, views)
        }

        private fun actionPending(context: Context, reqCode: Int, action: String): PendingIntent {
            val intent = Intent(context, HarmoniaWidget::class.java).apply { this.action = action }
            return PendingIntent.getBroadcast(context, reqCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }

        private fun drawAdaptiveWidgetBitmap(
            w: Int,
            h: Int,
            radius: Float,
            opacity: Float,
            useCoverBg: Boolean,
            useAccentBg: Boolean,
            showProgress: Boolean,
            showArtist: Boolean,
            isWideStrip: Boolean,
            isLargeCard: Boolean
        ): Bitmap {
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            val rect = RectF(0f, 0f, w.toFloat(), h.toFloat())
            val clipPath = Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) }
            canvas.save()
            canvas.clipPath(clipPath)

            val accent = HarmoniaWidgetState.accentColorInt
            val dark = HarmoniaWidgetState.isDarkTheme
            val alphaInt = (opacity * 255).toInt().coerceIn(45, 255)

            // Background layer
            val paintBg = Paint(Paint.ANTI_ALIAS_FLAG)
            if (useCoverBg && HarmoniaWidgetState.coverBitmap != null) {
                val src = HarmoniaWidgetState.coverBitmap!!
                val scaled = Bitmap.createScaledBitmap(src, w, h, true)
                canvas.drawBitmap(scaled, 0f, 0f, null)
                paintBg.color = Color.argb((alphaInt * 0.62f).toInt(), 10, 10, 16)
                canvas.drawRect(rect, paintBg)
            } else if (useAccentBg) {
                paintBg.shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), HarmoniaWidgetState.gradStart, HarmoniaWidgetState.gradEnd, Shader.TileMode.CLAMP)
                paintBg.alpha = alphaInt
                canvas.drawRect(rect, paintBg)
            } else {
                paintBg.color = if (dark) Color.argb(alphaInt, 18, 16, 26) else Color.argb(alphaInt, 250, 248, 255)
                canvas.drawRect(rect, paintBg)
            }

            val fgPrimary = if (dark || useCoverBg || useAccentBg) Color.WHITE else Color.rgb(20, 17, 30)
            val fgMuted = if (dark || useCoverBg || useAccentBg) Color.argb(185, 235, 230, 248) else Color.argb(165, 65, 60, 82)
            val btnFill = if (useAccentBg || useCoverBg) Color.WHITE else accent
            val btnIcon = if (useAccentBg || useCoverBg) Color.BLACK else if (isLightColor(accent)) Color.BLACK else Color.WHITE

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = fgPrimary
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = if (isWideStrip || isLargeCard) Paint.Align.LEFT else Paint.Align.CENTER
            }
            val artistPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = fgMuted
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textAlign = titlePaint.textAlign
            }
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

            val titleText = HarmoniaWidgetState.title.take(24)
            val artistText = HarmoniaWidgetState.artist.take(28)
            val prog = HarmoniaWidgetState.progress.coerceIn(0.02f, 1f)

            if (isWideStrip) {
                val pad = h * 0.16f
                titlePaint.textSize = h * 0.23f
                artistPaint.textSize = h * 0.16f
                val tx = pad
                canvas.drawText(titleText, tx, h * 0.44f, titlePaint)
                if (showArtist) canvas.drawText(artistText, tx, h * 0.68f, artistPaint)

                val cy = h * 0.48f
                val pr = h * 0.26f
                fillPaint.color = btnFill
                canvas.drawCircle(w * 0.72f, cy, pr, fillPaint)
                drawPlayPauseIcon(canvas, w * 0.72f, cy, pr * 0.44f, btnIcon, HarmoniaWidgetState.isPlaying)
                drawSkipIcon(canvas, w * 0.56f, cy, pr * 0.36f, fgPrimary, forward = false)
                drawSkipIcon(canvas, w * 0.88f, cy, pr * 0.36f, fgPrimary, forward = true)

                if (showProgress) {
                    val barH = (h * 0.09f).coerceAtLeast(8f)
                    val barTop = h - barH - pad * 0.45f
                    val trackRect = RectF(pad, barTop, w - pad, barTop + barH)
                    fillPaint.color = Color.argb(70, Color.red(btnFill), Color.green(btnFill), Color.blue(btnFill))
                    canvas.drawRoundRect(trackRect, barH, barH, fillPaint)
                    fillPaint.color = btnFill
                    canvas.drawRoundRect(RectF(pad, barTop, pad + (w - pad * 2) * prog, barTop + barH), barH, barH, fillPaint)
                }
            } else {
                // Classic Music 11 (2x2 & scalable 4x2!)
                val cx = w / 2f
                titlePaint.textSize = (h * 0.115f).coerceIn(26f, 54f)
                artistPaint.textSize = (h * 0.082f).coerceIn(20f, 38f)
                canvas.drawText(titleText, cx, h * 0.22f, titlePaint)
                if (showArtist) canvas.drawText(artistText, cx, h * 0.33f, artistPaint)

                val cy = h * 0.56f
                val pr = (minOf(w, h) * 0.145f).coerceIn(38f, 92f)
                fillPaint.color = btnFill
                canvas.drawCircle(cx, cy, pr, fillPaint)
                drawPlayPauseIcon(canvas, cx, cy, pr * 0.44f, btnIcon, HarmoniaWidgetState.isPlaying)

                val skipOffset = w * 0.26f
                drawSkipIcon(canvas, cx - skipOffset, cy, pr * 0.36f, fgPrimary, forward = false)
                drawSkipIcon(canvas, cx + skipOffset, cy, pr * 0.36f, fgPrimary, forward = true)

                if (showProgress) {
                    val pad = w * 0.10f
                    val barH = (h * 0.115f).coerceIn(26f, 52f)
                    val barTop = h * 0.79f
                    val trackRect = RectF(pad, barTop, w - pad, barTop + barH)
                    fillPaint.color = Color.argb(72, Color.red(btnFill), Color.green(btnFill), Color.blue(btnFill))
                    canvas.drawRoundRect(trackRect, barH / 2f, barH / 2f, fillPaint)
                    fillPaint.color = btnFill
                    val fillRight = (pad + (w - pad * 2) * prog).coerceAtLeast(pad + barH)
                    canvas.drawRoundRect(RectF(pad, barTop, fillRight.coerceAtMost(w - pad), barTop + barH), barH / 2f, barH / 2f, fillPaint)
                }
            }

            canvas.restore()
            return bmp
        }

        private fun isLightColor(c: Int): Boolean {
            val lum = 0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c)
            return lum > 186
        }

        private fun drawPlayPauseIcon(canvas: Canvas, cx: Float, cy: Float, s: Float, color: Int, isPlaying: Boolean) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; style = Paint.Style.FILL }
            if (isPlaying) {
                val barW = s * 0.42f
                val gap = s * 0.28f
                canvas.drawRoundRect(RectF(cx - gap / 2f - barW, cy - s, cx - gap / 2f, cy + s), 6f, 6f, p)
                canvas.drawRoundRect(RectF(cx + gap / 2f, cy - s, cx + gap / 2f + barW, cy + s), 6f, 6f, p)
            } else {
                val path = Path().apply {
                    moveTo(cx - s * 0.65f, cy - s)
                    lineTo(cx + s * 0.95f, cy)
                    lineTo(cx - s * 0.65f, cy + s)
                    close()
                }
                canvas.drawPath(path, p)
            }
        }

        private fun drawSkipIcon(canvas: Canvas, cx: Float, cy: Float, s: Float, color: Int, forward: Boolean) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; style = Paint.Style.FILL }
            val dir = if (forward) 1f else -1f
            val path = Path().apply {
                moveTo(cx - s * 0.7f * dir, cy - s * 0.85f)
                lineTo(cx + s * 0.45f * dir, cy)
                lineTo(cx - s * 0.7f * dir, cy + s * 0.85f)
                close()
            }
            canvas.drawPath(path, p)
            val barX = cx + s * 0.55f * dir
            canvas.drawRoundRect(RectF(barX - s * 0.16f, cy - s * 0.85f, barX + s * 0.16f, cy + s * 0.85f), 4f, 4f, p)
        }
    }
}
