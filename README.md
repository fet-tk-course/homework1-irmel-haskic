# **Zadaća 1C**

## Opis strukture

Projekat je rađen u **IntelliJ** IDE-u.

Cijeli projekat i kod u Kotlin Playgroundu dostupan je na sljedećem linku:
(https://pl.kotl.in/yHuMU6vf5)

Fajlovi u projektu su raspoređeni na sljedeći način:

- **`src/`**
    - **`model/`** -> osnovne klase
        - `Aplikacija.kt`
        - `Developer.kt`
    - **`service/`** -> funkcije
        - `Filtriranje.kt`
        - `Grupisanje.kt`
        - `Pretraga.kt`
        - `Sortiranje.kt`

    - **`main.kt`**
    
*(u README fajlu unutar projekta se nalazi isti ovakav raspored samo sa hyperlinkovima sa bržu navigaciju)*

## 1) Data klasa – “Aplikacija”

Definisana je klasa **Aplikacija** sa svojih 5 članova.

```kotlin
data class Aplikacija(
    val naziv: String,
    val kategorija: String,
    var brojPreuzimanja: Long,
    var prosjecnaOcjena: Double,
    var velicina: Double // u MB
) {
    init {
        require(naziv.isNotBlank()) { "Naziv aplikacije nije definisan." }
        require(kategorija.isNotBlank()) { "Kategorija aplikacije nije definisana." }
        require(brojPreuzimanja > 0) { "Broj preuzimanja mora biti veci od 0." }
        require(prosjecnaOcjena in 0.0..5.0) { "Prosjecna ocjena mora biti izmedju 0.0 i 5.0." }
        require(velicina > 0) { "Velicina aplikacije mora biti veca od 0 MB." }
    }

    override fun toString(): String {
        return "App: $naziv | Category: $kategorija | Rating: $prosjecnaOcjena | Downloads: ${
            formatirajBroj(
                brojPreuzimanja
            )
        } | Size: $velicina MB"
    }

    fun formatirajBroj(broj: Long): String {
        return when {
            broj >= 1_000_000_000 -> "${broj / 1_000_000_000}B+"
            broj >= 1_000_000 -> "${broj / 1_000_000}M+"
            broj >= 1_000 -> "${broj / 1_000}K+"
            else -> broj.toString()
        }
    }
}
```

U **init** bloku su postavljene osnovne provjere za validnost unesenih parametara za članove klase. Funkcija `require`
kao argument uzima uslov u odnosu na koji baca iznimku. *(funkcija uzeta kao prijedlog od AI-a)*

Pošto je klasa definisana sa ključnom riječi `data`, to znači da po defaultu ima definisan metod `toString()`, pa ćemo
ga mi overrideati odnosno prilagoditi da vrši jasan i čitljiv ispis informacija o aplikaciji. Dakle, program će ukoliko
bude ispisivao Aplikaciju kao npr `println(aplikacija)` koristiti ovaj overrideani metod.
Kao pomoćna funkcija za ljepše formatiranje broja preuzimanja definisana je `formatirajBroj`.

## 3) Filtriranje

Funkcija `filtrirajPoOcjeni` uzima listu aplikacija i ocjenu kao double i vraća sve aplikacije čija je ocjena veća od
zadane

```kotlin
fun filtrirajPoOcjeni(lista: List<Aplikacija>, ocjena: Double): List<Aplikacija> {
    val finalnaLista: MutableList<Aplikacija> = mutableListOf<Aplikacija>()
    for (i in lista) {
        if (i.prosjecnaOcjena > ocjena)
            finalnaLista.add(i)
    }
    return finalnaLista
}
```

Ovo je jednostavna verzija koja prolazi kroz listu i poredi polje `prosjecnaOcjena` sa zadanom ocjenom i ukoliko je
rezultat true datu aplikaciju šalje u novu mutable listu, pošto će se ona dinamički proširivati.

Sljedeća je naprednija verzija koja koristi lambda izraz i metod `filter()`

```kotlin
fun filtrirajLambda(lista: List<Aplikacija>, ocjena: Double): List<Aplikacija> =
    lista.filter { n: Aplikacija -> n.prosjecnaOcjena > ocjena }
```

Filter funkcija iz liste kao parametar uzima lambda izraz, u kojem je, u ovom slučaju, eksplicitno definisan ulaz kao
Aplikacija. Moguće je također i koristiti defaultni simbol `it` umjesto `n`.

Ova funkcionalnost može biti korisna kod searcha filtera.

## 4) Grupisanje po kategoriji

```kotlin
fun grupisi(lista: List<Aplikacija>): Map<String, Int> {
    val mapa = mutableMapOf<String, Int>()
    for (app in lista) {
        mapa[app.kategorija] = mapa.getOrDefault(app.kategorija, 0) + 1
    }
    return mapa
}
```

Mapa ima metod `getOrDefault` koji vraća ključ za proslijeđenu kategoriju. Ukoliko on ne postoji, uzima 0 kao
podrazumijevanu vrijednost i pravi novo mapiranje za tu kategoriju sa vrijednošću 1. Svako naredno pojavljivanje te
kategorije vrijednost će se povećati za jedan. Na ovaj način je napravljeno prebrojavanje broja aplikacija za jednu
kategoriju.

Naprednija verzija ove funkcije koristi `groupingBy()` kako bi grupisala sve aplikacije za istu kategoriju u strukturu
koja se zove *Grouping* pa onda `eachCount()` prebrojava koliko tačno ima aplikacija u svakom Groupingu i vraća mapu
String -> Int.

```kotlin
fun grupisiPoKategoriji(lista: List<Aplikacija>): Map<String, Int> {
    return lista
        .groupingBy { it.kategorija }
        .eachCount()
}
```

Grupisanje po kategoriji olakšava filtriranje aplikacija i omogućava lakši pristup određenoj aplikaciji. Naprimjer može
biti korisna kada se žele prikazati samo aplikacije jedne kategorije u searchu.

## 5) Sortiranje po broju preuzimanja

```kotlin
fun sortirajPoPreuzimanjima(lista: List<Aplikacija>): List<Aplikacija> {
    return lista.sortedByDescending { it.brojPreuzimanja }
}
```

U drugoj verziji se koristi metod `sortedWith` koji prima argument tipa **Comparator**, koji je u ovom slučaju lambda
izraz sa `compareTo`.

```kotlin
fun sortirajPoPreuzimanjimaNapredno(lista: List<Aplikacija>): List<Aplikacija> {
    return lista.sortedWith { a, b ->
        b.brojPreuzimanja.compareTo(a.brojPreuzimanja)
    }
}
```

Metod `compareTo` je također automatski definisan u **data** klasi, a vraća pozitivnu vrijednost ukoliko vrijedi **a > b
**, a negativnu ukoliko vrijedi **a < b**. Ako su vrijednosti jednake, vraća **0**. U ovom slučaju, da bismo dobili
opadajući redoslijed sortiranja, treba porediti **b** sa **a**.

Ovakva vrsta funkcija bi bila korisna kod naprimjer filtera na Google Play Storeu.

## 6) Prosječna veličina po kategoriji

```kotlin
fun izracunajProsjecnuVelicinu(lista: List<Aplikacija>): Map<String, Double> {
    return lista.groupBy { it.kategorija }.mapValues { (_, app) ->
        val prosjek = app.map { it.velicina }.average()
        String.format(Locale.US, "%.2f", prosjek).toDouble()
    }
}
````

Data funkcija vraća mapu prosječnu veličinu svih aplikacija mapiranih po kategorijama.
Prvo se nad listom koristi metod `groupBy` koji vraća mapu **Kategorija -> List\<Aplikacija>**.
Zatim se iz te mape uzimaju samo liste aplikacija, odnosno vrijednosti (ključ ne koristimo, zato je u lambda izrazu na
mjesto ključa stavljen wildcard simbol).
Potom se za svaku listu aplikacija pomoću funkcije `map` izvuku njihove veličine te se dobija **List**. Onda se za to
listu sa `average()`računa prosjek.
Za ljepši format odnosno zaokruživanje na 2 decimale se koristi metod *format* iz objekta **String**.
Ovakva funkcija bi imala korist u nekim statističkim operacijama nad aplikacijama.

*(note: u funkciji String.format je kao prvi argument proslijeđen Locale.US, jer IntelliJ IDE u funkciji average() kao
pokretnu tačku vidi zarez, a to bi za double trebala biti tačka, pa Locale.US to omogući. U Kotlin Playground prvi
argument nije potrebno pisati.)*

## 7) Pretraga po imenu

```kotlin
fun pretrazi(lista: List<Aplikacija>, ime: String): Unit {
    val rez = lista.find { i -> i.naziv.equals(ime) }
    if (rez != null)
        println("Aplikacija pronadjena\n" + rez)
    else
        println("Aplikacija s datim imenom nije pronadjena.")
}
```

Metod `find` uzima lambda izraz po kojem traži aplikaciju. U ovom slučaju, *i.naziv* vraća string koji ima definisan
metod **equals**. Taj metod poredi proslijeđeni string sa stringom nad kojim ne pozvan(potrebno uraditi ovako jer
objekti tipa String, Int, Double... u Javi ne podržavaju poređenje sa operatorom **==**)

Funkcija vraća *Unit* jer je to povratna vrijednost funkcije `println`, odnosno ona samo uzrokuje popratni efekat i ne
vraća ništa.

Ovakva funkcija je obavezna kod programa koji imaju bilo kakav način pretrage od strane korisnika.

## 8) Data klasa – “Developer”

```kotlin
data class Developer(val ime: String, val prezime: String, var listaAplikacija: List<Aplikacija>) {
    fun izracunajProsjecnuOcjenu(): Double {
        var rez = 0.0
        for (a in listaAplikacija) {
            rez += a.prosjecnaOcjena
        }
        return rez / listaAplikacija.size
    }

    fun izracunajBrojPreuzimanja(): Long {
        var rez: Long = 0
        for (a in listaAplikacija)
            rez += a.brojPreuzimanja
        return rez
    }

    override fun toString(): String {
        val lista = listaAplikacija.joinToString("\n") { it.toString() }
        return "Developer : $ime $prezime \nAplikacije koje je razvio : [\n$lista\n]"
    }
}
```

Developer ima ime, prezime i listu aplikacija koje je razvio. Još ima i 2 funkcije za računanje ocjene i broja
preuzimanja. Pošto su obje funkcije vezane samo za jednog konkretnog developera, definisane su u samom tijelu klase.

Ponovo se overridea metod `toString()` za ljepši ispis. Pošto metod mora vraćati string, a moraju se ispisati sve
aplikacije, nekako se moraju sve nadovezati u jedan string. To se može postići list funkcijom `joinToString` koja uzima
separator(koji je u ovom slučaju novi red). Kako već imamo definisano ispisivanje aplikacije, to ćemo i iskoristiti u
lambda izrazu.

Funkcija za pronalazak developera sa najvećim brojem preuzimanja:

```kotlin
fun pronadjiDeveloperaSaNajvisePreuzimanja(lista: List<Developer>): Developer {
    var max: Long = 0
    var d: Developer = Developer("", "", mutableListOf())
    for (a in lista) {
        if (a.izracunajBrojPreuzimanja() > max) {
            max = a.izracunajBrojPreuzimanja()
            d = a
        }
    }
    return d
}
```

Varijabla **d** uvijek pokazuje na developera koji ima najviše preuzimanja, a varijabla **max** pokazuje koji je tačno
broj u pitanju.

U **[Main](./src/Main.kt)** dijelu su prikazane sve funkcionalnosti i napravljeni testovi. Po uzoru na unit testove iz
Jave, napisana je funkcija:

```kotlin
fun assertEquals(expected: Any?, actual: Any?, testName: String) {
    if (expected == actual) println("PASS: $testName")
    else println("FAIL: $testName | Expected: $expected, Actual: $actual")
}
```

Ona se koristi za logičku provjeru funkcija za grupisanje, pretragu i ispis aplikacija sa ocjenom višom od zadane. Main
je formatiran i organizovan uz pomoć AI-a.

Cijeli ispis programa pokretanjem Maina izgleda ovako:

```
=== Test 1: filtrirajPoOcjeni > 4.9 ===
App: TikTok | Category: Zabava | Rating: 4.9 | Downloads: 1B+ | Size: 800.0 MB
App: Subway Surfers | Category: Igre | Rating: 4.9 | Downloads: 800M+ | Size: 600.0 MB
PASS: Filtriraj po ocjeni > 4.9

=== Test 2: filtrirajLambda > 4.5 ===
App: TikTok | Category: Zabava | Rating: 4.9 | Downloads: 1B+ | Size: 800.0 MB
App: Instagram | Category: Zabava | Rating: 4.6 | Downloads: 20B+ | Size: 712.0 MB
App: Fantasy Premier League | Category: Igre | Rating: 4.8 | Downloads: 200M+ | Size: 500.0 MB
App: PUBG | Category: Igre | Rating: 4.7 | Downloads: 1B+ | Size: 2000.0 MB
App: Spotify | Category: Zabava | Rating: 4.8 | Downloads: 600M+ | Size: 200.0 MB
App: Subway Surfers | Category: Igre | Rating: 4.9 | Downloads: 800M+ | Size: 600.0 MB

=== Test 3: grupisi ===
{Zabava=4, Edukacija=2, Igre=3, Drzava=1}
PASS: Grupisanje po kategoriji

=== Test 4: grupisiPoKategoriji ===
{Zabava=4, Edukacija=2, Igre=3, Drzava=1}

=== Test 5: sortirajPoPreuzimanjima ===
App: Instagram | Category: Zabava | Rating: 4.6 | Downloads: 20B+ | Size: 712.0 MB
App: TikTok | Category: Zabava | Rating: 4.9 | Downloads: 1B+ | Size: 800.0 MB
App: PUBG | Category: Igre | Rating: 4.7 | Downloads: 1B+ | Size: 2000.0 MB
App: Subway Surfers | Category: Igre | Rating: 4.9 | Downloads: 800M+ | Size: 600.0 MB
App: Spotify | Category: Zabava | Rating: 4.8 | Downloads: 600M+ | Size: 200.0 MB
App: Duolingo | Category: Edukacija | Rating: 4.3 | Downloads: 400M+ | Size: 300.0 MB
App: Fantasy Premier League | Category: Igre | Rating: 4.8 | Downloads: 200M+ | Size: 500.0 MB
App: Viber | Category: Zabava | Rating: 3.3 | Downloads: 1M+ | Size: 500.0 MB
App: Piazza | Category: Edukacija | Rating: 3.8 | Downloads: 500K+ | Size: 100.0 MB
App: e-IDDEEA | Category: Drzava | Rating: 4.0 | Downloads: 50K+ | Size: 35.0 MB

=== Test 6: sortirajPoPreuzimanjimaNapredno ===
App: Instagram | Category: Zabava | Rating: 4.6 | Downloads: 20B+ | Size: 712.0 MB
App: TikTok | Category: Zabava | Rating: 4.9 | Downloads: 1B+ | Size: 800.0 MB
App: PUBG | Category: Igre | Rating: 4.7 | Downloads: 1B+ | Size: 2000.0 MB
App: Subway Surfers | Category: Igre | Rating: 4.9 | Downloads: 800M+ | Size: 600.0 MB
App: Spotify | Category: Zabava | Rating: 4.8 | Downloads: 600M+ | Size: 200.0 MB
App: Duolingo | Category: Edukacija | Rating: 4.3 | Downloads: 400M+ | Size: 300.0 MB
App: Fantasy Premier League | Category: Igre | Rating: 4.8 | Downloads: 200M+ | Size: 500.0 MB
App: Viber | Category: Zabava | Rating: 3.3 | Downloads: 1M+ | Size: 500.0 MB
App: Piazza | Category: Edukacija | Rating: 3.8 | Downloads: 500K+ | Size: 100.0 MB
App: e-IDDEEA | Category: Drzava | Rating: 4.0 | Downloads: 50K+ | Size: 35.0 MB

=== Test 7: izracunajProsjecnuVelicinu ===
{Zabava=553.0, Edukacija=200.0, Igre=1033.33, Drzava=35.0}

=== Test 8: pretrazi ===
Aplikacija pronadjena:
App: PUBG | Category: Igre | Rating: 4.7 | Downloads: 1B+ | Size: 2000.0 MB
Aplikacija s imenom 'abcdef' nije pronadjena.

=== Test 9: Developer ===
Prosjek ocjena developera Irmel je 4.9
Prosjek ocjena developera Edin je 4.41

Developer sa najvise preuzimanja:
Developer : Edin Hodzic 
Aplikacije koje je razvio : [
App: TikTok | Category: Zabava | Rating: 4.9 | Downloads: 1B+ | Size: 800.0 MB
App: Instagram | Category: Zabava | Rating: 4.6 | Downloads: 20B+ | Size: 712.0 MB
App: Piazza | Category: Edukacija | Rating: 3.8 | Downloads: 500K+ | Size: 100.0 MB
App: Fantasy Premier League | Category: Igre | Rating: 4.8 | Downloads: 200M+ | Size: 500.0 MB
App: PUBG | Category: Igre | Rating: 4.7 | Downloads: 1B+ | Size: 2000.0 MB
App: Duolingo | Category: Edukacija | Rating: 4.3 | Downloads: 400M+ | Size: 300.0 MB
App: Spotify | Category: Zabava | Rating: 4.8 | Downloads: 600M+ | Size: 200.0 MB
App: Viber | Category: Zabava | Rating: 3.3 | Downloads: 1M+ | Size: 500.0 MB
App: e-IDDEEA | Category: Drzava | Rating: 4.0 | Downloads: 50K+ | Size: 35.0 MB
App: Subway Surfers | Category: Igre | Rating: 4.9 | Downloads: 800M+ | Size: 600.0 MB
]

=== Test 10: ispis developera ===
Developer : Irmel Haskic 
Aplikacije koje je razvio : [
App: TikTok | Category: Zabava | Rating: 4.9 | Downloads: 1B+ | Size: 800.0 MB
App: Subway Surfers | Category: Igre | Rating: 4.9 | Downloads: 800M+ | Size: 600.0 MB
]

Process finished with exit code 0

```




