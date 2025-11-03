package service
import model.Aplikacija
import java.util.Locale

fun grupisi(lista: List<Aplikacija>): Map<String, Int> {
    val mapa = mutableMapOf<String, Int>()
    for (a in lista) {
        mapa[a.kategorija] = mapa.getOrDefault(a.kategorija, 0) + 1
    }
    return mapa
}

fun grupisiPoKategoriji(lista: List<Aplikacija>): Map<String, Int> {
    return lista
        .groupingBy { it.kategorija }
        .eachCount()
}

fun izracunajProsjecnuVelicinu(lista: List<Aplikacija>): Map<String, Double> {
    return lista.groupBy { it.kategorija }.mapValues { (_, app) ->
        val prosjek = app.map { it.velicina }.average()
        String.format(Locale.US, "%.2f", prosjek).toDouble()
    }
}