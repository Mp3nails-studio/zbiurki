package pl.zbiorki.app.util

import pl.zbiorki.app.data.Zbiorka
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

val PL: Locale = Locale.forLanguageTag("pl-PL")

/** "12,50" albo "12.5" -> grosze. Zwraca null, gdy tekst nie jest poprawną kwotą. */
fun parseKwota(text: String): Long? {
    val t = text.trim().replace(" ", "").replace(',', '.')
    if (t.isEmpty()) return null
    val bd = t.toBigDecimalOrNull() ?: return null
    if (bd.signum() < 0) return null
    return bd.movePointRight(2).setScale(0, RoundingMode.HALF_UP).toLong()
}

/** Grosze -> "1 250,50 zł" (bez groszy, gdy są zerowe). */
fun formatKwota(grosze: Long): String {
    val a = abs(grosze)
    val zl = NumberFormat.getIntegerInstance(PL).format(a / 100)
    val gr = a % 100
    val sign = if (grosze < 0) "-" else ""
    return if (gr == 0L) "$sign$zl zł" else "$sign$zl,${"%02d".format(gr)} zł"
}

/** Grosze -> tekst do pola edycji ("50" albo "50,50"). */
fun kwotaDoPola(grosze: Long): String =
    if (grosze % 100 == 0L) (grosze / 100).toString() else "${grosze / 100},${"%02d".format(grosze % 100)}"

fun statusText(z: Zbiorka): String = when {
    z.brakuje > 0 -> "Brakuje ${formatKwota(z.brakuje)}"
    z.brakuje == 0L -> "Cel osiągnięty – zgadza się"
    else -> "Nadwyżka ${formatKwota(-z.brakuje)}"
}

fun osobyText(n: Int): String = when {
    n == 1 -> "1 osoba"
    n % 10 in 2..4 && n % 100 !in 12..14 -> "$n osoby"
    else -> "$n osób"
}

/** "3 z 17 osób", gdy cel dzieli się równo przez składkę, w przeciwnym razie "3 osoby". */
fun osobyOpis(z: Zbiorka): String {
    val n = z.wpisy.size
    val plan = z.planowanaLiczbaOsob
    return if (plan != null) "$n z $plan osób" else osobyText(n)
}
