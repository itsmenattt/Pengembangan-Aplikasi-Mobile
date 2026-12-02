package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/** Menampilkan baris ikon tempat, nama lokasi, dan waktu lapor secara horizontal. */
@Composable
fun BarisLokasi(
    lokasi: String,
    waktu: String,
    bobotLokasi: Float = 1f,
    bobotWaktu: Float? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Default.Place, contentDescription = null)
        Text(lokasi, modifier = Modifier.weight(bobotLokasi))
        val modifierWaktu = if (bobotWaktu != null) Modifier.weight(bobotWaktu) else Modifier
        Text(waktu, color = Color.Gray, modifier = modifierWaktu)
    }
}
