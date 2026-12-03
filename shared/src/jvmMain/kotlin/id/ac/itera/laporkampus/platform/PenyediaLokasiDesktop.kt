package id.ac.itera.laporkampus.platform

/** Implementasi desktop untuk [PenyediaLokasi]: mengembalikan `null` agar pengguna memilih gedung manual. */
class PenyediaLokasiDesktop : PenyediaLokasi {
    override suspend fun sekarang(): Koordinat? = null
}
