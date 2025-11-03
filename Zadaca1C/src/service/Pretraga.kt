package service
import model.Aplikacija
import model.Developer

fun pretrazi(lista: List<Aplikacija>, ime: String): Unit {
    val rez = lista.find { i -> i.naziv.equals(ime) }
    if (rez != null)
        println("Aplikacija pronadjena:\n" + rez)
    else
        println("Aplikacija s imenom \'$ime\' nije pronadjena.")
}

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