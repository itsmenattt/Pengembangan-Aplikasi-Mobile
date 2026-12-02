package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Penyimpanan bersama di memori untuk daftar laporan berbasis StateFlow. */
object PenyimpananLaporan {
    private val _daftar = MutableStateFlow(SumberLaporanPalsu().daftarContoh())
    val daftar: StateFlow<List<Laporan>> = _daftar.asStateFlow()

    /** Menambahkan laporan baru di bagian atas daftar dan mengembalikan objeknya. */
    fun tambah(judul: String, lokasi: String): Laporan {
        var tersimpan: Laporan? = null
        _daftar.update { lama ->
            val idBaru = (lama.maxOfOrNull { it.id } ?: 0) + 1
            val laporanBaru = Laporan(
                id = idBaru,
                judul = judul,
                lokasi = lokasi,
                fotoUrl = null,
                status = StatusLaporan.Baru,
            )
            tersimpan = laporanBaru
            listOf(laporanBaru) + lama
        }
        return tersimpan!!
    }

    /** Mengubah status laporan berdasarkan [id] dan langsung memicu pembaruan pengamat StateFlow. */
    fun ubahStatus(id: Int, statusBaru: StatusLaporan) {
        _daftar.update { lama ->
            lama.map { item -> if (item.id == id) item.copy(status = statusBaru) else item }
        }
    }

    /** Mengembalikan daftar ke data awal untuk kebutuhan pengujian terisolasi. */
    fun resetUntukUji() {
        _daftar.value = SumberLaporanPalsu().daftarContoh()
    }
}
