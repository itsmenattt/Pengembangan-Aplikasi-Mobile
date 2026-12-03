package id.ac.itera.laporkampus.platform

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

@Composable
actual fun rememberAmbilFoto(hasil: (ByteArray?) -> Unit): () -> Unit = {
    val dialog = FileDialog(null as Frame?, "Pilih foto bukti", FileDialog.LOAD)
    dialog.isVisible = true
    val berkas = dialog.file?.let { File(dialog.directory, it) }?.takeIf { it.isFile && it.canRead() }
    hasil(berkas?.let { runCatching { it.readBytes() }.getOrNull() })
}

@Composable
actual fun KolomFotoBukti(
    foto: ByteArray?,
    onFoto: (ByteArray?) -> Unit,
    enabled: Boolean,
    modifier: Modifier,
) {
    val ambilFoto = rememberAmbilFoto(onFoto)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Button(
            onClick = ambilFoto,
            enabled = enabled,
        ) {
            Text("Ambil foto bukti")
        }
        foto?.let { data ->
            Text(
                text = "Foto terlampir, ${data.size / 1024} KB",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
actual fun rememberMintaIzinNotifikasi(): () -> Unit = {}
