package pl.zbiorki.app.data

import java.util.UUID

/** Jedna osoba na liście. Kwoty trzymamy w groszach. [kwota] to to, co osoba faktycznie dała. */
data class Wpis(
    val id: String = UUID.randomUUID().toString(),
    val numer: Int,
    val osoba: String,
    val kwota: Long,
)

/**
 * Lista (zbiórka): do czego jest, jaki ma cel i kto ile wpłacił.
 * [skladka] to kwota, którą ma zapłacić każdy (0 = brak stałej składki).
 */
data class Zbiorka(
    val id: String = UUID.randomUUID().toString(),
    val nazwa: String,
    val cel: Long,
    val skladka: Long = 0,
    val wpisy: List<Wpis> = emptyList(),
    val utworzono: Long = System.currentTimeMillis(),
) {
    /** Ile z wpłaty liczy się do celu (ze składką: najwyżej składka, reszta wraca do osoby). */
    fun zaliczono(w: Wpis): Long = if (skladka > 0) minOf(w.kwota, skladka) else w.kwota

    /** Ile reszty trzeba wydać tej osobie. */
    fun reszta(w: Wpis): Long = if (skladka > 0) maxOf(0L, w.kwota - skladka) else 0L

    /** Ile jeszcze brakuje tej osobie do składki. */
    fun brakujeOdOsoby(w: Wpis): Long = if (skladka > 0) maxOf(0L, skladka - w.kwota) else 0L

    val suma: Long get() = wpisy.sumOf { zaliczono(it) }
    val resztaRazem: Long get() = wpisy.sumOf { reszta(it) }

    /** Dodatnie = ile jeszcze brakuje, 0 = zgadza się, ujemne = nadwyżka. */
    val brakuje: Long get() = cel - suma

    /** Ile osób potrzeba, gdy cel dzieli się równo przez składkę (np. 765 / 45 = 17). */
    val planowanaLiczbaOsob: Int? get() = if (skladka > 0 && cel % skladka == 0L) (cel / skladka).toInt() else null
}
