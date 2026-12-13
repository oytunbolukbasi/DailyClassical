package co.dailyclassical.app.ui.quiz

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import co.dailyclassical.app.R
import co.dailyclassical.app.ui.account.SolidButton
import co.dailyclassical.app.ui.components.ChromeSurface
import co.dailyclassical.app.ui.components.gutter
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Literata
import co.dailyclassical.app.ui.theme.Radius
import co.dailyclassical.app.ui.theme.Typography
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// Shared pieces of the quiz screens (iOS Features/Quiz/QuizComponents.swift; design/quiz-seruven Q*, A*, R*).

/** The quiz type ramp: Literata 24/1.25 questions, 20/1.25 once answered, 52 the score. */
internal object QuizType {
    private fun literata(size: Float, line: Float, weight: FontWeight = FontWeight.Medium, italic: Boolean = false) = TextStyle(
        fontFamily = Literata, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight,
        fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
        platformStyle = PlatformTextStyle(includeFontPadding = false),
    )

    val question = literata(24f, 30f)
    val questionSmall = literata(20f, 25f)
    val verdict = literata(20f, 25f)
    val score = literata(52f, 60f)
    val big = literata(20f, 25f)
    val timeline = literata(16f, 20f)
    val statValue = literata(30f, 36f)
    val quote = literata(19f, 27.5f, FontWeight.Normal, italic = true)
    val hook = literata(16f, 23.2f, FontWeight.Normal, italic = true)
    val weekScore = literata(15f, 19.5f)
    /** Inter 17 regular (SF 17 on iOS) for the intro meta and done subtitle. */
    val body17 = Typography.body17
    /** Inter 16 / 1.5 (lock sheet copy). */
    val body16 = Typography.body17.copy(fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = (-0.01).em)
    /** Body 15 at 1.5 line height (facts, clue). */
    val body15 = Typography.body15.copy(lineHeight = 22.5.sp)
}

/** "Premium", "Quiz" and the brand stay in Latin capitals in Turkish ("QUIZ", not "QUİZ"); iOS DisplayCaps. */
internal fun displayCaps(s: String, language: String): String {
    val out = s.uppercase(Locale.forLanguageTag(language))
    if (language != "tr") return out
    val tr = Locale.forLanguageTag("tr")
    return listOf("Premium", "Quiz", "DailyClassical").fold(out) { text, word ->
        if ('i' !in word) text else text.replace(word.uppercase(tr), word.uppercase(Locale.ENGLISH))
    }
}

/** The app's content language (en / tr / de). */
internal fun quizLanguage(): String = Locale.getDefault().language.takeIf { it in setOf("en", "tr", "de") } ?: "en"

/** "SORU 1 / 5 · BUGÜNÜN ESERİNDEN": 12/600, +0.1em, uppercase. */
@Composable
internal fun QuizLabel(text: String, modifier: Modifier = Modifier, color: Color = DC.palette.ink2, center: Boolean = false) {
    Text(
        displayCaps(text, quizLanguage()), modifier, style = Typography.sectionLabel, color = color,
        textAlign = if (center) androidx.compose.ui.text.style.TextAlign.Center else null,
    )
}

/** Close (or back) on a chrome circle at the left, the progress segments in the middle. */
@Composable
internal fun QuizTopBar(step: Int?, total: Int, back: Boolean, onAction: () -> Unit) {
    val p = DC.palette
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(top = 8.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChromeSurface(Modifier.size(44.dp), onClick = onAction) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painterResource(if (back) R.drawable.ic_chevron_back else R.drawable.ic_close),
                    stringResource(if (back) R.string.common_back else R.string.common_close),
                    Modifier.size(if (back) 22.dp else 18.dp), tint = p.ink,
                )
            }
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            if (step != null) QuizProgressBar(step, total)
        }
        Spacer(Modifier.size(44.dp))
    }
}

/** 20 × 3 dp segments, 6 apart: done ink3, current ink, the rest the selection fill. Calm, not a game bar. */
@Composable
internal fun QuizProgressBar(step: Int, total: Int) {
    val p = DC.palette
    val label = stringResource(R.string.quiz_progress_accessibility_label, step, total)
    Row(Modifier.clearAndSetSemantics { contentDescription = label }, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { i ->
            val c = when {
                i < step - 1 -> p.ink3
                i == step - 1 -> p.ink
                else -> p.ink.copy(alpha = 0.12f)
            }
            Box(Modifier.size(20.dp, 3.dp).background(c, CircleShape))
        }
    }
}

