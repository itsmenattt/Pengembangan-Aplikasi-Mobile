package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.model.Laporan

/** Menampilkan daftar lengkap dari [semua] beserta aksi navigasi detail dan form. */
@Composable
fun LayarDaftar(
    semua: List<Laporan>,
    bukaDetail: (Int) -> Unit,
    bukaForm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LayarUtama(
        semua = semua,
        onPilih = { bukaDetail(it.id) },
        onBuatLaporan = bukaForm,
        modifier = modifier,
    )
}

/** Menampilkan daftar lengkap dari [PenyimpananLaporan] beserta aksi navigasi detail dan form. */
@Composable
fun LayarDaftar(
    bukaDetail: (Int) -> Unit,
    bukaForm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val daftar by PenyimpananLaporan.daftar.collectAsState()
    LayarDaftar(
        semua = daftar,
        bukaDetail = bukaDetail,
        bukaForm = bukaForm,
        modifier = modifier,
    )
}

/** Menampilkan daftar ringkas laporan menggunakan wadah Column vertikal. */
@Composable
fun LayarDaftar(
    semua: List<Laporan>,
    modifier: Modifier = Modifier,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(12.dp),
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = verticalArrangement,
    ) {
        Text("LaporKampus", fontSize = 28.sp)
        Text("${semua.size} laporan aktif", color = Color.Gray)
        semua.take(3).forEach { KartuLaporan(it) }
    }
}
