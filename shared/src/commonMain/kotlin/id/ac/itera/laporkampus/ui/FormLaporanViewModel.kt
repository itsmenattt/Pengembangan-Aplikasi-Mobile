package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** ViewModel penampung state FormLaporan agar tetap bertahan saat rotasi dan mengatur aksi kirim. */
class FormLaporanViewModel(
    private val delayKirimMs: Long = 800L,
    private val scopeOverride: CoroutineScope? = null,
) : ViewModel() {
    private val _uiState = MutableStateFlow(FormLaporanUiState())
    val uiState: StateFlow<FormLaporanUiState> = _uiState.asStateFlow()

    fun ubahJudul(teks: String) {
        _uiState.update { it.copy(judul = teks.take(40), pesan = null) }
    }

    fun ubahLokasi(teks: String) {
        _uiState.update { it.copy(lokasi = teks, pesan = null) }
    }

    fun ubahDeskripsi(teks: String) {
        _uiState.update { it.copy(deskripsi = teks, pesan = null) }
    }

    fun kosongkan() {
        _uiState.value = FormLaporanUiState()
    }

    fun kirim() {
        if (!_uiState.value.bisaKirim) return
        val judulBersih = _uiState.value.judul.trim()
        val lokasiBersih = _uiState.value.lokasi.trim()
        (scopeOverride ?: viewModelScope).launch {
            _uiState.update { it.copy(sedangMengirim = true) }
            if (delayKirimMs > 0) delay(delayKirimMs)
            val baru = PenyimpananLaporan.tambah(judulBersih, lokasiBersih)
            _uiState.value = FormLaporanUiState(
                pesan = "Laporan terkirim (#${baru.id}: ${baru.judul})",
            )
        }
    }
}
