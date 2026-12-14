package co.dailyclassical.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import co.dailyclassical.app.BuildConfig
import java.time.LocalDate

/**
 * Composer birthdays (iOS Core/Services/Birthdays.swift; server backend/src/lib/birthday.ts). On a
 * composer's birthday every piece by that composer is open to free readers for the day (the
 * birthday gift). composers.yaml `birthday` is "MM-DD"; 29 February is celebrated on 28 February
 * outside leap years. Two composers can share a day: today's piece's composer comes first,
 * otherwise the elder.
 *
 * Android has the gift (the lock rule, "Open today" on rows, Library's lines) but not yet the
 * birthday capsule, page and notification copy of iOS 1.3.
 */
object Birthdays {
    private const val SIMULATE_KEY = "debugBirthdayComposer"
    /** The last day a free reader opened a gift piece ("YYYY-MM-DD|composerId"), and the day Library's line was dismissed. */
    private const val GIFT_OPENED_KEY = "birthdayGiftOpened"
    private const val GIFT_LINE_DISMISSED_KEY = "birthdayGiftLineDismissed"

    private var prefs: SharedPreferences? = null

    /** Debug builds (Settings › Test): pretend today is these composers' birthday (comma-separated ids). Observable. */
    var simulated by mutableStateOf<String?>(null)
        private set

    /** Bumped when Library's gift line is dismissed, so it redraws. */
    var giftLineRevision by mutableStateOf(0)
        private set

    fun init(context: Context) {
        val sp = context.getSharedPreferences("birthdays", Context.MODE_PRIVATE)
        prefs = sp
        simulated = if (BuildConfig.DEBUG) sp.getString(SIMULATE_KEY, null) else null
    }

    fun simulate(ids: String?) {
        simulated = ids
        prefs?.edit()?.putString(SIMULATE_KEY, ids)?.apply()
    }

    fun monthDay(birthday: String, year: Int): String {
        if (birthday != "02-29") return birthday
        val leap = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0
        return if (leap) birthday else "02-28"
    }

    /** Composers celebrated on [date] ([today] when simulating), in display order. */
    fun celebrated(date: LocalDate, composers: Collection<Composer>, todayComposerId: String? = null, today: LocalDate = LocalDate.now()): List<Composer> {
        val sim = simulated
        val list = if (!sim.isNullOrEmpty() && date == today) {
            val ids = sim.split(",").toSet()
            composers.filter { it.id in ids }
        } else {
            val md = "%02d-%02d".format(date.monthValue, date.dayOfMonth)
            composers.filter { c -> c.birthday?.let { monthDay(it, date.year) == md } ?: false }
        }
        return list.sortedWith(compareBy<Composer> { if (it.id == todayComposerId) 0 else 1 }.thenBy { it.birthYear ?: 0 })
    }

    /** "Mozart’s" / "Mozart’ın" / "Mozarts" (iOS BirthdayCopy.possessive). */
    fun possessive(c: Composer, language: String): String =
        if (language == "en") "${c.shortName}’s" else c.shortGenitive ?: c.shortName

    /** A free reader opened a gift piece today: Library says the next day that those pieces closed again. */
    fun noteGiftOpened(day: String, composerId: String) {
        prefs?.edit()?.putString(GIFT_OPENED_KEY, "$day|$composerId")?.apply()
    }

    /** The composer whose gift a free reader used yesterday, for Library's one-line note; null once dismissed. */
    fun giftEndedComposerId(today: LocalDate): String? {
        val sp = prefs ?: return null
        val opened = sp.getString(GIFT_OPENED_KEY, null)?.split("|")?.takeIf { it.size == 2 } ?: return null
        if (opened[0] != today.minusDays(1).toString()) return null
        if (sp.getString(GIFT_LINE_DISMISSED_KEY, null) == today.toString()) return null
        return opened[1]
    }

    fun dismissGiftEndedLine(today: LocalDate) {
        prefs?.edit()?.putString(GIFT_LINE_DISMISSED_KEY, today.toString())?.apply()
        giftLineRevision++
    }
}
