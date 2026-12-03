package id.ac.itera.laporkampus.platform

/** Abstraksi penampil notifikasi lokal agar kode bersama tidak bergantung ke SDK platform. */
interface Pemberitahu {
    /** Menampilkan notifikasi dengan [judul] dan [isi]. */
    fun tampilkan(judul: String, isi: String)
}

/** Implementasi palsu untuk pengujian unit yang mencatat semua notifikasi ke [pesanTercatat]. */
class PemberitahuPalsu : Pemberitahu {
    val pesanTercatat = mutableListOf<String>()

    override fun tampilkan(judul: String, isi: String) {
        pesanTercatat.add("$judul: $isi")
    }
}
