package id.ac.itera.laporkampus.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Menyiapkan peluncur kamera per platform dan mengembalikan fungsi pemacu yang menyerahkan hasil
 * gambar JPEG [ByteArray?] ke [hasil] (atau `null` bila ditolak atau dibatalkan).
 */
@Composable
expect fun rememberAmbilFoto(hasil: (ByteArray?) -> Unit): () -> Unit

/**
 * Bagian UI tombol foto bukti beserta status lampiran dan penanganan penolakan izin di tiap platform.
 */
@Composable
expect fun KolomFotoBukti(
    foto: ByteArray?,
    onFoto: (ByteArray?) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
)

/** Meminta izin notifikasi runtime jika diperlukan platform (mis. Android 13 ke atas). */
@Composable
expect fun rememberMintaIzinNotifikasi(): () -> Unit
