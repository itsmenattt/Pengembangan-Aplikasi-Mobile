package id.ac.itera.laporkampus.ai

import kotlinx.serialization.Serializable

/** Model hasil klasifikasi laporan terstruktur dari asisten AI yang tetap dapat diubah pelapor. */
@Serializable
data class SaranLaporan(
    val kategori: String,
    val gedung: String,
    val urgensi: String,
    val alasan: String = "",
)
