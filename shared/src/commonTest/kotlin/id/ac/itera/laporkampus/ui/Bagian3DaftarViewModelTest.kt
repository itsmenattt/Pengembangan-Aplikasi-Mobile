package id.ac.itera.laporkampus.ui

import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs

class Bagian3DaftarViewModelTest {

    @Test
    fun daftarViewModelTransisiMemuatGagalLaluBerhasilSaatCobaLagi(): Unit = runBlocking {
        var percobaan = 0
        val sumberPalsuGagalSekali = object : Sumber<Laporan> {
            override suspend fun semua(): List<Laporan> {
                percobaan++
                delay(20)
                if (percobaan == 1) throw RuntimeException("Jaringan terputus")
                return listOf(Laporan(1, "AC mati", "GKU 1 R201", null))
            }

            override suspend fun ambil(id: Int) = error("Tidak dipakai")
            override fun pantau(id: Int): Flow<Laporan> = flow {}
            override suspend fun kirim(baru: Laporan) = error("Tidak dipakai")
        }

        val vm = DaftarViewModel(sumberPalsuGagalSekali, scopeOverride = this)
        val riwayat = mutableListOf<DaftarUiState>()
        val recorder = launch(Dispatchers.Unconfined) {
            vm.uiState.collect { riwayat += it }
        }
        assertIs<DaftarUiState.Memuat>(vm.uiState.value)
        delay(60)
        val gagal = assertIs<DaftarUiState.Gagal>(vm.uiState.value)
        assertEquals("Tidak bisa terhubung. Periksa internet.", gagal.pesan)

        vm.muat()
        yield()
        assertIs<DaftarUiState.Memuat>(vm.uiState.value)
        delay(60)
        val berhasil = assertIs<DaftarUiState.Berhasil>(vm.uiState.value)
        assertEquals(1, berhasil.laporan.size)
        assertEquals("AC mati", berhasil.laporan.first().judul)
        recorder.cancel()

        assertEquals(4, riwayat.size)
        assertIs<DaftarUiState.Memuat>(riwayat[0])
        assertIs<DaftarUiState.Gagal>(riwayat[1])
        assertIs<DaftarUiState.Memuat>(riwayat[2])
        assertIs<DaftarUiState.Berhasil>(riwayat[3])
    }

    @Test
    fun daftarViewModelMelemparUlangCancellationException(): Unit = runBlocking {
        val sumberDibatalkan = object : Sumber<Laporan> {
            override suspend fun semua(): List<Laporan> {
                throw CancellationException("Dibatalkan")
            }

            override suspend fun ambil(id: Int) = error("Tidak dipakai")
            override fun pantau(id: Int): Flow<Laporan> = flow {}
            override suspend fun kirim(baru: Laporan) = error("Tidak dipakai")
        }

        val vm = DaftarViewModel(sumberDibatalkan, scopeOverride = this)
        delay(20)
        // Pembatalan tidak berubah menjadi Gagal
        assertIs<DaftarUiState.Memuat>(vm.uiState.value)
    }

    @Test
    fun formKirimGagalMempertahankanIsianDanTidakMemicuLaporanTerkirim(): Unit = runBlocking {
        val sumberGagalKirim = object : Sumber<Laporan> {
            override suspend fun semua(): List<Laporan> = emptyList()
            override suspend fun ambil(id: Int) = error("Tidak dipakai")
            override fun pantau(id: Int): Flow<Laporan> = flow {}
            override suspend fun kirim(baru: Laporan): Laporan {
                throw RuntimeException("Offline")
            }
        }

        val vm = FormLaporanViewModel(sumber = sumberGagalKirim, delayKirimMs = 0L, scopeOverride = this)
        vm.ubahJudul("Proyektor redup")
        vm.ubahLokasi("Labtek 1")
        vm.ubahDeskripsi("Lampu kurang terang")
        vm.kirim()
        delay(30)

        val s = vm.uiState.value
        assertEquals("Proyektor redup", s.judul)
        assertEquals("Labtek 1", s.lokasi)
        assertEquals("Lampu kurang terang", s.deskripsi)
        assertFalse(s.sedangMengirim)
        assertEquals("Tidak bisa terhubung. Periksa internet.", s.pesan)
    }
}
