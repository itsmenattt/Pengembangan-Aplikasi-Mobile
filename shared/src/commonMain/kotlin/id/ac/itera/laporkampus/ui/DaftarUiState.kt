package id.ac.itera.laporkampus.ui

import id.ac.itera.laporkampus.model.Laporan

/** Tiga keadaan layar daftar laporan: memuat, berhasil dengan daftar, atau gagal dengan pesan jelas. */
sealed interface DaftarUiState {
    data object Memuat : DaftarUiState
    data class Berhasil(val laporan: List<Laporan>) : DaftarUiState
    data class Gagal(val pesan: String) : DaftarUiState
}
