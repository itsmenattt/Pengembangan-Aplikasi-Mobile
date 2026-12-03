package id.ac.itera.laporkampus.platform

/** Representasi koordinat lintang dan bujur perangkat atau gedung kampus. */
data class Koordinat(val lat: Double, val lon: Double)

/** Abstraksi penyedia lokasi perangkat lintas platform. */
interface PenyediaLokasi {
    /** Mengembalikan koordinat saat ini, atau `null` bila izin ditolak atau lokasi belum tersedia. */
    suspend fun sekarang(): Koordinat?
}

/** Implementasi palsu [PenyediaLokasi] dengan koordinat tetap untuk pengujian tanpa GPS. */
class PenyediaLokasiPalsu(private val koordinatTetap: Koordinat? = null) : PenyediaLokasi {
    override suspend fun sekarang(): Koordinat? = koordinatTetap
}
