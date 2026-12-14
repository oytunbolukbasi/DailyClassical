package co.dailyclassical.app.ui.quiz

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.zIndex
import co.dailyclassical.app.R
import co.dailyclassical.app.data.ContentRepository
import co.dailyclassical.app.data.Load
import co.dailyclassical.app.data.QuizFormat
import co.dailyclassical.app.data.QuizLaunch
import co.dailyclassical.app.data.QuizQuestion
import co.dailyclassical.app.data.QuizSession
import co.dailyclassical.app.data.QuizStore
import co.dailyclassical.app.ui.components.PaintingImage
import co.dailyclassical.app.ui.components.RichText
import co.dailyclassical.app.ui.components.card
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Typography
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import kotlin.math.roundToInt

/**
 * One question (Q1–Q6) and, once answered, its answer (A1–A4): the options stay on screen with
 * their state, then the verdict, the fact and a link to the piece (or the Serüven story).
 */
@Composable
internal fun QuizQuestionScreen(
    session: QuizSession,
    store: QuizStore,
    content: ContentRepository,
    onClose: () -> Unit,
    onOpenPiece: (String) -> Unit,
    onOpenStory: ((String) -> Unit)?,
) {
    val q = session.current ?: return
    val answered = session.isAnswered(q)
    val last = session.index + 1 >= session.questions.size
    QuizScaffold(
        onClose = onClose, step = session.index + 1, total = session.questions.size,
        bottom = when {
            answered -> {
                {
                    QuizPrimaryButton(
                        stringResource(if (last) (if (session.isReview) R.string.quiz_review_done else R.string.quiz_next_result) else R.string.quiz_next_question),
                    ) { if (last && session.isReview) onClose() else session.next(store) }
                }
            }
            q.format == QuizFormat.Timeline -> { { QuizPrimaryButton(stringResource(R.string.quiz_timeline_confirm)) { session.confirmOrder(store) } } }
            else -> null
        },
    ) {
        Header(session, q, answered)
        QuizFormatView(session, store, content, q, answered)
        AnimatedVisibility(answered, enter = fadeIn(tween(250)) + slideInVertically(tween(250)) { it / 12 }) {
            AnswerBlock(session, q, content, onOpenPiece, onOpenStory, Modifier.padding(top = 18.dp))
        }
    }
}

// MARK: Header

@Composable
private fun Header(session: QuizSession, q: QuizQuestion, answered: Boolean) {
    val p = DC.palette
    QuizLabel(label(session, q), Modifier.heightIn(min = 22.dp))
    Text(
        prompt(q), Modifier.padding(top = if (answered) 4.dp else 6.dp).semantics { heading() },
        style = if (answered) QuizType.questionSmall else QuizType.question, color = p.ink,
    )
}

/** The prompt without a leading "Myth or fact?" (the label above already says it). */
@Composable
private fun prompt(q: QuizQuestion): String {
    if (q.format != QuizFormat.Myth) return q.prompt
    val lead = stringResource(R.string.quiz_label_myth)
    if (q.prompt.startsWith(lead)) {
        val rest = q.prompt.removePrefix(lead).trim()
        if (rest.isNotEmpty()) return rest
    }
    return q.prompt
}

@Composable
private fun label(session: QuizSession, q: QuizQuestion): String {
    val n = stringResource(R.string.quiz_label_question, session.index + 1, session.questions.size)
    val kind = when (q.format) {
        QuizFormat.Portrait -> R.string.quiz_label_portrait
        QuizFormat.Timeline -> R.string.quiz_label_timeline
        QuizFormat.Letter -> R.string.quiz_label_letter
        QuizFormat.Myth -> R.string.quiz_label_myth
        QuizFormat.Painting -> R.string.quiz_label_painting
        QuizFormat.Four -> if (q.piece != null && session.launch == QuizLaunch.Daily) R.string.quiz_label_todays_piece else null
    }
    return if (kind == null) n else "$n · ${stringResource(kind)}"
}

// MARK: Answer

@Composable
private fun AnswerBlock(
    session: QuizSession, q: QuizQuestion, content: ContentRepository,
    onOpenPiece: (String) -> Unit, onOpenStory: ((String) -> Unit)?, modifier: Modifier,
) {
    val p = DC.palette
    val right = session.mark(q) != '0'
    Column(modifier.fillMaxWidth()) {
        Text(verdict(q, right), style = QuizType.verdict, color = p.ink)
        facts(q).forEachIndexed { i, text ->
            Text(
                RichText.annotate(text, Color.Unspecified, null), Modifier.padding(top = if (i == 0) 4.dp else 10.dp),
                style = QuizType.body15, color = p.ink2,
            )
        }
        AnswerLink(q, content, onOpenPiece, onOpenStory)
    }
}

