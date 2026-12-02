package id.ac.itera.laporkampus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import id.ac.itera.laporkampus.nav.RuteAsisten
import id.ac.itera.laporkampus.nav.RuteBeranda
import id.ac.itera.laporkampus.nav.RuteDetail
import id.ac.itera.laporkampus.nav.RuteForm
import id.ac.itera.laporkampus.nav.RuteProfil
import id.ac.itera.laporkampus.ui.FormLaporanScreen
import id.ac.itera.laporkampus.ui.LayarDaftar
import id.ac.itera.laporkampus.ui.LayarDetail
import id.ac.itera.laporkampus.ui.SapaanPelapor

/** Titik masuk utama LaporKampus menggunakan NavHost dengan lima rute bertipe. */
@Composable
@Preview
fun App() = MaterialTheme {
    val nav = rememberNavController()

    Surface(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = nav,
            startDestination = RuteBeranda,
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
        ) {
            composable<RuteBeranda> {
                LayarDaftar(
                    bukaDetail = { id -> nav.navigate(RuteDetail(id)) },
                    bukaForm = { nav.navigate(RuteForm) },
                )
            }
            composable<RuteDetail> { entry ->
                val args = entry.toRoute<RuteDetail>()
                LayarDetail(
                    id = args.id,
                    kembali = { nav.popBackStack() },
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
                    FormLaporanScreen()
                }
            }
            composable<RuteAsisten> {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Text("Asisten LaporKampus", style = MaterialTheme.typography.headlineSmall)
                }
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
