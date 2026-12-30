package cz.utb.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import cz.utb.meteodenik.data.MestaZdroj
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.navigace.Detail

class DetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // ID města získáme z navigační destinace.
    private val destinace = savedStateHandle.toRoute<Detail>()

    // Podle ID vyhledáme město ve společném zdroji dat.
    val mesto: Mesto? =
        MestaZdroj.podleId(destinace.mestoId)
}
