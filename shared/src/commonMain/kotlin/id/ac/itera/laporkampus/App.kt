package id.ac.itera.laporkampus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import id.ac.itera.laporkampus.ai.AsistenGemini
import id.ac.itera.laporkampus.ai.AsistenLaporan
import id.ac.itera.laporkampus.ai.AsistenPalsu
import id.ac.itera.laporkampus.ai.buatClientGemini
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.data.LaporanApi
import id.ac.itera.laporkampus.data.SumberLaporanOffline
import id.ac.itera.laporkampus.data.buatClient
import id.ac.itera.laporkampus.data.petakanDataKampus
import id.ac.itera.laporkampus.db.LaporKampusDb
import id.ac.itera.laporkampus.nav.RuteAsisten
import id.ac.itera.laporkampus.nav.RuteBeranda
import id.ac.itera.laporkampus.nav.RuteDetail
import id.ac.itera.laporkampus.nav.RuteForm
import id.ac.itera.laporkampus.nav.RuteProfil
import id.ac.itera.laporkampus.nav.daftarTab
import id.ac.itera.laporkampus.nav.pindahTab
import id.ac.itera.laporkampus.platform.Pemberitahu
import id.ac.itera.laporkampus.platform.PemberitahuPalsu
import id.ac.itera.laporkampus.platform.PenyediaLokasi
import id.ac.itera.laporkampus.platform.PenyediaLokasiPalsu
import id.ac.itera.laporkampus.ui.AsistenViewModel
import id.ac.itera.laporkampus.ui.DaftarScreen
import id.ac.itera.laporkampus.ui.DaftarViewModel
import id.ac.itera.laporkampus.ui.DetailViewModel
import id.ac.itera.laporkampus.ui.FormLaporanScreen
import id.ac.itera.laporkampus.ui.FormLaporanViewModel
import id.ac.itera.laporkampus.ui.LayarAsisten
import id.ac.itera.laporkampus.ui.LayarDetail
import id.ac.itera.laporkampus.ui.SapaanPelapor

/** Titik masuk utama LaporKampus dengan NavHost lima rute, SQLDelight offline-first, platform, dan Asisten AI. */
@Composable
fun App(
    driverFactory: DriverFactory,
    pemberitahu: Pemberitahu = PemberitahuPalsu(),
    penyediaLokasi: PenyediaLokasi = PenyediaLokasiPalsu(),
    geminiApiKey: String = "",
) = MaterialTheme {
    val db = remember { LaporKampusDb(driverFactory.createDriver()) }
    val sumber = remember {
        SumberLaporanOffline(
            db = db,
            api = LaporanApi(buatClient()),
            pemetaServer = ::petakanDataKampus,
        ).also { it.isiAwalJikaKosong() }
    }
    // sebelumnya (P6): SumberLaporanJaringan(LaporanApi(buatClient()))
    // Satu baris untuk beralih antara AsistenPalsu(), AsistenGemini(), dan AsistenGagal():
    val asisten: AsistenLaporan = remember(geminiApiKey) {
        if (geminiApiKey.isNotBlank()) {
            AsistenGemini(buatClientGemini(), geminiApiKey)
        } else {
            AsistenPalsu()
        }
    }
    val formVm = viewModel {
        FormLaporanViewModel(sumber, db.drafQueries, penyediaLokasi = penyediaLokasi)
    }
    val asistenVm = viewModel(key = geminiApiKey) {
        AsistenViewModel(asisten)
    }
    val nav = rememberNavController()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val tujuan = backStackEntry?.destination
    val tampilBarBawah = tujuan == null || daftarTab.any { tab ->
        tujuan.hierarchy.any { it.hasRoute(tab.rute::class) }
    }

    Scaffold(
        bottomBar = {
            if (tampilBarBawah) {
                NavigationBar {
                    daftarTab.forEach { tab ->
                        val terpilih = tujuan?.hierarchy?.any {
                            it.hasRoute(tab.rute::class)
                        } == true
                        NavigationBarItem(
                            selected = terpilih,
                            onClick = { pindahTab(nav, tab.rute) },
                            icon = { Icon(tab.ikon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = RuteBeranda,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            composable<RuteBeranda> {
                val vm = viewModel { DaftarViewModel(sumber) }
                DaftarScreen(
                    vm = vm,
                    bukaDetail = { id -> nav.navigate(RuteDetail(id)) },
                    bukaForm = { nav.navigate(RuteForm) },
                )
            }
            composable<RuteDetail> { entry ->
                val args = entry.toRoute<RuteDetail>()
                val vm = viewModel(key = "detail_${args.id}") {
                    DetailViewModel(args.id, sumber, pemberitahu)
                }
                LayarDetail(
                    id = args.id,
                    kembali = { nav.popBackStack() },
                    vm = vm,
                )
            }
            composable<RuteForm> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(onClick = { nav.popBackStack() }) {
                        Text("Kembali ke Daftar")
                    }
                    FormLaporanScreen(
                        vm = formVm,
                        selesai = { nav.popBackStack() },
                    )
                }
            }
            composable<RuteAsisten> {
                LayarAsisten(
                    vm = asistenVm,
                    onPakaiSaran = { saran, deskripsi ->
                        formVm.ubahKategori(saran.kategori)
                        if (saran.gedung != "Tidak disebut") {
                            formVm.ubahLokasi(saran.gedung)
                        }
                        formVm.ubahUrgensi(saran.urgensi)
                        if (formVm.uiState.value.deskripsi.isBlank() && deskripsi.isNotBlank()) {
                            formVm.ubahDeskripsi(deskripsi)
                        }
                        nav.navigate(RuteForm)
                    },
                    bukaFormManual = { deskripsi ->
                        if (formVm.uiState.value.deskripsi.isBlank() && deskripsi.isNotBlank()) {
                            formVm.ubahDeskripsi(deskripsi)
                        }
                        nav.navigate(RuteForm)
                    },
                    bukaDetail = { id -> nav.navigate(RuteDetail(id)) },
                )
            }
            composable<RuteProfil> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SapaanPelapor(nama = "Nadia Anatashiva")
                    Text("NIM: 123140060", style = MaterialTheme.typography.bodyLarge)
                    Text("Platform: ${namaPlatform()}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
