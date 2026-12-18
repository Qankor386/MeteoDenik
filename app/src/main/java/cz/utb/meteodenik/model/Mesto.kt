package cz.utb.meteodenik.model

data class Mesto(
    val nazev: String,
    val teplota: Double
)

// Ukázková data měst.
// V lekci 11 budou nahrazena daty z Open-Meteo API.
val UKAZKOVA_MESTA = listOf(
    Mesto("Zlín", 21.4),
    Mesto("Brno", 23.1),
    Mesto("Ostrava", 19.8)
)
