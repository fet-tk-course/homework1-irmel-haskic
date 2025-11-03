package model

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

    private fun formatirajBroj(broj: Long): String {
        return when {
            broj >= 1_000_000_000 -> "${broj / 1_000_000_000}B+"
            broj >= 1_000_000 -> "${broj / 1_000_000}M+"
            broj >= 1_000 -> "${broj / 1_000}K+"
            else -> broj.toString()
        }
    }

}