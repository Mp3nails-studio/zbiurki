package pl.zbiorki.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pl.zbiorki.app.data.Wpis
import pl.zbiorki.app.data.Zbiorka
import pl.zbiorki.app.util.formatKwota
import pl.zbiorki.app.util.kwotaDoPola
import pl.zbiorki.app.util.osobyOpis
import pl.zbiorki.app.util.printZbiorka
import pl.zbiorki.app.util.statusText

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DetailScreen(
    z: Zbiorka,
    onBack: () -> Unit,
    onEditList: (nazwa: String, cel: Long, skladka: Long) -> Unit,
    onDeleteList: () -> Unit,
    onAddEntry: (osoba: String, kwota: Long) -> Unit,
    onEditEntry: (wpisId: String, osoba: String, kwota: Long) -> Unit,
    onDeleteEntry: (wpisId: String) -> Unit,
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Wpis?>(null) }
    var deletingEntry by remember { mutableStateOf<Wpis?>(null) }
    var showEditList by remember { mutableStateOf(false) }
    var showDeleteList by remember { mutableStateOf(false) }

    // po dodaniu osoby przewiń na dół listy
    var prevCount by remember { mutableIntStateOf(z.wpisy.size) }
    LaunchedEffect(z.wpisy.size) {
        if (z.wpisy.size > prevCount) listState.animateScrollToItem(z.wpisy.size - 1)
        prevCount = z.wpisy.size
    }

    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = { Text(z.nazwa, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wróć")
                    }
                },
                actions = {
                    IconButton(onClick = { printZbiorka(context, z) }) {
                        Icon(Icons.Default.Print, contentDescription = "Drukuj")
                    }
                    IconButton(onClick = { showEditList = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edytuj listę")
                    }
                    IconButton(onClick = { showDeleteList = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Usuń listę")
                    }
                },
            )
        },
        bottomBar = { SummaryBar(z) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAdd = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Dodaj osobę") },
            )
        },
    ) { padding ->
        if (z.wpisy.isEmpty()) {
            Box(
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Lista jest pusta.\nDodaj pierwszą osobę i ile zapłaciła.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(z.wpisy, key = { it.id }) { w ->
                    WpisRow(z, w, onClick = { editing = w })
                }
            }
        }
    }

    if (showAdd) {
        WpisDialog(
            numer = (z.wpisy.maxOfOrNull { it.numer } ?: 0) + 1,
            skladka = z.skladka,
            initialKwota = if (z.skladka > 0) kwotaDoPola(z.skladka) else "",
            confirmLabel = "Dodaj",
            onDismiss = { showAdd = false },
            onConfirm = { osoba, kwota ->
                onAddEntry(osoba, kwota)
                showAdd = false
            },
        )
    }

    editing?.let { w ->
        WpisDialog(
            numer = w.numer,
            skladka = z.skladka,
            confirmLabel = "Zapisz",
            initialOsoba = w.osoba,
            initialKwota = kwotaDoPola(w.kwota),
            onDismiss = { editing = null },
            onConfirm = { osoba, kwota ->
                onEditEntry(w.id, osoba, kwota)
                editing = null
            },
            onDelete = {
                deletingEntry = w
                editing = null
            },
        )
    }

    deletingEntry?.let { w ->
        ConfirmDialog(
            title = "Usunąć wpis?",
            text = "Numer ${w.numer}: ${w.osoba}. Kolejne numery zostaną przesunięte.",
            confirmLabel = "Usuń",
            onDismiss = { deletingEntry = null },
            onConfirm = {
                onDeleteEntry(w.id)
                deletingEntry = null
            },
        )
    }

    if (showEditList) {
        ListaDialog(
            title = "Edytuj listę",
            confirmLabel = "Zapisz",
            initialNazwa = z.nazwa,
            initialCel = kwotaDoPola(z.cel),
            initialSkladka = if (z.skladka > 0) kwotaDoPola(z.skladka) else "",
            onDismiss = { showEditList = false },
            onConfirm = { nazwa, cel, skladka ->
                onEditList(nazwa, cel, skladka)
                showEditList = false
            },
        )
    }

    if (showDeleteList) {
        ConfirmDialog(
            title = "Usunąć całą listę?",
            text = "Lista „${z.nazwa}” razem ze wszystkimi wpisami zostanie usunięta.",
            confirmLabel = "Usuń",
            onDismiss = { showDeleteList = false },
            onConfirm = {
                showDeleteList = false
                onDeleteList()
            },
        )
    }
}

@Composable
private fun WpisRow(z: Zbiorka, w: Wpis, onClick: () -> Unit) {
    val reszta = z.reszta(w)
    val brak = z.brakujeOdOsoby(w)
    val cs = MaterialTheme.colorScheme
    val support: (@Composable () -> Unit)? = when {
        reszta > 0L -> ({
            Text(
                "Reszta do wydania: ${formatKwota(reszta)}",
                fontWeight = FontWeight.Bold,
                color = cs.primary,
            )
        })
        brak > 0L -> ({
            Text(
                "Brakuje ${formatKwota(brak)} do składki",
                fontWeight = FontWeight.SemiBold,
                color = cs.error,
            )
        })
        else -> null
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            leadingContent = {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            RoundedCornerShape(16.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        w.numer.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            },
            headlineContent = {
                Text(w.osoba, maxLines = 2, overflow = TextOverflow.Ellipsis)
            },
            supportingContent = support,
            trailingContent = {
                Text(
                    formatKwota(w.kwota),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            },
        )
    }
}

/** Dolny pasek: suma, cel i ile jeszcze brakuje. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SummaryBar(z: Zbiorka) {
    val cs = MaterialTheme.colorScheme
    val progress = if (z.cel > 0) (z.suma.toFloat() / z.cel).coerceIn(0f, 1f) else 0f
    val statusColor = when {
        z.brakuje > 0 -> cs.onSurfaceVariant
        z.brakuje == 0L -> cs.primary
        else -> cs.tertiary
    }

    Surface(
        color = cs.surfaceContainerHigh,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        tonalElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text("Suma", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
                    Text(
                        formatKwota(z.suma),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Cel", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
                    Text(formatKwota(z.cel), style = MaterialTheme.typography.titleLarge)
                }
            }
            Spacer(Modifier.height(12.dp))
            LinearWavyProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                statusText(z),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = statusColor,
            )
            if (z.skladka > 0) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Po ${formatKwota(z.skladka)} od osoby · ${osobyOpis(z)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant,
                )
            }
            if (z.resztaRazem > 0L) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Łącznie reszty do wydania: ${formatKwota(z.resztaRazem)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = cs.primary,
                )
            }
        }
    }
}
