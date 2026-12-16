package co.dailyclassical.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.BitmapShader
import android.graphics.Shader
import android.graphics.text.LineBreaker
import android.os.Build
import android.os.Bundle
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.util.SizeF
import android.util.TypedValue
import android.widget.RemoteViews
import androidx.annotation.FontRes
import androidx.annotation.IdRes
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import androidx.core.net.toUri
import co.dailyclassical.app.MainActivity
import co.dailyclassical.app.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * The widget's three layouts (board S5-Widget; iOS TodayWidgetView). Text never sits on the
 * painting. Colours are resources, so the widget follows the phone's light or dark theme by itself.
 * RemoteViews cannot use bundled fonts: Literata is drawn into alpha masks tinted by the layout.
 */
internal object WidgetViews {
    /** The app's language if there is content in it, else English (ContentRepository.language). */
    fun language(context: Context): String =
        context.resources.configuration.locales[0].language.takeIf { it in setOf("en", "tr", "de") } ?: "en"

    /** One layout per size the launcher shows the widget in (portrait, landscape, folded). */
    fun build(context: Context, options: Bundle): RemoteViews {
        val day = today(context)
        if (Build.VERSION.SDK_INT >= 31) {
            @Suppress("DEPRECATION")
            val sizes = options.getParcelableArrayList<SizeF>(AppWidgetManager.OPTION_APPWIDGET_SIZES).orEmpty().distinct().take(4)
            return if (sizes.isEmpty()) medium(context) else RemoteViews(sizes.associateWith { forSize(context, day, it.width, it.height) })
        }
        val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH).toFloat()
        val minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT).toFloat()
        val maxW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH).toFloat()
        val maxH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT).toFloat()
        if (minW <= 0 || maxH <= 0) return medium(context)
        return RemoteViews(forSize(context, day, max(maxW, minW), min(minH, maxH).takeIf { it > 0 } ?: maxH), forSize(context, day, minW, maxH))
    }

    /** The 4 × 2 layout at the board's size: the widget picker and the "add widget" dialog. */
    fun medium(context: Context): RemoteViews = forSize(context, today(context), 364f, 180f)

    private fun today(context: Context): WidgetFeed.Day? = WidgetFeed.cached(context, language(context))?.day(LocalDate.now())

    private fun forSize(base: Context, day: WidgetFeed.Day?, width: Float, height: Float): RemoteViews {
        val language = language(base)
        val context = base.createConfigurationContext(Configuration(base.resources.configuration).apply { setLocale(Locale.forLanguageTag(language)) })
        val draw = Drawing(context, language)
        return when {
            day == null -> draw.empty(width)
            width < 250 -> draw.small(day, width, height)
            height < 260 -> draw.medium(day, width, height)
            else -> draw.large(day, width, height)
        }
    }

    private class Drawing(val context: Context, val language: String) {
        private val density = context.resources.displayMetrics.density
        /** The widget has a fixed size, so text follows the reader's font size only up to a point. */
        private val scale = context.resources.configuration.fontScale.coerceIn(0.85f, 1.2f)
        private val locale = Locale.forLanguageTag(mapOf("tr" to "tr-TR", "de" to "de-DE")[language] ?: "en-GB")

        fun empty(width: Float) = views(R.layout.widget_empty, null).apply {
            literata(R.id.widget_title, "DailyClassical", R.font.literata_medium, 17f, 22f, 1, width - 28, Layout.Alignment.ALIGN_CENTER)
            setContentDescription(android.R.id.background, "DailyClassical")
        }

        fun small(day: WidgetFeed.Day, width: Float, height: Float) = views(R.layout.widget_small, day).apply {
            text(R.id.widget_overline, composerCaps(day.piece.composer.shortName), 10f)
            val title = literata(R.id.widget_title, shortTitle(day.piece.title), R.font.literata_medium, 15f, 18.75f, 2, width - 28)
            val block = max(80f, 20 + 12 * scale + 3 + title)
            painting(day, width, height - block, topLeft = true, topRight = true)
        }

        fun medium(day: WidgetFeed.Day, width: Float, height: Float) = views(R.layout.widget_medium, day).apply {
            val column = width * 214 / 364 - 30
            text(R.id.widget_overline, dateLine(day, short = true), 10f, accent = day.birthdays.isNotEmpty())
            text(R.id.widget_composer, day.piece.composer.name, 12f)
            val title = literata(R.id.widget_title, shortTitle(day.piece.title), R.font.literata_medium, 17f, 21.25f, 2, column)
            val left = height - 29 - 12 * scale - 6 - 14.5f * scale - 4 - title - 4
            // Two lines as on the board; a third where the launcher's cells are tall, so the sentence is whole.
            val lines = ((left - 2) / (18.2f * scale)).toInt().coerceIn(0, 3)
            if (lines > 0) literata(R.id.widget_hook, day.piece.hook, R.font.literata_italic, 13f, 18.2f, lines, column)
            else setViewVisibility(R.id.widget_hook, android.view.View.GONE)
            painting(day, width * 150 / 364, height, topLeft = true, bottomLeft = true)
        }

        fun large(day: WidgetFeed.Day, width: Float, height: Float) = views(R.layout.widget_large, day).apply {
            val piece = day.piece
            val column = width - 36
            text(R.id.widget_overline, dateLine(day, short = false), 10f, accent = day.birthdays.isNotEmpty())
            text(R.id.widget_composer, piece.composer.name, 13f)
            val title = literata(R.id.widget_title, piece.title, R.font.literata_medium, 20f, 25f, 2, column)
            // The painting keeps at least 40 % of the height; the hook gives way first.
            val fixed = 29 + 12 * scale + 6 + 15.5f * scale + 5 + title + 4 + 5 + 14.5f * scale
            val lines = ((height * 0.6f - fixed) / (19.6f * scale)).toInt().coerceIn(1, 3)
            val hook = literata(
                R.id.widget_hook, listOfNotNull(piece.hook, piece.inOneLine?.let(::plainLine)).joinToString(" "),
                R.font.literata_italic, 14f, 19.6f, lines, column,
            )
            val r = context.resources
            text(
                R.id.widget_meta,
                r.getString(
                    R.string.today_meta, piece.year.toString(),
                    r.getQuantityString(R.plurals.minutes, piece.durationMin, piece.durationMin),
                    r.getQuantityString(R.plurals.movements, piece.movementCount, piece.movementCount),
                ), 12f,
            )
            painting(day, width, height - fixed - hook, topLeft = true, topRight = true)
        }

        // MARK: Parts

        /** The layout, its tap (today's piece, as iOS `widgetURL`) and what TalkBack reads. */
        private fun views(layout: Int, day: WidgetFeed.Day?) = RemoteViews(context.packageName, layout).apply {
            val open = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (day != null) {
                open.setAction(Intent.ACTION_VIEW).data = "dailyclassical://piece/${day.piece.id}".toUri()
                setContentDescription(
                    android.R.id.background,
                    "${context.getString(R.string.widget_name)}. ${day.piece.composer.name}, ${day.piece.title}. ${day.piece.hook}",
                )
            }
            setOnClickPendingIntent(
                android.R.id.background,
                PendingIntent.getActivity(context, 4, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE),
            )
        }

        private fun RemoteViews.text(@IdRes id: Int, text: String, size: Float, accent: Boolean = false) {
            setTextViewText(id, text)
            setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_DIP, size * scale)
            if (accent) {
                if (Build.VERSION.SDK_INT >= 31) setColor(id, "setTextColor", R.color.accent)
                else setTextColor(id, context.getColor(R.color.accent))
            }
        }

        /**
         * Literata text as an alpha mask, [width] dp wide. Too long for [lines] lines: titles get up to
         * 15 % smaller (iOS minimumScaleFactor), then an ellipsis. Returns the height in dp.
         */
        private fun RemoteViews.literata(
            @IdRes id: Int, text: String, @FontRes font: Int, size: Float, line: Float, lines: Int, width: Float,
            align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
        ): Float {
            val widthPx = max(1, (width * density).toInt())
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply { typeface = ResourcesCompat.getFont(context, font) }
            val factors = if (font == R.font.literata_medium) listOf(1f, 0.93f, 0.85f) else listOf(1f)
            fun layout(factor: Float): StaticLayout {
                paint.textSize = size * scale * factor * density
                val natural = paint.fontMetrics.run { descent - ascent }
                return StaticLayout.Builder.obtain(text, 0, text.length, paint, widthPx)
                    .setAlignment(align).setIncludePad(false)
                    .setLineSpacing(line * scale * factor * density - natural, 1f)
                    .setBreakStrategy(LineBreaker.BREAK_STRATEGY_HIGH_QUALITY).setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE)
                    .apply { if (factor == factors.last()) setMaxLines(lines).setEllipsize(TextUtils.TruncateAt.END) }
                    .build()
            }
            var factor = factors.first()
            var layout = layout(factor)
            for (f in factors.drop(1)) {
                if (layout.lineCount <= lines) break
                factor = f
                layout = layout(f)
            }
            val lineHeight = line * scale * factor * density
            val metrics = paint.fontMetrics
            // CSS-style line box: the natural box is taller, so half of the difference goes above;
            // descenders of the last line get a little room below it.
            val above = (metrics.descent - metrics.ascent - lineHeight) / 2
            val height = ceil(min(layout.lineCount, lines) * lineHeight + metrics.descent - above - 0.06f * paint.textSize).toInt()
            val bitmap = createBitmap(widthPx, max(1, height), Bitmap.Config.ALPHA_8).apply { density = context.resources.displayMetrics.densityDpi }
            Canvas(bitmap).apply { translate(0f, -above); layout.draw(this) }
            setImageViewBitmap(id, bitmap)
            return height / density
        }

        /** The painting cropped to its box; rounded by us before Android 12, where the launcher does not clip. */
        private fun RemoteViews.painting(
            day: WidgetFeed.Day, width: Float, height: Float,
            topLeft: Boolean = false, topRight: Boolean = false, bottomLeft: Boolean = false,
        ) {
            val w = max(1, (width * density).toInt())
            val h = max(1, (max(height, 40f) * density).toInt())
            val source = WidgetFeed.imageFile(context, day.piece)?.takeIf { it.exists() }?.let { file ->
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.path, bounds)
                var sample = 1
                while (bounds.outWidth / (sample * 2) >= w && bounds.outHeight / (sample * 2) >= h) sample *= 2
                BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
            }
            val out = createBitmap(w, h).apply { density = context.resources.displayMetrics.densityDpi }
            val canvas = Canvas(out)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            if (source != null) {
                val s = max(w / source.width.toFloat(), h / source.height.toFloat())
                // Upright paintings are mostly portraits: the crop stays near the top, so nobody loses their head.
                val focus = if (source.height > source.width * 1.1f) 0.12f else 0.45f
                val matrix = Matrix().apply { setScale(s, s); postTranslate((w - source.width * s) / 2, (h - source.height * s) * focus) }
                paint.shader = BitmapShader(source, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply { setLocalMatrix(matrix) }
            } else {
                paint.color = context.getColor(R.color.stripe)
            }
            if (Build.VERSION.SDK_INT >= 31) canvas.drawPaint(paint)
            else {
                val r = context.resources.getDimension(R.dimen.widget_radius)
                fun c(on: Boolean) = if (on) r else 0f
                val path = Path().apply {
                    addRoundRect(
                        0f, 0f, w.toFloat(), h.toFloat(),
                        floatArrayOf(c(topLeft), c(topLeft), c(topRight), c(topRight), 0f, 0f, c(bottomLeft), c(bottomLeft)), Path.Direction.CW,
                    )
                }
                canvas.drawPath(path, paint)
            }
            setImageViewBitmap(R.id.widget_painting, out)
        }

        // MARK: Copy

        /** "TODAY · WED 16 DEC", or a composer's birthday in its place ("MOZART’S BIRTHDAY · 271"). */
        private fun dateLine(day: WidgetFeed.Day, short: Boolean): String {
            day.birthdays.firstOrNull { it.years != null }?.let { b ->
                val name = composerCaps(b.shortName) + if (language == "en") "’S" else ""
                return context.getString(R.string.widget_birthday, name, b.years).uppercase(locale)
            }
            val pattern = when {
                language == "de" -> if (short) "EEE d. MMM" else "EEEE, d. MMMM"
                else -> if (short) "EEE d MMM" else "EEEE d MMMM"
            }
            val date = LocalDate.parse(day.day).format(DateTimeFormatter.ofPattern(pattern, locale))
            return context.getString(R.string.widget_today, date).uppercase(locale)
        }

        /** Composers' names are capitalised the non-Turkish way (GRIEG, not GRİEG), Turkish composers' the Turkish way. */
        private fun composerCaps(name: String) = name.uppercase(if (name == "Erkin") Locale.forLanguageTag("tr-TR") else Locale.ENGLISH)

        /** "Mi bemol majör 5. Piyano Konçertosu, “İmparator”" → without the key (iOS WidgetPiece.shortTitle). */
        private fun shortTitle(title: String) = title
            .replace(Regex(" in [A-G](-flat|-sharp)? (major|minor)"), "")
            .replace(Regex("^(Do|Re|Mi|Fa|Sol|La|Si)( bemol| diyez)? (majör|minör) "), "")
            .replace(Regex(" [A-Ha-h][a-z]{0,2}-(Dur|Moll)\\b"), "")

        /** "In one line" without glossary links, emphasis and "(I)" markers (iOS WidgetData.plainLine). */
        private fun plainLine(raw: String) = raw
            .replace(Regex("\\[\\[[^|\\]]+\\|([^\\]]+)]]"), "$1").replace("*", "")
            .replace(Regex("\\s*\\([IVX]+\\)"), "").trim()
            .replaceFirstChar { it.titlecase(locale) }
    }
}
