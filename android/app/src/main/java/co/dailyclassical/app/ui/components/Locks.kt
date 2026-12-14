package co.dailyclassical.app.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import co.dailyclassical.app.R
import co.dailyclassical.app.data.PieceSummary
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Typography

/** A piece row's trailing mark (iOS LibraryRow): the 18 dp lock in ink3 when it needs Premium, else the chevron. */
@Composable
fun RowTrailing(locked: Boolean, modifier: Modifier = Modifier) {
    val p = DC.palette
    if (locked) Icon(painterResource(R.drawable.ic_lock), null, modifier.size(18.dp), tint = p.ink3)
    else Icon(painterResource(R.drawable.ic_chevron_forward_small), null, modifier.size(8.dp, 14.dp), tint = p.ink3)
}

/** TalkBack reads "Premium" on a locked row (iOS `common.locked.accessibilityLabel`). */
@Composable
fun Modifier.lockedSemantics(locked: Boolean): Modifier {
    if (!locked) return this
    val label = stringResource(R.string.common_locked)
    return this.semantics(mergeDescendants = true) { stateDescription = label }
}

/** The tap label of a locked row: "Opens Premium" (iOS `library.row.locked.accessibilityHint`). */
@Composable
fun lockedClickLabel(locked: Boolean): String? = if (locked) stringResource(R.string.library_row_locked_hint) else null

/** "Tchaikovsky · 1893", "… · Today", plus " · Open today" in accent on a birthday gift (iOS PieceMetaLine). */
@Composable
fun PieceMetaLine(piece: PieceSummary, isToday: Boolean, gift: Boolean = false) {
    val p = DC.palette
    Row {
        Text(
            stringResource(if (isToday) R.string.library_row_meta_today else R.string.library_row_meta, piece.composer.shortName, piece.year.toString()),
            style = Typography.meta13, color = p.ink2,
        )
        if (gift) Text(" · " + stringResource(R.string.birthday_open_today), style = Typography.meta13, color = p.accent)
    }
}
