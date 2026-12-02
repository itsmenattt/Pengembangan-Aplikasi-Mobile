package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.StatusLaporan
import kotlin.system.measureTimeMillis
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class LaporanCoroutinesJvmTest {

    @Test
    fun asyncParalelLebihCepatDaripadaBerurutanDenganDelay1500() = runBlocking {
        var notifikasiTerkirim = false
        val jobNotifikasi = launch {
            notifikasiTerkirim = true
        }

        var judulParalel = ""
        var riwayatParalel = emptyList<String>()
        val paralelMs = measureTimeMillis {
            val laporan = async { ambilLaporan(7) }
            val riwayat = async { ambilRiwayat(7) }
            judulParalel = laporan.await().judul
            riwayatParalel = riwayat.await()
        }

        val berurutanMs = measureTimeMillis {
            ambilLaporan(7)
            ambilRiwayat(7)
        }

        jobNotifikasi.join()
        println("Paralel (1000ms & 1500ms): $paralelMs ms")
        println("Berurutan (1000ms + 1500ms): $berurutanMs ms")

        assertTrue(notifikasiTerkirim)
        assertEquals("Proyektor mati", judulParalel)
        assertEquals(listOf("Dikirim 08.10", "Diterima 08.40"), riwayatParalel)
        assertTrue(paralelMs < 2000, "Paralel seharusnya ~1500 ms, bukan $paralelMs ms")
        assertTrue(berurutanMs >= 2400, "Berurutan seharusnya ~2500 ms, bukan $berurutanMs ms")
        assertTrue(paralelMs < berurutanMs)
    }

    @Test
    fun asyncAwaitSatuBarisBerjalanBerurutan() = runBlocking {
        val satuBarisMs = measureTimeMillis {
            val laporan = async { ambilLaporan(7) }.await()
            val riwayat = async { ambilRiwayat(7) }.await()
            assertEquals("Proyektor mati", laporan.judul)
            assertEquals(2, riwayat.size)
        }

        println("async {}.await() satu baris: $satuBarisMs ms")
        assertTrue(satuBarisMs >= 2400, "Satu baris kembali berurutan ~2500 ms, didapat $satuBarisMs ms")
    }

    @Test
    fun muatDetailBerjalanDiDispatchersIO() = runBlocking {
        val detail = muatDetail(7)
        assertEquals(7, detail.id)
        assertEquals("Proyektor mati", detail.judul)
        assertEquals("GKU 1 R201", detail.lokasi)
        assertEquals(StatusLaporan.Baru, detail.status)
    }
}
