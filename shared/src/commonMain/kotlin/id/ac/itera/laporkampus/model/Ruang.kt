package id.ac.itera.laporkampus.model

data class Ruang(
    val kode: String,
    val gedung: String,
    val lantai: Int,
    val catatan: String? = null,
)