/**
 * One answer as a glyph: a filled note (right first time), a half note (portrait found on the second
 * or third guess; still right), a faded outline note (missed). Shapes differ, not just colour.
 */
@Composable
internal fun QuizNotes(marks: String, modifier: Modifier = Modifier, size: Dp = 24.dp, spacing: Dp = 8.dp, decorative: Boolean = false) {
    val p = DC.palette
    val label = stringResource(R.string.quiz_score_accessibility_label, marks.count { it != '0' }, marks.length)
    Row(
        modifier.clearAndSetSemantics { if (!decorative) contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
        marks.forEach { c ->
            val icon = when (c) { '1' -> R.drawable.ic_quiz_note_fill; 'h' -> R.drawable.ic_quiz_note_half; else -> R.drawable.ic_quiz_note }
            Icon(painterResource(icon), null, Modifier.size(size), tint = if (c == '0') p.ink3 else p.ink)
        }
    }
}

internal enum class OptionState { Plain, CorrectYours, Correct, WrongYours, Dim }

/** An answer row: solid surface, radius 16, min 56 dp (50 once answered), body 17. */
@Composable
internal fun QuizOptionRow(text: String, state: OptionState, compact: Boolean, minHeight: Dp? = null) {
    val p = DC.palette
    val shape = RoundedCornerShape(16.dp)
    val ring = when (state) {
        OptionState.Correct, OptionState.CorrectYours -> BorderStroke(1.5.dp, p.accent)
        OptionState.WrongYours -> BorderStroke(1.5.dp, p.ink3)
        else -> BorderStroke(0.5.dp, p.rule)
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = minHeight ?: if (compact) 50.dp else 56.dp)
            .background(if (state == OptionState.Dim) Color.Transparent else p.surface, shape)
            .border(ring, shape)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text, Modifier.weight(1f),
            style = Typography.body17.copy(textDecoration = if (state == OptionState.Dim) TextDecoration.LineThrough else null),
            color = if (state == OptionState.Dim) p.ink3 else p.ink,
        )
        when (state) {
            OptionState.CorrectYours -> StateTag(R.drawable.ic_checkmark, stringResource(R.string.quiz_answer_tag_right), p.accent)
            OptionState.Correct -> StateTag(R.drawable.ic_checkmark, stringResource(R.string.quiz_answer_tag_correct), p.accent)
            OptionState.WrongYours -> StateTag(R.drawable.ic_close, stringResource(R.string.quiz_answer_tag_yours), p.ink2, 14.dp)
            else -> {}
        }
    }
}

/** "✓ Doğru", "× Senin cevabın": 12/600 with an icon. */
@Composable
internal fun StateTag(icon: Int, text: String, color: Color, iconSize: Dp = 16.dp) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(painterResource(icon), null, Modifier.size(iconSize), tint = color)
        Text(text, style = Typography.stopTime.copy(letterSpacing = 0.02.em), color = color, maxLines = 1)
    }
}

/** A light press (iOS QuizPressStyle): 70 % opacity, 99 % scale, no ripple. */
@Composable
internal fun Modifier.quizPress(enabled: Boolean, onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    return this
        .graphicsLayer { val s = if (pressed) 0.99f else 1f; scaleX = s; scaleY = s; alpha = if (pressed) 0.7f else 1f }
        .clickable(source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
}

internal class QuizRow(val icon: Int, val title: String, val locked: Boolean = false, val onClick: () -> Unit)

/** The grouped list of the result screens: icon, label, chevron or lock. 54 dp rows on a 22 dp card. */
@Composable
internal fun QuizRows(rows: List<QuizRow>, modifier: Modifier = Modifier) {
    val p = DC.palette
    val shape = RoundedCornerShape(Radius.groupedList)
    val lockedLabel = stringResource(R.string.quiz_locked_accessibility_label)
    Column(modifier.fillMaxWidth().background(p.surface, shape).border(0.5.dp, p.rule, shape)) {
        rows.forEachIndexed { i, row ->
            if (i > 0) Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(1.dp).background(p.rule))
            Row(
                Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = row.onClick)
                    .semantics(mergeDescendants = true) {}
                    .heightIn(min = 54.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(row.icon), null, Modifier.size(20.dp), tint = p.ink)
                Spacer(Modifier.width(12.dp))
                Text(row.title, style = Typography.body17, color = p.ink, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                if (row.locked) {
                    Icon(painterResource(R.drawable.ic_lock), lockedLabel, Modifier.size(18.dp), tint = p.ink2)
                } else {
                    Icon(painterResource(R.drawable.ic_chevron_forward_small), null, Modifier.size(8.dp, 14.dp), tint = p.ink3)
                }
            }
        }
    }
}

