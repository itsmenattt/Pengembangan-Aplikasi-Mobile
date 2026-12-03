package id.ac.itera.laporkampus.ui

import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class Bagian3DaftarViewModelTest {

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
