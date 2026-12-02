package id.ac.itera.laporkampus.ui

import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.model.StatusLaporan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class Bagian3DetailViewModelTest {
    @Test
    fun detailViewModelMenghasilkanAdaLaluBerubahReaktifSaatStatusDiubah() = runBlocking {
        PenyimpananLaporan.resetUntukUji()
        val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        val vm = DetailViewModel(id = 7, scopeOverride = vmScope)
        assertIs<DetailUiState.Memuat>(vm.uiState.value)

        val job = launch { vm.uiState.collect { } }
        val stateAwal = vm.uiState.first { it is DetailUiState.Ada } as DetailUiState.Ada
        assertEquals("Kipas angin berisik", stateAwal.laporan.judul)

        PenyimpananLaporan.ubahStatus(7, StatusLaporan.Diproses("Pak Anton"))
        delay(50)
        val stateBaru = assertIs<DetailUiState.Ada>(vm.uiState.value)
        assertEquals(StatusLaporan.Diproses("Pak Anton"), stateBaru.laporan.status)

        job.cancel()
        vmScope.cancel()
        PenyimpananLaporan.resetUntukUji()
    }

    @Test
    fun detailViewModelMenghasilkanTidakDitemukanUntukIdKosong() = runBlocking {
        PenyimpananLaporan.resetUntukUji()
        val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        val vm = DetailViewModel(id = 99, scopeOverride = vmScope)
        val job = launch { vm.uiState.collect { } }
        val hasil = vm.uiState.first { it !is DetailUiState.Memuat }
        assertIs<DetailUiState.TidakDitemukan>(hasil)
        job.cancel()
        vmScope.cancel()
    }
}
