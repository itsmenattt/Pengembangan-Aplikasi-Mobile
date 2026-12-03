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
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.di.dataModule
import id.ac.itera.laporkampus.di.modulPlatform
import id.ac.itera.laporkampus.di.uiModule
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
import id.ac.itera.laporkampus.ui.DaftarScreen
import id.ac.itera.laporkampus.ui.FormLaporanScreen
import id.ac.itera.laporkampus.ui.LayarAsisten
import id.ac.itera.laporkampus.ui.LayarDetail
import id.ac.itera.laporkampus.ui.SapaanPelapor
import org.koin.compose.KoinApplication

/** Titik masuk utama LaporKampus dengan KoinApplication, NavHost lima rute, dan koinViewModel() per layar. */
@Composable
fun App(
    driverFactory: DriverFactory,
    pemberitahu: Pemberitahu = PemberitahuPalsu(),
    penyediaLokasi: PenyediaLokasi = PenyediaLokasiPalsu(),
    geminiApiKey: String = "",
) {
    val platformModule = remember(driverFactory, pemberitahu, penyediaLokasi, geminiApiKey) {
        modulPlatform(driverFactory, pemberitahu, penyediaLokasi, geminiApiKey)
    }
    KoinApplication(application = {
        modules(platformModule, dataModule, uiModule)
    }) {
        MaterialTheme {
            LaporKampusApp()
        }
    }
}

/** Kerangka navigasi lima rute LaporKampus; seluruh ViewModel disuntikkan Koin lewat [koinViewModel]. */
@Composable
fun LaporKampusApp() {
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
                DaftarScreen(
                    bukaDetail = { id -> nav.navigate(RuteDetail(id)) },
                    bukaForm = { nav.navigate(RuteForm()) },
                )
            }
            composable<RuteDetail> { entry ->
                val args = entry.toRoute<RuteDetail>()
                LayarDetail(
                    id = args.id,
                    kembali = { nav.popBackStack() },
                )
            }
            composable<RuteForm> { entry ->
                val args = entry.toRoute<RuteForm>()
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
                        selesai = { nav.popBackStack() },
                        prefill = args,
                    )
                }
            }
            composable<RuteAsisten> {
                LayarAsisten(
                    onPakaiSaran = { saran, deskripsi ->
                        nav.navigate(
                            RuteForm(
                                kategori = saran.kategori,
                                lokasi = if (saran.gedung != "Tidak disebut") saran.gedung else "",
                                urgensi = saran.urgensi,
                                deskripsi = deskripsi,
                            )
                        )
                    },
                    bukaFormManual = { deskripsi ->
                        nav.navigate(RuteForm(deskripsi = deskripsi))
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
