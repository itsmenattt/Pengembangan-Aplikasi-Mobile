package id.ac.itera.laporkampus.ui

import android.Manifest
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/**
 * Tombol ambil foto bukti khusus Android yang meminta izin [Manifest.permission.CAMERA] tepat
 * saat tombol ditekan, lalu tetap menjaga form berfungsi disertai pintasan [bukaPengaturan] saat ditolak.
 */
@Composable
fun TombolFoto(
    onFoto: (Bitmap?) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var ditolak by remember { mutableStateOf(false) }

    val kamera = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        onFoto(bitmap)
    }

    val izin = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { boleh ->
        ditolak = !boleh
        if (boleh) kamera.launch(null)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Button(
            onClick = { izin.launch(Manifest.permission.CAMERA) },
            enabled = enabled,
        ) {
            Text("Ambil foto bukti")
        }
        if (ditolak) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Tanpa foto, laporan tetap terkirim.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { bukaPengaturan(context) }) {
                    Text("Buka Pengaturan")
                }
            }
        }
    }
}
