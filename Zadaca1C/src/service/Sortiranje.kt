package service
import model.Aplikacija

fun sortirajPoPreuzimanjima(lista: List<Aplikacija>): List<Aplikacija> {
    return lista.sortedByDescending { it.brojPreuzimanja }
}

fun sortirajPoPreuzimanjimaNapredno(lista: List<Aplikacija>): List<Aplikacija> {
    return lista.sortedWith { a, b ->
        b.brojPreuzimanja.compareTo(a.brojPreuzimanja)
    }
}