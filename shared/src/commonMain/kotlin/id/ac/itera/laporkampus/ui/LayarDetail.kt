package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Layar detail sementara pada Bagian 1 sebelum ViewModel dan UiState detail ditambahkan. */
@Composable
fun LayarDetail(
    id: Int,
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Detail Laporan #$id", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Menampilkan informasi sementara untuk laporan bernomor #$id.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Button(onClick = kembali) {
            Text("Kembali")
        }
    }
}
