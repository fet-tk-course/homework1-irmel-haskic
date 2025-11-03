import java.util.Locale
import model.*
import service.*

fun topNPerCategory(lista: List<Aplikacija>, n: Int): Map<String, List<Aplikacija>> {
    return lista
        .groupBy { it.kategorija }
        .mapValues { (_, apps) ->
            apps.sortedWith(
                compareByDescending<Aplikacija> { it.prosjecnaOcjena }
                    .thenByDescending { it.brojPreuzimanja }
                    .thenBy { it.velicina }
            ).take(n)
        }
}

fun main() {
    val aplikacije: List<Aplikacija> = listOf(
        Aplikacija("TikTok", "Zabava", 1_000_000_000, 4.9, 800.0),
        Aplikacija("Instagram", "Zabava", 20_000_000_000, 4.6, 712.0),
        Aplikacija("Piazza", "Edukacija", 500_000, 3.8, 100.0),
        Aplikacija("Fantasy Premier League", "Igre", 1_000_000_000, 4.8, 500.0),
        Aplikacija("PUBG", "Igre", 1_000_000_000, 4.8, 2000.0),
        Aplikacija("Duolingo", "Edukacija", 400_000_000, 4.3, 300.0),
        Aplikacija("Spotify", "Zabava", 600_000_000, 4.8, 200.0),
        Aplikacija("Viber", "Zabava", 1_000_000, 3.3, 500.0),
        Aplikacija("e-IDDEEA", "Drzava", 50_000, 4.0, 35.0),
        Aplikacija("Subway Surfers", "Igre", 800_000_000, 4.9, 600.0)
    )

    println("=== Test 1: filtrirajPoOcjeni > 4.9 ===")
    val filtrirane = filtrirajPoOcjeni(aplikacije, 4.9)
    filtrirane.forEach { println(it) }
    assertEquals(listOf<Aplikacija>(aplikacije.first(), aplikacije.last()), filtrirane, "Filtriraj po ocjeni > 4.9")

    println("\n=== Test 2: filtrirajLambda > 4.5 ===")
    val filtriraneLambda = filtrirajLambda(aplikacije, 4.5)
    filtriraneLambda.forEach { println(it) }

    println("\n=== Test 3: grupisi ===")
    val grupisane = grupisi(aplikacije)
    println(grupisane)
    assertEquals(
        mapOf("Zabava" to 4, "Edukacija" to 2, "Igre" to 3, "Drzava" to 1),
        grupisane,
        "Grupisanje po kategoriji"
    )

    println("\n=== Test 4: grupisiPoKategoriji ===")
    val grupisaneLambda = grupisiPoKategoriji(aplikacije)
    println(grupisaneLambda)

    println("\n=== Test 5: sortirajPoPreuzimanjima ===")
    val sortirane = sortirajPoPreuzimanjima(aplikacije)
    sortirane.forEach { println(it) }

    println("\n=== Test 6: sortirajPoPreuzimanjimaNapredno ===")
    val sortirane2 = sortirajPoPreuzimanjimaNapredno(aplikacije)
    sortirane2.forEach { println(it) }

    println("\n=== Test 7: izracunajProsjecnuVelicinu ===")
    val prosjecnaVelicina = izracunajProsjecnuVelicinu(aplikacije)
    println(prosjecnaVelicina)

    println("\n=== Test 8: pretrazi ===")
    pretrazi(aplikacije, "PUBG")
    pretrazi(aplikacije, "abcdef")

    println("\n=== Test 9: Developer ===")
    val d1 = Developer("Irmel", "Haskic", filtrirane)
    val d2 = Developer("Edin", "Hodzic", aplikacije)
    val developeri = listOf(d1, d2)

    println("Prosjek ocjena developera ${d1.ime} je ${d1.izracunajProsjecnuOcjenu()}")
    println("Prosjek ocjena developera ${d2.ime} je ${d2.izracunajProsjecnuOcjenu()}")

    println("\nDeveloper sa najvise preuzimanja:")
    println(pronadjiDeveloperaSaNajvisePreuzimanja(developeri))

    println("\n=== Test 10: ispis developera ===")
    println(d1)

    var mapa = topNPerCategory(aplikacije, 3)
    println(mapa)
}

fun assertEquals(expected: Any?, actual: Any?, testName: String) {
    if (expected == actual) println("PASS: $testName")
    else println("FAIL: $testName | Expected: $expected, Actual: $actual")
}

