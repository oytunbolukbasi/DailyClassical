package co.dailyclassical.app.ui.discover

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import co.dailyclassical.app.data.GlossaryTerm
import co.dailyclassical.app.ui.components.RichText
import java.text.Collator
import java.text.Normalizer
import java.util.Locale

/**
 * Case-, diacritic- and width-insensitive, locale-aware matching ("minor" finds "minör",
 * "dvorak" finds "Dvořák", Turkish "i"/"İ" fold correctly) with accent highlighting
 * (iOS Features/Search/TextMatch.swift).
 */
object TextMatch {
    fun normalized(query: String): String = query.trim()

    /** [text] folded to a comparable form, with the index in [text] each folded char came from. */
    private class Folded(val text: String, val origin: IntArray)

    private fun fold(text: String, locale: Locale): Folded {
        val out = StringBuilder()
        val origin = ArrayList<Int>(text.length)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val len = Character.charCount(cp)
            val lower = String(Character.toChars(cp)).lowercase(locale)
            val decomposed = Normalizer.normalize(lower, Normalizer.Form.NFKD)
            for (c in decomposed) {
                val type = Character.getType(c)
                if (type == Character.NON_SPACING_MARK.toInt() || type == Character.ENCLOSING_MARK.toInt() ||
                    type == Character.COMBINING_SPACING_MARK.toInt()) continue
                // Dotless ı folds onto i, so a search typed without Turkish letters still finds it.
                out.append(if (c == 'ı') 'i' else c)
                origin.add(i)
            }
            i += len
        }
        return Folded(out.toString(), origin.toIntArray())
    }

    fun key(text: String, locale: Locale): String = fold(text, locale).text

    fun matches(text: String?, query: String, locale: Locale): Boolean {
        if (text == null || query.isEmpty()) return false
        val q = fold(query, locale).text
        return q.isNotEmpty() && fold(text, locale).text.contains(q)
    }

    /** [text] with every occurrence of [query] coloured [color] (no background, SPEC §3.12). */
    fun highlighted(text: String, query: String, locale: Locale, color: Color): AnnotatedString = buildAnnotatedString {
        append(text)
        if (query.isEmpty()) return@buildAnnotatedString
        val q = fold(query, locale).text
        if (q.isEmpty()) return@buildAnnotatedString
        val f = fold(text, locale)
        var from = 0
        while (from <= f.text.length - q.length) {
            val at = f.text.indexOf(q, from)
            if (at < 0) break
            val start = f.origin[at]
            val lastOrigin = f.origin[at + q.length - 1]
            val end = lastOrigin + Character.charCount(text.codePointAt(lastOrigin))
            addStyle(SpanStyle(color = color), start, end)
            from = at + q.length
        }
    }
}

fun contentLocale(language: String): Locale = Locale.forLanguageTag(language)

fun collator(language: String): Collator = Collator.getInstance(contentLocale(language))

/** iOS `GlossaryTerm.summary`: the one-line `short`, or the definition, as plain text. */
val GlossaryTerm.summary: String get() = RichText.plain(short ?: definition)

/** iOS `ContentStore.sortedGlossary`: A–Z in the content language. */
fun sortedGlossary(terms: Collection<GlossaryTerm>, language: String): List<GlossaryTerm> {
    val c = collator(language)
    return terms.sortedWith { a, b -> c.compare(a.term, b.term) }
}

/**
 * Index letters follow the content language's alphabet: Turkish keeps Ç, Ğ, İ, Ö, Ş, Ü as
 * letters of their own; other accents fold onto the base letter (Idée → I, Ländler → L).
 */
object GlossaryIndex {
    private val turkish = "ABCÇDEFGĞHIİJKLMNOÖPRSŞTUÜVYZQWX".map { it.toString() }.toSet()
    private val latin = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".map { it.toString() }.toSet()

    fun letter(term: String, locale: Locale): String {
        if (term.isEmpty()) return "#"
        val first = String(Character.toChars(term.codePointAt(0)))
        val alphabet = if (locale.language == "tr") turkish else latin
        val upper = first.uppercase(locale)
        if (upper in alphabet) return upper
        val folded = Normalizer.normalize(first, Normalizer.Form.NFD)
            .filter { Character.getType(it) != Character.NON_SPACING_MARK.toInt() }
            .uppercase(locale)
        if (folded in alphabet) return folded
        return "#"
    }
}

/** The last five searches, newest first, kept on this device only (iOS `RecentSearches`). */
object RecentSearches {
    private const val PREFS = "discover"
    private const val KEY = "recentSearches"
    private const val SEPARATOR = "\u001F"
    const val LIMIT = 5

    fun load(context: Context): List<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
            ?.split(SEPARATOR)?.filter { it.isNotEmpty() }.orEmpty()

    fun save(context: Context, list: List<String>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY, list.joinToString(SEPARATOR)).apply()
    }

    fun adding(query: String, list: List<String>, locale: Locale): List<String> {
        val k = TextMatch.key(query, locale)
        return (listOf(query) + list.filter { TextMatch.key(it, locale) != k }).take(LIMIT)
    }
}
