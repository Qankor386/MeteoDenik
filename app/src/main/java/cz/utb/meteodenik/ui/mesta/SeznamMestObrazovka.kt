package cz.utb.meteodenik.ui.mesta

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import androidx.compose.runtime.remember

@Composable
fun MestoKarta(
    mesto: Mesto,
    vybrane: Boolean,
    onKliknuti: () -> Unit,
    onSmazat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val popisSmazani = stringResource(
        R.string.mesto_smazat_popis,
        mesto.nazev
    )

    Card(
        onClick = onKliknuti,
        modifier = modifier.fillMaxWidth(),
        border = if (vybrane) {
            BorderStroke(
                width = 2.dp,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            null
        }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .semantics {
                        contentDescription = mesto.nazev
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mesto.nazev.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mesto.nazev,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = if (mesto.teplotaC != null) {
                        stringResource(
                            R.string.mesto_teplota,
                            mesto.teplotaC
                        )
                    } else {
                        stringResource(R.string.mesto_teplota_neznama)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TextButton(
                onClick = onSmazat,
                modifier = Modifier.semantics {
                    contentDescription = popisSmazani
                }
            ) {
                Text(stringResource(R.string.mesto_smazat))
            }
        }
    }
}

@Composable
fun PridatMestoRadek(
    nazev: String,
    onNazevChange: (String) -> Unit,
    onPridat: () -> Unit,
    jeChyba: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = nazev,
                onValueChange = onNazevChange,
                label = {
                    Text(stringResource(R.string.mesto_pole_label))
                },
                singleLine = true,
                isError = jeChyba,
                supportingText = if (jeChyba) {
                    {
                        Text(stringResource(R.string.mesto_duplikat))
                    }
                } else {
                    null
                },
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = onPridat,
                enabled = nazev.isNotBlank()
            ) {
                Text(stringResource(R.string.mesto_pridat))
            }
        }
    }
}

@Composable
fun MestaSeznam(
    mesta: List<Mesto>,
    vybraneMestoId: Int?,
    onMestoKliknuto: (Int) -> Unit,
    onSmazatMesto: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (mesta.isEmpty()) {
        Text(
            text = stringResource(R.string.mesta_prazdno),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(vertical = 32.dp)
        )
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = mesta,
                key = { mesto -> mesto.id }
            ) { mesto ->
                MestoKarta(
                    mesto = mesto,
                    vybrane = mesto.id == vybraneMestoId,
                    onKliknuti = {
                        onMestoKliknuto(mesto.id)
                    },
                    onSmazat = {
                        onSmazatMesto(mesto.id)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeznamMestObsah(
    uiState: MestaUiState,
    onMestoKliknuto: (Int) -> Unit,
    onSmazatMesto: (Int) -> Unit,
    onPridatMesto: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Rozepsaný text patří pouze vstupnímu poli, proto ho držíme
    // v rememberSaveable, nikoli ve ViewModelu.
    var novyNazev by rememberSaveable {
        mutableStateOf("")
    }

    var jeDuplikat by rememberSaveable {
        mutableStateOf(false)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(text = stringResource(R.string.mesta_titulek))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            PridatMestoRadek(
                nazev = novyNazev,
                onNazevChange = { novyText ->
                    novyNazev = novyText
                    jeDuplikat = false
                },
                onPridat = {
                    val nazev = novyNazev.trim()

                    if (nazev.isNotEmpty()) {
                        val existuje = uiState.mesta.any { mesto ->
                            mesto.nazev.trim().equals(
                                nazev,
                                ignoreCase = true
                            )
                        }

                        if (existuje) {
                            jeDuplikat = true
                        } else {
                            onPridatMesto(nazev)
                            novyNazev = ""
                            jeDuplikat = false
                        }
                    }
                },
                jeChyba = jeDuplikat
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Text(
                text = pluralStringResource(
                    R.plurals.mesta_pocet,
                    uiState.mesta.size,
                    uiState.mesta.size
                ),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            MestaSeznam(
                mesta = uiState.mesta,
                vybraneMestoId = uiState.vybraneMestoId,
                onMestoKliknuto = onMestoKliknuto,
                onSmazatMesto = onSmazatMesto,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    mestaViewModel: MestaViewModel = viewModel()
) {
    val uiState by mestaViewModel.uiState.collectAsStateWithLifecycle()

    SeznamMestObsah(
        uiState = uiState,
        onMestoKliknuto = { id ->
            mestaViewModel.vyberMesto(id)
            onMestoKliknuto(id)
        },
        onSmazatMesto = mestaViewModel::smazMesto,
        onPridatMesto = mestaViewModel::pridejMesto,
        modifier = modifier
    )
}

@Preview(
    name = "Obrazovka — světlá",
    showBackground = true
)
@Preview(
    name = "Obrazovka — tmavá",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SeznamMestObsahPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            uiState = MestaUiState(
                mesta = ukazkovaMesta
            ),
            onMestoKliknuto = {},
            onSmazatMesto = {},
            onPridatMesto = {}
        )
    }
}

@Preview(
    name = "Obrazovka — prázdný seznam",
    showBackground = true
)
@Composable
private fun SeznamMestObsahPrazdnaPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            uiState = MestaUiState(),
            onMestoKliknuto = {},
            onSmazatMesto = {},
            onPridatMesto = {}
        )
    }
}

@Preview(
    name = "Prázdný seznam",
    showBackground = true
)
@Composable
private fun MestaSeznamPrazdnyPreview() {
    MeteoDenikTheme {
        MestaSeznam(
            mesta = emptyList(),
            vybraneMestoId = null,
            onMestoKliknuto = {},
            onSmazatMesto = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PridatMestoRadekPreview() {
    MeteoDenikTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            PridatMestoRadek(
                nazev = "",
                onNazevChange = {},
                onPridat = {},
                jeChyba = false
            )

            Spacer(modifier = Modifier.height(16.dp))

            PridatMestoRadek(
                nazev = "Zlín",
                onNazevChange = {},
                onPridat = {},
                jeChyba = false
            )

            Spacer(modifier = Modifier.height(16.dp))

            PridatMestoRadek(
                nazev = "Zlín",
                onNazevChange = {},
                onPridat = {},
                jeChyba = true
            )
        }
    }
}

@Preview(name = "Karta — světlá", showBackground = true)
@Preview(
    name = "Karta — tmavá",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun MestoKartaPreview() {
    MeteoDenikTheme {
        MestoKarta(
            mesto = ukazkovaMesta.first(),
            vybrane = true,
            onKliknuti = {},
            onSmazat = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

internal val ukazkovaMesta = listOf(
    Mesto(id = 1, nazev = "Zlín", teplotaC = 18.5),
    Mesto(id = 2, nazev = "Brno", teplotaC = 21.0),
    Mesto(id = 3, nazev = "Uherské Hradiště", teplotaC = null)
)
