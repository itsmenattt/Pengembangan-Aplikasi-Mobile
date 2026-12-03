package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.ai.KATEGORI
import id.ac.itera.laporkampus.ai.URGENSI
import id.ac.itera.laporkampus.nav.RuteForm
import id.ac.itera.laporkampus.platform.KolomFotoBukti
import id.ac.itera.laporkampus.platform.rememberMintaIzinNotifikasi
import org.koin.compose.viewmodel.koinViewModel

/** Layar form berbasis MVVM yang mengamati [FormLaporanViewModel] dan memakai ulang [KolomTeks]. */
@Composable
fun FormLaporanScreen(
    vm: FormLaporanViewModel = koinViewModel(),
    selesai: () -> Unit = {},
    prefill: RuteForm? = null,
    modifier: Modifier = Modifier,
) {
    val state by vm.uiState.collectAsState()
    val mintaIzinNotifikasi = rememberMintaIzinNotifikasi()

    LaunchedEffect(prefill) {
        if (prefill != null && (
                prefill.kategori.isNotBlank() ||
                    prefill.lokasi.isNotBlank() ||
                    prefill.urgensi.isNotBlank() ||
                    prefill.deskripsi.isNotBlank()
                )
        ) {
            vm.terapkanSaran(
                kategori = prefill.kategori,
                lokasi = prefill.lokasi,
                urgensi = prefill.urgensi,
                deskripsi = prefill.deskripsi,
            )
        }
    }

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
        Text("Laporan baru", style = MaterialTheme.typography.titleMedium)
        KolomTeks(
            nilai = state.judul,
            onUbah = vm::ubahJudul,
            label = "Judul",
            pesanGalat = state.galatJudul,
            batasKarakter = 40,
            modifier = Modifier.testTag("inputJudul"),
        )
        KolomTeks(
            nilai = state.kategori,
            onUbah = vm::ubahKategori,
            label = "Kategori",
        )
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            KATEGORI.forEach { pilihan ->
                FilterChip(
                    selected = state.kategori == pilihan,
                    onClick = { vm.ubahKategori(pilihan) },
                    label = { Text(pilihan) },
                )
            }
        }
        KolomTeks(
            nilai = state.lokasi,
            onUbah = vm::ubahLokasi,
            label = "Lokasi",
            modifier = Modifier.testTag("inputLokasi"),
        )
        KolomTeks(
            nilai = state.urgensi,
            onUbah = vm::ubahUrgensi,
            label = "Urgensi",
        )
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            URGENSI.forEach { pilihan ->
                FilterChip(
                    selected = state.urgensi == pilihan,
                    onClick = { vm.ubahUrgensi(pilihan) },
                    label = { Text(pilihan) },
                )
            }
        }
        KolomTeks(
            nilai = state.deskripsi,
            onUbah = vm::ubahDeskripsi,
            label = "Deskripsi",
            satuBaris = false,
            modifier = Modifier.testTag("inputDeskripsi"),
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
                modifier = Modifier.weight(1f).testTag("tombolKosongkan"),
            ) {
                Text("Kosongkan")
            }
            Button(
                onClick = vm::kirim,
                enabled = state.bisaKirim,
                modifier = Modifier.weight(1f).testTag("tombolKirim"),
            ) {
                Text(if (state.sedangMengirim) "Mengirim..." else "Kirim")
            }
        }
        state.pesan?.let { pesan ->
            Card(modifier = Modifier.fillMaxWidth().testTag("pesanForm")) {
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