@Composable
private fun verdict(q: QuizQuestion, right: Boolean): String = when (q.format) {
    QuizFormat.Myth -> stringResource(if (q.isMythAnswer == true) R.string.quiz_verdict_myth else R.string.quiz_verdict_fact)
    QuizFormat.Timeline -> stringResource(if (right) R.string.quiz_verdict_order_right else R.string.quiz_verdict_order_wrong)
    else -> if (right) stringResource(R.string.quiz_verdict_right)
    else stringResource(R.string.quiz_verdict_answer, sentence(q.correctIndex?.let { q.options.getOrNull(it)?.text } ?: ""))
}

/** The myth verdict without its leading "Myth." / "Efsane." (the heading says it), then the fact. */
private fun facts(q: QuizQuestion): List<String> {
    val out = mutableListOf<String>()
    var v = q.verdict?.trim().orEmpty()
    if (q.format == QuizFormat.Myth && v.isNotEmpty()) {
        val dot = v.indexOf('.')
        if (dot in 0..28) v = v.substring(dot + 1).trim()
        // "Probably: …" / "Büyük olasılıkla: …": the heading already says "Most likely a myth".
        val colon = v.indexOf(':')
        if (colon in 0..20) {
            val rest = v.substring(colon + 1).trim()
            if (rest.isNotEmpty()) v = rest.first().uppercase() + rest.drop(1)
        }
        if (v.isNotEmpty()) out += v
    }
    q.fact?.takeIf { it.isNotEmpty() }?.let { out += it }
    return out
}

@Composable
private fun AnswerLink(q: QuizQuestion, content: ContentRepository, onOpenPiece: (String) -> Unit, onOpenStory: ((String) -> Unit)?) {
    val story = q.story
    if (story != null && onOpenStory != null) {
        LinkText(stringResource(R.string.quiz_answer_story, stringResource(R.string.quiz_story_myths_title))) { onOpenStory(story) }
        return
    }
    val id = q.links.firstOrNull() ?: q.piece ?: return
    val library by content.library.collectAsState()
    val piece = (library as? Load.Loaded)?.value?.firstOrNull { it.id == id } ?: return
    // A Premium piece carries a lock; the host opens the paywall instead of the piece (iOS).
    val locked = co.dailyclassical.app.ui.paywall.LocalAccess.current.isLocked(id)
    LinkText(stringResource(R.string.quiz_answer_open_piece, piece.title), locked) { onOpenPiece(id) }
}

@Composable
private fun LinkText(text: String, locked: Boolean = false, onClick: () -> Unit) {
    val content = if (!locked) androidx.compose.ui.text.AnnotatedString(text) else androidx.compose.ui.text.buildAnnotatedString {
        appendInlineContent("lock", "🔒")
        append(" ")
        append(text)
    }
    val inline = if (!locked) emptyMap() else mapOf(
        "lock" to androidx.compose.foundation.text.InlineTextContent(
            androidx.compose.ui.text.Placeholder(16.sp, 16.sp, androidx.compose.ui.text.PlaceholderVerticalAlign.TextCenter),
        ) {
            androidx.compose.material3.Icon(
                androidx.compose.ui.res.painterResource(R.drawable.ic_lock), stringResource(R.string.common_locked),
                Modifier.fillMaxSize(), tint = DC.palette.accent,
            )
        },
    )
    Text(
        content,
        Modifier.padding(top = 2.dp).fillMaxWidth().clickable(role = Role.Button, onClick = onClick).heightIn(min = 48.dp).padding(vertical = 13.dp),
        style = Typography.body15, color = DC.palette.accent, inlineContent = inline,
    )
}

// MARK: - Formats

@Composable
private fun QuizFormatView(session: QuizSession, store: QuizStore, content: ContentRepository, q: QuizQuestion, answered: Boolean) {
    when (q.format) {
        QuizFormat.Four -> Options(session, store, q, answered, top = if (answered) 16.dp else 20.dp)
        QuizFormat.Letter -> Letter(session, store, q, answered)
        QuizFormat.Painting -> Painting(session, store, q, answered)
        QuizFormat.Portrait -> Portrait(session, store, content, q, answered)
        QuizFormat.Myth -> Myth(session, store, q, answered)
        QuizFormat.Timeline -> if (answered) TimelineAnswer(session, q) else TimelineOrdering(session, q)
    }
}

