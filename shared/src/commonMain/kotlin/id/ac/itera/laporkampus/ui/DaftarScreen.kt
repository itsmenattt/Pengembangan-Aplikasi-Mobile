package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/** Pembungkus layar daftar yang memilih tampilan berdasarkan tiga keadaan [DaftarUiState]. */
@Composable
fun DaftarScreen(
    vm: DaftarViewModel,
    bukaDetail: (Int) -> Unit,
    bukaForm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by vm.uiState.collectAsState()
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        when (val s = state) {
            DaftarUiState.Memuat -> CircularProgressIndicator()
            is DaftarUiState.Berhasil -> LayarDaftar(s.laporan, bukaDetail, bukaForm)
            is DaftarUiState.Gagal -> PesanGagal(s.pesan, vm::muat)
        }
    }
}
