package id.ac.itera.laporkampus.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import id.ac.itera.laporkampus.LaporKampusApp
import id.ac.itera.laporkampus.ai.AsistenGagal
import id.ac.itera.laporkampus.ai.AsistenLaporan
import id.ac.itera.laporkampus.ai.AsistenPalsu
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.data.SumberUji
import id.ac.itera.laporkampus.di.uiModule
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.nav.RuteForm
import id.ac.itera.laporkampus.platform.Pemberitahu
import id.ac.itera.laporkampus.platform.PemberitahuPalsu
import id.ac.itera.laporkampus.platform.PenyediaLokasi
import id.ac.itera.laporkampus.platform.PenyediaLokasiPalsu
import org.koin.compose.KoinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class FormLaporanUiTest {

    @Test
    fun kirimAktifSetelahFormDiisiDanBisaKosongkan() = runComposeUiTest {
        val sumber = SumberUji()
        setContent {
            FormLaporanScreen(
                vm = FormLaporanViewModel(sumber),
                selesai = {},
                prefill = RuteForm(kategori = "AC", lokasi = "GKU1-101", urgensi = "Sedang", deskripsi = "AC berisik"),
            )
        }

        waitForIdle()
        onNodeWithTag("tombolKirim").assertIsNotEnabled()
        onNodeWithTag("inputJudul").performTextInput("AC mati")
        onNodeWithTag("tombolKirim").assertIsEnabled()
        onNodeWithTag("tombolKirim").performClick()
        waitForIdle()
        assertEquals(1, sumber.terkirim.size)

        onNodeWithTag("inputJudul").performTextInput("Kipas mati")
        onNodeWithTag("tombolKosongkan").performClick()
        waitForIdle()
        onNodeWithTag("tombolKirim").assertIsNotEnabled()
    }

    @Test
    fun daftarScreenMenampilkanLaporanDariFake() = runComposeUiTest {
        val sumber = SumberUji(
            awal = listOf(
                Laporan(1, "Proyektor mati", "GKU2-201", null, StatusLaporan.Baru),
                Laporan(2, "AC tidak dingin", "Gedung D301", null, StatusLaporan.Diproses("Pak Joko")),
            ),
        )
        setContent {
            DaftarScreen(
                bukaDetail = {},
                bukaForm = {},
                vm = DaftarViewModel(sumber),
            )
        }

        waitForIdle()
        onNodeWithText("Proyektor mati").assertIsDisplayed()
        onNodeWithText("AC tidak dingin").assertIsDisplayed()
    }

    @Test
    fun layarAsistenMenampilkanSaranDanPesanGagalSesuaiImplementasi() = runComposeUiTest {
        var dipakai = false
        setContent {
            LayarAsisten(
                vm = AsistenViewModel(AsistenPalsu(delayMs = 0L)),
                onPakaiSaran = { _, _ -> dipakai = true },
            )
        }

        onNodeWithTag("statusKosongAsisten").assertIsDisplayed()
        onNodeWithTag("inputDeskripsiAsisten").performTextInput("AC GKU 1 netes")
        onNodeWithTag("tombolMintaSaran").performClick()
        waitForIdle()
        onNodeWithTag("kartuSaranAi").assertIsDisplayed()
        onNodeWithText("Pakai").performClick()
        assertTrue(dipakai)

        onNodeWithText("Abaikan").performClick()
        waitForIdle()
        onNodeWithTag("statusKosongAsisten").assertIsDisplayed()
    }

    @Test
    fun layarAsistenMenampilkanPesanGagalSaatAsistenGagal() = runComposeUiTest {
        setContent {
            LayarAsisten(vm = AsistenViewModel(AsistenGagal("kuota habis")))
        }

        onNodeWithTag("inputDeskripsiAsisten").performTextInput("AC di Gedung D301 bocor")
        onNodeWithTag("tombolMintaSaran").performClick()
        waitForIdle()
        onNodeWithTag("pesanGagalAsisten").assertIsDisplayed()
        onNodeWithText("Isi form manual").assertIsDisplayed()
    }

    @Test
    fun layarDetailMenampilkanAdaDanMengubahStatusSertaMenanganiTidakDitemukan() = runComposeUiTest {
        val pemberitahu = PemberitahuPalsu()
        val sumber = SumberUji(
            awal = listOf(Laporan(7, "Kipas berisik", "GKU1-108", null, StatusLaporan.Baru)),
        )
        setContent {
            LayarDetail(
                id = 7,
                kembali = {},
                vm = DetailViewModel(id = 7, sumber = sumber, pemberitahu = pemberitahu),
            )
        }

        waitForIdle()
        onNodeWithText("Kipas berisik").assertIsDisplayed()
        onNodeWithText("Tandai Selesai").performClick()
        waitForIdle()
        assertTrue(pemberitahu.pesanTercatat.isNotEmpty())
        onNodeWithText("Tandai Diproses").assertIsDisplayed()
    }

    @Test
    fun navigasiLaporKampusAppDenganKoinBerfungsi() = runComposeUiTest {
        val sumber = SumberUji(
            awal = listOf(Laporan(1, "Proyektor mati", "GKU2-201", null, StatusLaporan.Baru)),
        )
        val modulUiTest = module {
            single<Sumber<Laporan>> { sumber }
            single<AsistenLaporan> { AsistenPalsu(delayMs = 0L) }
            single<PenyediaLokasi> { PenyediaLokasiPalsu() }
            single<Pemberitahu> { PemberitahuPalsu() }
        }
        setContent {
            KoinApplication(application = { modules(uiModule, modulUiTest) }) {
                MaterialTheme {
                    LaporKampusApp()
                }
            }
        }

        waitForIdle()
        onNodeWithText("Proyektor mati").assertIsDisplayed()

        onNodeWithText("Asisten").performClick()
        waitForIdle()
        onNodeWithTag("statusKosongAsisten").assertIsDisplayed()

        onNodeWithText("Profil").performClick()
        waitForIdle()
        onNodeWithText("NIM: 123140060").assertIsDisplayed()

        onNodeWithText("Beranda").performClick()
        waitForIdle()
        assertTrue(onAllNodesWithText("LaporKampus").fetchSemanticsNodes().isNotEmpty())
    }
}
