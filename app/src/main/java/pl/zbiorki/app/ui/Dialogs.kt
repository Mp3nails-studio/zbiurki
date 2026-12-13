package pl.zbiorki.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import pl.zbiorki.app.util.formatKwota
import pl.zbiorki.app.util.osobyText
import pl.zbiorki.app.util.parseKwota

/** Dialog nowej / edytowanej listy: do czego jest, cel i (opcjonalnie) ile ma zapłacić każdy. */
@Composable
fun ListaDialog(
    title: String,
    confirmLabel: String,
    initialNazwa: String = "",
    initialCel: String = "",
    initialSkladka: String = "",
    onDismiss: () -> Unit,
    onConfirm: (nazwa: String, cel: Long, skladka: Long) -> Unit,
) {
    var nazwa by rememberSaveable { mutableStateOf(initialNazwa) }
    var cel by rememberSaveable { mutableStateOf(initialCel) }
    var skladka by rememberSaveable { mutableStateOf(initialSkladka) }

    val celValue = parseKwota(cel)
    // puste pole = brak stałej składki (0)
    val skladkaValue: Long? = if (skladka.isBlank()) 0L else parseKwota(skladka)
    val ok = nazwa.isNotBlank() &&
        celValue != null && celValue > 0 &&
        skladkaValue != null && (skladkaValue == 0L || skladkaValue <= celValue)

    val hint: String? = if (celValue != null && celValue > 0 && skladkaValue != null && skladkaValue > 0) {
        if (celValue % skladkaValue == 0L) {
            "Wychodzi ${osobyText((celValue / skladkaValue).toInt())} po ${formatKwota(skladkaValue)}"
        } else {
            "Cel nie dzieli się równo przez składkę"
        }
    } else {
        null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nazwa,
                    onValueChange = { nazwa = it },
                    label = { Text("Do czego jest lista") },
                    maxLines = 2,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
                OutlinedTextField(
                    value = cel,
                    onValueChange = { cel = it },
                    label = { Text("Cel (zł)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                OutlinedTextField(
                    value = skladka,
                    onValueChange = { skladka = it },
                    label = { Text("Ile ma zapłacić każdy (zł) – opcjonalnie") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                if (hint != null) {
                    Text(
                        hint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = ok,
                onClick = {
                    if (celValue != null && skladkaValue != null) {
                        onConfirm(nazwa.trim(), celValue, skladkaValue)
                    }
                },
            ) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } },
    )
}

/**
 * Dialog osoby na liście: imię i nazwisko oraz ile dała. Numerek jest nadawany sam.
 * Gdy lista ma składkę, na bieżąco pokazuje resztę do wydania.
 */
@Composable
fun WpisDialog(
    numer: Int,
    skladka: Long,
    confirmLabel: String,
    initialOsoba: String = "",
    initialKwota: String = "",
    onDismiss: () -> Unit,
    onConfirm: (osoba: String, kwota: Long) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    var osoba by rememberSaveable { mutableStateOf(initialOsoba) }
    var kwota by rememberSaveable { mutableStateOf(initialKwota) }
    val kwotaValue = parseKwota(kwota)
    val ok = osoba.isNotBlank() && kwotaValue != null

    val reszta: Long = if (kwotaValue != null && skladka > 0) maxOf(0L, kwotaValue - skladka) else 0L
    val preview: String? = if (kwotaValue != null && skladka > 0) {
        when {
            kwotaValue > skladka -> "Reszta do wydania: ${formatKwota(reszta)}"
            kwotaValue == skladka -> "Równo – bez reszty"
            else -> "Brakuje ${formatKwota(skladka - kwotaValue)} do składki"
        }
    } else {
        null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Numer $numer") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (skladka > 0) {
                    Text(
                        "Składka: ${formatKwota(skladka)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedTextField(
                    value = osoba,
                    onValueChange = { osoba = it },
                    label = { Text("Imię i nazwisko") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                )
                OutlinedTextField(
                    value = kwota,
                    onValueChange = { kwota = it },
                    label = { Text("Ile dał(a) (zł)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                if (preview != null) {
                    Text(
                        preview,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (reszta > 0) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = ok,
                onClick = { if (kwotaValue != null) onConfirm(osoba.trim(), kwotaValue) },
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text("Usuń", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) { Text("Anuluj") }
            }
        },
    )
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } },
    )
}
