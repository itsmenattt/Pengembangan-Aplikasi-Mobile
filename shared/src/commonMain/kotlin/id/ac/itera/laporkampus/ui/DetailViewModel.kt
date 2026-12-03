package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.model.label
import id.ac.itera.laporkampus.platform.Pemberitahu
import id.ac.itera.laporkampus.platform.PemberitahuPalsu
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** ViewModel yang mengamati detail laporan untuk [id] baik dari [sumber] jaringan maupun [PenyimpananLaporan]. */
class DetailViewModel(
    val id: Int,
    private val sumber: Sumber<Laporan>? = null,
    private val pemberitahu: Pemberitahu = PemberitahuPalsu(),
    scopeOverride: CoroutineScope? = null,
) : ViewModel() {
    private val overrideStatus = MutableStateFlow<StatusLaporan?>(null)

    val uiState: StateFlow<DetailUiState> = if (sumber == null) {
        PenyimpananLaporan.daftar
            .map { semua ->
                val ketemu = semua.find { it.id == id }
                if (ketemu == null) {
                    DetailUiState.TidakDitemukan
                } else {
                    DetailUiState.Ada(ketemu)
                }
            }
    } else {
        flow {
            emit(DetailUiState.Memuat)
            try {
                sumber.pantau(id).collect { dasar ->
                    emitAll(
                        overrideStatus.map { statusBaru ->
                            DetailUiState.Ada(
                                if (statusBaru != null) dasar.copy(status = statusBaru) else dasar
                            )
                        }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                emit(DetailUiState.TidakDitemukan)
            }
        }
    }.stateIn(
        scope = scopeOverride ?: viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DetailUiState.Memuat,
    )

    /** Mengirim notifikasi pembaruan status ke implementasi [Pemberitahu] platform aktif. */
    fun kabari(status: String) = pemberitahu.tampilkan("Laporan #$id", status)

    /** Mengubah status laporan yang sedang ditampilkan lalu memberi kabar lewat [pemberitahu]. */
    fun ubahStatus(statusBaru: StatusLaporan) {
        if (sumber == null) {
            PenyimpananLaporan.ubahStatus(id, statusBaru)
        } else {
            overrideStatus.value = statusBaru
        }
        kabari(statusBaru.label())
    }
}
