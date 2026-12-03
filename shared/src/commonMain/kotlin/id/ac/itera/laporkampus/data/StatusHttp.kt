package id.ac.itera.laporkampus.data

/** Menerjemahkan kode status HTTP ke penjelasan kelompok 2xx, 3xx, 4xx, atau 5xx. */
fun artiStatus(kode: Int): String = when (kode / 100) {
    2 -> "berhasil"
    3 -> "dialihkan"
    4 -> "permintaan kita keliru"
    5 -> "server bermasalah"
    else -> "lainnya"
}
