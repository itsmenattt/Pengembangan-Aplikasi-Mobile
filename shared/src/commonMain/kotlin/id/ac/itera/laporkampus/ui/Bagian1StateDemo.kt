package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Demo interaktif Pertemuan 4 Bagian 1: variabel biasa, remember vs rememberSaveable, dan 3 gaya penulisan state. */
@Composable
fun Bagian1StateDemoScreen(modifier: Modifier = Modifier) {
    // No. 3: pembanding rotasi layar Android
    var judulRemember by remember { mutableStateOf("") }
    var lokasiSaveable by rememberSaveable { mutableStateOf("") }

    // Log simulasi keluaran println(it) dari versi variabel biasa (No. 1)
    val logVariabelBiasa = remember { mutableStateListOf<String>() }

    // No. 4: tiga gaya penulisan state yang maknanya identik
    var gayaSatu by remember { mutableStateOf("") }
    val gayaDua = remember { mutableStateOf("") }
    val (gayaTiga, setGayaTiga) = remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("1. Variabel biasa + println(it)", style = MaterialTheme.typography.titleMedium)
        FormLaporanVariabelBiasa(
            onKetikTercatat = { teks ->
                logVariabelBiasa.add(teks)
            },
        )
        Text(
            text = "Keluaran println(it): ${if (logVariabelBiasa.isEmpty()) "(belum diketik)" else logVariabelBiasa.joinToString(" -> ")}",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray,
        )

        HorizontalDivider()

        Text("2 & 3. Rotasi Emulator: remember vs rememberSaveable", style = MaterialTheme.typography.titleMedium)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = judulRemember,
                    onValueChange = { judulRemember = it },
                    label = { Text("Judul (remember - hilang saat rotasi)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Text("${judulRemember.length} dari 40 karakter", style = MaterialTheme.typography.bodySmall)

                OutlinedTextField(
                    value = lokasiSaveable,
                    onValueChange = { lokasiSaveable = it },
                    label = { Text("Lokasi (rememberSaveable - bertahan)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }
        }

        HorizontalDivider()

        Text("4. Tiga Gaya Penulisan State", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = gayaSatu,
            onValueChange = { gayaSatu = it },
            label = { Text("Gaya 1: by remember") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = gayaDua.value,
            onValueChange = { gayaDua.value = it },
            label = { Text("Gaya 2: val state + .value") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = gayaTiga,
            onValueChange = { setGayaTiga(it) },
            label = { Text("Gaya 3: destructuring (nilai, setter)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
    }
}

/** Versi bermasalah Langkah 1: memakai var biasa sehingga kolom tetap kosong walau onValueChange terpanggil. */
@Composable
fun FormLaporanVariabelBiasa(onKetikTercatat: (String) -> Unit = {}) {
    var judul = ""
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        TextField(
            value = judul,
            onValueChange = {
                judul = it
                println(it)
                onKetikTercatat(it)
            },
            label = { Text("Judul (var biasa)") },
            modifier = Modifier.fillMaxWidth(),
        )
        Text("${judul.length} dari 40 karakter", style = MaterialTheme.typography.bodySmall)
    }
}
