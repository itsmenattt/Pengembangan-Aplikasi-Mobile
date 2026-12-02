package id.ac.itera.laporkampus.ui

import id.ac.itera.laporkampus.data.SumberLaporanPalsu
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Bagian3KoleksiTest {

    @Test
    fun saringBelumSelesaiTerbaruMembuangSelesaiDanUrutTerbaru() {
        val dataAsli = listOf(
            Laporan(1, "Proyektor mati", "GKU 1", null, StatusLaporan.Baru),
            Laporan(2, "Keran bocor", "Perpustakaan", null, StatusLaporan.Selesai("Diganti")),
            Laporan(3, "AC mati", "GKU 2", null, StatusLaporan.Diproses("Pak Joko")),
            Laporan(4, "Lampu redup", "GKU 3", null, StatusLaporan.Ditolak("Duplikat")),
        )

        val hasil = saringBelumSelesaiTerbaru(dataAsli)

        assertEquals(listOf(4, 3, 1), hasil.map { it.id })
        assertTrue(hasil.none { it.status is StatusLaporan.Selesai })
        assertEquals(4, dataAsli.size)
    }

    @Test
    fun buatLaporanBanyakMenghasilkan200ItemUnik() {
        val banyak = buatLaporanBanyak(200)

        assertEquals(200, banyak.size)
        assertEquals((1..200).toList(), banyak.map { it.id })
    }

    @Test
    fun ulangiMemanggilLambdaSesuaiJumlah() {
        val catatan = mutableListOf<String>()
        ulangi(3) { catatan.add("Laporan ke-$it") }

        assertEquals(listOf("Laporan ke-1", "Laporan ke-2", "Laporan ke-3"), catatan)

        val kosong = mutableListOf<Int>()
        ulangi(0) { kosong.add(it) }
        assertTrue(kosong.isEmpty())
    }

    @Test
    fun sumberLaporanPalsuMenyediakanMinimalSepuluhContohDenganSemuaStatus() {
        val contoh = SumberLaporanPalsu().daftarContoh()

        assertTrue(contoh.size >= 10)
        assertEquals(contoh.size, contoh.map { it.id }.distinct().size)
        assertTrue(contoh.any { it.status is StatusLaporan.Baru })
        assertTrue(contoh.any { it.status is StatusLaporan.Diproses })
        assertTrue(contoh.any { it.status is StatusLaporan.Selesai })
        assertTrue(contoh.any { it.status is StatusLaporan.Ditolak })
    }
}
