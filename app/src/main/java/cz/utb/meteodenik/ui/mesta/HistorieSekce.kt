package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HistorieSekce(
    viewModel: HistorieViewModel = hiltViewModel()
) {
    val stav by viewModel.stav.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Button(
            onClick = {
                viewModel.nactiHistorii()
            },
            enabled = !stav.nacitaSe
        ) {
            Text("Načti historii")
        }

        when {
            stav.nacitaSe -> {
                CircularProgressIndicator()
            }

            stav.chyba != null -> {
                Text(
                    text = "Chyba: ${stav.chyba}",
                    color = MaterialTheme.colorScheme.error
                )
            }

            stav.hodnoty.isNotEmpty() -> {
                Text(
                    text = stav.hodnoty.joinToString(" | ") {
                        "%.1f °C".format(it)
                    }
                )
            }
        }
    }
}