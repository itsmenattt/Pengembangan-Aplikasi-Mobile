package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.model.StatusLaporan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** ViewModel yang mengamati daftar laporan dan menyaring detail untuk [id] secara reaktif. */
class DetailViewModel(
    val id: Int,
    scopeOverride: CoroutineScope? = null,
) : ViewModel() {
    val uiState: StateFlow<DetailUiState> = PenyimpananLaporan.daftar
        .map { semua ->
            val ketemu = semua.find { it.id == id }
            if (ketemu == null) {
                DetailUiState.TidakDitemukan
            } else {
                DetailUiState.Ada(ketemu)
            }
        }
        .stateIn(
            scope = scopeOverride ?: viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DetailUiState.Memuat,
        )

    /** Mengubah status laporan yang sedang ditampilkan pada [PenyimpananLaporan]. */
    fun ubahStatus(statusBaru: StatusLaporan) {
        PenyimpananLaporan.ubahStatus(id, statusBaru)
    }
}
