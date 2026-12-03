package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.ai.SaranLaporan
import org.koin.compose.viewmodel.koinViewModel

/**
 * Layar tab Asisten dengan empat keadaan ([AsistenUiState.Kosong], [AsistenUiState.Memuat],
 * [AsistenUiState.Saran], dan [AsistenUiState.Gagal]) serta pengingat privasi sebelum mengirim ke AI.
 */
@Composable
fun LayarAsisten(
    vm: AsistenViewModel = koinViewModel(),
    onPakaiSaran: (saran: SaranLaporan, deskripsi: String) -> Unit = { _, _ -> },
    bukaFormManual: (deskripsi: String) -> Unit = {},
    bukaDetail: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var deskripsi by rememberSaveable { mutableStateOf("") }
    val state by vm.ui.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Asisten", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Teks deskripsi akan diproses layanan AI. Jangan tulis NIM, nomor HP, atau nama orang.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        KolomTeks(
            nilai = deskripsi,
            onUbah = { deskripsi = it },
            label = "Deskripsi kerusakan",
            satuBaris = false,
            modifier = Modifier.testTag("inputDeskripsiAsisten"),
        )
        if (state !is AsistenUiState.Memuat) {
            Button(
                onClick = { vm.minta(deskripsi) },
                enabled = deskripsi.isNotBlank(),
                modifier = Modifier.testTag("tombolMintaSaran"),
            ) {
                Text("Minta saran")
            }
        }

        when (val s = state) {
            is AsistenUiState.Kosong -> {
                Text(
                    text = "Tulis deskripsi kerusakan fasilitas, lalu ketuk Minta saran.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("statusKosongAsisten"),
                )
            }

            is AsistenUiState.Memuat -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator()
                    Text("Memuat saran...")
                }
            }

            is AsistenUiState.Saran -> {
                KartuSaran(
                    saran = s.isi,
                    onPakai = { onPakaiSaran(s.isi, deskripsi) },
                    onAbaikan = vm::abaikan,
                    modifier = Modifier.testTag("kartuSaranAi"),
                )
            }

            is AsistenUiState.Gagal -> {
                Card(modifier = Modifier.fillMaxWidth().testTag("kartuGagalAsisten")) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = s.pesan,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.testTag("pesanGagalAsisten"),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { vm.minta(deskripsi) }) {
                                Text("Coba lagi")
                            }
                            OutlinedButton(onClick = { bukaFormManual(deskripsi) }) {
                                Text("Isi form manual")
                            }
                        }
                    }
                }
            }
        }
    }
}
