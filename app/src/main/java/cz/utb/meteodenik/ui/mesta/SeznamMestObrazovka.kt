package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R
import cz.utb.meteodenik.prace.Planovac
import androidx.compose.runtime.remember
import androidx.work.WorkManager

@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    mestaViewModel: MestaViewModel = hiltViewModel()
) {
    val stav by mestaViewModel.uiState.collectAsStateWithLifecycle()

    val vysledky by mestaViewModel.vysledkyHledani
        .collectAsStateWithLifecycle()

    val hledaniDokonceno by mestaViewModel.hledaniDokonceno
        .collectAsStateWithLifecycle()

    var dotaz by rememberSaveable { mutableStateOf("") }

    val context = LocalContext.current

    val historieWorkFlow = remember(context) {
        WorkManager.getInstance(context)
            .getWorkInfosForUniqueWorkFlow(
                Planovac.JMENO_HISTORIE_AKTUALIZACE
            )
    }

    val historieWorkInfos by historieWorkFlow
        .collectAsStateWithLifecycle(
            initialValue = emptyList()
        )

    Scaffold(modifier = modifier) { insety ->
        Column(modifier = Modifier.padding(insety)) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.mesta_titulek),
                    style = MaterialTheme.typography.headlineSmall
                )

                TextButton(
                    onClick = {
                        mestaViewModel.obnov(vynutit = true)
                    }
                ) {
                    Text(stringResource(R.string.akce_obnovit))
                }

                TextButton(
                    onClick = mestaViewModel::prepniJednotku
                ) {
                    Text(stringResource(R.string.prepnout_jednotky))
                }
            }

            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        Planovac.naplanujDenniAktualizaci(context)
                    }
                ) {
                    Text("Naplánovat aktualizaci")
                }

                Button(
                    onClick = {
                        Planovac.aktualizujHned(context)
                    }
                ) {
                    Text("Aktualizovat hned")
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = dotaz,
                    onValueChange = { dotaz = it },
                    label = {
                        Text(stringResource(R.string.nazev_mesta))
                    },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                TextButton(
                    onClick = {
                        mestaViewModel.najdiMesta(dotaz)
                    },
                    enabled = dotaz.isNotBlank()
                ) {
                    Text(stringResource(R.string.vyhledat_mesto))
                }
            }

            if (vysledky.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                ) {
                    items(vysledky) { nalezene ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement =
                                Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = nalezene.nazev,
                                modifier = Modifier.weight(1f)
                            )

                            TextButton(
                                onClick = {
                                    mestaViewModel.pridejMesto(nalezene)
                                    dotaz = ""
                                }
                            ) {
                                Text(
                                    stringResource(R.string.pridat_mesto)
                                )
                            }
                        }
                    }
                }
            } else if (hledaniDokonceno) {
                Text(
                    text = stringResource(R.string.mesta_nenalezena),
                    modifier = Modifier.padding(16.dp)
                )
            }

            HistorieSekce()

            Button(
                onClick = {
                    Planovac.naplanujHistorii(context, "Zlín")
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text("Naplánovat historii")
            }

            Text(
                text = "Stav úlohy: ${
                    historieWorkInfos.firstOrNull()?.state?.name
                        ?: "Nenaplánováno"
                }",
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 4.dp
                )
            )

            SeznamMestObsah(
                stav = stav,
                onZkusitZnovu = {
                    mestaViewModel.obnov(vynutit = true)
                },
                onMestoKliknuto = onMestoKliknuto
            )
        }
    }
}