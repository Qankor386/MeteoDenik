
package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import cz.utb.meteodenik.data.MestaZdroj
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"

class MestaViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Veškerý stav obrazovky držíme v jednom objektu MestaUiState.
    private val _uiState = MutableStateFlow(
        MestaUiState(
            mesta = MestaZdroj.mesta.value,
            vybraneMestoId = savedStateHandle[KLIC_VYBRANE_MESTO]
        )
    )

    // UI smí stav pouze číst, nikoli přímo měnit.
    val uiState: StateFlow<MestaUiState> = _uiState.asStateFlow()

    fun vyberMesto(id: Int) {
        savedStateHandle[KLIC_VYBRANE_MESTO] = id

        _uiState.update { aktualniStav ->
            aktualniStav.copy(
                vybraneMestoId = id
            )
        }
    }

    fun pridejMesto(nazev: String) {
        val upravenyNazev = nazev.trim()

        // Prázdný nebo mezerový název ignorujeme.
        if (upravenyNazev.isBlank()) return

        MestaZdroj.pridej(upravenyNazev)

        _uiState.update { aktualniStav ->
            aktualniStav.copy(
                mesta = MestaZdroj.mesta.value
            )
        }
    }

    fun smazMesto(id: Int) {
        MestaZdroj.smaz(id)

        _uiState.update { aktualniStav ->
            aktualniStav.copy(
                mesta = MestaZdroj.mesta.value,
                vybraneMestoId = if (
                    aktualniStav.vybraneMestoId == id
                ) {
                    null
                } else {
                    aktualniStav.vybraneMestoId
                }
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("Stav", "onCleared")
    }
}
