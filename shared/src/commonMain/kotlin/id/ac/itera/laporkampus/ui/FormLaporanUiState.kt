package id.ac.itera.laporkampus.ui

/** Representasi tunggal keadaan layar FormLaporan dengan validasi turunan pada [bisaKirim] dan [galatJudul]. */
data class FormLaporanUiState(
    val judul: String = "",
    val lokasi: String = "",
    val deskripsi: String = "",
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
}
