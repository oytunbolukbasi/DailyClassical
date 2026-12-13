package co.dailyclassical.app.ui.seruven

import androidx.compose.runtime.staticCompositionLocalOf
import co.dailyclassical.app.data.ContentRepository
import co.dailyclassical.app.data.SeruvenStore

/**
 * What the composer sheet and the piece page need to show Serüven (iOS reaches these through the
 * environment). Provided by RootScreen; null in previews and tests, where the sections stay hidden.
 */
class SeruvenHooks(
    val content: ContentRepository,
    val store: SeruvenStore,
    val premium: Boolean,
    val openStory: (momentId: String) -> Unit,
    /** Close the sheet, switch to Keşfet and show Serüven home → this composer. */
    val openComposerJourney: (composerId: String) -> Unit,
)

val LocalSeruven = staticCompositionLocalOf<SeruvenHooks?> { null }
