package co.dailyclassical.app.ui.paywall

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * What a screen needs to gate content (iOS `ContentStore.isLocked` + `router.present(.paywall)`),
 * provided by RootScreen and rebuilt when Premium, today's piece or the composers change.
 *
 * Free readers get today's piece and, on a composer's birthday, every piece by that composer (the
 * birthday gift); everything else needs Premium.
 */
@Immutable
class Access(
    val premium: Boolean,
    private val todayId: String?,
    /** Pieces open today because it is their composer's birthday (never today's piece) → their composer. */
    private val gifts: Map<String, String>,
    /** Composers celebrating today, in display order (Library's birthday line). */
    val birthdayComposers: List<co.dailyclassical.app.data.Composer>,
    /** Opens the paywall over everything. */
    val openPaywall: () -> Unit,
) {
    fun isLocked(pieceId: String): Boolean = !premium && pieceId != todayId && pieceId !in gifts

    /** Shown on rows to free readers only ("Open today"), as on iOS. */
    fun isBirthdayGift(pieceId: String): Boolean = !premium && pieceId in gifts

    /** A free reader opening a gift piece: Library says the next day that those pieces closed again (iOS ContentStore.piece). */
    fun noteOpened(pieceId: String, day: String) {
        if (!premium) gifts[pieceId]?.let { co.dailyclassical.app.data.Birthdays.noteGiftOpened(day, it) }
    }
}

/** Everything open, no paywall: previews and anything outside RootScreen. */
val LocalAccess = staticCompositionLocalOf {
    Access(premium = true, todayId = null, gifts = emptyMap(), birthdayComposers = emptyList(), openPaywall = {})
}
