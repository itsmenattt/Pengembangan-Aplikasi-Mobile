package id.ac.itera.laporkampus.di

import id.ac.itera.laporkampus.ai.AsistenGemini
import id.ac.itera.laporkampus.ai.AsistenLaporan
import id.ac.itera.laporkampus.ai.AsistenPalsu
import id.ac.itera.laporkampus.ai.buatClientGemini
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.data.LaporanApi
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.data.SumberLaporanOffline
import id.ac.itera.laporkampus.data.buatClient
import id.ac.itera.laporkampus.data.petakanDataKampus
import id.ac.itera.laporkampus.db.LaporKampusDb
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.platform.Pemberitahu
import id.ac.itera.laporkampus.platform.PemberitahuPalsu
import id.ac.itera.laporkampus.platform.PenyediaLokasi
import id.ac.itera.laporkampus.platform.PenyediaLokasiPalsu
import id.ac.itera.laporkampus.ui.AsistenViewModel
import id.ac.itera.laporkampus.ui.DaftarViewModel
import id.ac.itera.laporkampus.ui.DetailViewModel
import id.ac.itera.laporkampus.ui.FormLaporanViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Pembungkus konfigurasi kunci Gemini agar Koin menyuntikkan tipe yang eksplisit tanpa ambiguitas String. */
data class KonfigurasiAi(val apiKey: String = "")

/** Membentuk modul dependensi khusus platform dari titik masuk Android, Desktop, maupun iOS. */
fun modulPlatform(
    driverFactory: DriverFactory,
    pemberitahu: Pemberitahu = PemberitahuPalsu(),
    penyediaLokasi: PenyediaLokasi = PenyediaLokasiPalsu(),
    geminiApiKey: String = "",
): Module = module {
    single { driverFactory }
    single<Pemberitahu> { pemberitahu }
    single<PenyediaLokasi> { penyediaLokasi }
    single { KonfigurasiAi(geminiApiKey) }
}

/** Modul Koin untuk lapisan data: HTTP client, database SQLDelight, repositori, dan asisten AI. */
val dataModule: Module = module {
    single { buatClient() }
    single { LaporanApi(get()) }
    single { LaporKampusDb(get<DriverFactory>().createDriver()) }
    single { get<LaporKampusDb>().drafQueries }
    single {
        SumberLaporanOffline(
            db = get(),
            api = get(),
            pemetaServer = ::petakanDataKampus,
        ).also { it.isiAwalJikaKosong() }
    }
    single<Sumber<Laporan>> { get<SumberLaporanOffline>() }
    // Satu baris untuk beralih antara AsistenPalsu() dan AsistenGemini(...) sesuai ketersediaan kunci:
    single<AsistenLaporan> {
        val kunci = getOrNull<KonfigurasiAi>()?.apiKey.orEmpty()
        if (kunci.isNotBlank()) {
            AsistenGemini(buatClientGemini(), kunci)
        } else {
            AsistenPalsu()
        }
    }
}

/** Modul Koin untuk seluruh ViewModel layar LaporKampus. */
val uiModule: Module = module {
    viewModel {
        FormLaporanViewModel(
            sumber = get(),
            q = getOrNull(),
            penyediaLokasi = getOrNull() ?: PenyediaLokasiPalsu(),
        )
    }
    viewModel { AsistenViewModel(get()) }
    viewModel { DaftarViewModel(get()) }
    viewModel { (id: Int) ->
        DetailViewModel(
            id = id,
            sumber = get(),
            pemberitahu = getOrNull() ?: PemberitahuPalsu(),
        )
    }
}
