package co.dailyclassical.app.ui.quiz

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import co.dailyclassical.app.R
import co.dailyclassical.app.data.ContentRepository
import co.dailyclassical.app.data.QuizLaunch
import co.dailyclassical.app.data.QuizSession
import co.dailyclassical.app.data.QuizStore
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Typography

/**
 * The quiz screen (iOS QuizFlowView, a full-screen cover there): intro Q0, the five questions with
 * their answers (Q1–Q6, A1–A4), then the result (R1/R2); Statistics opens on top of it. Push it as
 * a full-screen route without the bottom bar.
 *
 * - [launch]: today's quiz (default), a quick round, or a finished day's answers.
 * - [onOpenPiece] / [onOpenStory]: links in an answer. The screen does not close itself first; the
 *   host should close the quiz and then open the piece (iOS: dismiss, then push after 350 ms).
 *   With no [onOpenStory] a myth question links to its piece instead of the Serüven story.
 * - [premium] / [onLocked]: the quick quiz is Premium. Without it the row shows a lock and the lock
 *   sheet; its "See Premium" calls [onLocked].
 */
@Composable
fun QuizFlowScreen(
    content: ContentRepository,
    store: QuizStore,
    onClose: () -> Unit,
    onOpenPiece: (String) -> Unit,
    launch: QuizLaunch = QuizLaunch.Daily,
    premium: Boolean = false,
    onLocked: () -> Unit = {},
    onOpenStory: ((String) -> Unit)? = null,
) {
    val language = content.language
    var session by remember(launch) { mutableStateOf(QuizSession(launch)) }
    var loads by remember { mutableIntStateOf(0) }
    var showStats by remember { mutableStateOf(false) }

    LaunchedEffect(session, loads) { session.load(store, language) }
    BackHandler(enabled = showStats) { showStats = false }

    val s = session
    AnimatedContent(
        targetState = Triple(s.stage, s.index, showStats),
        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
        label = "quizStage",
    ) { (stage, _, stats) ->
        when {
            stats -> QuizStatsScreen(store, onBack = { showStats = false })
            stage == QuizSession.Stage.Loading -> QuizScaffold(onClose = onClose) {}
            stage == QuizSession.Stage.Failed -> QuizScaffold(onClose = onClose) {
                QuizError { loads++ }
            }
            stage == QuizSession.Stage.Intro -> QuizIntroView(s, store, onClose)
            stage == QuizSession.Stage.Question -> QuizQuestionScreen(s, store, content, onClose, onOpenPiece, onOpenStory)
            else -> QuizResultView(
                s, store, premium, onClose = onClose,
                onStats = { showStats = true },
                onQuick = { session = QuizSession(QuizLaunch.Quick) },
                onLocked = onLocked,
            )
        }
    }
}

/** EmptyStateView with "Try again" (the quiz didn't load). */
@Composable
private fun QuizError(onRetry: () -> Unit) {
    val p = DC.palette
    Column(
        Modifier.fillMaxWidth().padding(top = 120.dp, start = 24.dp, end = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(stringResource(R.string.quiz_error_title), style = Typography.titleS, color = p.ink, textAlign = TextAlign.Center)
        Text(stringResource(R.string.quiz_error_message), style = Typography.body15, color = p.ink2, textAlign = TextAlign.Center)
        TextButton(onClick = onRetry) { Text(stringResource(R.string.state_retry), style = Typography.buttonS, color = p.accent) }
    }
}

// MARK: - Q0 intro

@Composable
private fun QuizIntroView(session: QuizSession, store: QuizStore, onClose: () -> Unit) {
    val p = DC.palette
    QuizScaffold(
        onClose = onClose, contentTop = 128.dp,
        bottom = { QuizPrimaryButton(stringResource(R.string.quiz_intro_start)) { session.start() } },
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            BrandMedallion(264.dp)
            QuizLabel(roundLabel(session), Modifier.padding(top = 22.dp), color = p.accent, center = true)
            Text(
                stringResource(if (session.launch == QuizLaunch.Quick) R.string.quiz_quick_title else R.string.quiz_name),
                Modifier.padding(top = 8.dp).semantics { heading() },
                style = Typography.display, color = p.ink, textAlign = TextAlign.Center,
            )
            Text(stringResource(R.string.quiz_intro_meta), Modifier.padding(top = 10.dp), style = QuizType.body17, color = p.ink2)
            if (session.launch == QuizLaunch.Daily && store.currentStreak > 0) {
                Row(Modifier.padding(top = 22.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuizNotes("11111", size = 14.dp, spacing = 2.dp, decorative = true)
                    Text(pluralStringResource(R.plurals.quiz_streak_days, store.currentStreak, store.currentStreak), style = Typography.meta13, color = p.ink2)
                }
            }
        }
    }
}

