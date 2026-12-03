package id.ac.itera.laporkampus.ui

import id.ac.itera.laporkampus.ai.SaranLaporan

/** Empat keadaan layar Asisten: kosong, memuat saran AI, saran siap dikoreksi, atau gagal aman. */
sealed interface AsistenUiState {
    data object Kosong : AsistenUiState
    data object Memuat : AsistenUiState
    data class Saran(val isi: SaranLaporan) : AsistenUiState
    data class Gagal(val pesan: String) : AsistenUiState
}
