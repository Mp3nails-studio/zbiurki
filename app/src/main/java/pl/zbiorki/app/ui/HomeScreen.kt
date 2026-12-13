package pl.zbiorki.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pl.zbiorki.app.data.Zbiorka
import pl.zbiorki.app.util.formatKwota
import pl.zbiorki.app.util.osobyOpis
import pl.zbiorki.app.util.statusText

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeScreen(
    zbiorki: List<Zbiorka>,
    onOpen: (String) -> Unit,
    onCreate: (nazwa: String, cel: Long, skladka: Long) -> Unit,
) {
    var showNew by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { LargeTopAppBar(title = { Text("Zbiórki") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showNew = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nowa lista") },
            )
        },
    ) { padding ->
        if (zbiorki.isEmpty()) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.List,
                    contentDescription = null,
                    modifier = Modifier.size(72.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "Nie masz jeszcze żadnej listy",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Dotknij „Nowa lista”, wpisz do czego zbierasz i jaki ma być cel.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
            ) {
                val state = rememberCarouselState { zbiorki.size }
                HorizontalMultiBrowseCarousel(
                    state = state,
                    preferredItemWidth = 280.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(400.dp),
                    itemSpacing = 8.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                ) { index ->
                    val z = zbiorki[index]
                    ListCard(
                        z = z,
                        index = index,
                        modifier = Modifier.maskClip(MaterialTheme.shapes.extraLarge),
                        onClick = { onOpen(z.id) },
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "Przesuń karty, żeby zobaczyć inne listy",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(96.dp)) // miejsce nad przyciskiem
            }
        }
    }

    if (showNew) {
        ListaDialog(
            title = "Nowa lista",
            confirmLabel = "Utwórz",
            onDismiss = { showNew = false },
            onConfirm = { nazwa, cel, skladka ->
                onCreate(nazwa, cel, skladka)
                showNew = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ListCard(
    z: Zbiorka,
    index: Int,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val (bg, fg) = when (index % 3) {
        0 -> cs.primaryContainer to cs.onPrimaryContainer
        1 -> cs.tertiaryContainer to cs.onTertiaryContainer
        else -> cs.secondaryContainer to cs.onSecondaryContainer
    }
    val progress = if (z.cel > 0) (z.suma.toFloat() / z.cel).coerceIn(0f, 1f) else 0f

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
            .clickable(onClick = onClick)
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(
                "Do czego",
                style = MaterialTheme.typography.labelLarge,
                color = fg.copy(alpha = 0.7f),
            )
            Text(
                z.nazwa,
                style = MaterialTheme.typography.headlineMedium,
                color = fg,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "Cel",
                style = MaterialTheme.typography.labelLarge,
                color = fg.copy(alpha = 0.7f),
            )
            Text(
                formatKwota(z.cel),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            LinearWavyProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = fg,
                trackColor = fg.copy(alpha = 0.2f),
            )
            Text(
                "Zebrano ${formatKwota(z.suma)}",
                style = MaterialTheme.typography.titleMedium,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (z.skladka > 0) {
                Text(
                    "Po ${formatKwota(z.skladka)} od osoby",
                    style = MaterialTheme.typography.bodyMedium,
                    color = fg.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                statusText(z) + " · " + osobyOpis(z),
                style = MaterialTheme.typography.bodyMedium,
                color = fg.copy(alpha = 0.8f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
