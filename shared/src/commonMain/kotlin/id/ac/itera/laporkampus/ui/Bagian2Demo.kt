package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan

private enum class ModeSusunan(val label: String, val arrangement: Arrangement.Vertical) {
    SpacedBy("spacedBy", Arrangement.spacedBy(12.dp)),
    SpaceBetween("SpaceBetween", Arrangement.SpaceBetween),
    Center("Center", Arrangement.Center),
}

private val dataContohBagian2 = listOf(
    Laporan(1, "Proyektor mati", "GKU 1 R201", null),
    Laporan(2, "AC mati", "GKU 2 R305", null, StatusLaporan.Diproses("Pak Joko")),
    Laporan(3, "Keran bocor", "Perpustakaan", null, StatusLaporan.Selesai("Keran diganti")),
)

/** Layar demo interaktif untuk memverifikasi seluruh eksperimen Tugas Bagian 2. */
@Composable
fun Bagian2DemoScreen() {
    var modeSusunan by remember { mutableStateOf(ModeSusunan.SpacedBy) }
    var labelDiAtas by remember { mutableStateOf(true) }
    var jumlahKlik by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("1. Column verticalArrangement", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ModeSusunan.entries.forEach { mode ->
                FilterChip(
                    selected = modeSusunan == mode,
                    onClick = { modeSusunan = mode },
                    label = { Text(mode.label) },
                )
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            LayarDaftar(
                semua = dataContohBagian2,
                modifier = Modifier.height(340.dp),
                verticalArrangement = modeSusunan.arrangement,
            )
        }

        Text("2. BarisLokasi: weight(1f) vs weight(2f : 1f)", style = MaterialTheme.typography.titleMedium)
        BarisLokasi(lokasi = "GKU 1 R201", waktu = "08.10")
        BarisLokasi(lokasi = "GKU 1 R201", waktu = "08.10", bobotLokasi = 2f, bobotWaktu = 1f)

        Text("3. FotoLaporan & Box Child Order", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = labelDiAtas,
                onClick = { labelDiAtas = true },
                label = { Text("Foto dulu") },
            )
            FilterChip(
                selected = !labelDiAtas,
                onClick = { labelDiAtas = false },
                label = { Text("Label dulu (ditukar)") },
            )
        }
        FotoLaporan(laporan = dataContohBagian2.first(), labelDiAtas = labelDiAtas)

        Text("4. Urutan Modifier (diklik ${jumlahKlik}x)", style = MaterialTheme.typography.titleMedium)
        Column(modifier = Modifier.border(1.dp, Color.Gray)) {
            Text(
                text = "Diproses",
                modifier = Modifier
                    .padding(16.dp)
                    .background(Color(0xFFF6EDCF))
                    .padding(8.dp)
                    .clickable { jumlahKlik++ },
            )
        }
    }
}
