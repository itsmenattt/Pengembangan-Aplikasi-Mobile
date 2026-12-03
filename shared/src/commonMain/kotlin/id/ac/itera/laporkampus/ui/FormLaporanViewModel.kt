package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.data.SumberPenyimpananLokal
import id.ac.itera.laporkampus.data.pesanUntuk
import id.ac.itera.laporkampus.db.DrafQueries
import id.ac.itera.laporkampus.domain.daftarGedungContoh
import id.ac.itera.laporkampus.domain.gedungTerdekat
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.platform.PenyediaLokasi
import id.ac.itera.laporkampus.platform.PenyediaLokasiPalsu
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Mengonversi state form saat ini menjadi model [Laporan] baru dengan id awal 0. */
fun FormLaporanUiState.keLaporan() = Laporan(
    id = 0,
    judul = judul.trim(),
    lokasi = lokasi.trim(),
    fotoUrl = null,
)

/** ViewModel FormLaporan dengan pemulihan/penyimpanan draf otomatis ke SQLDelight, lampiran foto, dan lokasi. */
@OptIn(FlowPreview::class)
class FormLaporanViewModel(
    private val sumber: Sumber<Laporan> = SumberPenyimpananLokal,
    private val q: DrafQueries? = null,
    private val delayKirimMs: Long = 0L,
    private val penyediaLokasi: PenyediaLokasi = PenyediaLokasiPalsu(),
    scopeOverride: CoroutineScope? = null,
) : ViewModel() {
    private val scope = scopeOverride ?: viewModelScope
    private val _uiState = MutableStateFlow(FormLaporanUiState())
    val uiState: StateFlow<FormLaporanUiState> = _uiState.asStateFlow()
    private var drafJob: Job? = null

    init {
        q?.ambilDraf()?.executeAsOneOrNull()?.let { d ->
            _uiState.update { it.copy(judul = d.judul, lokasi = d.lokasi) }
        }
        if (q != null) {
            drafJob = scope.launch {
                _uiState.debounce(500).collect { s ->
                    if (s.judul.isNotEmpty() || s.lokasi.isNotEmpty()) {
                        q.simpanDraf(s.judul, s.lokasi)
                    } else if (s.pesan != "Laporan terkirim") {
                        q.hapusDraf()
                    }
                }
            }
        }
    }

    internal fun hentikanPantauDraf() {
        drafJob?.cancel()
    }

    fun ubahJudul(teks: String) {
        _uiState.update { it.copy(judul = teks.take(40), pesan = null) }
    }

    fun ubahKategori(teks: String) {
        _uiState.update { it.copy(kategori = teks, pesan = null) }
    }

    fun ubahLokasi(teks: String) {
        _uiState.update { it.copy(lokasi = teks, pesan = null) }
    }

    fun ubahUrgensi(teks: String) {
        _uiState.update { it.copy(urgensi = teks, pesan = null) }
    }

    fun ubahDeskripsi(teks: String) {
        _uiState.update { it.copy(deskripsi = teks, pesan = null) }
    }

    /** Mengisi bidang form dari saran Asisten AI tanpa langsung mengirim laporan. */
    fun terapkanSaran(
        kategori: String = "",
        lokasi: String = "",
        urgensi: String = "",
        deskripsi: String = "",
    ) {
        _uiState.update { s ->
            s.copy(
                kategori = kategori.ifBlank { s.kategori },
                lokasi = lokasi.ifBlank { s.lokasi },
                urgensi = urgensi.ifBlank { s.urgensi },
                deskripsi = if (s.deskripsi.isBlank() && deskripsi.isNotBlank()) deskripsi else s.deskripsi,
                pesan = null,
            )
        }
    }

    /** Menyimpan foto bukti JPEG dari kamera/berkas platform ke state form. */
    fun lampirkanFoto(data: ByteArray?) {
        if (data != null) _uiState.update { it.copy(foto = data) }
    }

    /** Mengisi kolom lokasi otomatis dari gedung terdekat bila koordinat platform tersedia. */
    fun isiGedungTerdekat() {
        scope.launch {
            val posisi = penyediaLokasi.sekarang() ?: return@launch
            val terdekat = gedungTerdekat(posisi, daftarGedungContoh) ?: return@launch
            _uiState.update { it.copy(lokasi = terdekat, pesan = null) }
        }
    }

    fun kosongkan() {
        q?.hapusDraf()
        _uiState.value = FormLaporanUiState()
    }

    fun kirim() {
        val s = _uiState.value
        if (!s.bisaKirim) return
        scope.launch {
            _uiState.value = s.copy(sedangMengirim = true, pesan = null)
            if (delayKirimMs > 0) delay(delayKirimMs)
            _uiState.value = try {
                sumber.kirim(s.keLaporan())
                q?.hapusDraf()
                FormLaporanUiState(pesan = "Laporan terkirim")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                q?.simpanDraf(s.judul, s.lokasi)
                s.copy(pesan = pesanUntuk(e))
            }
        }
    }
}
