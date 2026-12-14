package co.dailyclassical.app.ui.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import co.dailyclassical.app.R
import co.dailyclassical.app.data.QuizKind
import co.dailyclassical.app.data.QuizLaunch
import co.dailyclassical.app.data.QuizSession
import co.dailyclassical.app.data.QuizStore
import co.dailyclassical.app.ui.account.SolidButton
import co.dailyclassical.app.ui.components.SectionLabel
import co.dailyclassical.app.ui.components.card
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Typography
import kotlinx.coroutines.launch

// MARK: - R1 / R2 result

/**
 * The score after the fifth answer: the "d" mark, the notes, the streak, a line about tomorrow and
 * the rows (no mascot, no Share, no archive, as on iOS since 13 Dec).
 */
@Composable
internal fun QuizResultView(
    session: QuizSession, store: QuizStore, premium: Boolean,
    onClose: () -> Unit, onStats: () -> Unit, onQuick: () -> Unit, onLocked: () -> Unit,
) {
    val p = DC.palette
    val score = session.score
    val total = session.questions.size
    var lock by remember { mutableStateOf(false) }
    QuizScaffold(onClose = onClose, contentTop = 100.dp) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            BrandMedallion(150.dp)
            QuizLabel(roundLabel(session), Modifier.padding(top = 12.dp), center = true)
            Text("$score / $total", Modifier.padding(top = 6.dp).clearAndSetSemantics { }, style = QuizType.score, color = p.ink)
            QuizNotes(session.marks, Modifier.padding(top = 12.dp))
            if ('h' in session.marks) {
                Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_quiz_note_half), null, Modifier.size(14.dp), tint = p.ink2)
                    Text(stringResource(R.string.quiz_result_half_note), Modifier.padding(start = 6.dp), style = Typography.caption, color = p.ink2)
                }
            }
            if (session.launch.kind == QuizKind.Daily && store.currentStreak > 0) {
                Text(
                    pluralStringResource(R.plurals.quiz_streak_days, store.currentStreak, store.currentStreak),
                    Modifier.padding(top = 10.dp), style = Typography.meta14, color = p.ink,
                )
            }
            Text(
                stringResource(if (score == total) R.string.quiz_result_hook_perfect else R.string.quiz_result_hook),
                Modifier.padding(top = 8.dp).padding(horizontal = 8.dp),
                style = QuizType.hook, color = p.ink2, textAlign = TextAlign.Center,
            )
            QuizRows(
                listOf(
                    QuizRow(R.drawable.ic_quiz_stats, stringResource(R.string.quiz_rows_stats), onClick = onStats),
                    QuizRow(R.drawable.ic_quiz_metronome, stringResource(R.string.quiz_rows_quick), locked = !premium) {
                        if (premium) onQuick() else lock = true
                    },
                ),
                Modifier.padding(top = 26.dp),
            )
        }
    }
    if (lock) QuizPremiumLockSheet(onDismiss = { lock = false }, onSeePremium = { lock = false; onLocked() })
}

/** "Quiz #13 · 13 Aralık Pazar", or "Premium · 5 soru" for a quick round. */
@Composable
internal fun roundLabel(session: QuizSession): String {
    if (session.launch == QuizLaunch.Quick) return stringResource(R.string.quiz_quick_label)
    return stringResource(R.string.quiz_label_number_date, session.number ?: 0, QuizDate.long(session.date, quizLanguage()))
}

// MARK: - R3 today's quiz is done

/**
 * Keşfet › quiz tile once today's quiz is done (iOS pushes this on Keşfet's stack): the "d" mark,
 * "Come back tomorrow", the notes and streak, and the rows (answers, stats, quick quiz).
 *
 * [onOpenQuiz] opens the full-screen quiz with [QuizLaunch.Review] (today's answers) or
 * [QuizLaunch.Quick]; [onOpenStats] pushes [QuizStatsScreen]. Without Premium the quick row shows
 * the lock sheet, whose "See Premium" calls [onLocked].
 */
@Composable
fun QuizDoneScreen(
    store: QuizStore,
    onBack: () -> Unit,
    onOpenQuiz: (QuizLaunch) -> Unit,
    onOpenStats: () -> Unit,
    premium: Boolean = false,
    onLocked: () -> Unit = {},
) {
    val p = DC.palette
    val result = store.todayResult
    var lock by remember { mutableStateOf(false) }
    QuizScaffold(onClose = onBack, back = true, contentTop = 104.dp) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            BrandMedallion(170.dp)
            Text(
                stringResource(R.string.quiz_done_title), Modifier.padding(top = 14.dp).semantics { heading() },
                style = Typography.titleXL, color = p.ink, textAlign = TextAlign.Center,
            )
            Text(stringResource(R.string.quiz_done_subtitle), Modifier.padding(top = 6.dp), style = QuizType.body17, color = p.ink2)
            if (result != null) {
                Row(Modifier.padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuizNotes(result.marks, size = 18.dp, spacing = 5.dp)
                    val streak = store.currentStreak
                    Text(
                        if (streak > 0) pluralStringResource(R.plurals.quiz_done_score_streak, streak, result.score, result.marks.length, streak)
                        else stringResource(R.string.quiz_done_score, result.score, result.marks.length),
                        style = Typography.meta14, color = p.ink,
                    )
                }
            }
            QuizRows(
                listOf(
                    QuizRow(R.drawable.ic_checkmark, stringResource(R.string.quiz_rows_answers)) { onOpenQuiz(QuizLaunch.Review(store.todayKey)) },
                    QuizRow(R.drawable.ic_quiz_stats, stringResource(R.string.quiz_rows_stats), onClick = onOpenStats),
                    QuizRow(R.drawable.ic_quiz_metronome, stringResource(R.string.quiz_rows_quick), locked = !premium) {
                        if (premium) onOpenQuiz(QuizLaunch.Quick) else lock = true
                    },
                ),
                Modifier.padding(top = 26.dp),
            )
        }
    }
    if (lock) QuizPremiumLockSheet(onDismiss = { lock = false }, onSeePremium = { lock = false; onLocked() })
}

