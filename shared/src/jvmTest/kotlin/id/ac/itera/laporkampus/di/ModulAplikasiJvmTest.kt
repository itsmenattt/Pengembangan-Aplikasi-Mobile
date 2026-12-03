package id.ac.itera.laporkampus.di

import id.ac.itera.laporkampus.ai.AsistenGemini
import id.ac.itera.laporkampus.ai.AsistenLaporan
import id.ac.itera.laporkampus.ai.AsistenPalsu
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.ui.AsistenViewModel
import id.ac.itera.laporkampus.ui.DaftarViewModel
import id.ac.itera.laporkampus.ui.DetailViewModel
import id.ac.itera.laporkampus.ui.FormLaporanViewModel
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.test.KoinTest
import org.koin.test.get
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull

class ModulAplikasiJvmTest : KoinTest {

    @AfterTest
    fun selesai() = stopKoin()

    @Test
    fun dataModuleDanModulPlatformMemilihAsistenPalsuSaatKunciKosong() {
        startKoin {
            modules(
                modulPlatform(DriverFactory(), geminiApiKey = ""),
                dataModule,
                uiModule,
            )
        }

        assertIs<AsistenPalsu>(get<AsistenLaporan>())
        assertNotNull(get<Sumber<Laporan>>())
        assertNotNull(get<FormLaporanViewModel>())
        assertNotNull(get<AsistenViewModel>())
        assertNotNull(get<DaftarViewModel>())
        assertEquals(1, get<DetailViewModel> { parametersOf(1) }.id)
    }

    @Test
    fun dataModuleDanModulPlatformMemilihAsistenGeminiSaatKunciDiisi() {
        startKoin {
            modules(
                modulPlatform(DriverFactory(), geminiApiKey = "kunci-uji-non-rahasia"),
                dataModule,
                uiModule,
            )
        }

        assertIs<AsistenGemini>(get<AsistenLaporan>())
    }
}
