package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.itera.laporkampus.platform.KolomFotoBukti
import id.ac.itera.laporkampus.platform.rememberMintaIzinNotifikasi

/** Layar form berbasis MVVM yang mengamati [FormLaporanViewModel] dan memakai ulang [KolomTeks]. */
@Composable
fun FormLaporanScreen(
    vm: FormLaporanViewModel = viewModel { FormLaporanViewModel() },
    selesai: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val state by vm.uiState.collectAsState()
    val mintaIzinNotifikasi = rememberMintaIzinNotifikasi()

    LaunchedEffect(state.pesan) {
        if (state.pesan == "Laporan terkirim") {
            mintaIzinNotifikasi()
            selesai()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Form Laporan (MVVM)", style = MaterialTheme.typography.titleMedium)
        KolomTeks(
            nilai = state.judul,
            onUbah = vm::ubahJudul,
            label = "Judul",
            pesanGalat = state.galatJudul,
            batasKarakter = 40,
        )
        KolomTeks(
            nilai = state.lokasi,
            onUbah = vm::ubahLokasi,
            label = "Lokasi",
        )
        KolomTeks(
            nilai = state.deskripsi,
            onUbah = vm::ubahDeskripsi,
            label = "Deskripsi",
            satuBaris = false,
        )
        KolomFotoBukti(
            foto = state.foto,
            onFoto = vm::lampirkanFoto,
            enabled = !state.sedangMengirim,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = vm::kosongkan,
                enabled = !state.sedangMengirim,
                modifier = Modifier.weight(1f),
            ) {
                Text("Kosongkan")
            }
            Button(
                onClick = vm::kirim,
                enabled = state.bisaKirim,
                modifier = Modifier.weight(1f),
            ) {
                Text(if (state.sedangMengirim) "Mengirim..." else "Kirim")
            }
        }
        state.pesan?.let { pesan ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = pesan,
                    modifier = Modifier.padding(12.dp),
                    color = if (pesan == "Laporan terkirim") {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                )
            }
        }
    }
}
