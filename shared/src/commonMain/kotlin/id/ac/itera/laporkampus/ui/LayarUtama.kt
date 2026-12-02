package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.itera.laporkampus.model.Laporan

/** Menyatukan judul, daftar laporan terurut, dan FAB tambah laporan dalam kerangka Scaffold. */
@Composable
fun LayarUtama(
    semua: List<Laporan>,
    hanyaBelumSelesai: Boolean = false,
    onPilih: (Laporan) -> Unit = {},
    onBuatLaporan: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val daftarTampil = if (hanyaBelumSelesai) {
        saringBelumSelesaiTerbaru(semua)
    } else {
        semua.sortedByDescending { it.id }
    }
    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            FloatingActionButton(onClick = onBuatLaporan) {
                Icon(Icons.Default.Add, contentDescription = "Buat laporan")
            }
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            Text(
                text = "LaporKampus",
                fontSize = 28.sp,
                modifier = Modifier.padding(16.dp),
            )
            DaftarLaporan(daftarTampil, onPilih = onPilih)
        }
    }
}
