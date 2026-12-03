package id.ac.itera.laporkampus.ui

import id.ac.itera.laporkampus.ai.AsistenGagal
import id.ac.itera.laporkampus.ai.AsistenPalsu
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class AsistenViewModelTest {

    @BeforeTest
    fun mulai() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun selesai() = Dispatchers.resetMain()

    @Test
    fun awalnyaKosong() {
        val vm = AsistenViewModel(AsistenPalsu())
        assertEquals(AsistenUiState.Kosong, vm.ui.value)
    }

    @Test
    fun asistenBerhasilMenampilkanSaran() = runTest {
        val vm = AsistenViewModel(AsistenPalsu())
        vm.minta("AC di GKU2-201 netes ke meja")
        advanceUntilIdle()
        assertIs<AsistenUiState.Saran>(vm.ui.value)
    }

    @Test
    fun asistenGagalMenampilkanPesan() = runTest {
        val vm = AsistenViewModel(AsistenGagal("kuota habis"))
        vm.minta("AC di GKU2-201 netes ke meja")
        advanceUntilIdle()
        assertIs<AsistenUiState.Gagal>(vm.ui.value)
    }
}
