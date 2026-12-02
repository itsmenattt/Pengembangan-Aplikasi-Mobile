package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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

/** Layar tab Asisten dengan catatan singkat berbasis rememberSaveable untuk menguji restoreState. */
@Composable
fun LayarAsisten(
    bukaDetail: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var catatan by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Asisten LaporKampus", style = MaterialTheme.typography.headlineSmall)
        KolomTeks(
            nilai = catatan,
            onUbah = { catatan = it },
            label = "Catatan pertanyaan",
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = if (catatan.isBlank()) {
                    "Ketik catatan sebelum berpindah tab untuk menguji penyimpanan state tab."
                } else {
                    "Catatan tersimpan sementara: $catatan"
                },
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        OutlinedButton(onClick = { bukaDetail(99) }) {
            Text("Uji Detail #99 (Tidak Ditemukan)")
        }
    }
}
