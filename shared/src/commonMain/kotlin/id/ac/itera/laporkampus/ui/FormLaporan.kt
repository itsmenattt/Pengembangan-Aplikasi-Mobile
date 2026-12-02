package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Layar demo Pertemuan 4 Bagian 2: FormLaporan memakai KolomTeks stateless untuk judul, lokasi, dan deskripsi. */
@Composable
fun Bagian2StateHoistingScreen(modifier: Modifier = Modifier) {
    var hasilKirim by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "FormLaporan (State Turun, Event Naik)",
            style = MaterialTheme.typography.titleMedium,
        )
        FormLaporan(
            onKirim = { judul, lokasi, deskripsi ->
                hasilKirim = "Terkirim: $judul | $lokasi | $deskripsi"
            },
        )
        if (hasilKirim.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = hasilKirim,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

/** Form pengaduan dengan state terangkat ke FormLaporan dan tiga KolomTeks yang dapat dipakai ulang. */
@Composable
fun FormLaporan(
    onKirim: (judul: String, lokasi: String, deskripsi: String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier,
) {
    var judul by rememberSaveable { mutableStateOf("") }
    var lokasi by rememberSaveable { mutableStateOf("") }
    var deskripsi by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        KolomTeks(
            nilai = judul,
            onUbah = { judul = it },
            label = "Judul",
            batasKarakter = 40,
        )
        KolomTeks(
            nilai = lokasi,
            onUbah = { lokasi = it },
            label = "Lokasi",
        )
        KolomTeks(
            nilai = deskripsi,
            onUbah = { deskripsi = it },
            label = "Deskripsi",
            satuBaris = false,
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Pratinjau: judul='${judul.ifBlank { "-" }}', lokasi='${lokasi.ifBlank { "-" }}', deskripsi='${deskripsi.ifBlank { "-" }}'",
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = {
                    judul = ""
                    lokasi = ""
                    deskripsi = ""
                },
                modifier = Modifier.weight(1f),
            ) {
                Text("Kosongkan")
            }
            Button(
                onClick = { onKirim(judul.trim(), lokasi.trim(), deskripsi.trim()) },
                enabled = judul.isNotBlank() && lokasi.isNotBlank(),
                modifier = Modifier.weight(1f),
            ) {
                Text("Kirim")
            }
        }
    }
}
