package cz.utb.meteodenik.ui.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R
import cz.utb.meteodenik.ui.mesta.textProUzivatele
import java.time.format.DateTimeFormatter

@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    modifier: Modifier = Modifier,
    detailViewModel: DetailViewModel = hiltViewModel()
) {
    val stav by detailViewModel.uiState
        .collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = stav.mesto?.nazev
                    ?: stringResource(R.string.mesto_nezname),
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (stav.pocasi != null) {
                val pocasi = stav.pocasi!!

                Text(
                    text = stringResource(
                        R.string.teplota_format,
                        pocasi.teplotaC
                    ),
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(
                        pocasi.stav.textProUzivatele()
                    ),
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(
                        R.string.detail_vlhkost,
                        pocasi.vlhkostProcent
                    )
                )

                Text(
                    text = stringResource(
                        R.string.detail_vitr,
                        pocasi.rychlostVetruKmH
                    )
                )

                Text(
                    text = stringResource(
                        R.string.detail_cas_mereni,
                        pocasi.cas.format(
                            DateTimeFormatter.ofPattern(
                                "dd.MM.yyyy HH:mm"
                            )
                        )
                    )
                )
            } else {
                Text(
                    text = stringResource(
                        R.string.detail_pocasi_nedostupne
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(onClick = onZpet) {
                Text(text = stringResource(R.string.zpet))
            }
        }
    }
}
