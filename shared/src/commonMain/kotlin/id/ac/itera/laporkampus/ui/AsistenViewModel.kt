package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.ai.AsistenLaporan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** ViewModel layar Asisten yang menjaga ketergantungan hanya pada kontrak [AsistenLaporan]. */
class AsistenViewModel(
    private val asisten: AsistenLaporan,
    scopeOverride: CoroutineScope? = null,
) : ViewModel() {
    private val scope = scopeOverride ?: viewModelScope
    private val _ui = MutableStateFlow<AsistenUiState>(AsistenUiState.Kosong)
    val ui: StateFlow<AsistenUiState> = _ui.asStateFlow()

    /** Meminta saran dari AI; mengabaikan ketukan ulang selama permintaan masih memuat. */
    fun minta(deskripsi: String) {
        if (_ui.value == AsistenUiState.Memuat) return
        if (deskripsi.isBlank()) {
            _ui.value = AsistenUiState.Gagal("Tuliskan deskripsi kerusakan terlebih dahulu.")
            return
        }
        scope.launch {
            _ui.value = AsistenUiState.Memuat
            _ui.value = asisten.sarankan(deskripsi).fold(
                onSuccess = { AsistenUiState.Saran(it) },
                onFailure = { AsistenUiState.Gagal("Saran AI belum bisa dibuat. Isi form secara manual.") },
            )
        }
    }

    /** Menghapus kartu saran dan mengembalikan keadaan layar ke [AsistenUiState.Kosong]. */
    fun abaikan() {
        _ui.value = AsistenUiState.Kosong
    }
}
