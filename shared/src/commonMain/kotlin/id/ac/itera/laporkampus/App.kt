package id.ac.itera.laporkampus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.latihan.Handson1Screen
import id.ac.itera.laporkampus.latihan.Handson2Screen
import id.ac.itera.laporkampus.latihan.Handson3Screen
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.ui.Bagian1StateDemoScreen
import id.ac.itera.laporkampus.ui.Bagian2DemoScreen
import id.ac.itera.laporkampus.ui.Bagian2StateHoistingScreen
import id.ac.itera.laporkampus.ui.Bagian3DemoScreen
import id.ac.itera.laporkampus.ui.ContohKomponen
import id.ac.itera.laporkampus.ui.FormLaporanScreen
import id.ac.itera.laporkampus.ui.LayarUtama
import id.ac.itera.laporkampus.ui.SapaanPelapor

private enum class Layar(val label: String) {
    Menu("Menu"),
    Latihan1("Hands-on 1: Expect/Actual"),
    Latihan2("Hands-on 2: Counter"),
    Latihan3("Hands-on 3: Profile Card"),
    P3Bagian1("Pertemuan 3 Bagian 1: Komponen Dasar"),
    P3Bagian2("Pertemuan 3 Bagian 2: Layout & Modifier"),
    P3Bagian3("Pertemuan 3 Bagian 3: Kartu, LazyColumn & Scaffold"),
    P4Bagian1("Pertemuan 4 Bagian 1: State & Rotasi"),
    P4Bagian2("Pertemuan 4 Bagian 2: State Hoisting"),
    P4Bagian3("Pertemuan 4 Bagian 3 & 4: MVVM + Daftar (if)"),
}

@Composable
@Preview
fun App() = MaterialTheme {
    var layar by rememberSaveable { mutableStateOf(Layar.Menu) }
    var tampil by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize()) {
        val baseModifier = Modifier
            .safeContentPadding()
            .fillMaxSize()
            .padding(16.dp)
        val containerModifier = if (layar == Layar.P3Bagian3 || layar == Layar.P4Bagian3) {
            baseModifier
        } else {
            baseModifier.verticalScroll(rememberScrollState())
        }
        Column(
            modifier = containerModifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (layar != Layar.Menu) {
                Button(onClick = { layar = Layar.Menu }) {
                    Text("< Kembali ke Menu")
                }
            }

            when (layar) {
                Layar.Menu -> {
                    SapaanPelapor(nama = "Nadia Anatashiva")
                    Text("NIM: 123140060", style = MaterialTheme.typography.bodyLarge)
                    Text("Platform: ${namaPlatform()}", style = MaterialTheme.typography.bodyMedium)

                    Button(onClick = { tampil = !tampil }) {
                        Text("Cek platform")
                    }
                    AnimatedVisibility(tampil) { Text(sapaan()) }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Hands-on Pertemuan 1", style = MaterialTheme.typography.titleMedium)

                    Layar.entries
                        .filter { it == Layar.Latihan1 || it == Layar.Latihan2 || it == Layar.Latihan3 }
                        .forEach { item ->
                            OutlinedButton(onClick = { layar = item }) {
                                Text(item.label)
                            }
                        }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Pertemuan 3", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(onClick = { layar = Layar.P3Bagian1 }) {
                        Text(Layar.P3Bagian1.label)
                    }
                    OutlinedButton(onClick = { layar = Layar.P3Bagian2 }) {
                        Text(Layar.P3Bagian2.label)
                    }
                    OutlinedButton(onClick = { layar = Layar.P3Bagian3 }) {
                        Text(Layar.P3Bagian3.label)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Pertemuan 4", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(onClick = { layar = Layar.P4Bagian1 }) {
                        Text(Layar.P4Bagian1.label)
                    }
                    OutlinedButton(onClick = { layar = Layar.P4Bagian2 }) {
                        Text(Layar.P4Bagian2.label)
                    }
                    OutlinedButton(onClick = { layar = Layar.P4Bagian3 }) {
                        Text(Layar.P4Bagian3.label)
                    }
                }

                Layar.Latihan1 -> Handson1Screen()
                Layar.Latihan2 -> Handson2Screen()
                Layar.Latihan3 -> Handson3Screen()
                Layar.P3Bagian1 -> {
                    SapaanPelapor(nama = "Rina")
                    ContohKomponen(
                        laporan = Laporan(
                            id = 1,
                            judul = "Proyektor mati di ruang kuliah",
                            lokasi = "GKU 1 R201",
                            fotoUrl = null,
                            status = StatusLaporan.Baru,
                        ),
                    )
                }
                Layar.P3Bagian2 -> Bagian2DemoScreen()
                Layar.P3Bagian3 -> Bagian3DemoScreen(modifier = Modifier.weight(1f))
                Layar.P4Bagian1 -> Bagian1StateDemoScreen()
                Layar.P4Bagian2 -> Bagian2StateHoistingScreen()
                Layar.P4Bagian3 -> {
                    var diForm by rememberSaveable { mutableStateOf(false) }
                    val daftar by PenyimpananLaporan.daftar.collectAsState()
                    OutlinedButton(onClick = { diForm = !diForm }) {
                        Text(if (diForm) "Lihat daftar" else "Lapor")
                    }
                    if (diForm) {
                        FormLaporanScreen(
                            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        )
                    } else {
                        LayarUtama(
                            semua = daftar,
                            onBuatLaporan = { diForm = true },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}
