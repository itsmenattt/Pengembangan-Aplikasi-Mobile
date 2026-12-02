package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.model.Laporan

/** Deretan tiga jenis tombol aksi Material sesuai hirarki kepentingan aksi. */
@Composable
fun TombolAksi(
    onKirim: () -> Unit = {},
    onSimpanDraf: () -> Unit = {},
    onBatal: () -> Unit = {},
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = onKirim) {
            Text("Kirim laporan")
        }
        OutlinedButton(onClick = onSimpanDraf) {
            Text("Simpan draf")
        }
        TextButton(onClick = onBatal) {
            Text("Batal")
        }
    }
}

/** Contoh komponen Bagian 1: judul ringkas, ikon dengan contentDescription, dan tombol aksi. */
@Composable
fun ContohKomponen(laporan: Laporan) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Prioritas tinggi",
                tint = Color(0xFF8C1515),
            )
            Text(
                text = laporan.judul,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Place,
                contentDescription = "Lokasi laporan",
            )
            Text(text = laporan.lokasi)
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Buat laporan",
            )
        }
        TombolAksi()
    }
}
