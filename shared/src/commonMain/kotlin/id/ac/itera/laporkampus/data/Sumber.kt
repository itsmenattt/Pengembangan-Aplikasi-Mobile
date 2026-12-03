package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

interface Sumber<T> {
    suspend fun semua(): List<T>
    suspend fun ambil(id: Int): T
    fun pantau(id: Int): Flow<T>
    suspend fun kirim(baru: T): T
}

fun contohLaporan(id: Int): Laporan = Laporan(id, "Proyektor mati", "GKU 1 R201", null)

class SumberLaporanPalsu : Sumber<Laporan> {
    private val daftar = MutableStateFlow(daftarContoh())

    /** Mengembalikan 10 data contoh laporan untuk Checkpoint Minggu 3 dengan beragam status. */
    fun daftarContoh(): List<Laporan> = listOf(
        Laporan(1, "Proyektor mati", "GKU 1 R201", null, StatusLaporan.Baru),
        Laporan(2, "AC tidak dingin", "GKU 2 R305", null, StatusLaporan.Diproses("Pak Joko")),
        Laporan(3, "Keran wastafel bocor", "Perpustakaan Lt. 1", null, StatusLaporan.Selesai("Keran diganti")),
        Laporan(4, "Stopkontak longgar", "Lab Multimedia R102", null, StatusLaporan.Baru),
        Laporan(5, "Pintu kelas sulit dikunci", "Gedung C R104", null, StatusLaporan.Ditolak("Sudah masuk jadwal renovasi")),
        Laporan(6, "Lampu koridor berkedip", "Gedung E Lt. 2", null, StatusLaporan.Diproses("Bu Sari")),
        Laporan(7, "Kipas angin berisik", "GKU 1 R108", null, StatusLaporan.Selesai("Baling-baling dibersihkan")),
        Laporan(8, "Wi-Fi kampus sering putus", "Area Kantin", null, StatusLaporan.Baru),
        Laporan(9, "Kursi kuliah patah", "Gedung F R203", null, StatusLaporan.Diproses("Pak Budi")),
        Laporan(10, "Papan tulis bernoda permanen", "GKU 2 R110", null, StatusLaporan.Baru),
    )

    override suspend fun semua(): List<Laporan> {
        delay(500)
        return daftar.value
    }

    override suspend fun ambil(id: Int): Laporan {
        delay(1000)
        return contohLaporan(id)
    }

    override fun pantau(id: Int): Flow<Laporan> = flow {
        val dasar = contohLaporan(id)
        emit(dasar.copy(status = StatusLaporan.Baru))
        delay(1500)
        emit(dasar.copy(status = StatusLaporan.Diproses("Pak Joko")))
        delay(2000)
        emit(dasar.copy(status = StatusLaporan.Selesai("Lampu proyektor diganti")))
    }

    override suspend fun kirim(baru: Laporan): Laporan {
        val tersimpan = baru.copy(id = daftar.value.size + 1)
        daftar.update { it + tersimpan }
        return tersimpan
    }
}

/** Adapter Sumber<Laporan> berbasis [PenyimpananLaporan] di memori untuk kompatibilitas modul P4/P5. */
object SumberPenyimpananLokal : Sumber<Laporan> {
    override suspend fun semua(): List<Laporan> = PenyimpananLaporan.daftar.value

    override suspend fun ambil(id: Int): Laporan =
        PenyimpananLaporan.daftar.value.first { it.id == id }

    override fun pantau(id: Int): Flow<Laporan> =
        PenyimpananLaporan.daftar.map { daftar -> daftar.first { it.id == id } }

    override suspend fun kirim(baru: Laporan): Laporan =
        PenyimpananLaporan.tambah(baru.judul, baru.lokasi)
}
