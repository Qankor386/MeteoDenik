package cz.utb.meteodenik.ui.detail

import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam

data class DetailUiState(
    val mesto: Mesto? = null,
    val pocasi: MeteoZaznam? = null
)
