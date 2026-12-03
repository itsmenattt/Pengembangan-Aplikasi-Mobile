package id.ac.itera.laporkampus.ui

/** Representasi tunggal keadaan layar FormLaporan dengan validasi turunan pada [bisaKirim] dan [galatJudul]. */
data class FormLaporanUiState(
    val judul: String = "",
    val kategori: String = "",
    val lokasi: String = "",
    val urgensi: String = "",
    val deskripsi: String = "",
    val foto: ByteArray? = null,
    val sedangMengirim: Boolean = false,
    val pesan: String? = null,
) {
    /** Mengembalikan pesan galat jika pengguna sudah mengetik judul tetapi masih kurang dari 3 huruf. */
    val galatJudul: String?
        get() = if (judul.isNotEmpty() && judul.trim().length < 3) {
            "Judul minimal 3 huruf"
        } else {
            null
        }

    /** Tombol Kirim hanya aktif jika judul minimal 3 huruf, lokasi terisi, dan tidak sedang mengirim. */
    val bisaKirim: Boolean
        get() = judul.trim().length >= 3 && lokasi.isNotBlank() && !sedangMengirim

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is FormLaporanUiState) return false
        return judul == other.judul &&
            kategori == other.kategori &&
            lokasi == other.lokasi &&
            urgensi == other.urgensi &&
            deskripsi == other.deskripsi &&
            foto.contentEquals(other.foto) &&
            sedangMengirim == other.sedangMengirim &&
            pesan == other.pesan
    }

    override fun hashCode(): Int {
        var result = judul.hashCode()
        result = 31 * result + kategori.hashCode()
        result = 31 * result + lokasi.hashCode()
        result = 31 * result + urgensi.hashCode()
        result = 31 * result + deskripsi.hashCode()
        result = 31 * result + (foto?.contentHashCode() ?: 0)
        result = 31 * result + sedangMengirim.hashCode()
        result = 31 * result + (pesan?.hashCode() ?: 0)
        return result
    }
}
