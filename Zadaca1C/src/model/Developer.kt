package model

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