@Composable
private fun Options(
    session: QuizSession, store: QuizStore, q: QuizQuestion, answered: Boolean, top: Dp,
    compact: Boolean = false, minHeight: Dp? = null, dimMisses: Boolean = false,
) {
    val given = session.answer(q)
    val correct = q.correctIndex
    val misses = session.misses(q)
    Column(Modifier.padding(top = top).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        q.options.forEachIndexed { i, option ->
            val state = when {
                answered && i == correct -> if (given?.choice == i) OptionState.CorrectYours else OptionState.Correct
                answered && given?.choice == i -> OptionState.WrongYours
                answered && i in misses -> OptionState.Dim
                answered -> OptionState.Plain
                dimMisses && i in misses -> OptionState.Dim
                else -> OptionState.Plain
            }
            Box(
                Modifier.fillMaxWidth()
                    .quizPress(enabled = !answered && state != OptionState.Dim) { session.choose(i, store) }
                    .semantics { if (state == OptionState.CorrectYours || state == OptionState.WrongYours) selected = true },
            ) {
                QuizOptionRow(option.text, state, compact = answered || compact, minHeight = if (answered) null else minHeight)
            }
        }
    }
}

// MARK: Letter (Q4)

@Composable
private fun Letter(session: QuizSession, store: QuizStore, q: QuizQuestion, answered: Boolean) {
    q.quote?.let { quote ->
        Text(
            quote,
            Modifier.padding(top = if (answered) 12.dp else 16.dp).fillMaxWidth().card()
                .padding(horizontal = 20.dp, vertical = if (answered) 14.dp else 18.dp),
            style = QuizType.quote, color = DC.palette.ink,
        )
    }
    Options(session, store, q, answered, top = if (answered) 14.dp else 18.dp, compact = true)
}

// MARK: Painting (Q6)

@Composable
private fun Painting(session: QuizSession, store: QuizStore, q: QuizQuestion, answered: Boolean) {
    PaintingImage(
        q.image, null,
        Modifier.padding(top = 14.dp).fillMaxWidth().height(if (answered) 150.dp else 218.dp).clip(RoundedCornerShape(16.dp)),
    )
    Options(session, store, q, answered, top = 14.dp, compact = true)
}

// MARK: Portrait (Q2)

@Composable
private fun Portrait(session: QuizSession, store: QuizStore, content: ContentRepository, q: QuizQuestion, answered: Boolean) {
    val p = DC.palette
    val misses = session.misses(q)
    val guess = minOf(misses.size, 2)
    q.clue?.let {
        Text(stringResource(R.string.quiz_portrait_clue, it), Modifier.padding(top = 6.dp), style = QuizType.body15, color = p.ink2)
    }
    // The composer's portrait focus (the face), from the image's composer id.
    val composers by content.composers.collectAsState()
    val composerId = q.image?.let { android.net.Uri.parse(it).lastPathSegment }?.removeSuffix("-hero.heic").orEmpty()
    val focalY = (composers[composerId]?.portrait?.focalY ?: 0.25).toFloat()
    BlurredPortrait(q.image, focalY, if (answered) 0.dp else listOf(16.dp, 7.dp, 3.dp)[guess], answered,
        Modifier.padding(top = 14.dp).fillMaxWidth().height(if (answered) 170.dp else 236.dp))
    if (!answered) {
        Row(Modifier.padding(top = 8.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(listOf(R.string.quiz_portrait_guess1, R.string.quiz_portrait_guess2, R.string.quiz_portrait_guess3)[guess]),
                Modifier.weight(1f), style = Typography.caption, color = p.ink3,
            )
            Row(Modifier.clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(3) { i -> Box(Modifier.size(6.dp).background(if (i <= guess) p.ink else p.ink.copy(alpha = 0.18f), CircleShape)) }
            }
        }
    }
    Options(session, store, q, answered, top = if (answered) 14.dp else 12.dp, minHeight = 48.dp, dimMisses = true)
}

/**
 * The portrait, blurred less with each wrong guess (iOS 16 / 7 / 3 pt, 0.6 s). RenderEffect blur
 * needs Android 12; before that the picture is decoded tiny and scaled up, which reads the same.
 */
