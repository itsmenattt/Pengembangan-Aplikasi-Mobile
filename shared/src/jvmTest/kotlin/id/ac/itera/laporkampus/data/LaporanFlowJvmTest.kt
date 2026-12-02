package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.model.label
import id.ac.itera.laporkampus.model.ringkas
import kotlin.system.measureTimeMillis
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class LaporanFlowJvmTest {

    @Test
    fun coldFlowDuaKaliCollectBerjalanDuaKaliDariAwal() = runBlocking {
        val aliran = pantauStatus(7)
        val hasilPertama = mutableListOf<String>()
        val hasilKedua = mutableListOf<String>()

        val waktuPertama = measureTimeMillis {
            aliran.collect { status ->
                hasilPertama += status.label()
            }
        }
        val waktuKedua = measureTimeMillis {
            aliran.collect { status ->
                hasilKedua += status.label()
            }
        }

        println("Collect 1: $hasilPertama ($waktuPertama ms)")
        println("Collect 2: $hasilKedua ($waktuKedua ms)")

        val diharapkan = listOf(
            "Menunggu petugas",
            "Ditangani Pak Joko",
            "Selesai: Lampu proyektor diganti",
        )
        assertEquals(diharapkan, hasilPertama)
        assertEquals(diharapkan, hasilKedua)
        assertTrue(waktuPertama >= 3400, "Collect 1 seharusnya ~3500 ms, didapat $waktuPertama ms")
        assertTrue(waktuKedua >= 3400, "Collect 2 seharusnya ~3500 ms, didapat $waktuKedua ms")
    }

    @Test
    fun rantaiOperatorDanPerbaikanTukarUrutanMapFilter() = runBlocking {
        val urutanLogDanNotifikasi = mutableListOf<String>()

        pantauStatus(7)
            .filter { it !is StatusLaporan.Baru }
            .map { it.label() }
            .onEach { urutanLogDanNotifikasi += "Log: $it" }
            .collect { urutanLogDanNotifikasi += "Notifikasi: $it" }

        assertEquals(
            listOf(
                "Log: Ditangani Pak Joko",
                "Notifikasi: Ditangani Pak Joko",
                "Log: Selesai: Lampu proyektor diganti",
                "Notifikasi: Selesai: Lampu proyektor diganti",
            ),
            urutanLogDanNotifikasi,
        )

        val labelBaru = StatusLaporan.Baru.label()
        val hasilTukarDiperbaiki = pantauStatus(7)
            .map { it.label() }
            .filter { it != labelBaru }
            .toList()

        assertEquals(
            listOf("Ditangani Pak Joko", "Selesai: Lampu proyektor diganti"),
            hasilTukarDiperbaiki,
        )
    }

    @Test
    fun sumberLaporanPalsuAmbilDanPantauTigaStatus() = runBlocking {
        val sumberLaporan = SumberLaporanPalsu()
        val awal = sumberLaporan.ambil(7)
        assertEquals(contohLaporan(7), awal)

        val daftarLaporan = sumberLaporan.pantau(7)
            .onEach { println("${it.ringkas()} | ${it.status.label()}") }
            .toList()
        assertEquals(
            listOf(
                StatusLaporan.Baru,
                StatusLaporan.Diproses("Pak Joko"),
                StatusLaporan.Selesai("Lampu proyektor diganti"),
            ),
            daftarLaporan.map { it.status },
        )
        assertTrue(daftarLaporan.all { it.id == 7 && it.judul == "Proyektor mati" })
    }

    @Test
    fun muatAmanDanFlowCatchMenanganiErrorDanPembatalan() = runBlocking {
        assertEquals("#7 Proyektor mati, GKU 1 R201", muatAman(7))
        assertEquals("Gagal memuat laporan #0", muatAman(0))

        var selesaiDenganFallback = false
        val job = launch {
            val hasil = muatAman(7)
            if (hasil.startsWith("Gagal")) {
                selesaiDenganFallback = true
            }
        }
        delay(200)
        job.cancelAndJoin()
        assertTrue(!selesaiDenganFallback, "CancellationException tidak boleh tertelan catch")

        val aliranGagal = flow<StatusLaporan> {
            emit(StatusLaporan.Baru)
            error("Koneksi putus")
        }
            .map { it.label() }
            .catch { emit("Status tidak bisa dimuat") }
            .toList()

        assertEquals(listOf("Menunggu petugas", "Status tidak bisa dimuat"), aliranGagal)
    }
}
