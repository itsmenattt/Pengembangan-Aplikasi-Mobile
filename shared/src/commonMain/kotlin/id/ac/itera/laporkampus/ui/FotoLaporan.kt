package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.model.Laporan

/** Menampilkan kotak pratinjau foto atau keterangan belum ada foto. */
@Composable
fun FotoAtauKosong(url: String?) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF1EDE1)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (url == null) "Belum ada foto" else "Foto tersedia",
            color = Color.Gray,
        )
    }
}

/** Menumpuk pratinjau foto dan label status di pojok kanan atas menggunakan Box. */
@Composable
fun FotoLaporan(
    laporan: Laporan,
    labelDiAtas: Boolean = true,
) {
    Box(
        modifier = Modifier.fillMaxWidth().height(160.dp),
        contentAlignment = Alignment.TopEnd,
    ) {
        if (labelDiAtas) {
            FotoAtauKosong(laporan.fotoUrl)
            LabelStatus(laporan.status)
        } else {
            LabelStatus(laporan.status)
            FotoAtauKosong(laporan.fotoUrl)
        }
    }
}
