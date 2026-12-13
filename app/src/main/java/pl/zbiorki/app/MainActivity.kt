package pl.zbiorki.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import pl.zbiorki.app.ui.DetailScreen
import pl.zbiorki.app.ui.HomeScreen
import pl.zbiorki.app.ui.ZbiorkiViewModel
import pl.zbiorki.app.ui.theme.ZbiorkiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            ZbiorkiTheme {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot(vm: ZbiorkiViewModel = viewModel()) {
    val zbiorki by vm.zbiorki.collectAsStateWithLifecycle()
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }

    BackHandler(enabled = selectedId != null) { selectedId = null }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AnimatedContent(
            targetState = selectedId,
            transitionSpec = {
                if (targetState != null) {
                    (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 4 } + fadeOut())
                } else {
                    (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                        (slideOutHorizontally { it / 3 } + fadeOut())
                }
            },
            label = "ekrany",
        ) { id ->
            val z = zbiorki.firstOrNull { it.id == id }
            if (id == null || z == null) {
                HomeScreen(
                    zbiorki = zbiorki,
                    onOpen = { selectedId = it },
                    onCreate = { nazwa, cel, skladka -> selectedId = vm.dodajZbiorke(nazwa, cel, skladka) },
                )
            } else {
                DetailScreen(
                    z = z,
                    onBack = { selectedId = null },
                    onEditList = { nazwa, cel, skladka -> vm.edytujZbiorke(z.id, nazwa, cel, skladka) },
                    onDeleteList = {
                        selectedId = null
                        vm.usunZbiorke(z.id)
                    },
                    onAddEntry = { osoba, kwota -> vm.dodajWpis(z.id, osoba, kwota) },
                    onEditEntry = { wid, osoba, kwota -> vm.edytujWpis(z.id, wid, osoba, kwota) },
                    onDeleteEntry = { wid -> vm.usunWpis(z.id, wid) },
                )
            }
        }
    }
}
