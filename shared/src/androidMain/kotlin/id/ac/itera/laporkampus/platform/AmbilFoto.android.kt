package id.ac.itera.laporkampus.platform

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import id.ac.itera.laporkampus.ui.TombolFoto
import java.io.ByteArrayOutputStream

internal fun compressBitmapJpeg(bitmap: Bitmap): ByteArray {
    val keluar = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 85, keluar)
    return keluar.toByteArray()
}

@Composable
actual fun rememberAmbilFoto(hasil: (ByteArray?) -> Unit): () -> Unit {
    val kamera = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        hasil(bitmap?.let(::compressBitmapJpeg))
    }
    val izin = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { boleh ->
        if (boleh) kamera.launch(null) else hasil(null)
    }
    return { izin.launch(Manifest.permission.CAMERA) }
}

@Composable
actual fun KolomFotoBukti(
    foto: ByteArray?,
    onFoto: (ByteArray?) -> Unit,
    enabled: Boolean,
    modifier: Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        TombolFoto(
            onFoto = { bitmap -> onFoto(bitmap?.let(::compressBitmapJpeg)) },
            enabled = enabled,
        )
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
actual fun rememberMintaIzinNotifikasi(): () -> Unit {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return {}
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { _ -> }
    return {
        val sudah = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (!sudah) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}
