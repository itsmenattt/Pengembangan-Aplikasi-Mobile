package id.ac.itera.laporkampus.ui

import id.ac.itera.laporkampus.model.Laporan

/** Keadaan layar detail laporan: sedang memuat, tersedia, atau tidak ditemukan. */
sealed interface DetailUiState {
    data object Memuat : DetailUiState
    data class Ada(val laporan: Laporan) : DetailUiState
    data object TidakDitemukan : DetailUiState
}
