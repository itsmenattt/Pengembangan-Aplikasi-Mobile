package id.ac.itera.laporkampus.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class LaporanModelTest {

    @Test
    fun copyTidakMengubahLaporanAsliDanEqualsMembandingkanIsi() {
        val a = Laporan(7, "Proyektor mati", "GKU 1 R201", null)
        val b = a.copy(status = StatusLaporan.Diproses("Pak Joko"))
        val c = Laporan(7, "Proyektor mati", "GKU 1 R201", null)

        assertEquals(a, c)
        assertNotEquals(a, b)
        assertEquals(StatusLaporan.Baru, a.status)
        assertEquals("Menunggu petugas", a.status.label())
        assertEquals("Ditangani Pak Joko", b.status.label())
        assertTrue(a.toString().contains("judul=Proyektor mati"))
    }

    @Test
    fun labelSemuaStatusMenghasilkanTeksSesuaiAturan() {
        assertEquals("Menunggu petugas", StatusLaporan.Baru.label())
        assertEquals("Ditangani Pak Joko", StatusLaporan.Diproses("Pak Joko").label())
        assertEquals(
            "Selesai: Lampu proyektor diganti",
            StatusLaporan.Selesai("Lampu proyektor diganti").label(),
        )
        assertEquals("Ditolak: Lokasi tidak jelas", StatusLaporan.Ditolak("Lokasi tidak jelas").label())
    }

    @Test
    fun ringkasDanAdaFotoMemakaiNullSafetyTanpaBangOperator() {
        val tanpaFoto = Laporan(7, "Proyektor mati", "GKU 1 R201", null)
        val fotoKosong = Laporan(8, "AC bocor", "GKU 2 R101", "   ")
        val denganFoto = Laporan(9, "Korsleting", "Lab Komputer", "https://contoh.id/foto.jpg")

        assertEquals("#7 Proyektor mati, GKU 1 R201", tanpaFoto.ringkas())
        assertFalse(tanpaFoto.adaFoto())
        assertFalse(fotoKosong.adaFoto())
        assertTrue(denganFoto.adaFoto())
    }

    @Test
    fun filterDanMapMenyaringLaporanBaru() {
        val daftar = listOf(
            Laporan(1, "Proyektor mati", "GKU 1 R201", null),
            Laporan(2, "Kursi patah", "Gedung C R102", null, StatusLaporan.Diproses("Bu Sari")),
            Laporan(3, "Lampu redup", "Perpustakaan", "foto.jpg", StatusLaporan.Ditolak("Duplikat")),
        )

        val hasil = daftar
            .filter { it.status is StatusLaporan.Baru }
            .map { it.ringkas() }

        assertEquals(listOf("#1 Proyektor mati, GKU 1 R201"), hasil)
    }

    @Test
    fun entitasPendukungRuangMendukungCopyDanCatatanNullable() {
        val ruangAwal = Ruang(kode = "R201", gedung = "GKU 1", lantai = 2)
        val ruangCatatan = ruangAwal.copy(catatan = "Kapasitas 60 kursi")

        assertEquals(null, ruangAwal.catatan)
        assertEquals("Kapasitas 60 kursi", ruangCatatan.catatan)
        assertEquals("GKU 1", ruangAwal.gedung)
        assertNotEquals(ruangAwal, ruangCatatan)
    }
}
