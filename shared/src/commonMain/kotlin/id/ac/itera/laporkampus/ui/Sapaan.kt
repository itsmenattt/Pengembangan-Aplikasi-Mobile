package id.ac.itera.laporkampus.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp

/** Menampilkan sapaan untuk pelapor dengan ukuran huruf responsif sp. */
@Composable
fun SapaanPelapor(nama: String) {
    Text(
        text = "Halo, $nama",
        fontSize = 24.sp,
    )
}
