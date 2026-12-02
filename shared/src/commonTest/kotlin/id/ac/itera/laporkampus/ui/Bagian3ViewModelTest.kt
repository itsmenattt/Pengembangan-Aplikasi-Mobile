package id.ac.itera.laporkampus.ui

import id.ac.itera.laporkampus.data.PenyimpananLaporan
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class Bagian3ViewModelTest {
    @Test
    fun judulMinimalTigaHurufMengaturBisaKirimDanGalat() {
        val kosong = FormLaporanUiState(judul = "", lokasi = "GKU 1")
        assertNull(kosong.galatJudul)
        assertFalse(kosong.bisaKirim)

        val duaHuruf = FormLaporanUiState(judul = "AC", lokasi = "GKU 1")
        assertEquals("Judul minimal 3 huruf", duaHuruf.galatJudul)
        assertFalse(duaHuruf.bisaKirim)

        val duaHurufPlusSpasi = FormLaporanUiState(judul = " AC ", lokasi = "GKU 1")
        assertEquals("Judul minimal 3 huruf", duaHurufPlusSpasi.galatJudul)
        assertFalse(duaHurufPlusSpasi.bisaKirim)

        val valid = FormLaporanUiState(judul = "AC mati", lokasi = "GKU 1")
        assertNull(valid.galatJudul)
        assertTrue(valid.bisaKirim)
    }

    @Test
    fun viewModelMengubahStateMemvalidasiBatas40KarakterDanMenambahKePenyimpanan() = runBlocking {
        PenyimpananLaporan.resetUntukUji()
        val jumlahAwal = PenyimpananLaporan.daftar.value.size
        val vm = FormLaporanViewModel(delayKirimMs = 0L, scopeOverride = this)

        vm.ubahJudul("Judul sangat panjang sekali melebihi batas empat puluh karakter di form ini")
        assertEquals(40, vm.uiState.value.judul.length)

        vm.ubahJudul("Kursi patah")
        vm.ubahLokasi("Lab R301")
        vm.ubahDeskripsi("Kaki depan bengkok")
        assertTrue(vm.uiState.value.bisaKirim)

        vm.kirim()
        delay(50)

        val daftarBaru = PenyimpananLaporan.daftar.value
        assertEquals(jumlahAwal + 1, daftarBaru.size)
        assertEquals("Kursi patah", daftarBaru.first().judul)
        assertEquals("Lab R301", daftarBaru.first().lokasi)
        assertNotNull(vm.uiState.value.pesan)
        PenyimpananLaporan.resetUntukUji()
    }

    @Test
    fun eksperimenStateFlowMelewatkanNilaiDuplikatDanUrutanTukar() = runBlocking {
        // Urutan asli modul: "" -> "AC" -> "AC" -> "AC mati"
        val asli = MutableStateFlow("")
        val hasilAsli = mutableListOf<String>()
        val job1 = launch {
            asli.collect {
                hasilAsli += it
                println("[Urutan Asli] UI menggambar: '$it'")
            }
        }
        delay(50); asli.value = "AC"
        delay(50); asli.value = "AC"
        delay(50); asli.value = "AC mati"
        delay(50); job1.cancel()
        assertEquals(listOf("", "AC", "AC mati"), hasilAsli)

        // Urutan ditukar (No. 3): "" -> "AC mati" -> "AC mati" -> "AC" -> "" -> "AC"
        val tukar = MutableStateFlow("")
        val hasilTukar = mutableListOf<String>()
        val job2 = launch {
            tukar.collect {
                hasilTukar += it
                println("[Urutan Tukar] UI menggambar: '$it'")
            }
        }
        delay(50); tukar.value = "AC mati"
        delay(50); tukar.value = "AC mati"
        delay(50); tukar.value = "AC"
        delay(50); tukar.value = ""
        delay(50); tukar.value = "AC"
        delay(50); job2.cancel()
        assertEquals(listOf("", "AC mati", "AC", "", "AC"), hasilTukar)
    }
}
