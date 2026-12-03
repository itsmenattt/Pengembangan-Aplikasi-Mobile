package id.ac.itera.laporkampus.platform

import id.ac.itera.laporkampus.data.SumberLaporanPalsu
import id.ac.itera.laporkampus.domain.daftarGedungContoh
import id.ac.itera.laporkampus.domain.gedungTerdekat
import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.ui.DetailViewModel
import id.ac.itera.laporkampus.ui.FormLaporanViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PlatformP8Test {
    @Test
    fun gedungTerdekatDenganTigaDanEmpatGedung() {
        val pelapor = Koordinat(1.2, 2.4)
        val hasilTiga = gedungTerdekat(pelapor, daftarGedungContoh)
        println("GEDUNG_3=$hasilTiga")
        assertEquals("GKU 2", hasilTiga)

        val empatGedung = daftarGedungContoh + ("Labtek OZT" to Koordinat(1.3, 2.3))
        val hasilEmpat = gedungTerdekat(pelapor, empatGedung)
        println("GEDUNG_4=$hasilEmpat")
        assertEquals("Labtek OZT", hasilEmpat)
    }

    @Test
    fun pemberitahuPalsuMenyimpanSemuaPesanKeList() {
        val palsu = PemberitahuPalsu()
        val vm = DetailViewModel(id = 12, pemberitahu = palsu)

        vm.kabari("Diproses")
        vm.ubahStatus(StatusLaporan.Selesai("Kran diganti"))

        assertEquals(2, palsu.pesanTercatat.size)
        assertEquals("Laporan #12: Diproses", palsu.pesanTercatat[0])
        assertEquals("Laporan #12: Selesai: Kran diganti", palsu.pesanTercatat[1])
    }

    @Test
    fun penyediaLokasiPalsuMengembalikanKoordinatAtauNull() = runBlocking {
        val palsu = PenyediaLokasiPalsu(Koordinat(1.2, 2.4))
        assertEquals("GKU 2", gedungTerdekat(palsu.sekarang()!!, daftarGedungContoh))
        assertNull(PenyediaLokasiPalsu(null).sekarang())
    }

    @Test
    fun formLampirkanFotoDanIsiGedungTerdekat() = runBlocking {
        val vm = FormLaporanViewModel(
            sumber = SumberLaporanPalsu(),
            penyediaLokasi = PenyediaLokasiPalsu(Koordinat(1.2, 2.4)),
            scopeOverride = this,
        )
        val contohFoto = byteArrayOf(1, 2, 3, 4)
        vm.lampirkanFoto(contohFoto)
        assertContentEquals(contohFoto, vm.uiState.value.foto)

        vm.isiGedungTerdekat()
        val stateLokasi = withTimeout(5_000) { vm.uiState.first { it.lokasi == "GKU 2" } }
        assertEquals("GKU 2", stateLokasi.lokasi)

        vm.ubahJudul("Proyektor Mati")
        vm.kirim()
        val stateTerkirim = withTimeout(5_000) { vm.uiState.first { it.pesan != null } }
        assertEquals("Laporan terkirim", stateTerkirim.pesan)
        assertNull(stateTerkirim.foto)

        val vmNullLokasi = FormLaporanViewModel(
            sumber = SumberLaporanPalsu(),
            penyediaLokasi = PenyediaLokasiPalsu(null),
            scopeOverride = this,
        )
        vmNullLokasi.ubahLokasi("Labtek 3")
        vmNullLokasi.isiGedungTerdekat()
        kotlinx.coroutines.yield()
        assertEquals("Labtek 3", vmNullLokasi.uiState.value.lokasi)
    }
}
