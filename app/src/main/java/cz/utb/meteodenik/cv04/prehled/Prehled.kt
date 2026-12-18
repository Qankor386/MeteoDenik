package cz.utb.meteodenik.cv04.prehled

data class Mesto(
    val nazev: String,
    val teplota: Double
)

fun Double.jakoCelsia(): String {
    return "$this C"
}

fun Mesto.popis(): String {
    return "$nazev: ${teplota.jakoCelsia()}"
}

sealed interface StavPrehledu {
    object NacitaSe : StavPrehledu
    object Chyba : StavPrehledu
    object Prazdno : StavPrehledu
    data class Hotovo(val mesta: List<Mesto>) : StavPrehledu
}

class Prehled(private val mesta: List<Mesto>) {

    private val stav: StavPrehledu =
        if (mesta.isEmpty()) {
            StavPrehledu.Prazdno
        } else {
            StavPrehledu.Hotovo(mesta)
        }

    fun textStavu(): String {
        return when (stav) {
            StavPrehledu.NacitaSe -> "Načítám…"
            StavPrehledu.Chyba -> "Chyba"
            StavPrehledu.Prazdno -> "Nic tu není"
            is StavPrehledu.Hotovo -> "Měst: ${stav.mesta.size}"
        }
    }

    fun nejteplejsi(): Mesto? {
        return mesta.maxByOrNull { it.teplota }
    }

    fun vypis() {
        mesta.forEach {
            println(it.popis())
        }

        println(textStavu())

        nejteplejsi()?.let {
            println("Nejtepleji: ${it.nazev} (${it.teplota.jakoCelsia()})")
        }
    }
}

fun main() {
    val prehled = Prehled(
        listOf(
            Mesto("Zlín", 21.4),
            Mesto("Brno", 23.0),
            Mesto("Otrokovice", 20.9)
        )
    )

    prehled.vypis()
}