/** Dates on the quiz screens: "17 Aralık Perşembe", "Thursday 17 December", "Donnerstag, 17. Dezember". */
internal object QuizDate {
    fun long(day: String, language: String): String {
        val date = parse(day) ?: return day
        val pattern = when (language) { "tr" -> "d MMMM EEEE"; "de" -> "EEEE, d. MMMM"; else -> "EEEE d MMMM" }
        return date.format(DateTimeFormatter.ofPattern(pattern, Locale.forLanguageTag(language)))
    }

    /** "Per", "Thu": the stats week. */
    fun shortWeekday(day: String, language: String): String {
        val date = parse(day) ?: return day
        return date.format(DateTimeFormatter.ofPattern("EEE", Locale.forLanguageTag(language))).replace(".", "")
    }

    fun percent(v: Double, language: String): String =
        NumberFormat.getPercentInstance(Locale.forLanguageTag(language)).apply { maximumFractionDigits = 0 }.format(v)

    private fun parse(day: String): LocalDate? = runCatching { LocalDate.parse(day) }.getOrNull()
}

/** Ends `s` with a full stop unless it already ends a sentence (iOS ShareText.sentence). */
internal fun sentence(s: String): String {
    val trimmed = s.trim()
    val core = trimmed.trimEnd('”', '’', '"', ')')
    val last = core.lastOrNull() ?: return trimmed
    return if (last in ".!?…") trimmed else "$trimmed."
}

/**
 * The DailyClassical "d" (the app icon's glyph: Literata Medium) in a paper medallion, where the quiz
 * mascot used to stand (intro, result, "come back tomorrow", Premium lock).
 */
@Composable
internal fun BrandMedallion(diameter: Dp, modifier: Modifier = Modifier) {
    val p = DC.palette
    // Fixed size: a logo, not text (ignores the font scale).
    val glyph = with(LocalDensity.current) { (diameter * 0.554f).toSp() }
    Box(
        modifier.size(diameter)
            .shadow(14.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.5f), spotColor = Color.Black.copy(alpha = 0.5f))
            .background(p.surface, CircleShape).border(0.5.dp, p.rule, CircleShape)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "d", Modifier.offset(y = -(diameter * 0.02f)),
            style = TextStyle(
                fontFamily = Literata, fontWeight = FontWeight.Medium, fontSize = glyph, lineHeight = glyph,
                lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both),
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            color = p.ink,
        )
    }
}

/** Secondary capsule ("Not now"): fill, 52 dp, ink text. */
@Composable
internal fun QuizSecondaryButton(title: String, onClick: () -> Unit) {
    val p = DC.palette
    Surface(onClick = onClick, shape = CircleShape, color = p.fill, modifier = Modifier.fillMaxWidth().height(52.dp)) {
        Box(contentAlignment = Alignment.Center) { Text(title, style = Typography.button, color = p.ink) }
    }
}

/**
 * The quiz page frame (design `qnav`, `qbody`, `pinb`): the close/back circle and the progress at the
 * top, content from [contentTop] (iOS points from the screen top, mapped under the status bar), an
 * optional solid button pinned above the navigation bar over a fade.
 */
@Composable
internal fun QuizScaffold(
    onClose: () -> Unit,
    step: Int? = null,
    total: Int = 5,
    back: Boolean = false,
    contentTop: Dp = 112.dp,
    bottom: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = DC.palette
    Box(Modifier.fillMaxSize().background(p.background)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            // iOS: the bar's top sits at 58 pt; here at status bar + 8 dp.
            Column(Modifier.gutter().padding(top = contentTop - 50.dp)) { content() }
            Spacer(Modifier.navigationBarsPadding().height(if (bottom == null) 40.dp else 140.dp))
        }
        QuizTopBar(step, total, back, onClose)
        if (bottom != null) {
            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
                Box(Modifier.matchParentSize().background(Brush.verticalGradient(0f to p.background.copy(alpha = 0f), 0.45f to p.background, 1f to p.background)))
                Box(Modifier.gutter().navigationBarsPadding().padding(top = 60.dp, bottom = 24.dp)) { bottom() }
            }
        }
    }
}

/** The pinned solid button of the quiz screens. */
@Composable
internal fun QuizPrimaryButton(title: String, onClick: () -> Unit) = SolidButton(title, onClick = onClick)
