package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.SumberLaporanOffline
import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** ViewModel daftar laporan offline-first: membaca daftar dari database dan menyegarkan lewat jaringan. */
class DaftarViewModel(
    private val sumber: SumberLaporanOffline,
    scopeOverride: CoroutineScope? = null,
) : ViewModel() {
    private val scope = scopeOverride ?: viewModelScope

    val laporan: StateFlow<List<Laporan>> = sumber.pantauSemua()
        .stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    init {
        segarkan()
    }

    /** Meminta data terbaru ke server; bila gagal, daftar lokal terakhir tetap dipertahankan. */
    fun segarkan() {
        scope.launch {
            _pesan.value = try {
                sumber.segarkan()
                null
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                "Offline. Menampilkan data terakhir."
            }
        }
    }
}
