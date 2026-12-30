package cz.utb.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.utb.meteodenik.data.MestaZdroj
import cz.utb.meteodenik.data.Repozitare
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.navigace.Detail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val destinace = savedStateHandle.toRoute<Detail>()

    val mesto: Mesto? =
        MestaZdroj.podleId(destinace.mestoId)

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        nactiPocasi()
    }

    private fun nactiPocasi() {
        val aktualniMesto = mesto ?: return

        viewModelScope.launch {
            when (
                val vysledek = Repozitare.meteo.aktualniPocasi(
                    mesto = aktualniMesto
                )
            ) {
                is VysledekSite.Uspech -> {
                    _uiState.value = DetailUiState(
                        pocasi = vysledek.data,
                        nacitaSe = false
                    )
                }

                is VysledekSite.Selhani -> {
                    _uiState.value = DetailUiState(
                        nacitaSe = false,
                        chyba = vysledek.duvod
                    )
                }
            }
        }
    }
}