package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.data.SumberLaporanPalsu
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan

private enum class TabBagian3(val label: String) {
    LayarUtama("LayarUtama"),
    TigaCaraKartu("3 Cara Kartu"),
    Banding200("200 Laporan"),
}

private val daftarContohSumber = SumberLaporanPalsu().daftarContoh()
private val daftarBanyakContoh = buatLaporanBanyak(200)

/** Layar demo Bagian 3 untuk KartuLaporan, filter+sortedByDescending, LazyColumn 200 item, dan Scaffold. */
@Composable
fun Bagian3DemoScreen(modifier: Modifier = Modifier) {
    var tab by remember { mutableStateOf(TabBagian3.LayarUtama) }
    var hanyaBelumSelesai by remember { mutableStateOf(true) }
    var pakaiLazyColumn by remember { mutableStateOf(true) }
    var statusKlik by remember { mutableStateOf("Ketuk kartu atau FAB untuk melihat respons callback") }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TabBagian3.entries.forEach { pilihan ->
                FilterChip(
                    selected = tab == pilihan,
                    onClick = { tab = pilihan },
                    label = { Text(pilihan.label) },
                )
            }
        }
        Text(statusKlik, color = Color.Gray, style = MaterialTheme.typography.bodySmall)

        when (tab) {
            TabBagian3.LayarUtama -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = hanyaBelumSelesai,
                        onClick = { hanyaBelumSelesai = true },
                        label = { Text("Belum Selesai") },
                    )
                    FilterChip(
                        selected = !hanyaBelumSelesai,
                        onClick = { hanyaBelumSelesai = false },
                        label = { Text("Semua Status") },
                    )
                }
                LayarUtama(
                    semua = daftarContohSumber,
                    hanyaBelumSelesai = hanyaBelumSelesai,
                    onPilih = { statusKlik = "Dipilih #${it.id}: ${it.judul}" },
                    onBuatLaporan = { statusKlik = "FAB Buat laporan ditekan (form di Pertemuan 5)" },
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }

            TabBagian3.TigaCaraKartu -> {
                val contoh = Laporan(1, "Proyektor mati", "GKU 1 R201", null, StatusLaporan.Diproses("Pak Joko"))
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("1. KartuLaporan(laporan)", style = MaterialTheme.typography.titleSmall)
                    KartuLaporan(contoh)
                    Text("2. KartuLaporan(laporan, ringkas = true)", style = MaterialTheme.typography.titleSmall)
                    KartuLaporan(contoh, ringkas = true)
                    Text("3. KartuLaporan(laporan, onKlik = { ... })", style = MaterialTheme.typography.titleSmall)
                    KartuLaporan(contoh, onKlik = { statusKlik = "Kartu #${contoh.id} diklik lewat onKlik" })
                }
            }

            TabBagian3.Banding200 -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = pakaiLazyColumn,
                        onClick = { pakaiLazyColumn = true },
                        label = { Text("LazyColumn (200)") },
                    )
                    FilterChip(
                        selected = !pakaiLazyColumn,
                        onClick = { pakaiLazyColumn = false },
                        label = { Text("Column + forEach (200)") },
                    )
                }
                if (pakaiLazyColumn) {
                    DaftarLaporan(
                        semua = daftarBanyakContoh,
                        onPilih = { statusKlik = "LazyColumn pilih #${it.id}" },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        daftarBanyakContoh.forEach { laporan ->
                            KartuLaporan(laporan, onKlik = { statusKlik = "Column pilih #${laporan.id}" })
                        }
                    }
                }
            }
        }
    }
}
