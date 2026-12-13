package pl.zbiorki.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import pl.zbiorki.app.data.Wpis
import pl.zbiorki.app.data.Zbiorka
import pl.zbiorki.app.data.ZbiorkiRepository
import java.io.File

class ZbiorkiViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = ZbiorkiRepository(File(app.filesDir, "zbiorki.json"))
    private val saveMutex = Mutex()

    private val _zbiorki = MutableStateFlow(repo.load())
    val zbiorki: StateFlow<List<Zbiorka>> = _zbiorki.asStateFlow()

    private fun update(block: (List<Zbiorka>) -> List<Zbiorka>) {
        _zbiorki.update(block)
        viewModelScope.launch(Dispatchers.IO) {
            saveMutex.withLock { repo.save(_zbiorki.value) }
        }
    }

    private fun updateZbiorka(id: String, block: (Zbiorka) -> Zbiorka) =
        update { list -> list.map { if (it.id == id) block(it) else it } }

    /** Nowa lista ląduje na początku karuzeli. Zwraca jej id. */
    fun dodajZbiorke(nazwa: String, cel: Long, skladka: Long): String {
        val z = Zbiorka(nazwa = nazwa, cel = cel, skladka = skladka)
        update { listOf(z) + it }
        return z.id
    }

    fun edytujZbiorke(id: String, nazwa: String, cel: Long, skladka: Long) =
        updateZbiorka(id) { it.copy(nazwa = nazwa, cel = cel, skladka = skladka) }

    fun usunZbiorke(id: String) = update { list -> list.filterNot { it.id == id } }

    /** Numerek nadawany automatycznie: kolejny po ostatnim. */
    fun dodajWpis(zbiorkaId: String, osoba: String, kwota: Long) = updateZbiorka(zbiorkaId) { z ->
        val numer = (z.wpisy.maxOfOrNull { it.numer } ?: 0) + 1
        z.copy(wpisy = z.wpisy + Wpis(numer = numer, osoba = osoba, kwota = kwota))
    }

    fun edytujWpis(zbiorkaId: String, wpisId: String, osoba: String, kwota: Long) =
        updateZbiorka(zbiorkaId) { z ->
            z.copy(wpisy = z.wpisy.map { if (it.id == wpisId) it.copy(osoba = osoba, kwota = kwota) else it })
        }

    /** Po usunięciu numery są układane od nowa (1, 2, 3...), żeby nie było dziur. */
    fun usunWpis(zbiorkaId: String, wpisId: String) = updateZbiorka(zbiorkaId) { z ->
        val reszta = z.wpisy.filterNot { it.id == wpisId }
            .mapIndexed { i, w -> w.copy(numer = i + 1) }
        z.copy(wpisy = reszta)
    }
}
