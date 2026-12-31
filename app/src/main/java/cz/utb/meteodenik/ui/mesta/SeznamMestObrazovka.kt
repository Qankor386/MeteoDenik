package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R

@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    mestaViewModel: MestaViewModel = hiltViewModel()
) {
    val stav by mestaViewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier
    ) { insety ->
        Column(
            modifier = Modifier.padding(insety)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 12.dp
                    ),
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
                    Text(
                        text = stringResource(R.string.akce_obnovit)
                    )
                }

                TextButton(
                    onClick = mestaViewModel::prepniJednotku
                ) {
                    Text(
                        stringResource(R.string.prepnout_jednotky)
                    )
                }
            }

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