@Composable
private fun BlurredPortrait(url: String?, focalY: Float, radius: Dp, answered: Boolean, modifier: Modifier) {
    val p = DC.palette
    val blur by animateDpAsState(radius, tween(600), label = "portraitBlur")
    val canBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val context = LocalContext.current
    val model: Any? = when {
        url == null -> null
        canBlur || radius == 0.dp -> url
        else -> ImageRequest.Builder(context).data(url)
            .size(when { radius >= 16.dp -> 14; radius >= 7.dp -> 32; else -> 72 })
            .precision(coil3.size.Precision.EXACT).build()
    }
    val scale = if (answered) 1f else 1.12f
    Box(modifier.clip(RoundedCornerShape(16.dp)).background(p.stripeA).clearAndSetSemantics {}) {
        if (model != null) {
            AsyncImage(
                model = model, contentDescription = null, contentScale = ContentScale.Crop,
                alignment = BiasAlignment(0f, focalY.coerceIn(0f, 1f) * 2f - 1f),
                modifier = Modifier.matchParentSize()
                    .then(if (canBlur && blur > 0.dp) Modifier.blur(blur, BlurredEdgeTreatment.Rectangle) else Modifier)
                    .graphicsLayer { scaleX = scale; scaleY = scale },
            )
        }
    }
}

// MARK: Myth (Q5)

@Composable
private fun Myth(session: QuizSession, store: QuizStore, q: QuizQuestion, answered: Boolean) {
    val given = session.answer(q)?.myth
    Row(
        Modifier.padding(top = if (answered) 16.dp else 22.dp).fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MythButton(false, given, q.isMythAnswer, answered, Modifier.weight(1f)) { session.answerMyth(false, store) }
        MythButton(true, given, q.isMythAnswer, answered, Modifier.weight(1f)) { session.answerMyth(true, store) }
    }
}

@Composable
private fun MythButton(isMyth: Boolean, given: Boolean?, answer: Boolean?, answered: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val p = DC.palette
    val isAnswer = answered && answer == isMyth
    val isYours = answered && given == isMyth
    val shape = RoundedCornerShape(16.dp)
    val ring = when {
        isAnswer -> BorderStroke(1.5.dp, p.accent)
        isYours -> BorderStroke(1.5.dp, p.ink3)
        else -> BorderStroke(0.5.dp, p.rule)
    }
    Column(
        modifier.fillMaxHeight().heightIn(min = if (answered) 104.dp else 132.dp)
            .quizPress(enabled = !answered, onClick = onClick)
            .semantics { if (isYours) selected = true }
            .background(p.surface, shape).border(ring, shape)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        Icon(painterResource(if (isMyth) R.drawable.ic_quiz_myth else R.drawable.ic_quiz_doc), null, Modifier.size(22.dp), tint = p.ink)
        Text(
            stringResource(if (isMyth) R.string.quiz_myth_myth else R.string.quiz_myth_fact),
            style = QuizType.big, color = p.ink, textAlign = TextAlign.Center,
        )
        if (isAnswer) {
            StateTag(R.drawable.ic_checkmark, stringResource(if (isYours) R.string.quiz_answer_tag_right else R.string.quiz_answer_tag_answer), p.accent)
        } else if (isYours) {
            StateTag(R.drawable.ic_close, stringResource(R.string.quiz_answer_tag_yours), p.ink2, 14.dp)
        }
    }
}

// MARK: - Timeline (Q3, A4)