// MARK: - R4 stats

/** Statistics: played, correct rate, current and longest streak, and the last seven days. */
@Composable
fun QuizStatsScreen(store: QuizStore, onBack: () -> Unit) {
    val p = DC.palette
    val language = quizLanguage()
    QuizScaffold(onClose = onBack, back = true, contentTop = 112.dp) {
        Text(stringResource(R.string.quiz_stats_title), Modifier.semantics { heading() }, style = Typography.display, color = p.ink)
        Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stat("${store.playedCount}", stringResource(R.string.quiz_stats_played), Modifier.weight(1f))
                Stat(store.correctRate?.let { QuizDate.percent(it, language) } ?: "–", stringResource(R.string.quiz_stats_rate), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stat(pluralStringResource(R.plurals.quiz_stats_days, store.currentStreak, store.currentStreak),
                    stringResource(R.string.quiz_stats_current), Modifier.weight(1f))
                Stat(pluralStringResource(R.plurals.quiz_stats_days, store.progress.longest, store.progress.longest),
                    stringResource(R.string.quiz_stats_longest), Modifier.weight(1f))
            }
        }
        SectionLabel(stringResource(R.string.quiz_stats_week), Modifier.padding(top = 30.dp))
        Row(Modifier.padding(top = 12.dp).fillMaxWidth().card().padding(vertical = 16.dp, horizontal = 10.dp)) {
            store.lastSevenDays().forEach { (day, score) ->
                Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally) {
                    Column(Modifier.height(62.dp), verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom)) {
                        if (score != null) {
                            repeat(5) { i ->
                                // Filled from the bottom.
                                val filled = (4 - i) < score
                                Box(
                                    Modifier.size(10.dp)
                                        .background(if (filled) p.accent else Color.Transparent, CircleShape)
                                        .then(if (filled) Modifier else Modifier.border(1.25.dp, p.ink3, CircleShape)),
                                )
                            }
                        }
                    }
                    Text(score?.toString() ?: "–", Modifier.padding(top = 8.dp), style = QuizType.weekScore, color = p.ink)
                    Text(QuizDate.shortWeekday(day, language), Modifier.padding(top = 2.dp), style = Typography.micro, color = p.ink2)
                }
            }
        }
        Text(stringResource(R.string.quiz_stats_footer), Modifier.padding(top = 22.dp), style = Typography.caption, color = p.ink3)
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
    val p = DC.palette
    Column(modifier.card().semantics(mergeDescendants = true) {}.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(value, style = QuizType.statValue, color = p.ink, maxLines = 1, softWrap = false)
        Text(label, style = Typography.meta13, color = p.ink2)
    }
}

// MARK: - R5 Premium lock

/**
 * The quick quiz lock (R5): a bottom sheet with the "d" mark, "See Premium" and "Not now",
 * left-aligned like the board. "See Premium" closes the sheet and calls [onSeePremium] (the host
 * opens the paywall).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuizPremiumLockSheet(onDismiss: () -> Unit, onSeePremium: () -> Unit) {
    val p = DC.palette
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    fun hide(then: () -> Unit) { scope.launch { state.hide() }.invokeOnCompletion { then() } }
    ModalBottomSheet(
        onDismissRequest = onDismiss, sheetState = state,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = p.background, scrimColor = Color(0x5C000000),
        dragHandle = { Box(Modifier.padding(top = 8.dp).size(36.dp, 5.dp).background(Color(0x8C8A837B), CircleShape)) },
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(top = 26.dp, bottom = 24.dp).navigationBarsPadding()) {
            BrandMedallion(132.dp)
            Text(stringResource(R.string.quiz_lock_title), Modifier.padding(top = 14.dp).semantics { heading() }, style = Typography.titleM, color = p.ink)
            Text(stringResource(R.string.quiz_lock_message), Modifier.padding(top = 8.dp), style = QuizType.body16, color = p.ink2)
            Box(Modifier.padding(top = 24.dp)) { SolidButton(stringResource(R.string.quiz_lock_see_premium)) { hide(onSeePremium) } }
            Box(Modifier.padding(top = 10.dp)) { QuizSecondaryButton(stringResource(R.string.quiz_lock_not_now)) { hide(onDismiss) } }
        }
    }
}
