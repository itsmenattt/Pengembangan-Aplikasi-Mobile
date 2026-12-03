package id.ac.itera.laporkampus.platform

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
import androidx.compose.ui.unit.dp
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.requestAccessForMediaType
import platform.Foundation.NSData
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class)
private fun NSData.keByteArray(): ByteArray {
    val panjang = length.toInt()
    if (panjang == 0) return ByteArray(0)
    val keluar = ByteArray(panjang)
    keluar.usePinned { pinned ->
        memcpy(pinned.addressOf(0), bytes, length)
    }
    return keluar
}

private fun bukaKameraIos(hasil: (ByteArray?) -> Unit) {
    val sumberTersedia = UIImagePickerController.isSourceTypeAvailable(
        UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera,
    )
    val rootVc = UIApplication.sharedApplication.keyWindow?.rootViewController
    if (!sumberTersedia || rootVc == null) {
        hasil(null)
        return
    }
    val picker = UIImagePickerController()
    picker.sourceType = UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
    val delegate = object : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {
        override fun imagePickerController(
            picker: UIImagePickerController,
            didFinishPickingMediaWithInfo: Map<Any?, *>,
        ) {
            val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
            val jpegData = image?.let { UIImageJPEGRepresentation(it, 0.85) }
            hasil(jpegData?.keByteArray())
            picker.dismissViewControllerAnimated(true, completion = null)
        }

        override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
            hasil(null)
            picker.dismissViewControllerAnimated(true, completion = null)
        }
    }
    picker.delegate = delegate
    rootVc.presentViewController(picker, animated = true, completion = null)
}

@Composable
actual fun rememberAmbilFoto(hasil: (ByteArray?) -> Unit): () -> Unit = {
    when (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)) {
        AVAuthorizationStatusAuthorized -> bukaKameraIos(hasil)
        AVAuthorizationStatusNotDetermined -> {
            AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { boleh ->
                dispatch_async(dispatch_get_main_queue()) {
                    if (boleh) bukaKameraIos(hasil) else hasil(null)
                }
            }
        }
        else -> hasil(null)
    }
}

@Composable
actual fun KolomFotoBukti(
    foto: ByteArray?,
    onFoto: (ByteArray?) -> Unit,
    enabled: Boolean,
    modifier: Modifier,
) {
    var ditolak by remember { mutableStateOf(false) }
    val ambilFoto = rememberAmbilFoto { bytes ->
        ditolak = bytes == null
        onFoto(bytes)
    }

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
                TextButton(onClick = {
                    val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString)
                    if (url != null) {
                        UIApplication.sharedApplication.openURL(url, emptyMap<Any?, Any?>(), null)
                    }
                }) {
                    Text("Buka Pengaturan")
                }
            }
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
