package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.model.label

/** Layar detail laporan reaktif yang menampilkan tiga keadaan: Memuat, TidakDitemukan, dan Ada. */
@Composable
fun LayarDetail(
    id: Int,
    kembali: () -> Unit,
    vm: DetailViewModel = viewModel(key = "detail_$id") { DetailViewModel(id) },
    modifier: Modifier = Modifier,
) {
    val state by vm.uiState.collectAsState()

    when (val s = state) {
        DetailUiState.Memuat -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularProgressIndicator()
                Text("Memuat detail laporan...")
            }
        }

        DetailUiState.TidakDitemukan -> Box(
            modifier = modifier.fillMaxSize().padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Laporan tidak ditemukan", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Laporan dengan ID #$id belum tersedia di penyimpanan.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Button(onClick = kembali) {
                    Text("Kembali")
                }
            }
        }

        is DetailUiState.Ada -> {
            val laporan = s.laporan
            val statusBerikutnya = when (laporan.status) {
                is StatusLaporan.Selesai -> StatusLaporan.Diproses("Petugas Piket")
                else -> StatusLaporan.Selesai("Sudah diperbaiki petugas")
            }
            val labelTombolStatus = when (laporan.status) {
                is StatusLaporan.Selesai -> "Tandai Diproses"
                else -> "Tandai Selesai"
            }

            Column(
                modifier = modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Detail Laporan #${laporan.id}", style = MaterialTheme.typography.headlineSmall)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(laporan.judul, style = MaterialTheme.typography.titleLarge)
                        Text("Lokasi: ${laporan.lokasi}", style = MaterialTheme.typography.bodyLarge)
                        LabelStatus(laporan.status)
                        Text(
                            "Keterangan: ${laporan.status.label()}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { vm.ubahStatus(statusBerikutnya) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(labelTombolStatus)
                    }
                    OutlinedButton(
                        onClick = kembali,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Kembali")
                    }
                }
            }
        }
    }
}
