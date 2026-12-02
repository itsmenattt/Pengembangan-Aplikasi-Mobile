package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Kolom input teks stateless: state diterima dari luar lewat [nilai] dan perubahan dikirim lewat [onUbah]. */
@Composable
fun KolomTeks(
    nilai: String,
    onUbah: (String) -> Unit,
    label: String,
    pesanGalat: String? = null,
    batasKarakter: Int? = null,
    satuBaris: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val teksPendukung = pesanGalat ?: batasKarakter?.let { "${nilai.length}/$it karakter" }

    OutlinedTextField(
        value = nilai,
        onValueChange = { baru ->
            val hasil = if (batasKarakter != null) baru.take(batasKarakter) else baru
            onUbah(hasil)
        },
        label = { Text(label) },
        isError = pesanGalat != null,
        supportingText = teksPendukung?.let { { Text(it) } },
        singleLine = satuBaris,
        modifier = modifier.fillMaxWidth(),
    )
}
