package service
import model.Aplikacija

fun filtrirajPoOcjeni(lista: List<Aplikacija>, ocjena: Double): List<Aplikacija> {
    val finalnaLista: MutableList<Aplikacija> = mutableListOf<Aplikacija>()
    for (i in lista) {
        if (i.prosjecnaOcjena >= ocjena)
            finalnaLista.add(i)
    }
    return finalnaLista
}

fun filtrirajLambda(lista: List<Aplikacija>, ocjena: Double): List<Aplikacija> =
    lista.filter { n: Aplikacija -> n.prosjecnaOcjena > ocjena }

