package cz.utb.meteodenik.ui.mesta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import cz.utb.meteodenik.model.NalezeneMesto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MestaViewModel @Inject constructor(
    private val repository: MeteoRepository,
    private val nastaveni: Nastaveni
) : ViewModel() {

    private data class StavAkce(
        val nacitaSe: Boolean = false,
        val chyba: DuvodSelhani? = null
    )

    private val stavAkce = MutableStateFlow(StavAkce())

    private val _vysledkyHledani =
        MutableStateFlow<List<NalezeneMesto>>(emptyList())

    val vysledkyHledani: StateFlow<List<NalezeneMesto>> =
        _vysledkyHledani.asStateFlow()

    private val _hledaniDokonceno = MutableStateFlow(false)

    val hledaniDokonceno: StateFlow<Boolean> =
        _hledaniDokonceno.asStateFlow()

    val uiState: StateFlow<MestaUiState> = combine(
        repository.sledujMesta(),
        nastaveni.jednotka,
        stavAkce
    ) { mesta, jednotka, akce ->
        MestaUiState(
            mesta = mesta,
            jednotka = jednotka,
            nacitaSe = akce.nacitaSe,
            chyba = akce.chyba
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MestaUiState(nacitaSe = true)
    )

    init {
        obnov()
    }

    fun obnov(vynutit: Boolean = false) {
        viewModelScope.launch {
            stavAkce.update {
                it.copy(nacitaSe = true, chyba = null)
            }

            val chyba = repository.obnovPocasi(vynutit)

            stavAkce.update {
                it.copy(nacitaSe = false, chyba = chyba)
            }
        }
    }

    fun prepniJednotku() {
        viewModelScope.launch {
            val nova =
                if (uiState.value.jednotka == JednotkaTeploty.CELSIUS)
                    JednotkaTeploty.FAHRENHEIT
                else
                    JednotkaTeploty.CELSIUS

            nastaveni.nastavJednotku(nova)
        }
    }

    fun najdiMesta(dotaz: String) {
        if (dotaz.isBlank()) return

        viewModelScope.launch {
            _vysledkyHledani.value = emptyList()
            _hledaniDokonceno.value = false

            stavAkce.update {
                it.copy(chyba = null)
            }

            when (val vysledek = repository.najdiMesta(dotaz.trim())) {
                is VysledekSite.Uspech -> {
                    _vysledkyHledani.value = vysledek.data
                    _hledaniDokonceno.value = true
                }

                is VysledekSite.Selhani -> {
                    stavAkce.update {
                        it.copy(chyba = vysledek.duvod)
                    }
                }
            }
        }
    }

    fun pridejMesto(nalezene: NalezeneMesto) {
        viewModelScope.launch {
            repository.pridejMesto(nalezene)

            _vysledkyHledani.value = emptyList()
            _hledaniDokonceno.value = false

            obnov(vynutit = true)
        }
    }
}