@Composable
private fun TimelineOrdering(session: QuizSession, q: QuizQuestion) {
    val p = DC.palette
    val density = LocalDensity.current
    var dragging by remember { mutableStateOf<Int?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    /** Row height plus the 8 dp gap, measured. */
    var pitch by remember { mutableFloatStateOf(with(density) { 68.dp.toPx() }) }
    val gap = with(density) { 8.dp.toPx() }
    val order = session.order(q)

    EndLabel(stringResource(R.string.quiz_timeline_oldest), Modifier.padding(top = 18.dp))
    Column(Modifier.padding(top = 8.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        order.forEach { option ->
            key(option) {
                val pos = order.indexOf(option)
                val latestPos by rememberUpdatedState(pos)
                // Rows the reader didn't grab slide into their new place.
                val slide = remember { Animatable(0f) }
                var lastPos by remember { mutableIntStateOf(pos) }
                LaunchedEffect(pos) {
                    if (pos != lastPos) {
                        if (dragging != option) {
                            slide.snapTo((lastPos - pos) * pitch)
                            slide.animateTo(0f, spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow))
                        }
                        lastPos = pos
                    }
                }
                val upLabel = stringResource(R.string.quiz_timeline_up)
                val downLabel = stringResource(R.string.quiz_timeline_down)
                val lifted = dragging == option
                Row(
                    Modifier.fillMaxWidth()
                        .zIndex(if (lifted) 1f else 0f)
                        .graphicsLayer { translationY = if (lifted) dragOffset else slide.value }
                        .then(if (lifted) Modifier.shadow(10.dp, RoundedCornerShape(16.dp)) else Modifier)
                        .card()
                        .onSizeChanged { if (pos == 0) pitch = it.height + gap }
                        .heightIn(min = 60.dp)
                        .padding(start = 8.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "${pos + 1}. ${q.options[option].text}"
                            customActions = buildList {
                                if (pos > 0) add(CustomAccessibilityAction(upLabel) { session.move(q, pos, pos - 1); true })
                                if (pos < order.size - 1) add(CustomAccessibilityAction(downLabel) { session.move(q, pos, pos + 1); true })
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(32.dp, 48.dp).pointerInput(option) {
                            detectDragGestures(
                                onDragStart = { dragging = option; dragOffset = 0f },
                                onDragEnd = { dragging = null; dragOffset = 0f },
                                onDragCancel = { dragging = null; dragOffset = 0f },
                            ) { change, amount ->
                                change.consume()
                                dragOffset += amount.y
                                val from = latestPos
                                val count = session.order(q).size
                                // Swap with the neighbour once the row passes half of it.
                                val target = (from + (dragOffset / pitch).roundToInt()).coerceIn(0, count - 1)
                                if (target != from) {
                                    val to = if (target > from) from + 1 else from - 1
                                    session.move(q, from, to)
                                    dragOffset -= if (target > from) pitch else -pitch
                                }
                            }
                        },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(painterResource(R.drawable.ic_quiz_drag), null, Modifier.size(20.dp), tint = p.ink3)
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(q.options[option].text, Modifier.weight(1f), style = QuizType.timeline, color = p.ink)
                    Spacer(Modifier.width(6.dp))
                    Arrow(R.drawable.ic_quiz_chevron_up, pos > 0, upLabel) { session.move(q, pos, pos - 1) }
                    Arrow(R.drawable.ic_quiz_chevron_down, pos < order.size - 1, downLabel) { session.move(q, pos, pos + 1) }
                }
            }
        }
    }
    EndLabel(stringResource(R.string.quiz_timeline_newest), Modifier.padding(top = 8.dp))
    Text(stringResource(R.string.quiz_timeline_hint), Modifier.padding(top = 14.dp), style = Typography.meta13, color = p.ink2)
}

@Composable
private fun EndLabel(text: String, modifier: Modifier) {
    Text(text.uppercase(java.util.Locale.forLanguageTag(quizLanguage())), modifier,
        style = Typography.caption.copy(letterSpacing = androidx.compose.ui.unit.TextUnit(0.05f, androidx.compose.ui.unit.TextUnitType.Em)),
        color = DC.palette.ink3)
}

@Composable
private fun Arrow(icon: Int, enabled: Boolean, label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(48.dp).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), null, Modifier.size(20.dp).alpha(if (enabled) 1f else 0.3f), tint = DC.palette.ink2)
    }
}

/** A4: the right order, earliest first; each row says whether the reader had it there. */
@Composable
private fun TimelineAnswer(session: QuizSession, q: QuizQuestion) {
    val p = DC.palette
    val given = session.answer(q)?.order.orEmpty()
    Column(Modifier.padding(top = 16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        q.correctOrder.forEachIndexed { pos, option ->
            val ok = given.getOrNull(pos) == option
            val okLabel = stringResource(if (ok) R.string.quiz_timeline_in_place else R.string.quiz_timeline_not_in_place)
            Row(
                Modifier.fillMaxWidth().card().heightIn(min = 52.dp).padding(horizontal = 14.dp, vertical = 6.dp)
                    .semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("${pos + 1}", Modifier.width(14.dp), style = Typography.stopTime, color = p.ink3)
                Text(q.options[option].text, Modifier.weight(1f), style = QuizType.timeline, color = p.ink)
                q.options[option].year?.let { Text(it.toString(), style = Typography.stopTime, color = p.accent) }
                Icon(
                    painterResource(if (ok) R.drawable.ic_checkmark else R.drawable.ic_close), okLabel,
                    Modifier.size(if (ok) 16.dp else 14.dp), tint = p.ink2,
                )
            }
        }
    }
}
