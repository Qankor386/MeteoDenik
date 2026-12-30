package cz.utb.meteodenik.ui.detail

import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.model.MeteoZaznam

data class DetailUiState(
    val pocasi: MeteoZaznam? = null,
    val nacitaSe: Boolean = true,
    val chyba: DuvodSelhani? = null
)