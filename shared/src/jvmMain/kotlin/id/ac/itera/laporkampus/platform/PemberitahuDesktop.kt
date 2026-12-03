package id.ac.itera.laporkampus.platform

/** Implementasi desktop untuk [Pemberitahu] yang mencetak notifikasi ke konsol/log. */
class PemberitahuDesktop : Pemberitahu {
    override fun tampilkan(judul: String, isi: String) {
        println("[Notifikasi] $judul: $isi")
    }
}
